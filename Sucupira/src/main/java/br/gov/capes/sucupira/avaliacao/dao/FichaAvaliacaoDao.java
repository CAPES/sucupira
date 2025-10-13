package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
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
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.FiltroFichaAvaliacaoPreenchimentoDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável realizar as consultas que diz respeito às fichas de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAvaliacaoDao extends GenericDao{
	
	/**
	 * Responsável por realizar uma consulta geral das {@link FichaAvaliacao}
	 * 
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @param idModalidade
	 * @return
	 */
	public List<FichaAvaliacao> findGeral(Long idTipo, Long idPeriodo, Long idEtapa, Long idModalidade) {
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		
		String hql = "SELECT ficha " +
				"FROM FichaAvaliacao ficha " +
				"WHERE 1 = 1 ";
		
		if(whereTipo)
			hql += "AND ficha.etapa.tipoAvaliacao.id = :idTipo ";
		
		if(wherePeriodo)
			hql += "AND ficha.etapa.periodoAvaliacao.id = :idPeriodo ";
		
		if(whereEtapa)
			hql += "AND ficha.etapa.id = :idEtapa ";
		
		if(whereModalidade)
			hql += "AND ficha.modalidade.id = :idModalidade ";
		
		hql += "ORDER BY ficha.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(wherePeriodo)
			q.setParameter("idPeriodo", idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa", idEtapa);
		
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		@SuppressWarnings("unchecked")
		List<FichaAvaliacao> fichas = q.getResultList();
		
		return fichas;
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} de acordo com a {@link EtapaAvaliacao}
	 * 
	 * @param idEtapa
	 * @return
	 */
	public List<FichaAvaliacao> findByEtapa(Long idEtapa){
		String hql = "SELECT ficha " +
				"FROM FichaAvaliacao ficha " +
				"WHERE ficha.ativo = :ativo " +
				"AND ficha.etapa.id = :idEtapa " +
				"ORDER BY ficha.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("idEtapa", idEtapa);
		
		@SuppressWarnings("unchecked")
		List<FichaAvaliacao> fichas = q.getResultList();
		
		return fichas;
	}
	
	/**
	 * Responsável por recuperar a {@link EtapaAvaliacao} de acordo com a {@link FichaAvaliacaoPreenchida} 
	 * 
	 * @param idEtapa
	 * @return
	 */
	public EtapaAvaliacao findEtapaByFichaAvaliacaoPreenchida(Long idfichaAvaliacaoPreenchida){
		String hql = "SELECT ficha.etapa " +
				" FROM FichaAvaliacaoPreenchida preenchimento " +
				" JOIN preenchimento.fichaAvaliacao ficha" +
				" WHERE preenchimento.id = :idPreenchimento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimento", idfichaAvaliacaoPreenchida);
		q.setMaxResults(1);
		return (EtapaAvaliacao) q.getSingleResult();
	}
	
	/**
	 * Responsável por recuperar a {@link EtapaAvaliacao} de acordo com a {@link FichaAvaliacaoPreenchida} 
	 * 
	 * @param idEtapa
	 * @return
	 */
	public Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> findEtapaByFichaAvaliacaoPreenchida(List<Long> idfichaAvaliacaoPreenchida){
		String hql = "SELECT preenchimento.id, ficha.etapa " +
				" FROM FichaAvaliacaoPreenchida preenchimento " +
				" JOIN preenchimento.fichaAvaliacao ficha" +
				" WHERE "+SQLUtil.gerarStringIn("preenchimento.id", idfichaAvaliacaoPreenchida);
		
		Query q = getEntityManager().createQuery(hql);
		List<Object[]> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> resultado = new HashMap<FichaAvaliacaoPreenchida, EtapaAvaliacao>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			
			EtapaAvaliacao etapa = (EtapaAvaliacao) obj[i++];
			
			resultado.put(preenchimento, etapa);
		}
		
		return resultado;
	}
	
	/**
	 * Verifica se já existe uma {@link FichaAvaliacao} cadastrada para uma mesma etapa e 
	 * modalidade do programa
	 * 
	 * @param idFicha
	 * @param idEtapa
	 * @param idModalidade
	 * @return
	 */
	public boolean existeFichaAvaliacao(long idFicha, long idEtapa, long idModalidade, String nome){
		boolean whereFicha = ValidatorUtil.isNotEmpty(idFicha);
		boolean whereEtapa = ValidatorUtil.isNotEmpty(idEtapa);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereNome = ValidatorUtil.isNotEmpty(nome);
		try {
			String hql = " SELECT COUNT(ficha.id) " +
						 " FROM FichaAvaliacao ficha " +
						 " WHERE 1=1 ";
			
			if (whereEtapa)
				hql += " AND ficha.etapa.id = :idEtapa ";
			if (whereModalidade)
				hql += " AND ficha.modalidade.id = :idModalidade ";
			if (whereNome)
				hql += " AND ficha.nome = :nomeFicha ";
			if(whereFicha)
				hql += " AND ficha.id != :idFicha ";
			
			Query q = getEntityManager().createQuery(hql);
			if (whereEtapa)
				q.setParameter("idEtapa", idEtapa);
			if (whereModalidade)
				q.setParameter("idModalidade", idModalidade);
			if (whereNome)
				q.setParameter("nomeFicha", nome);
			if(whereFicha)
				q.setParameter("idFicha", idFicha);
			
			Long fichas = (Long)q.getSingleResult();
			
			if(fichas > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} para o preenchimento
	 * 
	 * @param nomeFicha
	 * @param idIes
	 * @param nomePrograma
	 * @param idModalidade
	 * @param idArea
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findFichasProposta(List<Long> idIes, String nomePrograma, Long idModalidade, 
			List<Long> idsArea, List<Long> idsAreaSubmissao, Long idTipo, Long idPeriodo, Long idEtapa, Long idPessoaCoord, Boolean disponivel, Boolean publicados, 
			List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, long idConsultor,
			boolean trazerNaoPreenchidas, boolean considerarPeriodo, long numProposta, long anoProposta ,PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean whereArea = ValidatorUtil.isNotEmpty(idsArea);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereCoordenador = (idPessoaCoord != null && idPessoaCoord > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereNumProposta = ValidatorUtil.isNotEmpty(numProposta) && ValidatorUtil.isNotEmpty(anoProposta);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idConsultor);
		
		StringBuilder sqlProj = new StringBuilder(" SELECT DISTINCT ");
		sqlProj.append(" ficha.id_ficha_avaliacao, proposta.id_prop_programa, proposta.nr_solicitacao,  ");
		sqlProj.append(" proposta.an_solicitacao, proposta.id_pessoa_fisica_coordenador, tpSituacaoProposta.id_prop_tp_situacao, tpSituacaoProposta.nm_prop_tp_situacao, ");
		sqlProj.append(" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa,  ");
		sqlProj.append(" COALESCE(proposta.nm_programa, ''), COALESCE(programa.id_programa, 0),  ");
		sqlProj.append(" COALESCE(programa.nm_programa, ''), modalidade.nm_programa_modalidade,  ");
		sqlProj.append(" areaAvalicao.id_area_avaliacao, areaAvalicao.nm_area_avaliacao, ");
		sqlProj.append(" areaSubmissao.id_area_avaliacao as ID_AREA_SUBMISSAO, areaSubmissao.nm_area_avaliacao as NM_AREA_SUBMISSAO, ");
		sqlProj.append(" COALESCE(fichaProposta.id_ficha_avaliacao_proposta, 0), ");
		sqlProj.append(" situacaoFicha.id_sit_ficha_area_avaliacao, situacaoFicha.tp_sit_ficha_area_avaliacao,  ");
		sqlProj.append(" COALESCE(preenchimento.id_ficha_avaliacao_preenchida, 0), preenchimento.dt_disponivel, ");
		sqlProj.append(" COALESCE(situacaoPreenchimento.id_situacao_ficha_preenchida, 0),  ");
		sqlProj.append(" COALESCE(tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, :idNaoPreenchida), ");
		sqlProj.append(" COALESCE(tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, :naoPreenchida),  ");
		sqlProj.append(" COALESCE(situacaoPreenchimento.id_relacionamento, 0), " );
		sqlProj.append(" COALESCE(reconsideracao.id_reconsideracao, 0), COALESCE(solicitacao.id_prop_mudanca_area, 0) ");
		
		StringBuilder sqlJoin = new StringBuilder(" FROM ppg_avaliacao.ficha_area_avaliacao fichaArea ");
		sqlJoin.append(" JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.etapa_avaliacao etapaFicha ON etapaFicha.id_etapa_avaliacao = ficha.id_etapa_avaliacao AND etapaFicha.id_tp_avaliacao = :idTipoEtapa");
		sqlJoin.append(" JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao ");
		
		if(wherePeriodo || whereEtapa){
			sqlJoin.append(" JOIN ppg_avaliacao.contexto_avaliacao clientela ON clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
			sqlJoin.append(" JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao AND etapa.id_tp_avaliacao = :idTipoEtapa ");
			sqlJoin.append(" JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao  ");
			sqlJoin.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao  ");
		}else{
			sqlJoin.append(" JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao ");
			sqlJoin.append(" JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao  ");
			sqlJoin.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao  ");
			sqlJoin.append(" JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao ");
			sqlJoin.append(" 	AND clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
			sqlJoin.append(" 	AND etapa.id_tp_avaliacao = :idTipoEtapa ");
		}
		
		sqlJoin.append(" JOIN ppg_avaliacao.entidade_avaliativa_proposta propClientela ");
		sqlJoin.append(" 	ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao ");
		sqlJoin.append(" JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria ON consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO ");
		sqlJoin.append(" JOIN ppg_pcn.prop_programa proposta ON propClientela.id_prop_programa = proposta.id_prop_programa ");
		sqlJoin.append("	AND fichaArea.id_area_avaliacao = proposta.id_area_avaliacao AND clientela.id_area_avaliacao = proposta.id_area_avaliacao ");
		sqlJoin.append(" 	AND ficha.id_programa_modalidade = proposta.id_programa_modalidade ");
		sqlJoin.append(" JOIN CORPORATIVO.AREA_AVALIACAO areaSubmissao ON areaSubmissao.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO_SUBMISSAO ");
		sqlJoin.append(" LEFT JOIN ppg_gestao.programa_modalidade modalidade  ");
		sqlJoin.append(" 	ON ficha.id_programa_modalidade = modalidade.id_programa_modalidade ");
		sqlJoin.append(" JOIN ppg_pcn.prop_situacao situacaoProposta ON proposta.id_prop_situacao = situacaoProposta.id_prop_situacao ");
		sqlJoin.append(" JOIN ppg_pcn.prop_tp_situacao tpSituacaoProposta ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao");
		sqlJoin.append(" JOIN ppg_pcn.prop_programa_ies propostaIes ON proposta.id_prop_programa = propostaIes.id_prop_programa ");
		sqlJoin.append(" JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino ");
		sqlJoin.append(" JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa ");
		sqlJoin.append(" LEFT JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.ficha_avaliacao_proposta fichaProposta ON proposta.id_prop_programa = fichaProposta.id_prop_programa  ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ");
		sqlJoin.append(" 	ON fichaProposta.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid  ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.RECONSIDERACAO reconsideracao ON reconsideracao.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.prop_mudanca_area solicitacao ON proposta.id_prop_programa = solicitacao.id_prop_programa  AND preenchimento.id_ficha_avaliacao_preenchida = solicitacao.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.situacao_prop_mudanca_area situacaoSolicitacao ON solicitacao.id_situacao_prop_mudanca_area = situacaoSolicitacao.id_situacao_prop_mudanca_area ");
		
		
		sqlJoin.append(" WHERE propostaIes.in_ies_principal = :principal  ");
		sqlJoin.append(" AND ficha.in_ativo = :ativo  ");
		sqlJoin.append(" AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada ");
		sqlJoin.append(" AND COALESCE (situacaoSolicitacao.id_situacao_prop_mudanca_area,0) not  in (1,2) ");
		
		
		if(considerarPeriodo){
			sqlJoin.append( " AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) AND propClientela.in_ativo = :ativo ");
		}
		
		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sqlJoin.append( " AND (" + SQLUtil.gerarStringIn(" tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid ", idsSituacaoPreenchimento) +	" OR preenchimento.id_situacao_ficha_preenchida is null ) ");
			else
				sqlJoin.append( " AND " + SQLUtil.gerarStringIn(" tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid ", idsSituacaoPreenchimento));
		}
						
		if(whereIes)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("propostaIes.id_instituicao_ensino", idIes) );
		
		if(wherePrograma)
			sqlJoin.append( " AND (proposta.nm_programa = :nomePrograma OR programa.nm_programa = :nomePrograma) ");
		
		if(whereModalidade)
			sqlJoin.append( " AND ficha.id_programa_modalidade = :idModalidade ");
		
		if(whereArea)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("areaAvalicao.id_area_avaliacao", idsArea) );
		
		if(whereTipo)
			sqlJoin.append(" AND etapa.id_tp_avaliacao = :idTipo ");
		
		if(wherePeriodo)
			sqlJoin.append( "AND etapa.id_periodo_avaliacao = :idPeriodo " );
		
		if(whereEtapa)
			sqlJoin.append( "AND etapa.id_etapa_avaliacao = :idEtapa " );
		
		if(whereSituacaoProposta)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("situacaoProposta.id_prop_tp_situacao", idsSituacaoAvaliacao) );
		
		if(whereCoordenador)
			sqlJoin.append( " AND proposta.id_pessoa_fisica_coordenador = :idPessoaCoord " );
		
		if(whereConsultor)
			sqlJoin.append( " AND consultoria.ID_RELACIONAMENTO = :idConsultor " );
		
		if(disponivel != null){
			if(disponivel){
				sqlJoin.append(	" AND preenchimento.dt_disponivel IS NOT NULL AND preenchimento.dt_disponivel <= sysdate " );
			}else{
				sqlJoin.append(" AND (preenchimento.dt_disponivel IS NULL OR preenchimento.dt_disponivel > sysdate ) " );
			}
		}
		
		if(publicados != null){
			if(publicados)
				sqlJoin.append( " AND preenchimento.dt_disponivel IS NOT NULL " );
			else
				sqlJoin.append( " AND preenchimento.dt_disponivel IS NULL " );
		}
		
		if (whereNumProposta)
			sqlJoin.append( " AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta " );

		if (ValidatorUtil.isNotEmpty(idsAreaSubmissao)){
			sqlJoin.append( " AND "+SQLUtil.gerarStringIn("areaSubmissao.ID_AREA_AVALIACAO",idsAreaSubmissao));
		}
		
		//sqlJoin.append( " ORDER BY proposta.an_solicitacao ASC, proposta.nr_solicitacao ASC, solicitacao.id_prop_mudanca_area DESC " );
		
		String projCount = new String(" select count ( distinct proposta.id_prop_programa ) ");
		
		Query q = getEntityManager().createNativeQuery(sqlProj.toString() + sqlJoin.toString());
		Query qCount = getEntityManager().createNativeQuery(projCount + sqlJoin.toString());
		
		q.setParameter("idNaoPreenchida", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
		q.setParameter("naoPreenchida", "Não Preenchida");
		
		q.setParameter("principal", Boolean.TRUE);
		qCount.setParameter("principal", Boolean.TRUE);
		
		q.setParameter("ativo", Boolean.TRUE);
		qCount.setParameter("ativo", Boolean.TRUE);
		
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		q.setParameter("idTipoEtapa", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		qCount.setParameter("idTipoEtapa", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		
		if(considerarPeriodo){
			q.setParameter("hoje", new Date());
			qCount.setParameter("hoje", new Date());
		}
		
		if(wherePrograma){
			q.setParameter("nomePrograma", nomePrograma);
			qCount.setParameter("nomePrograma", nomePrograma);
		}
		
		if(whereModalidade){
			q.setParameter("idModalidade", idModalidade);
			qCount.setParameter("idModalidade", idModalidade);
		}
		
		if(whereTipo){
			q.setParameter("idTipo", idTipo);
			qCount.setParameter("idTipo", idTipo);
		}
		
		if(wherePeriodo){
			q.setParameter("idPeriodo", idPeriodo);
			qCount.setParameter("idPeriodo", idPeriodo);
		}
		
		if(whereEtapa){
			q.setParameter("idEtapa", idEtapa);
			qCount.setParameter("idEtapa", idEtapa);
		}
		
		if(whereCoordenador){
			q.setParameter("idPessoaCoord", idPessoaCoord);
			qCount.setParameter("idPessoaCoord", idPessoaCoord);
		}
		
		if(whereConsultor) {
			q.setParameter("idConsultor",idConsultor );
			qCount.setParameter("idConsultor",idConsultor );
		}
		
		if (whereNumProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
			
			qCount.setParameter("numeroProposta", numProposta);
			qCount.setParameter("anoProposta", anoProposta);
		}
		
		if (paginacao != null){
				
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			if(paginacao.getFirstResult() < q.getResultList().size()){
				q.setFirstResult(paginacao.getFirstResult());
				q.setMaxResults(paginacao.getMaxResult());
			}
			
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
			proposta.setPessoa(new PessoaFisica(((BigDecimal)obj[j++]).longValue()));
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
			proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[j++]), parseString(obj[j++])));
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).intValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[j++]);
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getProposta().setReconsideracao(new Reconsideracao());
			fichaProposta.getProposta().getReconsideracao().setId(((BigDecimal)obj[j++]).longValue());
			
			long idMudancaArea = ((BigDecimal)obj[j++]).longValue();
			fichaProposta.getProposta().setSolicitacaoMudancaArea(new MudancaAreaProposta());
			fichaProposta.getProposta().getSolicitacaoMudancaArea().setId(idMudancaArea);
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		
		return fichasProposta;
	}
	
	private String montarSQLDeConsultaDeFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro) {
		StringBuilder sql = new StringBuilder();
		montarCabecalhoDeConsultaDeFichasDeAvaliacaoParaPreenchimento(sql);
		montarCriteriosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(filtro, sql);
		return sql.toString();
	}

	private void montarCriteriosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro, StringBuilder sql) {
		if(filtro.isConsiderarPeriodo()){
			sql.append( " AND (CLIENTELA.DH_INICIO_CONTEXTO <= :hoje AND CLIENTELA.DH_FIM_CONTEXTO >= :hoje ) AND PROPCLIENTELA.IN_ATIVO = :ativo ");
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdsSituacaoPreenchimento())){
			if (filtro.isTrazerNaoPreenchidas())
				sql.append( " AND (" + SQLUtil.gerarStringIn(" TIPOSITUACAOPREENCHIMENTO.ID_TP_SITUACAO_FICHA_PREENCHID ", filtro.getIdsSituacaoPreenchimento()) +	" OR PREENCHIMENTO.ID_SITUACAO_FICHA_PREENCHIDA IS NULL ) ");
			else
				sql.append( " AND " + SQLUtil.gerarStringIn(" TIPOSITUACAOPREENCHIMENTO.ID_TP_SITUACAO_FICHA_PREENCHID ", filtro.getIdsSituacaoPreenchimento()));
		}
						
		if(ValidatorUtil.isNotEmpty(filtro.getIdIes()))
			sql.append( " AND " + SQLUtil.gerarStringIn("PROPOSTAIES.ID_INSTITUICAO_ENSINO", filtro.getIdIes()) );
		
		if(ValidatorUtil.isNotEmpty(filtro.getNomePrograma()))
			sql.append( " AND (PROPOSTA.NM_PROGRAMA = :nomePrograma OR PROGRAMA.NM_PROGRAMA = :nomePrograma) ");
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdModalidade()))
			sql.append( " AND FICHA.ID_PROGRAMA_MODALIDADE = :idModalidade ");
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdsArea()))
			sql.append( " AND " + SQLUtil.gerarStringIn("AREAAVALICAO.ID_AREA_AVALIACAO", filtro.getIdsArea()) );
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdTipo()))
			sql.append(" AND ETAPA.ID_TP_AVALIACAO = :idTipo ");
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdPeriodo()))
			sql.append( "AND ETAPA.ID_PERIODO_AVALIACAO = :idPeriodo " );
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdEtapa()))
			sql.append( "AND ETAPA.ID_ETAPA_AVALIACAO = :idEtapa " );
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdsSituacaoAvaliacao()))
			sql.append( " AND " + SQLUtil.gerarStringIn("SITUACAOPROPOSTA.ID_PROP_TP_SITUACAO", filtro.getIdsSituacaoAvaliacao()));
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdPessoaCoord()))
			sql.append( " AND PROPOSTA.ID_PESSOA_FISICA_COORDENADOR = :idPessoaCoord " );
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdConsultor()))
			sql.append( " AND CONSULTORIA.ID_RELACIONAMENTO = :idConsultor " );
		
		if(ValidatorUtil.isNotEmpty(filtro.getDisponivel())) {
			if(filtro.getDisponivel()){
				sql.append(	" AND PREENCHIMENTO.DT_DISPONIVEL IS NOT NULL AND PREENCHIMENTO.DT_DISPONIVEL <= SYSDATE " );
			}else{
				sql.append(" AND (PREENCHIMENTO.DT_DISPONIVEL IS NULL OR PREENCHIMENTO.DT_DISPONIVEL > SYSDATE ) " );
			}
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getPublicados())) {
			if(filtro.getPublicados())
				sql.append( " AND PREENCHIMENTO.DT_DISPONIVEL IS NOT NULL " );
			else
				sql.append( " AND PREENCHIMENTO.DT_DISPONIVEL IS NULL " );
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getNumProposta()))
			sql.append( " AND PROPOSTA.NR_SOLICITACAO = :numeroProposta AND PROPOSTA.AN_SOLICITACAO = :anoProposta " );
			
		if(ValidatorUtil.isNotEmpty(filtro.getIdsAreaSubmissao())) {
			sql.append( " AND "+SQLUtil.gerarStringIn("AREASUBMISSAO.ID_AREA_AVALIACAO", filtro.getIdsAreaSubmissao()));
		}
		
		if(filtro.isTrazerFichaEmUsoPeloCtc()) {
			sql.append( " AND PREENCHIMENTO.IN_USO_FICHA_CTC = 1" );
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdsSituacaoProposta())){
			sql.append( " AND " + SQLUtil.gerarStringIn(" TPSITUACAOPROPOSTA.ID_PROP_TP_SITUACAO ", filtro.getIdsSituacaoProposta()));
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getSuspensa())){
			sql.append( " AND PROPOSTA.IN_SUSPENSA = :suspensa");
		}
	}
	
	private void montarCabecalhoDeConsultaDeFichasDeAvaliacaoParaPreenchimento(StringBuilder sql) {
		sql.append(" SELECT DISTINCT FICHA.ID_FICHA_AVALIACAO,   ");
		sql.append("        PROPOSTA.ID_PROP_PROGRAMA, ");
		sql.append("        PROPOSTA.NR_SOLICITACAO,  ");
		sql.append("        PROPOSTA.AN_SOLICITACAO, ");
		sql.append("        PROPOSTA.IN_SUSPENSA, ");
		sql.append("        PROPOSTA.ID_PESSOA_FISICA_COORDENADOR,  ");
		sql.append("        TPSITUACAOPROPOSTA.ID_PROP_TP_SITUACAO,  ");
		sql.append("        TPSITUACAOPROPOSTA.NM_PROP_TP_SITUACAO, ");
		sql.append("        IES.ID_INSTITUICAO_ENSINO, ");
		sql.append("        IES.SG_INSTITUICAO_ENSINO,  ");
		sql.append("        PESSOA.NM_PESSOA,  ");
		sql.append(" 		COALESCE(PROPOSTA.NM_PROGRAMA, ''),   ");
		sql.append(" 		COALESCE(PROGRAMA.ID_PROGRAMA, 0),  ");
		sql.append(" 		COALESCE(PROGRAMA.NM_PROGRAMA, ''), ");
		sql.append(" 		MODALIDADE.NM_PROGRAMA_MODALIDADE,  ");
		sql.append(" 		AREAAVALICAO.ID_AREA_AVALIACAO, ");
		sql.append(" 		AREAAVALICAO.NM_AREA_AVALIACAO, ");
		sql.append(" 		AREASUBMISSAO.ID_AREA_AVALIACAO AS ID_AREA_SUBMISSAO, ");
		sql.append(" 		AREASUBMISSAO.NM_AREA_AVALIACAO AS NM_AREA_SUBMISSAO, ");
		sql.append(" 		COALESCE(FICHAPROPOSTA.ID_FICHA_AVALIACAO_PROPOSTA, 0), ");
		sql.append(" 		SITUACAOFICHA.ID_SIT_FICHA_AREA_AVALIACAO, ");
		sql.append(" 		SITUACAOFICHA.TP_SIT_FICHA_AREA_AVALIACAO, ");
		sql.append(" 		COALESCE(PREENCHIMENTO.ID_FICHA_AVALIACAO_PREENCHIDA, 0), ");
		sql.append(" 		PREENCHIMENTO.DT_DISPONIVEL, ");
		sql.append(" 		COALESCE(SITUACAOPREENCHIMENTO.ID_SITUACAO_FICHA_PREENCHIDA, 0),  ");
		sql.append(" 		COALESCE(TIPOSITUACAOPREENCHIMENTO.ID_TP_SITUACAO_FICHA_PREENCHID, :idnaopreenchida), ");
		sql.append(" 		COALESCE(TIPOSITUACAOPREENCHIMENTO.DS_TP_SITUACAO_FICHA_PREENCHID, :naopreenchida),  ");
		sql.append(" 		COALESCE(SITUACAOPREENCHIMENTO.ID_RELACIONAMENTO, 0), " );
		sql.append(" 		COALESCE(RECONSIDERACAO.ID_RECONSIDERACAO, 0), COALESCE(SOLICITACAO.ID_PROP_MUDANCA_AREA, 0) ");
		sql.append("   FROM PPG_AVALIACAO.FICHA_AREA_AVALIACAO FICHAAREA ");
		sql.append("        JOIN PPG_AVALIACAO.FICHA_AVALIACAO FICHA ON FICHAAREA.ID_FICHA_AVALIACAO = FICHA.ID_FICHA_AVALIACAO ");
		sql.append("        JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPAFICHA ON ETAPAFICHA.ID_ETAPA_AVALIACAO = FICHA.ID_ETAPA_AVALIACAO AND ETAPAFICHA.ID_TP_AVALIACAO = :idtipoetapa ");
		sql.append("        JOIN CORPORATIVO.AREA_AVALIACAO AREAAVALICAO ON FICHAAREA.ID_AREA_AVALIACAO = AREAAVALICAO.ID_AREA_AVALIACAO ");
		sql.append("        JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO SITUACAOFICHA ON FICHAAREA.ID_SIT_FICHA_AREA_AVALIACAO = SITUACAOFICHA.ID_SIT_FICHA_AREA_AVALIACAO ");
		sql.append("        JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON FICHA.ID_ETAPA_AVALIACAO = ETAPA.ID_ETAPA_AVALIACAO ");
		sql.append("        JOIN PPG_AVALIACAO.PERIODO_AVALIACAO PERIODO ON ETAPA.ID_PERIODO_AVALIACAO = PERIODO.ID_PERIODO_AVALIACAO  ");
		sql.append("        JOIN PPG_AVALIACAO.TP_AVALIACAO TIPOAVA ON ETAPA.ID_TP_AVALIACAO = TIPOAVA.ID_TP_AVALIACAO  ");
		sql.append("        JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CLIENTELA ON ETAPA.ID_ETAPA_AVALIACAO = CLIENTELA.ID_ETAPA_AVALIACAO ");
		sql.append(" 	                                                   AND CLIENTELA.ID_AREA_AVALIACAO = AREAAVALICAO.ID_AREA_AVALIACAO ");
		sql.append(" 	                                                   AND ETAPA.ID_TP_AVALIACAO = :idtipoetapa ");
		sql.append("        JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA PROPCLIENTELA ON CLIENTELA.ID_CONTEXTO_AVALIACAO = PROPCLIENTELA.ID_CONTEXTO_AVALIACAO ");
		sql.append("        JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO CONSULTORIA ON CONSULTORIA.ID_CONTEXTO_AVALIACAO = CLIENTELA.ID_CONTEXTO_AVALIACAO ");
		sql.append("        JOIN PPG_PCN.PROP_PROGRAMA PROPOSTA ON PROPCLIENTELA.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA ");
		sql.append("	                                       AND FICHAAREA.ID_AREA_AVALIACAO = PROPOSTA.ID_AREA_AVALIACAO AND CLIENTELA.ID_AREA_AVALIACAO = PROPOSTA.ID_AREA_AVALIACAO ");
		sql.append(" 	                                       AND FICHA.ID_PROGRAMA_MODALIDADE = PROPOSTA.ID_PROGRAMA_MODALIDADE ");
		sql.append("        JOIN CORPORATIVO.AREA_AVALIACAO AREASUBMISSAO ON AREASUBMISSAO.ID_AREA_AVALIACAO = PROPOSTA.ID_AREA_AVALIACAO_SUBMISSAO ");
		sql.append("        LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODALIDADE ON FICHA.ID_PROGRAMA_MODALIDADE = MODALIDADE.ID_PROGRAMA_MODALIDADE ");
		sql.append("        JOIN PPG_PCN.PROP_SITUACAO SITUACAOPROPOSTA ON PROPOSTA.ID_PROP_SITUACAO = SITUACAOPROPOSTA.ID_PROP_SITUACAO ");
		sql.append("        JOIN PPG_PCN.PROP_TP_SITUACAO TPSITUACAOPROPOSTA ON TPSITUACAOPROPOSTA.ID_PROP_TP_SITUACAO = SITUACAOPROPOSTA.ID_PROP_TP_SITUACAO");
		sql.append("        JOIN PPG_PCN.PROP_PROGRAMA_IES PROPOSTAIES ON PROPOSTA.ID_PROP_PROGRAMA = PROPOSTAIES.ID_PROP_PROGRAMA ");
		sql.append("        JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON PROPOSTAIES.ID_INSTITUICAO_ENSINO = IES.ID_INSTITUICAO_ENSINO ");
		sql.append("        JOIN CORPORATIVO.PESSOA PESSOA ON IES.ID_INSTITUICAO_ENSINO = PESSOA.ID_PESSOA ");
		sql.append("        LEFT JOIN PPG_GESTAO.PROGRAMA_PPG PROGRAMA ON PROPOSTA.ID_PROGRAMA = PROGRAMA.ID_PROGRAMA ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA FICHAPROPOSTA ON PROPOSTA.ID_PROP_PROGRAMA = FICHAPROPOSTA.ID_PROP_PROGRAMA  ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA PREENCHIMENTO ON FICHAPROPOSTA.ID_FICHA_AVALIACAO_PREENCHIDA = PREENCHIMENTO.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA SITUACAOPREENCHIMENTO ON PREENCHIMENTO.ID_SITUACAO_FICHA_PREENCHIDA = SITUACAOPREENCHIMENTO.ID_SITUACAO_FICHA_PREENCHIDA");
		sql.append("        LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA TIPOSITUACAOPREENCHIMENTO ON SITUACAOPREENCHIMENTO.ID_TP_SITUACAO_FICHA_PREENCH = TIPOSITUACAOPREENCHIMENTO.ID_TP_SITUACAO_FICHA_PREENCHID  ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO RECONSIDERACAO ON RECONSIDERACAO.ID_FICHA_AVALIACAO_PREENCHIDA = PREENCHIMENTO.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.PROP_MUDANCA_AREA SOLICITACAO ON PROPOSTA.ID_PROP_PROGRAMA = SOLICITACAO.ID_PROP_PROGRAMA  AND PREENCHIMENTO.ID_FICHA_AVALIACAO_PREENCHIDA = SOLICITACAO.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sql.append("        LEFT JOIN PPG_AVALIACAO.SITUACAO_PROP_MUDANCA_AREA SITUACAOSOLICITACAO ON SOLICITACAO.ID_SITUACAO_PROP_MUDANCA_AREA = SITUACAOSOLICITACAO.ID_SITUACAO_PROP_MUDANCA_AREA ");
		sql.append("  WHERE PROPOSTAIES.IN_IES_PRINCIPAL = :principal  ");
		sql.append("    AND FICHA.IN_ATIVO = :ativo  ");
		sql.append("    AND SITUACAOFICHA.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada ");
		sql.append("    AND COALESCE(SITUACAOSOLICITACAO.ID_SITUACAO_PROP_MUDANCA_AREA, 0) NOT IN (1,2) ");
		
//		if(wherePeriodo || whereEtapa){
//			sql.append(" JOIN ppg_avaliacao.contexto_avaliacao clientela ON clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
//			sql.append(" JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao AND etapa.id_tp_avaliacao = :idTipoEtapa ");
//			sql.append(" JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao  ");
//			sql.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao  ");
//		}
	}
	
	public List<AbstractFichaAvaliacao> buscarFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro) {
		String sql = montarSQLDeConsultaDeFichasDeAvaliacaoParaPreenchimento(filtro);
		
		Query query = getEntityManager().createNativeQuery(sql);
		definirParametrosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(filtro, sql, query);
		contarRegistrosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(filtro, sql, query);
		List<AbstractFichaAvaliacao> registros = converterResultadoDeConsultaEmFichasDeAvaliacaoParaPreenchimento(filtro, query.getResultList());
		return registros;
	}
	
	@SuppressWarnings("rawtypes")
	private List<AbstractFichaAvaliacao> converterResultadoDeConsultaEmFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro, List lista) {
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
			proposta.setSuspensa(parseBoolean(obj[j++]));
			proposta.setPessoa(new PessoaFisica(((BigDecimal)obj[j++]).longValue()));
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
			proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[j++]), parseString(obj[j++])));
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).intValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[j++]);
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getProposta().setReconsideracao(new Reconsideracao());
			fichaProposta.getProposta().getReconsideracao().setId(((BigDecimal)obj[j++]).longValue());
			
			long idMudancaArea = ((BigDecimal)obj[j++]).longValue();
			fichaProposta.getProposta().setSolicitacaoMudancaArea(new MudancaAreaProposta());
			fichaProposta.getProposta().getSolicitacaoMudancaArea().setId(idMudancaArea);
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		
		return fichasProposta;
	}

	private void definirParametrosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro, String sql, Query query) {
		query.setParameter("idnaopreenchida", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
		query.setParameter("naopreenchida", "Não Preenchida");
		query.setParameter("principal", Boolean.TRUE);
		query.setParameter("ativo", Boolean.TRUE);
		query.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		query.setParameter("idtipoetapa", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		
		if(filtro.isConsiderarPeriodo())
			query.setParameter("hoje", new Date());
		
		if(ValidatorUtil.isNotEmpty(filtro.getNomePrograma()))
			query.setParameter("nomePrograma", filtro.getNomePrograma());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdModalidade()))
			query.setParameter("idModalidade", filtro.getIdModalidade());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdTipo()))
			query.setParameter("idTipo", filtro.getIdTipo());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdPeriodo()))
			query.setParameter("idPeriodo", filtro.getIdPeriodo());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdEtapa()))
			query.setParameter("idEtapa", filtro.getIdEtapa());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdPessoaCoord()))
			query.setParameter("idPessoaCoord", filtro.getIdPessoaCoord());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdConsultor()))
			query.setParameter("idConsultor", filtro.getIdConsultor());
		
		if(ValidatorUtil.isNotEmpty(filtro.getNumProposta())) {
			query.setParameter("numeroProposta", filtro.getNumProposta());
			query.setParameter("anoProposta", filtro.getAnoProposta());
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getSuspensa()))
			query.setParameter("suspensa", filtro.getSuspensa());
	}

	private void contarRegistrosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(FiltroFichaAvaliacaoPreenchimentoDTO filtro, String sql, Query queryGeral) {
		if (filtro.getPaginacao() != null) {
			Query query = getEntityManager().createNativeQuery( "SELECT COUNT(DISTINCT NR_SOLICITACAO || AN_SOLICITACAO) FROM (" + sql + ") X ");
			definirParametrosDeConsultaDeFichasDeAvaliacaoParaPreenchimento(filtro, sql, query);
			
			filtro.getPaginacao().setTotalRegistros(((BigDecimal) query.getSingleResult()).intValue());
			if(filtro.getPaginacao().getFirstResult() < queryGeral.getResultList().size()){
				queryGeral.setFirstResult(filtro.getPaginacao().getFirstResult());
				queryGeral.setMaxResults(filtro.getPaginacao().getMaxResult());
			}
		}
	}

	/**
	 * Método responsável por recuperar o número de propostas de {@link FichaAvaliacao}
	 * 
	 * @param areas
	 * @param idEventosSAE
	 * @return
	 */
	public long qtdFichasAvaliacaoProposta(List<Long> areas, List<Long> idEventosSAE,List<Long> idsSituacaoPreenchimento){
		if (areas.isEmpty()) {
			return 0l;
		}
		
		String sql = "SELECT COUNT(DISTINCT(proposta.id_prop_programa)) " +
				"FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
				"JOIN ppg_avaliacao.ficha_avaliacao ficha " +
				"	ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
				"JOIN corporativo.area_avaliacao areaAvalicao " +
				"	ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha " +
				"	ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao " +
				"JOIN ppg_avaliacao.etapa_avaliacao etapa " +
				"	ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				"JOIN ppg_avaliacao.periodo_avaliacao periodo " +
				"	ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"JOIN ppg_avaliacao.tp_avaliacao tipoAva " +
				"	ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
				"JOIN ppg_avaliacao.contexto_avaliacao clientela " +
				"	ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " +
				"		AND clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN ppg_avaliacao.entidade_avaliativa_proposta propClientela " +
				"	ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao " +
				"JOIN ppg_pcn.prop_programa proposta " +
				"	ON propClientela.id_prop_programa = proposta.id_prop_programa " +
				"		AND fichaArea.id_area_avaliacao = proposta.id_area_avaliacao " +
				"		AND clientela.id_area_avaliacao = proposta.id_area_avaliacao " +
				"		AND ficha.id_programa_modalidade = proposta.id_programa_modalidade " +
				"LEFT JOIN ppg_gestao.programa_modalidade modalidade " +
				"	ON ficha.id_programa_modalidade = modalidade.id_programa_modalidade " +
				"JOIN ppg_pcn.prop_situacao situacaoProposta " +
				"	ON proposta.id_prop_situacao = situacaoProposta.id_prop_situacao " +
				"JOIN ppg_pcn.prop_programa_ies propostaIes " +
				"	ON proposta.id_prop_programa = propostaIes.id_prop_programa " +
				"LEFT JOIN ppg_gestao.programa_ppg programa " +
				"	ON proposta.id_programa = programa.id_programa " +
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_proposta fichaProposta " +
				"	ON proposta.id_prop_programa = fichaProposta.id_prop_programa " +
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento " +
				"	ON fichaProposta.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				"		AND fichaArea.id_ficha_area_avaliacao = preenchimento.id_ficha_area_avaliacao " +
				"LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento " +
				"	ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida "+
				"WHERE etapa.id_tp_avaliacao = :idTipo " +
				"AND propostaIes.in_ies_principal = :principal " +
				"AND ficha.in_ativo = :ativo " +
				"AND clientela.dh_fim_contexto >= :hoje " +
				"AND propClientela.in_ativo = :ativo " +
				"AND " + SQLUtil.gerarStringIn("areaAvalicao.id_area_avaliacao", areas) +
				"AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada " +
				"AND situacaoProposta.id_prop_tp_situacao = :pendenteAvaliacao " +
				"AND (" + SQLUtil.gerarStringIn("situacaoPreenchimento.id_tp_situacao_ficha_preench", idsSituacaoPreenchimento) +
				" OR situacaoPreenchimento.id_tp_situacao_ficha_preench is null )";
		
		if(ValidatorUtil.isNotEmpty(idEventosSAE))
			sql += "AND " + SQLUtil.gerarStringIn("clientela.id_evento_sae", idEventosSAE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipo", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("pendenteAvaliacao", TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		
		q.setMaxResults(1);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} de {@link PropostaMinterDinter} para 
	 * o preenchimento
	 * 
	 * @param nomeFicha
	 * @param idIes
	 * @param nomePrograma
	 * @param idArea
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @param idsSituacaoPreenchimento
	 * @param idSituacaoProposta
	 * @param modulo
	 * @param idEventosSAE
	 * @param trazerNaoPreenchidas
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findFichasMinterDinter(List<Long> idIes, Long idIesReceptora, String nomePrograma, Long idModalidade, Long idTipo, Long idPeriodo, 
			Long idEtapa, Boolean disponivel, Boolean publicados, List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, boolean trazerNaoPreenchidas,
			boolean considerarPeriodo, Long areaAvaliacao,  Long numProposta, long anoProposta, PaginacaoListagem paginacao,Long idPrograma,Long idRelConsultor, boolean considerarDiligenciaProposta){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereNumProposta = ValidatorUtil.isNotEmpty(numProposta) && ValidatorUtil.isNotEmpty(anoProposta);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idRelConsultor);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		
		String sqlProj = " SELECT DISTINCT ficha.id_ficha_avaliacao, proposta.id_proposta_minter_dinter, tipo_minter_dinter.ds_tipo_minter_dinter, proposta.nr_prop_minter_dinter, " +
						 " 		  proposta.an_prop_minter_dinter, tpSituacaoProposta.id_prop_tp_situacao, tpSituacaoProposta.nm_prop_tp_situacao," +
						 " 		  ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa, " +
						 " 		  COALESCE(ies_receptora.id_instituicao_ensino, 0) as id_recep, ies_receptora.sg_instituicao_ensino as sg_recep, pessoa_receptora.nm_pessoa as nm_recep, " +
						 "		  programa.id_programa, programa.nm_programa, areaAvalicao.id_area_avaliacao, areaAvalicao.nm_area_avaliacao, " +
						 "		  modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
						 "		  COALESCE(fichaMinterDinter.id_ficha_aval_minter_dinter, 0), " +
						 "		  situacaoFicha.id_sit_ficha_area_avaliacao, situacaoFicha.tp_sit_ficha_area_avaliacao, " +
						 "		  COALESCE(preenchimento.id_ficha_avaliacao_preenchida, 0), preenchimento.dt_disponivel, " +
						 "		  COALESCE(situacaoPreenchimento.id_situacao_ficha_preenchida, 0), " +
						 "		  COALESCE(tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, :idNaoPreenchida), " +
						 "		  COALESCE(tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, :naoPreenchida),  " +
						 "		  COALESCE(situacaoPreenchimento.id_relacionamento, 0), clientela.id_contexto_avaliacao ";

		String sqlJoin = " FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
						 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
						 "	JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
						 "	JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao" +
						 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
						 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
						 "	JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
						 "	JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao and clientela.DH_INICIO_CONTEXTO <= current_timestamp and clientela.DH_FIM_CONTEXTO >= current_timestamp" +
						 "		AND CLIENTELA.ID_AREA_AVALIACAO = areaAvalicao.id_area_avaliacao " +
						 "	JOIN ppg_minter_dinter.entidade_aval_minter_dinter propClientela ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao " +
						 "	JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria ON consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
						 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA consultor ON consultor.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO" +
						 "	JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON propClientela.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " +
						 "	JOIN ppg_gestao.tipo_minter_dinter tipo_minter_dinter ON tipo_minter_dinter.id_tipo_minter_dinter = proposta.id_tipo_minter_dinter " +
						 "	JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacaoProposta ON proposta.id_situacao_prop_minter_dinter = situacaoProposta.id_situacao_prop_minter_dinter " +
						 "	JOIN ppg_minter_dinter.prop_tp_situacao tpSituacaoProposta ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao " +
						 "	JOIN corporativo.instituicao_ensino ies ON proposta.id_ies_promotora = ies.id_instituicao_ensino " +
						 "	JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa  " +
						 "	JOIN corporativo.instituicao_ensino ies_receptora ON proposta.id_ies_receptora = ies_receptora.id_instituicao_ensino " +
						 "	JOIN corporativo.pessoa pessoa_receptora ON ies_receptora.id_instituicao_ensino = pessoa_receptora.id_pessoa " +
						 "	JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
						 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
						 "		AND modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
						 "	JOIN corporativo.area_conhecimento areaAvaliacaoProposta ON programa.id_area_conhecimento_atual = areaAvaliacaoProposta.id_area_conhecimento " +
						 "	LEFT JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMinterDinter ON proposta.id_proposta_minter_dinter = fichaMinterDinter.id_proposta_minter_dinter " +
						 "	LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaMinterDinter.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
						 "	LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " +
						 "	LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " +
						 "	WHERE ficha.in_ativo = :ativo " +
						 "		AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada  ";
		
		
		if(considerarPeriodo){
			sqlJoin += " AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) ";
		}

		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sqlJoin += " AND (" + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento)+" OR tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid is null )" ;
			else
				sqlJoin += " AND " + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento);
		}
						
		if(whereIes)
			sqlJoin += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			sqlJoin += " AND ies_receptora.id_instituicao_ensino = :idIesReceptora";
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			sqlJoin += " AND  " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma");
		else if(idPrograma != null && idPrograma > 0)
			sqlJoin += " AND programa.id_programa = :idPrograma ";
		
		if(whereModalidade)
			sqlJoin += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			sqlJoin += " AND areaAvalicao.id_area_avaliacao = :area ";
		
		if(whereTipo)
			sqlJoin += " AND tipoAva.id_tp_avaliacao = :idTipo ";
		
		if(wherePeriodo)
			sqlJoin += " AND periodo.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sqlJoin += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if(disponivel != null){
			if(disponivel){
				sqlJoin += " AND preenchimento.dt_disponivel IS NOT NULL  AND preenchimento.dt_disponivel >= trunc(sysdate) ";
			}else{
				sqlJoin += " AND (preenchimento.dt_disponivel IS NULL OR preenchimento.dt_disponivel > sysdate ) ";
			}
		}
		
		if(publicados != null){
			if(publicados)
				sqlJoin += " AND preenchimento.dt_disponivel IS NOT NULL ";
			else
				sqlJoin += " AND preenchimento.dt_disponivel IS NULL ";
		}
		
		if(whereSituacaoProposta)
			sqlJoin +=  " AND " + SQLUtil.gerarStringIn("situacaoProposta.id_prop_tp_situacao", idsSituacaoAvaliacao) ;
		
		if (whereNumProposta){
			sqlJoin += " AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
		}
		
		if (whereConsultor)
			sqlJoin += " AND consultor.ID_RELACIONAMENTO = :idRelacionamento ";
		
		if(considerarDiligenciaProposta)
			sqlJoin += " AND EXISTS (SELECT 1 FROM ppg_minter_dinter.diligencia_pci dil WHERE dil.ID_PROPOSTA_MINTER_DINTER = proposta.id_proposta_minter_dinter) ";
		
		String projCount = new String(" select count ( distinct proposta.id_proposta_minter_dinter ) ");
		
		Query q = getEntityManager().createNativeQuery(sqlProj + sqlJoin);
		Query qCount = getEntityManager().createNativeQuery(projCount + sqlJoin);
		
		q.setParameter("idNaoPreenchida", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
		q.setParameter("naoPreenchida", "Não Preenchida");
		
		q.setParameter("ativo", Boolean.TRUE);
		qCount.setParameter("ativo", Boolean.TRUE);
		
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if(considerarPeriodo){
			q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
			qCount.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		}
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) ){
			q.setParameter("nomePrograma","%"+nomePrograma.toUpperCase()+"%");
			qCount.setParameter("nomePrograma", nomePrograma);
		}else if(idPrograma != null && idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
			qCount.setParameter("idPrograma", idPrograma);
		}
		
		if(whereModalidade){
			q.setParameter("modalidade", idModalidade);
			qCount.setParameter("modalidade", idModalidade);
		}
			
		
		if(whereTipo){
			q.setParameter("idTipo", idTipo);
			qCount.setParameter("idTipo", idTipo);
		}
		
		if(wherePeriodo){
			q.setParameter("idPeriodo", idPeriodo);
			qCount.setParameter("idPeriodo", idPeriodo);
		}
		
		if(whereEtapa){
			q.setParameter("idEtapa", idEtapa);
			qCount.setParameter("idEtapa", idEtapa);
		}
		
		if (whereNumProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
			
			qCount.setParameter("numeroProposta", numProposta);
			qCount.setParameter("anoProposta", anoProposta);
		}
		
		if (whereAreaAvaliacao){
			q.setParameter("area", areaAvaliacao);
			qCount.setParameter("area", areaAvaliacao);
		}
		
		if (whereConsultor){
			q.setParameter("idRelacionamento", idRelConsultor);
			qCount.setParameter("idRelacionamento", idRelConsultor);
		}
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora)) {
			q.setParameter("idIesReceptora", idIesReceptora);
			qCount.setParameter("idIesReceptora", idIesReceptora);
		}
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasProposta = new ArrayList<AbstractFichaAvaliacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			FichaAvaliacaoMinterDinter fichaProposta = new FichaAvaliacaoMinterDinter();
			fichaProposta.getTipoAvaliacao();
			fichaProposta.setFicha(new FichaAvaliacao());
			
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.setIesPromotora(new InstituicaoEnsino());
			proposta.setIesReceptora(new InstituicaoEnsino());
			proposta.setPrograma(new Programa());
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			
			fichaProposta.getFicha().setId(((BigDecimal)obj[j++]).longValue());
			
			proposta.setId(((BigDecimal)obj[j++]).longValue());
			proposta.setTipo(new TipoMinterDinter());
			proposta.getTipo().setDenominacao((String)obj[j++]);
			proposta.setNumeroProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setSituacao(new PropostaSituacaoMinterDinter());
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getSituacao().getTipo().setNome((String)obj[j++]);
			proposta.getIesPromotora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesPromotora().setNmPessoa((String)obj[j++]);
			proposta.getIesReceptora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesReceptora().setNmPessoa((String)obj[j++]);
			proposta.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getPrograma().setNome((String)obj[j++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			proposta.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[j++])));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[j++]));
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).intValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[j++]);
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		
		return fichasProposta;
	}
	
	/**
	 * Método responsável por recuperar o número de {@link FichaAvaliacao} de 
	 * {@link PropostaMinterDinter}
	 * 
	 * @param areas
	 * @param idEventosSAE
	 * @return
	 */
	public long qtdFichasAvaliacaoMinterDinter(Long idRelacionamento, List<Long> idsSituacaoPreenchimento, List<Long> idsAreasAvaliacao){
		String sql = "SELECT COUNT(DISTINCT proposta.nr_prop_minter_dinter) " +
				"FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
				"JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
				"JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao " +
				"JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				"JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
				"JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " +
				"		AND clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria ON consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"JOIN CORPORATIVO.RELACIONAMENTO_PESSOA consultor ON consultor.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO " +
				"JOIN ppg_minter_dinter.entidade_aval_minter_dinter minterDinterClientela ON clientela.id_contexto_avaliacao = minterDinterClientela.id_contexto_avaliacao " +
				"JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON minterDinterClientela.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " +
				"JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacaoProposta ON proposta.id_situacao_prop_minter_dinter = situacaoProposta.id_situacao_prop_minter_dinter " +
				"JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
				"JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				"	AND modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
				"LEFT JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMinter ON proposta.id_proposta_minter_dinter = fichaMinter.id_proposta_minter_dinter " +
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaMinter.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				"		AND fichaArea.id_ficha_area_avaliacao = preenchimento.id_ficha_area_avaliacao " +
				"LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida "+
				"WHERE etapa.id_tp_avaliacao = :idTipo " +
				"AND ficha.in_ativo = :ativo " +
				"AND clientela.dh_fim_contexto >= :hoje " +
				"AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada " +
				"AND situacaoProposta.id_prop_tp_situacao = :pendenteAvaliacao " +
				"AND (" + SQLUtil.gerarStringIn("situacaoPreenchimento.id_tp_situacao_ficha_preench", idsSituacaoPreenchimento) +
				" OR situacaoPreenchimento.id_tp_situacao_ficha_preench IS NULL )";
		
		if(ValidatorUtil.isNotEmpty(idRelacionamento))
			sql += " AND consultor.ID_RELACIONAMENTO = :idConsultor ";
		
		if(ValidatorUtil.isNotEmpty(idsAreasAvaliacao))
			sql += " AND " + SQLUtil.gerarStringIn("areaAvalicao.id_area_avaliacao", idsAreasAvaliacao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipo", TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("pendenteAvaliacao", TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		
		if(ValidatorUtil.isNotEmpty(idRelacionamento))
			q.setParameter("idConsultor", idRelacionamento);
		
		q.setMaxResults(1);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} de {@link PropostaMinterDinter}
	 * de acordo com o resultado publicado das propostas
	 * 
	 * @param idPrograma
	 * @param situacoes
	 * @param paginacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao>  findFichasAvaliacaoMinterDinterResultadoPublicado(Long idPrograma,Collection<Long> situacoes,PaginacaoListagem paginacao){
		
		
		StringBuilder proj = new StringBuilder(" select fap.id_ficha_aval_minter_dinter as id_ficha_md,f.id_ficha_avaliacao as id_ficha_ava,fae.ID_FICHA_AVALIACAO_PREENCHIDA, fae.dt_disponivel,proposta.id_proposta_minter_dinter,proposta.nr_prop_minter_dinter,proposta.an_prop_minter_dinter,tipo_md.id_tipo_minter_dinter,tipo_md.ds_tipo_minter_dinter, ");
		proj.append(" tipo_situacao.id_prop_tp_situacao,tipo_situacao.nm_prop_tp_situacao,ies_promotora.id_instituicao_ensino as id_promotora, ies_promotora.sg_instituicao_ensino as sigla_promotora, pessoa_promotora.nm_pessoa as nome_promotora, ");
		proj.append(" ies_receptora.id_instituicao_ensino  as id_receptora , ies_receptora.sg_instituicao_ensino as sigla_receptora, pessoa_receptora.nm_pessoa as nome_receptora ,programa.id_programa,programa.NM_PROGRAMA,area.id_area_avaliacao,area.nm_area_avaliacao , fap.id_ficha_aval_minter_dinter ,");
		proj.append(" sfp.id_situacao_ficha_preenchida,tsfp.id_tp_situacao_ficha_preenchid,tsfp.ds_tp_situacao_ficha_preenchid ");

		StringBuilder sqlFrom = new StringBuilder(" from PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fap");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fae on fap.ID_FICHA_AVALIACAO_PREENCHIDA = fae.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa on faa.id_ficha_area_avaliacao = fae.id_ficha_area_avaliacao");
		sqlFrom.append(" join PPG_AVALIACAO.ficha_avaliacao f on f.id_ficha_avaliacao = faa.id_ficha_avaliacao ");
		sqlFrom.append(" join PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao_ficha on situacao_ficha.id_sit_ficha_area_avaliacao = faa.id_sit_ficha_area_avaliacao ");
		sqlFrom.append(" join PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta on proposta.id_proposta_minter_dinter = fap.id_proposta_minter_dinter  ");
		sqlFrom.append(" join PPG_GESTAO.TIPO_MINTER_DINTER tipo_md on tipo_md.id_tipo_minter_dinter = proposta.id_tipo_minter_dinter ");
		sqlFrom.append(" join ppg_avaliacao.situacao_ficha_preenchida sfp on sfp.id_situacao_ficha_preenchida = fae.id_situacao_ficha_preenchida ");
		sqlFrom.append(" join ppg_avaliacao.tp_situacao_ficha_preenchida tsfp on sfp.id_tp_situacao_ficha_preench = tsfp.id_tp_situacao_ficha_preenchid ");
		
		
		sqlFrom.append(" join PPG_GESTAO.PROGRAMA_PPG programa on programa.id_programa = proposta.id_programa ");
		sqlFrom.append(" join CORPORATIVO.AREA_AVALIACAO area on area.id_area_avaliacao = faa.id_area_avaliacao ");
		sqlFrom.append(" join CORPORATIVO.AREA_CONHECIMENTO area_avaliacao_proposta on programa.id_area_conhecimento_atual = area_avaliacao_proposta.id_area_conhecimento  ");
		sqlFrom.append(" join CORPORATIVO.INSTITUICAO_ENSINO ies_promotora on ies_promotora.id_instituicao_ensino = proposta.id_ies_promotora ");
		sqlFrom.append(" join CORPORATIVO.INSTITUICAO_ENSINO ies_receptora on ies_receptora.id_instituicao_ensino = proposta.id_ies_receptora ");
		sqlFrom.append(" join CORPORATIVO.PESSOA pessoa_promotora on pessoa_promotora.id_pessoa = ies_promotora.id_instituicao_ensino ");
		sqlFrom.append(" join CORPORATIVO.PESSOA pessoa_receptora on pessoa_receptora.id_pessoa = ies_receptora.id_instituicao_ensino ");
		sqlFrom.append(" join PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER prop_situacao on prop_situacao.id_situacao_prop_minter_dinter = proposta.id_situacao_prop_minter_dinter ");
		sqlFrom.append(" join PPG_PCN.PROP_TP_SITUACAO tipo_situacao on tipo_situacao.id_prop_tp_situacao =  prop_situacao.id_prop_tp_situacao ");
		
		sqlFrom.append(" where  1=1  ");
		sqlFrom.append(" and f.in_ativo = :ativo ");
		
		sqlFrom.append(" and fae.dt_disponivel is not null and trunc(fae.dt_disponivel) <= trunc(sysdate)  ");
		
		if(ValidatorUtil.isNotEmpty(situacoes))
			sqlFrom.append(" and tipo_situacao.id_prop_tp_situacao in :situacoes  ");
		
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			sqlFrom.append(" and proposta.id_programa = :idPrograma ");
		
		sqlFrom.append(" and situacao_ficha.tp_sit_ficha_area_avaliacao = :chancelada ");
		
		sqlFrom.append(" order by fae.DT_DISPONIVEL desc ");
		
		String projCount = new String(" select count (distinct fap.id_ficha_aval_minter_dinter) ");
		
		Query queryCount = getEntityManager().createNativeQuery(projCount + sqlFrom.toString());
		
		Query query = getEntityManager().createNativeQuery(proj.toString() + sqlFrom.toString());
		
		query.setParameter("ativo", Boolean.TRUE);
		queryCount.setParameter("ativo", Boolean.TRUE);
		
		if(ValidatorUtil.isNotEmpty(situacoes)){
			query.setParameter("situacoes",situacoes);
			queryCount.setParameter("situacoes",situacoes);
		}
		
		if(ValidatorUtil.isNotEmpty(idPrograma)){
			query.setParameter("idPrograma", idPrograma);
			queryCount.setParameter("idPrograma", idPrograma);
		}
		
		query.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		queryCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(((BigDecimal) queryCount.getSingleResult()).intValue());
			query.setFirstResult(paginacao.getFirstResult());
			query.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = query.getResultList();
		
		List<AbstractFichaAvaliacao> fichasProposta = new ArrayList<AbstractFichaAvaliacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			FichaAvaliacaoMinterDinter fichaProposta = new FichaAvaliacaoMinterDinter();
			fichaProposta.getTipoAvaliacao();
			fichaProposta.setFicha(new FichaAvaliacao());
			
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.setIesPromotora(new InstituicaoEnsino());
			proposta.setIesReceptora(new InstituicaoEnsino());
			proposta.setPrograma(new Programa());
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date) obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			
			proposta.setId(((BigDecimal)obj[j++]).longValue());
			proposta.setNumeroProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setTipo(new TipoMinterDinter());
			proposta.getTipo().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getTipo().setDenominacao((String)obj[j++]);
			
			proposta.setSituacao(new PropostaSituacaoMinterDinter());
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getSituacao().getTipo().setNome((String)obj[j++]);
			proposta.getIesPromotora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesPromotora().setNmPessoa((String)obj[j++]);
			proposta.getIesReceptora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesReceptora().setNmPessoa((String)obj[j++]);
			proposta.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getPrograma().setNome((String)obj[j++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			
			fichaProposta.setProposta(proposta);
			
			SituacaoFichaPreenchida situacaoFichaPreenchida = new SituacaoFichaPreenchida();
			situacaoFichaPreenchida.setId(((BigDecimal)obj[j++]).longValue());
			TipoSituacaoFichaPreenchida tipoSituacaoFichaPreenchida = new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).longValue());
			tipoSituacaoFichaPreenchida.setDescricao((String)obj[j++]);
			situacaoFichaPreenchida.setTipo(tipoSituacaoFichaPreenchida);
			
			fichaProposta.getPreenchimentoFicha().setSituacao(situacaoFichaPreenchida);
			
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		return fichasProposta;
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} de acordo com o resultado 
	 * publicado
	 * 
	 * @param idPrograma
	 * @param idUsuarioPublico
	 * @param situacoes
	 * @param paginacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao>  findFichasAvaliacaoResultadoPublicado(Long idPrograma, Long idUsuarioPublico ,Collection<Long> situacoes,PaginacaoListagem paginacao){
		
		
		StringBuilder proj = new StringBuilder(" select f.id_ficha_avaliacao as ficha_id , proposta.id_prop_programa as prop_id , proposta.nr_solicitacao as prop_num, proposta.an_solicitacao as prop_ano, ");
		proj.append(" tipo_situacao.id_prop_tp_situacao,tipo_situacao.nm_prop_tp_situacao,ies.id_instituicao_ensino,ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa,");
		proj.append(" proposta.nm_programa as prop_nm_programa ,COALESCE(programa.id_programa, 0),COALESCE(programa.NM_PROGRAMA, '') AS programa_nome ,area.id_area_avaliacao,area.nm_area_avaliacao, "); 
		proj.append(" modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE,");
		proj.append(" area_submissao_proposta.ID_AREA_AVALIACAO as id_area_submissao_proposta, area_submissao_proposta.NM_AREA_AVALIACAO as nm_area_submissao_proposta,");
		proj.append(" fap.id_ficha_avaliacao_proposta , fae.ID_FICHA_AVALIACAO_PREENCHIDA,fae.dt_disponivel, reconsideracao.id_reconsideracao ");
		
		StringBuilder sqlFrom = new StringBuilder(" from PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fap ");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fae on fap.ID_FICHA_AVALIACAO_PREENCHIDA = fae.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa on faa.id_ficha_area_avaliacao = fae.id_ficha_area_avaliacao ");
		sqlFrom.append(" join PPG_AVALIACAO.ficha_avaliacao f on f.id_ficha_avaliacao = faa.id_ficha_avaliacao ");
		sqlFrom.append(" join PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao_ficha on situacao_ficha.id_sit_ficha_area_avaliacao = faa.id_sit_ficha_area_avaliacao ");
		sqlFrom.append(" join PPG_PCN.PROP_PROGRAMA proposta on proposta.id_prop_programa = fap.id_prop_programa  ");
		sqlFrom.append(" JOIN ppg_pcn.prop_programa_ies propostaIes ON proposta.id_prop_programa = propostaIes.id_prop_programa ");
		
		
		sqlFrom.append(" join CORPORATIVO.AREA_AVALIACAO area on area.id_area_avaliacao = faa.id_area_avaliacao ");
		sqlFrom.append(" left join PPG_GESTAO.PROGRAMA_PPG programa on programa.id_programa = proposta.id_programa ");
		sqlFrom.append(" JOIN CORPORATIVO.AREA_AVALIACAO area_avaliacao_proposta ON proposta.id_area_avaliacao = area_avaliacao_proposta.id_area_avaliacao  ");
		sqlFrom.append(" JOIN CORPORATIVO.AREA_AVALIACAO area_submissao_proposta ON proposta.id_area_avaliacao_submissao = area_submissao_proposta.id_area_avaliacao  ");
		sqlFrom.append(" JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = f.ID_PROGRAMA_MODALIDADE ");
		sqlFrom.append("  AND modalidade.ID_PROGRAMA_MODALIDADE =  proposta.ID_PROGRAMA_MODALIDADE ");
		sqlFrom.append(" JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino ");
		sqlFrom.append(" join CORPORATIVO.PESSOA pessoa_ies on pessoa_ies.id_pessoa = ies.id_instituicao_ensino ");
		sqlFrom.append(" join PPG_PCN.PROP_SITUACAO prop_situacao on  prop_situacao.id_prop_situacao = proposta.id_prop_situacao ");
		sqlFrom.append(" join PPG_PCN.PROP_TP_SITUACAO tipo_situacao on tipo_situacao.id_prop_tp_situacao =  prop_situacao.id_prop_tp_situacao ");
		sqlFrom.append(" LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA");
		
		sqlFrom.append(" where  1=1  ");
		sqlFrom.append(" and f.in_ativo = :ativo ");
		sqlFrom.append(" AND propostaIes.IN_IES_PRINCIPAL = :principal ");
		sqlFrom.append(" and fae.dt_disponivel is not null and fae.dt_disponivel <= trunc(sysdate)  ");
		
		if (ValidatorUtil.isNotEmpty(situacoes))
			sqlFrom.append(" and tipo_situacao.id_prop_tp_situacao in :situacoes  ");
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			sqlFrom.append(" and proposta.id_programa = :idPrograma ");
		
		if(ValidatorUtil.isNotEmpty(idUsuarioPublico))
			sqlFrom.append(" and proposta.id_pessoa_fisica_coordenador = :idUsuarioPublico ");
		
		
		sqlFrom.append(" and situacao_ficha.tp_sit_ficha_area_avaliacao = :chancelada ");
		
		sqlFrom.append(" order by fae.DT_DISPONIVEL desc ");
		
		String projCount = new String(" select count (distinct fap.id_ficha_avaliacao_proposta) ");
		
		Query queryCount = getEntityManager().createNativeQuery(projCount + sqlFrom.toString());
		
		Query query = getEntityManager().createNativeQuery(proj.toString() + sqlFrom.toString());
		
		query.setParameter("ativo", Boolean.TRUE);
		queryCount.setParameter("ativo", Boolean.TRUE);
		
		query.setParameter("principal", Boolean.TRUE);
		queryCount.setParameter("principal", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(situacoes)){
			query.setParameter("situacoes",situacoes);
			queryCount.setParameter("situacoes",situacoes);
		}
		
		if(ValidatorUtil.isNotEmpty(idPrograma)){
			query.setParameter("idPrograma", idPrograma);
			queryCount.setParameter("idPrograma", idPrograma);
		}
		
		if(ValidatorUtil.isNotEmpty(idUsuarioPublico)){
			query.setParameter("idUsuarioPublico", idUsuarioPublico);
			queryCount.setParameter("idUsuarioPublico", idUsuarioPublico);
		}
		
		query.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		queryCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(((BigDecimal) queryCount.getSingleResult()).intValue());
			query.setFirstResult(paginacao.getFirstResult());
			query.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = query.getResultList();
		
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
			proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao());
									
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
			
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			
			proposta.getModalidade().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getModalidade().setNome((String)obj[j++]);
			
			proposta.getAreaAvaliacaoSubmissao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacaoSubmissao().setNome((String)obj[j++]);
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());

			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			
			BigDecimal idReconsideracao = (BigDecimal)obj[j++];
			
			if (idReconsideracao != null) {
				fichaProposta.getProposta().setReconsideracao(new Reconsideracao());
				fichaProposta.getProposta().getReconsideracao().setId(idReconsideracao.longValue());
			}
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		return fichasProposta;
	}
	
	/**
	 * Método responsável por retornar as {@link AreaAvaliacao} do consultor Minter/Dinter
	 * em um combo
	 * 
	 * @param idIes
	 * @param nomePrograma
	 * @param idArea
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @param disponivel
	 * @param publicados
	 * @param idsSituacaoPreenchimento
	 * @param idsSituacaoAvaliacao
	 * @param modulo
	 * @param idEventosSAE
	 * @param trazerNaoPreenchidas
	 * @param considerarPeriodo
	 * @param areas
	 * @param numProposta
	 * @param anoProposta
	 * @param idPrograma
	 * @return
	 */
	public List<AreaAvaliacao> areasAvaliacaoConsultorMinterDinterCombo(Long idIes, String nomePrograma, Long idArea, Long idTipo, Long idPeriodo, 
			Long idEtapa, Boolean disponivel, Boolean publicados, List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, Long modulo, List<Long> idEventosSAE, boolean trazerNaoPreenchidas
			,boolean considerarPeriodo, List<AreaAvaliacao> areas ,  Long numProposta, Integer anoProposta,Long idPrograma){
		
		
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereEventosSAE = ValidatorUtil.isNotEmpty(idEventosSAE) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereNumProposta = (numProposta != null && anoProposta != null && numProposta > 0 && anoProposta > 0);
		
		StringBuilder sqlJoin = new StringBuilder(" SELECT areaAvalicao.ID_AREA_AVALIACAO, areaAvalicao.nm_area_avaliacao , COUNT (DISTINCT proposta.id_proposta_minter_dinter) ");
		sqlJoin.append(" FROM ppg_avaliacao.ficha_area_avaliacao fichaArea ");
		sqlJoin.append(" JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao  ");
		sqlJoin.append(" JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao ");
		sqlJoin.append(" AND ficha.id_programa_modalidade = clientela.id_programa_modalidade AND CLIENTELA.ID_AREA_AVALIACAO = areaAvalicao.id_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_minter_dinter.entidade_aval_minter_dinter propClientela ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao  ");
		sqlJoin.append(" JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON propClientela.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter ");
		sqlJoin.append(" LEFT JOIN ppg_gestao.tipo_minter_dinter tipo_minter_dinter ON tipo_minter_dinter.id_tipo_minter_dinter = proposta.id_tipo_minter_dinter ");
		sqlJoin.append(" JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacaoProposta ON proposta.id_situacao_prop_minter_dinter = situacaoProposta.id_situacao_prop_minter_dinter ");
		sqlJoin.append(" JOIN ppg_pcn.prop_tp_situacao tpSituacaoProposta ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao  ");
		sqlJoin.append(" JOIN corporativo.instituicao_ensino ies ON proposta.id_ies_promotora = ies.id_instituicao_ensino  ");
		sqlJoin.append(" JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa  ");
		sqlJoin.append(" JOIN corporativo.instituicao_ensino ies_receptora ON proposta.id_ies_receptora = ies_receptora.id_instituicao_ensino ");
		sqlJoin.append(" JOIN corporativo.pessoa pessoa_receptora ON ies_receptora.id_instituicao_ensino = pessoa_receptora.id_pessoa ");
		sqlJoin.append(" JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa ");
		sqlJoin.append(" AND CLIENTELA.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade  ");
		sqlJoin.append(" JOIN corporativo.area_conhecimento areaAvaliacaoProposta ON programa.id_area_conhecimento_atual = areaAvaliacaoProposta.id_area_conhecimento AND CLIENTELA.ID_AREA_AVALIACAO = areaAvaliacaoProposta.ID_AREA_AVALIACAO ");
		sqlJoin.append(" LEFT JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMinterDinter ON proposta.id_proposta_minter_dinter = fichaMinterDinter.id_proposta_minter_dinter ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaMinterDinter.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid ");
		sqlJoin.append(" where ficha.in_ativo = :ativo AND areaAvalicao.id_area_avaliacao = areaAvaliacaoProposta.id_area_avaliacao AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada  ");
		
		
		if(considerarPeriodo){
			sqlJoin.append(" AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) ");
		}

		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sqlJoin.append(" AND (" + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento)+" OR tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid is null )" );
			else
				sqlJoin.append(" AND " + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento));
		}
						
		if(whereIes)
			sqlJoin.append(" AND ies.id_instituicao_ensino = :idIes ");
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			sqlJoin.append(" AND programa.nm_programa = :nomePrograma ");
		else if(idPrograma != null && idPrograma > 0)
			sqlJoin.append(" AND programa.id_programa = :idPrograma ");
		
		if(whereArea)
			sqlJoin.append(" AND areaAvalicao.id_area_avaliacao = :idArea ");
		else if(modulo == Modulo.PORTAL_CONSULTOR)
			sqlJoin.append(" AND " + SQLUtil.gerarStringInPersistDB("areaAvalicao.id_area_avaliacao", areas));
		
		if(whereTipo)
			sqlJoin.append(" AND etapa.id_tp_avaliacao = :idTipo ");
		
		if(wherePeriodo)
			sqlJoin.append(" AND etapa.id_periodo_avaliacao = :idPeriodo ");
		
		if(whereEtapa)
			sqlJoin.append(" AND etapa.id_etapa_avaliacao = :idEtapa ");
		
		if(disponivel != null){
			if(disponivel){
				sqlJoin.append(" AND preenchimento.dt_disponivel IS NOT NULL  AND preenchimento.dt_disponivel >= trunc(sysdate) ");
			}else{
				sqlJoin.append(" AND (preenchimento.dt_disponivel IS NULL OR preenchimento.dt_disponivel > sysdate ) ");
			}
		}
		
		if(publicados != null){
			if(publicados)
				sqlJoin.append(" AND preenchimento.dt_disponivel IS NOT NULL ");
			else
				sqlJoin.append(" AND preenchimento.dt_disponivel IS NULL ");
		}
		
		if(whereSituacaoProposta)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("situacaoProposta.id_prop_tp_situacao", idsSituacaoAvaliacao) );
		
		if(whereEventosSAE)
			sqlJoin.append(" AND " + SQLUtil.gerarStringIn("clientela.id_evento_sae", idEventosSAE));
		
		if (whereNumProposta){
			sqlJoin.append(" AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ");
		}		
		sqlJoin.append(" GROUP BY areaAvalicao.ID_AREA_AVALIACAO , areaAvalicao.nm_area_avaliacao ");				
		
		Query q = getEntityManager().createNativeQuery(sqlJoin.toString());				
		
		q.setParameter("ativo", Boolean.TRUE);		
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);	
		
		if(considerarPeriodo)
			q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);			
						
		if(whereIes)
			q.setParameter("idIes", idIes);			
				
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			q.setParameter("nomePrograma", nomePrograma);			
		else if(idPrograma != null && idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);			
					
		if(whereArea)
			q.setParameter("idArea", idArea);			
				
		if(whereTipo)
			q.setParameter("idTipo", idTipo);			
				
		if(wherePeriodo)
			q.setParameter("idPeriodo", idPeriodo);			
				
		if(whereEtapa)
			q.setParameter("idEtapa", idEtapa);			
				
		if (whereNumProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);			
			
		}
				
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();		
		List<AreaAvaliacao> areasAvaliacao = new ArrayList<AreaAvaliacao>();
		for(Object obj[]: lista){			
			
			if(((BigDecimal) obj[2]).longValue() > 0L){				
				AreaAvaliacao av = new AreaAvaliacao();
				av.setId(((BigDecimal)obj[0]).longValue());
				av.setNome((String) obj[1]);
				areasAvaliacao.add(av);
			}
		}		
				
		return areasAvaliacao;
	}
	
	/**
	 * Método responsável por retornar as {@link AreaAvaliacao} do consultor de propostas de
	 * cursos novos em um combo
	 * 
	 * @param idIes
	 * @param nomePrograma
	 * @param idModalidade
	 * @param idArea
	 * @param idTipo
	 * @param idPeriodo
	 * @param idEtapa
	 * @param idPessoaCoord
	 * @param disponivel
	 * @param publicados
	 * @param idsSituacaoPreenchimento
	 * @param idsSituacaoAvaliacao
	 * @param modulo
	 * @param idEventosSAE
	 * @param trazerNaoPreenchidas
	 * @param considerarPeriodo
	 * @param areas
	 * @param numProposta
	 * @param anoProposta
	 * @return
	 */
	public List<AreaAvaliacao> areasAvaliacaoConsultorPropostaCursosNovosCombo(Long idIes, String nomePrograma, Long idModalidade, 
			Long idArea, Long idTipo, Long idPeriodo, Long idEtapa, Long idPessoaCoord, Boolean disponivel, Boolean publicados, 
			List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, List<Long> idEventosSAE, boolean trazerNaoPreenchidas, 
			boolean considerarPeriodo, List<AreaAvaliacao> areas , Long numProposta, Integer anoProposta){
				
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereCoordenador = (idPessoaCoord != null && idPessoaCoord > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereEventosSAE = ValidatorUtil.isNotEmpty(idEventosSAE) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereNumProposta = (numProposta != null && anoProposta != null && numProposta > 0 && anoProposta > 0);
				
		StringBuilder sqlJoin = new StringBuilder(" SELECT areaAvalicao.ID_AREA_AVALIACAO, areaAvalicao.nm_area_avaliacao, COUNT(DISTINCT proposta.id_prop_programa) ");
		sqlJoin.append(" FROM ppg_avaliacao.ficha_area_avaliacao fichaArea ");
		sqlJoin.append(" JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao ");
		sqlJoin.append(" JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao ");
		sqlJoin.append(" JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao  ");
		sqlJoin.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao  ");
		sqlJoin.append(" JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao ");
		sqlJoin.append(" AND ficha.id_programa_modalidade = clientela.id_programa_modalidade ");
		sqlJoin.append(" AND clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao ");
		sqlJoin.append(" AND etapa.id_tp_avaliacao = :idTipoEtapa ");
		sqlJoin.append(" JOIN ppg_avaliacao.entidade_avaliativa_proposta propClientela ");
		sqlJoin.append(" ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao ");
		sqlJoin.append(" JOIN ppg_pcn.prop_programa proposta ON propClientela.id_prop_programa = proposta.id_prop_programa ");
		sqlJoin.append(" AND fichaArea.id_area_avaliacao = proposta.id_area_avaliacao AND clientela.id_area_avaliacao = proposta.id_area_avaliacao ");
		sqlJoin.append(" JOIN ppg_gestao.programa_modalidade modalidade  ");
		sqlJoin.append(" ON clientela.id_programa_modalidade = modalidade.id_programa_modalidade AND clientela.id_programa_modalidade = proposta.id_programa_modalidade  ");
		sqlJoin.append(" JOIN ppg_pcn.prop_situacao situacaoProposta ON proposta.id_prop_situacao = situacaoProposta.id_prop_situacao ");
		sqlJoin.append(" JOIN ppg_pcn.prop_tp_situacao tpSituacaoProposta ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao");
		sqlJoin.append(" JOIN ppg_pcn.prop_programa_ies propostaIes ON proposta.id_prop_programa = propostaIes.id_prop_programa ");
		sqlJoin.append(" JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino ");
		sqlJoin.append(" JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa ");
		sqlJoin.append(" LEFT JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.ficha_avaliacao_proposta fichaProposta ON proposta.id_prop_programa = fichaProposta.id_prop_programa  ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ");
		sqlJoin.append(" ON fichaProposta.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" AND fichaArea.id_ficha_area_avaliacao = preenchimento.id_ficha_area_avaliacao ");
		sqlJoin.append(" AND ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid  ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.RECONSIDERACAO reconsideracao ON (reconsideracao.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida) ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.prop_mudanca_area solicitacao ON proposta.id_prop_programa = solicitacao.id_prop_programa  AND preenchimento.id_ficha_avaliacao_preenchida = solicitacao.id_ficha_avaliacao_preenchida ");
		sqlJoin.append(" LEFT JOIN ppg_avaliacao.situacao_prop_mudanca_area situacaoSolicitacao ON solicitacao.id_situacao_prop_mudanca_area = situacaoSolicitacao.id_situacao_prop_mudanca_area ");
		sqlJoin.append(" WHERE propostaIes.in_ies_principal = :principal  ");
		sqlJoin.append(" AND ficha.in_ativo = :ativo  ");
		sqlJoin.append(" AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada ");
		sqlJoin.append(" AND COALESCE (situacaoSolicitacao.id_situacao_prop_mudanca_area,0) not  in (1,2) ");
		
		if(considerarPeriodo){
			sqlJoin.append( " AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) AND propClientela.in_ativo = :ativo ");
		}
		
		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sqlJoin.append( " AND (" + SQLUtil.gerarStringIn(" tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid ", idsSituacaoPreenchimento) +	" OR preenchimento.id_situacao_ficha_preenchida is null ) ");
			else
				sqlJoin.append( " AND " + SQLUtil.gerarStringIn(" tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid ", idsSituacaoPreenchimento));
		}
						
		if(whereIes)
			sqlJoin.append( " AND ies.id_instituicao_ensino = :idIes " );
		
		if(wherePrograma)
			sqlJoin.append( " AND (proposta.nm_programa = :nomePrograma OR programa.nm_programa = :nomePrograma) ");
		
		if(whereModalidade)
			sqlJoin.append( " AND ficha.id_programa_modalidade = :idModalidade ");
		
		if(whereArea)
			sqlJoin.append( " AND areaAvalicao.id_area_avaliacao = :idArea " );
		else if(ValidatorUtil.isNotEmpty(areas))
			sqlJoin.append( " AND " + SQLUtil.gerarStringInPersistDB("areaAvalicao.id_area_avaliacao", areas) );
		
		if(whereTipo)
			sqlJoin.append(" AND etapa.id_tp_avaliacao = :idTipo ");
		
		if(wherePeriodo)
			sqlJoin.append( "AND etapa.id_periodo_avaliacao = :idPeriodo " );
		
		if(whereEtapa)
			sqlJoin.append( "AND etapa.id_etapa_avaliacao = :idEtapa " );
		
		if(whereSituacaoProposta)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("situacaoProposta.id_prop_tp_situacao", idsSituacaoAvaliacao) );
		
		if(whereCoordenador)
			sqlJoin.append( " AND proposta.id_pessoa_fisica_coordenador = :idPessoaCoord " );
		
		if(disponivel != null){
			if(disponivel){
				sqlJoin.append(	" AND preenchimento.dt_disponivel IS NOT NULL AND preenchimento.dt_disponivel <= sysdate " );
			}else{
				sqlJoin.append(" AND (preenchimento.dt_disponivel IS NULL OR preenchimento.dt_disponivel > sysdate ) " );
			}
		}
		
		if(publicados != null){
			if(publicados)
				sqlJoin.append( " AND preenchimento.dt_disponivel IS NOT NULL " );
			else
				sqlJoin.append( " AND preenchimento.dt_disponivel IS NULL " );
		}
		
		if(whereEventosSAE)
			sqlJoin.append( " AND " + SQLUtil.gerarStringIn("clientela.id_evento_sae", idEventosSAE) );
		
		if (whereNumProposta)
			sqlJoin.append( " AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta " );

		
		sqlJoin.append( " GROUP BY areaAvalicao.ID_AREA_AVALIACAO, areaAvalicao.nm_area_avaliacao " );
		
				
		Query q = getEntityManager().createNativeQuery(sqlJoin.toString());
				
		q.setParameter("principal", Boolean.TRUE);
				
		q.setParameter("ativo", Boolean.TRUE);
		
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		q.setParameter("idTipoEtapa", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		
		if(considerarPeriodo)
			q.setParameter("hoje", new Date());
							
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
					
		if(whereCoordenador)
			q.setParameter("idPessoaCoord", idPessoaCoord);
					
		if (whereNumProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();		
		List<AreaAvaliacao> areasAvaliacao = new ArrayList<AreaAvaliacao>();
		for(Object obj[]: lista){			
			
			if(((BigDecimal) obj[2]).longValue() > 0L){				
				AreaAvaliacao av = new AreaAvaliacao();
				av.setId(((BigDecimal)obj[0]).longValue());
				av.setNome((String) obj[1]);
				areasAvaliacao.add(av);
			}
		}		
				
		return areasAvaliacao;
	}	
	
	/**
	 * Responsável por recuperar as fichas de avaliação de acordo com as propostas
	 * Minter/Dinter pelo resultado publicado
	 * 
	 * @param numero
	 * @param ano
	 * @param idModalidade
	 * @param idAreaAvaliacao
	 * @param idIesPromotora
	 * @param idIesReceptora
	 * @param dataInicial
	 * @param dataFinal
	 * @param paginacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao>  findPropostasMinterDinterResultadoPublicado(Long numero , Long ano , Long idModalidade , Long idAreaAvaliacao, Long idIesPromotora , Long idIesReceptora,
			Date dataInicial , Date dataFinal, PaginacaoListagem paginacao ){
		
		
		StringBuilder proj = new StringBuilder(" select fap.id_ficha_aval_minter_dinter,faa.id_ficha_area_avaliacao,fae.id_ficha_avaliacao_preenchida,fae.dt_disponivel,f.id_ficha_avaliacao, ");
		proj.append(" proposta.id_proposta_minter_dinter , proposta.nr_prop_minter_dinter , proposta.an_prop_minter_dinter , ");
		proj.append(" prop_situacao.id_situacao_prop_minter_dinter , tipo_situacao.id_prop_tp_situacao, tipo_situacao.nm_prop_tp_situacao ,tipo_md.id_tipo_minter_dinter,tipo_md.ds_tipo_minter_dinter,  ");
		proj.append(" ies_promotora.id_instituicao_ensino as id_promotora, ies_promotora.sg_instituicao_ensino as sigla_promotora, pessoa_promotora.nm_pessoa as nome_promotora, ");
		proj.append(" ies_receptora.id_instituicao_ensino  as id_receptora , ies_receptora.sg_instituicao_ensino as sigla_receptora, pessoa_receptora.nm_pessoa as nome_receptora , ");
		proj.append(" programa.id_programa,programa.NM_PROGRAMA,area.id_area_avaliacao,area.nm_area_avaliacao, modalidade.ID_PROGRAMA_MODALIDADE , modalidade.NM_PROGRAMA_MODALIDADE , modalidade.SG_PROGRAMA_MODALIDADE , area_avaliacao_proposta.id_area_conhecimento ");
		
		String projCount = " select count ( distinct proposta.id_proposta_minter_dinter) ";
		
		StringBuilder from = new StringBuilder(" from PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fap ");
		from.append(" join PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fae on fap.ID_FICHA_AVALIACAO_PREENCHIDA = fae.ID_FICHA_AVALIACAO_PREENCHIDA ");
		from.append(" join PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa on faa.id_ficha_area_avaliacao = fae.id_ficha_area_avaliacao ");
		from.append(" join PPG_AVALIACAO.ficha_avaliacao f on f.id_ficha_avaliacao = faa.id_ficha_avaliacao ");
		from.append(" join PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao_ficha on situacao_ficha.id_sit_ficha_area_avaliacao = faa.id_sit_ficha_area_avaliacao ");
		from.append(" join PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta on proposta.id_proposta_minter_dinter = fap.id_proposta_minter_dinter ");
		from.append(" join PPG_GESTAO.TIPO_MINTER_DINTER tipo_md on tipo_md.id_tipo_minter_dinter = proposta.id_tipo_minter_dinter ");
		from.append(" join ppg_avaliacao.situacao_ficha_preenchida sfp on sfp.id_situacao_ficha_preenchida = fae.id_situacao_ficha_preenchida ");
		from.append(" join ppg_avaliacao.tp_situacao_ficha_preenchida tsfp on sfp.id_tp_situacao_ficha_preench = tsfp.id_tp_situacao_ficha_preenchid ");
		from.append(" join PPG_GESTAO.PROGRAMA_PPG programa on programa.id_programa = proposta.id_programa ");
		from.append(" join PPG_GESTAO.programa_modalidade modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade ");
		from.append(" join CORPORATIVO.AREA_AVALIACAO area on area.id_area_avaliacao = faa.id_area_avaliacao ");
		
		from.append(" join CORPORATIVO.AREA_CONHECIMENTO area_avaliacao_proposta on programa.id_area_conhecimento_atual = area_avaliacao_proposta.id_area_conhecimento ");
		from.append(" join CORPORATIVO.INSTITUICAO_ENSINO ies_promotora on ies_promotora.id_instituicao_ensino = proposta.id_ies_promotora ");
		from.append(" join CORPORATIVO.INSTITUICAO_ENSINO ies_receptora on ies_receptora.id_instituicao_ensino = proposta.id_ies_receptora ");
		from.append(" join CORPORATIVO.PESSOA pessoa_promotora on pessoa_promotora.id_pessoa = ies_promotora.id_instituicao_ensino ");
		from.append(" join CORPORATIVO.PESSOA pessoa_receptora on pessoa_receptora.id_pessoa = ies_receptora.id_instituicao_ensino ");
		from.append(" join PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER prop_situacao on prop_situacao.id_situacao_prop_minter_dinter = proposta.id_situacao_prop_minter_dinter ");
		from.append(" join PPG_PCN.PROP_TP_SITUACAO tipo_situacao on tipo_situacao.id_prop_tp_situacao =  prop_situacao.id_prop_tp_situacao ");
		from.append(" where 1=1 ");
		from.append(" and f.in_ativo = :ativo ");
		from.append(" and situacao_ficha.tp_sit_ficha_area_avaliacao = :chancelada ");
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano))
			from.append(" and proposta.nr_prop_minter_dinter = :numero  and proposta.an_prop_minter_dinter = :ano ");
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			from.append(" and modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ");
		
		
		if(ValidatorUtil.isNotEmpty(idIesPromotora))
			from.append(" and ies_promotora.id_instituicao_ensino = :idIesPromotora ");
		
			
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			from.append(" and ies_receptora.id_instituicao_ensino = :idIesReceptora ");
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			from.append(" and area.id_area_avaliacao = :areaAvaliacao ");
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal))
				from.append(" and fae.dt_disponivel between :dataInicial and :dataFinal ");
		else 	from.append(" and fae.dt_disponivel is not null ");
			
		
		Query query = getEntityManager().createNativeQuery(proj + from.toString());
		
		query.setParameter("ativo", Boolean.TRUE);
		query.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
			query.setParameter("numero",numero);
			query.setParameter("ano",ano);
		}
		
		if(ValidatorUtil.isNotEmpty(idIesPromotora))
			query.setParameter("idIesPromotora",idIesPromotora);
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			query.setParameter("idIesReceptora",idIesReceptora);
		
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			query.setParameter("modalidade",idModalidade);
		

		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			query.setParameter("areaAvaliacao",idAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)){
			query.setParameter("dataInicial",dataInicial);
			query.setParameter("dataFinal",dataFinal);
		}
		
		
		if (paginacao != null){
			
			Query queryCount = getEntityManager().createNativeQuery(projCount + from.toString());
			
			queryCount.setParameter("ativo", Boolean.TRUE);
			queryCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			
			if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
				queryCount.setParameter("numero",numero);
				queryCount.setParameter("ano",ano);
			}
			
			if(ValidatorUtil.isNotEmpty(idIesPromotora))
				queryCount.setParameter("idIesPromotora",idIesPromotora);
			
			if(ValidatorUtil.isNotEmpty(idIesReceptora))
				queryCount.setParameter("idIesReceptora",idIesReceptora);
			
			if(ValidatorUtil.isNotEmpty(idModalidade))
				queryCount.setParameter("modalidade",idModalidade);
			
			if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
				queryCount.setParameter("areaAvaliacao",idAreaAvaliacao);
			
			
			if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)){
				queryCount.setParameter("dataInicial",dataInicial);
				queryCount.setParameter("dataFinal",dataFinal);
			}
			
			paginacao.setTotalRegistros(((BigDecimal) queryCount.getSingleResult()).intValue());
			query.setFirstResult(paginacao.getFirstResult());
			query.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]>  resultList = query.getResultList();
		
		List<AbstractFichaAvaliacao> fichas = new ArrayList<>();
		
		if(resultList != null && !resultList.isEmpty()){
			
			for(Object [] obj : resultList){
				
				int i = 0;
				
				
				FichaAvaliacaoMinterDinter fichaAvaliacaoMinterDinter = new FichaAvaliacaoMinterDinter();
				fichaAvaliacaoMinterDinter.setId(((BigDecimal)obj[i++]).longValue());
				
				FichaAreaAvaliacao fichaAreaAvaliacao = new FichaAreaAvaliacao();
				fichaAreaAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
				
				fichaAvaliacaoMinterDinter.setFichaArea(fichaAreaAvaliacao);
				
				FichaAvaliacaoPreenchida fichaAvaliacaoPreenchida = new FichaAvaliacaoPreenchida();
				fichaAvaliacaoPreenchida.setId(((BigDecimal)obj[i++]).longValue());
				
				fichaAvaliacaoPreenchida.setDataDisponivel((Date) obj[i++]);
				
				FichaAvaliacao fichaAvaliacao = new FichaAvaliacao();
				fichaAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
				
				fichaAvaliacaoMinterDinter.setPreenchimentoFicha(fichaAvaliacaoPreenchida);
				fichaAvaliacaoMinterDinter.setFicha(fichaAvaliacao);

				PropostaMinterDinter proposta = new PropostaMinterDinter();
				proposta.setId(((BigDecimal)obj[i++]).longValue());
				
				proposta.setNumeroProposta(((BigDecimal)obj[i++]).longValue());
				proposta.setAnoProposta(((BigDecimal)obj[i++]).longValue());
				
				PropostaSituacaoMinterDinter propostaSituacaoMinterDinter = new PropostaSituacaoMinterDinter();
				propostaSituacaoMinterDinter.setId(((BigDecimal)obj[i++]).longValue());
				
				TipoSituacaoProjeto tipoSituacaoProjeto = new TipoSituacaoProjeto(((BigDecimal)obj[i++]).longValue() , ((String)obj[i++]));
				propostaSituacaoMinterDinter.setTipo(tipoSituacaoProjeto);
				proposta.setSituacao(propostaSituacaoMinterDinter);
				
				TipoMinterDinter tipoMinterDinter = new TipoMinterDinter();
				tipoMinterDinter.setId(((BigDecimal)obj[i++]).longValue());
				tipoMinterDinter.setDenominacao(((String)obj[i++]));
				
				InstituicaoEnsino iesPromotora = new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue());
				iesPromotora.setSgInstituicaoEnsino((String)obj[i++]);
				iesPromotora.setNmPessoa((String)obj[i++]);
				
				proposta.setIesPromotora(iesPromotora);
				
				InstituicaoEnsino iesReceptora = new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue());
				iesReceptora.setSgInstituicaoEnsino((String)obj[i++]);
				iesReceptora.setNmPessoa((String)obj[i++]);
				
				proposta.setIesReceptora(iesReceptora);
				
				Programa programa = new Programa(((BigDecimal)obj[i++]).longValue());
				programa.setNome((String)obj[i++]);
				AreaAvaliacao areaAvaliacao = new AreaAvaliacao(((BigDecimal)obj[i++]).longValue());
				areaAvaliacao.setNome((String)obj[i++]);
				ProgramaModalidade programaModalidade = new ProgramaModalidade(((BigDecimal)obj[i++]).longValue());
				programaModalidade.setNome((String)obj[i++]);
				programaModalidade.setSigla(((Character)obj[i++]).charValue());
				
				programa.setAreaConhecimento(new AreaConhecimento());
				programa.getAreaConhecimento().setId(((BigDecimal)obj[i++]).longValue());
				programa.getAreaConhecimento().setAreaAvaliacao(areaAvaliacao);
				programa.setModalidade(programaModalidade);
				
				proposta.setPrograma(programa);
				proposta.setTipo(tipoMinterDinter);
				
				
				fichaAvaliacaoMinterDinter.setProposta(proposta);
				
				fichas.add(fichaAvaliacaoMinterDinter);
			}
		}
		return fichas;
	}
	
	/**
	 * Responsável por recuperar as fichas de avaliação de acordo com as propostas de
	 * cursos novos
	 * 
	 * @param numero
	 * @param ano
	 * @param idModalidade
	 * @param idAreaAvaliacao
	 * @param idIes
	 * @param dataInicial
	 * @param dataFinal
	 * @param paginacao
	 * @return
	 */
	public List<AbstractFichaAvaliacao>  findPropostasCursosNovosResultadoPublicado(Long numero , Long ano , Long idModalidade , Long idAreaAvaliacao, Long idIes,
			Date dataInicial , Date dataFinal, PaginacaoListagem paginacao){
		
		
		StringBuilder proj = new StringBuilder(" select f.id_ficha_avaliacao as ficha_id , proposta.id_prop_programa as prop_id , proposta.nr_solicitacao as prop_num, proposta.an_solicitacao as prop_ano, ");
		proj.append(" tipo_situacao.id_prop_tp_situacao,tipo_situacao.nm_prop_tp_situacao,ies.id_instituicao_ensino,ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa,");
		proj.append(" proposta.nm_programa as prop_nm_programa ,COALESCE(programa.id_programa, 0),COALESCE(programa.NM_PROGRAMA, '') AS programa_nome ,area.id_area_avaliacao,area.nm_area_avaliacao,  modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE,");
		proj.append(" fap.id_ficha_avaliacao_proposta , fae.ID_FICHA_AVALIACAO_PREENCHIDA,fae.dt_disponivel ");
		
		StringBuilder sqlFrom = new StringBuilder(" from PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fap ");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fae on fap.ID_FICHA_AVALIACAO_PREENCHIDA = fae.ID_FICHA_AVALIACAO_PREENCHIDA ");
		sqlFrom.append(" join PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa on faa.id_ficha_area_avaliacao = fae.id_ficha_area_avaliacao ");
		sqlFrom.append(" join PPG_AVALIACAO.ficha_avaliacao f on f.id_ficha_avaliacao = faa.id_ficha_avaliacao ");
		sqlFrom.append(" join PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao_ficha on situacao_ficha.id_sit_ficha_area_avaliacao = faa.id_sit_ficha_area_avaliacao ");
		sqlFrom.append(" join PPG_PCN.PROP_PROGRAMA proposta on proposta.id_prop_programa = fap.id_prop_programa  ");
		sqlFrom.append(" JOIN ppg_pcn.prop_programa_ies propostaIes ON proposta.id_prop_programa = propostaIes.id_prop_programa ");
		
		
		sqlFrom.append(" join CORPORATIVO.AREA_AVALIACAO area on area.id_area_avaliacao = faa.id_area_avaliacao ");
		sqlFrom.append(" left join PPG_GESTAO.PROGRAMA_PPG programa on programa.id_programa = proposta.id_programa ");
		sqlFrom.append(" JOIN CORPORATIVO.AREA_AVALIACAO area_avaliacao_proposta ON proposta.id_area_avaliacao = area_avaliacao_proposta.id_area_avaliacao  ");
		sqlFrom.append(" JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = f.ID_PROGRAMA_MODALIDADE ");
		sqlFrom.append("  AND modalidade.ID_PROGRAMA_MODALIDADE =  proposta.ID_PROGRAMA_MODALIDADE ");
		sqlFrom.append(" JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino ");
		sqlFrom.append(" join CORPORATIVO.PESSOA pessoa_ies on pessoa_ies.id_pessoa = ies.id_instituicao_ensino ");
		sqlFrom.append(" join PPG_PCN.PROP_SITUACAO prop_situacao on  prop_situacao.id_prop_situacao = proposta.id_prop_situacao ");
		sqlFrom.append(" join PPG_PCN.PROP_TP_SITUACAO tipo_situacao on tipo_situacao.id_prop_tp_situacao =  prop_situacao.id_prop_tp_situacao ");
		
		sqlFrom.append(" where  1=1  ");
		sqlFrom.append(" and f.in_ativo = :ativo ");
		sqlFrom.append(" and situacao_ficha.tp_sit_ficha_area_avaliacao = :chancelada ");
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano))
			sqlFrom.append(" and proposta.nr_solicitacao= :numero  and proposta.an_solicitacao = :ano");
		
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			sqlFrom.append(" and modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ");
		
		
		if(ValidatorUtil.isNotEmpty(idIes))
			sqlFrom.append(" and ies.id_instituicao_ensino = :idIes ");
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			sqlFrom.append(" and area.id_area_avaliacao = :areaAvaliacao ");
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal))
			sqlFrom.append(" and fae.dt_disponivel between :dataInicial and :dataFinal ");
	else 	sqlFrom.append(" and fae.dt_disponivel is not null ");
		
					
		sqlFrom.append(" order by fae.DT_DISPONIVEL desc ");
		
		String projCount = new String(" select count (distinct fap.id_ficha_avaliacao_proposta) ");
		
		Query query = getEntityManager().createNativeQuery(proj.toString() + sqlFrom.toString());
		
		query.setParameter("ativo", Boolean.TRUE);
		query.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
			query.setParameter("numero", numero);
			query.setParameter("ano", ano);
		}
		
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			query.setParameter("modalidade", idModalidade);
		
		
		if(ValidatorUtil.isNotEmpty(idIes))
			query.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			query.setParameter("areaAvaliacao", idAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)){
			query.setParameter("dataInicial", dataInicial);
			query.setParameter("dataFinal", dataFinal);
		}
		
		if (paginacao != null){
			
			Query queryCount = getEntityManager().createNativeQuery(projCount + sqlFrom.toString());
			
			queryCount.setParameter("ativo", Boolean.TRUE);
			queryCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			
			if(ValidatorUtil.isNotEmpty(numero) && ValidatorUtil.isNotEmpty(ano)){
				queryCount.setParameter("numero", numero);
				queryCount.setParameter("ano", ano);
			}
			
			if(ValidatorUtil.isNotEmpty(idModalidade))
				queryCount.setParameter("modalidade", idModalidade);
			
			if(ValidatorUtil.isNotEmpty(idIes))
				queryCount.setParameter("idIes", idIes);
			
			if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
				queryCount.setParameter("areaAvaliacao", idAreaAvaliacao);
			
			if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)){
				queryCount.setParameter("dataInicial", dataInicial);
				queryCount.setParameter("dataFinal", dataFinal);
			}
			
			paginacao.setTotalRegistros(((BigDecimal) queryCount.getSingleResult()).intValue());
			query.setFirstResult(paginacao.getFirstResult());
			query.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = query.getResultList();
		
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
			
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			
			proposta.getModalidade().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getModalidade().setNome((String)obj[j++]);
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());

			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		return fichasProposta;
	}
	
	
	public long getQtdFichasAvaliacaoMinterDinterChancela(List<Long> idsSituacaoPreenchimento, List<Long> idsAreasAvaliacao){
		String sql = "SELECT COUNT(DISTINCT proposta.nr_prop_minter_dinter) " +
				"FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
				"JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
				"JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao " +
				"JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				"JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
				"JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " +
				"		AND clientela.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
				"JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria ON consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"JOIN CORPORATIVO.RELACIONAMENTO_PESSOA consultor ON consultor.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO " +
				"JOIN ppg_minter_dinter.entidade_aval_minter_dinter minterDinterClientela ON clientela.id_contexto_avaliacao = minterDinterClientela.id_contexto_avaliacao " +
				"JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON minterDinterClientela.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " +
				"JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacaoProposta ON proposta.id_situacao_prop_minter_dinter = situacaoProposta.id_situacao_prop_minter_dinter " +
				"JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
				"JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				"	AND modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
				"LEFT JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMinter ON proposta.id_proposta_minter_dinter = fichaMinter.id_proposta_minter_dinter " +
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaMinter.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				"		AND fichaArea.id_ficha_area_avaliacao = preenchimento.id_ficha_area_avaliacao " +
				"LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida "+
				"WHERE etapa.id_tp_avaliacao = :idTipo " +
				"AND ficha.in_ativo = :ativo " +
				"AND clientela.dh_fim_contexto >= :hoje " +
				"AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada " +
				"AND situacaoProposta.id_prop_tp_situacao = :pendenteAvaliacao " +
				"AND " + SQLUtil.gerarStringIn("situacaoPreenchimento.id_tp_situacao_ficha_preench", idsSituacaoPreenchimento);

		
		if(ValidatorUtil.isNotEmpty(idsAreasAvaliacao))
			sql += " AND " + SQLUtil.gerarStringIn("areaAvalicao.id_area_avaliacao", idsAreasAvaliacao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipo", TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("pendenteAvaliacao", TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
		
	}
	
	public List<AbstractFichaAvaliacao> findFichasMinterDinterDiligencia(List<Long> idIes, Long idIesReceptora, String nomePrograma, Long idModalidade, Long idTipo, Long idPeriodo, 
			Long idEtapa, Boolean disponivel, Boolean publicados, List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, boolean trazerNaoPreenchidas,
			boolean considerarPeriodo, Long areaAvaliacao,  Long numProposta, long anoProposta, PaginacaoListagem paginacao,Long idPrograma,Long idRelConsultor, boolean considerarDiligenciaProposta){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereNumProposta = ValidatorUtil.isNotEmpty(numProposta) && ValidatorUtil.isNotEmpty(anoProposta);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idRelConsultor);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		
		String sqlProj = " SELECT DISTINCT ficha.id_ficha_avaliacao, proposta.id_proposta_minter_dinter, tipo_minter_dinter.ds_tipo_minter_dinter, proposta.nr_prop_minter_dinter, " +
						 " 		  proposta.an_prop_minter_dinter, tpSituacaoProposta.id_prop_tp_situacao, tpSituacaoProposta.nm_prop_tp_situacao," +
						 " 		  ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa, " +
						 " 		  COALESCE(ies_receptora.id_instituicao_ensino, 0) as id_recep, ies_receptora.sg_instituicao_ensino as sg_recep, pessoa_receptora.nm_pessoa as nm_recep, " +
						 "		  programa.id_programa, programa.nm_programa, areaAvalicao.id_area_avaliacao, areaAvalicao.nm_area_avaliacao, " +
						 "		  modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
						 "		  COALESCE(fichaMinterDinter.id_ficha_aval_minter_dinter, 0), " +
						 "		  situacaoFicha.id_sit_ficha_area_avaliacao, situacaoFicha.tp_sit_ficha_area_avaliacao, " +
						 "		  COALESCE(preenchimento.id_ficha_avaliacao_preenchida, 0), preenchimento.dt_disponivel, " +
						 "		  COALESCE(situacaoPreenchimento.id_situacao_ficha_preenchida, 0), " +
						 "		  COALESCE(tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, :idNaoPreenchida), " +
						 "		  COALESCE(tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, :naoPreenchida),  " +
						 "		  COALESCE(situacaoPreenchimento.id_relacionamento, 0), clientela.id_contexto_avaliacao ";

		String sqlJoin = " FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
						 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
						 "	JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
						 "	JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao" +
						 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
						 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
						 "	JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
						 "	JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " +
						 "		AND CLIENTELA.ID_AREA_AVALIACAO = areaAvalicao.id_area_avaliacao " +
						 "	JOIN ppg_minter_dinter.entidade_aval_minter_dinter propClientela ON clientela.id_contexto_avaliacao = propClientela.id_contexto_avaliacao " +
						 "	JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria ON consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
						 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA consultor ON consultor.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO" +
						 "	JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON propClientela.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " +
						 "	JOIN ppg_gestao.tipo_minter_dinter tipo_minter_dinter ON tipo_minter_dinter.id_tipo_minter_dinter = proposta.id_tipo_minter_dinter " +
						 "	JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacaoProposta ON proposta.id_situacao_prop_minter_dinter = situacaoProposta.id_situacao_prop_minter_dinter " +
						 "	JOIN ppg_minter_dinter.prop_tp_situacao tpSituacaoProposta ON tpSituacaoProposta.id_prop_tp_situacao = situacaoProposta.id_prop_tp_situacao " +
						 "	JOIN corporativo.instituicao_ensino ies ON proposta.id_ies_promotora = ies.id_instituicao_ensino " +
						 "	JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa  " +
						 "	JOIN corporativo.instituicao_ensino ies_receptora ON proposta.id_ies_receptora = ies_receptora.id_instituicao_ensino " +
						 "	JOIN corporativo.pessoa pessoa_receptora ON ies_receptora.id_instituicao_ensino = pessoa_receptora.id_pessoa " +
						 "	JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
						 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
						 "		AND modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
						 "	JOIN corporativo.area_conhecimento areaAvaliacaoProposta ON programa.id_area_conhecimento_atual = areaAvaliacaoProposta.id_area_conhecimento " +
						 "	LEFT JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMinterDinter ON proposta.id_proposta_minter_dinter = fichaMinterDinter.id_proposta_minter_dinter " +
						 "	LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaMinterDinter.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
						 "	LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " +
						 "	LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " +
						 "	WHERE ficha.in_ativo = :ativo " +
						 "		AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada  ";
		
		
		if(considerarPeriodo){
			sqlJoin += " AND (clientela.dh_inicio_contexto <= :hoje AND clientela.dh_fim_contexto >= :hoje ) ";
		}

		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sqlJoin += " AND (" + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento)+" OR tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid is null )" ;
			else
				sqlJoin += " AND " + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento);
		}
						
		if(whereIes)
			sqlJoin += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora))
			sqlJoin += " AND ies_receptora.id_instituicao_ensino = :idIesReceptora";
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			sqlJoin += " AND  " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma");
		else if(idPrograma != null && idPrograma > 0)
			sqlJoin += " AND programa.id_programa = :idPrograma ";
		
		if(whereModalidade)
			sqlJoin += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			sqlJoin += " AND areaAvalicao.id_area_avaliacao = :area ";
		
		if(whereTipo)
			sqlJoin += " AND tipoAva.id_tp_avaliacao = :idTipo ";
		
		if(wherePeriodo)
			sqlJoin += " AND periodo.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sqlJoin += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if(disponivel != null){
			if(disponivel){
				sqlJoin += " AND preenchimento.dt_disponivel IS NOT NULL  AND preenchimento.dt_disponivel >= trunc(sysdate) ";
			}else{
				sqlJoin += " AND (preenchimento.dt_disponivel IS NULL OR preenchimento.dt_disponivel > sysdate ) ";
			}
		}
		
		if(publicados != null){
			if(publicados)
				sqlJoin += " AND preenchimento.dt_disponivel IS NOT NULL ";
			else
				sqlJoin += " AND preenchimento.dt_disponivel IS NULL ";
		}
		
		if(whereSituacaoProposta)
			sqlJoin +=  " AND " + SQLUtil.gerarStringIn("situacaoProposta.id_prop_tp_situacao", idsSituacaoAvaliacao) ;
		
		if (whereNumProposta){
			sqlJoin += " AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
		}
		
		if (whereConsultor)
			sqlJoin += " AND consultor.ID_RELACIONAMENTO = :idRelacionamento ";
		
		if(considerarDiligenciaProposta)
			sqlJoin += " AND EXISTS (SELECT 1 FROM ppg_minter_dinter.diligencia_pci dil WHERE dil.ID_PROPOSTA_MINTER_DINTER = proposta.id_proposta_minter_dinter) ";
		
		String projCount = new String(" select count ( distinct proposta.id_proposta_minter_dinter ) ");
		
		Query q = getEntityManager().createNativeQuery(sqlProj + sqlJoin);
		Query qCount = getEntityManager().createNativeQuery(projCount + sqlJoin);
		
		q.setParameter("idNaoPreenchida", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
		q.setParameter("naoPreenchida", "Não Preenchida");
		
		q.setParameter("ativo", Boolean.TRUE);
		qCount.setParameter("ativo", Boolean.TRUE);
		
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if(considerarPeriodo){
			q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
			qCount.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		}
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) ){
			q.setParameter("nomePrograma","%"+nomePrograma.toUpperCase()+"%");
			qCount.setParameter("nomePrograma", nomePrograma);
		}else if(idPrograma != null && idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
			qCount.setParameter("idPrograma", idPrograma);
		}
		
		if(whereModalidade){
			q.setParameter("modalidade", idModalidade);
			qCount.setParameter("modalidade", idModalidade);
		}
			
		
		if(whereTipo){
			q.setParameter("idTipo", idTipo);
			qCount.setParameter("idTipo", idTipo);
		}
		
		if(wherePeriodo){
			q.setParameter("idPeriodo", idPeriodo);
			qCount.setParameter("idPeriodo", idPeriodo);
		}
		
		if(whereEtapa){
			q.setParameter("idEtapa", idEtapa);
			qCount.setParameter("idEtapa", idEtapa);
		}
		
		if (whereNumProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
			
			qCount.setParameter("numeroProposta", numProposta);
			qCount.setParameter("anoProposta", anoProposta);
		}
		
		if (whereAreaAvaliacao){
			q.setParameter("area", areaAvaliacao);
			qCount.setParameter("area", areaAvaliacao);
		}
		
		if (whereConsultor){
			q.setParameter("idRelacionamento", idRelConsultor);
			qCount.setParameter("idRelacionamento", idRelConsultor);
		}
		
		if(ValidatorUtil.isNotEmpty(idIesReceptora)) {
			q.setParameter("idIesReceptora", idIesReceptora);
			qCount.setParameter("idIesReceptora", idIesReceptora);
		}
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasProposta = new ArrayList<AbstractFichaAvaliacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			FichaAvaliacaoMinterDinter fichaProposta = new FichaAvaliacaoMinterDinter();
			fichaProposta.getTipoAvaliacao();
			fichaProposta.setFicha(new FichaAvaliacao());
			
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.setIesPromotora(new InstituicaoEnsino());
			proposta.setIesReceptora(new InstituicaoEnsino());
			proposta.setPrograma(new Programa());
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			
			fichaProposta.getFicha().setId(((BigDecimal)obj[j++]).longValue());
			
			proposta.setId(((BigDecimal)obj[j++]).longValue());
			proposta.setTipo(new TipoMinterDinter());
			proposta.getTipo().setDenominacao((String)obj[j++]);
			proposta.setNumeroProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[j++]).longValue());
			proposta.setSituacao(new PropostaSituacaoMinterDinter());
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getSituacao().getTipo().setNome((String)obj[j++]);
			proposta.getIesPromotora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesPromotora().setNmPessoa((String)obj[j++]);
			proposta.getIesReceptora().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[j++]);
			proposta.getIesReceptora().setNmPessoa((String)obj[j++]);
			proposta.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getPrograma().setNome((String)obj[j++]);
			proposta.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
			proposta.getAreaAvaliacao().setNome((String)obj[j++]);
			proposta.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[j++])));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[j++]));
			
			fichaProposta.setProposta(proposta);
			
			fichaProposta.setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[j++]).longValue()));
			
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().setDataDisponivel((Date)obj[j++]);
			fichaProposta.getPreenchimentoFicha().setSelecionado(fichaProposta.getPreenchimentoFicha().getDataDisponivel() != null);
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[j++]).intValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[j++]);
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			
			if(!fichasProposta.contains(fichaProposta))
				fichasProposta.add(fichaProposta);
		}
		
		return fichasProposta;
	}
}