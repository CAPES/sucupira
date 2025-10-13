package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PosDocDao extends GenericDao {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static final long serialVersionUID = -477685831216724059L;

	public PosDoc findPosDoc(Integer ano, Long idPosDoc, Long idPessoa, Long idIes, Long idPrograma, String nomePosDoc, Long idRelacionamento) {
        List<PosDoc> listaPosDoc = findGeral(ano, idPosDoc, idPessoa, idIes, idPrograma, nomePosDoc, idRelacionamento, null);

        if (ValidatorUtil.isNotEmpty(listaPosDoc))
            return listaPosDoc.get(0);
        return null;
    }
	
	public long findQuantitativoPosDoc(long ano, long idIes, long idPrograma){
		
		String sql = " SELECT count(distinct posdoc.id_pos_doc) " + 
					 " FROM PPG_ONLINE.POS_DOC posdoc " + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = posdoc.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
					 " JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posdoc.ID_POS_DOC " + 
					 " WHERE progIes.ID_PROGRAMA = :idPrograma " +
					 " AND progIes.ID_INSTITUICAO_ENSINO = :idIes " +
					 " AND (extract(YEAR FROM vinculo.DH_INICIO) <= :ano AND ( " + 
					 "                        	vinculo.DH_FIM is null OR extract(YEAR FROM vinculo.DH_FIM)>= :ano) " +
					 "							)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
    	q.setParameter("idIes", idIes);
    	q.setParameter("ano", ano);
    	
    	Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
		
	}

    public List<PosDoc> findGeral(Integer ano, Long idPosDoc, Long idPessoa, Long idIes, Long idPrograma, String nomePosDoc, Long idRelacionamento, PaginacaoListagem paginacao) {

        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean whereIdPosDoc = ValidatorUtil.isNotEmpty(idPosDoc) ? true : false;
        boolean whereIdPessoa = ValidatorUtil.isNotEmpty(idPessoa) ? true : false;
        boolean whereIdIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
        boolean whereIdPrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
        boolean whereNomePosDoc = ValidatorUtil.isNotEmpty(nomePosDoc) ? true : false;
        boolean whereIdRelacionamento = ValidatorUtil.isNotEmpty(idRelacionamento) ? true : false;

        String select = " SELECT " +
                " posDoc.ID_POS_DOC, vinculo.dh_inicio, vinculo.dh_fim, " +
                " iesOrigem.ID_INSTITUICAO_ENSINO, pessoaIesOrigem.NM_PESSOA AS NM_IES, iesOrigem.SG_INSTITUICAO_ENSINO, " +
                " rel.ID_RELACIONAMENTO, " +
                " subPessoa.ID_PESSOA, subPessoa.NM_PESSOA AS NM_POS_DOC, " +
                " subPessoaFisica.DT_NASCIMENTO, subPessoaFisica.TP_GENERO, pais.NM_PAIS, pais.nm_nacionalidade," +
                " programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, areaAva.NM_AREA_AVALIACAO, " +
                " IES.ID_INSTITUICAO_ENSINO AS idIesCadastro, PESSOA_IES.NM_PESSOA as nmIesCadastro, IES.SG_INSTITUICAO_ENSINO as sgIesCadastro, " +
                " orcid.ds_identificador_registrado as orcid ";

        String sql = " FROM PPG_ONLINE.POS_DOC posDoc " +
        		"   INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = POSDOC.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
        		"	LEFT JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON posDoc.id_pos_doc = vinculo.id_pos_doc " +
                "   LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesOrigem ON iesOrigem.ID_INSTITUICAO_ENSINO = posDoc.ID_INSTITUICAO_ENSINO_ORIGEM " +
                "   LEFT JOIN CORPORATIVO.PESSOA pessoaIesOrigem ON pessoaIesOrigem.ID_PESSOA = iesOrigem.ID_INSTITUICAO_ENSINO " +
                "   JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = posDoc.ID_RELACIONAMENTO " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL " +
                "   JOIN CORPORATIVO.PESSOA superPessoa ON superPessoa.ID_PESSOA = superPapel.ID_PESSOA " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
                "   JOIN CORPORATIVO.PESSOA subPessoa ON subPessoa.ID_PESSOA = subPapel.ID_PESSOA " +
                "   JOIN CORPORATIVO.PESSOA_FISICA subPessoaFisica ON subPessoa.ID_PESSOA = subPessoaFisica.ID_PESSOA_FISICA " +
                " 	LEFT JOIN CORPORATIVO.pais pais on subPessoa.id_pais = pais.id_pais " +
                "   JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = posDoc.ID_PROGRAMA " +
                "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON programa.ID_AREA_CONHECIMENTO_ATUAL = areaCon.ID_AREA_CONHECIMENTO " + 
                "	JOIN CORPORATIVO.AREA_AVALIACAO areaAva ON areaCon.ID_AREA_AVALIACAO = areaAva.ID_AREA_AVALIACAO " +
                "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = posDoc.ID_PROGRAMA_INSTITUICAO_ENSINO " +
                "	JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PIES.ID_INSTITUICAO_ENSINO " +
                "   JOIN CORPORATIVO.PESSOA PESSOA_IES ON PESSOA_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " +
                "   LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ORCID ON (ORCID.ID_PESSOA = SUBPESSOA.ID_PESSOA AND ORCID.ID_TIPO_IDENTIFICADOR = :idTipoDocumentoORCID) " +
                " WHERE 1 = 1";

        if (whereAno) {
            sql += " AND EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
                    " AND ( " +
                    "   vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano " +
                    " ) ";
        }

        if (whereIdPosDoc)
            sql += " AND posDoc.ID_POS_DOC = :idPosDoc ";

        if (whereIdPessoa)
            sql += " AND subPessoa.ID_PESSOA = :idPessoa ";

        if (whereIdIes)
        	sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			    	   "      OR SUPERPAPEL.ID_PESSOA = :idIes) ";

        if (whereIdPrograma)
            sql += " AND programa.ID_PROGRAMA = :idPrograma ";

        if (whereNomePosDoc)
            sql += " AND " + SQLUtil.gerarLikeSemAcentos("subPessoa.NM_PESSOA", ":nomePosDoc") + " ";

        if (whereIdRelacionamento)
            sql += " AND rel.ID_RELACIONAMENTO = :idRelacionamento ";

        sql += " ORDER BY subPessoa.NM_PESSOA, vinculo.DH_INICIO DESC, pessoaIesOrigem.NM_PESSOA, programa.NM_PROGRAMA";

        Query q = getEntityManager().createNativeQuery(select + sql);
        q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
        
        if (whereAno)
            q.setParameter("ano", ano);

        if (whereIdPosDoc)
            q.setParameter("idPosDoc", idPosDoc);

        if (whereIdPessoa)
            q.setParameter("idPessoa", idPessoa);

        if (whereIdIes)
            q.setParameter("idIes", idIes);

        if (whereIdPrograma)
            q.setParameter("idPrograma", idPrograma);

        if (whereNomePosDoc)
            q.setParameter("nomePosDoc", "%" + nomePosDoc.toUpperCase() + "%");

        if (whereIdRelacionamento)
            q.setParameter("idRelacionamento", idRelacionamento);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT posDoc.ID_POS_DOC) " + sql);
            count.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

            if (whereAno)
                count.setParameter("ano", ano);

            if (whereIdPosDoc)
                count.setParameter("idPosDoc", idPosDoc);

            if (whereIdPessoa)
                count.setParameter("idPessoa", idPessoa);

            if (whereIdIes)
                count.setParameter("idIes", idIes);

            if (whereIdPrograma)
                count.setParameter("idPrograma", idPrograma);

            if (whereNomePosDoc)
                count.setParameter("nomePosDoc", "%" + nomePosDoc.toUpperCase() + "%");

            if (whereIdRelacionamento)
                count.setParameter("idRelacionamento", idRelacionamento);

            paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<PosDoc> listaPosDoc = new ArrayList<>();
        List<Long> ids = new ArrayList<>();

        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0 ;

            PosDoc posDoc = new PosDoc();
            posDoc.setId(parseLong(obj[i++]));

            // Se o PosDoc já tiver sido adicionado, não adicionar novamente
            // Isso foi feito pois a consulta pode trazer mais de um registro pro mesmo pos-doc, caso ele tenha dois vínculos no ano consultado
            if (!ids.contains(posDoc.getId())){
            	ids.add(posDoc.getId());
            	
            	posDoc.setVinculoAtual(new PosDocVinculo());
            	posDoc.getVinculoAtual().setDataInicio(parseDate(obj[i++]));
                posDoc.getVinculoAtual().setDataFim(parseDate(obj[i++]));
	            InstituicaoEnsino iesOrigem = new InstituicaoEnsino();
	            iesOrigem.setId(parseLong(obj[i++]));
	            iesOrigem.setNmPessoa(parseString(obj[i++]));
	            iesOrigem.setSgInstituicaoEnsino(parseString(obj[i++]));
	            posDoc.setInstituicaoEnsinoOrigem(iesOrigem);
	
	            posDoc.getRelacionamentoPessoa().setId(parseLong(obj[i++]));
	            posDoc.getPessoa().setId(parseLong(obj[i++]));
	            posDoc.getPessoa().setNmPessoa(parseString(obj[i++]));
	            posDoc.getPessoaFisica().setDtNascimento(parseDate(obj[i++]));
	            posDoc.getPessoaFisica().setTpGenero(parseString(obj[i++]));
	            posDoc.getPessoa().setPais(new Pais());
	            posDoc.getPessoa().getPais().setNmPais(parseString(obj[i++]));
	            posDoc.getPessoa().getPais().setNmNacionalidade(parseString(obj[i++]));
	            	
	            posDoc.getPrograma().setId(parseLong(obj[i++]));
	            posDoc.getPrograma().setNome(parseString(obj[i++]));
	            posDoc.getPrograma().setCodigo(parseString(obj[i++]));
	            posDoc.getPrograma().setAreaConhecimento(new AreaConhecimento());
	            posDoc.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
	            posDoc.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
	            
	            InstituicaoEnsino iesCadastro = new InstituicaoEnsino();
	            iesCadastro.setId(parseLong(obj[i++]));
	            iesCadastro.setNmPessoa(parseString(obj[i++]));
	            iesCadastro.setSgInstituicaoEnsino(parseString(obj[i++]));
	            posDoc.getProgramaInstituicaoEnsino().setInstituicaoEnsino(iesCadastro);
	
	            String irOrcid = (String)obj[i++];
	            if (ValidatorUtil.isNotEmpty(irOrcid)) {
	            	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
	            	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
	            	orcid.setNumeroIdentificadorRegistrado(irOrcid);
	            	if (posDoc.getPessoaFisica().getIdentificadoresRegistrados() == null) {
	            		posDoc.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
	            	}
	            	posDoc.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
	            }
	            
	            listaPosDoc.add(posDoc);
            }
        }

        return listaPosDoc;
    }
    
    public List<PosDoc> findByPessoaProgramaAno(Integer ano, Long idPosDoc, Long idPessoa, Long idIes, Long idPrograma, String nomePosDoc, Long idRelacionamento, Date dataConsulta, boolean trazerInativos) {

        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean whereIdPosDoc = ValidatorUtil.isNotEmpty(idPosDoc) ? true : false;
        boolean whereIdPessoa = ValidatorUtil.isNotEmpty(idPessoa) ? true : false;
        boolean whereIdIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
        boolean whereIdPrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
        boolean whereNomePosDoc = ValidatorUtil.isNotEmpty(nomePosDoc) ? true : false;
        boolean whereIdRelacionamento = ValidatorUtil.isNotEmpty(idRelacionamento) ? true : false;
        boolean whereDataConsulta = ValidatorUtil.isNotEmpty(dataConsulta) ? true : false;

        String select = " SELECT " +
                " posDoc.ID_POS_DOC, vinculo.dh_inicio, vinculo.dh_fim, " +
                " iesOrigem.ID_INSTITUICAO_ENSINO, pessoaIesOrigem.NM_PESSOA AS NM_IES, iesOrigem.SG_INSTITUICAO_ENSINO, " +
                " rel.ID_RELACIONAMENTO, " +
                " subPessoa.ID_PESSOA, subPessoa.NM_PESSOA AS NM_POS_DOC, " +
                " programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
                " posDoc.id_programa_instituicao_ensino, ies.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO_POS_DOC, ies.SG_INSTITUICAO_ENSINO AS SG_INSTITUICAO_ENSINO_POS_DOC";

        String sql = " FROM PPG_ONLINE.POS_DOC posDoc " +
        		"	LEFT JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON posDoc.id_pos_doc = vinculo.id_pos_doc " +
                "   LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesOrigem ON iesOrigem.ID_INSTITUICAO_ENSINO = posDoc.ID_INSTITUICAO_ENSINO_ORIGEM " +
				"   JOIN ppg_gestao.programa_instituicao_ensino pies ON posDoc.id_programa_instituicao_ensino = pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				"   JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO  " +			    		
                "   LEFT JOIN CORPORATIVO.PESSOA pessoaIesOrigem ON pessoaIesOrigem.ID_PESSOA = iesOrigem.ID_INSTITUICAO_ENSINO " +
                "   JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = posDoc.ID_RELACIONAMENTO " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL " +
                "   JOIN CORPORATIVO.PESSOA superPessoa ON superPessoa.ID_PESSOA = superPapel.ID_PESSOA " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
                "   JOIN CORPORATIVO.PESSOA subPessoa ON subPessoa.ID_PESSOA = subPapel.ID_PESSOA " +
                "   JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = posDoc.ID_PROGRAMA " +
                " WHERE 1 = 1 ";

        if(!trazerInativos){
        	if (whereAno) {
        		sql += " AND EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
                    " AND ( " +
                    "   vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano " +
                    " ) ";
        	}else if(whereDataConsulta){
        		sql += " AND vinculo.DH_INICIO <= :dataConsulta " +
                    " AND ( " +
                    "   vinculo.DH_FIM IS NULL OR " +
                    " vinculo.DH_FIM >= :dataConsulta " +
                    " ) ";
        	}
        }

        if (whereIdPosDoc)
            sql += " AND posDoc.ID_POS_DOC = :idPosDoc ";

        if (whereIdPessoa)
            sql += " AND subPessoa.ID_PESSOA = :idPessoa ";

        if (whereIdIes)
            sql += " AND superPapel.ID_PESSOA = :idIes ";

        if (whereIdPrograma)
            sql += " AND programa.ID_PROGRAMA = :idPrograma ";

        if (whereNomePosDoc)
            sql += " AND " + SQLUtil.gerarLikeSemAcentos("subPessoa.NM_PESSOA", ":nomePosDoc") + " ";

        if (whereIdRelacionamento)
            sql += " AND rel.ID_RELACIONAMENTO = :idRelacionamento ";

        sql += " ORDER BY vinculo.dh_inicio desc, pessoaIesOrigem.NM_PESSOA, programa.NM_PROGRAMA, subPessoa.NM_PESSOA ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        if (whereIdPosDoc)
            q.setParameter("idPosDoc", idPosDoc);

        if (whereIdPessoa)
            q.setParameter("idPessoa", idPessoa);

        if (whereIdIes)
            q.setParameter("idIes", idIes);

        if (whereIdPrograma)
            q.setParameter("idPrograma", idPrograma);

        if (whereNomePosDoc)
            q.setParameter("nomePosDoc", "%" + nomePosDoc.toUpperCase() + "%");

        if (whereIdRelacionamento)
            q.setParameter("idRelacionamento", idRelacionamento);

        if(!trazerInativos){
        	if (whereAno)
                q.setParameter("ano", ano);
			else if(whereDataConsulta)
				q.setParameter("dataConsulta", dataConsulta);
		}
        
        List<PosDoc> listaPosDoc = new ArrayList<>();
        List<Long> ids = new ArrayList<>();

		@SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        
        for (Object[] obj : lista) {
            int i = 0 ;

            PosDoc posDoc = new PosDoc();
            posDoc.setId(parseLong(obj[i++]));

            // Se o PosDoc já tiver sido adicionado, não adicionar novamente
            // Isso foi feito pois a consulta pode trazer mais de um registro pro mesmo pos-doc, caso ele tenha dois vínculos no ano consultado
            if (!ids.contains(posDoc.getId())){
            	ids.add(posDoc.getId());
            	posDoc.setVinculoAtual(new PosDocVinculo());
    			posDoc.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());            	
            	
            	posDoc.getVinculoAtual().setDataInicio(parseDate(obj[i++]));
                posDoc.getVinculoAtual().setDataFim(parseDate(obj[i++]));
	            InstituicaoEnsino iesOrigem = new InstituicaoEnsino();
	            iesOrigem.setId(parseLong(obj[i++]));
	            iesOrigem.setNmPessoa(parseString(obj[i++]));
	            iesOrigem.setSgInstituicaoEnsino(parseString(obj[i++]));
	
	            posDoc.getRelacionamentoPessoa().setId(parseLong(obj[i++]));
	            posDoc.getPessoa().setId(parseLong(obj[i++]));
	            posDoc.getPessoa().setNmPessoa(parseString(obj[i++]));
	
	            posDoc.getPrograma().setId(parseLong(obj[i++]));
	            posDoc.getPrograma().setNome(parseString(obj[i++]));
	            posDoc.getPrograma().setCodigo(parseString(obj[i++]));
	            
    			posDoc.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
    			posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());			
    			posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);			
	            
	            listaPosDoc.add(posDoc);
            }
        }

        return listaPosDoc;
    }


    public Map<Long, PosDoc> findByRelacionamentoPrograma(Collection<Long> idsRelacionamentos, long idPrograma, Integer ano) {
        String sql = " SELECT RP.ID_RELACIONAMENTO, " + 
        			 "        PD.ID_POS_DOC " +
                     "   FROM PPG_ONLINE.POS_DOC PD " +
                     "        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = PD.ID_RELACIONAMENTO " +
                     "	      INNER JOIN PPG_ONLINE.POS_DOC_VINCULO V ON PD.id_pos_doc = V.id_pos_doc " +
                     "  WHERE PD.ID_PROGRAMA = :idPrograma " +
                     "    AND " + SQLUtil.gerarStringIn("RP.ID_RELACIONAMENTO", idsRelacionamentos) +
                     "    AND EXTRACT(YEAR FROM V.DH_INICIO) <= :ano " +
                     "    AND (V.DH_FIM IS NULL OR EXTRACT(YEAR FROM V.DH_FIM) >= :ano ) ";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idPrograma", idPrograma);
        q.setParameter("ano", ano);
        
        Map<Long, PosDoc> mapaPosDoc = new HashMap<>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            mapaPosDoc.put(parseLong(obj[0]), new PosDoc(parseLong(obj[1])));
        }

        return mapaPosDoc;
    }

    public int findQtdByProgramaAno(int ano, long idPrograma) {
        List<PosDoc> listaPosDocs = findGeral(ano, null, null, null, idPrograma, null, null, null);
        return listaPosDocs.size();
    }
    
    public int findQtdByProgramaAnoIes(int ano, long idPrograma, long idIes) {
        List<PosDoc> listaPosDocs = findGeral(ano, null, null, idIes, idPrograma, null, null, null);
        return listaPosDocs.size();
    }

    public boolean isPosDocVigenteNaData(long idPrograma, long idRelacionamento, Date dataInicio, Date dataFim) {
		StringBuilder sql = new StringBuilder()
				.append(" SELECT COUNT(*) ")
				.append("   FROM PPG_ONLINE.POS_DOC PD ")
				.append("        INNER JOIN PPG_ONLINE.POS_DOC_VINCULO PDV ON PDV.ID_POS_DOC = PD.ID_POS_DOC ")
				.append("  WHERE 1 = 1 ")
				.append("    AND PD.ID_PROGRAMA = :idPrograma ")
				.append("    AND PD.ID_RELACIONAMENTO = :idRelacionamento ")
				.append("    AND (PDV.DH_FIM IS NULL AND PDV.DH_INICIO <= :dataInicio ") 
				.append("         OR PDV.DH_FIM IS NOT NULL AND :dataInicio BETWEEN PDV.DH_INICIO AND PDV.DH_FIM ");
		
		if (dataFim != null) {
			sql.append(" AND :dataFim BETWEEN PDV.DH_INICIO AND PDV.DH_FIM ");
		}
		
		sql.append(" ) ");

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("dataInicio", dataInicio);
		if (dataFim != null) {
			q.setParameter("dataFim", dataFim);
		}
		return parseLong(q.getSingleResult()) > 0;
	}

    /**
     * Busca um registro de Pós-Doutorado com base na combinação do ID da Pessoa Física
     * e o ID do Programa de Pós-Graduação.
     *
     * A entidade PosDoc representa a existência de um vínculo (passado ou presente)
     * entre uma pessoa e um programa, portanto, só deve haver um registro por essa combinação.
     *
     * @param idPessoa O ID da Pessoa Física (PessoaFisica).
     * @param idPrograma O ID do Programa (Programa).
     * @return A entidade {@link PosDoc} correspondente, ou {@code null} se não for encontrada.
     */
    public PosDoc findByPessoaPrograma(Long idPessoa, Long idPrograma) {

        String jpql = "SELECT pd FROM PosDoc pd " +
                "WHERE pd.relacionamentoPessoa.subPapel.pessoa.id = :idPessoa " +
                "AND pd.programa.id = :idPrograma";

        TypedQuery<PosDoc> query = getEntityManager().createQuery(jpql, PosDoc.class);
        query.setParameter("idPessoa", idPessoa);
        query.setParameter("idPrograma", idPrograma);

        List<PosDoc> resultados = query.getResultList();

        if (resultados == null || resultados.isEmpty()) {
            return null;
        }
        PosDoc pd = resultados.get(0);

            if (pd != null) {
                lazyLoadRelacionamentos(pd);
            }

        if (resultados.isEmpty()) {
            return null;
        } else {
            if (resultados.size() > 1) {
                 log.warn("Encontrado mais de um registro de PosDoc para a pessoa {} e programa {}", idPessoa, idPrograma);
            }
            return resultados.get(0);
        }
    }

    public  void lazyLoadRelacionamentos(PosDoc pd) {
        pd.getPessoa().getEnderecosFisicos().size();
        pd.getPessoa().getTelefones().size();
        pd.getPessoa().getEnderecosURL().size();
        pd.getPessoa().getEmails().size();
        pd.getPessoaFisica().getNomesAbreviados().size();
        pd.getPessoa().getCorreioEletronico();
    }


}

