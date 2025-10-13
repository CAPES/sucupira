package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class EgressoDao extends GenericDao {

	private static final long serialVersionUID = -217017876593074546L;

	public Egresso findEgressoByDiscente(Long idDiscente) {
        String sql = " SELECT e.id " +
                     " FROM Egresso e " +
                     " WHERE e.discente.id = :idDiscente ";
        Query q = getEntityManager().createQuery(sql);
        q.setMaxResults(1);
        q.setParameter("idDiscente", idDiscente);
        List<Long> idEgresso = (List<Long>) q.getResultList();
        for(Long id : idEgresso) {
            Egresso e = new Egresso();
            e.setId(id);
            return e;
        }
        return null;
    }
    
    public Map<Long, Egresso> findByRelacionamentoPrograma(Collection<Long> idsRelacionamentos, long idPrograma, Integer ano) {
        String sql = " SELECT RP.ID_RELACIONAMENTO," +
                     "        E.ID_EGRESSO " +
                     "   FROM PPG_ONLINE.EGRESSO E "+
                     "        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " +
                     "  WHERE E.ID_PROGRAMA = :idPrograma" +
                     "    AND " + SQLUtil.gerarStringIn("RP.ID_RELACIONAMENTO", idsRelacionamentos);

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idPrograma", idPrograma);
        
        @SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

        Map<Long, Egresso> mapaEgresso = new HashMap<>();

        for (Object[] obj : lista) {
            mapaEgresso.put(parseLong(obj[0]), new Egresso(parseLong(obj[1])));
        }

        return mapaEgresso;
    }

    public Egresso findByTrabalhoConclusao(Long idTrabalho) {
        String hql =
                " SELECT egresso " +
                " FROM Egresso egresso " +
                " WHERE egresso.trabalhoConclusao.id = :idTrabalho ";
        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idTrabalho", idTrabalho);
        Egresso egresso = (Egresso) q.getSingleResult();
        return egresso;
    }


    public Egresso findByRelacionamentoPrograma(Long idRelacionamento, long idProgIes) {
        String hql =
                " SELECT egresso " +
                " FROM Egresso egresso " +
                " WHERE egresso.relacionamentoPessoa.id = :idRelacionamento " +
                        "   AND egresso.programaInstituicaoEnsino.id = :idProgIes ";

        Query q = getEntityManager().createQuery(hql);

        q.setParameter("idRelacionamento", idRelacionamento);
        q.setParameter("idProgIes", idProgIes);

        Egresso egresso = (Egresso) q.getSingleResult();

        return egresso;
    }

    public long findQuantitativoEgressos(long ano, long idIes, long idPrograma, boolean periodo){
    	
    	String sql = " SELECT COUNT(EGRESSO.ID_EGRESSO) " + 
    				 "   FROM PPG_ONLINE.EGRESSO EGRESSO " + 
    				 "        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROGIES ON PROGIES.ID_PROGRAMA_INSTITUICAO_ENSINO = EGRESSO.ID_PROGRAMA_INSTITUICAO_ENSINO " +
    				 "        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = EGRESSO.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
    				 "  WHERE 1 = 1 ";
    				 
    	if (idPrograma > 0)		 
    		sql += " AND PROGIES.ID_PROGRAMA = :idPrograma ";
    	
    	if (idIes > 0)
    		sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
    		       "      OR PROGIES.ID_INSTITUICAO_ENSINO = :idIes) ";
    	
    	if (!periodo)
    		sql += " AND EGRESSO.AN_EGRESSO = :ano ";
    	
    	Query q = getEntityManager().createNativeQuery(sql);
    	
    	if (idPrograma > 0)
    		q.setParameter("idPrograma", idPrograma);
    	
    	if (idIes > 0)
    		q.setParameter("idIes", idIes);
    	
    	Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
    	
    }

    public List<Egresso> findGeral(Integer ano, String nome, Long idPessoa, Long idNivel, Long idProgramaParam, Long idIes, boolean periodo,  PaginacaoListagem paginacao, Boolean pesquisaEmRede, boolean anoIgual) {

        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean whereNome = ValidatorUtil.isNotEmpty(nome) ? true : false;
        boolean whereIdPessoa = ValidatorUtil.isNotEmpty(idPessoa) ? true : false;
        boolean whereIdNivel = ValidatorUtil.isNotEmpty(idNivel) ? true : false;
        boolean whereIdPrograma = ValidatorUtil.isNotEmpty(idProgramaParam) ? true : false;
        boolean whereIdIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;

        String select = " select distinct e.id_discente, e.id_egresso, e.id_programa, e.id_programa_instituicao_ensino, e.id_relacionamento, " +
                        " e.AN_EGRESSO, p.NM_PESSOA, pf.tp_genero, pf.dt_nascimento, pais.nm_pais, p.id_pessoa, grau.nm_grau_academico, grau.id_grau_academico, pessoa_ies.nm_pessoa as nomeIes, " +
						" orcid.ds_identificador_registrado as orcid, ies.SG_INSTITUICAO_ENSINO ";
        String sql =    " from ppg_online.egresso e " +
        				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = E.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +        		
                        " inner join CORPORATIVO.relacionamento_pessoa rel on rel.id_relacionamento = e.id_relacionamento " +
                        " inner join CORPORATIVO.papel_pessoa pp on pp.id_papel_pessoa = rel.id_sub_papel " +
                        " inner join CORPORATIVO.pessoa p on p.id_pessoa =  pp.id_pessoa " +
                        " inner join CORPORATIVO.pessoa_fisica pf on p.id_pessoa =  pf.id_pessoa_fisica " +
                        " left join CORPORATIVO.pais pais on p.id_pais = pais.id_pais " +
                        " inner join PPG_ONLINE.discente discente on discente.id_discente = e.id_discente " +
                        " inner join CORPORATIVO.grau_academico grau on grau.id_grau_academico = discente.id_grau_academico " +
                        " inner join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = e.id_programa_instituicao_ensino " +
                        " inner join CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO " +                        
                        " inner join corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = pies.id_instituicao_ensino " +
                        " left join corporativo.identificador_registrado orcid ON (orcid.id_pessoa = p.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
                        " WHERE 1 = 1 ";

        if ( whereAno) {
        	if(anoIgual) {
                sql += " AND e.AN_EGRESSO = :ano ";        		
        	}else {
        		sql += " AND e.AN_EGRESSO <= :ano ";
        	}
        }

        if (whereIdPrograma) {
       		sql += " AND e.ID_PROGRAMA = :idProgramaParam ";
        }

        if (whereIdIes) {
        	if (pesquisaEmRede) {
        		sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
		    		   "      OR PIES.ID_INSTITUICAO_ENSINO = :idIes) ";
        	} else {
        		sql += " AND pies.id_instituicao_ensino = :idIes ";
        	}
        }

        if (whereNome) {
            sql += " AND " + SQLUtil.gerarLikeSemAcentos("p.NM_PESSOA", ":nome") + " ";
        }
        
        if (whereIdPessoa) {
            sql += " AND p.ID_PESSOA = :idPessoa ";
        }

        if (whereIdNivel) {
            sql += " AND discente.id_grau_academico = :idNivel ";
        }

        sql += " ORDER BY p.NM_PESSOA ";

        Query q = getEntityManager().createNativeQuery(select + sql);
        q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

        if (whereAno)
            q.setParameter("ano", ano);

        if (whereIdPrograma) {
            q.setParameter("idProgramaParam", idProgramaParam);
        }

        if (whereIdIes) {
            q.setParameter("idIes", idIes);
        }

        if (whereNome)
            q.setParameter("nome", "%" + nome.toUpperCase() + "%");
        
        if (whereIdPessoa)
            q.setParameter("idPessoa", idPessoa);

        if (whereIdNivel)
            q.setParameter("idNivel", idNivel);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT e.id_discente) " + sql);
            count.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

            if (whereAno)
                count.setParameter("ano", ano);
            
            if (whereIdPessoa)
            	count.setParameter("idPessoa", idPessoa);

            if (whereIdPrograma) {
                count.setParameter("idProgramaParam", idProgramaParam);
            }

            if (whereIdIes) {
                count.setParameter("idIes", idIes);
            }

            if (whereNome)
                count.setParameter("nome", "%" + nome.toUpperCase() + "%");

            if (whereIdNivel)
                count.setParameter("idNivel", idNivel);

            paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Egresso> listaEgresso = new ArrayList<Egresso>();

        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0 ;

            Long idDiscente = parseLong(obj[i++]);
            Long idEgresso = parseLong(obj[i++]);
            Long idPrograma = parseLong(obj[i++]);
            Long idProgIes = parseLong(obj[i++]);
            Long idRelPessoa = parseLong(obj[i++]);
            Integer anoEgresso = parseInteger(obj[i++]);
            String nmEgresso = parseString(obj[i++]);
            String tpGenero = parseString(obj[i++]);
            Date dtNascimento = parseDate(obj[i++]);
            String pais = parseString(obj[i++]);
            Long idPessoaEgresso = parseLong(obj[i++]);
            String nivelDiscente = parseString(obj[i++]);
            Long idGrauAcademico = parseLong(obj[i++]);
            String nmIes = parseString(obj[i++]);


            Egresso egresso = new Egresso();
            egresso.setId(idEgresso);

            egresso.getRelacionamentoPessoa().setId(idRelPessoa);
            egresso.getRelacionamentoPessoa().getSuperPapel().getPessoa().setNmPessoa(nmIes);
            egresso.getPessoa().setId(idPessoaEgresso);
            egresso.getPessoa().setNmPessoa(nmEgresso);
            egresso.getPessoaFisica().setTpGenero(tpGenero);
            egresso.getPessoaFisica().setDtNascimento(dtNascimento);
            egresso.getPessoa().setPais(new Pais());
            egresso.getPessoa().getPais().setNmPais(pais);
            egresso.getPrograma().setId(idPrograma);
            egresso.setAno(anoEgresso);
            egresso.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
            egresso.getProgramaInstituicaoEnsino().setId(idProgIes);
            egresso.getProgramaInstituicaoEnsino().setInstituicaoEnsino( new InstituicaoEnsino());
            egresso.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(nmIes);
            egresso.setDiscente(new Discente(idDiscente));
            egresso.getDiscente().setGrauAcademico(new GrauAcademico());
            egresso.getDiscente().getGrauAcademico().setNome(nivelDiscente);
            egresso.getDiscente().getGrauAcademico().setId(idGrauAcademico);

            
            String irOrcid = (String)obj[i++];
            if (ValidatorUtil.isNotEmpty(irOrcid)) {
            	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
            	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
            	orcid.setNumeroIdentificadorRegistrado(irOrcid);
            	if (egresso.getPessoaFisica().getIdentificadoresRegistrados() == null) {
            		egresso.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
            	}
            	egresso.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
            }
            
            String sgIes = (String)obj[i++];
            egresso.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(sgIes);            

            listaEgresso.add(egresso);
        }

        return listaEgresso;
    }
    
    /**
     * Retorna um mapa que a chave é o grau acadêmico e o valor é a quantidade de egressos criados a partir de um discente do grau correspondente
     * @param idPrograma
     * @param idIes
     * @param ano
     * @return
     */
	public Map<String, Integer> findMapGrauQuantidadeByProgramaIesAno(long idPrograma, long idIes, int ano){
    	
    	String sql = " SELECT discente.ID_GRAU_ACADEMICO, count(egresso.ID_EGRESSO) " +
    				 " FROM PPG_ONLINE.EGRESSO egresso " +
    				 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO " +
    				 " JOIN PPG_ONLINE.DISCENTE discente ON egresso.ID_DISCENTE = discente.ID_DISCENTE " +
    				 " WHERE progIes.ID_PROGRAMA = :idPrograma ";
    	
    	if (idIes > 0)
    		sql += " AND progIes.ID_INSTITUICAO_ENSINO = :idIes ";

    	if (ano > 0)
    		sql += " AND egresso.AN_EGRESSO = :ano ";
    	
    	sql += " GROUP BY discente.ID_GRAU_ACADEMICO ";
    	
    	Query q = getEntityManager().createNativeQuery(sql);
    	q.setParameter("idPrograma", idPrograma);
    	if (idIes > 0)
    		q.setParameter("idIes", idIes);

    	if (ano > 0)
    		q.setParameter("ano", ano);
    	
    	Map<String, Integer> mapa = new HashMap<>();
    	List<Object[]> lista = q.getResultList();
    	
    	for (Object[] obj : lista){
    		mapa.put(GrauAcademico.getDescricao(parseLong(obj[0])), parseInteger(obj[1]));
    	}
    	
    	return mapa;
    }

    public Map<Long, Date> findMapIdEgressoDataTitulacao(List<Long> idsEgresso){

        String sql =    " select distinct egresso.id_egresso, prod.dt_producao " +
                        " from PPG_ONLINE.egresso egresso " +
                        " inner join ppg_online.trabalho_conclusao trab on trab.ID_TRABALHO_CONCLUSAO = egresso.id_trabalho_conclusao " +
                        " inner join ppg_online.producao prod on prod.ID_PRODUCAO_INTELECTUAL = trab.id_trabalho_conclusao " +
                        " WHERE " +  SQLUtil.gerarStringIn("egresso.id_egresso",idsEgresso);



        Query q = getEntityManager().createNativeQuery(sql);

        Map<Long, Date> mapa = new HashMap<>();

        List<Object[]> lista = q.getResultList();

        for (Object[] obj : lista){
            mapa.put(parseLong(obj[0]), parseDate(obj[1]));
        }

        return mapa;
    }
    
    public String findGrauEgressoByRelacionamento(Long idRelacionamento){

    String sql =    " SELECT grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO " + 
    		"  FROM corporativo.relacionamento_pessoa rel " + 
    		"	JOIN corporativo.papel_pessoa sub ON sub.id_papel_pessoa = rel.id_sub_papel " + 
    		"	JOIN corporativo.pessoa p ON sub.id_pessoa = p.id_pessoa " + 
    		"  JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " + 
    		"  JOIN PPG_ONLINE.DISCENTE dis ON dis.ID_DISCENTE = egresso.ID_DISCENTE " + 
    		"  JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = dis.ID_GRAU_ACADEMICO " + 
    		"  WHERE rel.ID_RELACIONAMENTO = :idRelacionamento" ;

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idRelacionamento", idRelacionamento);

        List<Object[]> lista = q.getResultList();
        long id = 0;
        String grau = null;
        
        for (Object[] obj : lista){
            int i =0;
            id = parseLong(obj[i++]);
            grau =  parseString(obj[i++]);
        }

        return grau;
    }


}
