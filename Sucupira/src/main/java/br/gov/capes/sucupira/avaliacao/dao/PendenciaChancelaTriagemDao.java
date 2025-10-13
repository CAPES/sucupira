package br.gov.capes.sucupira.avaliacao.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.PendenciaChancelaTriagem;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SituacaoTriagem;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Dao que centraliza as consultas referentes a pendência, chancela e triagem
 * 
 * @author Taeko Elias
 *
 */
public class PendenciaChancelaTriagemDao extends GenericDao {

	/**
	 * Responsável por recuperar as {@link PendenciaChancelaTriagem}
	 * 
	 * @param numero
	 * @param ano
	 * @param idEtapa
	 * @param idArea
	 * @param idModalidade
	 * @param idPeriodo
	 * @param nmPrograma
	 * @param idIES
	 * @return
	 */
	public Map<InstituicaoEnsino, List<PendenciaChancelaTriagem>> findGeralByPendenteChancela(Long numero, Long ano, Long idEtapa, List<AreaAvaliacao> idArea, Long idModalidade, Long idPeriodo, String nmPrograma, Long idIES) throws IOException, SQLException{
		StringBuffer hql = new StringBuffer();
		StringBuffer select = new StringBuffer();
		
		select.append("SELECT prop.NR_SOLICITACAO, prop.AN_SOLICITACAO, PROP.ID_CALENDARIO_EVENTO, "
				+ "prop.id_prop_programa, COALESCE(prop.nm_programa, ''), "
				+ "ies.id_instituicao_ensino, ies.sg_instituicao_ensino, "
				+ "iesPessoa.nm_pessoa as nmIES, COALESCE(programa.id_programa, 0), "
				+ "COALESCE(programa.nm_programa, ''), modali.id_programa_modalidade, modali.nm_programa_modalidade, areaCon.id_area_avaliacao,  "
				+ "areaCon.nm_area_avaliacao, CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO,  "
				+ "sit.ID_PROP_SITUACAO, sit.DH_CADASTRO, tp_sit.ID_PROP_TP_SITUACAO,tp_sit.NM_PROP_TP_SITUACAO, "
				+ "coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord, "
				+ "PEND.ID_PENDENCIA_CHANCELA_TRIAGEM, PEND.TX_TRIAGEM, conhec_atual.id_area_conhecimento as idAtual, conhec_atual.nm_area_conhecimento as nmAtual, "
				+ "aval_atual.id_area_avaliacao as idAvalAtual, aval_atual.nm_area_avaliacao as nmAvalAtual, "
				+ "conhec_novo.id_area_conhecimento as idNova, conhec_novo.nm_area_conhecimento as nmNova, "
				+ "aval_novo.id_area_avaliacao as idAvalNova, aval_novo.nm_area_avaliacao as nmAvalNova, "
				+ "relCons.id_relacionamento, papelCons.id_papel_pessoa, "
				+ "cons.ID_PESSOA as idCons, cons.NM_PESSOA as nmCons ");
		
		hql.append(" FROM PPG_AVALIACAO.PENDENCIA_CHANCELA_TRIAGEM PEND "
				+ " INNER JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = PEND.ID_PROP_PROGRAMA "
				+ " INNER JOIN PPG_PCN.PROP_SITUACAO sit ON prop.ID_PROP_SITUACAO = sit.ID_PROP_SITUACAO "
				+ " INNER JOIN PPG_PCN.PROP_TP_SITUACAO tp_sit ON tp_sit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO  "
				+ " INNER JOIN CORPORATIVO.PESSOA coord on coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR "
				+ " INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec ON conhec.ID_AREA_CONHECIMENTO = PROP.ID_AREA_CONHECIMENTO "
				+ " INNER JOIN CORPORATIVO.AREA_AVALIACAO areaProp ON areaProp.ID_AREA_AVALIACAO = PROP.ID_AREA_AVALIACAO "
				+ " INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON prop.id_prop_programa = propIes.id_prop_programa AND propIes.IN_IES_PRINCIPAL = 1 "
				+ " INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON propIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO "
				+ " INNER JOIN CORPORATIVO.PESSOA iesPessoa ON ies.ID_INSTITUICAO_ENSINO = iesPessoa.ID_PESSOA "
				+ " LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON prop.ID_PROGRAMA = programa.ID_PROGRAMA "
				+ " INNER JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
				+ " INNER JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO"
				+ " INNER JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO "
				+ " INNER JOIN PPG_AVALIACAO.TP_ETAPA tp_etapa ON etapa.ID_TP_ETAPA = tp_etapa.ID_TP_ETAPA "
				+ " INNER JOIN CORPORATIVO.AREA_AVALIACAO areaCon ON areaCon.ID_AREA_AVALIACAO = con.ID_AREA_AVALIACAO "
				+ " INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE "
				+ " INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec_atual ON conhec_atual.ID_AREA_CONHECIMENTO = pend.ID_AREA_CONHECIMENTO_ATUAL "
				+ " INNER JOIN CORPORATIVO.AREA_AVALIACAO aval_atual ON aval_atual.ID_AREA_AVALIACAO = conhec_atual.ID_AREA_AVALIACAO "
				+ " INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec_novo ON conhec_novo.ID_AREA_CONHECIMENTO = pend.ID_AREA_CONHECIMENTO_NOVA "
				+ " INNER JOIN CORPORATIVO.AREA_AVALIACAO aval_novo ON aval_novo.ID_AREA_AVALIACAO = conhec_novo.ID_AREA_AVALIACAO "
				+ " INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relCons ON relCons.ID_RELACIONAMENTO = pend.ID_RELACIONAMENTO "
				+ " INNER JOIN CORPORATIVO.PAPEL_PESSOA papelCons ON papelCons.ID_PAPEL_PESSOA = relCons.ID_SUB_PAPEL "
				+ " INNER JOIN CORPORATIVO.PESSOA cons on cons.ID_PESSOA = papelCons.ID_PESSOA "
				+ "WHERE (:data BETWEEN CON.DH_INICIO_CONTEXTO AND CON.DH_FIM_CONTEXTO) "
				+ " AND SIT.ID_PROP_TP_SITUACAO = :pendenteChancela AND PEND.DT_CHANCELA_TRIAGEM IS NULL ");
		
		if (ValidatorUtil.isNotEmpty(numero))
			hql.append(" AND PROP.NR_SOLICITACAO = :numero ");
		if (ValidatorUtil.isNotEmpty(ano))
			hql.append(" AND PROP.AN_SOLICITACAO = :ano ");
		if (ValidatorUtil.isNotEmpty(idEtapa))
			hql.append(" AND CON.ID_ETAPA_AVALIACAO = :idEtapa ");
		if (idArea != null && ValidatorUtil.isNotEmpty(idArea))
			hql.append(" AND "+SQLUtil.gerarStringInPersistDB("CON.ID_AREA_AVALIACAO", idArea));
		if (ValidatorUtil.isNotEmpty(idModalidade))
			hql.append(" AND CON.ID_PROGRAMA_MODALIDADE = :idMod ");
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			hql.append(" AND ETAPA.ID_PERIODO_AVALIACAO = :idPeriodo ");
		if (ValidatorUtil.isNotEmpty(nmPrograma))
			hql.append(" AND ( " + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%" + nmPrograma + "%'") + " OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%" + nmPrograma + "%'") + " ) ");

		if (ValidatorUtil.isNotEmpty(idIES))
			hql.append(" AND IES.ID_INSTITUICAO_ENSINO = :idIES ");
		
		
		Query q = getEntityManager().createNativeQuery(select.toString() + hql.toString());
		
		if (ValidatorUtil.isNotEmpty(ano))
			q.setParameter("ano", ano);
		if (ValidatorUtil.isNotEmpty(numero))
			q.setParameter("numero", numero);
		if (ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);
		if (ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idMod", idModalidade);
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo", idPeriodo);
		if (ValidatorUtil.isNotEmpty(idIES))
			q.setParameter("idIES", idIES);
		
		q.setParameter("pendenteChancela", TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO);
		q.setParameter("data", new Date(), TemporalType.TIMESTAMP);
		
		List<Object[]> lista = q.getResultList();
		
		Map<InstituicaoEnsino,List<PendenciaChancelaTriagem>> propostas = new HashMap<InstituicaoEnsino,List<PendenciaChancelaTriagem>>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PendenciaChancelaTriagem pendencia = new PendenciaChancelaTriagem();
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.setCalendario(new CalendarioEvento());
			Programa programa = new Programa();
			PropostaInstituicaoEnsino propIES = new PropostaInstituicaoEnsino();
			AreaAvaliacao area = new AreaAvaliacao();
			AreaConhecimento conhec = new AreaConhecimento();
			ProgramaModalidade modalidade = new ProgramaModalidade();
			PropostaSituacao situacao = new PropostaSituacao();
			PessoaFisica pessoa = new PessoaFisica();
			
			proposta.setNumero(((BigDecimal)obj[i++]).longValue());
			proposta.setAno(((BigDecimal)obj[i++]).longValue());
			proposta.getCalendario().setId(((BigDecimal)obj[i++]).longValue());
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNomePrograma(((String)obj[i++]));
			
			propIES.setInstituicao(new InstituicaoEnsino());
			propIES.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			propIES.getInstituicao().setSgInstituicaoEnsino(((String)obj[i++]));
			propIES.getInstituicao().setNmPessoa(((String)obj[i++]));
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome(((String)obj[i++]));
			
			modalidade.setId(((BigDecimal)obj[i++]).longValue());
			modalidade.setNome(((String)obj[i++]));
			
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome(((String)obj[i++]));
			
			conhec.setId(((BigDecimal)obj[i++]).longValue());
			conhec.setNome(((String)obj[i++]));
			conhec.setAreaAvaliacao(area);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setTipo(new TipoSituacaoProposta());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setNome(((String)obj[i++]));
			
			pessoa.setId(((BigDecimal)obj[i++]).longValue());
			pessoa.setNmPessoa((String)obj[i++]);
			
			pendencia.setId(((BigDecimal)obj[i++]).longValue());
			pendencia.setJustificativa(parseString(obj[i++]));
			AreaConhecimento conhecAtual = new AreaConhecimento();
			conhecAtual.setId(((BigDecimal)obj[i++]).longValue());
			conhecAtual.setNome((String)obj[i++]);
			AreaAvaliacao avalAtual = new AreaAvaliacao();
			avalAtual.setId(((BigDecimal)obj[i++]).longValue());
			avalAtual.setNome((String)obj[i++]);
			conhecAtual.setAreaAvaliacao(avalAtual);
			
			AreaConhecimento conhecNova = new AreaConhecimento();
			conhecNova.setId(((BigDecimal)obj[i++]).longValue());
			conhecNova.setNome((String)obj[i++]);
			AreaAvaliacao avalNova = new AreaAvaliacao();
			avalNova.setId(((BigDecimal)obj[i++]).longValue());
			avalNova.setNome((String)obj[i++]);
			conhecNova.setAreaAvaliacao(avalNova);
			
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setId(((BigDecimal)obj[i++]).longValue());
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setId(((BigDecimal)obj[i++]).longValue());
			
			PessoaFisica consultor = new PessoaFisica();
			consultor.setId(((BigDecimal)obj[i++]).longValue());
			consultor.setNmPessoa((String)obj[i++]);
			rel.getSubPapel().setPessoa(consultor);
			
			proposta.setAreaAvaliacao(area);
			proposta.setAreaConhecimento(conhec);
			proposta.setIntituicaoEnsino(propIES);
			proposta.setPrograma(programa);
			proposta.setModalidade(modalidade);
			proposta.setSituacao(situacao);
			proposta.setPessoa(pessoa);
			
			pendencia.setAreaConhecimentoAtual(conhecAtual);
			pendencia.setAreaConhecimentoNova(conhecNova);
			pendencia.setPessoa(rel);
			pendencia.setProposta(proposta);
			
			if (!propostas.containsKey(propIES.getInstituicao()))
				propostas.put(propIES.getInstituicao(), new ArrayList<PendenciaChancelaTriagem>());
			
			propostas.get(propIES.getInstituicao()).add(pendencia);
			
		}
		
		return propostas;
	}
	
