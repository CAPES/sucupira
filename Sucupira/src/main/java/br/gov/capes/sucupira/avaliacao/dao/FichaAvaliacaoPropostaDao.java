package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Regiao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Responsável realizar as consultas que diz respeito às fichas de avaliações de 
 * propostas de novos cursos
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAvaliacaoPropostaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} de propostas que estejam consistentes
	 * 
	 * @param idArea
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findConsistentesByArea(Long idArea){
		String hql = "SELECT fichaProposta, propostaIes " +
				"FROM FichaAvaliacaoProposta fichaProposta, PropostaInstituicaoEnsino propostaIes " +
				"WHERE propostaIes.principal = :principal " +
				"AND propostaIes.proposta.id = fichaProposta.proposta.id " +
				"AND fichaProposta.proposta.areaAvaliacao.id = :idArea " +
				"AND fichaProposta.preenchimentoFicha.situacao.tipo.id = :consistente";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("consistente", TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichas = new ArrayList<AbstractFichaAvaliacao>();
		
		for(Object ficha : lista){
			Object[] obj = (Object[])ficha;
			((FichaAvaliacaoProposta)obj[0]).getProposta().setIntituicaoEnsino((PropostaInstituicaoEnsino)obj[1]);
			fichas.add((FichaAvaliacaoProposta)obj[0]);
		}
		
		return fichas;
	}

	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} pelas propostas de ficha
	 * de avaliação
	 * 
	 * @param propostas
	 * @return
	 */
	public Map<Long, AbstractFichaAvaliacao> findFichaByProposta (List<Long> propostas){
		String sql = "SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				"			 prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA, " +
				"			 tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID, " +
				"			 tpSitFichaPreenc.DS_TP_SITUACAO_FICHA_PREENCHID " +
				"	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenc ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"	  WHERE prop.ID_PROP_PROGRAMA IN :propostas";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("propostas", propostas);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long,AbstractFichaAvaliacao> resultado = new HashMap<Long,AbstractFichaAvaliacao>();
		
		for(Object[] obj : result){
			
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			
			ficha.getProposta().inicializaDados();
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal) obj[i++]).longValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String) obj[i++]);
			
			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} pelas fichas preenchidas
	 * 
	 * @param abstractFicha
	 * @return
	 */
	public long findIdByPreenchimento(AbstractFichaAvaliacao abstractFicha){
		try{
			String hql = "SELECT COALESCE(fichaProposta.id, 0) " +
					"FROM FichaAvaliacaoProposta fichaProposta " +
					"WHERE fichaProposta.proposta.id = :idProposta ";
			
			if(abstractFicha.getId() > 0)
				hql += " and fichaProposta.preenchimentoFicha.id = :idFichaPreenchida ";
			
			Query q = getEntityManager().createQuery(hql);
			
			if(abstractFicha.getId() > 0)
				q.setParameter("idFichaPreenchida", abstractFicha.getPreenchimentoFicha().getId());
			
			q.setParameter("idProposta", ((FichaAvaliacaoProposta)abstractFicha).getProposta().getId());
			
			Long idFichaProposta = (Long)q.getSingleResult();
			
			return idFichaProposta;
		}catch (NoResultException e){
			return 0;
		}
	}
	
	/**
	 * Método responsável por recuperar as notas de aprovação de ficha de acordo com as
	 * {@link FichaAvaliacaoProposta}
	 * 
	 * @param propostas
	 * @param tpEtapa
	 * @param tpAval
	 * @param situacaoPreenc
	 * @return
	 */
	public Map<Long, FichaAvaliacaoProposta> findNotaAprovacaoByPropostas(List<Long> propostas, Long tpEtapa, Long tpAval, Long situacaoPreenc){
		String sql = "SELECT prop.ID_PROP_PROGRAMA,"
				+ "			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA,"
				+ "			 fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "			 fichaPreen.IN_APROVADA, "
				+ "			 fichaPreen.VL_NOTA_MESTRADO, "
				+ "			 fichaPreen.IN_APROVADA_DOUTORADO, "
				+ "			 fichaPreen.VL_NOTA_DOUTORADO "
				+ "	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp "
				+ "  	JOIN PPG_PCN.PROP_PROGRAMA prop ON fichaProp.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
				+ "	 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA"
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				+ "	  WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", propostas) 
				+ "   	AND etapa.ID_TP_ETAPA = :tpEtapa "
				+ "		AND etapa.ID_TP_AVALIACAO = :tipoAval ";
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			sql += " AND sitFichaPreen.ID_TP_SITUACAO_FICHA_PREENCH = :sitPreenc ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("tipoAval", tpAval);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			q.setParameter("sitPreenc", situacaoPreenc);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, FichaAvaliacaoProposta> resultado = new HashMap<Long, FichaAvaliacaoProposta>();
		
		for (Object[] obj : result){
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovada = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaB(aprovada == null ? 2 : aprovada.intValue());
			ficha.getPreenchimentoFicha().setNota(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaDoutorado = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaDoutoradoB(aprovadaDoutorado == null ? 2 : aprovadaDoutorado.intValue());
			ficha.getPreenchimentoFicha().setNotaDoutorado(((BigDecimal) obj[i++]).longValue());

			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar as notas de aprovação do CTC de acordo com as
	 * {@link FichaAvaliacaoProposta}
	 * 
	 * @param propostas
	 * @param tpEtapa
	 * @param tpAval
	 * @param situacaoPreenc
	 * @return
	 */
	public Map<Long, FichaAvaliacaoProposta> findNotaAprovacaoCtcByPropostas(List<Long> propostas, Long tpEtapa, Long tpAval, Long situacaoPreenc){
		String sql = "SELECT prop.ID_PROP_PROGRAMA,"
				+ "			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA,"
				+ "			 fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "			 fichaPreen.IN_APROVADA_CTC, "
				+ "			 fichaPreen.VL_NOTA_CTC, "
				+ "			 fichaPreen.IN_APROVADA_DOUTORADO_CTC, "
				+ "			 fichaPreen.VL_NOTA_DOUTORADO_CTC, "
				+ "          COALESCE(fichaProp.dt_recomendacao_recon, fichaProp.DT_RECOMENDACAO) AS DT_RECOMENDACAO, "
				+ "          sitFichaPreen.id_situacao_ficha_preenchida, "
				+ "          sitFichaPreen.id_tp_situacao_ficha_preench, "
				+ "          tipoSit.ds_tp_situacao_ficha_preenchid  "
				+ "	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp "
				+ "  	JOIN PPG_PCN.PROP_PROGRAMA prop ON fichaProp.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
				+ "	 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA"
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				+ "     JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSit ON sitFichaPreen.id_tp_situacao_ficha_preench = tipoSit.id_tp_situacao_ficha_preenchid  "
				+ "	  WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", propostas) 
				+ "   	AND etapa.ID_TP_ETAPA = :tpEtapa "
				+ "		AND etapa.ID_TP_AVALIACAO = :tipoAval ";
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			sql += " AND sitFichaPreen.ID_TP_SITUACAO_FICHA_PREENCH = :sitPreenc ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("tipoAval", tpAval);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			q.setParameter("sitPreenc", situacaoPreenc);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, FichaAvaliacaoProposta> resultado = new HashMap<Long, FichaAvaliacaoProposta>();
		
		for (Object[] obj : result){
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaCtcB(aprovadaCtc == null ? 2 : aprovadaCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaCtc(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaDoutoradoCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaDoutoradoCtcB(aprovadaDoutoradoCtc == null ? 2 : aprovadaDoutoradoCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaDoutoradoCtc(((BigDecimal) obj[i++]).longValue());
			ficha.setDataHomologacaoReconsideracao((Date) obj[i++]);
			SituacaoFichaPreenchida sitFichaPreen = new SituacaoFichaPreenchida();
			sitFichaPreen.setId(((BigDecimal) obj[i++]).longValue());
			TipoSituacaoFichaPreenchida tipoSitFichaPreen = new TipoSituacaoFichaPreenchida();
			tipoSitFichaPreen.setId(((BigDecimal)obj[i++]).longValue());
			tipoSitFichaPreen.setDescricao((String)obj[i++]);
			sitFichaPreen.setTipo(tipoSitFichaPreen);
			ficha.getPreenchimentoFicha().setSituacao(sitFichaPreen);
			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} na etapa de homologação pelo ctc
	 * 
	 * @param nomeFicha
	 * @param idIes
	 * @param nomePrograma
	 * @param idModalidade
	 * @param idArea
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @param idsSituacaoAvaliacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findGeralCtc(Long anoProposta, Long numeroProposta, String nomeFicha, Long idIes, String nomePrograma, Long idModalidade, 
			Long idArea, Long idTipo, Long idPeriodo, Long idEtapa, Long idRelacionamento,  boolean listagemCtc, PaginacaoListagem paginacao){
		
		boolean whereFicha = (nomeFicha != null && !nomeFicha.isEmpty() ? true : false);
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereRelacionamento = (idRelacionamento != null && idRelacionamento > 0 ? true : false);
		boolean whereNumero = ValidatorUtil.isNotEmpty(numeroProposta);
		boolean whereAno = ValidatorUtil.isNotEmpty(anoProposta);
		
		String projecao = "SELECT DISTINCT ficha.id_ficha_avaliacao, proposta.id_prop_programa, proposta.nr_solicitacao, " +
				"					  proposta.an_solicitacao, tpSituacaoProposta.id_prop_tp_situacao, tpSituacaoProposta.nm_prop_tp_situacao, " +
				"					  ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa, " +
				"					  COALESCE(proposta.nm_programa, ''), COALESCE(programa.id_programa, 0), " +
				"					  COALESCE(programa.nm_programa, ''), modalidade.nm_programa_modalidade, " +
				"					  areaAvalicao.id_area_avaliacao, areaAvalicao.nm_area_avaliacao, fichaProposta.id_ficha_avaliacao_proposta, " +
				"					  situacaoFicha.id_sit_ficha_area_avaliacao, situacaoFicha.tp_sit_ficha_area_avaliacao, " +
				"					  preenchimento.id_ficha_avaliacao_preenchida, situacaoPreenchimento.id_situacao_ficha_preenchida, " +
				"					  tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +
				"					  tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
				"					  situacaoPreenchimento.id_relacionamento , proposta.in_suspensa ";
				
		String sql = "	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " +
				"			ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_PCN.PROP_PROGRAMA proposta " +
				"			ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				"		JOIN corporativo.area_avaliacao areaAvalicao " +
				"			ON proposta.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"		JOIN ppg_gestao.programa_modalidade modalidade " +
				"			ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
				"		JOIN ppg_avaliacao.ficha_avaliacao ficha " +
				"			ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
				"				AND ficha.ID_PROGRAMA_MODALIDADE = modalidade.id_programa_modalidade " +
				"		JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea " +
				"			ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
				"				AND fichaArea.ID_AREA_AVALIACAO = areaAvalicao.id_area_avaliacao " +
				"		JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha " +
				"			ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao " +
				"		JOIN ppg_avaliacao.entidade_avaliativa_proposta propClientela " +
				"			ON propClientela.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"		JOIN ppg_avaliacao.contexto_avaliacao clientela " +
				"			ON clientela.ID_CONTEXTO_AVALIACAO = propClientela.ID_CONTEXTO_AVALIACAO " +
				"		JOIN ppg_avaliacao.etapa_avaliacao etapa " +
				"			ON clientela.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				"				AND etapa.id_tp_etapa = :homologadaCtc " +
				"				AND etapa.ID_SUBTP_ETAPA = :analise " +
				"		JOIN ppg_avaliacao.periodo_avaliacao periodo " +
				"			ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"		JOIN ppg_avaliacao.tp_avaliacao tipoAva " +
				"			ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
				"				AND tipoAva.id_tp_avaliacao = :avaliacaoCursosNovos " +
				"		JOIN ppg_avaliacao.contexto_relacionamento relContexto " +
				"			ON clientela.id_contexto_avaliacao = relContexto.id_contexto_avaliacao " +
				"		JOIN ppg_pcn.prop_situacao situacaoProposta " +
				"			ON proposta.id_prop_situacao = situacaoProposta.id_prop_situacao " +
				"		JOIN ppg_pcn.prop_tp_situacao tpSituacaoProposta " +
				"			ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao " +
				"		JOIN ppg_pcn.prop_programa_ies propostaIes " +
				"			ON proposta.id_prop_programa = propostaIes.id_prop_programa " +
				"		JOIN corporativo.instituicao_ensino ies " +
				"			ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"		JOIN corporativo.pessoa pessoa " +
				"			ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
				"		LEFT JOIN ppg_gestao.programa_ppg programa " +
				"			ON proposta.id_programa = programa.id_programa " +
				"		JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento " +
				"			ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " +
				"		JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento " +
				"			ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " +
				"	  WHERE propostaIes.in_ies_principal = :principal " +
				"		AND ficha.in_ativo = :ativo " +
				"		AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) ";
		
		if (whereNumero)
			sql += " AND proposta.NR_SOLICITACAO = :numeroProposta ";
		
		if (whereAno)
			sql += " AND proposta.AN_SOLICITACAO = :anoProposta ";
		
		if(whereRelacionamento)
			sql += " AND relContexto.id_relacionamento = :idRelacionamento ";
		
		if(whereFicha)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("ficha.nm_ficha_avaliacao", ":nomeFicha") + " ";
		
		if(whereIes)
			sql += " AND propostaIes.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql += " AND (proposta.nm_programa = :nomePrograma OR programa.nm_programa = :nomePrograma) ";
		
		if(whereModalidade)
			sql += " AND ficha.id_programa_modalidade = :idModalidade ";
		
		if(whereArea)
			sql += " AND areaAvalicao.id_area_avaliacao = :idArea ";
		
		if(whereTipo)
			sql += " AND etapa.id_tp_avaliacao = :idTipo ";
		
		if(wherePeriodo)
			sql += " AND etapa.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if (listagemCtc){
			sql += " AND situacaoProposta.id_prop_tp_situacao IN (:pendenteHom, :homologadoCTC) ";
			sql += " AND situacaoPreenchimento.id_tp_situacao_ficha_preench IN (:chancelada, :homologada) ";
		} else {
			sql += " AND situacaoProposta.id_prop_tp_situacao = :situacaoProposta ";
			sql += " AND situacaoPreenchimento.id_tp_situacao_ficha_preench = :chancelada ";
			sql += " AND relContexto.IN_RELATOR_CTC = :relator ";
		}
		
		sql += " ORDER BY areaAvalicao.nm_area_avaliacao, proposta.an_solicitacao DESC, proposta.nr_solicitacao DESC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("hoje", new Date());
		q.setParameter("avaliacaoCursosNovos", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		q.setParameter("homologadaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("analise", SubtipoEtapa.ANALISE);
		
		if (listagemCtc){
			q.setParameter("pendenteHom", TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
			q.setParameter("homologadoCTC", TipoSituacaoProposta.ANALISADA_CTC);
			q.setParameter("chancelada", TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
			q.setParameter("homologada", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
		}else{
			q.setParameter("situacaoProposta", TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
			q.setParameter("chancelada", TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
			q.setParameter("relator", Boolean.TRUE);
		}
		
		if (whereNumero)
			q.setParameter("numeroProposta", numeroProposta);
		
		if (whereAno)
			q.setParameter("anoProposta", anoProposta);
		
		if (whereRelacionamento)
			q.setParameter("idRelacionamento", idRelacionamento);
		
		if(whereFicha)
			q.setParameter("nomeFicha", "%"+nomeFicha+"%");
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(wherePeriodo)
			q.setParameter("idPeriodo", idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa", idEtapa);
		
		if (paginacao != null) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fichaProposta.id_ficha_avaliacao_proposta) "+sql);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("ativo", Boolean.TRUE);
			qCount.setParameter("hoje", new Date());
			qCount.setParameter("avaliacaoCursosNovos", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			qCount.setParameter("homologadaCtc", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("analise", SubtipoEtapa.ANALISE);
			
			if (listagemCtc){
				qCount.setParameter("pendenteHom", TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
				qCount.setParameter("homologadoCTC", TipoSituacaoProposta.ANALISADA_CTC);
				qCount.setParameter("chancelada", TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
				qCount.setParameter("homologada", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
			}else{
				qCount.setParameter("situacaoProposta", TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
				qCount.setParameter("chancelada", TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
				qCount.setParameter("relator", Boolean.TRUE);
			}
			
			if (whereNumero)
				qCount.setParameter("numeroProposta", numeroProposta);
			
			if (whereAno)
				qCount.setParameter("anoProposta", anoProposta);
			
			if (whereRelacionamento)
				qCount.setParameter("idRelacionamento", idRelacionamento);
			
			if(whereFicha)
				qCount.setParameter("nomeFicha", "%"+nomeFicha+"%");
			
			if(whereIes)
				qCount.setParameter("idIes", idIes);
			
			if(wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if(whereModalidade)
				qCount.setParameter("idModalidade", idModalidade);
			
			if(whereArea)
				qCount.setParameter("idArea", idArea);
			
			if(whereTipo)
				qCount.setParameter("idTipo", idTipo);
			
			if(wherePeriodo)
				qCount.setParameter("idPeriodo", idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa", idEtapa);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasProposta = new ArrayList<AbstractFichaAvaliacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.getTipoAvaliacao();
			fichaProposta.setFicha(new FichaAvaliacao());
			
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			proposta.getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino());
			proposta.setPrograma(new Programa());
			proposta.setModalidade(new ProgramaModalidade());
			proposta.setAreaAvaliacao(new AreaAvaliacao());
			
			fichaProposta.getFicha().setId(((BigDecimal)obj[j++]).longValue());
			
			proposta.setId(((BigDecimal)obj[j++]).longValue());
			proposta.setNumero(((BigDecimal)obj[j++]).longValue());
			proposta.setAno(((BigDecimal)obj[j++]).longValue());
			proposta.setSituacao(new PropostaSituacao());
			proposta.getSituacao().setTipo(new TipoSituacaoProposta());
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getSituacao().getTipo().setNome((String)obj[j++]);
			proposta.getIntituicaoEnsino().getInstituicao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIntituicaoEnsino().getInstituicao().setNmPessoa((String)obj[j++]);
			proposta.setNomePrograma((String)obj[j++]);
			proposta.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getPrograma().setNome((String)obj[j++]);
			proposta.getModalidade().setNome((String)obj[j++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).intValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[j++]);
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			
			int suspensa = ((BigDecimal) obj[j++]).intValue();
			
			boolean isSuspensa = suspensa == 0  ? false: true; 
			fichaProposta.getProposta().setSuspensa(isSuspensa);
			
			fichasProposta.add(fichaProposta);
		}
		
		return fichasProposta;
	}
	
	/**
	 * Recupera as fichas de avaliação de acordo com as proposta disponíveis de conclusão
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param nomePrograma
	 * @param modalidade
	 * @param calendario
	 * @param area
	 * @param periodoInicio
	 * @param periodoFim
	 * @param situacoes
	 * @param trazerProgramas
	 * @param dataPublicacao
	 * @param etapaAvaliacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasDisponiveisConclusao(Long num, Long ano, Long ies, String nomePrograma, Long modalidade, 
			Long calendario, Long area, Date periodoInicio, Date periodoFim, List<Long> situacoes, boolean trazerProgramas, Date dataPublicacao,
			Long etapaAvaliacao){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereCalendario = (calendario != null && calendario>0) ? true : false;
		boolean wherePeriodo = (periodoInicio != null || periodoFim != null ? true : false);
		boolean whereEtapa = (etapaAvaliacao != null && etapaAvaliacao > 0 ? true : false);
		
		String projecao = "SELECT prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 COALESCE(prop.NM_PROGRAMA, '')," +
				"			 COALESCE(prog.ID_PROGRAMA, 0)," +
				"			 COALESCE(prog.NM_PROGRAMA, '')," +
				"			 COALESCE(prog.CD_PROGRAMA_PPG, '')," +
				"			 propIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA AS nm_ies," +
				"			 area.ID_AREA_AVALIACAO," +
				"			 area.NM_AREA_AVALIACAO," +
				"			 coord.ID_PESSOA AS id_coord," +
				"			 coord.NM_PESSOA AS nm_coord," +
				"			 modali.ID_PROGRAMA_MODALIDADE," +
				"			 modali.NM_PROGRAMA_MODALIDADE," +
				"			 sit.ID_PROP_SITUACAO," +
				"			 tpSit.ID_PROP_TP_SITUACAO," +
				"			 tpSit.NM_PROP_TP_SITUACAO," +
				"			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA," +
				"			 fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA," +
				"			 tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
				"			 tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
				"			 etapa.ID_ETAPA_AVALIACAO, " +
				"			 etapa.NM_ETAPA_AVALIACAO ";
		
		if (trazerProgramas)
			projecao += ", cursoProposta.ID_PROGRAMA ";
		
		String join = "	 FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp" +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
				"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenc ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreenc.ID_FICHA_AVALIACAO " +
				"			AND ficha.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaPreenc.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO " +
				"			AND fichaArea.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"			AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = prop.ID_PROGRAMA " +
				"		JOIN (" +
				"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
				"					   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
				"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " + 
				"					JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
				"						AND etapa.ID_TP_ETAPA = :etapaCtc " +
				"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
				"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"						AND ID_PROP_TP_SITUACAO IN (:analisadaCTC,:reconsideracaoCTC) " +
				"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
				"				GROUP BY proposta.ID_PROP_PROGRAMA " +
				"			) ultimoContexto ON ultimoContexto.ID_PROPOSTA = prop.ID_PROP_PROGRAMA " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO " +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
		
		if (trazerProgramas)
			join += " JOIN CURSO.CURSO_PPG cursoProposta ON cursoProposta.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA  ";

		String where = "	 WHERE " + SQLUtil.gerarStringIn("sit.ID_PROP_TP_SITUACAO", situacoes) +
				"				AND ((fichaPreenc.VL_NOTA_CTC >= :nota AND fichaPreenc.IN_APROVADA_CTC = :aprovado) " +
				"					OR " +
				"				 	(fichaPreenc.VL_NOTA_DOUTORADO_CTC >= :nota AND fichaPreenc.IN_APROVADA_DOUTORADO_CTC = :aprovado)) " +
				"				AND fichaPreenc.DT_DISPONIVEL IS NOT NULL " +
				" 				AND prop.in_suspensa = :naoSuspensa ";
		
		if (ValidatorUtil.isNotEmpty(dataPublicacao))
			where += " AND fichaPreenc.DT_DISPONIVEL < :dataMaxPublicacao ";

		if (whereNumProposta)
			where += "AND (prop.nr_solicitacao = :numero AND prop.an_solicitacao = :ano) ";
		
		if (wherePrograma)
			where += " AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("prop.nm_programa","('%' || :nomePrograma || '%')") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa","('%' || :nomePrograma || '%')") + " " +
					") ";
		
		if (whereIes)
			where += " AND  ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereModalidade)
			where += " AND modali.ID_PROGRAMA_MODALIDADE = :modali ";
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereCalendario)
			where += " AND cal.ID_CALENDARIO_EVENTO = :calendario ";
		
		if(wherePeriodo){
			where += " AND TRUNC(prop.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicio != null){
			where += " AND :periodoInicial <= TRUNC(prop.dh_cadastro) ";
		} else if(periodoFim !=null){
			where += " AND TRUNC(prop.dh_cadastro) <= :periodoFinal ";
		}
		
		if (whereEtapa)
			where += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		String order  = "ORDER BY  prop.NR_SOLICITACAO ASC, prop.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao+join+where+order);
		
		q.setParameter("nota", 3);
		q.setParameter("aprovado", Boolean.TRUE);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("analisadaCTC", TipoSituacaoProposta.ANALISADA_CTC);
		q.setParameter("reconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("naoSuspensa", Boolean.FALSE);
		
		if (ValidatorUtil.isNotEmpty(dataPublicacao))
			q.setParameter("dataMaxPublicacao", dataPublicacao,TemporalType.DATE);
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereModalidade)
			q.setParameter("modali", modalidade);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereCalendario)
			q.setParameter("calendario", calendario);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if(wherePeriodo){
			q.setParameter("periodoInicial", periodoInicio,TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFim,TemporalType.DATE);
		} else if(periodoInicio != null){
			q.setParameter("periodoInicial", periodoInicio,TemporalType.DATE);
		} else if(periodoFim !=null){
			q.setParameter("periodoFinal", periodoFim,TemporalType.DATE);
		}
		
		if (whereEtapa)
			q.setParameter("etapa", etapaAvaliacao);
		
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.inicializaDados();
			
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.inicializaDados();
			
			proposta.setId(((BigDecimal) obj[i++]).longValue());
			proposta.setNumero(((BigDecimal) obj[i++]).longValue());
			proposta.setAno(((BigDecimal) obj[i++]).longValue());
			proposta.setNomePrograma((String) obj[i++]);
			proposta.getPrograma().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getPrograma().setNome((String) obj[i++]);
			proposta.getPrograma().setCodigo((String) obj[i++]);
			proposta.getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			proposta.getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getAreaAvaliacao().setNome((String) obj[i++]);
			proposta.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getPessoa().setNmPessoa((String) obj[i++]);
			proposta.getModalidade().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getModalidade().setNome((String) obj[i++]);
			proposta.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getSituacao().setTipo(new TipoSituacaoProposta());
			proposta.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getSituacao().getTipo().setNome((String) obj[i++]);
			
			fichaProposta.setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String) obj[i++]);
			fichaProposta.setEtapaHomologacao(new EtapaAvaliacao());
			fichaProposta.getEtapaHomologacao().setId(parseLong(obj[i++]));
			fichaProposta.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (trazerProgramas){
				Long idProgramaCriado = ((BigDecimal) obj[i++]).longValue();
				if (ValidatorUtil.isNotEmpty(idProgramaCriado))
					proposta.setProgramaCriado(new Programa(idProgramaCriado));
			}
			
			fichaProposta.setProposta(proposta);
			
			if (!resultado.contains(fichaProposta))
				resultado.add(fichaProposta);
		}
		
		return resultado;
	}
	
	/**
	 * Recupera a ficha de avaliação de acordo com a solicitação de alteração de curso.
	 * @param idSolicitacao
	 * @return
	 */
	public AbstractFichaAvaliacao findFichaBySolicitacaoAlteracaoCurso(Long idSolicitacao){
		
		String projecao = "SELECT prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 COALESCE(prop.NM_PROGRAMA, '')," +
				"			 COALESCE(prog.ID_PROGRAMA, 0)," +
				"			 COALESCE(prog.NM_PROGRAMA, '')," +
				"			 COALESCE(prog.CD_PROGRAMA_PPG, '')," +
				"			 propIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA AS nm_ies," +
				"			 area.ID_AREA_AVALIACAO," +
				"			 area.NM_AREA_AVALIACAO," +
				"			 coord.ID_PESSOA AS id_coord," +
				"			 coord.NM_PESSOA AS nm_coord," +
				"			 modali.ID_PROGRAMA_MODALIDADE," +
				"			 modali.NM_PROGRAMA_MODALIDADE," +
				"			 sit.ID_PROP_SITUACAO," +
				"			 tpSit.ID_PROP_TP_SITUACAO," +
				"			 tpSit.NM_PROP_TP_SITUACAO," +
				"			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA," +
				"			 fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA," +
				"			 tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
				"			 tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
				"			 etapa.ID_ETAPA_AVALIACAO, " +
				"			 etapa.NM_ETAPA_AVALIACAO ";
		
		projecao += ", cursoProposta.ID_PROGRAMA ";
		
		String join = "	 FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp" +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
				"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenc ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreenc.ID_FICHA_AVALIACAO " +
				"			AND ficha.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaPreenc.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO " +
				"			AND fichaArea.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"			AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = prop.ID_PROGRAMA " +
				"		JOIN (" +
				"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
				"					   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
				"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " + 
				"					JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
				"						AND etapa.ID_TP_ETAPA = :etapaCtc " +
				"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
				"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"						AND ID_PROP_TP_SITUACAO IN (:analisadaCTC,:reconsideracaoCTC) " +
				"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
				"				GROUP BY proposta.ID_PROP_PROGRAMA " +
				"			) ultimoContexto ON ultimoContexto.ID_PROPOSTA = prop.ID_PROP_PROGRAMA " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO " +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
		
		
		join += "		JOIN CURSO.CURSO_PPG cursoProposta ON cursoProposta.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA  "+
				"		JOIN PPG_GESTAO.SOL_ALTERACAO_CURSO solAlteracaoCurso ON solAlteracaoCurso.ID_CURSO = cursoProposta.ID_CURSO ";
		
		
		String where = "	WHERE solAlteracaoCurso.ID_SOL_ALTERACAO_CURSO = :idSolicitacao ";
		

		String order  = "ORDER BY  prop.NR_SOLICITACAO ASC, prop.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao+join+where+order);
		
		q.setParameter("idSolicitacao", idSolicitacao);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("analisadaCTC", TipoSituacaoProposta.ANALISADA_CTC);
		q.setParameter("reconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		
		Object[] obj = (Object[]) q.getSingleResult();
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		int i = 0;
		
		FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
		fichaProposta.inicializaDados();
		
		PropostaPrograma proposta = new PropostaPrograma();
		proposta.inicializaDados();
		
		proposta.setId(((BigDecimal) obj[i++]).longValue());
		proposta.setNumero(((BigDecimal) obj[i++]).longValue());
		proposta.setAno(((BigDecimal) obj[i++]).longValue());
		proposta.setNomePrograma((String) obj[i++]);
		proposta.getPrograma().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getPrograma().setNome((String) obj[i++]);
		proposta.getPrograma().setCodigo((String) obj[i++]);
		proposta.getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
		proposta.getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
		proposta.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getAreaAvaliacao().setNome((String) obj[i++]);
		proposta.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getPessoa().setNmPessoa((String) obj[i++]);
		proposta.getModalidade().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getModalidade().setNome((String) obj[i++]);
		proposta.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getSituacao().setTipo(new TipoSituacaoProposta());
		proposta.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
		proposta.getSituacao().getTipo().setNome((String) obj[i++]);
		
		fichaProposta.setId(((BigDecimal) obj[i++]).longValue());
		fichaProposta.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
		fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
		fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
		fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
		fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String) obj[i++]);
		fichaProposta.setEtapaHomologacao(new EtapaAvaliacao());
		fichaProposta.getEtapaHomologacao().setId(parseLong(obj[i++]));
		fichaProposta.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
		
		Long idProgramaCriado = ((BigDecimal) obj[i++]).longValue();
		if (ValidatorUtil.isNotEmpty(idProgramaCriado))
			proposta.setProgramaCriado(new Programa(idProgramaCriado));
		
		if(ValidatorUtil.isEmpty(proposta.getPrograma().getId()))
				proposta.setPrograma(null);
		
		fichaProposta.setProposta(proposta);
		
		return fichaProposta;
	}
	
	/**
	 * Método responsável por recuperar as fichas de avaliação de acordo com as
	 * propostas disponíveis de conclusão
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param nomePrograma
	 * @param modalidade
	 * @param area
	 * @param situacoes
	 * @param dataReconsideracao
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasDisponivelConclusaoNaoRecomendadas(Long num, Long ano, Long ies, String nomePrograma, 
			Long modalidade,  Long area, List<Long> situacoes, Date dataReconsideracao, Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String projecao = "SELECT prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 COALESCE(prop.NM_PROGRAMA, '')," +
				"			 COALESCE(prog.ID_PROGRAMA, 0)," +
				"			 COALESCE(prog.NM_PROGRAMA, '')," +
				"			 propIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA AS nm_ies," +
				"			 area.ID_AREA_AVALIACAO," +
				"			 area.NM_AREA_AVALIACAO," +
				"			 coord.ID_PESSOA AS id_coord," +
				"			 coord.NM_PESSOA AS nm_coord," +
				"			 modali.ID_PROGRAMA_MODALIDADE," +
				"			 modali.NM_PROGRAMA_MODALIDADE," +
				"			 sit.ID_PROP_SITUACAO," +
				"			 tpSit.ID_PROP_TP_SITUACAO," +
				"			 tpSit.NM_PROP_TP_SITUACAO," +
				"			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA," +
				"			 fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA," +
				"			 tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
				"			 tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
				"			 grau.ID_grau_academico," +
				"			 etapa.ID_ETAPA_AVALIACAO," +
				"			 etapa.NM_ETAPA_AVALIACAO ";
		
		String join = "	 FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp" +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
				"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenc ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreenc.ID_FICHA_AVALIACAO " +
				"			AND ficha.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaPreenc.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO " +
				"			AND fichaArea.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"			AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = prop.ID_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"	   	JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA WHERE ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA)" +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";

		String where = "	 WHERE " + SQLUtil.gerarStringIn("sit.ID_PROP_TP_SITUACAO", situacoes) +
				"				AND ((fichaPreenc.VL_NOTA_CTC < :nota AND fichaPreenc.IN_APROVADA_CTC != :aprovado) " +
				"					AND " +
				"				 	(fichaPreenc.VL_NOTA_DOUTORADO_CTC < :nota AND fichaPreenc.IN_APROVADA_DOUTORADO_CTC != :aprovado)) " +
				"				AND fichaPreenc.DT_DISPONIVEL IS NOT NULL " +
				"  				AND prop.in_suspensa = :naoSuspensa ";
		
		
		if (ValidatorUtil.isNotEmpty(dataReconsideracao))
			where += "AND TRUNC(fichaPreenc.DT_DISPONIVEL) < :dataRecon ";

		if (whereNumProposta)
			where += "AND (prop.nr_solicitacao = :numero AND prop.an_solicitacao = :ano) ";
		
		if (wherePrograma)
			where += " AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("prop.nm_programa", "('%' || :nomePrograma || '%')") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "('%' || :nomePrograma || '%')") + " " +
					") ";
		
		if (whereIes)
			where += " AND  ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereModalidade)
			where += " AND modali.ID_PROGRAMA_MODALIDADE = :modali ";
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereEtapa)
			where += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		where += "ORDER BY prop.NR_SOLICITACAO ASC,prop.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao+join+where);
		
		q.setParameter("nota", 3);
		q.setParameter("aprovado", Boolean.TRUE);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("naoSuspensa", Boolean.FALSE);
		
		if (ValidatorUtil.isNotEmpty(dataReconsideracao))
			q.setParameter("dataRecon", dataReconsideracao, TemporalType.DATE);
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereModalidade)
			q.setParameter("modali", modalidade);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
			
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.inicializaDados();
			
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.inicializaDados();
			
			proposta.setId(((BigDecimal) obj[i++]).longValue());
			proposta.setNumero(((BigDecimal) obj[i++]).longValue());
			proposta.setAno(((BigDecimal) obj[i++]).longValue());
			proposta.setNomePrograma((String) obj[i++]);
			proposta.getPrograma().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getPrograma().setNome((String) obj[i++]);
			proposta.getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			proposta.getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getAreaAvaliacao().setNome((String) obj[i++]);
			proposta.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getPessoa().setNmPessoa((String) obj[i++]);
			proposta.getModalidade().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getModalidade().setNome((String) obj[i++]);
			proposta.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getSituacao().setTipo(new TipoSituacaoProposta());
			proposta.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getSituacao().getTipo().setNome((String) obj[i++]);
			
			fichaProposta.setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String) obj[i++]);
			
			fichaProposta.setProposta(proposta);
			
			long grau = ((BigDecimal) obj[i++]).longValue();
			
			fichaProposta.setEtapaHomologacao(new EtapaAvaliacao());
			fichaProposta.getEtapaHomologacao().setId(parseLong(obj[i++]));
			fichaProposta.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (!resultado.contains(fichaProposta)){
				if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
					fichaProposta.setPossuiMestrado(true);
				else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
					fichaProposta.setPossuiDoutorado(true);
				
				resultado.add(fichaProposta);
			} else {
				if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
					resultado.get(resultado.indexOf(fichaProposta)).setPossuiMestrado(true);
				else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
					resultado.get(resultado.indexOf(fichaProposta)).setPossuiDoutorado(true);
			}
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as fichas de avaliação de acordo com as propostas não recomendadas
	 * 
	 * @param num
	 * @param ano
	 * @param nomePrograma
	 * @param ies
	 * @param modalidade
	 * @param area
	 * @param calendario
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param situacoes
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasNaoRecomendadas (Long num, Long ano, String nomePrograma, Long ies, 
			Long modalidade, Long area, Long calendario, Date periodoInicial, Date periodoFinal, List<Long> situacoes,
			Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereCalendario = (calendario != null && calendario>0) ? true : false;
		boolean wherePeriodo = (periodoInicial != null || periodoFinal != null ? true : false);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String sql = "SELECT prop.ID_PROP_PROGRAMA," +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 prog.ID_PROGRAMA," +
				"			 prog.CD_PROGRAMA_PPG, " +
				"			 prog.NM_PROGRAMA," +
				"			 prop.NM_PROGRAMA AS NM_PROPOSTA," +
				"			 propIes.ID_PROP_PROGRAMA_IES, " +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA AS nm_ies," +
				"			 area.ID_AREA_AVALIACAO," +
				"			 area.NM_AREA_AVALIACAO," +
				"			 coord.ID_PESSOA," +
				"			 coord.NM_PESSOA AS nm_coord," +
				"			 ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"			 ir.DS_IDENTIFICADOR_REGISTRADO, " +
				"			 email.ID_CORREIO_ELETRONICO, " +
				"			 email.DS_CORREIO_ELETRONICO, " +
				"			 tel.ID_TELEFONE, " +
				"			 tel.CD_AREA, " +
				"			 tel.NR_TELEFONE, " +
				"			 modali.ID_PROGRAMA_MODALIDADE," +
				"			 modali.NM_PROGRAMA_MODALIDADE," +
				"			 sit.ID_PROP_SITUACAO," +
				"			 tpSit.ID_PROP_TP_SITUACAO," +
				"			 tpSit.NM_PROP_TP_SITUACAO," +
				"			 propCurso.ID_PROP_CURSO," +
				"			 grau.ID_grau_academico," +
				"			 grau.NM_grau_academico, " +
				"			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA," +
				"			 fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA, " +
				"			 tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
				"			 tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, " +
				"			 fichaPreenc.VL_NOTA_CTC," +
				"			 fichaPreenc.VL_NOTA_DOUTORADO_CTC, " +
				"			 etapa.ID_ETAPA_AVALIACAO," +
				"			 etapa.NM_ETAPA_AVALIACAO " +
				"	  FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp  " +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA   " +
				"		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO   " +
				"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO   " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenc ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA   " +
				"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = fichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA   " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH   " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreenc.ID_FICHA_AVALIACAO   " +
				"			AND ficha.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE   " +
				"		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaPreenc.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO   " +
				"			AND fichaArea.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO   " +
				"			AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO   " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO   " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal   " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO   " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO   " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE   " +
				"		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR   " +
				"		JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = coord.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR = :cpf " +
				"		LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = coord.ID_PESSOA AND email.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"		LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = coord.ID_PESSOA AND tel.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO   " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = prop.ID_PROGRAMA   " +
				"		JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA   " +
				"		JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico " +
				"		LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recons ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenc.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA WHERE ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA)" +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO "+
				"	  WHERE " + SQLUtil.gerarStringIn("sit.ID_PROP_TP_SITUACAO", situacoes) +
				"		AND ((fichaPreenc.VL_NOTA_CTC < :nota AND fichaPreenc.IN_APROVADA_CTC != :aprovado) " +
				"		AND (fichaPreenc.VL_NOTA_DOUTORADO_CTC < :nota AND fichaPreenc.IN_APROVADA_DOUTORADO_CTC != :aprovado)) " +
				"		AND recons.ID_RECONSIDERACAO IS NULL ";
		
		if (whereNumProposta)
			sql += "AND (prop.nr_solicitacao = :numero AND prop.an_solicitacao = :ano) ";
		
		if (wherePrograma)
			sql += " AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("prop.nm_programa", "('%' || :nomePrograma || '%')") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "('%' || :nomePrograma || '%')") + " " +
					") ";
		
		if (whereIes)
			sql += " AND  ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereModalidade)
			sql += " AND modali.ID_PROGRAMA_MODALIDADE = :modali ";
		
		if (whereArea)
			sql += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereCalendario)
			sql += " AND cal.ID_CALENDARIO_EVENTO = :calendario ";
		
		if(wherePeriodo){
			sql += "AND TRUNC(prop.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicial != null){
			sql += "AND :periodoInicial <= TRUNC(prop.dh_cadastro) ";
		} else if(periodoFinal !=null){
			sql += "AND TRUNC(prop.dh_cadastro) <= :periodoFinal ";
		}
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		sql  += "ORDER BY  prop.NR_SOLICITACAO ASC, prop.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("nota", 3);
		q.setParameter("aprovado", Boolean.TRUE);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("comercial", TipoFinalidadeEndereco.COMERCIAL);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereModalidade)
			q.setParameter("modali", modalidade);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereCalendario)
			q.setParameter("calendario", calendario);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if(wherePeriodo){
			q.setParameter("periodoInicial", periodoInicial,TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal,TemporalType.DATE);
		} else if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial,TemporalType.DATE);
		} else if(periodoFinal !=null){
			q.setParameter("periodoFinal", periodoFinal,TemporalType.DATE);
		}
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoProposta fichaProp = new FichaAvaliacaoProposta();
			fichaProp.inicializaDados();
			
			fichaProp.getProposta().setId(parseLong(obj[i++]));
			fichaProp.getProposta().setNumero(parseLong(obj[i++]));
			fichaProp.getProposta().setAno(parseLong(obj[i++]));
			
			Object idPrograma = obj[i++];
			Object cdPrograma = obj[i++];
			Object nmPrograma = obj[i++];
			Object nmProposta = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idPrograma)){
				
				fichaProp.getProposta().getPrograma().setId(parseLong(idPrograma));
				fichaProp.getProposta().getPrograma().setCodigo(parseString(cdPrograma));
				fichaProp.getProposta().getPrograma().setNome(parseString(nmPrograma));
				
			} else
				fichaProp.getProposta().setNomePrograma(parseString(nmProposta));
			
			fichaProp.getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			fichaProp.getProposta().getIntituicaoEnsino().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaProp.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaProp.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			fichaProp.getProposta().getAreaAvaliacao().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			PessoaFisica coord = new PessoaFisica(((BigDecimal) obj[i++]).longValue());
			coord.setNmPessoa((String) obj[i++]);
			coord.setIdentificadorRegistrado(new IdentificadorRegistrado());
			coord.getIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			coord.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String) obj[i++]);
			coord.setCorreioEletronico(new CorreioEletronico());
			coord.setTelefone(new Telefone());
			
			Object idEmail = obj[i++];
			Object dsEmail = obj[i++];
			Object idTel = obj[i++];
			Object cdTel = obj[i++];
			Object nrTel = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idEmail)){
				coord.getCorreioEletronico().setId(((BigDecimal) idEmail).longValue());
				coord.getCorreioEletronico().setDsCorreioEletronico((String) dsEmail);
			}
			
			if (ValidatorUtil.isNotEmpty(idTel)){
				coord.getTelefone().setId(((BigDecimal) idTel).longValue());
				coord.getTelefone().setCdArea((String) cdTel);
				coord.getTelefone().setNrTelefone((String) nrTel);
			}
			
			fichaProp.getProposta().setPessoa(coord);
			fichaProp.getProposta().getModalidade().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getModalidade().setNome(parseString(obj[i++]));
			fichaProp.getProposta().getSituacao().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getSituacao().getTipo().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.inicializaDados();
			propCurso.setId(parseLong(obj[i++]));
			propCurso.getGrauAcademico().setId(parseLong(obj[i++]));
			propCurso.getGrauAcademico().setNome(parseString(obj[i++]));
			fichaProp.getProposta().setPropostasCurso(new ArrayList<PropostaCurso>());
			fichaProp.getProposta().getPropostasCurso().add(propCurso);
			
			fichaProp.setId(parseLong(obj[i++]));
			
			fichaProp.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProp.getPreenchimentoFicha().getSituacao().getTipo().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			fichaProp.getPreenchimentoFicha().setNotaCtc(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().setNotaDoutoradoCtc(parseLong(obj[i++]));
			
			fichaProp.setEtapaHomologacao(new EtapaAvaliacao());
			fichaProp.getEtapaHomologacao().setId(parseLong(obj[i++]));
			fichaProp.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (!resultado.contains(fichaProp)){
				
				if (propCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					fichaProp.setPossuiMestrado(true);
				else if (propCurso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					fichaProp.setPossuiDoutorado(true);
				
				resultado.add(fichaProp);
			}else 
				if (!((FichaAvaliacaoProposta) resultado.get(resultado.indexOf(fichaProp))).getProposta().getPropostasCurso().contains(propCurso)){
					((FichaAvaliacaoProposta) resultado.get(resultado.indexOf(fichaProp))).getProposta().getPropostasCurso().add(propCurso);
					if (propCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
						resultado.get(resultado.indexOf(fichaProp)).setPossuiMestrado(true);
					else if (propCurso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
						resultado.get(resultado.indexOf(fichaProp)).setPossuiDoutorado(true);
				}
			
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recupera relatório de fichas de avaliação de acordo com 
	 * as propostas recomendadas 
	 * 
	 * @param num
	 * @param ano
	 * @param nomePrograma
	 * @param ies
	 * @param modalidade
	 * @param area
	 * @param calendario
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasRecomendadasRelatorio (Long num, Long ano, String nomePrograma, Long ies, 
			Long modalidade, Long area, Long calendario, Date periodoInicial, Date periodoFinal, Long etapa, PaginacaoListagem paginacao){
		
		boolean whereNumAno = ((num != null && num > 0 ) && (ano != null && ano > 0));
		boolean whereNomePrograma = ValidatorUtil.isNotEmpty(nomePrograma);
		boolean whereIes = (ies != null && ies > 0 );
		boolean whereModalidade = (modalidade != null && modalidade > 0 );
		boolean whereArea = (area != null && area > 0 );
		boolean whereCalendario = (calendario != null && calendario > 0 );
		boolean whereInicial = ValidatorUtil.isNotEmpty(periodoInicial);
		boolean whereFinal = ValidatorUtil.isNotEmpty(periodoFinal);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String select = "SELECT DISTINCT prop.ID_PROP_PROGRAMA, " +
				"		prop.NR_SOLICITACAO, " +
				"		prop.AN_SOLICITACAO, " +
				"		prog.ID_PROGRAMA, " +
				"		prog.CD_PROGRAMA_PPG, " +
				"		prog.NM_PROGRAMA, " +
				"		modalidade.ID_PROGRAMA_MODALIDADE, " +
				"		modalidade.NM_PROGRAMA_MODALIDADE, " +
				"		areaC.ID_AREA_CONHECIMENTO, " +
				"		areaC.NM_AREA_CONHECIMENTO, " +
				"		area.ID_AREA_AVALIACAO, " +
				"		area.NM_AREA_AVALIACAO, " +
				"		coordenador.ID_PESSOA, " +
				"		coordenador.NM_PESSOA, " +
				"		coordenador.ID_IDENTIFICADOR_REGISTRADO, " +
				"		coordenador.DS_IDENTIFICADOR_REGISTRADO, " +
				"		coordenador.ID_CORREIO_ELETRONICO, " +
				"		coordenador.DS_CORREIO_ELETRONICO, " +
				"		coordenador.ID_TELEFONE, " +
				"		coordenador.CD_AREA, " +
				"		coordenador.NR_TELEFONE, " +
				"		ies.ID_INSTITUICAO_ENSINO, " +
				"		ies.SG_INSTITUICAO_ENSINO, " +
				"		pessoaIes.NM_PESSOA AS nmIes, " +
				"		sitProp.ID_PROP_SITUACAO, " +
				"		sitProp.DH_CADASTRO, " +
				"		fichaProp.ID_FICHA_AVALIACAO_PROPOSTA, " +
				"		etapa.ID_ETAPA_AVALIACAO, " +
				"		etapa.NM_ETAPA_AVALIACAO ";
		
		String from = "	FROM PPG_PCN.PROP_PROGRAMA prop " +
				"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = prop.ID_AREA_CONHECIMENTO " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON prop.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes  ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND propIes.IN_IES_PRINCIPAL = 1 " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies  ON propIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes  ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade  ON modalidade.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
				"		JOIN PPG_PCN.PROP_SITUACAO sitProp  ON sitProp.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario  ON prop.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " +
				"		JOIN ( " +
				"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO," +
				"					proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
				"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
				"					JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
				"						AND etapa.ID_TP_ETAPA = :etapaHomologacao " +
				"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO  " +
				"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
				"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"						AND ID_PROP_TP_SITUACAO IN (:homologadoCTC,:homologadoReconsideracaoCTC) " +
				"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
				"				GROUP BY proposta.ID_PROP_PROGRAMA" +
				"		) ultimoContexto ON ultimoContexto.ID_PROPOSTA = prop.ID_PROP_PROGRAMA " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO "+
				"	  JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"	  JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
				"	  JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
				"  	  JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp  ON fichaProp.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"	  JOIN CURSO.CURSO_PPG curso ON curso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +	
				"	  JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = curso.ID_PROGRAMA " +
				"	  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes  ON progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
				"	  	AND progIes.IN_IES_PRINCIPAL = :principal " +
				"	  LEFT JOIN ( " +
				"	  			SELECT relProgIes.ID_PROGRAMA_SNPG, " +
				"	  				coord.ID_PESSOA, " +
				"	  				coord.NM_PESSOA, " +
				"	  				ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"	  				ir.DS_IDENTIFICADOR_REGISTRADO, " +
				"	  				email.ID_CORREIO_ELETRONICO, " +
				"	  				email.DS_CORREIO_ELETRONICO, " +
				"	  				tel.ID_TELEFONE, " +
				"	  				tel.CD_AREA, " +
				"	  				tel.NR_TELEFONE, " +
				"	  				superPapel.ID_PESSOA AS ID_IES " +
				"	  			FROM CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes " +
				"	  				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel  ON relProgIes.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
				"	  				JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO ON relO.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
				"	  				JOIN CORPORATIVO.PAPEL_PESSOA papel  ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"	  				JOIN CORPORATIVO.PAPEL_PESSOA superPapel  ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL " +
				"	  				JOIN CORPORATIVO.PESSOA coord  ON papel.ID_PESSOA = coord.ID_PESSOA " +
				"	  				LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir  ON ir.ID_PESSOA = coord.ID_PESSOA " +
				"	  					AND ir.ID_TIPO_IDENTIFICADOR IN (:CPF) " +
				"	  				LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email  ON email.ID_PESSOA = coord.ID_PESSOA " +
				"	  					AND email.ID_FINALIDADE_ENDERECO IN (:contato) " +
				"	  					AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"	  				LEFT JOIN CORPORATIVO.TELEFONE tel  ON tel.ID_PESSOA = coord.ID_PESSOA " +
				"	  					AND tel.ID_FINALIDADE_ENDERECO IN (:contato) " +
				"	  					AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"	  			WHERE (relProgIes.DT_FIM_VIGENCIA IS NULL OR relProgIes.DT_FIM_VIGENCIA >= :hoje) " +
				"	  				AND ( relO.dt_fim_relacionamento IS NULL OR TRUNC(relO.dt_fim_relacionamento) >= TRUNC(:hoje) ) " +
				"	  ) coordenador ON coordenador.ID_PROGRAMA_SNPG = prog.ID_PROGRAMA " +
				"	  	AND coordenador.ID_IES = progIes.ID_INSTITUICAO_ENSINO " +
				"	  WHERE 1 = 1 ";
		
		if (whereNumAno)
			from += "		AND prop.NR_SOLICITACAO = :num AND prop.AN_SOLICITACAO = :ano ";
		if (whereIes)
			from += "		AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereNomePrograma)
			from += "		AND " + SQLUtil.gerarLikeSemAcentos("prog.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " ";
		if (whereModalidade)
			from += "		AND modalidade.ID_PROGRAMA_MODALIDADE = :mod ";
		if (whereArea)
			from += "		AND area.ID_AREA_AVALIACAO = :area ";
		if (whereCalendario)
			from += "		AND calendario.ID_CALENDARIO_EVENTO = :cal ";
		if (whereInicial && whereFinal)
			from += "		AND TRUNC(prop.DH_CADASTRO) BETWEEN :periodoInicial AND :periodoFinal ";
		else if (whereInicial)
			from += "		AND :periodoInicial <= TRUNC(situacao.dh_cadastro)" ;
		else if (whereFinal)
			from += "		AND TRUNC(situacao.dh_cadastro) <= :periodoFinal";
		if (whereEtapa)
			from += "		AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
			
		from += " ORDER BY prop.NR_SOLICITACAO ASC, prop.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(select+from);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("CPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("etapaHomologacao", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("homologadoCTC", TipoSituacaoProposta.ANALISADA_CTC);
		q.setParameter("homologadoReconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		q.setParameter("finalidade", new Character('S'));
		
		if (whereNumAno) {
			q.setParameter("num", num);
			q.setParameter("ano", ano);
		}
		if (whereIes)
			q.setParameter("ies", ies);
		if (whereNomePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		if (whereModalidade)
			q.setParameter("mod", modalidade);
		if (whereArea)
			q.setParameter("area", area);
		if (whereCalendario)
			q.setParameter("cal", calendario);
		if (whereInicial && whereFinal){
			q.setParameter("periodoInicial", periodoInicial);
			q.setParameter("periodoFinal", periodoFinal);
		}else if (whereInicial)
			q.setParameter("periodoInicial", periodoInicial);
		else if (whereFinal)
			q.setParameter("periodoFinal", periodoFinal);
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT Count( DISTINCT prop.ID_PROP_PROGRAMA)  " + from);
			
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("CPF", TipoIdentificadorRegistrado.CPF);
			count.setParameter("hoje", new Date(), TemporalType.DATE);
			count.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
			count.setParameter("etapaHomologacao", TipoEtapa.HOMOLOGACAO_CTC);
			count.setParameter("homologadoCTC", TipoSituacaoProposta.ANALISADA_CTC);
			count.setParameter("homologadoReconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
			count.setParameter("finalidade", new Character('S'));
			
			if (whereNumAno) {
				count.setParameter("num", num);
				count.setParameter("ano", ano);
			}
			if (whereIes)
				count.setParameter("ies", ies);
			if (whereNomePrograma)
				count.setParameter("nomePrograma", nomePrograma);
			if (whereModalidade)
				count.setParameter("mod", modalidade);
			if (whereArea)
				count.setParameter("area", area);
			if (whereCalendario)
				count.setParameter("cal", calendario);
			if (whereInicial && whereFinal){
				count.setParameter("periodoInicial", periodoInicial);
				count.setParameter("periodoFinal", periodoFinal);
			}else if (whereInicial)
				count.setParameter("periodoInicial", periodoInicial);
			else if (whereFinal)
				count.setParameter("periodoFinal", periodoFinal);
			if (whereEtapa)
				count.setParameter("etapa", etapa);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.inicializaDados();
			
			Programa programa = new Programa();
			programa.inicializarVariaveis();
			
			proposta.setId(((BigDecimal) obj[i++]).longValue());
			proposta.setNumero(((BigDecimal) obj[i++]).longValue());
			proposta.setAno(((BigDecimal) obj[i++]).longValue());
			
			programa.setId(((BigDecimal) obj[i++]).longValue());
			programa.setCodigo((String) obj[i++]);
			programa.setNome((String) obj[i++]);
			programa.setModalidade(new ProgramaModalidade(((BigDecimal) obj[i++]).longValue()));
			programa.getModalidade().setNome((String) obj[i++]);
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setId(((BigDecimal) obj[i++]).longValue());
			programa.getAreaConhecimento().setNome((String) obj[i++]);
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(((BigDecimal) obj[i++]).longValue()));
			programa.getAreaConhecimento().getAreaAvaliacao().setNome((String) obj[i++]);
			
			if(obj[i] != null) {
				PessoaFisica coord = new PessoaFisica(((BigDecimal) obj[i++]).longValue());
				coord.setNmPessoa((String) obj[i++]);
				coord.setIdentificadorRegistrado(new IdentificadorRegistrado());
				coord.getIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
				coord.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String) obj[i++]);
				coord.setCorreioEletronico(new CorreioEletronico());
				coord.setTelefone(new Telefone());
				
				Object idEmail = obj[i++];
				Object dsEmail = obj[i++];
				Object idTel = obj[i++];
				Object cdTel = obj[i++];
				Object nrTel = obj[i++];
				
				if (ValidatorUtil.isNotEmpty(idEmail)){
					coord.getCorreioEletronico().setId(((BigDecimal) idEmail).longValue());
					coord.getCorreioEletronico().setDsCorreioEletronico((String) dsEmail);
				}
				
				if (ValidatorUtil.isNotEmpty(idTel)){
					coord.getTelefone().setId(((BigDecimal) idTel).longValue());
					coord.getTelefone().setCdArea((String) cdTel);
					coord.getTelefone().setNrTelefone((String) nrTel);
				}
				
				programa.setCoordenadorPrograma(new CoordenadorPrograma());
				programa.getCoordenadorPrograma().inicializaDados();
				programa.getCoordenadorPrograma().getRelacionamento().getSubPapel().setPessoa(coord);
			} else {
				i+=9;
			}
			
			programa.setIesPrincipal(new InstituicaoEnsino(((BigDecimal) obj[i++]).longValue()));
			programa.getIesPrincipal().setSgInstituicaoEnsino((String) obj[i++]);
			programa.getIesPrincipal().setNmPessoa((String) obj[i++]);
			
			proposta.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			proposta.getSituacao().setDataCadastro((Date) obj[i++]);
			proposta.setProgramaCriado(programa);
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.setId(parseLong(obj[i++]));
			ficha.setProposta(proposta);
			ficha.setEtapaHomologacao(new EtapaAvaliacao());
			ficha.getEtapaHomologacao().setId(parseLong(obj[i++]));
			ficha.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			resultado.add(ficha);
		}
		
		return resultado;
	}
	
	public Map<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>> findDadosRelatorioReuniaoCTC(Long etapa, Long ies, List<Long> areas, Long modalidade, Date dataInicio, Date dataFim, boolean emDiligencia){
		
		boolean whereEtapa = ValidatorUtil.isNotEmpty(etapa);
		boolean whereIes  = ValidatorUtil.isNotEmpty(ies);
		boolean whereArea  = ValidatorUtil.isNotEmpty(areas);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(modalidade);
		
		String sql = "SELECT proposta.ID_PROP_PROGRAMA,proposta.NR_SOLICITACAO,proposta.AN_SOLICITACAO, proposta.ID_PROGRAMA_MODALIDADE, " +
				"			 sitProp.ID_PROP_SITUACAO,tpSitProp.ID_PROP_TP_SITUACAO,tpSitProp.NM_PROP_TP_SITUACAO," +
				"			 area.ID_AREA_AVALIACAO,area.NM_AREA_AVALIACAO," +
				"			 propCurso.ID_PROP_CURSO,propCurso.NM_PROP_CURSO,grau.ID_grau_academico,grau.NM_grau_academico," +
				"			 fichaProp.ID_FICHA_AVALIACAO_PROPOSTA, " +
				"			 preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 preenchimento.VL_NOTA_MESTRADO as notaM,preenchimento.VL_NOTA_DOUTORADO as notaD," +
				"			 preenchimento.VL_NOTA_CTC as notaMCTC,preenchimento.VL_NOTA_DOUTORADO_CTC as notaDCTC," +
				"			 recon.ID_RECONSIDERACAO," +
				"			 recon.VL_NOTA_MESTRADO as notaMRecon,recon.VL_NOTA_DOUTORADO as notaDRecon," +
				"			 recon.VL_NOTA_MESTRADO_CTC as notaMReconCTC,recon.VL_NOTA_DOUTORADO_CTC as notaDReconCTC," +
				"			 ies.ID_INSTITUICAO_ENSINO,ies.SG_INSTITUICAO_ENSINO,pessoaIes.NM_PESSOA AS nmIes," +
				"			 uf.ID_UF,uf.NM_UF, uf.sg_uf,regiao.ID_REGIAO,regiao.NM_REGIAO," +
				"			 rel.ID_RELACIONAMENTO, " +
				"			 pessoaRelator.ID_PESSOA as idRelator,pessoaRelator.NM_PESSOA as nmRelator," +
				"			 con.ID_CONTEXTO_AVALIACAO,con.DH_INICIO_CONTEXTO,con.DH_FIM_CONTEXTO," +
				"			 periodo.ID_PERIODO_AVALIACAO,periodo.NM_PERIODO_AVALIACAO," +
				"			 etapa.ID_ETAPA_AVALIACAO,etapa.NM_ETAPA_AVALIACAO, etapa.ID_SUBTP_ETAPA, etapa.DT_INICIO, etapa.DT_FIM" +
				"	  FROM PPG_PCN.PROP_PROGRAMA proposta " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO" +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"			AND propIes.IN_IES_PRINCIPAL = :principal" +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO" +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
				"		JOIN CORPORATIVO.ENDERECO_FISICO endIes ON endIes.ID_PESSOA = pessoaIes.ID_PESSOA " +
				"			AND endIes.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
				"			AND endIes.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
				"		JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endIes.ID_MUNICIPIO" +
				"		JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF" +
				"		JOIN CORPORATIVO.REGIAO regiao ON regiao.ID_REGIAO = uf.ID_REGIAO" +
				"		JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
				"		JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico" +
				"		JOIN PPG_PCN.PROP_SITUACAO sitProp ON sitProp.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO" +
				"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProp ON tpSitProp.ID_PROP_TP_SITUACAO = sitProp.ID_PROP_TP_SITUACAO" +
				"		JOIN (" +
				"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
				"					   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
				"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
				"					JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
				"						AND etapa.ID_TP_ETAPA = :etapaCtc " +
				"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
				"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"						AND ID_PROP_TP_SITUACAO IN (:analisadaCTC,:reconsideracaoCTC) " +
				"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
				"				GROUP BY proposta.ID_PROP_PROGRAMA " +
				"			) ultimoContexto ON ultimoContexto.ID_PROPOSTA = proposta.ID_PROP_PROGRAMA " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"			AND ent.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO " +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO" +
				"		LEFT JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relator ON relator.ID_CONTEXTO_AVALIACAO = con.ID_CONTEXTO_AVALIACAO " +
				"			AND relator.IN_RELATOR_CTC = :relator" +
				"		LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relator.ID_RELACIONAMENTO" +
				"		LEFT JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL" +
				"		LEFT JOIN CORPORATIVO.PESSOA pessoaRelator ON pessoaRelator.ID_PESSOA = subPapel.ID_PESSOA" +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"		LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"	  WHERE 1=1 ";
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereArea)
			sql += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areas);
		if (whereModalidade)
			sql += " AND proposta.ID_PROGRAMA_MODALIDADE = :modalidade ";
		if( ValidatorUtil.isNotEmpty(dataInicio) &&  ValidatorUtil.isNotEmpty(dataFim))
			sql += " AND ((TRUNC(con.DH_INICIO_CONTEXTO) BETWEEN :dataInicio AND :dataFim) AND (TRUNC(con.DH_FIM_CONTEXTO) BETWEEN :dataInicio AND :dataFim)) ";
		else if( ValidatorUtil.isNotEmpty(dataInicio))
			sql += " AND (TRUNC(con.DH_INICIO_CONTEXTO) >= :dataInicio) ";
		else if( ValidatorUtil.isNotEmpty(dataFim))
			sql += " AND (TRUNC(con.DH_FIM_CONTEXTO) <= :dataFim)";
		
		if(emDiligencia)
			sql += " AND tpSitProp.ID_PROP_TP_SITUACAO IN (:emDiligencia,:reavalicaoCtc) ";
		else
			sql += " AND tpSitProp.ID_PROP_TP_SITUACAO NOT IN (:emDiligencia,:reavalicaoCtc) ";
		
		sql += "	  ORDER BY proposta.NR_SOLICITACAO ASC, proposta.AN_SOLICITACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("finalidadeContato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("principalFinalidade", new Character('S'));
		q.setParameter("relator", Boolean.TRUE);
		q.setParameter("emDiligencia", TipoSituacaoProposta.EM_DILIGENCIA);
		q.setParameter("reavalicaoCtc", TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC);
		q.setParameter("analisadaCTC", TipoSituacaoProposta.ANALISADA_CTC);
		q.setParameter("reconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		if (whereIes)
			q.setParameter("ies", ies);
		if (whereModalidade)
			q.setParameter("modalidade", modalidade);
		if( ValidatorUtil.isNotEmpty(dataInicio) &&  ValidatorUtil.isNotEmpty(dataFim)){
			q.setParameter("dataInicio", dataInicio,TemporalType.DATE);
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		} else if( ValidatorUtil.isNotEmpty(dataInicio))
			q.setParameter("dataInicio", dataInicio,TemporalType.DATE);
		else if( ValidatorUtil.isNotEmpty(dataFim))
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		
		List<Object[]> result = q.getResultList();
		Map<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>> resultado = new HashMap<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaPrograma prop = new PropostaPrograma();
			prop.inicializaDados();
			prop.inicializaListas();
			prop.setId(parseLong(obj[i++]));
			prop.setNumero(parseLong(obj[i++]));
			prop.setAno(parseLong(obj[i++]));
			prop.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			prop.getSituacao().setId(parseLong(obj[i++]));
			prop.getSituacao().getTipo().setId(parseLong(obj[i++]));
			prop.getSituacao().getTipo().setNome(parseString(obj[i++]));
			prop.getAreaAvaliacao().setId(parseLong(obj[i++]));
			prop.getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.inicializaDados();
			propCurso.setId(parseLong(obj[i++]));
			propCurso.setNomeCurso(parseString(obj[i++]));
			propCurso.getGrauAcademico().setId(parseLong(obj[i++]));
			propCurso.getGrauAcademico().setNome(parseString(obj[i++]));
			
			FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.inicializaDados();
			fichaProposta.setId(parseLong(obj[i++]));
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			preenchimento.setNota(parseLong(obj[i++]));
			preenchimento.setNotaDoutorado(parseLong(obj[i++]));
			preenchimento.setNotaCtc(parseLong(obj[i++]));
			preenchimento.setNotaDoutoradoCtc(parseLong(obj[i++]));
			
			Long idReconsideracao = parseLong(obj[i++]);
			Long notaMestrado = parseLong(obj[i++]);
			Long notaDoutorado = parseLong(obj[i++]);
			Long notaMestradoCtc = parseLong(obj[i++]);
			Long notaDoutoradoCtc = parseLong(obj[i++]);
			preenchimento.setReconsideracao(null);
			if (idReconsideracao != null){
				preenchimento.setReconsideracao(new Reconsideracao());
				preenchimento.getReconsideracao().setId(idReconsideracao);
				preenchimento.getReconsideracao().setNotaMestrado(notaMestrado);
				preenchimento.getReconsideracao().setNotaDoutorado(notaDoutorado);
				preenchimento.getReconsideracao().setNotaMestradoCtc(notaMestradoCtc);
				preenchimento.getReconsideracao().setNotaDoutoradoCtc(notaDoutoradoCtc);
			} 
			
			PropostaInstituicaoEnsino propIes = new PropostaInstituicaoEnsino();
			propIes.inicializaDados();
			propIes.getInstituicao().setId(parseLong(obj[i++]));
			propIes.getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			propIes.getInstituicao().setNmPessoa(parseString(obj[i++]));
			propIes.getInstituicao().setEnderecoFisico(new EnderecoFisico());
			propIes.getInstituicao().getEnderecoFisico().inicializaDados();
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().setUf(new Uf());
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().setId(parseLong(obj[i++]));
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().setNmUf(parseString(obj[i++]));
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().setSgUf(parseString(obj[i++]));
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().setRegiao(new Regiao());
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().getRegiao().setId(parseLong(obj[i++]));
			propIes.getInstituicao().getEnderecoFisico().getMunicipio().getUf().getRegiao().setNmRegiao(parseString(obj[i++]));
			
			PessoaFisica relator = new PessoaFisica();
			RelacionamentoPessoa relConsultor = new RelacionamentoPessoa(parseLong(obj[i++]));
			relConsultor.inicializarDados();
			relator.setId(parseLong(obj[i++]));
			relator.setNmPessoa(parseString(obj[i++]));
			relConsultor.getSubPapel().setPessoa(relator);
			
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			contexto.setId(parseLong(obj[i++]));
			contexto.setDataInicial(parseDate(obj[i++]));
			contexto.setDataFinal(parseDate(obj[i++]));
			EtapaAvaliacao etapaAval = new EtapaAvaliacao();
			etapaAval.setPeriodoAvaliacao(new PeriodoAvaliacao());
			etapaAval.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			etapaAval.getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			etapaAval.setId(parseLong(obj[i++]));
			etapaAval.setNmEtapaAvaliacao(parseString(obj[i++]));
			etapaAval.setSubtipoEtapa(new SubtipoEtapa());
			etapaAval.getSubtipoEtapa().setId(parseLong(obj[i++]));
			etapaAval.setDataInicial(parseDate(obj[i++]));
			etapaAval.setDataFinal(parseDate(obj[i++]));
			contexto.setEtapaAvaliacao(etapaAval);
			contexto.setConsultores(new ArrayList<RelacionamentoPessoa>());
			contexto.getConsultores().add(relConsultor);
			
			prop.setIntituicaoEnsino(propIes);
			prop.getPropostasCurso().add(propCurso);
			fichaProposta.setProposta(prop);
			fichaProposta.setPreenchimentoFicha(preenchimento);
			fichaProposta.setClientelaHomologacao(contexto);
			
			if (!resultado.containsKey(etapaAval))
				resultado.put(etapaAval, new HashMap<ProgramaModalidade,List<FichaAvaliacaoProposta>>());

			if (!resultado.get(etapaAval).containsKey(prop.getModalidade())) 
				resultado.get(etapaAval).put(prop.getModalidade(), new ArrayList<FichaAvaliacaoProposta>());
			
			if (!resultado.get(etapaAval).get(prop.getModalidade()).contains(fichaProposta)) 
				resultado.get(etapaAval).get(prop.getModalidade()).add(fichaProposta);
			else {
				int index = resultado.get(etapaAval).get(prop.getModalidade()).indexOf(fichaProposta);
				
				if (!resultado.get(etapaAval).get(prop.getModalidade()).get(index).getClientelaHomologacao().getConsultores().contains(relConsultor))
					resultado.get(etapaAval).get(prop.getModalidade()).get(index).getClientelaHomologacao().getConsultores().add(relConsultor);
				if (!resultado.get(etapaAval).get(prop.getModalidade()).get(index).getProposta().getPropostasCurso().contains(propCurso))
					resultado.get(etapaAval).get(prop.getModalidade()).get(index).getProposta().getPropostasCurso().add(propCurso);
				
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} vinculadas à propostas não publicadas
	 * 
	 * @param idArea
	 * @param minterDinter
	 * @param idsSituacoes
	 * @return
	 */
	public List<AreaAvaliacao> findAreaAvaliacaoVinculadasPropostaNaoPublicada(){
		String hql = 	" SELECT DISTINCT area.id, area.nome ";
		
			 hql +=	" FROM FichaAvaliacaoProposta fichaProposta " +
			 		" JOIN fichaProposta.proposta proposta " +
					" JOIN proposta.areaAvaliacao area ";
		
		hql += 	" JOIN fichaProposta.preenchimentoFicha preenchimentoFicha " +
				" WHERE area.id < :idAreaMaxima " +
				" AND preenchimentoFicha.dataDisponivel IS NULL " +
				" AND proposta.situacao.tipo.id = :homologadaCTC " +
				" AND proposta.isSuspensa = " + Boolean.FALSE;
		
		hql += " ORDER BY area.nome ";	
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		q.setParameter("homologadaCTC", TipoSituacaoProposta.ANALISADA_CTC);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId((Long)obj[i++]);
			a.setNome((String)obj[i++]);
			
			areas.add(a);
		}
		
		return areas;
	}
	
	public List<AbstractFichaAvaliacao> findGeral(List<Long> ies, String nomePrograma, long periodo, long etapa, long modalidade, List<Long> situacao, long numProposta, 
			long anoProposta, long tipo, List<Long> area, boolean somenteReconsideracao, Integer situacaoAprovado, PaginacaoListagem paginacao){
		
		boolean whereIes = ValidatorUtil.isNotEmpty(ies);
		boolean whereNome = ValidatorUtil.isNotEmpty(nomePrograma);
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(periodo);
		boolean whereEtapa = ValidatorUtil.isNotEmpty(etapa);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(modalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(situacao);
		boolean whereNumero = ValidatorUtil.isNotEmpty(numProposta);
		boolean whereAno = ValidatorUtil.isNotEmpty(anoProposta);
		boolean whereTipo = ValidatorUtil.isNotEmpty(tipo);
		boolean whereArea = ValidatorUtil.isNotEmpty(area);
		boolean whereSituacaoAprovado = (situacaoAprovado !=  null);
		
		String projecao = "SELECT DISTINCT proposta.ID_PROP_PROGRAMA," +
					 "		 proposta.NR_SOLICITACAO," +
					 "		 proposta.AN_SOLICITACAO," +
					 "		 proposta.NM_PROGRAMA as NOME_PROPOSTA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 programa.NM_PROGRAMA," +
					 "		 ies.ID_INSTITUICAO_ENSINO," +
					 "		 ies.SG_INSTITUICAO_ENSINO," +
					 "		 pessoaIes.NM_PESSOA," +
					 "		 area.ID_AREA_AVALIACAO," +
					 "		 area.NM_AREA_AVALIACAO," +
					 "		 modalidade.ID_PROGRAMA_MODALIDADE," +
					 "		 modalidade.NM_PROGRAMA_MODALIDADE," +
					 //"		 ficha.ID_FICHA_AVALIACAO, " +
					 //"		 fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					 "		 COALESCE(fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, 0), " +
					 "		 COALESCE(preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, 0)," +
					 "		 COALESCE(sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA, 0)," +
					 "		 COALESCE(tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID, :idNaoPreenchida)," +
					 "		 COALESCE(tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, :naoPreenchida)," +
					 "		 COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		String from = " FROM PPG_AVALIACAO.FICHA_AVALIACAO ficha" +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacaoFicha ON situacaoFicha.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO " +
					 "		AND proposta.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
					 "	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " +
					 "	LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		
		if (wherePeriodo || whereEtapa)
			from += "  JOIN ( " +
					" 	SELECT pp.ID_PROP_PROGRAMA, ea.ID_ETAPA_AVALIACAO, ea.ID_PERIODO_AVALIACAO, ROW_NUMBER() OVER (PARTITION BY pp.ID_PROP_PROGRAMA ORDER BY ca.DH_FIM_CONTEXTO DESC) AS NUM " +
					" 	FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA eap " +
					" 	 JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO ca ON ca.ID_CONTEXTO_AVALIACAO = eap.ID_CONTEXTO_AVALIACAO " +
					" 	 JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ea ON ea.ID_ETAPA_AVALIACAO = ca.ID_ETAPA_AVALIACAO " +
					" 	 JOIN PPG_PCN.PROP_PROGRAMA pp ON pp.ID_PROP_PROGRAMA = eap.ID_PROP_PROGRAMA " +
					"	GROUP BY pp.ID_PROP_PROGRAMA, ea.ID_ETAPA_AVALIACAO, ea.ID_PERIODO_AVALIACAO, ca.DH_FIM_CONTEXTO " +
					" ) e ON e.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA AND e.NUM = 1 ";
					 
		from += 	 " WHERE situacaoFicha.TP_SIT_FICHA_AREA_AVALIACAO = :fichaAreaChancelada " +
					 "	AND propIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND EXISTS(" +
					 "				SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO c " +
					 "					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA e ON e.ID_CONTEXTO_AVALIACAO = c.ID_CONTEXTO_AVALIACAO " +
					 "				WHERE c.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO " +
					 "					AND c.ID_ETAPA_AVALIACAO = etapa.ID_ETAPA_AVALIACAO " +
					 "					AND e.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA) ";
		String order = " ORDER BY proposta.ID_PROP_PROGRAMA";
		
		if (whereNumero)
			from += " AND proposta.NR_SOLICITACAO = :num ";
		
		if (whereAno)
			from += " AND proposta.AN_SOLICITACAO = :ano ";
		
		if (whereIes)
			from += " AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (whereNome){
			from += " AND ("+SQLUtil.gerarLikeSemAcentos("proposta.NM_PROGRAMA", ":nome")+"" +
					"OR "+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nome")+
					"OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nome")+") ";
		}
		
		if (wherePeriodo)
			from += " AND e.ID_PERIODO_AVALIACAO = :periodo ";
		
		if (whereEtapa)
			from += " AND e.ID_ETAPA_AVALIACAO = :etapa ";
		
		if (whereArea)
			from += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", area);
		
		if (whereModalidade)
			from += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereTipo)
			from += " AND etapa.ID_TP_AVALIACAO = :tipo ";
		
		if (whereSituacao){
			from += " AND ("+SQLUtil.gerarStringIn("tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID", situacao);
			if (situacao.contains(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA))
				from += " OR tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID IS NULL ";
			from += ") ";
		}

		if (whereSituacaoAprovado)
			from += " AND preenchimento.IN_APROVADA = :situacaoAprovado ";


		if (somenteReconsideracao)
			from += "AND EXISTS ( SELECT 1 FROM PPG_PCN.PROP_SITUACAO sitAvaliacaoP WHERE sitAvaliacaoP.ID_PROP_TP_SITUACAO = :idPropTpSituacao " +
								"	AND sitAvaliacaoP.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA) ";
		
		Query q = getEntityManager().createNativeQuery(projecao + from + order);
		
		q.setParameter("idNaoPreenchida", 0);
		q.setParameter("naoPreenchida", "NÃO PREENCHIDA");
		q.setParameter("fichaAreaChancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("principal", Boolean.TRUE);
		
		if (whereNumero)
			q.setParameter("num", numProposta);
		
		if (whereAno)
			q.setParameter("ano",anoProposta);
		
		if (whereNome)
			q.setParameter("nome","%"+nomePrograma+"%");
		
		if (wherePeriodo)
			q.setParameter("periodo",periodo);
		
		if (whereEtapa)
			q.setParameter("etapa",etapa);
		
		if (whereModalidade)
			q.setParameter("modalidade",modalidade);
		
		if (whereTipo)
			q.setParameter("tipo",tipo);

		if (whereSituacaoAprovado)
			q.setParameter("situacaoAprovado",situacaoAprovado);
		
		if (somenteReconsideracao)
			q.setParameter("idPropTpSituacao", TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(proposta.ID_PROP_PROGRAMA) "+from+order);
			
			qCount.setParameter("fichaAreaChancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("principal", Boolean.TRUE);
			
			if (whereNumero)
				qCount.setParameter("num", numProposta);
			
			if (whereAno)
				qCount.setParameter("ano",anoProposta);
			
			if (whereNome)
				qCount.setParameter("nome",nomePrograma);
			
			if (wherePeriodo)
				qCount.setParameter("periodo",periodo);
			
			if (whereEtapa)
				qCount.setParameter("etapa",etapa);
			
			if (whereModalidade)
				qCount.setParameter("modalidade",modalidade);
			
			if (whereTipo)
				qCount.setParameter("tipo",tipo);

			if (whereSituacaoAprovado)
				qCount.setParameter("situacaoAprovado", situacaoAprovado);
			
			if (somenteReconsideracao)
				qCount.setParameter("idPropTpSituacao", TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setMaxResults(paginacao.getMaxResult());
			q.setFirstResult(paginacao.getFirstResult());
		}
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(parseLong(obj[i++]));
			ficha.getProposta().setNumero(parseLong(obj[i++]));
			ficha.getProposta().setAno(parseLong(obj[i++]));
			ficha.getProposta().setNomePrograma(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setId(parseLong(obj[i++]));
			ficha.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setNome(parseString(obj[i++]));
			
			ficha.getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			ficha.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			ficha.getProposta().setAreaAvaliacao(new AreaAvaliacao(parseInteger(obj[i++]), parseString(obj[i++])));
			ficha.getProposta().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getProposta().getModalidade().setNome(parseString(obj[i++]));
			
			//ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			//ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++]), parseString(obj[i++])));
			
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			resultado.add(ficha);
		}
		
		return resultado;
	}
	
	public FichaAvaliacaoProposta findByIdPrograma(long idPrograma) {
		String sql = " SELECT fichaProp.ID_FICHA_AVALIACAO_PROPOSTA, proposta.ID_PROP_PROGRAMA " +
				" FROM CURSO.CURSO_PPG curso " +
				" JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = curso.ID_PROP_PROGRAMA " +
				" JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				" WHERE curso.ID_PROGRAMA = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.setId(parseLong(obj[0]));
			ficha.setProposta(new PropostaPrograma(parseLong(obj[1])));
			
			return ficha;
		} catch (NoResultException nr) {
			return null;
		}
	}
	
	public Map<Long, FichaAvaliacaoProposta> findByTipoSituacao(List<Long> idsFichas, long idTipoSituacao) {
		String sql = " SELECT "+
				"		proposta.ID_PROP_PROGRAMA,	"+
				"		fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA,	"+
				"		fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA,	"+
				"		fichaPreen.IN_APROVADA_CTC,	"+
				"		fichaPreen.VL_NOTA_CTC,	"+
				"		fichaPreen.IN_APROVADA_DOUTORADO_CTC,	"+
				"		fichaPreen.VL_NOTA_DOUTORADO_CTC,	"+
				"	   COALESCE(fichaProposta.dt_recomendacao_recon, fichaProposta.DT_RECOMENDACAO) AS DT_RECOMENDACAO,	" + 
				"		propSituacao.ID_PROP_SITUACAO,	" + 
				"		propSituacao.DH_CADASTRO " +
				"	FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta	"+
				"	JOIN ppg_pcn.PROP_PROGRAMA proposta ON	"+
				"		proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA	"+
				"	JOIN PPG_PCN.PROP_SITUACAO propSituacao ON	"+
				"		propSituacao.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO	"+
				"	JOIN PPG_PCN.PROP_TP_SITUACAO propTipoSituacao ON	"+
				"		propTipoSituacao.ID_PROP_TP_SITUACAO = propSituacao.ID_PROP_TP_SITUACAO	"+
				"	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON 	"+
				"		propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA	"+
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON 	"+
				"		fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA	"+
				"	WHERE propIes.IN_IES_PRINCIPAL = :principal	"+
				"	AND propTipoSituacao.ID_PROP_TP_SITUACAO = :tipoSituacaoProposta	"+
				"	AND "+SQLUtil.gerarStringIn("fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA", idsFichas) ;
			
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("tipoSituacaoProposta", idTipoSituacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, FichaAvaliacaoProposta> resultado = new HashMap<Long, FichaAvaliacaoProposta>();
		
		for (Object[] obj : result){
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaCtcB(aprovadaCtc == null ? 2 : aprovadaCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaCtc(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaDoutoradoCtc = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaDoutoradoCtcB(aprovadaDoutoradoCtc == null ? 2 : aprovadaDoutoradoCtc.intValue());
			ficha.getPreenchimentoFicha().setNotaDoutoradoCtc(((BigDecimal) obj[i++]).longValue());
			ficha.setDataHomologacaoReconsideracao((Date) obj[i++]);
			ficha.getProposta().setSituacao(new PropostaSituacao());
			ficha.getProposta().getSituacao().setId((((BigDecimal) obj[i++]).longValue()));
			ficha.getProposta().getSituacao().setDataCadastro((Date) obj[i++]);
			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
		}
		
		return resultado;
	}
	
	
	public List<AbstractFichaAvaliacao> findByFichasProposta(List<Long> fichas){
		
		String projecao = "SELECT proposta.ID_PROP_PROGRAMA," +
					 "		 proposta.NR_SOLICITACAO," +
					 "		 proposta.AN_SOLICITACAO," +
					 "		 proposta.NM_PROGRAMA as NOME_PROPOSTA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 programa.NM_PROGRAMA," +
					 "		 ies.ID_INSTITUICAO_ENSINO," +
					 "		 ies.SG_INSTITUICAO_ENSINO," +
					 "		 pessoaIes.NM_PESSOA," +
					 "		 area.ID_AREA_AVALIACAO," +
					 "		 area.NM_AREA_AVALIACAO," +
					 "		 modalidade.ID_PROGRAMA_MODALIDADE," +
					 "		 modalidade.NM_PROGRAMA_MODALIDADE," +
					 " 		 areaSubmissao.ID_AREA_AVALIACAO AS ID_AREA_SUBMISSAO, " +
					 "  	 areaSubmissao.NM_AREA_AVALIACAO AS NM_AREA_SUBMISSAO, " +
					 "		 ficha.ID_FICHA_AVALIACAO, " +
					 "		 fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					 "		 areaF.ID_AREA_AVALIACAO AS ID_AREA_F," +
					 "		 areaF.NM_AREA_AVALIACAO AS NM_AREA_F," +
					 "		 etapa.ID_ETAPA_AVALIACAO," +
					 "		 periodo.ID_PERIODO_AVALIACAO," +
					 "		 periodo.NM_PERIODO_AVALIACAO," +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
					 "		 preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA," +
					 "		 tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID, " +
					 "		 tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, " +
					 "		 COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		String from = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " +
					  "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " +
					  "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA" +
					  "		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH" +
					  "		LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					  "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO areaF ON areaF.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
					  "		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					  "		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA" +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO areaSubmissao ON areaSubmissao.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO_SUBMISSAO " +
					  "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
					  "		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
					  "		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					  "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
					  "		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  " +
					  " WHERE propIes.IN_IES_PRINCIPAL = :principal " +
					  " 	AND "+SQLUtil.gerarStringIn("fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA", fichas);
		String order = " ORDER BY proposta.ID_PROP_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(projecao + from + order);
		q.setParameter("principal", Boolean.TRUE);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(parseLong(obj[i++]));
			ficha.getProposta().setNumero(parseLong(obj[i++]));
			ficha.getProposta().setAno(parseLong(obj[i++]));
			ficha.getProposta().setNomePrograma(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setId(parseLong(obj[i++]));
			ficha.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setNome(parseString(obj[i++]));
			
			ficha.getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			ficha.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			ficha.getProposta().setAreaAvaliacao(new AreaAvaliacao(parseInteger(obj[i++]), parseString(obj[i++])));
			ficha.getProposta().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getProposta().getModalidade().setNome(parseString(obj[i++]));

			ficha.getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseInteger(obj[i++]), parseString(obj[i++])));
			
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setArea(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setEtapa(new EtapaAvaliacao());
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().setPeriodoAvaliacao(new PeriodoAvaliacao());
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			ficha.setFicha(ficha.getPreenchimentoFicha().getFichaAvaliacao());
			ficha.setFichaArea(ficha.getPreenchimentoFicha().getFichaAreaAvaliacao());
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++]), parseString(obj[i++])));
			
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			resultado.add(ficha);
		}
		
		return resultado;
	}

	public AbstractFichaAvaliacao findDisponivelRecurso(long idPeriodo, Long numProposta, Integer anoProposta) {
		String sql = "SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, "+
					 "		 preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, "+
					 "		 reconsideracao.ID_RECONSIDERACAO, "+
					 "		 proposta.ID_PROP_PROGRAMA, " +
					 "		 proposta.NR_SOLICITACAO," +
					 "		 proposta.AN_SOLICITACAO,"+
					 "		 proposta.NM_PROGRAMA AS NM_PROPOSTA, "+
					 "		 programa.ID_PROGRAMA, "+
					 "		 programa.NM_PROGRAMA, "+
					 "		 programa.CD_PROGRAMA_PPG, "+
					 "		 ies.ID_INSTITUICAO_ENSINO, "+
					 "		 ies.SG_INSTITUICAO_ENSINO, "+
					 "		 pessoaIes.NM_PESSOA, "+
					 "		 areaA.ID_AREA_AVALIACAO, "+
					 "		 areaA.NM_AREA_AVALIACAO, "+
					 "		 modalidade.ID_PROGRAMA_MODALIDADE, "+
					 "		 modalidade.NM_PROGRAMA_MODALIDADE "+
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta "+
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA "+
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO "+
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "+
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA "+
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA "+
					 "	JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO "+
					 "	JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA "+
					 "		AND propostaIes.IN_IES_PRINCIPAL = :principal "+
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO "+
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO "+
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO "+
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE "+
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA "+
					 " WHERE etapa.ID_PERIODO_AVALIACAO = :periodo  "+
					 "	AND ( ((reconsideracao.DT_DISPONIVEL IS NOT NULL OR reconsideracao.DT_DISPONIVEL <= :hoje) "+
					 "			AND situacao.ID_PROP_TP_SITUACAO = :resultadoPublicadoRec ) "+
					 "  OR reconsideracao.id_reconsideracao IS NULL " +
					 " 			AND situacao.ID_PROP_TP_SITUACAO = :resultadoPublicadoAvaliacao) " +
					 "	AND proposta.NR_SOLICITACAO = :numProposta "+
					 "	AND proposta.AN_SOLICITACAO = :anoProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("periodo", idPeriodo);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("resultadoPublicadoRec", TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
		q.setParameter("resultadoPublicadoAvaliacao", TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO);
		q.setParameter("numProposta", numProposta);
		q.setParameter("anoProposta", anoProposta);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FichaAvaliacaoProposta ficha = new FichaAvaliacaoProposta();
			ficha.inicializaDados();
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			ficha.getProposta().setId(parseLong(obj[i++]));
			ficha.getProposta().setNumero(parseLong(obj[i++]));
			ficha.getProposta().setAno(parseLong(obj[i++]));
			ficha.getProposta().setNomePrograma(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setId(parseLong(obj[i++]));
			ficha.getProposta().getPrograma().setNome(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			ficha.getProposta().getAreaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getProposta().getAreaAvaliacao().setNome(parseString(obj[i++]));
			ficha.getProposta().getModalidade().setId(parseLong(obj[i++]));
			ficha.getProposta().getModalidade().setNome(parseString(obj[i++]));
			
			return ficha;
		}
		
		return null;
	}
}