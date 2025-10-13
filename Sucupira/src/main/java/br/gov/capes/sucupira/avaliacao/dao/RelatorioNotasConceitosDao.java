package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.helper.RelatorioConceitoDto;

public class RelatorioNotasConceitosDao extends GenericDao {

	private final String QUERY_BASE = " SELECT fa.ID_FICHA_AVALIACAO as ID_FICHA," +
									  "		   fa.NM_FICHA_AVALIACAO as NM_FICHA," +
									  "		   fp.ID_FICHA_AVALIACAO_PREENCHIDA as ID_PREENCHIMENTO," +
									  "		   fp.IN_APROVADA as APROVADO_MESTRADO," +
									  "		   fp.VL_NOTA_MESTRADO as NOTA_MESTRADO," +
									  "		   fp.IN_APROVADA_CTC as APROVADO_MESTRADO_CTC," +
									  "		   fp.VL_NOTA_CTC as NOTA_MESTRADO_CTC, " +
									  "		   fp.IN_APROVADA_DOUTORADO as APROVADO_DOUTORADO," +
									  "		   fp.VL_NOTA_DOUTORADO as NOTA_DOUTORADO," +
									  "		   fp.IN_APROVADA_DOUTORADO_CTC as APROVADO_DOUTORADO_CTC," +
									  "		   fp.VL_NOTA_DOUTORADO_CTC as NOTA_DOUTORADO_CTC, " +
									  "		   rec.ID_RECONSIDERACAO as ID_RECONSIDERACAO, " +
									  "		   rec.IN_APROVADA_MESTRADO as APROVADO_MESTRADO_REC, " +
									  "		   rec.VL_NOTA_MESTRADO as NOTA_MESTRADO_REC, " +
									  "		   rec.IN_APROVADA_MESTRADO_CTC as APROVADO_MESTRADO_CTC_REC, " +
									  "		   rec.VL_NOTA_MESTRADO_CTC as NOTA_MESTRADO_CTC_REC, " +
									  "		   rec.IN_APROVADA_DOUTORADO as APROVADO_DOUTORADO_REC, " +
									  "		   rec.VL_NOTA_DOUTORADO as NOTA_DOUTORADO_REC, " +
									  "		   rec.IN_APROVADA_DOUTORADO_CTC as APROVADO_DOUTORADO_CTC_REC, " +
									  "		   rec.VL_NOTA_DOUTORADO_CTC as NOTA_DOUTORADO_CTC_REC, " +
									  "		   qfa.ID_QUESITO_FICHA_AVALIACAO as ID_QUESITO," +
									  "		   conceito.NM_ITEM_GRUPO_CONCEITO as VALOR_QUESITO," +
									  "		   conceitoRec.NM_ITEM_GRUPO_CONCEITO as VALOR_QUESITO_REC, " + 
									  "		   iqf.ID_ITEM_QUESITO_FICHA as ID_ITEM_QUESITO," +
									  "		   conceitoItem.NM_ITEM_GRUPO_CONCEITO as VALOR_ITEM_QUESITO," +
									  "		   conceitoItemRec.NM_ITEM_GRUPO_CONCEITO as VALOR_ITEM_QUESITO_REC ," +
									  "		   pa.ID_PERIODO_AVALIACAO as ID_PERIODO," +
									  "		   pa.ID_TP_AVALIACAO as ID_TIPO_AVALIACAO," +
									  "		   pa.NM_PERIODO_AVALIACAO as NM_PERIODO," +
									  "		   ea.ID_ETAPA_AVALIACAO as ID_ETAPA," +
									  "		   ea.NM_ETAPA_AVALIACAO as NM_ETAPA," +
									  "		   tpSituacao.ID_TP_SITUACAO_FICHA_PREENCHID as ID_SITUACAO_FICHA, " +
									  "		   tpSituacao.DS_TP_SITUACAO_FICHA_PREENCHID as NM_SITUACAO_FICHA " +
									   " FROM ppg_avaliacao.FICHA_AVALIACAO_PREENCHIDA fp  " +
									   "	join PPG_AVALIACAO.FICHA_AVALIACAO fa on fa.ID_FICHA_AVALIACAO = fp.ID_FICHA_AVALIACAO " +
									   "	join ppg_avaliacao.ETAPA_AVALIACAO ea on ea.ID_ETAPA_AVALIACAO = fa.ID_ETAPA_AVALIACAO " +
									   "	join ppg_avaliacao.PERIODO_AVALIACAO pa on pa.ID_PERIODO_AVALIACAO = ea.ID_PERIODO_AVALIACAO " +
									   "	join PPG_AVALIACAO.FICHA_PREENCHIDA_QUESITO fpq on fpq.ID_FICHA_AVALIACAO_PREENCHIDA = fp.ID_FICHA_AVALIACAO_PREENCHIDA " +
									   "	JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO qfa ON qfa.ID_QUESITO_FICHA_AVALIACAO = fpq.ID_QUESITO_FICHA_AVALIACAO " +
									   "	JOIN PPG_AVALIACAO.FICHA_PREENC_ITEM_QUESITO fpiq ON fpiq.ID_FICHA_PREENCHIDA_QUESITO = fpq.ID_FICHA_PREENCHIDA_QUESITO" +
									   "	JOIN PPG_AVALIACAO.ITEM_QUESITO_FICHA iqf ON iqf.ID_ITEM_QUESITO_FICHA = fpiq.ID_ITEM_QUESITO_FICHA" +
									   "	LEFT join PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoItem on conceitoItem.ID_ITEM_GRUPO_CONCEITO = fpiq.ID_ITEM_GRUPO_CONCEITO" +
									   "	LEFT join PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceito on conceito.ID_ITEM_GRUPO_CONCEITO = fpq.ID_ITEM_GRUPO_CONCEITO " +
									   "	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacao ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = fp.ID_SITUACAO_FICHA_PREENCHIDA " +
									   "	JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSituacao ON tpSituacao.ID_TP_SITUACAO_FICHA_PREENCHID = situacao.ID_TP_SITUACAO_FICHA_PREENCH " +
									   " 	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO rec ON rec.ID_FICHA_AVALIACAO_PREENCHIDA = fp.ID_FICHA_AVALIACAO_PREENCHIDA " +
									   " 	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoItemRec ON conceitoItemRec.ID_ITEM_GRUPO_CONCEITO = fpiq.ID_CONCEITO_RECONSIDERACAO " +
									   " 	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoRec ON conceitoRec.ID_ITEM_GRUPO_CONCEITO = fpq.ID_CONCEITO_RECONSIDERACAO ";
	