	/**
	 * Método que recupera as {@link PendenciaChancelaTriagem} pelas propostas
	 * 
	 * @param propostas
	 * @return
	 */
	public Map<Long,PendenciaChancelaTriagem> findPendenciaByProposta(List<Long> propostas){
		
		String sql = "SELECT pend.ID_PENDENCIA_CHANCELA_TRIAGEM, " +
				"			 prop.ID_PROP_PROGRAMA," +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 sitTriagem.ID_SITUACAO_TRIAGEM, " +
				"			 sitTriagem.ID_TP_SITUACAO_TRIAGEM " +
				"	  FROM PPG_AVALIACAO.PENDENCIA_CHANCELA_TRIAGEM pend" +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = pend.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN PPG_PCN.SITUACAO_TRIAGEM sitTriagem ON sitTriagem.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA" +
				"	  WHERE prop.ID_PROP_PROGRAMA IN :proposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("proposta", propostas);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long,PendenciaChancelaTriagem> resultado = new HashMap<Long,PendenciaChancelaTriagem>();
		
		for (Object[] obj : result) {
			int i = 0;
			
			PendenciaChancelaTriagem pend = new PendenciaChancelaTriagem();
			pend.setProposta(new PropostaPrograma());
			
			pend.setId(((BigDecimal) obj[i++]).longValue());
			pend.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			pend.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			pend.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			pend.getProposta().setSituacaoTriagem(new SituacaoTriagem());
			pend.getProposta().getSituacaoTriagem().inicializaDados();
			pend.getProposta().getSituacaoTriagem().setId(((BigDecimal) obj[i++]).longValue());
			pend.getProposta().getSituacaoTriagem().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			
			if (!resultado.containsKey(pend.getProposta().getId()))
				resultado.put(pend.getProposta().getId(), pend);
			
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por retornar os relatórios de {@link PendenciaChancelaTriagem}
	 * 
	 * @param numero
	 * @param ano
	 * @param idPeriodo
	 * @param idEtapa
	 * @param idAreaAnterior
	 * @param idAreaAtual
	 * @param idModalidade
	 * @param nmPrograma
	 * @param idIES
	 * @param idSituacao
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<PendenciaChancelaTriagem> findPendeciasRelatorio(Long numero, Long ano, Long idPeriodo,Long idEtapa, Long idAreaAnterior, Long idAreaAtual, Long idModalidade, String nmPrograma, Long idIES, Long idSituacao) throws IOException, SQLException{
		
		String sql = "SELECT prop.NR_SOLICITACAO,prop.AN_SOLICITACAO,PROP.ID_CALENDARIO_EVENTO, prop.id_prop_programa,COALESCE(prop.nm_programa, '')," +
				" 			 ies.id_instituicao_ensino,ies.sg_instituicao_ensino,iesPessoa.nm_pessoa AS nmIES," +
				" 			 COALESCE(programa.id_programa, 0),COALESCE(programa.nm_programa, '')," +
				" 			 modali.id_programa_modalidade, modali.nm_programa_modalidade," +
				" 			 areaProp.id_area_avaliacao,areaProp.nm_area_avaliacao,CONHEC.ID_AREA_CONHECIMENTO,CONHEC.NM_AREA_CONHECIMENTO," +
				" 			 sit.ID_PROP_SITUACAO,sit.DH_CADASTRO, tp_sit.ID_PROP_TP_SITUACAO,tp_sit.NM_PROP_TP_SITUACAO," +
				" 			 coord.ID_PESSOA AS idCoord, coord.NM_PESSOA AS nmCoord," +
				" 			 PEND.ID_PENDENCIA_CHANCELA_TRIAGEM," +
				" 			 PEND.TX_TRIAGEM," +
				" 			 conhec_atual.id_area_conhecimento AS idAtual, conhec_atual.nm_area_conhecimento AS nmAtual," +
				" 			 aval_atual.id_area_avaliacao AS idAvalAtual,aval_atual.nm_area_avaliacao AS nmAvalAtual," +
				" 			 conhec_novo.id_area_conhecimento AS idNova,conhec_novo.nm_area_conhecimento AS nmNova," +
				" 			 aval_novo.id_area_avaliacao AS idAvalNova,aval_novo.nm_area_avaliacao AS nmAvalNova," +
				" 			 relCons.id_relacionamento, papelCons.id_papel_pessoa, cons.ID_PESSOA AS idCons, cons.NM_PESSOA AS nmCons " +
				" 	  FROM PPG_AVALIACAO.PENDENCIA_CHANCELA_TRIAGEM PEND " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = PEND.ID_PROP_PROGRAMA " +
				"		INNER JOIN PPG_PCN.PROP_SITUACAO sit ON prop.ID_PROP_SITUACAO = sit.ID_PROP_SITUACAO " +
				"		INNER JOIN PPG_PCN.PROP_TP_SITUACAO tp_sit ON tp_sit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
				"		INNER JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
				"		INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec ON conhec.ID_AREA_CONHECIMENTO = PROP.ID_AREA_CONHECIMENTO " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO areaProp ON areaProp.ID_AREA_AVALIACAO = PROP.ID_AREA_AVALIACAO " +
				"		INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modali ON modali.ID_PROGRAMA_MODALIDADE = PROP.ID_PROGRAMA_MODALIDADE " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON prop.id_prop_programa = propIes.id_prop_programa AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON propIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN CORPORATIVO.PESSOA iesPessoa ON ies.ID_INSTITUICAO_ENSINO = iesPessoa.ID_PESSOA " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON prop.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"		INNER JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"		INNER JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		INNER JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO AND etapa.ID_TP_ETAPA = :etapaTriagem " +
				"		INNER JOIN PPG_AVALIACAO.TP_ETAPA tp_etapa ON etapa.ID_TP_ETAPA = tp_etapa.ID_TP_ETAPA " +
				"		INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec_atual ON conhec_atual.ID_AREA_CONHECIMENTO = pend.ID_AREA_CONHECIMENTO_ATUAL " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO aval_atual ON aval_atual.ID_AREA_AVALIACAO = conhec_atual.ID_AREA_AVALIACAO " +
				"		INNER JOIN CORPORATIVO.AREA_CONHECIMENTO conhec_novo ON conhec_novo.ID_AREA_CONHECIMENTO = pend.ID_AREA_CONHECIMENTO_NOVA " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO aval_novo ON aval_novo.ID_AREA_AVALIACAO = conhec_novo.ID_AREA_AVALIACAO " +
				"		INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relCons ON relCons.ID_RELACIONAMENTO = pend.ID_RELACIONAMENTO " +
				"		INNER JOIN CORPORATIVO.PAPEL_PESSOA papelCons ON papelCons.ID_PAPEL_PESSOA = relCons.ID_SUB_PAPEL " +
				"		INNER JOIN CORPORATIVO.PESSOA cons ON cons.ID_PESSOA = papelCons.ID_PESSOA " +
				"	  WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(numero))
			sql += " AND PROP.NR_SOLICITACAO = :numero ";
		if (ValidatorUtil.isNotEmpty(ano))
			sql += " AND PROP.AN_SOLICITACAO = :ano ";
		if (ValidatorUtil.isNotEmpty(idEtapa))
			sql += " AND CON.ID_ETAPA_AVALIACAO = :idEtapa ";
		if (ValidatorUtil.isNotEmpty(idAreaAtual))
			sql += " AND areaProp.ID_AREA_AVALIACAO = :idAreaAtual";
		if (ValidatorUtil.isNotEmpty(idAreaAnterior))
			sql += " AND aval_atual.ID_AREA_AVALIACAO = :idAreaAnterior";
		if (ValidatorUtil.isNotEmpty(idModalidade))
			sql += " AND modali.ID_PROGRAMA_MODALIDADE = :idMod ";
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			sql += " AND ETAPA.ID_PERIODO_AVALIACAO = :idPeriodo ";
		if (ValidatorUtil.isNotEmpty(nmPrograma))
			sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("PROP.nm_programa", "'%" + nmPrograma + "%'") + " OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%" + nmPrograma + "%'") + " ) ";
		if (ValidatorUtil.isNotEmpty(idIES))
			sql += " AND IES.ID_INSTITUICAO_ENSINO = :idIES ";
		if (ValidatorUtil.isNotEmpty(idSituacao))
			sql += " AND tp_sit.ID_PROP_TP_SITUACAO = :idSituacao";
		
		//sql += " ORDER BY sitTriagem.ID_PROP_SITUACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(ano))
			q.setParameter("ano", ano);
		if (ValidatorUtil.isNotEmpty(numero))
			q.setParameter("numero", numero);
		if (ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);
		if (ValidatorUtil.isNotEmpty(idAreaAtual))
			q.setParameter("idAreaAtual", idAreaAtual);
		if (ValidatorUtil.isNotEmpty(idAreaAnterior))
			q.setParameter("idAreaAnterior", idAreaAnterior);
		if (ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idMod", idModalidade);
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo", idPeriodo);
		if (ValidatorUtil.isNotEmpty(idIES))
			q.setParameter("idIES", idIES);
		if (ValidatorUtil.isNotEmpty(idSituacao))
			q.setParameter("idSituacao", idSituacao);
		
		//q.setParameter("triagemRealizada", TipoSituacaoProposta.TRIAGEM_REALIZADA);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("etapaTriagem", TipoEtapa.TRIAGEM);
		
		List<Object[]> lista = q.getResultList();
		
		List<PendenciaChancelaTriagem> propostas = new ArrayList<PendenciaChancelaTriagem>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PendenciaChancelaTriagem pendencia = new PendenciaChancelaTriagem();
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.setCalendario(new CalendarioEvento());
			Programa programa = new Programa();
			PropostaInstituicaoEnsino propIES = new PropostaInstituicaoEnsino();
			AreaAvaliacao area = new AreaAvaliacao();
			AreaConhecimento conhec = new AreaConhecimento();
			ProgramaModalidade modalidade = new ProgramaModalidade();
			PropostaSituacao situacao = new PropostaSituacao();
			PessoaFisica pessoa = new PessoaFisica();
			
			proposta.setNumero(((BigDecimal)obj[i++]).longValue());
			proposta.setAno(((BigDecimal)obj[i++]).longValue());
			proposta.getCalendario().setId(((BigDecimal)obj[i++]).longValue());
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNomePrograma(((String)obj[i++]));
			
			propIES.setInstituicao(new InstituicaoEnsino());
			propIES.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			propIES.getInstituicao().setSgInstituicaoEnsino(((String)obj[i++]));
			propIES.getInstituicao().setNmPessoa(((String)obj[i++]));
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome(((String)obj[i++]));
			
			modalidade.setId(((BigDecimal)obj[i++]).longValue());
			modalidade.setNome(((String)obj[i++]));
			
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome(((String)obj[i++]));
			
			conhec.setId(((BigDecimal)obj[i++]).longValue());
			conhec.setNome(((String)obj[i++]));
			conhec.setAreaAvaliacao(area);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setTipo(new TipoSituacaoProposta());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setNome(((String)obj[i++]));
			
			pessoa.setId(((BigDecimal)obj[i++]).longValue());
			pessoa.setNmPessoa((String)obj[i++]);
			
			pendencia.setId(((BigDecimal)obj[i++]).longValue());
			pendencia.setJustificativa(parseString(obj[i++]));
			AreaConhecimento conhecAtual = new AreaConhecimento();
			conhecAtual.setId(((BigDecimal)obj[i++]).longValue());
			conhecAtual.setNome((String)obj[i++]);
			AreaAvaliacao avalAtual = new AreaAvaliacao();
			avalAtual.setId(((BigDecimal)obj[i++]).longValue());
			avalAtual.setNome((String)obj[i++]);
			conhecAtual.setAreaAvaliacao(avalAtual);
			
			AreaConhecimento conhecNova = new AreaConhecimento();
			conhecNova.setId(((BigDecimal)obj[i++]).longValue());
			conhecNova.setNome((String)obj[i++]);
			AreaAvaliacao avalNova = new AreaAvaliacao();
			avalNova.setId(((BigDecimal)obj[i++]).longValue());
			avalNova.setNome((String)obj[i++]);
			conhecNova.setAreaAvaliacao(avalNova);
			
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setId(((BigDecimal)obj[i++]).longValue());
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setId(((BigDecimal)obj[i++]).longValue());
			
			PessoaFisica consultor = new PessoaFisica();
			consultor.setId(((BigDecimal)obj[i++]).longValue());
			consultor.setNmPessoa((String)obj[i++]);
			rel.getSubPapel().setPessoa(consultor);
			
			proposta.setAreaAvaliacao(area);
			proposta.setAreaConhecimento(conhec);
			proposta.setIntituicaoEnsino(propIES);
			proposta.setPrograma(programa);
			proposta.setModalidade(modalidade);
			proposta.setSituacao(situacao);
			proposta.setPessoa(pessoa);
			
			pendencia.setAreaConhecimentoAtual(conhecAtual);
			pendencia.setAreaConhecimentoNova(conhecNova);
			pendencia.setPessoa(rel);
			pendencia.setProposta(proposta);
			
			if (!propostas.contains(pendencia))
				propostas.add(pendencia);
	
		}
		
		return propostas;
		
	}
	
}
