package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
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
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.FiltroFichaAvaliacaoProgramaDTO;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class FichaAvaliacaoProgramaDao extends GenericDao {

	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} pelo preenchimento
	 * de ficha
	 * 
	 * @param abstractFicha
	 * @return
	 */
	public long findIdByPreenchimento(AbstractFichaAvaliacao abstractFicha){
		try{
			String hql = "SELECT COALESCE(fichaPrograma.id, 0) " +
					"FROM FichaAvaliacaoPrograma fichaPrograma " +
					"	JOIN fichaPrograma.preenchimentoFicha preenchimento " +
					"WHERE fichaPrograma.programa.id = :idPrograma " +
					"	AND preenchimento.fichaAvaliacao.id = :idFicha " +
					"	AND preenchimento.fichaAreaAvaliacao.id = :idFichaArea";
			
			if(abstractFicha.getId() > 0)
				hql += " and fichaPrograma.preenchimentoFicha.id = :idFichaPreenchida ";
			
			Query q = getEntityManager().createQuery(hql);
			
			if(abstractFicha.getId() > 0)
				q.setParameter("idFichaPreenchida", abstractFicha.getPreenchimentoFicha().getId());
			
			q.setParameter("idPrograma", ((FichaAvaliacaoPrograma)abstractFicha).getPrograma().getId());
			q.setParameter("idFicha", abstractFicha.getFicha().getId());
			q.setParameter("idFichaArea", abstractFicha.getFichaArea().getId());
			
			Long idFichaPrograma = (Long)q.getSingleResult();
			
			return idFichaPrograma;
		}catch (NoResultException e){
			return 0;
		}
	}
	
	public long qntPendenteAnalise(long idRelConsultor){
		
		String sql = " SELECT COUNT(avaliacao.ID_AVALIACAO_PROGRAMA) " +
					 " FROM ppg_avaliacao.ficha_area_avaliacao fichaArea " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " +
					 "	JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao " +
					 "	JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFicha ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFicha.id_sit_ficha_area_avaliacao" +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
					 "	JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao " +
					 "	JOIN ppg_avaliacao.contexto_avaliacao clientela ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " +
					 "		AND CLIENTELA.ID_AREA_AVALIACAO = areaAvalicao.id_area_avaliacao " +
					 "	JOIN ppg_avaliacao.entidade_avaliativa_programa entidade ON clientela.id_contexto_avaliacao = entidade.id_contexto_avaliacao " +
					 "	JOIN ppg_gestao.programa_ppg programa ON entidade.id_programa = programa.id_programa " +
					 "		AND programa.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "		AND areaA.ID_AREA_AVALIACAO = clientela.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
					 " WHERE ficha.in_ativo = :ativo " +
					 "	AND situacaoFicha.tp_sit_ficha_area_avaliacao = :chancelada " +
					 "	AND tipoAva.id_tp_avaliacao = :avaliacaoProgramas " +
					 " 	AND (:hoje BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) " +
				     " 	AND entidade.IN_ATIVO = :ativo " +
				     "	AND situacaoAval.ID_TP_SITUACAO_AVAL_PROG = :pendenteAnalise " +
				     "  AND EXISTS(SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultor " +
					 "			WHERE consultor.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					 "				AND consultor.ID_RELACIONAMENTO = :consultor) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("pendenteAnalise", TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		q.setParameter("consultor", idRelConsultor);
		
		return parseLong(q.getSingleResult());
	}
	
	public long qntFichaProgramaHomologar(List<AreaAvaliacao> areasAvaliacao) {
	    String sql = " SELECT COUNT (ficha.id_ficha_avaliacao) "
	    		+ " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma "
	    		+ " JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON "
	    		+ "	fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida "
	    		+ " JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON "
	    		+ "	preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida "
	    		+ " JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON "
	    		+ "	situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid "
	    		+ " JOIN ppg_avaliacao.ficha_avaliacao ficha ON "
	    		+ "	ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao "
	    		+ " JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON "
	    		+ "	fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO "
	    		+ " JOIN ppg_avaliacao.etapa_avaliacao etapa ON "
	    		+ "	ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao "
	    		+ " JOIN ppg_avaliacao.periodo_avaliacao periodo ON "
	    		+ "	etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao "
	    		+ "	AND periodo.id_tp_avaliacao = 1 "
	    		+ " JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON "
	    		+ "	avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA "
	    		+ "	AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO "
	    		+ " JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON "
	    		+ "	situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA "
	    		+ " JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON "
	    		+ "	tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG "
	    		+ " JOIN ppg_gestao.programa_ppg programa ON "
	    		+ "	fichaPrograma.id_programa = programa.id_programa "
	    		+ " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON "
	    		+ "	programaIes.ID_PROGRAMA = programa.ID_PROGRAMA "
	    		+ " JOIN corporativo.instituicao_ensino ies ON "
	    		+ "	programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino "
	    		+ " JOIN corporativo.pessoa pessoaIes ON "
	    		+ "	ies.id_instituicao_ensino = pessoaIes.id_pessoa "
	    		+ " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON "
	    		+ "	modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE "
	    		+ " JOIN corporativo.area_conhecimento areaC ON "
	    		+ "	programa.id_area_conhecimento_atual = areaC.id_area_conhecimento "
	    		+ " JOIN CORPORATIVO.AREA_AVALIACAO areaA ON "
	    		+ "	areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO "
	    		+ " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON "
	    		+ "	clientela.ID_ETAPA_AVALIACAO = etapa.ID_ETAPA_AVALIACAO "
	    		+ "	AND clientela.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO "
	    		+ "	AND (clientela.ID_PROGRAMA_MODALIDADE IS NULL "
	    		+ "		OR clientela.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE) "
	    		+ " JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON "
	    		+ "	entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO "
	    		+ "	AND entidade.ID_PROGRAMA = programa.ID_PROGRAMA "
	    		+ " LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON "
	    		+ "	reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA "
	    		+ " WHERE "
	    		+ "	programaIes.IN_IES_PRINCIPAL = :principal "
	    		+ "	AND "+SQLUtil.gerarStringIn("areaA.id_area_avaliacao", areasAvaliacao)
	    		+ "	AND situacaoAval.ID_TP_SITUACAO_AVAL_PROG IN (:avaliacaoProgramas) "
	    		+ "	AND tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid IN (:tipoSituacaoFichaPreench)   ";

	    Query q = getEntityManager().createNativeQuery(sql);
	    q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("tipoSituacaoFichaPreench", TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
	    Object result = q.getSingleResult();
	    return result != null ? Long.parseLong(result.toString()) : 0L;
	}
	
	public long findQtdGeral(List<Long> idsAreaConsulta,  Long tipoAvaliacao) {
		String sql = "SELECT COUNT(ficha.id_ficha_avaliacao) "; 
		sql += montarFromConsultaGeral();
		
		if (ValidatorUtil.isNotEmpty(idsAreaConsulta))
			sql += " AND "+ SQLUtil.gerarStringIn("areaA.id_area_avaliacao", idsAreaConsulta);
		 
		sql += "AND tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid = :tipoSituacaoFichaPreenchida ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", tipoAvaliacao.longValue());
		q.setParameter("tipoSituacaoFichaPreenchida", TipoSituacaoFichaPreenchida.EM_USO);
				
		return parseLong(q.getSingleResult());
	}
	
	public List<AbstractFichaAvaliacao> findGeral(List<Long> idIes, String nomePrograma, Long idModalidade, Long idPeriodo, Long idPrograma, Long idRelConsultor, Long idEtapa, 
			List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, Long areaAvaliacao, boolean trazerNaoPreenchidas, boolean considerarPeriodoClientela, 
			boolean publicacao, boolean proReitor, PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoAvaliacao = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idRelConsultor);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		
		String projecao = "SELECT ficha.id_ficha_avaliacao, ficha.NM_FICHA_AVALIACAO, " +
						  "		  programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG," +
						  "		  ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa," +
						  "		  areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO," +
						  "		  areaA.id_area_avaliacao, areaA.nm_area_avaliacao, " +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
						  "		  avaliacao.ID_AVALIACAO_PROGRAMA, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
						  "		  tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, " +
						  "		preenchimento.id_ficha_avaliacao_preenchida, " +
						  "		situacaoPreenchimento.id_situacao_ficha_preenchida, " +
						  "		tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +
						  "		tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
						  "		situacaoPreenchimento.id_relacionamento, " +
						  "		fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA ";
		
		String sql = montarFromConsultaGeral();
		
		if(whereIes)
			sql += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		else if(idPrograma != null && idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			sql += " AND areaA.id_area_avaliacao = :area ";

		if(wherePeriodo)
			sql += " AND periodo.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if(publicacao)
			sql += " AND EXISTS(SELECT 1 FROM ppg_avaliacao.ficha_avaliacao_preenchida f "
					+ "			WHERE f.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida "
					+ "				AND f.DT_DISPONIVEL IS NULL)";
		
		if(whereSituacaoAvaliacao)
			sql +=  " AND " + SQLUtil.gerarStringIn("situacaoAval.ID_TP_SITUACAO_AVAL_PROG", idsSituacaoAvaliacao) ;
		
		if (whereConsultor)
			sql += " AND EXISTS(SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultor " +
					"			WHERE consultor.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					"				AND consultor.ID_RELACIONAMENTO = :idRelacionamento) ";
		
		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sql += " AND (" + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento)+
					" OR tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid is null)";
			else
				sql += " AND " + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento);
		}
		
		if (considerarPeriodoClientela)
			sql += " AND (:hoje BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) " +
				   " AND entidade.IN_ATIVO = :ativo ";
		
		if (proReitor)
			sql += " AND (preenchimento.DT_DISPONIVEL IS NOT NULL AND preenchimento.DT_DISPONIVEL <= :hoje) ";
		
		String orderby = " ORDER BY programa.cd_programa_ppg ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + orderby);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		else if(idPrograma != null && idPrograma > 0)
			q.setParameter("idPrograma",idPrograma);
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if(whereAreaAvaliacao)
			q.setParameter("area",areaAvaliacao);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);

		if (whereConsultor)
			q.setParameter("idRelacionamento",idRelConsultor);
		
		if (considerarPeriodoClientela){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}
		
		if (proReitor)
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+projecao+sql+")");
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			
			if(wherePrograma && (idPrograma == null || idPrograma == 0) )
				qCount.setParameter("nomePrograma",nomePrograma);
			else if(idPrograma != null && idPrograma > 0)
				qCount.setParameter("idPrograma",idPrograma);
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);
			
			if(whereAreaAvaliacao)
				qCount.setParameter("area",areaAvaliacao);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);

			if (whereConsultor)
				qCount.setParameter("idRelacionamento",idRelConsultor);
			
			if (considerarPeriodoClientela){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if (proReitor)
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setFicha(new FichaAvaliacao());
			ficha.getFicha().setId(parseLong(obj[i++]));
			ficha.getFicha().setNome(parseString(obj[i++]));
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			ficha.getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			ficha.getAvaliacaoPrograma().getSituacao().setId(parseLong(obj[i++]));
			ficha.getAvaliacaoPrograma().getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			ficha.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).intValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			ficha.setId(parseLong(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}

	public List<AbstractFichaAvaliacao> findGeralReconsideradas(List<Long> idIes, String nomePrograma, Long idModalidade, Long idPeriodo, Long idPrograma, Long idRelConsultor, Long idEtapa,
												  List<Long> idsSituacaoPreenchimento, List<Long> idsSituacaoAvaliacao, Long areaAvaliacao, boolean trazerNaoPreenchidas, boolean considerarPeriodoClientela,
												  boolean publicacao, boolean proReitor, PaginacaoListagem paginacao){

		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereSituacaoAvaliacao = (ValidatorUtil.isNotEmpty(idsSituacaoAvaliacao) ? true : false);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idRelConsultor);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);

		String projecao = "SELECT ficha.id_ficha_avaliacao, ficha.NM_FICHA_AVALIACAO, " +
				"		  programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG," +
				"		  ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa," +
				"		  areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO," +
				"		  areaA.id_area_avaliacao, areaA.nm_area_avaliacao, " +
				"		  modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
				"		  avaliacao.ID_AVALIACAO_PROGRAMA, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
				"		  tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, " +
				"		preenchimento.id_ficha_avaliacao_preenchida, " +
				"		situacaoPreenchimento.id_situacao_ficha_preenchida, " +
				"		tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +
				"		tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
				"		situacaoPreenchimento.id_relacionamento, " +
				"		fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA ";

		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
				"	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				"	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " +
				"	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " +
				"	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
				"	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
				"	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				"	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"		AND periodo.id_tp_avaliacao = :avaliacaoProgramas " +
				"	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
				"		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
				"	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
				"	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
				"	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
				"	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
				"	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				"	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " +
				"	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " +
				"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_ETAPA_AVALIACAO = etapa.ID_ETAPA_AVALIACAO " +
				"		AND clientela.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO " +
				"		AND (clientela.ID_PROGRAMA_MODALIDADE IS NULL OR clientela.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE) " +
				"	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"		AND entidade.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"	INNER JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" WHERE programaIes.IN_IES_PRINCIPAL = :principal ";

		if(whereIes)
			sql += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);

		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
					"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		else if(idPrograma != null && idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";

		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";

		if(whereAreaAvaliacao)
			sql += " AND areaA.id_area_avaliacao = :area ";

		if(wherePeriodo)
			sql += " AND periodo.id_periodo_avaliacao = :idPeriodo ";

		if(whereEtapa)
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";

		if(publicacao)
			sql += " AND EXISTS(SELECT 1 FROM ppg_avaliacao.ficha_avaliacao_preenchida f "
					+ "			WHERE f.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida "
					+ "				AND f.DT_DISPONIVEL IS NULL)";

		if(whereSituacaoAvaliacao)
			sql +=  " AND " + SQLUtil.gerarStringIn("situacaoAval.ID_TP_SITUACAO_AVAL_PROG", idsSituacaoAvaliacao) ;

		if (whereConsultor)
			sql += " AND EXISTS(SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultor " +
					"			WHERE consultor.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					"				AND consultor.ID_RELACIONAMENTO = :idRelacionamento) ";

		if(whereSituacaoPreenchimento){
			if (trazerNaoPreenchidas)
				sql += " AND (" + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento)+
						" OR tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid is null)";
			else
				sql += " AND " + SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid", idsSituacaoPreenchimento);
		}

		if (considerarPeriodoClientela)
			sql += " AND (:hoje BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) " +
					" AND entidade.IN_ATIVO = :ativo ";

		if (proReitor)
			sql += " AND (preenchimento.DT_DISPONIVEL IS NOT NULL AND preenchimento.DT_DISPONIVEL <= :hoje) ";

		String orderby = " ORDER BY programa.cd_programa_ppg ";

		Query q = getEntityManager().createNativeQuery(projecao + sql + orderby);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);

		if(wherePrograma && (idPrograma == null || idPrograma == 0) )
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		else if(idPrograma != null && idPrograma > 0)
			q.setParameter("idPrograma",idPrograma);

		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);

		if(whereAreaAvaliacao)
			q.setParameter("area",areaAvaliacao);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);

		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);

		if (whereConsultor)
			q.setParameter("idRelacionamento",idRelConsultor);

		if (considerarPeriodoClientela){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}

		if (proReitor)
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);

		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+projecao+sql+")");

			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);

			if(wherePrograma && (idPrograma == null || idPrograma == 0) )
				qCount.setParameter("nomePrograma",nomePrograma);
			else if(idPrograma != null && idPrograma > 0)
				qCount.setParameter("idPrograma",idPrograma);

			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);

			if(whereAreaAvaliacao)
				qCount.setParameter("area",areaAvaliacao);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);

			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);

			if (whereConsultor)
				qCount.setParameter("idRelacionamento",idRelConsultor);

			if (considerarPeriodoClientela){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}

			if (proReitor)
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);

			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<>();

		for (Object[] obj : lista) {

			int i = 0;

			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setFicha(new FichaAvaliacao());
			ficha.getFicha().setId(parseLong(obj[i++]));
			ficha.getFicha().setNome(parseString(obj[i++]));
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));

			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			ficha.getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			ficha.getAvaliacaoPrograma().getSituacao().setId(parseLong(obj[i++]));
			ficha.getAvaliacaoPrograma().getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));

			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			ficha.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).intValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			ficha.setId(parseLong(obj[i++]));

			fichasPrograma.add(ficha);
		}

		return fichasPrograma;
	}
	
	/**
	 * Responsavel por montar parte da query comum a mais de um metodo. 
	 * @return
	 */
	public String montarFromConsultaGeral() {
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
				 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " + 
				 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " + 
				 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
				 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
				 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
				 "		AND periodo.id_tp_avaliacao = :avaliacaoProgramas " +
				 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
				 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " + 
				 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
				 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
				 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
				 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " + 
				 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " +
				 "	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_ETAPA_AVALIACAO = etapa.ID_ETAPA_AVALIACAO " +
				 "		AND clientela.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO " +
				 "		AND (clientela.ID_PROGRAMA_MODALIDADE IS NULL OR clientela.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE) " +
				 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				 "		AND entidade.ID_PROGRAMA = programa.ID_PROGRAMA " + 
				 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 // FIM
				" WHERE programaIes.IN_IES_PRINCIPAL = :principal ";
		
		return sql;
	}
	
	public List<AbstractFichaAvaliacao> findGeralCTC(long idIes, String nomePrograma, long idModalidade, long idPeriodo, long idPrograma, long idRelConsultor, long idEtapa, 
			long situacaoPreenchimento, long situacaoAvaliacao, long areaAvaliacao, boolean considerarPeriodoClientela, boolean apenasRelator, PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (ValidatorUtil.isNotEmpty(idPeriodo) ? true : false);
		boolean whereEtapa = (ValidatorUtil.isNotEmpty(idEtapa) ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(situacaoPreenchimento) ? true : false);
		boolean whereSituacaoAvaliacao = (ValidatorUtil.isNotEmpty(situacaoAvaliacao) ? true : false);
		boolean whereConsultor = ValidatorUtil.isNotEmpty(idRelConsultor);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		
		String projecao = " SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, " +
						  "		   preenchimento.id_ficha_avaliacao_preenchida, preenchimento.dt_disponivel,  " +
						  "		   situacaoPreenchimento.id_situacao_ficha_preenchida, " +
						  "		   tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " + 
						  "		   tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid,  " +
						  "		   situacaoPreenchimento.id_relacionamento, " +
						  "		   programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
						  "		   ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa, " +
						  "		   areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, " +
						  "		   areaA.id_area_avaliacao, areaA.nm_area_avaliacao, " + 
						  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE ";
		
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida  " +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida  " +
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " +
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao  " +
					 "		AND ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					 "	JOIN corporativo.area_avaliacao areaAvalicao ON fichaArea.id_area_avaliacao = areaAvalicao.id_area_avaliacao  " +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao  " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao  " +
					 "	JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao  " +
					 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa  " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA  " +
					 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino  " +
					 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa  " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE  " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento  " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = programa.ID_PROGRAMA  " +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO  " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA  " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG  " +
					 "	JOIN ppg_avaliacao.entidade_avaliativa_programa entidade ON entidade.id_programa = programa.id_programa " +
					 "	JOIN ppg_avaliacao.contexto_avaliacao clientela ON clientela.id_contexto_avaliacao = entidade.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapaClientela ON clientela.id_etapa_avaliacao = etapaClientela.id_etapa_avaliacao  " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodoClientela ON etapaClientela.id_periodo_avaliacao = periodoClientela.id_periodo_avaliacao  " +
					 "		AND periodoClientela.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal  " +
					 "	AND tipoAva.id_tp_avaliacao = :avaliacaoProgramas " +
					 "	AND etapaClientela.ID_TP_ETAPA = :etapaHomologacao ";
		
		if(whereIes)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma && (idPrograma == 0) ){
			sql += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomePrograma")+
					 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomePrograma")+") ";
		}
		else if(idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			sql += " AND areaA.id_area_avaliacao = :area ";

		if(wherePeriodo)
			sql += " AND periodoClientela.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sql += " AND etapaClientela.id_etapa_avaliacao = :idEtapa ";
		
		if(whereSituacaoAvaliacao)
			sql +=  " AND situacaoAval.ID_TP_SITUACAO_AVAL_PROG = :idSitAval " ;
		
		if (whereConsultor)
			sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria WHERE consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO AND consultoria.ID_RELACIONAMENTO = :idRelacionamento) ";
		
		if(whereSituacaoPreenchimento)
			sql += " AND tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid = :idSitPreen";
		
		if (considerarPeriodoClientela)
			sql += " AND (:hoje BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) " +
				   " AND entidade.IN_ATIVO = :ativo ";
		
		if (apenasRelator)
			sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria WHERE consultoria.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO AND "
					+ "	consultoria.ID_RELACIONAMENTO = :idRelacionamento AND consultoria.IN_RELATOR_CTC = :relator) ";
		
		String order = " ORDER BY programa.CD_PROGRAMA_PPG ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("etapaHomologacao", TipoEtapa.HOMOLOGACAO_CTC);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma && (idPrograma == 0) )
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		else if(idPrograma > 0)
			q.setParameter("idPrograma",idPrograma);
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if(whereAreaAvaliacao)
			q.setParameter("area",areaAvaliacao);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);

		if (whereConsultor)
			q.setParameter("idRelacionamento",idRelConsultor);
		
		if (considerarPeriodoClientela){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE );
		}
		
		if(whereSituacaoAvaliacao)
			q.setParameter("idSitAval", situacaoAvaliacao);
		
		if(whereSituacaoPreenchimento)
			q.setParameter("idSitPreen", situacaoPreenchimento);
		
		if (apenasRelator)
			q.setParameter("relator", Boolean.TRUE);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+projecao + sql + order+")");
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			qCount.setParameter("etapaHomologacao", TipoEtapa.HOMOLOGACAO_CTC);
			
			if (whereIes)
				qCount.setParameter("idIes", idIes);
			
			if(wherePrograma && (idPrograma == 0) )
				qCount.setParameter("nomePrograma","%"+nomePrograma+"%");
			else if(idPrograma > 0)
				qCount.setParameter("idPrograma",idPrograma);
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);
			
			if(whereAreaAvaliacao)
				qCount.setParameter("area",areaAvaliacao);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);

			if (whereConsultor)
				qCount.setParameter("idRelacionamento",idRelConsultor);
			
			if (considerarPeriodoClientela){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE );
			}
			
			if(whereSituacaoAvaliacao)
				qCount.setParameter("idSitAval", situacaoAvaliacao);
			
			if(whereSituacaoPreenchimento)
				qCount.setParameter("idSitPreen", situacaoPreenchimento);
			
			if (apenasRelator)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setId(parseLong(obj[i++]));
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			ficha.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setDataDisponivel((Date)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).intValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}

	public List<AreaAvaliacao> findAreaAvaliacaoVinculadasProgramaNaoPublicada() {
		String hql = " SELECT DISTINCT areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO " +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao ON situacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 " WHERE areaA.ID_AREA_AVALIACAO < :idAreaMaxima " +
					 "	AND preenchimento.DT_DISPONIVEL IS NULL " +
					 "	AND situacao.ID_TP_SITUACAO_AVAL_PROG = :homologadoCTC " +
					 "	ORDER BY areaA.NM_AREA_AVALIACAO ";	
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		q.setParameter("homologadoCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId(parseLong(obj[i++]));
			a.setNome(parseString(obj[i++]));
			
			areas.add(a);
		}
		
		return areas;
	}
	
	public List<AbstractFichaAvaliacao> findResultadoPublicado(List<Long> idIes, List<Long> idPrograma, String nomePrograma, long idModalidade, 
			long idPeriodo, long idEtapa, List<Long> idAreaAvaliacao, boolean isReconsideracao, PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNmPrograma = ValidatorUtil.isNotEmpty(nomePrograma);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodo);
		boolean whereEtapa = ValidatorUtil.isNotEmpty(idEtapa);
		boolean whereArea = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		
		
		String projecao = " SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, " +
						  "		   preenchimento.id_ficha_avaliacao_preenchida, preenchimento.dt_disponivel, " +  
						  "		   situacaoPreenchimento.id_situacao_ficha_preenchida, " + 
						  "		   tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +  
						  "		   tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
						  "		   periodo.ID_PERIODO_AVALIACAO, periodo.NM_PERIODO_AVALIACAO, " +
						  "		   programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " + 
						  "		   ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa, " + 
						  "		   areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, " + 
						  "		   areaA.id_area_avaliacao, areaA.nm_area_avaliacao, " +  
						  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE ";
		
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida   " +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida   " +
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid  " +
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO  " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao   " +
					 "		AND ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO  " +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao   " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao   " +
					 "	JOIN ppg_avaliacao.tp_avaliacao tipoAva ON etapa.id_tp_avaliacao = tipoAva.id_tp_avaliacao   " +
					 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa   " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA   " +
					 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino   " +
					 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa   " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE   " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento   " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO   " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = programa.ID_PROGRAMA   " +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO   " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal  " +
					 "	AND tipoAva.id_tp_avaliacao = :avaliacaoProgramas  ";
		
		if(whereNmPrograma)
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if(wherePrograma)
			sql += " AND "+SQLUtil.gerarStringIn("programa.id_programa", idPrograma);
		
		if(whereIes)
			sql += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereArea)
			sql += " AND "+SQLUtil.gerarStringIn("areaA.id_area_avaliacao", idAreaAvaliacao);

		if(wherePeriodo)
			sql += " AND periodo.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";

		
		if (!isReconsideracao)
			sql += " AND (preenchimento.DT_DISPONIVEL IS NOT NULL AND preenchimento.DT_DISPONIVEL <= :hoje) ";
		else
			sql += " AND (reconsideracao.DT_DISPONIVEL IS NOT NULL AND reconsideracao.DT_DISPONIVEL <= :hoje) ";
		
		sql += " ORDER BY ies.id_instituicao_ensino ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		if(whereNmPrograma)
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa", idEtapa);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+projecao+sql+") ");
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoProgramas", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			
			if(whereNmPrograma)
				qCount.setParameter("nomePrograma","%"+nomePrograma+"%");
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa", idEtapa);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setId(parseLong(obj[i++]));
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setDataDisponivel((Date)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).intValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[i++]);
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setEtapa(new EtapaAvaliacao());
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().setPeriodoAvaliacao(new PeriodoAvaliacao());
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public List<AbstractFichaAvaliacao> findResultadoPublicadoCoordenador(List<Long> idIes, List<Long> idPrograma, boolean isReconsideracao, 
			PaginacaoListagem paginacao){
				
		return findResultadoPublicado(idIes, idPrograma, null, 0, 0, 0, null, isReconsideracao, paginacao);
	}
	
	/**
	 * Verifica se para um dado periodo e área de avaliação, existem programas pendentes de chancela pelo coordenador de área.
	 * 
	 * @param idPeriodo
	 * @param idArea
	 * @param idsProgramaExclusao - Lista de programas que devem ser excluidos da listagem [Opcional]
	 * @return
	 */
	public boolean existePendenteChancelaCoordenadorArea(long idPeriodo, long idArea, List<Long> idsProgramaExclusao) {
		
		String sql = " SELECT COUNT(programa.ID_PROGRAMA) " +
				 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
				 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
				 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " + 
				 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " + 
				 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
				 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
				 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
				 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
				 "		AND periodo.id_tp_avaliacao = :avaliacaoPrograma " +
				 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
				 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " + 
				 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
				 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
				 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
				 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " + 
				 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " + 
				 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				 " WHERE etapa.ID_PERIODO_AVALIACAO = :periodo" +
				 "	AND areaC.ID_AREA_AVALIACAO = :area" +
				 "	AND situacaoAval.ID_TP_SITUACAO_AVAL_PROG = :pendenteAnalise " +
				 "	AND ( " +SQLUtil.gerarStringIn("situacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCH", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA, 
						 TipoSituacaoFichaPreenchida.EM_USO, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE)+
					 "		OR situacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCH IS NULL) ";
		
		if (!idsProgramaExclusao.isEmpty())
			sql += "	AND "+SQLUtil.gerarStringNotIn("programa.ID_PROGRAMA", idsProgramaExclusao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("periodo", idPeriodo);
		q.setParameter("area", idArea);
		q.setParameter("pendenteAnalise", TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	/**
	 * Verifica se para um dado periodo e área de avaliação, existem programas pendentes de chancela pelo coordenador de área na reconsideração.
	 * 
	 * @param idPeriodo
	 * @param idArea
	 * @param idsProgramaExclusao - Lista de programas que devem ser excluidos da listagem [Opcional]
	 * @return
	 */
	public boolean existePendenteChancelaCoordenadorAreaReconsideracao(long idPeriodo, long idArea, List<Long> idsProgramaExclusao) {
		
		String sql = " SELECT COUNT(DISTINCT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA)	" +
					 " FROM PPG_AVALIACAO.RECONSIDERACAO recon" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenc ON preenc.ID_FICHA_AVALIACAO_PREENCHIDA = recon.ID_FICHA_AVALIACAO_PREENCHIDA" +
					 "	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preenc.ID_SITUACAO_FICHA_PREENCHIDA" +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenc.ID_FICHA_AREA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenc.ID_FICHA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA = preenc.ID_FICHA_AVALIACAO_PREENCHIDA" +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "		AND etapa.ID_PERIODO_AVALIACAO = avaliacao.ID_PERIODO_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacao ON sitAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " WHERE etapa.ID_PERIODO_AVALIACAO = :periodo" +
					 "	AND fichaArea.ID_AREA_AVALIACAO = :area" +
					 "	AND sitAvaliacao.ID_TP_SITUACAO_AVAL_PROG = :pendenteAnaliseRec " +
					 "	AND ( " +SQLUtil.gerarStringIn("sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH", TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO, 
							 TipoSituacaoFichaPreenchida.EM_USO, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE)+
					 "		) ";
		
		if (!idsProgramaExclusao.isEmpty())
			sql += "	AND "+SQLUtil.gerarStringNotIn("fichaPrograma.ID_PROGRAMA", idsProgramaExclusao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodo", idPeriodo);
		q.setParameter("area", idArea);
		q.setParameter("pendenteAnaliseRec", TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public List<AbstractFichaAvaliacao> findGeralConsulta(List<Long> idIes, String nomePrograma, Long idModalidade, Long idPeriodo, Long idEtapa, 
			long idTipo, List<Long> idsSituacaoPreenchimento, List<Long> areaAvaliacao, boolean somenteReconsideracao, Boolean emAssociacao, 
			OperadorComparacao operadorDataInicio, Date dataInicio, OperadorComparacao operadorQntColeta, Long qntColeta, List<String> notasAtual, List<String> notasAvaliacao, PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(idsSituacaoPreenchimento) ? true : false);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereTipo = ValidatorUtil.isNotEmpty(idTipo);
		boolean whereAssociacao = ValidatorUtil.isNotEmpty(emAssociacao);
		boolean whereDataInicio = ValidatorUtil.isNotEmpty(operadorDataInicio) && ValidatorUtil.isNotEmpty(dataInicio);
		boolean whereQntColeta = ValidatorUtil.isNotEmpty(operadorQntColeta) && ValidatorUtil.isNotEmpty(qntColeta);
		boolean whereNotasAtual = ValidatorUtil.isNotEmpty(notasAtual);
		boolean whereNotasAvaliacao = ValidatorUtil.isNotEmpty(notasAvaliacao);
		
		String projecao = "SELECT programa.ID_PROGRAMA, " +
				  "		  programa.CD_PROGRAMA_PPG," +
				  "		  programa.NM_PROGRAMA," +
				  "		  ies.ID_INSTITUICAO_ENSINO, " +
				  "		  ies.SG_INSTITUICAO_ENSINO," +
				  "		  pessoaIes.NM_PESSOA, " +
				  "		  areaA.ID_AREA_AVALIACAO, " +
				  "		  areaA.NM_AREA_AVALIACAO, " +
				  "		  modalidade.ID_PROGRAMA_MODALIDADE, " +
				  "		  modalidade.NM_PROGRAMA_MODALIDADE, " +
				  "		  ficha.ID_FICHA_AVALIACAO, " +
				  "		  fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				  "		  avaliacao.ID_AVALIACAO_PROGRAMA, " +
				  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, " +
				  "		  preenchimento.id_ficha_avaliacao_preenchida, " +
				  "		  situacaoPreenchimento.id_situacao_ficha_preenchida, " +
				  "		  tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +
				  "		  tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
				  "		  COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " + 
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " + 
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
					 "		AND periodo.id_tp_avaliacao = :avaliacaoPrograma " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " + 
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
					 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " + 
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " + 
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
					 
		 if (whereNotasAvaliacao) {
			 sql +=  "	JOIN " +
					 "		( " +
					 "			SELECT p.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 	 "				CASE " +
				 	 "					WHEN rec.VL_NOTA_MESTRADO_CTC IS NOT NULL AND rec.VL_NOTA_MESTRADO_CTC <> 0 THEN rec.VL_NOTA_MESTRADO_CTC " +
					 "					WHEN rec.VL_NOTA_MESTRADO IS NOT NULL AND rec.VL_NOTA_MESTRADO <> 0 THEN rec.VL_NOTA_MESTRADO " +
				 	 "					WHEN p.VL_NOTA_CTC <> 0 THEN p.VL_NOTA_CTC " +
					 " 					ELSE p.VL_NOTA_MESTRADO	"	+
					 " 				END AS NOTA_FINAL" +
					 "			FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA p "+
					 "			LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = p.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "		) nota ON nota.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		 }
					 
		 sql += " WHERE programaIes.IN_IES_PRINCIPAL = :principal " ;
		
		if(whereIes)
			sql += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(wherePrograma)
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			sql += " AND "+SQLUtil.gerarStringIn("areaA.ID_AREA_AVALIACAO", areaAvaliacao);

		if(wherePeriodo)
			sql += " AND etapa.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if (whereTipo)
			sql += " AND etapa.ID_TP_AVALIACAO = :tipo ";
		
		if (whereSituacaoPreenchimento){
			sql += " AND ("+SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID", idsSituacaoPreenchimento);
			if (idsSituacaoPreenchimento.contains(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA))
				sql += " OR tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID IS NULL ";
			sql += ") ";
		}
		
		if (somenteReconsideracao)
			sql += " AND EXISTS ( SELECT 1 FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacaoP WHERE sitAvaliacaoP.ID_TP_SITUACAO_AVAL_PROG = :idTpSituacaoAvalProg " +
					"	AND sitAvaliacaoP.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA ) ";
		
		if (whereAssociacao){
			if (emAssociacao)
				sql += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
			else
				sql += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";
		}
		
		if (whereDataInicio) 
			sql += 	 " AND (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
					 "		FROM CURSO.CURSO_PPG cursoPPG " +
					 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) " + operadorDataInicio.getValor() + " :dataInicio ";
		
		if (whereQntColeta)
			sql += " AND EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
						 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
						 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
						 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
						 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :idPeriodo) " +
						 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) " + operadorQntColeta.getValor() + " :qntColeta " +
						 "			 ) ";
		
		if (whereNotasAtual)
			sql += SQLUtil.gerarStringInAsString(" AND (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", notasAtual);
		
		if (whereNotasAvaliacao) 
			sql += " AND " + SQLUtil.gerarStringIn(" nota.NOTA_FINAL ", notasAvaliacao);
		
		
		String order = " ORDER BY areaA.ID_AREA_AVALIACAO, programa.ID_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if(wherePrograma)
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);
		
		if (whereTipo)
			q.setParameter("tipo",idTipo);
		
		if (whereDataInicio)
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		
		if (whereQntColeta) {
			q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			q.setParameter("qntColeta", qntColeta);
		}
		
		if (somenteReconsideracao)
			q.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) " + sql + order);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			
			if(wherePrograma)
				qCount.setParameter("nomePrograma",nomePrograma);
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);
			
			if (whereTipo)
				qCount.setParameter("tipo",idTipo);
			
			if (whereDataInicio)
				qCount.setParameter("dataInicio", dataInicio, TemporalType.DATE);
			
			if (whereQntColeta) {
				qCount.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
				qCount.setParameter("qntColeta", qntColeta);
			}
			
			if (somenteReconsideracao)
				qCount.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++])));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public List<AbstractFichaAvaliacao> findFichasAvaliacaoPrograma(FiltroFichaAvaliacaoProgramaDTO filtro, PaginacaoListagem paginacao){
		boolean whereDataInicio = ValidatorUtil.isNotEmpty(filtro.getOperadorDataInicio()) && ValidatorUtil.isNotEmpty(filtro.getDataInicio());
		boolean whereQntColeta = ValidatorUtil.isNotEmpty(filtro.getOperadorQntColeta()) && ValidatorUtil.isNotEmpty(filtro.getQntColeta());
		boolean whereAssociacao = ValidatorUtil.isNotEmpty(filtro.getEmAssociacao());
		
		String projecao = "SELECT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG," +
				  "		  programa.NM_PROGRAMA, ies.ID_INSTITUICAO_ENSINO, " +
				  "		  ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, areaA.ID_AREA_AVALIACAO, " +
				  "		  areaA.NM_AREA_AVALIACAO, modalidade.ID_PROGRAMA_MODALIDADE, " +
				  "		  modalidade.NM_PROGRAMA_MODALIDADE, ficha.ID_FICHA_AVALIACAO, " +
				  "		  fichaArea.ID_FICHA_AREA_AVALIACAO, avaliacao.ID_AVALIACAO_PROGRAMA, " +
				  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, preenchimento.id_ficha_avaliacao_preenchida, " +
				  "		  situacaoPreenchimento.id_situacao_ficha_preenchida, " +
				  "		  tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid, " +
				  "		  tipoSituacaoPreenchimento.ds_tp_situacao_ficha_preenchid, " +
				  "		  COALESCE(reconsideracao.ID_RECONSIDERACAO, 0), " +
				  "		  tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, " +
				  "       reconsideracao.VL_NOTA_MESTRADO_CTC, RAP.VL_NOTA_RECURSO, preenchimento.VL_NOTA_CTC, RAP.IN_ALTERA_NOTA  " ;
		
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " + 
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " + 
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
					 "		AND periodo.id_tp_avaliacao = :avaliacaoPrograma " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " + 
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
					 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " + 
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " + 
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "  LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA RAP ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = RAP.ID_FICHA_AVALIACAO_PROGRAMA " ;
					 
		 if (ValidatorUtil.isNotEmpty(filtro.getNotasAvaliacao())) {
			 sql +=  "	JOIN " +
					 "		( " +
					 "			SELECT p.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 	 "				CASE " +
				 	 "					WHEN rec.VL_NOTA_MESTRADO_CTC IS NOT NULL AND rec.VL_NOTA_MESTRADO_CTC <> 0 THEN rec.VL_NOTA_MESTRADO_CTC " +
					 "					WHEN rec.VL_NOTA_MESTRADO IS NOT NULL AND rec.VL_NOTA_MESTRADO <> 0 THEN rec.VL_NOTA_MESTRADO " +
				 	 "					WHEN p.VL_NOTA_CTC <> 0 THEN p.VL_NOTA_CTC " +
					 " 					ELSE p.VL_NOTA_MESTRADO	"	+
					 " 				END AS NOTA_FINAL" +
					 "			FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA p "+
					 "			LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = p.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "		) nota ON nota.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		 }
					 
		 sql += " WHERE programaIes.IN_IES_PRINCIPAL = :principal " ;
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdIes()))
			sql += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", filtro.getIdIes());
		
		if(ValidatorUtil.isNotEmpty(filtro.getNomePrograma()))
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdModalidade()))
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(ValidatorUtil.isNotEmpty(filtro.getAreaAvaliacao()))
			sql += " AND "+SQLUtil.gerarStringIn("areaA.ID_AREA_AVALIACAO", filtro.getAreaAvaliacao());

		if(ValidatorUtil.isNotEmpty(filtro.getIdPeriodo()))
			sql += " AND etapa.id_periodo_avaliacao = :idPeriodo ";
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdEtapa()))
			sql += " AND etapa.id_etapa_avaliacao = :idEtapa ";
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdTipo()))
			sql += " AND etapa.ID_TP_AVALIACAO = :tipo ";
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdsSituacaoPreenchimento())){
			sql += " AND ("+SQLUtil.gerarStringIn("tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID", filtro.getIdsSituacaoPreenchimento());
			if (filtro.getIdsSituacaoPreenchimento().contains(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA))
				sql += " OR tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID IS NULL ";
			sql += ") ";
		}
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdsSituacaoAvaliacaoPrograma()))
			sql += " AND "+SQLUtil.gerarStringIn("tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG", filtro.getIdsSituacaoAvaliacaoPrograma());
		
		if (filtro.isSomenteReconsideracao())
			sql += " AND EXISTS ( SELECT 1 FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacaoP WHERE sitAvaliacaoP.ID_TP_SITUACAO_AVAL_PROG = :idTpSituacaoAvalProg " +
					"	AND sitAvaliacaoP.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA ) ";
		
		if (whereAssociacao) {
			if(filtro.getEmAssociacao().booleanValue())
				sql += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						"			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						"			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
			else
				sql += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						"			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						"			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";			
		}
		
		if (whereDataInicio) 
			sql += 	 " AND (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
					 "		FROM CURSO.CURSO_PPG cursoPPG " +
					 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) " + filtro.getOperadorDataInicio().getValor() + " :dataInicio ";
		
		if (whereQntColeta)
			sql += " AND EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
						 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
						 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
						 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
						 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :idPeriodo) " +
						 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) " + filtro.getOperadorQntColeta().getValor() + " :qntColeta " +
						 "			 ) ";
		
		if (ValidatorUtil.isNotEmpty(filtro.getNotasAtual()))
			sql += SQLUtil.gerarStringInAsString(" AND (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", filtro.getNotasAtual());
		
		if (ValidatorUtil.isNotEmpty(filtro.getNotasAvaliacao())) 
			sql += " AND " + SQLUtil.gerarStringIn(" nota.NOTA_FINAL ", filtro.getNotasAvaliacao());
		
		
		String order = " ORDER BY areaA.ID_AREA_AVALIACAO, programa.ID_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if(ValidatorUtil.isNotEmpty(filtro.getNomePrograma()))
			q.setParameter("nomePrograma","%"+filtro.getNomePrograma()+"%");
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdModalidade()))
			q.setParameter("modalidade",filtro.getIdModalidade());

		if(ValidatorUtil.isNotEmpty(filtro.getIdPeriodo()))
			q.setParameter("idPeriodo",filtro.getIdPeriodo());
		
		if(ValidatorUtil.isNotEmpty(filtro.getIdEtapa()))
			q.setParameter("idEtapa",filtro.getIdEtapa());
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdTipo()))
			q.setParameter("tipo",filtro.getIdTipo());
		
		if (whereDataInicio)
			q.setParameter("dataInicio", filtro.getDataInicio(), TemporalType.DATE);
		
		if (whereQntColeta) {
			q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			q.setParameter("qntColeta", filtro.getQntColeta());
		}
		
		if (filtro.isSomenteReconsideracao())
			q.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) " + sql + order);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			
			if(ValidatorUtil.isNotEmpty(filtro.getNomePrograma()))
				qCount.setParameter("nomePrograma",filtro.getNomePrograma());
			
			if(ValidatorUtil.isNotEmpty(filtro.getIdModalidade()))
				qCount.setParameter("modalidade",filtro.getIdModalidade());

			if(ValidatorUtil.isNotEmpty(filtro.getIdPeriodo()))
				qCount.setParameter("idPeriodo",filtro.getIdPeriodo());
			
			if(ValidatorUtil.isNotEmpty(filtro.getIdEtapa()))
				qCount.setParameter("idEtapa",filtro.getIdEtapa());
			
			if (ValidatorUtil.isNotEmpty(filtro.getIdTipo()))
				qCount.setParameter("tipo",filtro.getIdTipo());
			
			if (whereDataInicio)
				qCount.setParameter("dataInicio", filtro.getDataInicio(), TemporalType.DATE);
			
			if (whereQntColeta) {
				qCount.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
				qCount.setParameter("qntColeta", filtro.getQntColeta());
			}
			
			if (filtro.isSomenteReconsideracao())
				qCount.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			ficha.getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			ficha.getAvaliacaoPrograma().getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma());
			
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++])));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			ficha.getAvaliacaoPrograma().getSituacao().getTipo().setId(parseLong(obj[i++]));
			ficha.getAvaliacaoPrograma().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			Long notaReconsideracao = parseLong(obj[i++]);
			ficha.setVlNotaMestradoCtc(notaReconsideracao);
			Long notaRecurso = parseLong(obj[i++]);
			ficha.setVlNotaRecurso(notaRecurso);
		    Long notaFichaCtc = parseLong(obj[i++]);
			ficha.setVlNotaCtc(notaFichaCtc);
			Long notaAlterada = (obj[i] != null) ? parseLong(obj[i++]) : null;
			String nAlterada = (notaAlterada == null) ? "-" : (notaAlterada == 0 ? "NÃO" : "SIM");
			ficha.setNotaAlterada(nAlterada);
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public List<FichaAvaliacaoPrograma> findDisponivelConclusao (List<Long> idIes, String nomePrograma, Long idModalidade, Long idPeriodo, 
			Long idEtapa, List<Long> areaAvaliacao, boolean somenteReconsideracao, Date dataDisponivelMax, boolean isAssociacao, OperadorComparacao operadorDataInicio,
			Date dataInicio, OperadorComparacao operadorQntColeta, Long qtdColetas, List<String> notasAnteriores, List<String> notasAvaliacao, PaginacaoListagem paginacao){
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereAssociacao = isAssociacao;
		boolean whereDataInicio = ValidatorUtil.isNotEmpty(dataInicio) && operadorDataInicio != null;
		boolean whereQtdColetas = qtdColetas != null && qtdColetas > 0 && operadorQntColeta != null;
		boolean whereNotasAnteriores = ValidatorUtil.isNotEmpty(notasAnteriores);
		boolean whereNotasAvaliacao = ValidatorUtil.isNotEmpty(notasAvaliacao);
		
		
		String projecao = "SELECT programa.ID_PROGRAMA, " +
						  "		  programa.CD_PROGRAMA_PPG, " +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO," +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA," +
						  "		  area.ID_AREA_AVALIACAO," +
						  "		  area.NM_AREA_AVALIACAO," +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE, " +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE," +
						  "		  avaliacao.ID_AVALIACAO_PROGRAMA," +
						  "		  ficha.ID_FICHA_AVALIACAO," +
						  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
						  "		  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
						  "		  sitPreenchimento.ID_SITUACAO_FICHA_PREENCHIDA," +
						  "		  tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  reconsideracao.ID_RECONSIDERACAO ";
		
		String juncao = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
						"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA" +
						"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenchimento ON sitPreenchimento.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA" +
						"	JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenchimento.ID_TP_SITUACAO_FICHA_PREENCH" +
						"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
						"		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacao ON sitAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA" +
						"	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA" +
						"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
						"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON programa.ID_AREA_CONHECIMENTO_ATUAL = areaC.ID_AREA_CONHECIMENTO" +
						"	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
						"	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
						"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
						"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
						"	JOIN (" +
						"			SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) as maxClientela, avaliacao.ID_AVALIACAO_PROGRAMA as idAvaliacao" +
						"			FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
						"				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
						"				JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO" +
						"				JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = entidade.ID_PROGRAMA" +
						"				JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAval ON sitAval.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA" +
						"			WHERE (sitAval.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO)" +
						"				AND sitAval.ID_TP_SITUACAO_AVAL_PROG IN (:analisadoCTC)" +
						"				AND etapa.ID_TP_ETAPA = :etapaCtc" +
						"			GROUP BY avaliacao.ID_AVALIACAO_PROGRAMA" +
						"		 ) ultimaClientela ON ultimaClientela.idAvaliacao = avaliacao.ID_AVALIACAO_PROGRAMA" +
						"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = ultimaCLientela.maxClientela" +
						"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaHomologacao ON etapaHomologacao.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO" +
						"	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		if (whereNotasAnteriores) {
			 juncao +=  "	JOIN " +
					 "		( " +
					 "			SELECT p.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 	 "				CASE " +
				 	 "					WHEN rec.VL_NOTA_MESTRADO_CTC IS NOT NULL AND rec.VL_NOTA_MESTRADO_CTC <> 0 THEN rec.VL_NOTA_MESTRADO_CTC " +
					 "					WHEN rec.VL_NOTA_MESTRADO IS NOT NULL AND rec.VL_NOTA_MESTRADO <> 0 THEN rec.VL_NOTA_MESTRADO " +
				 	 "					WHEN p.VL_NOTA_CTC <> 0 THEN p.VL_NOTA_CTC " +
					 " 					ELSE p.VL_NOTA_MESTRADO	"	+
					 " 				END AS NOTA_FINAL" +
					 "			FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA p "+
					 "			LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = p.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "		) nota ON nota.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		 }
		
		String where = " WHERE pIes.IN_IES_PRINCIPAL = :principal " +
					   "	AND sitAvaliacao.ID_TP_SITUACAO_AVAL_PROG IN (:resultadoAnalise,:solicitado,:reconsideracaoRet,:reconsideracaoRec)" +
					   "	AND preenchimento.DT_DISPONIVEL < :dataDisponivelMax ";
		
		if(whereIes)
			where += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(wherePrograma)
			where += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				" OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if(whereModalidade)
			where += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			where += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areaAvaliacao);

		if(wherePeriodo)
			where += " AND etapaHomologacao.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			where += " AND etapaHomologacao.id_etapa_avaliacao = :idEtapa ";
		
		if (somenteReconsideracao)
			where += " AND EXISTS ( SELECT 1 FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacaoP WHERE sitAvaliacaoP.ID_TP_SITUACAO_AVAL_PROG = :idTpSituacaoAvalProg " +
					"	AND sitAvaliacaoP.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA ) ";
		
		if (whereAssociacao){
			if (isAssociacao)
				where += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
			else
				where += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";
		}
		
		if (whereDataInicio) 
			where += " AND (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
					 "		FROM CURSO.CURSO_PPG cursoPPG " +
					 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) " + operadorDataInicio.getValor() + " :dataInicio ";
		
		if (whereQtdColetas)
			where += " AND EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
						 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
						 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
						 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
						 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :idPeriodo) " +
						 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) " + operadorQntColeta.getValor() + " :qntColeta " +
						 "			 ) ";
		
		if (whereNotasAvaliacao)
			where += SQLUtil.gerarStringInAsString(" AND (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", notasAvaliacao);
		
		if (whereNotasAnteriores) 
			where += " AND " + SQLUtil.gerarStringIn(" nota.NOTA_FINAL ", notasAnteriores);
		
		String order = "ORDER BY area.ID_AREA_AVALIACAO, programa.ID_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(projecao + juncao + where + order);
		q.setParameter("principal", Boolean.TRUE);
		
		q.setParameter("analisadoCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC);
		q.setParameter("resultadoAnalise",TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_ANALISE);
		q.setParameter("solicitado",TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA);
		q.setParameter("reconsideracaoRet",TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RETORNADA_PRO_REITORIA);
		q.setParameter("reconsideracaoRec", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RECUSADA_PRO_REITORIA);
		q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("dataDisponivelMax", dataDisponivelMax);
		
		if(wherePrograma)
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);
		
		if (somenteReconsideracao)
			q.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
		
		if(whereDataInicio)
			q.setParameter("dataInicio", dataInicio);
		
		if(whereQtdColetas) {
			q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			q.setParameter("qntColeta", qtdColetas);
		}
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) "+ juncao + where + order);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("analisadoCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC);
			qCount.setParameter("resultadoAnalise",TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_ANALISE);
			qCount.setParameter("solicitado",TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA);
			qCount.setParameter("reconsideracaoRet",TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RETORNADA_PRO_REITORIA);
			qCount.setParameter("reconsideracaoRec", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RECUSADA_PRO_REITORIA);
			qCount.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("dataDisponivelMax", dataDisponivelMax);
			
			if(wherePrograma)
				qCount.setParameter("nomePrograma",nomePrograma);
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);
			
			if (somenteReconsideracao)
				qCount.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
			
			if(whereDataInicio)
				qCount.setParameter("dataInicio", dataInicio);
			
			if(whereQtdColetas) {
				qCount.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
				qCount.setParameter("qntColeta", qtdColetas);
			}
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<FichaAvaliacaoPrograma> fichasPrograma = new ArrayList<FichaAvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));

			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++])));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public Map<Long, FichaAvaliacaoPrograma> findFichaAvaliacaoProgramaById(List<Long> listaFichas){
		String hql = "SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, fichaPrograma.IN_DESMEMBRA_CURSO_CTC, fichaPrograma.IN_DESMEMBRA_CURSO_RECON_CTC," +
					 "		 programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, preenchimento.DT_DISPONIVEL," +
					 "		 preenchimento.VL_NOTA_CTC, reconsideracao.ID_RECONSIDERACAO, reconsideracao.DT_DISPONIVEL as data_disponivel_recon, reconsideracao.VL_NOTA_MESTRADO_CTC" +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " WHERE "+SQLUtil.gerarStringIn("fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA", listaFichas);
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		List<Object[]> resultado = q.getResultList();
		Map<Long, FichaAvaliacaoPrograma> mapa = new HashMap<Long, FichaAvaliacaoPrograma>();
		for (Object[] obj : resultado){
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.inicializaDados();
			ficha.getPreenchimentoFicha().inicializaDados();
			
			ficha.setId(parseLong(obj[i++]));
			ficha.setDesmembramentoCursoCtc(parseBoolean(obj[i++]));
			ficha.setDesmembramentoCursoReconsideracaoCtc(parseBoolean(obj[i++]));
			ficha.getPrograma().setId(parseLong(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setDataDisponivel(parseDate(obj[i++]));
			ficha.getPreenchimentoFicha().setNotaCtc(parseLong(obj[i++]));
			
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getReconsideracao().setDataDisponivel(parseDate(obj[i++]));
			ficha.getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(parseLong(obj[i++]));
			
			mapa.put(ficha.getId(), ficha);
		}
		
		return mapa;
	}
	
	public FichaAvaliacaoPrograma findById(long idFichaAvaliacaoPrograma){
		if (idFichaAvaliacaoPrograma > 0){
			Map<Long, FichaAvaliacaoPrograma> mapa = findFichaAvaliacaoProgramaById(Arrays.asList(idFichaAvaliacaoPrograma));
			if (mapa.containsKey(idFichaAvaliacaoPrograma))
				return mapa.get(idFichaAvaliacaoPrograma);
		}
		return null;
	}
	
	public FichaAvaliacaoPrograma findFichaRecursoByIdPrograma(long idPrograma) {
		String sql = " SELECT fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA, fichaPrograma.ID_PROGRAMA  " + 
				"  FROM PPG_AVALIACAO.RECURSO recurso " + 
				"  JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo on periodo.ID_PERIODO_AVALIACAO = recurso.ID_PERIODO_AVALIACAO " + 
				"  JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " + 
				"  JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA rap ON rap.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO  " + 
				"  JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = rap.ID_FICHA_AVALIACAO_PROGRAMA  " + 
				" WHERE 1=1 " + 
				"   AND fichaPrograma.ID_PROGRAMA = :idPrograma  ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setId(parseLong(obj[0]));
			ficha.setPrograma(new Programa(parseLong(obj[1])));
			
			return ficha;
		} catch (NoResultException nr) {
			return null;
		}
	}	
	
	public List<FichaAvaliacaoPrograma> findDisponivelConclusaoReconsideracao (List<Long> idIes, String nomePrograma, Long idModalidade, Long idPeriodo, 
			Long idEtapa, List<Long> areaAvaliacao, boolean isAssociacao, OperadorComparacao operadorDataInicio, Date dataInicio, OperadorComparacao operadorQntColeta,
			Long qtdColetas, List<String> notasAnteriores, List<String> notasAvaliacao, PaginacaoListagem paginacao) {
				
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean wherePeriodo = (idPeriodo != null && idPeriodo > 0 ? true : false);
		boolean whereEtapa = (idEtapa != null && idEtapa > 0 ? true : false);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(areaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereAssociacao = isAssociacao;
		boolean whereDataInicio = ValidatorUtil.isNotEmpty(dataInicio) && operadorDataInicio != null;
		boolean whereQtdColetas = qtdColetas != null && qtdColetas > 0 && operadorQntColeta != null;
		boolean whereNotasAnteriores = ValidatorUtil.isNotEmpty(notasAnteriores);
		boolean whereNotasAvaliacao = ValidatorUtil.isNotEmpty(notasAvaliacao);
		
		String projecao = "SELECT programa.ID_PROGRAMA, " +
						  "		  programa.CD_PROGRAMA_PPG, " +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO," +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA," +
						  "		  area.ID_AREA_AVALIACAO," +
						  "		  area.NM_AREA_AVALIACAO," +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE, " +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE," +
						  "		  avaliacao.ID_AVALIACAO_PROGRAMA," +
						  "		  ficha.ID_FICHA_AVALIACAO," +
						  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
						  "		  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
						  "		  sitPreenchimento.ID_SITUACAO_FICHA_PREENCHIDA," +
						  "		  tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  reconsideracao.ID_RECONSIDERACAO ";
		
		String juncao = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
						"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA" +
						"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenchimento ON sitPreenchimento.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA" +
						"	JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenchimento.ID_TP_SITUACAO_FICHA_PREENCH" +
						"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
						"		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacao ON sitAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA" +
						"	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA" +
						"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
						"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON programa.ID_AREA_CONHECIMENTO_ATUAL = areaC.ID_AREA_CONHECIMENTO" +
						"	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
						"	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
						"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
						"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
						"	JOIN (" +
						"			SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) as maxClientela, avaliacao.ID_AVALIACAO_PROGRAMA as idAvaliacao" +
						"			FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
						"				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
						"				JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO" +
						"				JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = entidade.ID_PROGRAMA" +
						"				JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAval ON sitAval.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA" +
						"			WHERE (sitAval.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO)" +
						"				AND sitAval.ID_TP_SITUACAO_AVAL_PROG IN (:analisadoRecCTC)" +
						"				AND etapa.ID_TP_ETAPA = :etapaCtc " +
						"			GROUP BY avaliacao.ID_AVALIACAO_PROGRAMA" +
						"		 ) ultimaClientela ON ultimaClientela.idAvaliacao = avaliacao.ID_AVALIACAO_PROGRAMA" +
						"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = ultimaCLientela.maxClientela" +
						"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaHomologacao ON etapaHomologacao.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO" +
						"	JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		
		if (whereNotasAnteriores) {
			 juncao +=  "	JOIN " +
					 "		( " +
					 "			SELECT p.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 	 "				CASE " +
				 	 "					WHEN rec.VL_NOTA_MESTRADO_CTC IS NOT NULL AND rec.VL_NOTA_MESTRADO_CTC <> 0 THEN rec.VL_NOTA_MESTRADO_CTC " +
					 "					WHEN rec.VL_NOTA_MESTRADO IS NOT NULL AND rec.VL_NOTA_MESTRADO <> 0 THEN rec.VL_NOTA_MESTRADO " +
				 	 "					WHEN p.VL_NOTA_CTC <> 0 THEN p.VL_NOTA_CTC " +
					 " 					ELSE p.VL_NOTA_MESTRADO	"	+
					 " 				END AS NOTA_FINAL" +
					 "			FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA p "+
					 "			LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = p.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "		) nota ON nota.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA ";
		 }
		
		String where = " WHERE pIes.IN_IES_PRINCIPAL = :principal " +
					   "	AND reconsideracao.DT_DISPONIVEL IS NOT NULL" +
					   "	AND sitAvaliacao.ID_TP_SITUACAO_AVAL_PROG = :resultadoRec " +
					   "    AND NOT EXISTS(SELECT 1 FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA rap " +
					   "					JOIN PPG_AVALIACAO.RECURSO r ON r.ID_RECURSO = rap.ID_RECURSO_AVALIACAO_PROGRAMA " +
					   "				   WHERE rap.ID_FICHA_AVALIACAO_PROGRAMA = fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +
					   "					AND r.ST_RECURSO <> :recursoPublicado ) ";
		
		if (whereAssociacao){
			if (isAssociacao)
				where += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
			else
				where += 	 " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
						 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";
		}
		
		if (whereDataInicio) 
			where += " AND (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
					 "		FROM CURSO.CURSO_PPG cursoPPG " +
					 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) " + operadorDataInicio.getValor() + " :dataInicio ";
		
		if (whereQtdColetas)
			where += " AND EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
						 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
						 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
						 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
						 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :idPeriodo) " +
						 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) " + operadorQntColeta.getValor() + " :qntColeta " +
						 "			 ) ";
		
		if (whereNotasAvaliacao)
			where += SQLUtil.gerarStringInAsString(" AND (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", notasAvaliacao);
		
		if (whereNotasAnteriores) 
			where += " AND " + SQLUtil.gerarStringIn(" nota.NOTA_FINAL ", notasAnteriores);
		
		if(whereIes)
			where += " AND "+SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if(wherePrograma)
			where += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
				"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if(whereModalidade)
			where += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if(whereAreaAvaliacao)
			where += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areaAvaliacao);

		if(wherePeriodo)
			where += " AND etapaHomologacao.id_periodo_avaliacao = :idPeriodo ";
		
		if(whereEtapa)
			where += " AND etapaHomologacao.id_etapa_avaliacao = :idEtapa ";
		
		String order = "ORDER BY area.ID_AREA_AVALIACAO, programa.ID_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(projecao + juncao + where + order);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("analisadoRecCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
		q.setParameter("resultadoRec",TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO);
		q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("recursoPublicado", StatusRecurso.PUBLICADO.name());
		
		if(wherePrograma)
			q.setParameter("nomePrograma","%"+nomePrograma+"%");
		
		if(whereModalidade)
			q.setParameter("modalidade",idModalidade);

		if(wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if(whereEtapa)
			q.setParameter("idEtapa",idEtapa);
		
		if(whereDataInicio)
			q.setParameter("dataInicio", dataInicio);
		
		if(whereQtdColetas) {
			q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			q.setParameter("qntColeta", qtdColetas);
		}
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) "+ juncao + where + order);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("analisadoRecCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
			qCount.setParameter("resultadoRec",TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO);
			qCount.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("recursoPublicado", StatusRecurso.PUBLICADO.name());
			
			if(wherePrograma)
				qCount.setParameter("nomePrograma",nomePrograma);
			
			if(whereModalidade)
				qCount.setParameter("modalidade",idModalidade);

			if(wherePeriodo)
				qCount.setParameter("idPeriodo",idPeriodo);
			
			if(whereEtapa)
				qCount.setParameter("idEtapa",idEtapa);
			
			if(whereDataInicio)
				qCount.setParameter("dataInicio", dataInicio);
			
			if(whereQtdColetas) {
				qCount.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
				qCount.setParameter("qntColeta", qtdColetas);
			}
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<FichaAvaliacaoPrograma> fichasPrograma = new ArrayList<FichaAvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));

			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++])));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public List<AbstractFichaAvaliacao> findByFichaPrograma(List<Long> fichas){
		
		String projecao = "SELECT programa.ID_PROGRAMA, " +
						  "		  programa.CD_PROGRAMA_PPG," +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO, " +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA, " +
						  "		  area.ID_AREA_AVALIACAO, " +
						  "		  area.NM_AREA_AVALIACAO, " +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE, " +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE, " +
						  "		  ficha.ID_FICHA_AVALIACAO, " +
						  "		  fichaArea.ID_FICHA_AREA_AVALIACAO, " +
						  "		  areaF.ID_AREA_AVALIACAO AS ID_AREA_F," +
						  "		  areaF.NM_AREA_AVALIACAO AS NM_AREA_F," +
						  "		  etapa.ID_ETAPA_AVALIACAO," +
						  "		  periodo.ID_PERIODO_AVALIACAO," +
						  "		  periodo.NM_PERIODO_AVALIACAO," +
						  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, " +
						  "		  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
						  "		  sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA, " +
						  "		  tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID," +
						  "		  COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		
		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma" +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON preenchimento.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaF ON areaF.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida sitPreenc ON preenchimento.id_situacao_ficha_preenchida = sitPreenc.id_situacao_ficha_preenchida " +
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tpSitPreenc ON sitPreenc.id_tp_situacao_ficha_preench = tpSitPreenc.id_tp_situacao_ficha_preenchid" +
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " WHERE pIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND "+SQLUtil.gerarStringIn("fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA", fichas);
		
		String order = "ORDER BY area.ID_AREA_AVALIACAO, programa.ID_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("principal", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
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
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(parseLong(obj[i++])));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
			fichasPrograma.add(ficha);
		}
		
		return fichasPrograma;
	}
	
	public List<AbstractFichaAvaliacao> findFichasPortalPublico(Long idPeriodo, Long idIes, List<Long> listaIdProgramas, Long idAreaAvaliacao, Long idModalidade, PaginacaoListagem paginacao) {
		
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean whereProgramas = ValidatorUtil.isNotEmpty(listaIdProgramas) ? true : false;
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao) ? true : false;
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade) ? true : false;
		
		String projecao = "SELECT programa.ID_PROGRAMA, " +
						  "		  programa.CD_PROGRAMA_PPG," +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO, " +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA, " +
						  "		  areaA.ID_AREA_AVALIACAO, " +
						  "		  areaA.NM_AREA_AVALIACAO, " +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE, " +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE, " +
						  "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA, " +
						  " 	  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, " +
						  "		  preenchimento.VL_NOTA_CTC, " +
						  "		  preenchimento.DT_DISPONIVEL, " +
						  "		  reconsideracao.VL_NOTA_MESTRADO_CTC, " +
						  "		  reconsideracao.DT_DISPONIVEL AS DATA2";

		String sql = " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
					 "	JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoPreenchimento ON preenchimento.id_situacao_ficha_preenchida = situacaoPreenchimento.id_situacao_ficha_preenchida " + 
					 "	JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipoSituacaoPreenchimento ON situacaoPreenchimento.id_tp_situacao_ficha_preench = tipoSituacaoPreenchimento.id_tp_situacao_ficha_preenchid " + 
					 "	JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = preenchimento.id_ficha_avaliacao " +
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacaoFicha ON situacaoFicha.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO" +
					 "	JOIN ppg_avaliacao.etapa_avaliacao etapa ON ficha.id_etapa_avaliacao = etapa.id_etapa_avaliacao " +
					 "	JOIN ppg_avaliacao.periodo_avaliacao periodo ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
					 "		AND periodo.id_tp_avaliacao = :avaliacaoPrograma " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " + 
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN ppg_gestao.programa_ppg programa ON fichaPrograma.id_programa = programa.id_programa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN corporativo.instituicao_ensino ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
					 "	JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " + 
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO  " + 
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				 	 " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
				 	 " 	AND etapa.id_periodo_avaliacao = :idPeriodo " +
				 	 "  AND preenchimento.DT_DISPONIVEL IS NOT NULL ";
		
		if (whereIes)
			sql += " AND " + SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idIes);
		
		if (whereProgramas)
			sql += " AND  " + SQLUtil.gerarStringIn("programa.ID_PROGRAMA", listaIdProgramas);
		
		if (whereAreaAvaliacao)
			sql += " AND " + SQLUtil.gerarStringIn("areaA.ID_AREA_AVALIACAO", idAreaAvaliacao);
		
		if (whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";

		String order = " ORDER BY areaA.ID_AREA_AVALIACAO, programa.ID_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("idPeriodo", idPeriodo);
		
		if (whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if (paginacao != null) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) " + sql + order);
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			qCount.setParameter("idPeriodo", idPeriodo);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", idModalidade);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AbstractFichaAvaliacao> listaFichasPrograma = new ArrayList<AbstractFichaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setId(parseLong(obj[i++]));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setNotaCtc(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setDataDisponivel(parseDate(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getReconsideracao().setDataDisponivel(parseDate(obj[i++]));
			
			listaFichasPrograma.add(ficha);
		}
		
		return listaFichasPrograma;
	}
	
	public Map<Programa, FichaAvaliacaoPrograma> findByEtapaPrograma(long idEtapa, List<Long> programas){
		
		String sql = " SELECT programa.ID_PROGRAMA, " +
					 "		  fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA" +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA" +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO" +
					 "		AND fichaArea.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaArea.ID_FICHA_AVALIACAO" +
					 "		AND ficha.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					 " WHERE etapa.ID_ETAPA_AVALIACAO = :idEtapa " +
					 "	AND "+SQLUtil.gerarStringIn("programa.ID_PROGRAMA", programas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEtapa", idEtapa);
		
		Map<Programa, FichaAvaliacaoPrograma> resultado = new HashMap<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			Programa ppg = new Programa(parseLong(obj[0]));
			FichaAvaliacaoPrograma fichaPrograma = new FichaAvaliacaoPrograma();
			fichaPrograma.setId(parseLong(obj[1]));
			
			resultado.put(ppg, fichaPrograma);
		}
		
		return resultado;
	}

	/**
	 * @param idIes
	 * @param idPrograma
	 * @param idArea
	 * @param idModalidade
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findDisponivelRecurso(long idPeriodo, long idIes, String nmPrograma, long idPrograma,long idArea, long idModalidade, PaginacaoListagem paginacao) {
		
		String sql = "SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 reconsideracao.ID_RECONSIDERACAO," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.NM_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 ies.ID_INSTITUICAO_ENSINO," +
					 "		 ies.SG_INSTITUICAO_ENSINO," +
					 "		 pessoaIes.NM_PESSOA," +
					 "		 areaC.ID_AREA_CONHECIMENTO," +
					 "		 areaC.NM_AREA_CONHECIMENTO," +
					 "		 areaA.ID_AREA_AVALIACAO," +
					 "		 areaA.NM_AREA_AVALIACAO," +
					 "		 modalidade.ID_PROGRAMA_MODALIDADE," +
					 "		 modalidade.NM_PROGRAMA_MODALIDADE " +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma" +
					 "  JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaprograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida  " + 
					 "  JOIN ppg_avaliacao.ficha_avaliacao            ficha          ON preenchimento.id_ficha_avaliacao = ficha.id_ficha_avaliacao  " + 
					 "  JOIN ppg_avaliacao.etapa_avaliacao          etapa           ON ficha.id_etapa_avaliacao     = etapa.id_etapa_avaliacao " + 
					 "  JOIN ppg_avaliacao.periodo_avaliacao        periodo         ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao AND periodo.id_tp_avaliacao = 1 " + 
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA" +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacao ON sitAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "		AND programaIes.IN_IES_PRINCIPAL = :principal" +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO" +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
					 " WHERE periodo.ID_PERIODO_AVALIACAO = :periodo " +
					 "	AND ( ((reconsideracao.DT_DISPONIVEL IS NOT NULL OR reconsideracao.DT_DISPONIVEL <= :hoje)" +
					 "			AND sitAvaliacao.ID_TP_SITUACAO_AVAL_PROG = :resultadoPublicadoRec ) " +
					 "  OR (reconsideracao.id_reconsideracao IS NULL"
					 + " 		AND sitavaliacao.id_tp_situacao_aval_prog = :resultadoPublicadoAnalise) ) ";
		
		if (isNotEmpty(idPrograma))
			sql += " AND programa.ID_PROGRAMA = :idPrograma ";
		
		if (isNotEmpty(nmPrograma))
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomePrograma")+
					"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomePrograma")+" )";
		
		if (isNotEmpty(idIes))
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idArea))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idModalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("periodo", idPeriodo);
		q.setParameter("hoje", new Date(),TemporalType.DATE);
		q.setParameter("resultadoPublicadoRec", TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO);
		q.setParameter("resultadoPublicadoAnalise", TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_ANALISE);
		
		
		if (isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if (isNotEmpty(nmPrograma))
			q.setParameter("nomePrograma", nmPrograma);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea",idArea);
		
		if (isNotEmpty(idModalidade))
			q.setParameter("idModalidade", idModalidade);
		
		if (paginacao != null){
			String sqlCount = "SELECT COUNT(*) FROM ("+sql+")";
			
			Query qCount = getEntityManager().createNativeQuery(sqlCount);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("periodo", idPeriodo);
			qCount.setParameter("hoje", new Date(),TemporalType.DATE);
			qCount.setParameter("resultadoPublicadoRec", TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_RECONSIDERACAO);
			qCount.setParameter("resultadoPublicadoAnalise", TipoSituacaoAvaliacaoPrograma.RESULTADO_PUBLICADO_ANALISE);
			
			if (isNotEmpty(idPrograma))
				qCount.setParameter("idPrograma", idPrograma);
			
			if (isNotEmpty(nmPrograma))
				qCount.setParameter("nomePrograma", nmPrograma);
			
			if (isNotEmpty(idIes))
				qCount.setParameter("idIes", idIes);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea",idArea);
			
			if (isNotEmpty(idModalidade))
				qCount.setParameter("idModalidade", idModalidade);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> list = q.getResultList();
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		for(Object[] obj : list){
			int i = 0;
			
			FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
			ficha.inicializaDados();
			ficha.getPreenchimentoFicha().inicializaDados();
			
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			ficha.getPrograma().setId(parseLong(obj[i++]));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			resultado.add(ficha);
		}
		
		return resultado;
	}

	
}