	public List<RelatorioConceitoDto> findCursosNovos(long idFichaAvaliacao, long idPeriodo, long idEtapaAvaliacao,
			List<Long> areasAvaliacaoSelecionadas, long idModalidadePrograma, String programa, long idIes, 
			long nrProposta, long ano, long idGrauAcademico){
		
		boolean wherePeriodo = isNotEmpty(idPeriodo);
		boolean whereEtapa = isNotEmpty(idEtapaAvaliacao);
		boolean whereModaliade = isNotEmpty(idModalidadePrograma);
		boolean wherePrograma = isNotEmpty(programa);
		boolean whereIes = isNotEmpty(idIes);
		boolean whereAno = isNotEmpty(ano);
		boolean whereNumero = isNotEmpty(nrProposta);
		boolean whereGrau = isNotEmpty(idGrauAcademico);
		
		String sql = " SELECT proposta.ID_PROP_PROGRAMA," +
					 "		  proposta.NR_SOLICITACAO, " +
					 "		  proposta.AN_SOLICITACAO, " +
					 "		  pessoa.NM_PESSOA as IES, " +
					 "		  ies.sg_instituicao_ensino as siglaIes, " +
					 "		  av.NM_AREA_AVALIACAO as nomeAreAvaliacao, " +
					 "		  COALESCE(proposta.NM_PROGRAMA,prog.NM_PROGRAMA), " +
					 "		  COALESCE(prog.CD_PROGRAMA_PPG,''), " +
					 "		  modalidade.NM_PROGRAMA_MODALIDADE," +
					 "		  (" +
					 "			SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/') WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)" +
					 "			FROM PPG_PCN.PROP_CURSO propCurso " +
					 "			JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO" +
					 "			WHERE propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
					 "		  ) as NM_NIVEL," +
					 "		  tpSituacao.NM_PROP_TP_SITUACAO," +
					 "		  dadosAvaliacao.NM_FICHA , " +
					 "		  dadosAvaliacao.NM_PERIODO , " +
					 "		  dadosAvaliacao.NM_ETAPA, " +
					 "		  dadosAvaliacao.NM_SITUACAO_FICHA, " +
					 "		  dadosAvaliacao.APROVADO_MESTRADO, " +
					 "		  dadosAvaliacao.NOTA_MESTRADO, " +
					 "		  dadosAvaliacao.APROVADO_MESTRADO_CTC, " +
					 "		  dadosAvaliacao.NOTA_MESTRADO_CTC, " +
					 "		  dadosAvaliacao.APROVADO_DOUTORADO, " +
					 "		  dadosAvaliacao.NOTA_DOUTORADO, " +
					 "		  dadosAvaliacao.APROVADO_DOUTORADO_CTC, " +
					 "		  dadosAvaliacao.NOTA_DOUTORADO_CTC, " +
					 "		  dadosAvaliacao.ID_QUESITO, " +
					 "		  dadosAvaliacao.VALOR_QUESITO, " +
					 "		  dadosAvaliacao.ID_ITEM_QUESITO, " +
					 "		  dadosAvaliacao.VALOR_ITEM_QUESITO " +
					 " FROM ("+ QUERY_BASE +") dadosAvaliacao " +
					 "	join PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fpp on fpp.ID_FICHA_AVALIACAO_PREENCHIDA = dadosAvaliacao.ID_PREENCHIMENTO" +
					 "	join PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = fpp.ID_PROP_PROGRAMA " +
					 "	JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO" +
					 "	JOIN PPG_PCN.PROP_TP_SITUACAO tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO" +
					 "	JOIN PPG_PCN.PROP_PROGRAMA_IES pIes ON pIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
					 "	join CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
					 "	join corporativo.pessoa pessoa on pessoa.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = proposta.ID_PROGRAMA" +
					 "	join corporativo.AREA_AVALIACAO av on av.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO" +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					 "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO " +
					 " WHERE pIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND dadosAvaliacao.ID_TIPO_AVALIACAO = :avaliacaoCursosNovos " +
					 "	AND dadosAvaliacao.ID_FICHA = :idFicha ";
		
		if (ValidatorUtil.isNotEmpty(areasAvaliacaoSelecionadas))
			sql += " AND "+SQLUtil.gerarStringIn("av.ID_AREA_AVALIACAO", areasAvaliacaoSelecionadas);
		
		if (wherePeriodo)
			sql += " AND dadosAvaliacao.ID_PERIODO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND dadosAvaliacao.ID_ETAPA = :idEtapa ";
		
		if (whereModaliade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (whereAno)
			sql += " AND proposta.AN_SOLICITACAO = :ano ";
		
		if (whereNumero)
			sql += " AND proposta.NR_SOLICITACAO = :numero ";
		
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (whereGrau)
			sql += " AND grau.ID_GRAU_ACADEMICO = :idNivel ";
		
		if (wherePrograma)
			sql += " AND (("+SQLUtil.gerarLikeSemAcentos("prog.NM_PROGRAMA", ":nomePrograma")+" OR "+SQLUtil.gerarLikeSemAcentos("prog.CD_PROGRAMA_PPG", ":nomePrograma")+") " +
					"		OR ("+SQLUtil.gerarLikeSemAcentos("proposta.NM_PROGRAMA", ":nomePrograma")+"))";
		
		sql += " ORDER BY proposta.NR_SOLICITACAO ASC, proposta.AN_SOLICITACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("avaliacaoCursosNovos", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idFicha", idFichaAvaliacao);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("idEtapa",idEtapaAvaliacao);
		
		if (whereModaliade)
			q.setParameter("idModalidade",idModalidadePrograma);
		
		if (whereAno)
			q.setParameter("ano",ano);

		if (whereNumero)
			q.setParameter("numero",nrProposta);
		
		if (whereIes)
			q.setParameter("idIes",idIes);
		
		if (whereGrau)
			q.setParameter("idNivel",idGrauAcademico);
		
		if (wherePrograma)
			q.setParameter("nomePrograma",programa);
		
		List<Object[]> lista = q.getResultList();
		List<RelatorioConceitoDto> resultado = new ArrayList<RelatorioConceitoDto>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			RelatorioConceitoDto relat = new RelatorioConceitoDto();
			relat.setIdProposta(parseLong(obj[i++]));
			relat.setNrProposta(parseLong(obj[i++]));
			relat.setAnoProposta(parseLong(obj[i++]));
			relat.setNomeIes((String)obj[i++]);
			relat.setSiglaIes((String) obj[i++]);
			relat.setNomeAreaAvaliacao((String) obj [i++]);
			relat.setNomePrograma((String)obj[i++]);
			relat.setCdPrograma(parseString(obj[i++]));
			relat.setModalidade((String) obj [i++]);
			relat.setNivel(parseString(obj[i++]));
			relat.setSituacaoAvaliacao(parseString(obj[i++]));
			
			relat.setNomeFicha(parseString(obj[i++]));
			relat.setPeriodoAvaliacao((String) obj [i++]);
			relat.setNomeEtapaAvaliacao((String)obj[i++]);
			relat.setSituacaoFicha(parseString(obj[i++]));
			relat.setAprovadoMestrado(parseBoolean(obj[i++]));
			relat.setNotaMestrado(parseLong(obj[i++]));
			relat.setAprovadoMestradoCTC(parseBoolean(obj[i++]));
			relat.setNotaMestradoCtcEs(parseLong(obj[i++]));
			relat.setAprovadoDoutorado(parseBoolean(obj[i++]));
			relat.setNotaDoutorado(parseLong(obj[i++]));
			relat.setAprovadoDoutoradoCTC(parseBoolean(obj[i++]));
			relat.setNotaDoutoradoCtc(parseLong(obj[i++]));

			Long idQuesito = parseLong(obj[i++]);
			String vlQuesito = parseString(obj[i++]);
			Long idItem = parseLong(obj[i++]);
			String vlItem = parseString(obj[i++]);
			
			Map<Long,String> quesitos = new HashMap<Long, String>();
			quesitos.put(idQuesito, vlQuesito);
			
			Map<Long,String> itens = new HashMap<Long, String>();
			itens.put(idItem, vlItem);
			
			relat.setPreenchimentoQuesito(quesitos);
			relat.setPreenchimentoItemQuesito(itens);
			if (!resultado.contains(relat)){
				resultado.add(relat);				
			} else {
				int index = resultado.indexOf(relat);
				
				if (!resultado.get(index).getPreenchimentoQuesito().containsKey(idQuesito))
					resultado.get(index).getPreenchimentoQuesito().put(idQuesito, vlQuesito);
				
				if (!resultado.get(index).getPreenchimentoItemQuesito().containsKey(idItem))
					resultado.get(index).getPreenchimentoItemQuesito().put(idItem, vlItem);
			}
			
		}
		
