package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;

/**
 * Dao responsável pela as consultas da Diligência
 * 
 * @author Taeko Elias
 *
 */
public class DiligenciaDao extends GenericDao {

	/**
	 * Responsável por recuperar o próximo número de {@link Diligencia}
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getNextNumeroDiligencia() throws DAOException{
		String hql = "SELECT MAX(diligencia.numero) " +
				"FROM Diligencia diligencia " +
				"WHERE diligencia.ano = :ano";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ano", new Long(CalendarUtil.getAnoAtual()));
		
		Long numeroMaximo = (Long)q.getSingleResult();
		
		return numeroMaximo != null ? numeroMaximo+1 : 1;
	}
	
	/**
	 * Recupera a quantidade {@link Diligencia} pendentes
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Long qntPendenteRetorno(Long consultor){
		String sql = "SELECT COUNT (DISTINCT dil.ID_DILIGENCIA) " +
				"FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"	JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"	JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				"	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				"	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON (ent.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"			AND ent.ID_ENT_AVALIATIVA_PROPOSTA = ( " +
				"													SELECT MAX(eap.ID_ENT_AVALIATIVA_PROPOSTA) " +
				"													FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA eap " +
				"														JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = eap.ID_CONTEXTO_AVALIACAO " +
				"														JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
				"													WHERE eap.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
				"														AND etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
				"										 		 ) " +
				"		) " +
				"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto ON contexto.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"	JOIN PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO conRel ON conRel.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				"	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = conRel.ID_RELACIONAMENTO " +
				"	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"WHERE sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA IN (:retornadaCapes, :retornadaCoordArea) " +
				" AND subPapel.ID_PESSOA = :consultor ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("consultor", consultor);
		q.setParameter("retornadaCapes", TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES);
		q.setParameter("retornadaCoordArea", TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_COORD_AREA);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
		
	}
	
	/**
	 * Recupera a quantidade de {@link Diligencia} em progresso
	 * 
	 * @param idPessoa
	 * @return
	 */
	public long qntDiligenciaEmProgresso(List<Long> areas){
		String sql = "SELECT COUNT (DISTINCT dil.ID_DILIGENCIA) " +
				"FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				"JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
				" JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"WHERE dil.ST_DILIGENCIA = :emProgresso " +
				" AND "+SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", areas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("emProgresso", Diligencia.EM_PROCESSO_DILIGENCIA);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Recupera a quantidade de {@link Diligencia} pendentes em análise
	 * 
	 * @return
	 */
	public long qntDiligenciasPendenteAnalise(){
		String sql = "SELECT COUNT (DISTINCT dil.ID_DILIGENCIA) " +
				"FROM PPG_AVALIACAO.DILIGENCIA dil " +
				" JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"WHERE dil.ST_DILIGENCIA = :emProgresso " +
				" AND sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA = :pendenteAnalise";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("emProgresso", Diligencia.EM_PROCESSO_DILIGENCIA);
		q.setParameter("pendenteAnalise", TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Recupera a quantidade de {@link Diligencia} pendentes de homologação pelo pró-reitor
	 * 
	 * @param listaIes
	 * @return
	 */
	public long qntDiligenciasPendenteHomologacaoProReitor(List<Long> listaIes){
		String sql = "SELECT COUNT (DISTINCT dil.ID_DILIGENCIA) " +
				"	  FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"	 	 JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		 JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA " +
				"		 JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal" +
				"		 JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		 JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE dil.ST_DILIGENCIA = :emProgresso " +
				"		AND sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA = :pendenteHom " +
				"		AND "+SQLUtil.gerarStringIn("propIes.ID_INSTITUICAO_ENSINO", listaIes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("emProgresso", Diligencia.EM_PROCESSO_DILIGENCIA);
		q.setParameter("pendenteHom", TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Recupera o número de relatório de {@link Diligencia} pendentes
	 * 
	 * @param areas
	 * @param idsEventoSAE
	 * @return
	 */
	public long qntRelatorioPendenteCadastro(List<Long> areas, List<Long> idsEventoSAE){
		String sql = "SELECT COUNT (DISTINCT diligencia.ID_DILIGENCIA) " +
				" FROM PPG_AVALIACAO.DILIGENCIA diligencia " +
				"	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = diligencia.ID_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDili ON tpSubDili.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.CLIENTELA_VISITA clientela ON subDiligencia.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				" WHERE tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = :pendenteRelatorio " +
				"	AND diligencia.ST_DILIGENCIA = :emProgresso " +
				"	AND tpSubDili.ID_TP_SUB_DILIGENCIA = :visita " +
				"	AND subDiligencia.DT_VISITA <= :hoje ";
		
		if(ValidatorUtil.isNotEmpty(idsEventoSAE))
			sql += "AND " + SQLUtil.gerarStringIn("clientela.ID_EVENTO_SAE", idsEventoSAE);
		
		if(ValidatorUtil.isNotEmpty(areas))
			sql += "	AND " + SQLUtil.gerarStringIn("clientela.ID_AREA_AVALIACAO", areas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("pendenteRelatorio", TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
		q.setParameter("emProgresso", Diligencia.EM_PROCESSO_DILIGENCIA);
		q.setParameter("visita", TipoSubDiligencia.VISITA);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	

	/**
	 * Método responsável por recuperar as {@link SubDiligencia} em processo
	 * 
	 * @param tipoDiligencia
	 * @param prazoMax
	 * @return
	 */
	public List<SubDiligencia> findDiligenciaEmProcessoByTipoPrazoMaximo(Long tipoDiligencia, Date prazoMax){
		
		boolean whereTipo = ValidatorUtil.isNotEmpty(tipoDiligencia) ? Boolean.TRUE : Boolean.FALSE;
		
		String sql = "SELECT dil.ID_DILIGENCIA, " +
				"			 dil.ID_TP_ETAPA, " +
				"			 subDil.ID_SUB_DILIGENCIA, " +
				"			 subDil.ID_TP_SUB_DILIGENCIA, " +
				"			 sitSubDilAtual.DH_CADASTRO, " +
				"			 sitSubDilAtual.ID_PESSOA_FISICA " +
				"	  FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"		JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDilAtual ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDilAtual.ID_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE dil.ST_DILIGENCIA = :emProcesso " +
				"		AND TRUNC(sitSubDilAtual.DH_CADASTRO) <= :prazoMax " +
				"		AND sitSubDilAtual.ID_TP_SITUACAO_SUB_DILIGENCIA IN (:enviada,:acordoData) ";
		
		if (whereTipo)
			sql += "		AND subDil.ID_TP_SUB_DILIGENCIA = :tipoSubDiligencia ";
		
		sql += " ORDER BY dil.ID_DILIGENCIA ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("emProcesso", Diligencia.EM_PROCESSO_DILIGENCIA);
		q.setParameter("prazoMax", prazoMax, TemporalType.DATE);
		q.setParameter("enviada", TipoSituacaoSubDiligencia.ENVIADA);
		q.setParameter("acordoData", TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA);
		
		if (whereTipo)
			q.setParameter("tipoSubDiligencia", tipoDiligencia);
		
		List<Object[]> lista = q.getResultList(); 
		
		List<SubDiligencia> resultado = new ArrayList<SubDiligencia>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			Diligencia dil = new Diligencia();
			dil.inicializarDados();
			SubDiligencia subDil = new SubDiligencia();
			subDil.inicializarDados();
			
			dil.setId(((BigDecimal) obj[i++]).longValue());
			dil.getTipoEtapa().setId(((BigDecimal) obj[i++]).longValue());
			subDil.setId(((BigDecimal) obj[i++]).longValue());
			subDil.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getSituacaoSubDiligencia().setDataCadastro((Date) obj[i++]);
			subDil.getSituacaoSubDiligencia().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			
			subDil.setDiligencia(dil);
			
			if (!resultado.contains(subDil)){
				resultado.add(subDil);
			} 
				
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por retornar o número de {@link Diligencia} expiradas
	 * 
	 * @return
	 */
	public Long qntDiligenciasExpiradas(){
		String sql = "SELECT COUNT( DISTINCT dil.ID_DILIGENCIA) " +
				"	  FROM PPG_AVALIACAO.DILIGENCIA dil " +
				"		JOIN PPG_AVALIACAO.SUB_DILIGENCIA sub ON sub.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSub ON sub.ID_SITUACAO_SUB_DILIGENCIA = sitSub.ID_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE sitSub.ID_TP_SITUACAO_SUB_DILIGENCIA = :prazoExpirado ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("prazoExpirado", TipoSituacaoSubDiligencia.PRAZO_DE_RESPOSTA_EXPIRADO);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Método responsável por retornar o número de {@link Diligencia} expiradas
	 * 
	 * @return
	 */
	public Diligencia findDiligenciaAtualFichaAvaliacaoProposta(Long idFichaAvaliacaoProposta){
		String sql = "select diligencia.id_diligencia, " + 
		    "	diligencia.dh_cadastro, " +
			"	diligencia.ds_usuario_ultima_alteracao, " + 
			"	diligencia.dh_ultima_alteracao, " + 
			"	diligencia.st_diligencia " +
			"from ppg_avaliacao.ficha_avaliacao_proposta " +
			"join ppg_pcn.prop_programa             on prop_programa.id_prop_programa = ficha_avaliacao_proposta.id_prop_programa " +
			"join ppg_avaliacao.diligencia_proposta on diligencia_proposta.id_prop_programa = ficha_avaliacao_proposta.id_prop_programa " +
			"join ppg_avaliacao.diligencia          on diligencia.id_diligencia = diligencia_proposta.id_diligencia " +
			"where ficha_avaliacao_proposta.id_ficha_avaliacao_proposta = :idFichaAvaliacaoProposta " + 
			"order by diligencia.dh_cadastro desc";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaAvaliacaoProposta", idFichaAvaliacaoProposta);
				
		List<Object[]> lista = q.getResultList();
		Diligencia diligencia = null;
		if(!lista.isEmpty()) {
			diligencia = new Diligencia();
			Object[] obj = lista.get(0);
			int i = 0;
			
			diligencia.setId(((BigDecimal) obj[i++]).longValue());
			diligencia.setDataCadastro((Date) obj[i++]);
			diligencia.setDsUsuarioUltimaAlteracao((String) obj[i++]);
			diligencia.setDhUltimaAlteracao((Date) obj[i++]);
			diligencia.setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
		}
		
		return diligencia;
	}	
	
}
