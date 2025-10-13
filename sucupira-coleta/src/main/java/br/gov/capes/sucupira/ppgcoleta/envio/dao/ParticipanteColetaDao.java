package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas dos participantes externos no envio do 
 * coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class ParticipanteColetaDao extends GenericDao{
	
	private static final long serialVersionUID = 6766501775144062305L;

	public List<ParticipanteProgramaIes> findGeral(int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(null, ano, idPrograma, idInstituicaoEnsino);
		return buildListResultadoFindGeral(lista);
	}

	/*
	    Este método retorna os participantes dos projetos que estão ligados a produções coletadas.
	 */
    public  List<ParticipanteProgramaIes> findParticipanteProgIesProjetosAssociadosProducaoColetada(long idPrograma, int ano) throws SQLException {
        String sql = "	 " +
                " SELECT DISTINCT partProgIes.id_participante_ppg_ies, " +
                " programaIes.id_programa_instituicao_ensino, ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
                " COALESCE(ies_origem.id_instituicao_ensino, 0), COALESCE(ies_origem.sg_instituicao_ensino, ''), " +
                " COALESCE(pessoa_ies_origem.nm_pessoa, ''), " +
                " COALESCE(pais_ies_origem.id_pais, 0), COALESCE(pais_ies_origem.nm_pais, ''), " +

                " rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
                " sub_papel.id_papel_pessoa, sub_papel.id_tipo_papel, " +
                " super_papel.id_pessoa as id_pessoa_ies, " +
                " pessoa.id_pessoa, pessoa.nm_pessoa, " +
                " pessoa_fisica.dt_nascimento, pessoa_fisica.tp_genero, " +
                " COALESCE(pais.id_pais,0), COALESCE(pais.nm_pais,''), " +
                " orcid.ds_identificador_registrado as orcid " +

                " FROM  ppg_online.producao producao " +
                " inner join ppg_online.projeto_pesquisa projeto on projeto.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
                " inner join ppg_online.membro_projeto mp on mp.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
                " inner join corporativo.relacionamento_pessoa rel_pessoa on rel_pessoa.id_relacionamento = mp.id_relacionamento " +

                " inner JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
                " inner JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
                " inner JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
                " inner JOIN corporativo.pessoa_fisica pessoa_fisica ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " +
                " LEFT JOIN CORPORATIVO.pais pais ON pais.id_pais = pessoa.id_pais " +


                " inner join ppg_online.participante_ppg_ies partProgIes on partProgIes.id_relacionamento = rel_pessoa.id_relacionamento  "+
                " inner JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
                " inner JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = programaIes.id_instituicao_ensino " +

                //IES ORIGEM
                " LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
                " LEFT JOIN corporativo.pessoa pessoa_ies_origem ON ies_origem.id_instituicao_ensino = pessoa_ies_origem.id_pessoa " +
                " LEFT JOIN corporativo.pais pais_ies_origem ON pessoa_ies_origem.id_pais = pais_ies_origem.id_pais " +
                
				" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +


                "WHERE producao.dh_exclusao IS NULL " +
                "AND producao.id_projeto_pesquisa IS NOT NULL " +
                "AND producao.id_programa = :idPrograma " +
                "AND partProgIes.id_programa = :idPrograma " +
                "AND Extract( year FROM producao.dt_producao) = :ano " +
                "AND producao.id_tp_producao <> :trabalhoConclusao ";

        sql += " ORDER BY 1 DESC";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("ano", ano);
        q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);


        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        return buildListResultadoFindGeral(lista);

    }

	
	public Map<RelacionamentoPessoa, ParticipanteProgramaIes> findGeral(Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(null, ano, idPrograma, idInstituicaoEnsino);
		return buildMapResultadoFindGeral(lista);
	}
	
	private List<Object[]> consultarGeral(Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		String sql = 	" SELECT DISTINCT partProgIes.id_participante_ppg_ies, " +
						" programaIes.id_programa_instituicao_ensino, ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" COALESCE(ies_origem.id_instituicao_ensino, 0), COALESCE(ies_origem.sg_instituicao_ensino, ''), " +
						" COALESCE(pessoa_ies_origem.nm_pessoa, ''), " +
						" COALESCE(pais_ies_origem.id_pais, 0), COALESCE(pais_ies_origem.nm_pais, ''), " +
						
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
						" sub_papel.id_papel_pessoa, sub_papel.id_tipo_papel, " +
						" super_papel.id_pessoa as id_pessoa_ies, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, " +
						" pessoa_fisica.dt_nascimento, pessoa_fisica.tp_genero, " +
						" COALESCE(pais.id_pais,0), COALESCE(pais.nm_pais,''), " +
						" orcid.ds_identificador_registrado as orcid " +
						
						" FROM ppg_online.participante_ppg_ies partProgIes " +
						
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = partProgIes.id_relacionamento " +
						" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
						" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " +
						" LEFT JOIN CORPORATIVO.pais pais ON pais.id_pais = pessoa.id_pais " +
						
						//Programa Instituição de Ensino e Tipo de Participação
						" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = programaIes.id_instituicao_ensino " +
						" LEFT JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart on tpPart.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " +
						
						//IES ORIGEM
						" LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_origem ON ies_origem.id_instituicao_ensino = pessoa_ies_origem.id_pessoa " +
						" LEFT JOIN corporativo.pais pais_ies_origem ON pessoa_ies_origem.id_pais = pais_ies_origem.id_pais " +
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
						
						" WHERE programaIes.id_programa = :idPrograma ";
						



		if(ano > 0) {

		    sql += " AND ( " +
                    "	tpPart.ID_TP_PART_PARTICIPANTE IS NULL " +
                    "	OR ( " +
                    "		EXTRACT(YEAR FROM tpPart.dh_inicio) <= :ano " +
                    "		AND (tpPart.dh_fim IS NULL " +
                    "			OR EXTRACT(YEAR FROM tpPart.dh_fim) >= :ano " +
                    "		) " +
                    " 	) " +
                    " ) ";

        }
		
		if(idInstituicaoEnsino > 0){
			sql += " AND programaIes.id_instituicao_ensino = :idInstituicaoEnsino ";
		}
		
		if(isNotEmpty(idsRelacionamento)){
			sql += " AND " + SQLUtil.gerarStringIn("rel_pessoa.id_relacionamento", idsRelacionamento);
		}
						
		sql += " ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		q.setParameter("idPrograma", idPrograma);

		if(ano > 0) {
            q.setParameter("ano", ano);
        }

		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		return lista;
	}
	
	/**
	 * Monta o resultado do findGeral em forma de lista
	 * @param lista
	 * @return
	 */
	public List<ParticipanteProgramaIes> buildListResultadoFindGeral(Collection<Object[]> lista){
		List<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();

		for (Object[] obj : lista) {
			ParticipanteProgramaIes p = buildParticipanteFindGeral(obj);
			participantes.add(p);
		}
		
		return participantes;
	}
	
	/**
	 * Monta o resultado do findGeral em forma de Map do relacionamento
	 * @param lista
	 * @return
	 */
	private Map<RelacionamentoPessoa, ParticipanteProgramaIes> buildMapResultadoFindGeral(List<Object[]> lista) {
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> participantes = new HashMap<RelacionamentoPessoa, ParticipanteProgramaIes>();

		for (Object[] obj : lista) {
			ParticipanteProgramaIes p = buildParticipanteFindGeral(obj);
			participantes.put(p.getRelacionamentoPessoa(), p);
		}
		
		return participantes;
	}

	/**
	 * Monta o obj do participante externo do findGeral
	 * @param obj
	 * @return
	 */
	private ParticipanteProgramaIes buildParticipanteFindGeral(Object[] obj) {
		int j = 0;
		
		ParticipanteProgramaIes p = new ParticipanteProgramaIes();
		p.setRelacionamentoPessoa(new RelacionamentoPessoa());
		p.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa());
		p.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
		p.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
		
		p.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());
		p.getInstituicaoEnsinoOrigem().setPais(new Pais());
		
		p.setId(((BigDecimal)obj[j++]).longValue());

		p.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));
		p.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));
		p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
		
		p.getInstituicaoEnsinoOrigem().setId(((BigDecimal)obj[j++]).longValue());
		p.getInstituicaoEnsinoOrigem().setSgInstituicaoEnsino((String)obj[j++]);
		p.getInstituicaoEnsinoOrigem().setNmPessoa((String)obj[j++]);
		p.getInstituicaoEnsinoOrigem().getPais().setId(((BigDecimal)obj[j++]).longValue());
		p.getInstituicaoEnsinoOrigem().getPais().setNmPais((String)obj[j++]);
		
		p.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
		p.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));

		p.getRelacionamentoPessoa().getSubPapel().setId(((BigDecimal)obj[j++]).longValue());
		p.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[j++]).longValue()));
		
		p.getRelacionamentoPessoa().getSuperPapel().setPessoa(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));

		p.getRelacionamentoPessoa().getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
		p.getRelacionamentoPessoa().getPessoaFisica().setNmPessoa((String)obj[j++]);
		p.getRelacionamentoPessoa().getPessoaFisica().setDtNascimento((Date)obj[j++]);
		p.getRelacionamentoPessoa().getPessoaFisica().setTpGenero((String)obj[j++]);
		p.getRelacionamentoPessoa().getPessoaFisica().setPais(new Pais(((BigDecimal)obj[j++]).longValue()));
		p.getRelacionamentoPessoa().getPessoaFisica().getPais().setNmPais((String)obj[j++]);
		
		String irOrcid = (String) obj[j++];
        if (ValidatorUtil.isNotEmpty(irOrcid)) {
        	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
        	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
        	orcid.setNumeroIdentificadorRegistrado(irOrcid);
        	if (p.getPessoaFisica().getIdentificadoresRegistrados() == null) {
        		p.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
        	}
        	p.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
        }
		
		return p;
	}
	
	/**
	 * Responsável por recuperar todas as pessoas dos discentes que também são 
	 * {@link ParticipanteProgramaIes} no mesmo {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> findDatasPrograma(Collection<Long> idsParticipante){
		
		String sql = 	" SELECT DISTINCT tpPart.ID_PARTICIPANTE_PPG_IES, tpPart.dh_inicio, tpPart.dh_fim " +
					 	" FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart " +
						" WHERE " + SQLUtil.gerarStringIn("tpPart.ID_PARTICIPANTE_PPG_IES", idsParticipante) +
						" ORDER BY tpPart.ID_PARTICIPANTE_PPG_IES, tpPart.dh_inicio "; 
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> mapa = new HashMap<ParticipanteProgramaIes, List<Pair<Date, Date>>>();
		
		for(Object[] obj : lista){
			
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes(parseLong(obj[i++]));
			
			if(!mapa.containsKey(participante)){
				mapa.put(participante, new ArrayList<Pair<Date, Date>>());
			}
			
			mapa.get(participante).add(new Pair<Date, Date>(parseDate(obj[i++]), parseDate(obj[i++])));
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar todas as pessoas dos discentes que também são 
	 * {@link ParticipanteProgramaIes} no mesmo {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Pessoa, List<Pair<Date, Date>>> findParticipanteExternos(Collection<Long> idsPessoa, long idPrograma, int ano){
		
		String sql = " SELECT DISTINCT papel.id_pessoa, tpPart.dh_inicio, tpPart.dh_fim " +
					 " FROM corporativo.papel_pessoa papel " +
				
					" JOIN corporativo.relacionamento_pessoa rel on rel.id_sub_papel = papel.id_papel_pessoa " +
					" JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = rel.id_relacionamento " +
					
					" JOIN ppg_online.participante_ppg_ies partProgIes on partProgIes.id_relacionamento = rel.id_relacionamento " +
					" JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart on tpPart.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " +
	
					
					" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON (partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino) " + 
					
					" WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa",idsPessoa) +
					" AND programaIes.id_programa = :idPrograma " +
					" AND ocorrencia.dt_fim_relacionamento IS NULL " +
					
					" AND (" +
					" 	EXTRACT(YEAR FROM tpPart.dh_inicio) <= :ano " +
					"	AND (tpPart.dh_fim IS NULL OR EXTRACT(YEAR FROM tpPart.dh_fim) >= :ano) " + 
					" ) "; 
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Pessoa, List<Pair<Date, Date>>> mapa = new HashMap<Pessoa, List<Pair<Date, Date>>>();
		
		for(Object[] obj : lista){
			
			Pessoa pessoa = new PessoaFisica(parseLong(obj[0]));
			Date dtInicial = (Date)obj[1];
			Date dtFinal = (Date)obj[2];
			
			if(!mapa.containsKey(pessoa)){
				List<Pair<Date, Date>> lista2 = new ArrayList<Pair<Date, Date>>();
				lista2.add(new Pair<Date, Date>(dtInicial, dtFinal));
				mapa.put(pessoa, lista2);
				
			}else{
				mapa.get(pessoa).add(new Pair<Date, Date>(dtInicial, dtFinal));
			}
		}
		
		return mapa;
	}
	
	/**
	 * Recupera alguns dados dos {@link ParticipanteProgramaIes} de acordo com o 
	 * {@link Programa} para exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ParticipanteProgramaIes> findViewByPrograma(long idPrograma, int ano){
		
		String sql = 	"SELECT partProgIes.id_participante_ppg_ies, partProgIes.id_relacionamento, " +
						"pessoa.nm_pessoa " +
		
						"FROM ppg_online.participante_ppg_ies partProgIes " +
						"JOIN corporativo.relacionamento_pessoa relPessoa " +
						"	ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						"JOIN corporativo.papel_pessoa papelPessoa " +
						"	ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						"JOIN corporativo.pessoa pessoa " +
						"	ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						"JOIN corporativo.relacionamento_ocorrencia relOcorrencia " +
						"	ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
						"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
						"	ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						
						" JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart on tpPart.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " +
						
						"WHERE programaIes.id_programa = :idPrograma " +
						"AND relOcorrencia.dt_fim_relacionamento IS NULL " +
					
						" AND (" +
						" 	EXTRACT(YEAR FROM tpPart.dh_inicio) <= :ano " +
						"	AND (tpPart.dh_fim IS NULL OR EXTRACT(YEAR FROM tpPart.dh_fim) >= :ano) " + 
						" ) " +
						" AND (" + getStringExistsAtividade("partProgIes", ano) +
						" OR (" + getStringExistsParticipacaoPosDoc("partProgIes", ano) + ") " +
						" )" +
						" ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();
		
		for (int i = 0; i < lista.size(); i++) {
			ParticipanteProgramaIes p = new ParticipanteProgramaIes();
			p.inicializaObjs();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			p.setId(((BigDecimal)obj[j++]).longValue());
			p.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
			p.getRelacionamentoPessoa().getPessoa().setNmPessoa((String)obj[j++]);
			
			if(!participantes.contains(p))
				participantes.add(p);
		}
		
		return participantes;
	}
	
	/**
	 * Recupera os {@link TipoParticipacao} de todos os {@link ParticipanteProgramaIes} 
	 * informados
	 * 
	 * @see ParticipanteExternoHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsParticipante
	 * @return
	 */
	public Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> findTiposParticipacao(Collection<Long> idsParticipante, int ano){
		
		String sql = 	" SELECT participanteProgramaIes.id_participante_ppg_ies, " +
						" tipoPartExt.ID_TP_PART_PARTICIPANTE, tipoPartExt.dh_inicio, tipoPartExt.dh_fim, " +
						" tipoPartExt.DS_USUARIO_ULTIMA_ALTERACAO, " +
						" tipoPart.id_tp_participacao, tipoPart.nm_tp_participacao, tipoPart.dh_fim as fimTipoPart " +
						
						" FROM ppg_online.tp_participacao_participante tipoPartExt " +
						
						" JOIN ppg_online.tp_participacao tipoPart ON tipoPartExt.id_tp_participacao = tipoPart.id_tp_participacao " +
						" JOIN ppg_online.participante_ppg_ies participanteProgramaIes ON tipoPartExt.id_participante_ppg_ies = participanteProgramaIes.id_participante_ppg_ies " +
						
						" WHERE (1=1) " +
                        " AND " + SQLUtil.gerarStringIn("participanteProgramaIes.id_participante_ppg_ies", idsParticipante) 		;


		if(ano > 0) {
		    sql +=  " AND ( " +
                    "			EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
                    "			AND (tipoPartExt.dh_fim IS NULL " +
                    "				OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano) " +
                    " ) ";
        }
		
		Query q = getEntityManager().createNativeQuery(sql);

        if(ano > 0) {
            q.setParameter("ano", ano);
        }


		
		Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> mapa = new HashMap<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			TipoParticipacaoParticipanteExterno tipo = new TipoParticipacaoParticipanteExterno();
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes(parseLong(obj[i++]));
			tipo.setId(parseLong(obj[i++]));
			tipo.setDataInicio((Date)obj[i++]);
			tipo.setDataFim((Date)obj[i++]);
			tipo.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			
			tipo.setTipoParticipacao(new TipoParticipacao(parseLong(obj[i++])));
			tipo.getTipoParticipacao().setNome((String)obj[i++]);
			tipo.getTipoParticipacao().setDataFim((Date)obj[i++]);
			
			if(!mapa.containsKey(participante)){
				mapa.put(participante, new ArrayList<TipoParticipacaoParticipanteExterno>());
			}
			
			if(!mapa.get(participante).contains(tipo)){
				mapa.get(participante).add(tipo);
			}
			
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ParticipanteProgramaIes} do programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		try {
			String sql = "SELECT COUNT(DISTINCT partProgIes.ID_PARTICIPANTE_PPG_IES) " +
					" FROM ppg_online.participante_ppg_ies partProgIes " +
					" JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart on tpPart.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " +
					
					//Relacionamento
					" JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
					" JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
					
					" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
					
					" WHERE programaIes.id_programa = :idPrograma " +
					" AND EXTRACT(YEAR FROM tpPart.dh_inicio) <= :ano " +
					" AND (" +
					"	tpPart.dh_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM tpPart.dh_fim) >= :ano" +
					" ) " +
					" AND ( " + getStringExistsAtividade("partProgIes", ano) +
					"   OR  " + getStringExistsParticipacaoPosDoc("partProgIes", ano) +
					" ) ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			
			Long qtdParticipantes = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdParticipantes;
		} catch (NoResultException e) {
			return 0;
		}
	}

	/**
	 * Retorna os Participantes que possuem participação no programa
	 * @param idsParticipante
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public Map<ParticipanteProgramaIes, Boolean> findExistenciaParticipacao(Collection<Long> idsParticipante, long idPrograma, int ano){
		String sql = 	" SELECT participante.ID_PARTICIPANTE_PPG_IES " +
						" FROM PPG_ONLINE.PARTICIPANTE_PPG_IES participante " +
						" WHERE " + SQLUtil.gerarStringIn("participante.ID_PARTICIPANTE_PPG_IES", idsParticipante) +
						" AND " + getStringExistsAtividade("participante", ano);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<ParticipanteProgramaIes, Boolean> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		for(Object obj : lista){
			mapa.put(new ParticipanteProgramaIes(parseLong(obj)), true);
		}
		
		return mapa;
	}
	
	/**
	 * Método que retorna uma string com a cláusula indicando se o participante externo possui um tipo de participação do tipo pós-doc
	 * @param participante
	 * @param ano
	 * @return
	 */
	public String getStringExistsParticipacaoPosDoc(String participante, int ano){
		return " EXISTS ( " +
				"     	SELECT 1 " +
				" 		FROM ppg_online.tp_participacao_participante tipoPartExt " +
				" 		JOIN ppg_online.tp_participacao tipoPart ON tipoPartExt.id_tp_participacao = tipoPart.id_tp_participacao " +
				" 		JOIN ppg_online.participante_ppg_ies participanteProgramaIes ON tipoPartExt.id_participante_ppg_ies = participanteProgramaIes.id_participante_ppg_ies " +
				" 		WHERE 1=1 " +
				" 		AND tipoPart.id_tp_participacao = "+TipoParticipacao.POS_DOC+
				" 		AND ( " +
				"			EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= "+ano+" " +
				"			AND (tipoPartExt.dh_fim IS NULL " +
				"				OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= "+ano+") " +
				" 		) " +
				" 		AND "+participante+".id_participante_ppg_ies = participanteProgramaIes.id_participante_ppg_ies " +
				" ) ";
	}
	
	/**
	 * Método que retorna uma string com a cláusula indicando se o participante possui atividade no ano passado como parâmetro.
	 * @param participante
	 * @param ano
	 * @return
	 */
	public String getStringExistsAtividade(String participante, int ano){
		return "  ( " +
				"   EXISTS ( " +
				" 		SELECT 1 " +
				" 		FROM PPG_ONLINE.MEMBRO_PROJETO membro " +
				" 		WHERE membro.ID_PARTICIPANTE_PPG_IES = "+participante+".ID_PARTICIPANTE_PPG_IES " +
				"		AND membro.ID_PROGRAMA = "+participante+".id_programa " +
				"		AND membro.id_relacionamento = "+participante+".id_relacionamento" +
				" 		AND EXTRACT(YEAR FROM membro.dt_inicio) <= "+ano+" " +
				" 		AND ( " +
				"       	membro.dt_fim IS NULL " +
				"     		OR EXTRACT(YEAR FROM membro.dt_fim) >= "+ano+" " +
				"     	) " +
				"   ) " +
				"   OR EXISTS ( " +
				"     	SELECT 1 " +
				"     	FROM PPG_ONLINE.DOCENTE_TURMA docente_turma " +
				"     	JOIN ppg_online.turma turma on turma.id_turma = docente_turma.id_turma " +
				"     	WHERE turma.an_turma = "+ano+" " +
				"     	AND docente_turma.ID_PARTICIPANTE_PPG_IES = "+participante+".ID_PARTICIPANTE_PPG_IES " +
				"		AND docente_turma.id_relacionamento = "+participante+".id_relacionamento " +
				"		AND docente_turma.id_docente IS NULL " +
				"		AND docente_turma.id_discente IS NULL " +
				"   ) " +
				"	OR EXISTS ( " +
				"		SELECT 1 " +
				"		FROM ppg_online.orientacao orientacao " +
				"		JOIN ppg_online.discente discente ON discente.id_discente = orientacao.id_discente " +
				"		WHERE orientacao.ID_REL_ORIENTADOR = "+participante+".ID_RELACIONAMENTO " +
				"		AND discente.id_programa = "+participante+".id_programa " +
				"	) " +
				"   OR EXISTS ( " +
				"     	SELECT 1 " +
				"     	FROM PPG_ONLINE.BANCA_EXAMINADORA banca " +
				"     	JOIN ppg_online.producao producao on producao.ID_PRODUCAO_INTELECTUAL = banca.ID_TRABALHO_CONCLUSAO " +
				"     	WHERE EXTRACT(YEAR FROM producao.dt_producao) = "+ano+" " +
				"     	AND banca.ID_PARTICIPANTE_PPG_IES =  "+participante+".ID_PARTICIPANTE_PPG_IES " +
				"		AND banca.ID_REL_MEMBRO = "+participante+".id_relacionamento " +
				"		AND banca.id_docente IS NULL " +
				"		AND banca.id_discente IS NULL " +
				"   ) " +
				"   OR EXISTS ( " +
				"     	SELECT 1 " +
				"     	FROM ppg_online.producao producao " +
				"     	JOIN ppg_online.autor autor on autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
				"     	WHERE EXTRACT(YEAR FROM producao.dt_producao) = "+ano+" " +
				"     	AND producao.id_programa = "+participante+".id_programa " +
				"		AND autor.ID_REL_AUTOR = "+participante+".ID_RELACIONAMENTO " +
				"	) " +
				" ) ";
	}


    /**
     *
     *
     *
     * @param idsPessoa
     * @param idPrograma
     * @param ano
     * @return
     */
	public Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> findParticipacoes(Collection<Long> idsPessoa, long idPrograma, int ano){

        String sql = " SELECT DISTINCT partProgIes.ID_PARTICIPANTE_PPG_IES, pie.ID_INSTITUICAO_ENSINO, papel.id_pessoa, tpPart.dh_inicio, tpPart.dh_fim " +
                " FROM corporativo.papel_pessoa papel " +

                " JOIN corporativo.relacionamento_pessoa rel on rel.id_sub_papel = papel.id_papel_pessoa " +
                " JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = rel.id_relacionamento " +

                " JOIN ppg_online.participante_ppg_ies partProgIes on partProgIes.id_relacionamento = rel.id_relacionamento " +
                " JOIN ppg_gestao.programa_instituicao_ensino pie on pie.ID_PROGRAMA_INSTITUICAO_ENSINO = partProgIes.ID_PROGRAMA_INSTITUICAO_ENSINO  " +
                " JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE tpPart on tpPart.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " +


                " JOIN ppg_gestao.programa_instituicao_ensino programaIes ON (partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino) " +

                " WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa",idsPessoa) +
                " AND programaIes.id_programa = :idPrograma " +
                " AND ocorrencia.dt_fim_relacionamento IS NULL " +

                " AND (" +
                " 	EXTRACT(YEAR FROM tpPart.dh_inicio) <= :ano " +
                "	AND (tpPart.dh_fim IS NULL OR EXTRACT(YEAR FROM tpPart.dh_fim) >= :ano) " +
                " ) ";


        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("ano", ano);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> mapa = new HashMap<ParticipanteProgramaIes, List<Pair<Date, Date>>>();

        for(Object[] obj : lista){

            ParticipanteProgramaIes ppies = new ParticipanteProgramaIes();
            ppies.setRelacionamentoPessoa(new RelacionamentoPessoa());
            ppies.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
            ppies.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
            ppies.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
            ppies.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());

            ppies.setId(parseLong(obj[0]));
            ppies.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(parseLong(obj[1]));
            Pessoa pessoa = new PessoaFisica(parseLong(obj[2]));
            Date dtInicial = (Date)obj[3];
            Date dtFinal = (Date)obj[4];
            ppies.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoa);

            if(!mapa.containsKey(ppies)){
                List<Pair<Date, Date>> lista2 = new ArrayList<Pair<Date, Date>>();
                lista2.add(new Pair<Date, Date>(dtInicial, dtFinal));
                mapa.put(ppies, lista2);
            }else{
                mapa.get(ppies).add(new Pair<Date, Date>(dtInicial, dtFinal));
            }
        }

        return mapa;
    }



}