		return resultado;
	}
	
	public List<RelatorioConceitoDto> findMinterDinter(long idFichaAvaliacao, long idPeriodo, long idEtapaAvaliacao,
			List<Long> areasAvaliacaoSelecionadas, long idModalidadePrograma, String programa, long idIesPromotora, 
			long nrProposta, long ano, long idTipoProjeto){
		
		boolean wherePeriodo = isNotEmpty(idPeriodo);
		boolean whereEtapa = isNotEmpty(idEtapaAvaliacao);
		boolean whereModaliade = isNotEmpty(idModalidadePrograma);
		boolean wherePrograma = isNotEmpty(programa);
		boolean whereIes = isNotEmpty(idIesPromotora);
		boolean whereNumeroAno = isNotEmpty(nrProposta) && isNotEmpty(ano);
		boolean whereTipoProjeto = isNotEmpty(idTipoProjeto);
		
		String sql = "SELECT  projeto.ID_PROPOSTA_MINTER_DINTER, " +
					 "		  projeto.NR_PROP_MINTER_DINTER, " +
					 "		  projeto.AN_PROP_MINTER_DINTER, " +
					 "		  pessoa.NM_PESSOA as IES, " +
					 "		  ies.sg_instituicao_ensino as siglaIes," +
					 "		  av.NM_AREA_AVALIACAO as nomeAreAvaliacao, " +
					 "		  prog.NM_PROGRAMA, " +
					 "		  prog.CD_PROGRAMA_PPG, " +
					 "		  modalidade.NM_PROGRAMA_MODALIDADE, " +
					 "		  grau.ID_TIPO_MINTER_DINTER," +
					 "		  grau.DS_TIPO_MINTER_DINTER," +
					 "		  tpSituacao.NM_PROP_TP_SITUACAO, " +
					 "		  dadosAvaliacao.NM_FICHA , " +
					 "		  dadosAvaliacao.NM_PERIODO , " +
					 "		  dadosAvaliacao.NM_ETAPA, " +
					 "		  dadosAvaliacao.NM_SITUACAO_FICHA, " +
					 "		  dadosAvaliacao.APROVADO_MESTRADO, " +
					 "		  dadosAvaliacao.APROVADO_DOUTORADO, " +
					 "        dadosAvaliacao.ID_RECONSIDERACAO, " +
					 "		  dadosAvaliacao.ID_QUESITO," +
					 "		  dadosAvaliacao.VALOR_QUESITO," +
					 "		  dadosAvaliacao.ID_ITEM_QUESITO," +
					 "		  dadosAvaliacao.VALOR_ITEM_QUESITO, " +
					 "        dadosAvaliacao.VALOR_QUESITO_REC,  " +
					 "	      dadosAvaliacao.VALOR_ITEM_QUESITO_REC, " +
					 "        dadosAvaliacao.APROVADO_DOUTORADO_REC, " +  
					 "	      dadosAvaliacao.APROVADO_MESTRADO_REC, " + 
					 "	      dadosAvaliacao.APROVADO_DOUTORADO_CTC_REC, " +
					 "	      dadosAvaliacao.APROVADO_MESTRADO_CTC_REC "   +
					 " FROM ("+QUERY_BASE+") dadosAvaliacao " +
					 "	join PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fpp on fpp.ID_FICHA_AVALIACAO_PREENCHIDA = dadosAvaliacao.ID_PREENCHIMENTO " +
					 "	join PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto on projeto.ID_PROPOSTA_MINTER_DINTER = fpp.ID_PROPOSTA_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = projeto.ID_SITUACAO_PROP_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " +
					 "	join CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA " +
					 "	join corporativo.pessoa pessoa on pessoa.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = projeto.ID_PROGRAMA " +
					 "	join PPG_GESTAO.TIPO_MINTER_DINTER grau on grau.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER " +
					 "	join CORPORATIVO.AREA_CONHECIMENTO ac on ac.ID_AREA_CONHECIMENTO = prog.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	join corporativo.AREA_AVALIACAO av on av.ID_AREA_AVALIACAO = ac.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = prog.ID_PROGRAMA_MODALIDADE " +
					 " WHERE dadosAvaliacao.ID_TIPO_AVALIACAO = :avaliacaoMinterDinter "+
					 "	AND dadosAvaliacao.ID_FICHA = :idFicha ";
		
		if (ValidatorUtil.isNotEmpty(areasAvaliacaoSelecionadas))
			sql += " AND "+SQLUtil.gerarStringIn("av.ID_AREA_AVALIACAO", areasAvaliacaoSelecionadas);
		
		if (wherePeriodo)
			sql += " AND dadosAvaliacao.ID_PERIODO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND dadosAvaliacao.ID_ETAPA = :idEtapa ";
		
		if (whereModaliade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (whereNumeroAno)
			sql += " AND projeto.NR_PROP_MINTER_DINTER = :numero " +
					" AND projeto.AN_PROP_MINTER_DINTER = :ano ";
		
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (whereTipoProjeto)
			sql += " AND grau.ID_TIPO_MINTER_DINTER = :idTipo ";
		
		if (wherePrograma)
			sql += " AND ("+SQLUtil.gerarLikeSemAcentos("prog.NM_PROGRAMA", ":nomePrograma")+" OR "+SQLUtil.gerarLikeSemAcentos("prog.CD_PROGRAMA_PPG", ":nomePrograma")+")";
		
		sql += " ORDER BY projeto.NR_PROP_MINTER_DINTER ASC, projeto.AN_PROP_MINTER_DINTER ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("avaliacaoMinterDinter", TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		q.setParameter("idFicha", idFichaAvaliacao);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("idEtapa",idEtapaAvaliacao);
		
		if (whereModaliade)
			q.setParameter("idModalidade",idModalidadePrograma);
		
		if (whereNumeroAno){
			q.setParameter("numero",nrProposta);
			q.setParameter("ano",ano);
		}
		
		if (whereIes)
			q.setParameter("idIes",idIesPromotora);
		
		if (whereTipoProjeto)
			q.setParameter("idTipo",idTipoProjeto);
		
		if (wherePrograma)
			q.setParameter("nomePrograma",programa);
		
		List<Object[]> lista = q.getResultList();
		List<RelatorioConceitoDto> resultado = new ArrayList<RelatorioConceitoDto>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			RelatorioConceitoDto relat = new RelatorioConceitoDto();
			relat.setIdProposta(parseLong(obj[i++]));
			relat.setNrProposta(parseLong(obj[i++]));
			relat.setAnoProposta(parseLong(obj[i++]));
			relat.setNomeIes((String)obj[i++]);
			relat.setSiglaIes((String) obj[i++]);
			relat.setNomeAreaAvaliacao((String) obj [i++]);
			relat.setNomePrograma((String)obj[i++]);
			relat.setCdPrograma(parseString(obj[i++]));
			relat.setModalidade((String) obj [i++]);
			relat.setIdTipoMinterDinter(parseLong(obj[i++]));
			relat.setNivel(parseString(obj[i++]));
			relat.setSituacaoAvaliacao(parseString(obj[i++]));
			
			relat.setNomeFicha(parseString(obj[i++]));
			relat.setPeriodoAvaliacao((String) obj [i++]);
			relat.setNomeEtapaAvaliacao((String)obj[i++]);
			relat.setSituacaoFicha(parseString(obj[i++]));
			relat.setAprovadoMestrado(parseBoolean(obj[i++]));
			relat.setAprovadoDoutorado(parseBoolean(obj[i++]));
			relat.setIdReconsideracao(parseLong(obj[i++]));
			
			Long idQuesito = parseLong(obj[i++]);
			String vlQuesito = parseString(obj[i++]);
			Long idItem = parseLong(obj[i++]);
			String vlItem = parseString(obj[i++]);
			String vlQuesitoRec = parseString(obj[i++]);
			String vlItemRec = parseString(obj[i++]);
			relat.setAprovadoDoutoradoRecon(parseBoolean(obj[i++]));
			relat.setAprovadoMestradoRecon(parseBoolean(obj[i++]));
			relat.setAprovadoDoutoradoCTCRecon(parseBoolean(obj[i++]));
			relat.setAprovadoMestradoCTCRecon(parseBoolean(obj[i++]));
			
			Map<Long,String> quesitos = new HashMap<Long, String>();
			quesitos.put(idQuesito, vlQuesito);
			
			Map<Long,String> itens = new HashMap<Long, String>();
			itens.put(idItem, vlItem);
			
			Map<Long,String> quesitosRec = new HashMap<Long, String>();
			quesitosRec.put(idQuesito, vlQuesitoRec);
			
			Map<Long,String> itensRec = new HashMap<Long, String>();
			itensRec.put(idItem, vlItemRec);
			
			relat.setPreenchimentoQuesito(quesitos);
			relat.setPreenchimentoItemQuesito(itens);
			relat.setPreenchimentoQuesitoRecon(quesitosRec);
			relat.setPreenchimentoItemQuesitoRecon(itensRec);
			
			if (!resultado.contains(relat)){
				resultado.add(relat);				
			} else {
				int index = resultado.indexOf(relat);
				
				if (!resultado.get(index).getPreenchimentoQuesito().containsKey(idQuesito))
					resultado.get(index).getPreenchimentoQuesito().put(idQuesito, vlQuesito);
				    resultado.get(index).getPreenchimentoQuesitoRecon().put(idQuesito, vlQuesitoRec);
				
				if (!resultado.get(index).getPreenchimentoItemQuesito().containsKey(idItem))
					resultado.get(index).getPreenchimentoItemQuesito().put(idItem, vlItem);
				    resultado.get(index).getPreenchimentoItemQuesitoRecon().put(idItem, vlItemRec);
				
			}
			
		}
		
		return resultado;
	}
	
	public List<RelatorioConceitoDto> findProgramas(long idFichaAvaliacao, long idPeriodo, long idEtapaAvaliacao,
			List<Long> areasAvaliacaoSelecionadas, long idModalidadePrograma, String programa, long idIes){
		
		boolean wherePeriodo = isNotEmpty(idPeriodo);
		boolean whereEtapa = isNotEmpty(idEtapaAvaliacao);
		boolean whereModaliade = isNotEmpty(idModalidadePrograma);
		boolean wherePrograma = isNotEmpty(programa);
		boolean whereIes = isNotEmpty(idIes);
		
		String sql = "SELECT  programa.ID_PROGRAMA," +
				 "		  pessoa.NM_PESSOA as IES, " +
				 "		  ies.sg_instituicao_ensino as siglaIes," +
				 "		  av.NM_AREA_AVALIACAO as nomeAreAvaliacao, " +
				 "  	  colegio.nm_colegio,"+
				 " 		  nivel.id_grau_academico, " +
				 "		  programa.NM_PROGRAMA, " +
				 "		  programa.CD_PROGRAMA_PPG, " +
				 "		  (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA), " +
				 "		  modalidade.NM_PROGRAMA_MODALIDADE, " +
				 "		  tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, " +
				 "		  dadosAvaliacao.NM_FICHA , " +
				 "		  dadosAvaliacao.NM_PERIODO , " +
				 "		  dadosAvaliacao.NM_ETAPA, " +
				 "		  dadosAvaliacao.NM_SITUACAO_FICHA, " +
				 "		  dadosAvaliacao.APROVADO_MESTRADO, " +
				 "		  dadosAvaliacao.NOTA_MESTRADO, " +
				 "		  dadosAvaliacao.APROVADO_MESTRADO_CTC, " +
				 "		  dadosAvaliacao.NOTA_MESTRADO_CTC, " +
				 "		  dadosAvaliacao.APROVADO_DOUTORADO, " +
				 "		  dadosAvaliacao.NOTA_DOUTORADO, " +
				 "		  dadosAvaliacao.APROVADO_DOUTORADO_CTC, " +
				 "		  dadosAvaliacao.NOTA_DOUTORADO_CTC, " +
				 "		  dadosAvaliacao.ID_RECONSIDERACAO, " +
				 "		  dadosAvaliacao.APROVADO_MESTRADO_REC, " +
				 "		  dadosAvaliacao.NOTA_MESTRADO_REC, " +
				 "		  dadosAvaliacao.APROVADO_MESTRADO_CTC_REC, " +
				 "		  dadosAvaliacao.NOTA_MESTRADO_CTC_REC, " +
				 "		  dadosAvaliacao.APROVADO_DOUTORADO_REC, " +
				 "		  dadosAvaliacao.NOTA_DOUTORADO_REC, " +
				 "		  dadosAvaliacao.APROVADO_DOUTORADO_CTC_REC, " +
				 "		  dadosAvaliacao.NOTA_DOUTORADO_CTC_REC, " +
				 "		  fpp.in_desmembramento_curso, " +
				 "		  fpp.in_desmembra_curso_ctc, " +
				 "		  fpp.in_desmembramento_curso_recon, " +
				 "		  fpp.in_desmembra_curso_recon_ctc, " +
				 "		  dadosAvaliacao.ID_QUESITO," +
				 "		  dadosAvaliacao.VALOR_QUESITO," +
				 "		  dadosAvaliacao.VALOR_QUESITO_REC," +
				 "		  dadosAvaliacao.ID_ITEM_QUESITO," +
				 "		  dadosAvaliacao.VALOR_ITEM_QUESITO, " +
				 "		  dadosAvaliacao.VALOR_ITEM_QUESITO_REC " +
				 " FROM ("+QUERY_BASE+") dadosAvaliacao " +
				 "	join PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fpp on fpp.ID_FICHA_AVALIACAO_PREENCHIDA = dadosAvaliacao.ID_PREENCHIMENTO" +
				 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fpp.ID_PROGRAMA" +
				 "  JOIN curso.curso_ppg curso ON curso.id_programa = programa.id_programa " + 
				 "  JOIN ppg_gestao.curso_situacao crs ON crs.id_curso_situacao = curso.id_curso_situacao_atual " + 
				 "  JOIN corporativo.grau_academico nivel ON nivel.id_grau_academico = curso.id_grau_academico " +
				 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
				 "	join CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
				 "	join corporativo.pessoa pessoa on pessoa.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
				 "	join CORPORATIVO.AREA_CONHECIMENTO ac on ac.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
				 "	join corporativo.AREA_AVALIACAO av on av.ID_AREA_AVALIACAO = ac.ID_AREA_AVALIACAO" +
				 "  JOIN corporativo.COLEGIO_AREA_AVALIACAO colarea ON colarea.id_area_avaliacao = av.id_area_avaliacao " + 
				 "  JOIN corporativo.colegio colegio ON colegio.ID_COLEGIO = colarea.ID_COLEGIO " + 
				 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
				 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = programa.ID_PROGRAMA " +
				 "		AND avaliacao.ID_PERIODO_AVALIACAO = dadosAvaliacao.ID_PERIODO " +
				 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
				 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
				 " WHERE dadosAvaliacao.ID_TIPO_AVALIACAO = :avaliacaoPrograma " +
				 "	AND pIes.IN_IES_PRINCIPAL = :principal "+
				 "	AND dadosAvaliacao.ID_FICHA = :idFicha " +
				 "  AND avaliacao.IN_ATIVO_AVALIACAO = :true ";
		
		if (ValidatorUtil.isNotEmpty(areasAvaliacaoSelecionadas))
			sql += " AND "+SQLUtil.gerarStringIn("av.ID_AREA_AVALIACAO", areasAvaliacaoSelecionadas);
		
		if (wherePeriodo)
			sql += " AND dadosAvaliacao.ID_PERIODO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND dadosAvaliacao.ID_ETAPA = :idEtapa ";
		
		if (whereModaliade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (wherePrograma)
			sql += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomePrograma")+" OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomePrograma")+")";
		
		sql += " ORDER BY programa.ID_PROGRAMA ASC, nivel.id_grau_academico";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idFicha", idFichaAvaliacao);
		q.setParameter("true", Boolean.TRUE);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo",idPeriodo);
		
		if (whereEtapa)
			q.setParameter("idEtapa",idEtapaAvaliacao);
		
		if (whereModaliade)
			q.setParameter("idModalidade",idModalidadePrograma);
		
		if (whereIes)
			q.setParameter("idIes",idIes);
		
		if (wherePrograma)
			q.setParameter("nomePrograma",programa);
		
		List<Object[]> lista = q.getResultList();
		List<RelatorioConceitoDto> resultado = new ArrayList<RelatorioConceitoDto>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			RelatorioConceitoDto relat = new RelatorioConceitoDto();
			relat.setIdProposta(parseLong(obj[i++]));
			relat.setNomeIes((String)obj[i++]);
			relat.setSiglaIes((String) obj[i++]);
			relat.setNomeAreaAvaliacao((String) obj [i++]);
			relat.setNomeColegio(parseString(obj[i++]));
			relat.setIdGrauAcademico(parseLong(obj[i++]));
			
			if (relat.getIdGrauAcademico() == GrauAcademico.MESTRADO_ACADEMICO) {
				relat.setNivel( "ME");
			} else if (relat.getIdGrauAcademico() == GrauAcademico.MESTRADO_PROFISSIONAL) {
				relat.setNivel( "MP");
			} else if (relat.getIdGrauAcademico() == GrauAcademico.DOUTORADO) {
				relat.setNivel( "DO");
			} else if (relat.getIdGrauAcademico() == GrauAcademico.DOUTORADO_PROFISSIONAL) {
				relat.setNivel( "DP");
			}
			
			relat.setNomePrograma((String)obj[i++]);
			relat.setCdPrograma(parseString(obj[i++]));
			relat.setConceitoPrograma(((Character)obj[i++]).toString());
			relat.setModalidade((String) obj [i++]);
			relat.setSituacaoAvaliacao(parseString(obj[i++]));
			
			relat.setNomeFicha(parseString(obj[i++]));
			relat.setPeriodoAvaliacao((String) obj [i++]);
			relat.setNomeEtapaAvaliacao((String)obj[i++]);
			relat.setSituacaoFicha(parseString(obj[i++]));
			
			relat.setAprovadoMestrado(parseBoolean(obj[i++]));
			relat.setNotaMestrado(parseLong(obj[i++]));
			relat.setAprovadoMestradoCTC(parseBoolean(obj[i++]));
			relat.setNotaMestradoCtcEs(parseLong(obj[i++]));
			relat.setAprovadoDoutorado(parseBoolean(obj[i++]));
			relat.setNotaDoutorado(parseLong(obj[i++]));
			relat.setAprovadoDoutoradoCTC(parseBoolean(obj[i++]));
			relat.setNotaDoutoradoCtc(parseLong(obj[i++]));
			
			relat.setIdReconsideracao(parseLong(obj[i++]));
			relat.setAprovadoMestradoRecon(parseBoolean(obj[i++]));
			relat.setNotaMestradoRecon(parseLong(obj[i++]));
			relat.setAprovadoMestradoCTCRecon(parseBoolean(obj[i++]));
			relat.setNotaMestradoCtcEsRecon(parseLong(obj[i++]));
			relat.setAprovadoDoutoradoRecon(parseBoolean(obj[i++]));
			relat.setNotaDoutoradoRecon(parseLong(obj[i++]));
			relat.setAprovadoDoutoradoCTCRecon(parseBoolean(obj[i++]));
			relat.setNotaDoutoradoCtcRecon(parseLong(obj[i++]));
			
			relat.setDescredenciamentoPrograma(parseBoolean(obj[i++]));
			relat.setDescredenciamentoProgramaCTC(parseBoolean(obj[i++]));
			relat.setDescredenciamentoProgramaRecon(parseBoolean(obj[i++]));
			relat.setDescredenciamentoProgramaReconCTC(parseBoolean(obj[i++]));

			Long idQuesito = parseLong(obj[i++]);
			String vlQuesito = parseString(obj[i++]);
			String vlQuesitoRec = parseString(obj[i++]);
			Long idItem = parseLong(obj[i++]);
			String vlItem = parseString(obj[i++]);
			String vlItemRec = parseString(obj[i++]);
			
			Map<Long,String> quesitos = new HashMap<Long, String>();
			quesitos.put(idQuesito, vlQuesito);
			
			Map<Long,String> itens = new HashMap<Long, String>();
			itens.put(idItem, vlItem);
			
			Map<Long,String> quesitosRec = new HashMap<Long, String>();
			quesitosRec.put(idQuesito, vlQuesitoRec);
			
			Map<Long,String> itensRec = new HashMap<Long, String>();
			itensRec.put(idItem, vlItemRec);
			
			relat.setPreenchimentoQuesito(quesitos);
			relat.setPreenchimentoItemQuesito(itens);
			relat.setPreenchimentoQuesitoRecon(quesitosRec);
			relat.setPreenchimentoItemQuesitoRecon(itensRec);
			
			if (!resultado.contains(relat)){
				resultado.add(relat);				
			} else {
				int index = resultado.indexOf(relat);
				
				if (!resultado.get(index).getPreenchimentoQuesito().containsKey(idQuesito)) {
					resultado.get(index).getPreenchimentoQuesito().put(idQuesito, vlQuesito);
					resultado.get(index).getPreenchimentoQuesitoRecon().put(idQuesito, vlQuesitoRec);
				}
				
				if (!resultado.get(index).getPreenchimentoItemQuesito().containsKey(idItem)) {
					resultado.get(index).getPreenchimentoItemQuesito().put(idItem, vlItem);
					resultado.get(index).getPreenchimentoItemQuesitoRecon().put(idItem, vlItemRec);
				}
				
				if(!resultado.get(index).getIdGrauAcademico().equals(relat.getIdGrauAcademico()) && !resultado.get(index).getNivel().contains("/")) {
					if (relat.getIdGrauAcademico() == GrauAcademico.MESTRADO_ACADEMICO) {
						resultado.get(index).setNivel(resultado.get(index).getNivel() + "/ME");
					} else if (relat.getIdGrauAcademico() == GrauAcademico.MESTRADO_PROFISSIONAL) {
						resultado.get(index).setNivel(resultado.get(index).getNivel() + "/MP");
					} else if (relat.getIdGrauAcademico() == GrauAcademico.DOUTORADO) {
						resultado.get(index).setNivel(resultado.get(index).getNivel() + "/DO");
					} else if (relat.getIdGrauAcademico() == GrauAcademico.DOUTORADO_PROFISSIONAL) {
						resultado.get(index).setNivel(resultado.get(index).getNivel() + "/DP");
					}
				}
			}
			
		}
		
		return resultado;
	}
}
