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
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;

/**
 * Entidade responsável por centralizar as consultas referentes as fichas de avaliação
 * de Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
public class FichaAvaliacaoMinterDinterDao extends GenericDao{

	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} pelas propostas 
	 * Minter/Dinter
	 * 
	 * @param ids
	 * @return
	 */
	public Map<Long, AbstractFichaAvaliacao> findFichaByProposta (List<Long> ids){
		
		StringBuilder sql = new StringBuilder(" select fichaproposta.id_ficha_aval_minter_dinter , prop.id_proposta_minter_dinter , prop.nr_prop_minter_dinter , ");
		sql.append(" prop.an_prop_minter_dinter ,fichaPreenc.id_ficha_avaliacao_preenchida , sitFichaPreenc.id_situacao_ficha_preenchida , ");
		sql.append(" tpSitFichaPreenc.id_tp_situacao_ficha_preenchid , tpSitFichaPreenc.DS_TP_SITUACAO_FICHA_PREENCHID ");
		sql.append(" from PPG_MINTER_DINTER.ficha_avaliacao_minter_dinter fichaProposta ");
		sql.append(" join PPG_AVALIACAO.ficha_avaliacao_preenchida fichaPreenc on fichaProposta.id_ficha_avaliacao_preenchida = fichaPreenc.id_ficha_avaliacao_preenchida ");
		sql.append(" join PPG_AVALIACAO.situacao_ficha_preenchida sitFichaPreenc on sitFichaPreenc.id_situacao_ficha_preenchida = fichapreenc.id_situacao_ficha_preenchida ");
		sql.append(" join PPG_AVALIACAO.tp_situacao_ficha_preenchida tpSitFichaPreenc on tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = sitfichapreenc.id_tp_situacao_ficha_preench ");
		sql.append(" join PPG_MINTER_DINTER.proposta_minter_dinter prop on fichaProposta.id_proposta_minter_dinter = prop.id_proposta_minter_dinter ");
		sql.append(" where prop.id_proposta_minter_dinter in :ids ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		q.setParameter("ids", ids);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long,AbstractFichaAvaliacao> resultado = new HashMap<Long,AbstractFichaAvaliacao>();
		
		for(Object[] obj : result){
			
			int i = 0;
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			
			ficha.getProposta().inicializaDados();
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().setNumeroProposta(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().setAnoProposta(((BigDecimal) obj[i++]).longValue());
			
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
	 * Método responsável por recuperar as {@link FichaAvaliacao} pelo preenchimento
	 * de ficha
	 * 
	 * @param abstractFicha
	 * @return
	 */
	public long findIdByPreenchimento(AbstractFichaAvaliacao abstractFicha){
		try{
			String hql = "SELECT COALESCE(fichaMinterDinter.id, 0) " +
					"FROM FichaAvaliacaoMinterDinter fichaMinterDinter " +
					"WHERE fichaMinterDinter.proposta.id = :idProposta";
			
			if(abstractFicha.getId() > 0)
				hql += " and fichaMinterDinter.preenchimentoFicha.id = :idFichaPreenchida ";
			
			Query q = getEntityManager().createQuery(hql);
			
			if(abstractFicha.getId() > 0)
				q.setParameter("idFichaPreenchida", abstractFicha.getPreenchimentoFicha().getId());
			
			q.setParameter("idProposta", ((FichaAvaliacaoMinterDinter)abstractFicha).getProposta().getId());
			
			Long idFichaMinterDinter = (Long)q.getSingleResult();
			
			return idFichaMinterDinter;
		}catch (NoResultException e){
			return 0;
		}
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAvaliacaoMinterDinter} pelas propostas
	 * Minter/Dinter
	 * 
	 * @param propostas
	 * @param situacaoPreenc
	 * @return
	 */
	public Map<Long, FichaAvaliacaoMinterDinter> findNotaAprovacaoByPropostas(List<Long> propostas, Long situacaoPreenc){
		String sql = "SELECT prop.id_proposta_minter_dinter, " +
				"			 tipo.ID_TIPO_MINTER_DINTER, "
				+ "			 tipo.SG_TIPO_MINTER_DINTER, "
				+ "			 fichaProp.ID_FICHA_AVAL_MINTER_DINTER,"
				+ "			 fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "			 fichaPreen.IN_APROVADA, "
				+ "			 fichaPreen.VL_NOTA_MESTRADO, "
				+ "			 fichaPreen.IN_APROVADA_DOUTORADO, "
				+ "			 fichaPreen.VL_NOTA_DOUTORADO "
				+ "	  FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp "
				+ "  	JOIN PPG_MINTER_DINTER.proposta_minter_dinter prop ON fichaProp.id_proposta_minter_dinter = prop.id_proposta_minter_dinter "
				+ "		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = prop.ID_TIPO_MINTER_DINTER  " 
				+ "	 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreen ON fichaPreen.ID_SITUACAO_FICHA_PREENCHIDA = sitFichaPreen.ID_SITUACAO_FICHA_PREENCHIDA"
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "	  WHERE "+ SQLUtil.gerarStringIn("prop.id_proposta_minter_dinter", propostas);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			sql += " AND sitFichaPreen.ID_TP_SITUACAO_FICHA_PREENCH = :sitPreenc ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(situacaoPreenc)){
			q.setParameter("sitPreenc", situacaoPreenc);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, FichaAvaliacaoMinterDinter> resultado = new HashMap<Long, FichaAvaliacaoMinterDinter>();
		
		for (Object[] obj : result){
			int i = 0;
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().setTipo(new TipoMinterDinter());
			ficha.getProposta().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			ficha.getProposta().getTipo().setSigla((String) obj[i++]);
			ficha.setId(((BigDecimal) obj[i++]).longValue());
			ficha.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovada = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaB(aprovada == null ? 2 : aprovada.intValue());
			ficha.getPreenchimentoFicha().setNota(((BigDecimal) obj[i++]).longValue());
			BigDecimal aprovadaDoutorado = ((BigDecimal) obj[i++]);
			ficha.getPreenchimentoFicha().setAprovadaDoutoradoB(aprovadaDoutorado == null ? 2 : aprovadaDoutorado.intValue());
			ficha.getPreenchimentoFicha().setNotaDoutorado(((BigDecimal) obj[i++]).longValue());

			ficha.setPossuiMestrado(ficha.getProposta().getTipo().isMestrado());
			ficha.setPossuiDoutorado(ficha.getProposta().getTipo().isDoutorado());
			
			if (!resultado.containsKey(ficha.getProposta().getId()))
				resultado.put(ficha.getProposta().getId(), ficha);
			else {
				if (resultado.get(ficha.getProposta().getId()).isPossuiMestrado())
					resultado.get(ficha.getProposta().getId()).setPossuiDoutorado(ficha.isPossuiDoutorado());
				else if (resultado.get(ficha.getProposta().getId()).isPossuiDoutorado())
					resultado.get(ficha.getProposta().getId()).setPossuiMestrado(ficha.isPossuiMestrado());
			}
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as {@link FichaAvaliacao} de acordo com as propostas passíveis de 
	 * conclusão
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
	public List<AbstractFichaAvaliacao> findPropostasDisponivelConclusaoNaoRecomendadas(Long num, Long ano, Long ies, 
			String nomePrograma, Long modalidade,  Long area, List<Long> situacoes, Date dataReconsideracao, Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String sql ="	SELECT 		proposta.id_proposta_minter_dinter,  "+
					"				proposta.nr_prop_minter_dinter,  "+
					"				proposta.an_prop_minter_dinter,  "+
					"				tpMD.ID_TIPO_MINTER_DINTER,  "+
					"				tpMD.DS_TIPO_MINTER_DINTER,  " +
					"				tpMD.SG_TIPO_MINTER_DINTER, "+
					"				ies.id_instituicao_ensino,  "+
					"				ies.sg_instituicao_ensino,  "+
					"				pessoaIes.nm_pessoa,  "+
					"				iesR.id_instituicao_ensino AS idIesR,  "+
					"				iesR.sg_instituicao_ensino AS sgIesR,  "+
					"				pessoaIesR.nm_pessoa AS nmIesR,  "+
					"				programa.id_programa,  "+
					"				programa.nm_programa,  "+
					"				modalidade.ID_PROGRAMA_MODALIDADE,  "+
					"				modalidade.NM_PROGRAMA_MODALIDADE,  "+
					"				area.ID_AREA_AVALIACAO, "+
					"				area.nm_area_avaliacao,  "+
					"				sitProposta.ID_SITUACAO_PROP_MINTER_DINTER,  "+
					"				tpSitProposta.id_prop_tp_situacao,  "+
					"				tpSitProposta.NM_PROP_TP_SITUACAO,  "+
					"				fichaProp.id_ficha_aval_minter_dinter,  "+
					"				preench.id_ficha_avaliacao_preenchida,  "+
					"				sitFichaPreenc.id_situacao_ficha_preenchida,  "+
					"				sitFichaPreenc.id_relacionamento,  "+
					"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid,  "+
					"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid," +
					"				etapa.ID_ETAPA_AVALIACAO," +
					"				etapa.NM_ETAPA_AVALIACAO " +
					"	FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp "+
					"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA  "+
					"		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA  "+
					"		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  "+
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProp.ID_PROPOSTA_MINTER_DINTER "+
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA "+
					"		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER  "+
					"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL "+
					"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO "+
					"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE "+
					"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO "+
					"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  "+
					"		JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO "+
					"		JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO  "+
					"		JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes ON relProgIes.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA AND relProgIes.DT_FIM_VIGENCIA IS NULL "+
					"		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relProgIes.ID_RELACIONAMENTO  "+
					"		JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL  "+
					"		JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = papel.ID_PESSOA  "+
					"		JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER "+
					"		JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO " +
					"		JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER ent ON ent.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
					"			AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER WHERE ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER) " +
					"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
					"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO"+
					"	WHERE preench.DT_DISPONIVEL IS NOT NULL "+
					"		AND (preench.IN_APROVADA != :aprovado AND preench.IN_APROVADA_DOUTORADO != :aprovado) " +
					"		AND "+ SQLUtil.gerarStringIn("tpSitProposta.ID_PROP_TP_SITUACAO", situacoes) ;
		
		if (ValidatorUtil.isNotEmpty(dataReconsideracao))
			sql += " AND TRUNC(preench.DT_DISPONIVEL) < :dataRecon ";
		
		if (whereNumProposta)
			sql += " AND (proposta.nr_prop_minter_dinter = :numero AND proposta.an_prop_minter_dinter = :ano) ";
		
		if (wherePrograma)
			sql += " AND UPPER(programa.nm_programa) LIKE ('%' || :nomePrograma || '%') ";
		
		if (whereIes)
			sql += " AND  ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modali ";
		
		if (whereArea)
			sql += " AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		sql += " ORDER BY proposta.nr_prop_minter_dinter ASC,proposta.an_prop_minter_dinter ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("aprovado", Boolean.TRUE);
		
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
		
			FichaAvaliacaoMinterDinter fichaProposta = new FichaAvaliacaoMinterDinter();
			fichaProposta.inicializaDados();
			
			fichaProposta.getProposta().inicializaDados();
			fichaProposta.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().setNumeroProposta(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().setAnoProposta(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().setTipo(new TipoMinterDinter());
			fichaProposta.getProposta().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getTipo().setDenominacao((String) obj[i++]);
			fichaProposta.getProposta().getTipo().setSigla((String) obj[i++]);
			fichaProposta.getProposta().setIesPromotora(new InstituicaoEnsino());
			fichaProposta.getProposta().getIesPromotora().inicializarVariaveis();
			fichaProposta.getProposta().getIesPromotora().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getIesPromotora().setSgInstituicaoEnsino((String) obj[i++]);
			fichaProposta.getProposta().getIesPromotora().setNmPessoa((String) obj[i++]);
			fichaProposta.getProposta().setIesReceptora(new InstituicaoEnsino());
			fichaProposta.getProposta().getIesReceptora().inicializarVariaveis();
			fichaProposta.getProposta().getIesReceptora().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getIesReceptora().setSgInstituicaoEnsino((String) obj[i++]);
			fichaProposta.getProposta().getIesReceptora().setNmPessoa((String) obj[i++]);
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			fichaProposta.getProposta().setPrograma(new Programa());
			fichaProposta.getProposta().getPrograma().inicializarVariaveis();
			
			if (ValidatorUtil.isNotEmpty(idProg)){
				fichaProposta.getProposta().getPrograma().setId(((BigDecimal) idProg).longValue());
				fichaProposta.getProposta().getPrograma().setNome((String) nmProg);
			}
			
			fichaProposta.getProposta().getPrograma().setModalidade(new ProgramaModalidade());
			fichaProposta.getProposta().getPrograma().getModalidade().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getPrograma().getModalidade().setNome((String) obj[i++]);
			fichaProposta.getProposta().getPrograma().setAreaConhecimento(new AreaConhecimento());
			fichaProposta.getProposta().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			fichaProposta.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			fichaProposta.getProposta().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getSituacao().setTipo(new TipoSituacaoProjeto());
			fichaProposta.getProposta().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getProposta().getSituacao().getTipo().setNome((String) obj[i++]);
			
			fichaProposta.setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal) obj[i++]).longValue()));
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String) obj[i++]);
			fichaProposta.setEtapaAvaliacao(new EtapaAvaliacao());
			fichaProposta.getEtapaAvaliacao().setId(parseLong(obj[i++]));
			fichaProposta.getEtapaAvaliacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			resultado.add(fichaProposta);

		}
		return resultado;
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAvaliacao} de acordo com as
	 * propostas não recomendadas
	 * 
	 * @param num
	 * @param ano
	 * @param nomePrograma
	 * @param ies
	 * @param area
	 * @param situacoes
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostaNaoRecomendada(Long num, Long ano, String nomePrograma, 
			Long ies, Long area, List<Long> situacoes, Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String selectMD = "SELECT   proposta.ID_PROPOSTA_MINTER_DINTER," +
				"					proposta.nr_prop_minter_dinter, " +
				"					proposta.an_prop_minter_dinter, " +
				"					programa.ID_PROGRAMA," +
				"					programa.nm_programa," +
				"					programa.CD_PROGRAMA_PPG," +
				"					pessoaCoord.ID_PESSOA AS idCoord," +
				"					pessoaCoord.NM_PESSOA AS nmCoord," +
				"					ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"					ir.DS_IDENTIFICADOR_REGISTRADO, " +
				"					email.ID_CORREIO_ELETRONICO, " +
				"					email.DS_CORREIO_ELETRONICO, " +
				"					tel.ID_TELEFONE, " +
				"					tel.CD_AREA, " +
				"					tel.NR_TELEFONE," +
				"					tpMD.ID_TIPO_MINTER_DINTER," +
				"					tpMD.DS_TIPO_MINTER_DINTER," +
				"					ies.ID_INSTITUICAO_ENSINO," +
				"					ies.sg_instituicao_ensino, " +
				"					pessoaIes.nm_pessoa," +
				"					iesR.ID_INSTITUICAO_ENSINO AS idIesR," +
				"					iesR.sg_instituicao_ensino AS sgIesR, " +
				"					pessoaIesR.nm_pessoa AS nmIesR, " +
				"					modalidade.ID_PROGRAMA_MODALIDADE," +
				"					modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					area.ID_AREA_AVALIACAO," +
				"					area.nm_area_avaliacao," +
				"					sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					tpSitProposta.ID_PROP_TP_SITUACAO," +
				"					tpSitProposta.NM_PROP_TP_SITUACAO," +
				"					fichaProposta.ID_FICHA_AVAL_MINTER_DINTER, " +
				"					preench.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 					etapa.ID_ETAPA_AVALIACAO, " +
				"					etapa.NM_ETAPA_AVALIACAO ";
		
		String fromMD = "FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta   " +
				"				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA   " +
				"				LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recons ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"				JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA   " +
				"				JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  " + 
				"				JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProposta.ID_PROPOSTA_MINTER_DINTER " +
				"				JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
				"				JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " +
				"				JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
				"				JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO " +
				"				JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE " +
				"				JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes ON relProgIes.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
				"					AND relProgIes.DT_FIM_VIGENCIA IS NULL " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relProgIes.ID_RELACIONAMENTO " +
				"				JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"				JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = papel.ID_PESSOA " +
				"				JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND ir.ID_TIPO_IDENTIFICADOR = :cpf " +
				"				LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND email.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) " +
				"					AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND tel.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) " +
				"					AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER " +
				"				JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO " +
				"				JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER ent ON ent.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
				"					AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER WHERE ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER) " +
				"				JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
		
		String whereMD = "	WHERE "+SQLUtil.gerarStringIn("tpSitProposta.ID_PROP_TP_SITUACAO", situacoes)+
				"				AND (preench.IN_APROVADA != :aprovado AND preench.IN_APROVADA_DOUTORADO != :aprovado) " +
				" 				AND recons.ID_RECONSIDERACAO IS NULL ";
		
		if (whereNumProposta){
			whereMD += " AND proposta.nr_prop_minter_dinter = :numero AND  proposta.an_prop_minter_dinter = :ano ";
		}
		if (wherePrograma)
			whereMD += " AND (" +
					"	UPPER(programa.nm_programa) LIKE ('%' || :nomePrograma || '%') " +
					") ";
		if (whereArea)
			whereMD += " AND area.ID_AREA_AVALIACAO = :area ";
		if (whereIes)
			whereMD += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereEtapa)
			whereMD += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		whereMD  += " ORDER BY  proposta.nr_prop_minter_dinter ASC, proposta.an_prop_minter_dinter ASC ";
		
		Query q = getEntityManager().createNativeQuery(selectMD+fromMD+whereMD);
		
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
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			PropostaMinterDinter prop = new PropostaMinterDinter();
			prop.inicializaDados();
			
			prop.setId(parseLong(obj[i++]));
			prop.setNumeroProposta(parseLong(obj[i++]));
			prop.setAnoProposta(parseLong(obj[i++]));
			
			Object idPrograma = obj[i++];
			Object nmPrograma = obj[i++];
			Object cdPrograma = obj[i++];
			
			prop.getPrograma().setId(parseLong(idPrograma));
			prop.getPrograma().setCodigo(parseString(cdPrograma));
			prop.getPrograma().setNome(parseString(nmPrograma));
	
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
			
			prop.getPrograma().setCoordenadorPrograma(new CoordenadorPrograma());
			prop.getPrograma().getCoordenadorPrograma().inicializaDados();
			prop.getPrograma().getCoordenadorPrograma().getRelacionamento().getSubPapel().setPessoa(coord);
			
			prop.setTipo(new TipoMinterDinter());
			prop.getTipo().setId(parseLong(obj[i++]));
			prop.getTipo().setDenominacao(parseString(obj[i++]));
			prop.setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			prop.getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			prop.getIesPromotora().setNmPessoa(parseString(obj[i++]));
			prop.setIesReceptora(new InstituicaoEnsino(parseLong(obj[i++])));
			prop.getIesReceptora().setSgInstituicaoEnsino(parseString(obj[i++]));
			prop.getIesReceptora().setNmPessoa(parseString(obj[i++]));
			prop.getPrograma().setModalidade(new ProgramaModalidade());
			prop.getPrograma().getModalidade().setId(parseLong(obj[i++]));
			prop.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			prop.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			prop.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			prop.getSituacao().setId(parseLong(obj[i++]));
			prop.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			prop.getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.setProposta(prop);
			ficha.setEtapaAvaliacao(new EtapaAvaliacao());
			ficha.getEtapaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getEtapaAvaliacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (!resultado.contains(ficha))
				resultado.add(ficha);

		}
		
		return resultado;
	}

	/**
	 * Recupera as {@link AreaAvaliacao} vinculadas à projetos não publicados
	 * 
	 * @return
	 */
	public List<AreaAvaliacao> findAreaAvaliacaoVinculadasProjetoNaoPublicada() {
		
		String hql = 	" SELECT DISTINCT area.id, area.nome ";
		
			 hql +=	" FROM FichaAvaliacaoMinterDinter fichaProjeto " +
			 		" JOIN fichaProjeto.proposta proposta " +
					" JOIN proposta.programa.areaConhecimento.areaAvaliacao area ";
		
		hql += 	" JOIN fichaProjeto.preenchimentoFicha preenchimentoFicha " +
				" WHERE area.id < :idAreaMaxima " +
				" AND preenchimentoFicha.dataDisponivel IS NULL " +
				" AND proposta.situacao.tipo.id = :analisadaArea";
		
		hql += " ORDER BY area.nome ";	
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		q.setParameter("analisadaArea", TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO);
		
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
			long anoProposta, long tipo, List<Long> area, boolean somenteReconsideracao, PaginacaoListagem paginacao){
		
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
		
		String projecao = "SELECT projeto.ID_PROPOSTA_MINTER_DINTER, " +
						  "		  projeto.NR_PROP_MINTER_DINTER," +
						  "		  projeto.AN_PROP_MINTER_DINTER," +
						  "		  programa.ID_PROGRAMA," +
						  "		  programa.CD_PROGRAMA_PPG, " +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO," +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA," +
						  "		  area.ID_AREA_AVALIACAO," +
						  "		  area.NM_AREA_AVALIACAO," +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE," +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE," +
						  "		  ficha.ID_FICHA_AVALIACAO," +
						  "		  fichaArea.ID_FICHA_AREA_AVALIACAO," +
						  "		  COALESCE(fichaProjeto.ID_FICHA_AVAL_MINTER_DINTER, 0)," +
						  "		  COALESCE(preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, 0)," +
						  "		  COALESCE(sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA, 0)," +
						  "		  COALESCE(tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID, :idNaoPreenchida)," +
						  "		  COALESCE(tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, :naoPreenchida)," +
						  "		  COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		
		String from = " FROM PPG_AVALIACAO.FICHA_AVALIACAO ficha " +
					  "		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacaoFicha ON situacaoFicha.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO" +
					  "		JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO" +
					  "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE" +
					  "		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
					  "			AND programa.ID_AREA_CONHECIMENTO_ATUAL = areaC.ID_AREA_CONHECIMENTO" +
					  "		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROGRAMA = programa.ID_PROGRAMA" +
					  "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA" +
					  "		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					  "		LEFT JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProjeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaProjeto.ID_PROPOSTA_MINTER_DINTER" +
					  "		LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProjeto.ID_FICHA_AVALIACAO_PREENCHIDA" +
					  "		LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA" +
					  "		LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH" +
					  "		LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA" +
					  "	WHERE situacaoFicha.TP_SIT_FICHA_AREA_AVALIACAO = :fichaAreaChancelada" +
					  "		AND EXISTS" +
					  "				(SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO c" +
					  "					JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER e ON e.ID_CONTEXTO_AVALIACAO = c.ID_CONTEXTO_AVALIACAO" +
					  "					WHERE c.ID_AREA_AVALIACAO  = fichaArea.ID_AREA_AVALIACAO" +
					  "						AND c.ID_ETAPA_AVALIACAO   = etapa.ID_ETAPA_AVALIACAO" +
					  "						AND e.ID_PROPOSTA_MINTER_DINTER     = projeto.ID_PROPOSTA_MINTER_DINTER" +
					  "				) ";
		String order = " ORDER BY projeto.ID_PROPOSTA_MINTER_DINTER";
		
		if (whereNumero)
			from += " AND projeto.NR_PROP_MINTER_DINTER = :num ";
		
		if (whereAno)
			from += " AND projeto.AN_PROP_MINTER_DINTER = :ano ";
		
		if (whereIes)
			from += " AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (whereNome){
			from += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nome")+
					"OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nome")+") ";
		}
		
		if (wherePeriodo)
			from += " AND etapa.ID_PERIODO_AVALIACAO = :periodo ";
		
		if (whereEtapa)
			from += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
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
		
		if (somenteReconsideracao)
			from  += "	AND EXISTS ( SELECT 1 FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitAvaliacaoM WHERE sitAvaliacaoM.ID_PROP_TP_SITUACAO = :idPropTpSituacao " +
								"	AND sitAvaliacaoM.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER) ";
		
		Query q = getEntityManager().createNativeQuery(projecao + from + order);
		
		q.setParameter("idNaoPreenchida", 0);
		q.setParameter("naoPreenchida", "NÃO PREENCHIDA");
		q.setParameter("fichaAreaChancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		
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
		
		if (somenteReconsideracao)
			q.setParameter("idPropTpSituacao", TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(projeto.ID_PROPOSTA_MINTER_DINTER) "+from+order);
			
			qCount.setParameter("fichaAreaChancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			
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
			
			if (somenteReconsideracao)
				qCount.setParameter("idPropTpSituacao", TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setMaxResults(paginacao.getMaxResult());
			q.setFirstResult(paginacao.getFirstResult());
		}
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(parseLong(obj[i++]));
			ficha.getProposta().setNumeroProposta(parseLong(obj[i++]));
			ficha.getProposta().setAnoProposta(parseLong(obj[i++]));
			ficha.getProposta().setPrograma(new Programa());
			ficha.getProposta().getPrograma().setId(parseLong(obj[i++]));
			ficha.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setNome(parseString(obj[i++]));
			
			ficha.getProposta().setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getProposta().getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getProposta().getIesPromotora().setNmPessoa(parseString(obj[i++]));
			
			ficha.getProposta().getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getProposta().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseInteger(obj[i++]), parseString(obj[i++])));
			ficha.getProposta().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getProposta().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.getPreenchimentoFicha().getFichaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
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
	
	public List<AbstractFichaAvaliacao> findByFichaProjeto(List<Long> fichasProjeto){
		
		String projecao = "SELECT projeto.ID_PROPOSTA_MINTER_DINTER, " +
						  "		  projeto.NR_PROP_MINTER_DINTER," +
						  "		  projeto.AN_PROP_MINTER_DINTER," +
						  "		  tipo.ID_TIPO_MINTER_DINTER," +
						  "		  tipo.DS_TIPO_MINTER_DINTER," +
						  "		  programa.ID_PROGRAMA," +
						  "		  programa.CD_PROGRAMA_PPG, " +
						  "		  programa.NM_PROGRAMA," +
						  "		  ies.ID_INSTITUICAO_ENSINO," +
						  "		  ies.SG_INSTITUICAO_ENSINO," +
						  "		  pessoaIes.NM_PESSOA," +
						  "		  area.ID_AREA_AVALIACAO," +
						  "		  area.NM_AREA_AVALIACAO," +
						  "		  modalidade.ID_PROGRAMA_MODALIDADE," +
						  "		  modalidade.NM_PROGRAMA_MODALIDADE," +
						  "		  ficha.ID_FICHA_AVALIACAO," +
						  "		  fichaArea.ID_FICHA_AREA_AVALIACAO," +
						  "		  areaF.ID_AREA_AVALIACAO AS ID_AREA_F," +
						  "		  areaF.NM_AREA_AVALIACAO AS NM_AREA_F," +
						  "		  etapa.ID_ETAPA_AVALIACAO," +
						  "		  periodo.ID_PERIODO_AVALIACAO," +
						  "		  periodo.NM_PERIODO_AVALIACAO," +
						  "		  fichaProjeto.ID_FICHA_AVAL_MINTER_DINTER," +
						  "		  preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
						  "		  sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA, " +
						  "		  tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID, " +
						  "		  tpSitPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, " +
						  "		  COALESCE(reconsideracao.ID_RECONSIDERACAO, 0) ";
		
		String from = " FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProjeto " +
					  "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProjeto.ID_FICHA_AVALIACAO_PREENCHIDA" +
					  "		JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitPreenc ON sitPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA" +
					  "		JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitPreenc ON tpSitPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitPreenc.ID_TP_SITUACAO_FICHA_PREENCH" +
					  "		LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA" +
					  "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO" +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO areaF ON areaF.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO" +
					  "		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					  "		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaProjeto.ID_PROPOSTA_MINTER_DINTER" +
					  "		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = projeto.ID_TIPO_MINTER_DINTER" +
					  "		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON projeto.ID_PROGRAMA = programa.ID_PROGRAMA" +
					  "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
					  "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = projeto.ID_IES_PROMOTORA" +
					  "		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					  "		JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					  "		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					  " WHERE "+SQLUtil.gerarStringIn("fichaProjeto.ID_FICHA_AVAL_MINTER_DINTER", fichasProjeto);
		String order = " ORDER BY projeto.ID_PROPOSTA_MINTER_DINTER";
		
		Query q = getEntityManager().createNativeQuery(projecao + from + order);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			
			ficha.getProposta().setId(parseLong(obj[i++]));
			ficha.getProposta().setNumeroProposta(parseLong(obj[i++]));
			ficha.getProposta().setAnoProposta(parseLong(obj[i++]));
			ficha.getProposta().setTipo(new TipoMinterDinter(parseLong(obj[i++]),parseString(obj[i++])));
			ficha.getProposta().setPrograma(new Programa());
			ficha.getProposta().getPrograma().setId(parseLong(obj[i++]));
			ficha.getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getProposta().getPrograma().setNome(parseString(obj[i++]));
			
			ficha.getProposta().setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getProposta().getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getProposta().getIesPromotora().setNmPessoa(parseString(obj[i++]));
			
			ficha.getProposta().getPrograma().setAreaConhecimento(new AreaConhecimento());
			ficha.getProposta().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseInteger(obj[i++]), parseString(obj[i++])));
			ficha.getProposta().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getProposta().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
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
	
}