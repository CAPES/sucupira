package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

public class AcompanhamentoFichaAvaliacaoDao extends GenericDao {

	private final String QUERY_BASE = " SELECT area.ID_AREA_AVALIACAO AS idAreaAvaliacao, " +
									  "		   modalidade.ID_PROGRAMA_MODALIDADE AS idModalidade, " +
									  "		   periodo.ID_TP_AVALIACAO AS idTpAvaliacao," +
									  "		   periodo.ID_PERIODO_AVALIACAO AS idPeriodo, " +
									  "		   etapa.ID_ETAPA_AVALIACAO AS idEtapa, " +
									  "		   ficha.ID_FICHA_AVALIACAO AS idFicha, " +
									  "		   fichaArea.ID_FICHA_AREA_AVALIACAO AS idFichaArea, " +
									  "		   situacao.TP_SIT_FICHA_AREA_AVALIACAO AS idSituacaoFicha " +
									  " FROM PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea " +
									  "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao ON situacao.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO " +
									  "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaArea.ID_FICHA_AVALIACAO " +
									  "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
									  "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
									  "		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
									  "		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO ";
	
	public Map<AreaAvaliacao, 
				Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> findFichaProposta(long idPrograma, String nmPrograma, long idIes, 
				long idAreaAvaliacao, long idAreaConhecimento, long idModalidade, long idPeriodo, long idEtapa, long idCalendario, boolean emReconsideracao){
		
		boolean wherePrograma = !isEmpty(idPrograma);
		boolean whereNomePrograma = !isEmpty(nmPrograma);
		boolean whereIes = !isEmpty(idIes);
		boolean whereAreaAvaliacao = !isEmpty(idAreaAvaliacao);
		boolean whereAreaConhecimento = !isEmpty(idAreaConhecimento);
		boolean whereModalidade = !isEmpty(idModalidade);
		boolean wherePeriodo = !isEmpty(idPeriodo);
		boolean whereEtapa = !isEmpty(idEtapa);
		boolean whereCalendario = !isEmpty(idCalendario);
		
		String sql = " SELECT DISTINCT dadosPreenchimento.idAreaAvaliacao, " +
					 "		  COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1)," +
					 "		  COALESCE(fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA,0), " +
					 "		  proposta.ID_PROP_PROGRAMA, proposta.NR_SOLICITACAO, proposta.AN_SOLICITACAO," +
					 "		  situacaoProposta.ID_PROP_SITUACAO, tpSituacaoProposta.ID_PROP_TP_SITUACAO, tpSituacaoProposta.NM_PROP_TP_SITUACAO, " +
					 "		  programa.ID_PROGRAMA, COALESCE(programa.NM_PROGRAMA, proposta.NM_PROGRAMA) AS nomePrograma," +
					 "		  COALESCE(programa.CD_PROGRAMA_PPG, '') AS codigoPrograma," +
					 "		  ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA " +
					 " FROM ("+QUERY_BASE+") dadosPreenchimento " +
					 "	 JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = dadosPreenchimento.idAreaAvaliacao " +
					 "		AND clientela.ID_ETAPA_AVALIACAO = dadosPreenchimento.idEtapa "  +
					 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
					 "		AND proposta.ID_PROGRAMA_MODALIDADE = dadosPreenchimento.idModalidade " +
					 "		AND proposta.ID_AREA_AVALIACAO = dadosPreenchimento.idAreaAvaliacao " +
					 "	JOIN PPG_PCN.PROP_SITUACAO situacaoProposta ON situacaoProposta.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO " +
					 "	JOIN PPG_PCN.PROP_TP_SITUACAO tpSituacaoProposta ON tpSituacaoProposta.ID_PROP_TP_SITUACAO = situacaoProposta.ID_PROP_TP_SITUACAO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = proposta.ID_AREA_CONHECIMENTO " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA            = proposta.ID_PROGRAMA " +
					 "	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
					 "	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoFicha ON situacaoFicha.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " +
					 "	LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacaoFicha ON tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID = situacaoFicha.ID_TP_SITUACAO_FICHA_PREENCH " +
					 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " WHERE dadosPreenchimento.idSituacaoFicha = :chancelada " +
					 "	AND propostaIes.IN_IES_PRINCIPAL = :principal ";
		
		if (wherePrograma)
			sql += "	AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomePrograma)
			sql += "	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")
					+ "	OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")
					+ " OR "+SQLUtil.gerarLikeSemAcentos("proposta.NM_PROGRAMA", ":nmPrograma")+") ";
		
		if (whereIes)
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereAreaAvaliacao)
			sql += "	AND dadosPreenchimento.idAreaAvaliacao = :areaAvaliacao ";
		
		if (whereAreaConhecimento)
			sql += "	AND proposta.ID_AREA_CONHECIMENTO = :areaConhecimento ";
		
		if (whereModalidade)
			sql += "	AND proposta.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (wherePeriodo)
			sql += "	AND dadosPreenchimento.idPeriodo = :periodo ";
		
		if (whereEtapa)
			sql += "	AND dadosPreenchimento.idEtapa = :etapa ";
		
		if (whereCalendario)
			sql += "	AND proposta.ID_CALENDARIO_EVENTO = :calendario ";
		
		if (emReconsideracao)
			sql += "AND EXISTS ( SELECT 1 FROM PPG_PCN.PROP_SITUACAO sitAvaliacaoP WHERE sitAvaliacaoP.ID_PROP_TP_SITUACAO = :idPropTpSituacao " +
								"	AND sitAvaliacaoP.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA) ";
		
		sql += " ORDER BY dadosPreenchimento.idAreaAvaliacao,COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1),proposta.ID_PROP_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("principal", Boolean.TRUE);
		
		if (wherePrograma)
			q.setParameter("programa",idPrograma);
		
		if (whereNomePrograma)
			q.setParameter("nmPrograma",nmPrograma);
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaAvaliacao",idAreaAvaliacao);
		
		if (whereAreaConhecimento)
			q.setParameter("areaConhecimento",idAreaConhecimento);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (wherePeriodo)
			q.setParameter("periodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("etapa",idEtapa);
		
		if (whereCalendario)
			q.setParameter("calendario",idCalendario);
		
		if (emReconsideracao)
			q.setParameter("idPropTpSituacao", TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		
		List<Object[]> lista = q.getResultList();
		Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> resultado = new HashMap<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]));
			if (!resultado.containsKey(area))
				resultado.put(area, new HashMap<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>());
			
			TipoSituacaoFichaPreenchida situacao = new TipoSituacaoFichaPreenchida(parseLong(obj[i++]));
			if (!resultado.get(area).containsKey(situacao))
				resultado.get(area).put(situacao, new ArrayList<AbstractFichaAvaliacao>());
			
			FichaAvaliacaoProposta fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.setId(parseLong(obj[i++]));
			fichaProposta.setProposta(new PropostaPrograma(parseLong(obj[i++])));
			fichaProposta.getProposta().setNumero(parseLong(obj[i++]));
			fichaProposta.getProposta().setAno(parseLong(obj[i++]));
			fichaProposta.getProposta().setSituacao(new PropostaSituacao());
			fichaProposta.getProposta().getSituacao().setId(parseLong(obj[i++]));
			fichaProposta.getProposta().getSituacao().setTipo(new TipoSituacaoProposta(parseLong(obj[i++]), parseString(obj[i++])));
			
			fichaProposta.getProposta().setPrograma(new Programa(parseLong(obj[i++])));
			if (ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getPrograma())) {
				fichaProposta.getProposta().getPrograma().setNome(parseString(obj[i++]));
				fichaProposta.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			} else {
				fichaProposta.getProposta().setNomePrograma(parseString(obj[i++]));
				i++;
			}
			
			fichaProposta.getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			fichaProposta.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaProposta.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaProposta.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			resultado.get(area).get(situacao).add(fichaProposta);
			
		}
		
		return resultado;
	}
	
	public Map<AreaAvaliacao, 
		Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> findFichaProjeto(long idPrograma, String nmPrograma, long idIes, 
				long idAreaAvaliacao, long idAreaConhecimento, long idModalidade, long idPeriodo, long idEtapa, long idCalendario, boolean emReconsideracao){
		
		boolean wherePrograma = !isEmpty(idPrograma);
		boolean whereNomePrograma = !isEmpty(nmPrograma);
		boolean whereIes = !isEmpty(idIes);
		boolean whereAreaAvaliacao = !isEmpty(idAreaAvaliacao);
		boolean whereAreaConhecimento = !isEmpty(idAreaConhecimento);
		boolean whereModalidade = !isEmpty(idModalidade);
		boolean wherePeriodo = !isEmpty(idPeriodo);
		boolean whereEtapa = !isEmpty(idEtapa);
		boolean whereCalendario = !isEmpty(idCalendario);
		
		String sql = " SELECT DISTINCT dadosPreenchimento.idAreaAvaliacao, " +
				 "		  COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1)," +
				 "		  COALESCE(fichaProjeto.ID_FICHA_AVAL_MINTER_DINTER,0), " +
				 "		  projeto.ID_PROPOSTA_MINTER_DINTER, projeto.NR_PROP_MINTER_DINTER, projeto.AN_PROP_MINTER_DINTER, " +
				 "		  situacaoProjeto.ID_SITUACAO_PROP_MINTER_DINTER, tpSituacaoProjeto.ID_PROP_TP_SITUACAO, tpSituacaoProjeto.NM_PROP_TP_SITUACAO, " +
				 "		  programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
				 "		  ies.ID_INSTITUICAO_ENSINO as idIesP, ies.SG_INSTITUICAO_ENSINO as sgIesP, pessoaIes.NM_PESSOA as nmIesP, " +
				 "		  iesR.ID_INSTITUICAO_ENSINO as idIesR, iesR.SG_INSTITUICAO_ENSINO as sgIesR, pessoaIesR.NM_PESSOA as nmIesR " +
				 " FROM ("+QUERY_BASE+") dadosPreenchimento " +
				 "	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = dadosPreenchimento.idAreaAvaliacao " +
				 "		AND clientela.ID_ETAPA_AVALIACAO = dadosPreenchimento.idEtapa " +
				 "	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				 "	JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER        = entidade.ID_PROPOSTA_MINTER_DINTER " +
				 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
				 "		AND programa.ID_PROGRAMA_MODALIDADE = dadosPreenchimento.idModalidade " +
				 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL  " +
				 "		AND areaConhecimento.ID_AREA_AVALIACAO      = dadosPreenchimento.idAreaAvaliacao " +
				 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacaoProjeto ON situacaoProjeto.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
				 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacaoProjeto ON tpSituacaoProjeto.ID_PROP_TP_SITUACAO = situacaoProjeto.ID_PROP_TP_SITUACAO " +
				 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA " +
				 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON iesR.ID_INSTITUICAO_ENSINO = projeto.ID_IES_RECEPTORA " +
				 "	JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				 "	LEFT JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProjeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaProjeto.ID_PROPOSTA_MINTER_DINTER " +
				 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoFicha ON situacaoFicha.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " +
				 "	LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacaoFicha ON tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID = situacaoFicha.ID_TP_SITUACAO_FICHA_PREENCH " +
				 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				 " WHERE dadosPreenchimento.idSituacaoFicha = :chancelada ";
		
		if (wherePrograma)
			sql += "	AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomePrograma)
			sql += "	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")
					+ "	OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")+") ";
		
		if (whereIes)
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereAreaAvaliacao)
			sql += "	AND dadosPreenchimento.idAreaAvaliacao = :areaAvaliacao ";
		
		if (whereAreaConhecimento)
			sql += "	AND areaConhecimento.ID_AREA_CONHECIMENTO = :areaConhecimento ";
		
		if (whereModalidade)
			sql += "	AND programa.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (wherePeriodo)
			sql += "	AND dadosPreenchimento.idPeriodo = :periodo ";
		
		if (whereEtapa)
			sql += "	AND dadosPreenchimento.idEtapa = :etapa ";
		
		if (whereCalendario)
			sql += "	AND projeto.ID_CALENDARIO_EVENTO = :calendario ";
		
		if (emReconsideracao)
			sql += "	AND EXISTS ( SELECT 1 FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitAvaliacaoM WHERE sitAvaliacaoM.ID_PROP_TP_SITUACAO = :idPropTpSituacao " +
									"	AND sitAvaliacaoM.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER) ";
		
		sql += " ORDER BY dadosPreenchimento.idAreaAvaliacao,COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1),projeto.ID_PROPOSTA_MINTER_DINTER";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
		if (wherePrograma)
			q.setParameter("programa",idPrograma);
		
		if (whereNomePrograma)
			q.setParameter("nmPrograma",nmPrograma);
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaAvaliacao",idAreaAvaliacao);
		
		if (whereAreaConhecimento)
			q.setParameter("areaConhecimento",idAreaConhecimento);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (wherePeriodo)
			q.setParameter("periodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("etapa",idEtapa);
		
		if (whereCalendario)
			q.setParameter("calendario",idCalendario);
		
		if (emReconsideracao)
			q.setParameter("idPropTpSituacao", TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		
		List<Object[]> lista = q.getResultList();
		Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> resultado = new HashMap<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]));
			if (!resultado.containsKey(area))
				resultado.put(area, new HashMap<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>());
			
			TipoSituacaoFichaPreenchida situacao = new TipoSituacaoFichaPreenchida(parseLong(obj[i++]));
			if (!resultado.get(area).containsKey(situacao))
				resultado.get(area).put(situacao, new ArrayList<AbstractFichaAvaliacao>());
			
			FichaAvaliacaoMinterDinter fichaProjeto = new FichaAvaliacaoMinterDinter();
			fichaProjeto.setId(parseLong(obj[i++]));
			fichaProjeto.setProposta(new PropostaMinterDinter(parseLong(obj[i++])));
			fichaProjeto.getProposta().setNumeroProposta(parseLong(obj[i++]));
			fichaProjeto.getProposta().setAnoProposta(parseLong(obj[i++]));
			fichaProjeto.getProposta().setSituacao(new PropostaSituacaoMinterDinter());
			fichaProjeto.getProposta().getSituacao().setId(parseLong(obj[i++]));
			fichaProjeto.getProposta().getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++]), parseString(obj[i++])));
			
			fichaProjeto.getProposta().setPrograma(new Programa(parseLong(obj[i++])));
			fichaProjeto.getProposta().getPrograma().setNome(parseString(obj[i++]));
			fichaProjeto.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			
			fichaProjeto.getProposta().setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaProjeto.getProposta().getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaProjeto.getProposta().getIesPromotora().setNmPessoa(parseString(obj[i++]));
			
			fichaProjeto.getProposta().setIesReceptora(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaProjeto.getProposta().getIesReceptora().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaProjeto.getProposta().getIesReceptora().setNmPessoa(parseString(obj[i++]));
			
			resultado.get(area).get(situacao).add(fichaProjeto);
		}
		
		return resultado;
	}
	
	public Map<AreaAvaliacao, 
		Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> findFichaPrograma(long idPrograma, String nmPrograma, long idIes, 
				long idAreaAvaliacao, long idAreaConhecimento, long idModalidade, long idPeriodo, long idEtapa, boolean emReconsideracao){
		
		boolean wherePrograma = !isEmpty(idPrograma);
		boolean whereNomePrograma = !isEmpty(nmPrograma);
		boolean whereIes = !isEmpty(idIes);
		boolean whereAreaAvaliacao = !isEmpty(idAreaAvaliacao);
		boolean whereAreaConhecimento = !isEmpty(idAreaConhecimento);
		boolean whereModalidade = !isEmpty(idModalidade);
		boolean wherePeriodo = !isEmpty(idPeriodo);
		boolean whereEtapa = !isEmpty(idEtapa);
		
		String sql = " SELECT DISTINCT dadosPreenchimento.idAreaAvaliacao, " +
				 "		  COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1)," +
				 "		  COALESCE(fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA,0), " +
				 "		  avaliacao.ID_AVALIACAO_PROGRAMA, " +
				 "		  situacaoAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAvaliacao.ID_TP_SITUACAO_AVAL_PROG, tpSituacaoAvaliacao.DS_TP_SITUACAO_AVAL_PROG, " +
				 "		  programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
				 "		  ies.ID_INSTITUICAO_ENSINO as idIesP, ies.SG_INSTITUICAO_ENSINO as sgIesP, pessoaIes.NM_PESSOA as nmIesP, " +
				 "		  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				 " FROM ("+QUERY_BASE+") dadosPreenchimento " +
				/*"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = dadosPreenchimento.idAreaAvaliacao " +
				 "		AND clientela.ID_ETAPA_AVALIACAO = dadosPreenchimento.idEtapa " +
				 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = entidade.ID_PROGRAMA " +
				 "		AND avaliacao.ID_PERIODO_AVALIACAO = dadosPreenchimento.idPeriodo " +
				 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA " +
				 "		AND programa.ID_PROGRAMA_MODALIDADE = dadosPreenchimento.idModalidade " +
				 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL  " +
				 "		AND areaConhecimento.ID_AREA_AVALIACAO      = dadosPreenchimento.idAreaAvaliacao " +
				 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAvaliacao ON situacaoAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
				 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAvaliacao ON tpSituacaoAvaliacao.ID_TP_SITUACAO_AVAL_PROG = situacaoAvaliacao.ID_TP_SITUACAO_AVAL_PROG " +
				 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
				 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				 "	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
				 "           and preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA "+
				 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoFicha ON situacaoFicha.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " +
				 "	LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacaoFicha ON tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID = situacaoFicha.ID_TP_SITUACAO_FICHA_PREENCH " +
				 "	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +*/
				 "  JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PERIODO_AVALIACAO = dadosPreenchimento.idPeriodo  " +
				"	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA  " +
				"			AND programa.ID_PROGRAMA_MODALIDADE = dadosPreenchimento.idModalidade  " +
				"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL  " +
				"			AND areaConhecimento.ID_AREA_AVALIACAO = dadosPreenchimento.idAreaAvaliacao  " +
				"	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAvaliacao ON situacaoAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA  " +
				"	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAvaliacao ON tpSituacaoAvaliacao.ID_TP_SITUACAO_AVAL_PROG = situacaoAvaliacao.ID_TP_SITUACAO_AVAL_PROG  " +
				"	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA  " +
				"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO  " +
				"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  " +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_PROGRAMA = avaliacao.ID_PROGRAMA  " +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AREA_AVALIACAO = dadosPreenchimento.idFichaArea  " +
				"			and preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA  " +
				"	LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoFicha ON situacaoFicha.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA  " +
				"	LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacaoFicha ON tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID = situacaoFicha.ID_TP_SITUACAO_FICHA_PREENCH  " +
				"	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA  " +
				" WHERE dadosPreenchimento.idSituacaoFicha = :chancelada " +
				"	AND programaIes.IN_IES_PRINCIPAL = :principal ";
		
		if (wherePrograma)
			sql += "	AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomePrograma)
			sql += "	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")
					+ "	OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")+") ";
		
		if (whereIes)
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereAreaAvaliacao)
			sql += "	AND dadosPreenchimento.idAreaAvaliacao = :areaAvaliacao ";
		
		if (whereAreaConhecimento)
			sql += "	AND areaConhecimento.ID_AREA_CONHECIMENTO = :areaConhecimento ";
		
		if (whereModalidade)
			sql += "	AND programa.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (wherePeriodo)
			sql += "	AND dadosPreenchimento.idPeriodo = :periodo ";
		
		if (whereEtapa)
			sql += "	AND dadosPreenchimento.idEtapa = :etapa ";
		
		if (emReconsideracao)
			sql += " AND EXISTS ( SELECT 1 FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAvaliacaoP WHERE sitAvaliacaoP.ID_TP_SITUACAO_AVAL_PROG = :idTpSituacaoAvalProg " +
					"	AND sitAvaliacaoP.ID_AVALIACAO_PROGRAMA = avaliacao.ID_AVALIACAO_PROGRAMA ) ";
		
		sql += " ORDER BY dadosPreenchimento.idAreaAvaliacao,COALESCE(tpSituacaoFicha.ID_TP_SITUACAO_FICHA_PREENCHID,1),avaliacao.ID_AVALIACAO_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("principal", Boolean.TRUE);
		
		if (wherePrograma)
			q.setParameter("programa",idPrograma);
		
		if (whereNomePrograma)
			q.setParameter("nmPrograma",nmPrograma);
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaAvaliacao",idAreaAvaliacao);
		
		if (whereAreaConhecimento)
			q.setParameter("areaConhecimento",idAreaConhecimento);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (wherePeriodo)
			q.setParameter("periodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("etapa",idEtapa);
		
		if (emReconsideracao)
			q.setParameter("idTpSituacaoAvalProg", TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
		
		List<Object[]> lista = q.getResultList();
		Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> resultado = new HashMap<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]));
			if (!resultado.containsKey(area))
				resultado.put(area, new HashMap<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>());
			
			TipoSituacaoFichaPreenchida situacao = new TipoSituacaoFichaPreenchida(parseLong(obj[i++]));
			if (!resultado.get(area).containsKey(situacao))
				resultado.get(area).put(situacao, new ArrayList<AbstractFichaAvaliacao>());
			
			FichaAvaliacaoPrograma fichaPrograma = new FichaAvaliacaoPrograma();
			fichaPrograma.setId(parseLong(obj[i++]));
			fichaPrograma.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			fichaPrograma.getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			fichaPrograma.getAvaliacaoPrograma().getSituacao().setId(parseLong(obj[i++]));
			fichaPrograma.getAvaliacaoPrograma().getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			fichaPrograma.getAvaliacaoPrograma().setPrograma(new Programa(parseLong(obj[i++])));
			fichaPrograma.getAvaliacaoPrograma().getPrograma().setNome(parseString(obj[i++]));
			fichaPrograma.getAvaliacaoPrograma().getPrograma().setCodigo(parseString(obj[i++]));
			
			fichaPrograma.getAvaliacaoPrograma().getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaPrograma.getAvaliacaoPrograma().getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaPrograma.getAvaliacaoPrograma().getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			fichaPrograma.setPrograma(fichaPrograma.getAvaliacaoPrograma().getPrograma());
			
			fichaPrograma.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaPrograma.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			
			resultado.get(area).get(situacao).add(fichaPrograma);
		}
		
		return resultado;
	}
}