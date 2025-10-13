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
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Dao que centraliza as consultas das propostas de diligência
 * 
 * @author Taeko Elias
 *
 */
public class DiligenciaPropostaDao extends GenericDao {

	private static final long serialVersionUID = 1726419723689164249L;

	/**
	 * Recupera as {@link DiligenciaProposta} de acordo com o status de 
	 * {@link FichaAvaliacaoPreenchida} e o {@link TipoEtapa}
	 * 
	 * @param idFichaAvalPreenc
	 * @param status
	 * @param tipoEtapa
	 * @param reconsideracao 
	 * @param situacoes
	 * @return
	 * @throws SQLException
	 */
	public List<AbstractDiligencia> findDiligenciaPropostaByFichaPreencStatusTipoEtapa(Long idFichaAvalPreenc, Long status, Long tipoEtapa, Long subtipoEtapa, List<Long> situacoes) {
		
		boolean whereProposta = ValidatorUtil.isNotEmpty(idFichaAvalPreenc);
		boolean whereStatus = ValidatorUtil.isNotEmpty(status);
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(tipoEtapa);
		boolean whereSubtipoEtapa = ValidatorUtil.isNotEmpty(subtipoEtapa);
		
		String sql = "SELECT dilProp.ID_DILIGENCIA_PROPOSTA, " +
				"			 prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 dil.ID_DILIGENCIA, " +
				"			 dil.NR_DILIGENCIA, " +
				"			 dil.AN_DILIGENCIA, " +
				" 			 dil.ST_DILIGENCIA, " +
				"			 dil.DH_CADASTRO, " +
				"			 dil.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subetapa.ID_SUBTP_ETAPA, " +
				" 			 subetapa.NM_SUBTP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				"			 subDiligencia.DT_VISITA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA," +
				"			 sitSubDil.DS_DILIGENCIA_SITUACAO, " +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA " +
				" FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp " +
				" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.SUBTP_ETAPA subetapa ON subetapa.ID_SUBTP_ETAPA = dil.ID_SUBTP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				" WHERE 1 = 1 ";
		
		if (whereProposta)	
			sql += " AND dil.ID_FICHA_AVALIACAO_PREENCHIDA = :idFicha " ;
		if (whereStatus)	
			sql += " AND dil.st_diligencia = :status";
		if (whereTipoEtapa)
			sql += " AND etapa.ID_TP_ETAPA = :tpEtapa";
		if (whereSubtipoEtapa)
			sql += " AND dil.ID_SUBTP_ETAPA = :subtpEtapa";
		
		if (ValidatorUtil.isNotEmpty(situacoes))
			sql += " AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", situacoes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereProposta)	
			q.setParameter("idFicha", idFichaAvalPreenc);
		if (whereStatus)	
			q.setParameter("status", status);
		if (whereTipoEtapa)	
			q.setParameter("tpEtapa", tipoEtapa);
		if (whereSubtipoEtapa)	
			q.setParameter("subtpEtapa", subtipoEtapa);
		

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<AbstractDiligencia> resultado = new ArrayList<AbstractDiligencia>();
		
		for (Object[] obj :  result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			diligencia.getDiligencia().getSubtipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getSubtipoEtapa().setNmSubtipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			sub.setId(((BigDecimal) obj[i++]).longValue());
			
			Object dataVisita = obj[i++];
			
			if (dataVisita != null)
				sub.setDataVisita((Date) dataVisita);
			
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			if (!resultado.contains(diligencia)){
				diligencia.getSubDiligencias().add(sub);
				resultado.add(diligencia);
			}else {
				if (!resultado.get(resultado.indexOf(diligencia)).getSubDiligencias().contains(sub))
					resultado.get(resultado.indexOf(diligencia)).getSubDiligencias().add(sub);
			}
		}
		
