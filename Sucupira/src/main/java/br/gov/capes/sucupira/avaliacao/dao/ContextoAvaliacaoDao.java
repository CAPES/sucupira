package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Dao que centraliza as consultas do Contexto de Avaliação
 * 
 * @author Taeko Elias
 *
 */
public class ContextoAvaliacaoDao extends GenericDao implements IContextoAvaliacaoDao{
	
	/**
	 * Método responsável em verificar se já existe uma clientela cadastrada
	 * 
	 * @param idContexto
	 * @param idEtapa
	 * @param idTipoEtapa
	 * @param idArea
	 * @param idModalidade
	 * @return
	 */
	public boolean existeClientela(long idContexto, long idEtapa, long idTipoEtapa, long idArea, Long idModalidade){
		try {
			String hql = "SELECT COUNT(contexto.id) " +
					"FROM ContextoAvaliacao contexto " +
					"WHERE 1=1 ";
			
			if(idTipoEtapa != TipoEtapa.HOMOLOGACAO_RECONSIDERACAO)
				hql+="AND contexto.dataFinal <= :hoje ";
			
			if (ValidatorUtil.isNotEmpty(idEtapa))
				hql += "AND contexto.etapaAvaliacao.id = :idEtapa ";
			
			
			if (ValidatorUtil.isNotEmpty(idTipoEtapa))
				if(idTipoEtapa != TipoEtapa.HOMOLOGACAO_RECONSIDERACAO) {
				hql += "AND contexto.etapaAvaliacao.tipoAvaliacao.id = :idTipoEtapa ";
				}else {
				hql += "AND contexto.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa ";
				}
			
			if (ValidatorUtil.isNotEmpty(idArea))
				hql += "AND contexto.areaAvaliacao.id = :idArea ";
			
			if (ValidatorUtil.isNotEmpty(idModalidade))
				hql += "AND contexto.modalidade.id = :idModalidade ";
			
			if(idContexto > 0)
				hql += "AND contexto.id != :idContexto ";
			
			Query q = getEntityManager().createQuery(hql);
			
			
			if(idTipoEtapa != TipoEtapa.HOMOLOGACAO_RECONSIDERACAO) {
				q.setParameter("hoje", new Date(), TemporalType.DATE);
			}
			q.setParameter("idEtapa", idEtapa);
			q.setParameter("idTipoEtapa", idTipoEtapa);
			q.setParameter("idArea", idArea);
			
			if (ValidatorUtil.isNotEmpty(idModalidade))
				q.setParameter("idModalidade", idModalidade);
			
			if(idContexto > 0)
				q.setParameter("idContexto", idContexto);
			
			Long clientelas = (Long)q.getSingleResult();
			
			return clientelas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável em recuperar os {@link ContextoAvaliacao}
	 * 
	 * @param idContexto
	 * @param idEtapa
	 * @param idArea
	 * @param idModalidade
	 * @param dataInicio
	 * @param dataFinal
	 * @param idTipoEtapa
	 * @param paginacao
	 * @return
	 */
	public List<ContextoAvaliacao> findGeral(Long idContexto, Long idPeriodo, Long idEtapa, Long idFase, 
			Long idArea, Long idModalidade, Date dataInicio, Date dataFinal, Long idTipoEtapa,Long tipoAvaliacao, PaginacaoListagem paginacao){
		
		String projecao = "SELECT con.ID_CONTEXTO_AVALIACAO," +
				"		        con.DH_INICIO_CONTEXTO," +
				"		        con.DH_FIM_CONTEXTO," +
				"		        etapa.ID_ETAPA_AVALIACAO," +
				"		        etapa.NM_ETAPA_AVALIACAO," +
				"				etapa.ID_TP_ETAPA, " +
				"		        periodo.ID_PERIODO_AVALIACAO," +
				"		        periodo.NM_PERIODO_AVALIACAO," +
				"		        area.ID_AREA_AVALIACAO," +
				"		        area.NM_AREA_AVALIACAO," +
				"		        modalidade.ID_PROGRAMA_MODALIDADE," +
				"		        modalidade.NM_PROGRAMA_MODALIDADE ";
		
		String selecao = " FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO con " +
				"			JOIN CORPORATIVO.AREA_AVALIACAO area ON con.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
				"			LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = con.ID_PROGRAMA_MODALIDADE " +
				"		  WHERE 1 = 1";
		
		if (ValidatorUtil.isNotEmpty(idContexto))
			selecao += " AND con.ID_CONTEXTO_AVALIACAO = :contexto ";
		
		if (ValidatorUtil.isNotEmpty(idArea))
			selecao += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (ValidatorUtil.isNotEmpty(idModalidade))
			if (idModalidade > 0)
				selecao += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modal ";
			else
				selecao += " AND modalidade.ID_PROGRAMA_MODALIDADE IS NULL ";
		
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			selecao += " AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		if (ValidatorUtil.isNotEmpty(idEtapa))
			selecao += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		if (ValidatorUtil.isNotEmpty(idFase))
			selecao += " AND etapa.ID_SUBTP_ETAPA = :fase ";
		
		if (ValidatorUtil.isNotEmpty(idTipoEtapa))
			selecao += " AND etapa.ID_TP_ETAPA = :tpEtapa ";
		
		if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFinal))
			selecao += " AND ((trunc(con.DH_INICIO_CONTEXTO) BETWEEN trunc(:dataInicio) AND trunc(:dataFim)) "
					+ "AND (trunc(con.DH_FIM_CONTEXTO) BETWEEN trunc(:dataInicio) AND trunc(:dataFim))) ";
		else if( ! ValidatorUtil.isEmpty(dataInicio))
			selecao += " AND (trunc(con.DH_INICIO_CONTEXTO) >= trunc(:dataInicio)) ";
		else if( ! ValidatorUtil.isEmpty(dataFinal))
			selecao += " AND (trunc(con.DH_FIM_CONTEXTO) <= trunc(:dataFim))";
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacao))
			selecao += " AND etapa.ID_TP_AVALIACAO = :tpAvaliacao";
			
		String order = " ORDER BY area.NM_AREA_AVALIACAO ASC, con.DH_INICIO_CONTEXTO ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + selecao + order);
		
		if (ValidatorUtil.isNotEmpty(idContexto))
			q.setParameter("contexto", idContexto);
		
		if (ValidatorUtil.isNotEmpty(idArea))
			q.setParameter("area", idArea);
		
		if (ValidatorUtil.isNotEmpty(idModalidade))
			if (idModalidade > 0)
				q.setParameter("modal", idModalidade);
		
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("periodo", idPeriodo);
		
		if (ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("etapa", idEtapa);
		
		if (ValidatorUtil.isNotEmpty(idFase))
			q.setParameter("fase", idFase);
		
		if (ValidatorUtil.isNotEmpty(idTipoEtapa))
			q.setParameter("tpEtapa", idTipoEtapa);
		
		if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFinal)){
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFinal);
		} else if( ! ValidatorUtil.isEmpty(dataInicio))
			q.setParameter("dataInicio", dataInicio);
		else if( ! ValidatorUtil.isEmpty(dataFinal))
			q.setParameter("dataFim", dataFinal);
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacao))
			q.setParameter("tpAvaliacao", tipoAvaliacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(con.ID_CONTEXTO_AVALIACAO) " + selecao);

			if (ValidatorUtil.isNotEmpty(idContexto))
				count.setParameter("contexto", idContexto);
			
			if (ValidatorUtil.isNotEmpty(idArea))
				count.setParameter("area", idArea);
			
			if (ValidatorUtil.isNotEmpty(idModalidade))
				if (idModalidade > 0)
					count.setParameter("modal", idModalidade);
			
			if (ValidatorUtil.isNotEmpty(idPeriodo))
				count.setParameter("periodo", idPeriodo);
			
			if (ValidatorUtil.isNotEmpty(idEtapa))
				count.setParameter("etapa", idEtapa);
			
			if (ValidatorUtil.isNotEmpty(idFase))
				count.setParameter("fase", idFase);
			
			if (ValidatorUtil.isNotEmpty(idTipoEtapa))
				count.setParameter("tpEtapa", idTipoEtapa);
			
			if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFinal)){
				count.setParameter("dataInicio", dataInicio);
				count.setParameter("dataFim", dataFinal);
			} else if( ! ValidatorUtil.isEmpty(dataInicio))
				count.setParameter("dataInicio", dataInicio);
			else if( ! ValidatorUtil.isEmpty(dataFinal))
				count.setParameter("dataFim", dataFinal);
			
			if (ValidatorUtil.isNotEmpty(tipoAvaliacao))
				count.setParameter("tpAvaliacao", tipoAvaliacao);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ContextoAvaliacao> resultados = new ArrayList<ContextoAvaliacao>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoAvaliacao con = new ContextoAvaliacao();
			
			con.setAreaAvaliacao(new AreaAvaliacao());
			con.setEtapaAvaliacao(new EtapaAvaliacao());
			con.getEtapaAvaliacao().setPeriodoAvaliacao(new PeriodoAvaliacao());
			con.getEtapaAvaliacao().setTipoEtapa(new TipoEtapa());
			
			con.setId(((BigDecimal) obj[i++]).longValue());
			con.setDataInicial((Date) obj[i++]);
			con.setDataFinal((Date) obj[i++]);
			con.getEtapaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			con.getEtapaAvaliacao().setNmEtapaAvaliacao((String) obj[i++]);
			con.getEtapaAvaliacao().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			con.setPeriodoAvaliacao(new PeriodoAvaliacao());
			con.getPeriodoAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			con.getPeriodoAvaliacao().setNmPeriodoAvaliacao((String) obj[i++]);
			con.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			con.getAreaAvaliacao().setNome((String) obj[i++]);
			
			Object idMod = obj[i++];
			
			if (idMod != null){
				con.setModalidade(new ProgramaModalidade());
				con.getModalidade().setId(((BigDecimal) idMod).longValue());
				con.getModalidade().setNome((String) obj[i++]);
			}
			
			if (!resultados.contains(con))
				resultados.add(con);
		}
		
		return resultados;
	}
	
	/**
	 * Responsável em recuperar o {@link ContextoAvaliacao} pela situação das propostas
	 * 
	 * @param situacoes
	 * @return
	 */
	public List<ContextoAvaliacao> findContextoBySituacaoPropostasAssociadas (List<Long> situacoes){
		
		String sql = "SELECT con "
				   + "FROM EntidadeAvaliativaProposta ent "
				   	+ "JOIN ent.contextoAvaliacao con "
				   	+ "JOIN ent.propostaPrograma pp "
				   	+ "JOIN pp.situacao situacao "
					+ "JOIN pp.modalidade modalidade "
					+ "JOIN situacao.tipo tipo " 
				   + "WHERE tipo.id IN (:situacoes)";
		
		Query q = getEntityManager().createQuery(sql);
		
		q.setParameter("situacoes", situacoes);
		
		List<ContextoAvaliacao> resultados = q.getResultList();
		
		return resultados;
	}
	
	/**
	 * Recupera o {@link ContextoAvaliacao} de acordo com a proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public ContextoAvaliacao findByProposta (Long idProposta){
		String hql = "SELECT entidadeAva.contextoAvaliacao " +
				   "FROM EntidadeAvaliativaProposta entidadeAva " +
				   "WHERE entidadeAva.propostaPrograma.id = :idProposta " +
				   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa "
				   +" order by entidadeAva.contextoAvaliacao.id desc";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		q.setParameter("idTipoEtapa", TipoEtapa.AVALIACAO);
		
		@SuppressWarnings("unchecked")
		List<ContextoAvaliacao> contextos = q.getResultList();
		
		if(contextos != null && !contextos.isEmpty())
			return contextos.get(0);
		
		return null;
	}
	
	/**
	 * Responsável em recuperar o {@link ContextoAvaliacao} de acordo com a 
	 * {@link PropostaMinterDinter}
	 * 
	 * @param idProposta
	 * @return
	 */
	public ContextoAvaliacao findByPropostaMinterDinter(Long idProposta){
		String hql = "SELECT entidadeAva.contextoAvaliacao " +
				   "FROM EntidadeAvaliativaMinterDinter entidadeAva " +
				   "WHERE entidadeAva.contextoAvaliacao.dataFinal >= :hoje "
				   + " and entidadeAva.proposta.id = :idProposta " +
				   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa order by entidadeAva.contextoAvaliacao.id desc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		q.setParameter("hoje", new Date());
		q.setParameter("idTipoEtapa", TipoEtapa.AVALIACAO);
		
		@SuppressWarnings("unchecked")
		List<ContextoAvaliacao> lista = q.getResultList();
		
		if(lista != null && lista.size() > 0)
		 return lista.get(0);
		
		return null;
	}
	
	public ContextoAvaliacao findHomologacaoReconsideracaoByPropostaMinterDinter(Long idProposta){
		String hql = "SELECT entidadeAva.contextoAvaliacao " +
				   "FROM EntidadeAvaliativaMinterDinter entidadeAva " +
				   "WHERE entidadeAva.contextoAvaliacao.dataFinal >= :hoje "
				   + " and entidadeAva.proposta.id = :idProposta " +
				   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa order by entidadeAva.contextoAvaliacao.id desc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		q.setParameter("hoje", new Date());
		q.setParameter("idTipoEtapa", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
		
		@SuppressWarnings("unchecked")
		List<ContextoAvaliacao> lista = q.getResultList();
		
		if(lista != null && lista.size() > 0)
		 return lista.get(0);
		
		return null;
	}
	
	/**
	 * Responsável por recuperar as clientelas de avaliação de Minter/Dinter
	 * 
	 * @param idContexto
	 * @param idEtapa
	 * @param dataInicio
	 * @param dataFinal
	 * @param idTipoEtapa
	 * @param paginacao
	 * @return
	 */
	public List<ContextoAvaliacao> findGeralMinterDinter(Long idContexto, Long idEtapa, Long idArea, Date dataInicio, Date dataFinal, Long idTipoEtapa, PaginacaoListagem paginacao){
		boolean whereContexto = (idContexto != null && idContexto > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereTipoEtapa = (idTipoEtapa != null && idTipoEtapa > 0 ? true : false);
		boolean wherePeriodo = (dataInicio != null && dataFinal != null ? true : false);
		
		String select = "SELECT DISTINCT contexto ";
		
		String from = "FROM EntidadeAvaliativaMinterDinter entidade " +
				"JOIN entidade.contextoAvaliacao contexto " +
				"JOIN contexto.etapaAvaliacao etapa " +
				"JOIN entidade.proposta proposta " +
				"JOIN proposta.situacao situacao " +
				"JOIN situacao.tipo tipo " +
				"WHERE 1 = 1 ";
		
		if(whereContexto)
			from += "AND contexto.id = :idContexto ";
		
		if(whereEtapa)
			from += "AND etapa.id = :idEtapa ";
		
		if(whereArea)
			from += "AND proposta.programa.areaConhecimento.areaAvaliacao.id = :idArea ";
		
		if(whereTipoEtapa)
			from += "AND etapa.tipoEtapa.id = :idTipoEtapa ";
		
		if(wherePeriodo)
			from += "AND ( (contexto.dataInicial BETWEEN :dataInicio AND :dataFim) AND (contexto.dataFinal BETWEEN :dataInicio AND :dataFim) )";
		else if(!ValidatorUtil.isEmpty(dataInicio))
			from += "AND (contexto.dataInicial >= :dataInicio) ";
		else if(!ValidatorUtil.isEmpty(dataFinal))
			from += "AND (contexto.dataFinal <= :dataFim) ";
		
		Query q = getEntityManager().createQuery(select + from);
		
		if(whereContexto)
			q.setParameter("idContexto", idContexto);
		
		if(whereEtapa)
			q.setParameter("idEtapa", idEtapa);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(whereTipoEtapa)
			q.setParameter("idTipoEtapa", idTipoEtapa);
		
		if(wherePeriodo){
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFinal);
		}else if(!ValidatorUtil.isEmpty(dataInicio))
			q.setParameter("dataInicio", dataInicio);
		else if(!ValidatorUtil.isEmpty(dataFinal))
			q.setParameter("dataFim", dataFinal);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT contexto.id) " + from);

			if(whereContexto)
				count.setParameter("idContexto", idContexto);
			
			if(whereEtapa)
				count.setParameter("idEtapa", idEtapa);
			
			if(whereArea)
				count.setParameter("idArea", idArea);
			
			if(whereTipoEtapa)
				count.setParameter("idTipoEtapa", idTipoEtapa);
			
			if(wherePeriodo){
				count.setParameter("dataInicio", dataInicio);
				count.setParameter("dataFim", dataFinal);
			}else if(!ValidatorUtil.isEmpty(dataInicio))
				count.setParameter("dataInicio", dataInicio);
			else if(!ValidatorUtil.isEmpty(dataFinal))
				count.setParameter("dataFim", dataFinal);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<ContextoAvaliacao> contextos = q.getResultList();
		
		return contextos;
	}
	
	/**
	 * Método responsável em recuperar o número de solicitações de proposta de Triagem
	 * 
	 * @param idsArea
	 * @param idSituacao
	 * @param idEventoSAE
	 * @return
	 */
	public long qtdSolicitacoesPropostaTriagem(List<Long> idsArea, long idSituacao, List<Long> idEventoSAE){
		
		String hql = "SELECT COUNT(DISTINCT PROP.ID_PROP_PROGRAMA) "
				+ " FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ENT "
				+ " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO "
				+ " JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = CON.ID_AREA_AVALIACAO "
				+ " JOIN PPG_PCN.PROP_PROGRAMA PROP ON PROP.ID_PROP_PROGRAMA = ENT.ID_PROP_PROGRAMA "
				+ " JOIN PPG_PCN.PROP_SITUACAO SIT ON SIT.ID_PROP_SITUACAO = PROP.ID_PROP_SITUACAO "
				+ " JOIN PPG_PCN.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO "
				+ " JOIN ppg_pcn.prop_programa_ies propostaIes ON prop.id_prop_programa = propostaIes.id_prop_programa AND propostaIes.IN_IES_PRINCIPAL = :principal "
				+ " WHERE (:data BETWEEN CON.DH_INICIO_CONTEXTO AND CON.DH_FIM_CONTEXTO) "
				+ " AND SIT.ID_PROP_TP_SITUACAO = :idSituacao "
				+ " AND "+ SQLUtil.gerarStringIn("CON.ID_AREA_AVALIACAO", idsArea);
		
		if (ValidatorUtil.isNotEmpty(idEventoSAE))
			hql += " AND "+ SQLUtil.gerarStringIn("CON.ID_EVENTO_SAE", idEventoSAE);
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idSituacao", idSituacao);
		q.setParameter("data", new Date(), TemporalType.TIMESTAMP);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Recupera a última data da clientela do ctc de propostas de novos cursos
	 * 
	 * @param idProposta
	 * @return
	 */
	public Date findDataByProposta(long idProposta){
		try {
			String hql = "SELECT entidadeAva.contextoAvaliacao.dataFinal " +
					   "FROM EntidadeAvaliativaProposta entidadeAva " +
					   "WHERE entidadeAva.propostaPrograma.id = :idProposta " +
					   "AND entidadeAva.ativo = :ativo " +
					   "AND entidadeAva.contextoAvaliacao.dataFinal >= :hoje " +
					   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa " +
					   "ORDER BY entidadeAva.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idProposta", idProposta);
			q.setParameter("ativo", Boolean.TRUE);
			q.setParameter("hoje", new Date());
			q.setParameter("idTipoEtapa", TipoEtapa.HOMOLOGACAO_CTC);
			
			@SuppressWarnings("unchecked")
			List<Date> lista = (List<Date>)q.getResultList();
			
			return lista.get(0);
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Retorna a lista de {@link AreaAvaliacao} para uma determinada clientela
	 * 
	 * @param idsEventoSAE
	 * @param idTipoEtapa
	 * @return
	 */
	public List<AreaAvaliacao> findAreasContextoEvento( List<Long> idsEventoSAE, long idTipoEtapa){
		String hql = "SELECT distinct contexto.areaAvaliacao " +
				"FROM ContextoAvaliacao contexto " +
				"WHERE contexto.dataFinal > :hoje ";
		
		if (ValidatorUtil.isNotEmpty(idTipoEtapa))
			hql += "AND contexto.etapaAvaliacao.tipoAvaliacao.id = :idTipoEtapa ";
		
		if (ValidatorUtil.isNotEmpty(idsEventoSAE))
			hql += "AND "+SQLUtil.gerarStringIn("contexto.idEventoSAE",idsEventoSAE);
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		
		return q.getResultList();
	}
	
	/**
	 * Recupera a última data da clientela do ctc de propostas de novos cursos
	 * 
	 * @param idProposta
	 * @return
	 */
	public ContextoAvaliacao findUltimaClientelaHomologacaoAtivaByPropostafase(long idProposta,long fase){
		try {
			String hql = "SELECT entidadeAva.contextoAvaliacao " +
					   "FROM EntidadeAvaliativaProposta entidadeAva " +
					   "WHERE entidadeAva.propostaPrograma.id = :idProposta " +
					   "AND entidadeAva.ativo = :ativo " +
					   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa " +
					   "AND entidadeAva.contextoAvaliacao.etapaAvaliacao.subtipoEtapa.id = :fase " +
					   "ORDER BY entidadeAva.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idProposta", idProposta);
			q.setParameter("ativo", Boolean.TRUE);
			q.setParameter("idTipoEtapa", TipoEtapa.HOMOLOGACAO_CTC);
			q.setParameter("fase", fase);
			
			@SuppressWarnings("unchecked")
			List<ContextoAvaliacao> lista = (List<ContextoAvaliacao>)q.getResultList();
			if (lista.size()>0) {
				return lista.get(0);
			}else {
				return null;
			}
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera a última clientela do ctc do programa
	 * 
	 * @param idProposta
	 * @return
	 */
	public ContextoAvaliacao findUltimaClientelaHomologacaoAtivaByProgramaPeriodo(long programa, long periodo, long fase){
		String sql = " SELECT clientela.ID_CONTEXTO_AVALIACAO, clientela.DH_INICIO_CONTEXTO, clientela.DH_FIM_CONTEXTO " +
					 " FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela " +
					 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO " +
					 " WHERE entidade.ID_PROGRAMA = :programa " +
					 "	AND entidade.IN_ATIVO = :ativo " +
					 "	AND etapa.ID_TP_ETAPA = :homologacao " +
					 "	AND etapa.ID_PERIODO_AVALIACAO = :periodo " +
					 "	AND etapa.ID_SUBTP_ETAPA = :fase ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("programa", programa);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("homologacao", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("periodo", periodo);
		q.setParameter("fase", fase);
		
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			ContextoAvaliacao clientela = new ContextoAvaliacao(parseLong(obj[0]));
			clientela.setDataInicial(parseDate(obj[1]));
			clientela.setDataFinal(parseDate(obj[2]));
			
			return clientela;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public boolean isExisteClientelaAtivaPorAreaPeriodo(long idAreaAvaliacao, long idPeriodo) {
		
		String sql = " SELECT count(1) " +
				"FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO con   " + 
				"JOIN CORPORATIVO.AREA_AVALIACAO area ON con.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO   " + 
				"JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO   " + 
				"JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO   " + 
				"WHERE area.ID_AREA_AVALIACAO = :idAreaAvaliacao " + 
				"AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo " + 
				"AND etapa.ID_SUBTP_ETAPA = :fase " + 
				"AND ( trunc(con.DH_INICIO_CONTEXTO) <= SYSDATE " + 
				"        AND trunc(con.DH_FIM_CONTEXTO) >= SYSDATE )";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("fase", SubtipoEtapa.ANALISE);
		
		Long obj = parseLong(q.getSingleResult());
		
		return obj > 0;
		
	}
}