		return resultado;
		
	}
	
	public Map<FichaAvaliacaoPreenchida, List<AbstractDiligencia>> findByFichaPreencStatusTipoEtapa(List<Long> idFichaAvalPreenc, Long status, Long tipoEtapa, List<Long> situacoes) {
		
		boolean whereStatus = ValidatorUtil.isNotEmpty(status);
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(tipoEtapa);
		
		String sql = "SELECT dilProp.ID_DILIGENCIA_PROPOSTA, " +
				"			 prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 dil.ID_DILIGENCIA, " +
				"			 dil.NR_DILIGENCIA, " +
				"			 dil.AN_DILIGENCIA, " +
				" 			 dil.ST_DILIGENCIA, " +
				"			 dil.DH_CADASTRO, " +
				"			 dil.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				"			 subDiligencia.DT_VISITA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA," +
				"			 sitSubDil.DS_DILIGENCIA_SITUACAO, " +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA " +
				" FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp " +
				" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				" WHERE "+SQLUtil.gerarStringIn("dil.ID_FICHA_AVALIACAO_PREENCHIDA", idFichaAvalPreenc);
		
		if (whereStatus)	
			sql += " AND dil.st_diligencia = :status";
		if (whereTipoEtapa)
			sql += " AND etapa.ID_TP_ETAPA = :tpEtapa";
		
		if (ValidatorUtil.isNotEmpty(situacoes))
			sql += " AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", situacoes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereStatus)	
			q.setParameter("status", status);
		if (whereTipoEtapa)	
			q.setParameter("tpEtapa", tipoEtapa);

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida, List<AbstractDiligencia>> resultado = new HashMap<FichaAvaliacaoPreenchida, List<AbstractDiligencia>>();
		
		for (Object[] obj :  result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			sub.setId(((BigDecimal) obj[i++]).longValue());
			
			Object dataVisita = obj[i++];
			
			if (dataVisita != null)
				sub.setDataVisita((Date) dataVisita);
			
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			if (!resultado.containsKey(diligencia.getDiligencia().getFichaAvalPreenchida()))
				resultado.put(diligencia.getDiligencia().getFichaAvalPreenchida(), new ArrayList<AbstractDiligencia>());
			
			if (!resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).contains(diligencia)){
				diligencia.getSubDiligencias().add(sub);
				resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).add(diligencia);
			}else {
				if (!resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).get(resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).indexOf(diligencia)).getSubDiligencias().contains(sub))
					resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).get(resultado.get(diligencia.getDiligencia().getFichaAvalPreenchida()).indexOf(diligencia)).getSubDiligencias().add(sub);
			}
		}
		
		return resultado;
		
	}
	
	private String montaFromFindGeral() {
		String sql =" FROM PPG_AVALIACAO.DILIGENCIA diligencia " +
				" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = diligencia.ID_TP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.SUBTP_ETAPA subetapa ON subetapa.ID_SUBTP_ETAPA = diligencia.ID_SUBTP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA diligenciaProposta ON diligenciaProposta.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
				"   INNER JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = diligenciaProposta.ID_PROP_PROGRAMA  " +
				"	INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"	INNER JOIN CORPORATIVO.AREA_AVALIACAO areaSubmissao ON proposta.ID_AREA_AVALIACAO_SUBMISSAO = areaSubmissao.ID_AREA_AVALIACAO " +
				"	INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA AND propostaIes.IN_IES_PRINCIPAL = :principal " +
				"	INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
				"	INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " ;
		return sql;
	}
	
	/**
	 * Recuperar todas as propostas de {@link DiligenciaProposta}
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param tipo
	 * @param status
	 * @param inicio
	 * @param fim
	 * @param areas
	 * @param situacoes
	 * @param idPessoaConsultor
	 * @param idPessoaCoord
	 * @param subtipoEtapaConsulta 
	 * @param paginacao
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public Map<InstituicaoEnsino, List<AbstractDiligencia>> findGeral(Long num, Long ano, Long numProposta, Long anoProposta, List<Long> ies, Long tipo, 
			Long status, Date inicio, Date fim, List<Long> areas, List<Long> areasSubmissao,List<Long> situacoes, Long idPessoaCoord, Long tipoEtapa, Long subtipoEtapa, List<Long> eventosVisita,PaginacaoListagem paginacao) throws IOException, SQLException{
		
		boolean whereNumeroAno = (num != null && num > 0) && (ano != null && ano > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereNumeroAnoProposta = (numProposta != null && numProposta > 0) && (anoProposta != null && anoProposta > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereIes = (ies != null && !ies.isEmpty()) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereStatus = (status != null && status > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereTipo = (tipo != null && tipo > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereData = (inicio != null && fim != null) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereCoor = (idPessoaCoord != null && idPessoaCoord > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereSit = (ValidatorUtil.isNotEmpty(situacoes)) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereTipoEtapa = (tipoEtapa != null && tipoEtapa > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereSubtipoEtapa = (subtipoEtapa != null && subtipoEtapa > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereEventos = (ValidatorUtil.isNotEmpty(eventosVisita)) ? Boolean.TRUE : Boolean.FALSE;
				
		String select = "SELECT diligencia.ID_DILIGENCIA, " +
				" 			 diligencia.NR_DILIGENCIA, " +
				" 			 diligencia.AN_DILIGENCIA, " +
				" 			 diligencia.DH_CADASTRO, " +
				" 			 diligencia.ST_DILIGENCIA, " +
				"			 diligencia.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subetapa.ID_SUBTP_ETAPA, " +
				" 			 subetapa.NM_SUBTP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA, " +
				"			 sitSubDil.DS_DILIGENCIA_SITUACAO, " +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				" 			 diligenciaProposta.ID_DILIGENCIA_PROPOSTA, " +
				"			 proposta.ID_PROP_PROGRAMA, " +
				"			 proposta.nr_solicitacao, " +
				"			 proposta.an_solicitacao, " +
				"			 area.ID_AREA_AVALIACAO," +
				"       	 area.NM_AREA_AVALIACAO," +
				"			 areaSubmissao.ID_AREA_AVALIACAO AS ID_AREA_SUBMISSAO," +
				"       	 areaSubmissao.NM_AREA_AVALIACAO AS NM_AREA_SUBMISSAO," +
				"			 propostaIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA ";
		
		String sql = montaFromFindGeral();
		
		if (whereEventos)
			sql += " LEFT JOIN PPG_AVALIACAO.CLIENTELA_VISITA clientela ON clientela.ID_SUB_DILIGENCIA = subDiligencia.ID_SUB_DILIGENCIA " +
				   "	AND "+SQLUtil.gerarStringIn("clientela.ID_EVENTO_SAE", eventosVisita);
		
		String where = " WHERE 1 = 1";
		
		if (whereNumeroAno)
			where += " AND diligencia.NR_DILIGENCIA = :numero AND diligencia.AN_DILIGENCIA = :ano ";
		if (whereNumeroAnoProposta)
			where += " AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
		if (whereIes)
			where += " AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		if (whereStatus)
			where += " AND diligencia.ST_DILIGENCIA = :status ";
		if (whereTipo)
			where += " AND tpSubDili.ID_TP_SUB_DILIGENCIA = :tipo ";
		if (whereData)
			where += " AND (diligencia.DH_CADASTRO BETWEEN :dataInicio AND :dataFim) ";
		if (ValidatorUtil.isNotEmpty(areas))
			where += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areas);
		if (whereCoor)
			where += " AND proposta.ID_PESSOA_FISICA_COORDENADOR = :idCoord ";
		if (whereSit)
			where += " AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", situacoes);
		if (whereTipoEtapa)
			where += " AND etapa.ID_TP_ETAPA = :tipoEtapa ";
		if (whereSubtipoEtapa)
			where += " AND subetapa.ID_SUBTP_ETAPA = :subtipoEtapa ";
		if (ValidatorUtil.isNotEmpty(areasSubmissao))
			where += " AND "+SQLUtil.gerarStringIn("areaSubmissao.ID_AREA_AVALIACAO", areasSubmissao);
		
		Query q = getEntityManager().createNativeQuery(select+sql+where);
		
		q.setParameter("principal", Boolean.TRUE);
		
		if (whereNumeroAno){
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		if	(whereNumeroAnoProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
		}
		if (whereStatus)
			q.setParameter("status", status);
		if (whereTipo)
			q.setParameter("tipo", tipo);
		if (whereData){
			q.setParameter("dataInicio", inicio);
			q.setParameter("dataFim", fim);
		}
		if (whereCoor)
			q.setParameter("idCoord", idPessoaCoord);
		
		if (whereTipoEtapa)
			q.setParameter("tipoEtapa", tipoEtapa);
		if (whereSubtipoEtapa)
			q.setParameter("subtipoEtapa", subtipoEtapa);
				
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT diligencia.ID_DILIGENCIA) " + sql + where);
			
			count.setParameter("principal", Boolean.TRUE);
			
			if (whereNumeroAno){
				count.setParameter("numero", num);
				count.setParameter("ano", ano);
			}
			if	(whereNumeroAnoProposta){
				count.setParameter("numeroProposta", numProposta);
				count.setParameter("anoProposta", anoProposta);
			}
			if (whereStatus)
				count.setParameter("status", status);
			if (whereTipo)
				count.setParameter("tipo", tipo);
			if (whereData){
				count.setParameter("dataInicio", inicio);
				count.setParameter("dataFim", fim);
			}
			if (whereCoor)
				count.setParameter("idCoord", idPessoaCoord);

			if (whereTipoEtapa)
				count.setParameter("tipoEtapa", tipoEtapa);
			if (whereSubtipoEtapa)
				count.setParameter("subtipoEtapa", subtipoEtapa);
						
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]> result = q.getResultList();
		
		Map<InstituicaoEnsino, List<AbstractDiligencia>> resultado = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			diligencia.getDiligencia().getSubtipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getSubtipoEtapa().setNmSubtipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			
			sub.setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			sub.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			diligencia.getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			diligencia.getProposta().getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().inicializaDados();
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			
			InstituicaoEnsino pIes = diligencia.getProposta().getIntituicaoEnsino().getInstituicao();
			
			if (!resultado.containsKey(pIes))
				resultado.put(pIes, new ArrayList<AbstractDiligencia>());
			
			if (!resultado.get(pIes).contains(diligencia)){
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				resultado.get(pIes).add(diligencia);
			} else {
				int index = resultado.get(pIes).indexOf(diligencia);
				
				if (!resultado.get(pIes).get(index).getSubDiligencias().contains(sub))
					resultado.get(pIes).get(index).getSubDiligencias().add(sub);
				
			}
			
		}
		
		return resultado;
		
	}
	
	public long findQtdDiligenciaCoordArea(List<Long> areasSubmissao, List<Long> situacoes, Long tipoEtapa, Long subtipoEtapa, Long status) {
		
		String sql = "SELECT COUNT(diligencia.ID_DILIGENCIA) "+ montaFromFindGeral();
		
		if (ValidatorUtil.isNotEmpty(situacoes))
			sql += " AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", situacoes);
		if (ValidatorUtil.isNotEmpty(tipoEtapa))
			sql += " AND etapa.ID_TP_ETAPA = :tipoEtapa ";
		if (ValidatorUtil.isNotEmpty(subtipoEtapa))
			sql += " AND subetapa.ID_SUBTP_ETAPA = :subtipoEtapa ";
		if (ValidatorUtil.isNotEmpty(areasSubmissao))
			sql += " AND "+SQLUtil.gerarStringIn("areaSubmissao.ID_AREA_AVALIACAO", areasSubmissao);
		if (ValidatorUtil.isNotEmpty(status))
			sql += " AND diligencia.ST_DILIGENCIA = :status ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(tipoEtapa))
			q.setParameter("tipoEtapa", tipoEtapa);
		if (ValidatorUtil.isNotEmpty(subtipoEtapa))
			q.setParameter("subtipoEtapa", subtipoEtapa);
		if (ValidatorUtil.isNotEmpty(status))
			q.setParameter("status", status);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
		
	}
	
	/**
	 * Método responsável por recuperar as {@link DiligenciaProposta} de acorodo com a 
	 * {@link Diligencia}
	 * 
	 * @param idsDiligencias
	 * @param paginacao
	 * @return
	 */
	public Map<InstituicaoEnsino, List<AbstractDiligencia>> findDiligenciaByIdDiligencia(List<Long> idsDiligencias,PaginacaoListagem paginacao){

		String select = "SELECT diligencia.ID_DILIGENCIA, " +
				" 			 diligencia.NR_DILIGENCIA, " +
				" 			 diligencia.AN_DILIGENCIA, " +
				" 			 diligencia.DH_CADASTRO, " +
				" 			 diligencia.ST_DILIGENCIA, " +
				"			 diligencia.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA," +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				" 			 diligenciaProposta.ID_DILIGENCIA_PROPOSTA, " +
				"			 proposta.ID_PROP_PROGRAMA, " +
				"			 proposta.nr_solicitacao, " +
				"			 area.ID_AREA_AVALIACAO," +
				"       	 area.NM_AREA_AVALIACAO," +
				"			 propostaIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA ";
		String sql =" FROM PPG_AVALIACAO.DILIGENCIA diligencia " +
					" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
					" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
					"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
					"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
					" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = diligencia.ID_TP_ETAPA " +
					" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA diligenciaProposta ON diligenciaProposta.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
					"   INNER JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = diligenciaProposta.ID_PROP_PROGRAMA  " +
					"	INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
					"	INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA AND propostaIes.IN_IES_PRINCIPAL = :principal " +
					"	INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
					"	INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					" WHERE "+SQLUtil.gerarStringIn("diligencia.ID_DILIGENCIA", idsDiligencias);
		
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		q.setParameter("principal", Boolean.TRUE);
		
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT diligencia.ID_DILIGENCIA) " + sql);
			
			count.setParameter("principal", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]> result = q.getResultList();
		
		Map<InstituicaoEnsino, List<AbstractDiligencia>> resultado = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			
			sub.setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().inicializaDados();
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			
			InstituicaoEnsino pIes = diligencia.getProposta().getIntituicaoEnsino().getInstituicao();
			
			if (!resultado.containsKey(pIes))
				resultado.put(pIes, new ArrayList<AbstractDiligencia>());
			
			if (!resultado.get(pIes).contains(diligencia)){
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				resultado.get(pIes).add(diligencia);
			} else {
				int index = resultado.get(pIes).indexOf(diligencia);
				
				if (!resultado.get(pIes).get(index).getSubDiligencias().contains(sub))
					resultado.get(pIes).get(index).getSubDiligencias().add(sub);
				
			}
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Recupera as {@link DiligenciaProposta} de acordo com a {@link AreaAvaliacao} e 
	 * {@link InstituicaoEnsino} 
	 * 
	 * @param idArea
	 * @param idIes
	 * @return
	 */
	public Map<PropostaPrograma, List<AbstractDiligencia>> findDiligenciaPropostaByAreaInstituicaoProposta(Long idArea, Long idIes){
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		
		String sql = "SELECT proposta.ID_PROP_PROGRAMA, proposta.NR_SOLICITACAO, proposta.AN_SOLICITACAO, " +
				"			 coalesce(proposta.NM_PROGRAMA, ''), coalesce(programa.ID_PROGRAMA, 0), coalesce(programa.NM_PROGRAMA, ''), " +
				"			 propIes.ID_PROP_PROGRAMA_IES, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA AS nomeIes, " +
				"	         area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, pessoaCoord.ID_PESSOA AS idPessoaCoord, pessoaCoord.NM_PESSOA AS nmCoord, " +
				"			 propSit.ID_PROP_SITUACAO, propTpSit.ID_PROP_TP_SITUACAO, propTpSit.NM_PROP_TP_SITUACAO, " +
				"			 modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
				"			 dilProposta.ID_DILIGENCIA_PROPOSTA,  " +
				"			 dil.ID_DILIGENCIA, dil.NR_DILIGENCIA, dil.AN_DILIGENCIA, dil.ST_DILIGENCIA, dil.DH_CADASTRO, dil.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 etapa.ID_TP_ETAPA, etapa.NM_TP_ETAPA, " +
				"			 subDil.ID_SUB_DILIGENCIA, subDilTp.ID_TP_SUB_DILIGENCIA, subDilTp.NM_TP_SUB_DILIGENCIA, " +
				"			 subDilSit.ID_SITUACAO_SUB_DILIGENCIA, subDilTpSit.ID_TP_SITUACAO_SUB_DILIGENCIA, subDilTpSit.NM_TP_SITUACAO_SUB_DILIGENCIA " +
				"	  FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProposta " +
				"		INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON dilProposta.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = dilProposta.ID_PROP_PROGRAMA " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON proposta.ID_PROP_PROGRAMA = propIes.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"		INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON propIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
				"		INNER JOIN PPG_PCN.PROP_SITUACAO propSit ON propSit.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO " +
				"		INNER JOIN PPG_PCN.PROP_TP_SITUACAO propTpSit ON propTpSit.ID_PROP_TP_SITUACAO = propSit.ID_PROP_TP_SITUACAO " +
				"		INNER JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR " +
				"		INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
				"		INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA subDilSit ON subDilSit.ID_SITUACAO_SUB_DILIGENCIA = subDil.ID_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA subDilTpSit ON subDilTpSit.ID_TP_SITUACAO_SUB_DILIGENCIA = subDilSit.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA subDilTp ON subDilTp.ID_TP_SUB_DILIGENCIA = subDil.ID_TP_SUB_DILIGENCIA " +
				"	 WHERE subDilTpSit.ID_TP_SITUACAO_SUB_DILIGENCIA = :aprovada " +
				"		AND subDilTp.ID_TP_SUB_DILIGENCIA = :visita " +
				"		AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereIes)
			sql +=	"		AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("aprovada", TipoSituacaoSubDiligencia.SOLICITACAO_APROVADO_CAPES);
		q.setParameter("visita", TipoSubDiligencia.VISITA);
		q.setParameter("area", idArea);
		if (whereIes)
			q.setParameter("ies", idIes);
		
		List<Object[]> result = q.getResultList();
		
		Map<PropostaPrograma, List<AbstractDiligencia>> resultado = new HashMap<PropostaPrograma, List<AbstractDiligencia>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaPrograma prop = new PropostaPrograma();
			prop.inicializaDados();
			
			DiligenciaProposta dilProposta = new DiligenciaProposta();
			dilProposta.inicializarDados();
			
			SubDiligencia subDil = new SubDiligencia();
			subDil.inicializarDados();
			
			prop.setId(((BigDecimal) obj[i++]).longValue());
			prop.setNumero(((BigDecimal) obj[i++]).longValue());
			prop.setAno(((BigDecimal) obj[i++]).longValue());
			prop.setNomePrograma((String) obj[i++]);
			prop.getPrograma().setId(((BigDecimal) obj[i++]).longValue());
			prop.getPrograma().setNome((String) obj[i++]);
			prop.getIntituicaoEnsino().inicializaDados();
			prop.getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			prop.getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			prop.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			prop.getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			prop.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			prop.getAreaAvaliacao().setNome((String) obj[i++]);
			prop.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			prop.getPessoa().setNmPessoa((String) obj[i++]);
			prop.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			prop.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			prop.getSituacao().getTipo().setNome((String) obj[i++]);
			prop.getModalidade().setId(((BigDecimal) obj[i++]).longValue());
			prop.getModalidade().setNome((String) obj[i++]);
			
			dilProposta.setId(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().setDataCadastro((Date) obj[i++]);
			dilProposta.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			dilProposta.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			subDil.setId(((BigDecimal) obj[i++]).longValue());
			subDil.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getTipoSubDiligencia().setNome((String) obj[i++]);
			subDil.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			if (!resultado.containsKey(prop)){
				resultado.put(prop, new ArrayList<AbstractDiligencia>());
			}
			
			if (!resultado.get(prop).contains(dilProposta)){
				dilProposta.setProposta(prop);
				dilProposta.getSubDiligencias().add(subDil);
				resultado.get(prop).add(dilProposta);
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar as Pendências de Relatório
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param tipo
	 * @param status
	 * @param inicio
	 * @param fim
	 * @param areas
	 * @param idsEventoSAE
	 * @return
	 */
	public Map<InstituicaoEnsino, List<AbstractDiligencia>> findGeralPendenciaRelatorio (Long num, Long ano, Long ies, Long tipo, Long status, Date inicio, Date fim, List<Long> areas, List<Long> idsEventoSAE){
		
		boolean whereNumeroAno = (num != null && num > 0) && (ano != null && ano > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereIes = (ies != null && ies > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereStatus = (status != null && status > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereTipo = (tipo != null && tipo > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereData = (inicio != null && fim != null) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereEventos = ValidatorUtil.isNotEmpty(idsEventoSAE) ? Boolean.TRUE : Boolean.FALSE;
		
		String sql = "SELECT diligencia.ID_DILIGENCIA, diligencia.NR_DILIGENCIA, diligencia.AN_DILIGENCIA, diligencia.DH_CADASTRO, diligencia.ST_DILIGENCIA, diligencia.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"		etapa.ID_TP_ETAPA, etapa.NM_TP_ETAPA, " +
				"		subDiligencia.ID_SUB_DILIGENCIA, " +
				"		tpSubDili.ID_TP_SUB_DILIGENCIA, tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"		sitSubDil.ID_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				"		diligenciaProposta.ID_DILIGENCIA_PROPOSTA, " +
				"		proposta.ID_PROP_PROGRAMA, area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
				"		propostaIes.ID_PROP_PROGRAMA_IES, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA " +
				"	FROM PPG_AVALIACAO.DILIGENCIA diligencia " +
				"	 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
				"	 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = diligencia.ID_TP_ETAPA " +
				"		INNER JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA diligenciaProposta ON diligenciaProposta.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = diligenciaProposta.ID_PROP_PROGRAMA  " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"		INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA AND propostaIes.IN_IES_PRINCIPAL = :principal " +
				"		INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN PPG_AVALIACAO.CLIENTELA_VISITA clientela ON subDiligencia.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				"	WHERE tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = :pedenteRelatorio " +
				"	AND subDiligencia.DT_VISITA <= :hoje ";
		
		if (whereNumeroAno)
			sql += " AND diligencia.NR_DILIGENCIA = :numero AND diligencia.AN_DILIGENCIA = :ano ";
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereStatus)
			sql += " AND diligencia.ST_DILIGENCIA = :status ";
		if (whereTipo)
			sql += " AND tpSubDili.ID_TP_SUB_DILIGENCIA = :tipo ";
		if (whereData)
			sql += " AND (diligencia.DH_CADASTRO BETWEEN :dataInicio AND :dataFim) ";
		if (ValidatorUtil.isNotEmpty(areas))
			sql += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areas);
		if (whereEventos)
			sql += "AND "+SQLUtil.gerarStringIn("clientela.ID_EVENTO_SAE", idsEventoSAE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("pedenteRelatorio", TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		if (whereNumeroAno){
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		if (whereIes)
			q.setParameter("ies", ies);
		if (whereStatus)
			q.setParameter("status", status);
		if (whereTipo)
			q.setParameter("tipo", tipo);
		if (whereData){
			q.setParameter("dataInicio", inicio);
			q.setParameter("dataFim", fim);
		}
		
		List<Object[]> result = q.getResultList();
		
		Map<InstituicaoEnsino, List<AbstractDiligencia>> resultado = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			
			sub.setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().inicializaDados();
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			
			InstituicaoEnsino pIes = diligencia.getProposta().getIntituicaoEnsino().getInstituicao();
			
			if (!resultado.containsKey(pIes))
				resultado.put(pIes, new ArrayList<AbstractDiligencia>());
			
			if (!resultado.get(pIes).contains(diligencia)){
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				resultado.get(pIes).add(diligencia);
			} else {
				int index = resultado.get(pIes).indexOf(diligencia);
				
				if (!resultado.get(pIes).get(index).getSubDiligencias().contains(sub))
					resultado.get(pIes).get(index).getSubDiligencias().add(sub);
				
			}
			
			
		}
		
		return resultado;

	}
	
	/**
	 * Método responsável por recuperar as {@link DiligenciaProposta} de acordo com os
	 * {@link TipoEtapa}
	 * 
	 * @param idsPropostas
	 * @param tpEtapa
	 * @return
	 */
	public Map<Long, List<DiligenciaProposta>> findDiligenciaPropostaByPropostasTipoEtapa (List<Long> idsPropostas, Long tpEtapa, Long subTpEtapa){
		String sql = "SELECT prop.ID_PROP_PROGRAMA, "
				+ "			 dilProp.ID_DILIGENCIA_PROPOSTA, "
				+ "			 dil.ID_DILIGENCIA, "
				+ "			 dil.NR_DILIGENCIA, "
				+ "			 dil.AN_DILIGENCIA, " 
				+ "			 dil.ID_FICHA_AVALIACAO_PREENCHIDA, "
				+ "          dil.st_diligencia, "
				+ "          subdil.id_sub_diligencia, "
				+ "          subdil.id_tp_sub_diligencia "
				+ "	  FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp "
				+ "		JOIN PPG_AVALIACAO.DILIGENCIA dil ON dil.ID_DILIGENCIA = dilProp.ID_DILIGENCIA "
				+ "		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON dil.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				+ "     LEFT JOIN ppg_avaliacao.sub_diligencia subdil ON dil.ID_DILIGENCIA = subdil.id_diligencia "
				+ "	  WHERE etapa.ID_TP_ETAPA = :tpEtapa "
				+ "		AND etapa.ID_SUBTP_ETAPA = :subTpEtapa "
				+ "		AND "+SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", idsPropostas)
				+" order by dil.id_diligencia desc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("subTpEtapa", subTpEtapa);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<DiligenciaProposta>> resultado = new HashMap<Long, List<DiligenciaProposta>>();
		
		for (Object[] obj : result){
			
			int i = 0;
		
			DiligenciaProposta dilProp = new DiligenciaProposta();
			dilProp.inicializarDados();
			
			dilProp.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			dilProp.setId(((BigDecimal) obj[i++]).longValue());
			dilProp.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			dilProp.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			dilProp.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			dilProp.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			dilProp.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			SubDiligencia subDil = new SubDiligencia();
			subDil.setId(parseLong(obj[i++]));
			TipoSubDiligencia subTipo = new TipoSubDiligencia();
			subTipo.setId(parseLong(obj[i++]));
			subDil.setTipoSubDiligencia(subTipo);
			
			dilProp.setSubDiligencias(new ArrayList<SubDiligencia>());
			dilProp.getSubDiligencias().add(subDil);
			
			if(!resultado.containsKey(dilProp.getProposta().getId())){
				resultado.put(dilProp.getProposta().getId(),new ArrayList<DiligenciaProposta>());
				resultado.get(dilProp.getProposta().getId()).add(dilProp);
			} else if (!resultado.get(dilProp.getProposta().getId()).contains(dilProp))
				resultado.get(dilProp.getProposta().getId()).add(dilProp);
			else {
				int indexDilProp = resultado.get(dilProp.getProposta().getId()).indexOf(dilProp);
				if (!resultado.get(dilProp.getProposta().getId()).get(indexDilProp).getSubDiligencias().contains(subDil))
					resultado.get(dilProp.getProposta().getId()).get(indexDilProp).getSubDiligencias().add(subDil);
			}
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Recupera todas as {@link DiligenciaProposta} disponiveis para visualização pelo 
	 * coordenador da proposta
	 * 
	 * @param num
	 * @param ano
	 * @param ies
	 * @param tipo
	 * @param status
	 * @param inicio
	 * @param fim
	 * @param areas
	 * @param situacoes
	 * @param idPessoaConsultor
	 * @param idPessoaCoord
	 * @param paginacao
	 * @return
	 */
	public Map<InstituicaoEnsino, List<AbstractDiligencia>> findDiligenciasByCoordProposta( Long idPessoaCoord){
		
		String select = "SELECT diligencia.ID_DILIGENCIA, " +
				" 			 diligencia.NR_DILIGENCIA, " +
				" 			 diligencia.AN_DILIGENCIA, " +
				" 			 diligencia.DH_CADASTRO, " +
				" 			 diligencia.ST_DILIGENCIA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA," +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				" 			 diligenciaProposta.ID_DILIGENCIA_PROPOSTA, " +
				"			 proposta.ID_PROP_PROGRAMA, " +
				"			 area.ID_AREA_AVALIACAO," +
				"       	 area.NM_AREA_AVALIACAO," +
				"			 propostaIes.ID_PROP_PROGRAMA_IES," +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA ";
		String sql =" FROM PPG_AVALIACAO.DILIGENCIA diligencia " +
					" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
					" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
					"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
					"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
					" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = diligencia.ID_TP_ETAPA " +
					" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA diligenciaProposta ON diligenciaProposta.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
					"   INNER JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = diligenciaProposta.ID_PROP_PROGRAMA  " +
					"	INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
					"	INNER JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA AND propostaIes.IN_IES_PRINCIPAL = :principal " +
					"	INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
					"	INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					" WHERE tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA NOT IN (:pendenteAnalise, :recusada, :retornada, :aprovada, :pendenteCoordArea, :recusadaCoordArea) " +
					"	 AND tpSubDili.ID_TP_SUB_DILIGENCIA IN (:tipoVisita, :tipoDocumental)"
					+ "  AND proposta.ID_PESSOA_FISICA_COORDENADOR = :idCoord ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("pendenteAnalise", TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES);
		q.setParameter("recusada", TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADO_CAPES);
		q.setParameter("retornada", TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES);
		q.setParameter("aprovada", TipoSituacaoSubDiligencia.SOLICITACAO_APROVADO_CAPES);
		q.setParameter("pendenteCoordArea", TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA);
		q.setParameter("recusadaCoordArea", TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADA_COORD_AREA);
		
		q.setParameter("tipoVisita", TipoSubDiligencia.VISITA);
		q.setParameter("tipoDocumental", TipoSubDiligencia.DOCUMENTAL);
		
		q.setParameter("idCoord", idPessoaCoord);
		
		List<Object[]> result = q.getResultList();
		
		Map<InstituicaoEnsino, List<AbstractDiligencia>> resultado = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			
			sub.setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.setProposta(new PropostaPrograma());
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().inicializaDados();
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			
			InstituicaoEnsino pIes = diligencia.getProposta().getIntituicaoEnsino().getInstituicao();
			
			if (!resultado.containsKey(pIes))
				resultado.put(pIes, new ArrayList<AbstractDiligencia>());
			
			if (!resultado.get(pIes).contains(diligencia)){
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				resultado.get(pIes).add(diligencia);
			} else {
				int index = resultado.get(pIes).indexOf(diligencia);
				
				if (!resultado.get(pIes).get(index).getSubDiligencias().contains(sub))
					resultado.get(pIes).get(index).getSubDiligencias().add(sub);
				
			}	
		}
		return resultado;
	}
	
	public List<AbstractDiligencia> findDiligenciasReenvioByConsultor(Long num, Long ano, Long numProposta, Long anoProposta, List<Long> ies, Long tipo, 
			Long status, Date inicio, Date fim, List<Long> areas, Long tipoEtapa, Long subtipoEtapa, Long idConsultor) throws SQLException{
		
		boolean whereNumeroAno = (num != null && num > 0) && (ano != null && ano > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereNumeroAnoProposta = (numProposta != null && numProposta > 0) && (anoProposta != null && anoProposta > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereIes = (ies != null && !ies.isEmpty()) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereStatus = (status != null && status > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereTipo = (tipo != null && tipo > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereData = (inicio != null && fim != null) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereTipoEtapa = (tipoEtapa != null && tipoEtapa > 0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereSubtipoEtapa = (subtipoEtapa != null && subtipoEtapa > 0) ? Boolean.TRUE : Boolean.FALSE;
		
		String sql = "SELECT dil.ID_DILIGENCIA, dil.NR_DILIGENCIA, dil.AN_DILIGENCIA, dil.DH_CADASTRO, dil.ST_DILIGENCIA, dil.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 etapa.ID_TP_ETAPA, etapa.NM_TP_ETAPA, subetapa.ID_SUBTP_ETAPA, subetapa.NM_SUBTP_ETAPA, subDil.ID_SUB_DILIGENCIA, tpSubDili.ID_TP_SUB_DILIGENCIA, tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA, sitSubDilAtual.DS_DILIGENCIA_SITUACAO, tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 dilProp.ID_DILIGENCIA_PROPOSTA, prop.ID_PROP_PROGRAMA, prop.nr_solicitacao, area.ID_AREA_AVALIACAO,area.NM_AREA_AVALIACAO, " +
				"			 propostaIes.ID_PROP_PROGRAMA_IES,ies.ID_INSTITUICAO_ENSINO,ies.SG_INSTITUICAO_ENSINO,pessoaIes.NM_PESSOA " +
				"	FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"		JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				"		JOIN PPG_AVALIACAO.SUBTP_ETAPA subetapa ON subetapa.ID_SUBTP_ETAPA = dil.ID_SUBTP_ETAPA " +
				"		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propostaIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON (ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"								AND ent.ID_ENT_AVALIATIVA_PROPOSTA = ( " +
				"																SELECT MAX(eap.ID_ENT_AVALIATIVA_PROPOSTA) " +
				"																FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA eap " +
				"																	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = eap.ID_CONTEXTO_AVALIACAO " +
				"																	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO et ON et.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
				"																WHERE eap.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"																	AND et.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				"															 )" +
				"							)" +
				"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto ON contexto.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"		JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO conRel ON conRel.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				"		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = conRel.ID_RELACIONAMENTO " +
				"		JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"		JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDil.ID_TP_SUB_DILIGENCIA " +
				"	WHERE sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA IN (:retornadaCapes, :retornadaCoordArea) " +
				"	 AND subPapel.ID_PESSOA = :consultor ";
		
		if (whereNumeroAno)
			sql += " AND dil.NR_DILIGENCIA = :numero AND dil.AN_DILIGENCIA = :ano ";
		if (whereNumeroAnoProposta)
			sql += " AND prop.nr_solicitacao = :numeroProposta AND prop.an_solicitacao = :anoProposta ";
		if (whereIes)
			sql += " AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		if (whereStatus)
			sql += " AND dil.ST_DILIGENCIA = :status ";
		if (whereTipo)
			sql += " AND tpSubDili.ID_TP_SUB_DILIGENCIA = :tipo ";
		if (whereData)
			sql += " AND (dil.DH_CADASTRO BETWEEN :dataInicio AND :dataFim) ";
		if (ValidatorUtil.isNotEmpty(areas))
			sql += " AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areas);
		if (whereTipoEtapa)
			sql += " AND etapa.ID_TP_ETAPA = :tipoEtapa ";
		if (whereSubtipoEtapa)
			sql += " AND subetapa.ID_SUBTP_ETAPA = :subtipoEtapa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("consultor", idConsultor);
		q.setParameter("retornadaCapes", TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES);
		q.setParameter("retornadaCoordArea", TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_COORD_AREA);
		
		if (whereNumeroAno){
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		if	(whereNumeroAnoProposta){
			q.setParameter("numeroProposta", numProposta);
			q.setParameter("anoProposta", anoProposta);
		}
		if (whereStatus)
			q.setParameter("status", status);
		if (whereTipo)
			q.setParameter("tipo", tipo);
		if (whereData){
			q.setParameter("dataInicio", inicio);
			q.setParameter("dataFim", fim);
		}
		
		if (whereTipoEtapa)
			q.setParameter("tipoEtapa", tipoEtapa);
		if (whereSubtipoEtapa)
			q.setParameter("subtipoEtapa", subtipoEtapa);
		
		List<Object[]> result = q.getResultList();
		
		List<AbstractDiligencia> resultado = new ArrayList<AbstractDiligencia>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			DiligenciaProposta diligencia = new DiligenciaProposta();
			diligencia.inicializarDados();
			
			diligencia.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().setDataCadastro((Date) obj[i++]);
			diligencia.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			diligencia.getDiligencia().getSubtipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getDiligencia().getSubtipoEtapa().setNmSubtipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			
			sub.setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			sub.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().inicializaDados();
			diligencia.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getAreaAvaliacao().setNome((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().inicializaDados();
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			diligencia.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) obj[i++]);
			
			if (!resultado.contains(diligencia)){
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				resultado.add(diligencia);
			} else {
				int index = resultado.indexOf(diligencia);
				
				if (!resultado.get(index).getSubDiligencias().contains(sub))
					resultado.get(index).getSubDiligencias().add(sub);
				
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as {@link DiligenciaProposta} de acordo com o status de 
	 * {@link FichaAvaliacaoPreenchida} e o {@link TipoEtapa}
	 * 
	 * @param idFichaAvalPreenc
	 * @param status
	 * @param tipoEtapa
	 * @param situacoes
	 * @return
	 * @throws SQLException
	 */
	public AbstractDiligencia findById(Long idDiligenciaProposta) {
		
		String sql = "SELECT dilProp.ID_DILIGENCIA_PROPOSTA, " +
				"			 prop.ID_PROP_PROGRAMA, " +
				"			 prop.NR_SOLICITACAO, " +
				"			 prop.AN_SOLICITACAO, " +
				"			 dil.ID_DILIGENCIA, " +
				"			 dil.NR_DILIGENCIA, " +
				"			 dil.AN_DILIGENCIA, " +
				" 			 dil.ST_DILIGENCIA, " +
				"			 dil.DH_CADASTRO, " +
				"			 dil.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				" 			 etapa.ID_TP_ETAPA, " +
				" 			 etapa.NM_TP_ETAPA, " +
				" 			 subDiligencia.ID_SUB_DILIGENCIA, " +
				"			 subDiligencia.DT_VISITA, " +
				" 			 tpSubDili.ID_TP_SUB_DILIGENCIA, " +
				" 			 tpSubDili.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA," +
				"			 sitSubDil.DS_DILIGENCIA_SITUACAO, " +
				" 	         tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA " +
				" FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp " +
				" 	INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				" 	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" 	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"   INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				" WHERE dilProp.ID_DILIGENCIA_PROPOSTA = :idDilProp ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDilProp", idDiligenciaProposta);

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		AbstractDiligencia resultado = new DiligenciaProposta();
		
		for (Object[] obj :  result){
			
			int i = 0;
			
			((DiligenciaProposta) resultado).inicializarDados();
			resultado.setId(((BigDecimal) obj[i++]).longValue());
			((DiligenciaProposta) resultado).getProposta().setId(((BigDecimal) obj[i++]).longValue());
			((DiligenciaProposta) resultado).getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
			((DiligenciaProposta) resultado).getProposta().setAno(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().setDataCadastro((Date) obj[i++]);
			resultado.getDiligencia().getFichaAvalPreenchida().setId(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			resultado.getDiligencia().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
			
			SubDiligencia sub = new SubDiligencia();
			sub.inicializarDados();
			sub.setId(((BigDecimal) obj[i++]).longValue());
			
			Object dataVisita = obj[i++];
			
			if (dataVisita != null)
				sub.setDataVisita((Date) dataVisita);
			
			sub.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getTipoSubDiligencia().setNome((String) obj[i++]);
			sub.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			sub.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			sub.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			if (!resultado.getSubDiligencias().contains(sub))
				resultado.getSubDiligencias().add(sub);
			
		}
		
		return resultado;
		
	}
	
}