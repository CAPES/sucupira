package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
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
import br.gov.capes.comum.ppg_minter_dinter.adapter.dao.IAcessoPropostasMinterDinterCoordAreaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoPropostasMinterDinterCoordArea;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;

/**
 * Dao responsável por realizar as consultas referentes ao acesso de propostas Minter/Dinter
 * pelo coordenador de área
 * 
 * @author Breno Pessoa
 *
 */
public class AcessoPropostasMinterDinterCoordAreaDao extends GenericDao implements IAcessoPropostasMinterDinterCoordAreaDao{
	
	/**
	 * Recupera as permissões de acordo com a área e as propostas informadas
	 * 
	 * @param idArea
	 * @param idTipoEtapa
	 * @param tipoAcesso
	 * @param propostas
	 * @return
	 */
	public Map<Long, AcessoPropostasMinterDinterCoordArea> findByAreaProposta(long idArea, long idTipoEtapa, long tipoAcesso, List<PropostaMinterDinter> propostas, List<Long> eventos) {
		String hql = "SELECT permissao.id, permissao.proposta.id, " +
				"permissao.areaAvaliacao.id, permissao.dataInicial, " +
				"permissao.dataFinal " +
				"FROM AcessoPropostasMinterDinterCoordArea permissao " +
				"WHERE permissao.areaAvaliacao.id = :idArea " +
				"AND permissao.tipoEtapa.id = :idTipoEtapa " +
				"AND permissao.tipoAcesso = :tipoAcesso ";
		
		if(ValidatorUtil.isNotEmpty(propostas))
			hql += "AND " + SQLUtil.gerarStringInPersistDB("permissao.proposta.id", propostas);
		
		if(ValidatorUtil.isNotEmpty(eventos))
			hql += "AND " + SQLUtil.gerarStringIn("permissao.eventoSAE", eventos);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("tipoAcesso", tipoAcesso);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, AcessoPropostasMinterDinterCoordArea> mapaPermissoes = new HashMap<Long, AcessoPropostasMinterDinterCoordArea>();
		
		for(Object obj : lista){
			Object[] permissao = (Object[])obj;
			
			AcessoPropostasMinterDinterCoordArea p = new AcessoPropostasMinterDinterCoordArea();
			p.inicializaDados();
			
			int i = 0;
			
			p.setId((Long)permissao[i++]);
			p.getProposta().setId((Long)permissao[i++]);
			p.getAreaAvaliacao().setId((Long)permissao[i++]);
			p.setDataInicial((Date)permissao[i++]);
			p.setDataFinal((Date)permissao[i++]);
			
			mapaPermissoes.put(p.getProposta().getId(), p);
		}
		
		return mapaPermissoes;
	}
	private String montaFromFindPropostas() {
		String sql = "	  FROM PPG_MINTER_DINTER.PERMISSAO_PROD_MD_COORD_AREA acessoProjeto" +
				"		JOIN ppg_minter_dinter.proposta_minter_dinter projeto on acessoProjeto.ID_PROPOSTA_MINTER_DINTER=projeto.id_proposta_minter_dinter" +
				"		JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA" +
				"		JOIN corporativo.area_conhecimento areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" ;
		return sql;
	}
	/**
	 * Recupera as {@link PropostaMinterDinter} permitidas
	 * 
	 * @param idAreas
	 * @param idTipoEtapa
	 * @param tipoAcesso
	 * @return
	 */
	public List<PropostaMinterDinter> findPropostasPermitidas(List<Long> idAreas, long idTipoEtapa, long tipoAcesso, List<Long> eventos) {
		String hql = "SELECT projeto.ID_PROPOSTA_MINTER_DINTER " + montaFromFindPropostas();
		hql += "	  WHERE areaConhecimento.id_area_avaliacao=acessoProjeto.ID_AREA_AVALIACAO" +
				"		and acessoProjeto.ID_TIPO_ETAPA=:idTipoEtapa" +
				"		and acessoProjeto.TP_ACESSO=:tipoAcesso" +
				"		and (" +
				"				(acessoProjeto.DT_INICIAL<=:hoje and acessoProjeto.DT_FINAL is null) " +
				"				or " +
				"				(acessoProjeto.DT_FINAL is not null and (:hoje between acessoProjeto.DT_INICIAL and acessoProjeto.DT_FINAL))" +
				"			)";
		
		if (ValidatorUtil.isNotEmpty(idAreas))
			hql += " AND "+ SQLUtil.gerarStringIn("areaConhecimento.id_area_avaliacao", idAreas);
		
		if (ValidatorUtil.isNotEmpty(eventos))
			hql += " AND "+ SQLUtil.gerarStringIn("acessoProjeto.ID_EVENTO_SAE",eventos);
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("hoje", new Date(),TemporalType.DATE);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("tipoAcesso", tipoAcesso);
		
		List<PropostaMinterDinter> lista = new ArrayList<PropostaMinterDinter>();
		
		for (Object obj: q.getResultList()){
			PropostaMinterDinter pmd = new PropostaMinterDinter();
			pmd.setId(parseLong(obj));
			
			if (!lista.contains(pmd))
				lista.add(pmd);
		}
		
		return lista;
	}
	public long findQtdPropostasAvaliacaoCoordArea(List<Long> idAreas, List<Long> eventos, long idTipoEtapa) {
		String sql = "SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ montaFromFindPropostas();
		sql += "	  WHERE areaConhecimento.id_area_avaliacao=acessoProjeto.ID_AREA_AVALIACAO" +
				"		and acessoProjeto.ID_TIPO_ETAPA=:idTipoEtapa" +
				"		and acessoProjeto.TP_ACESSO=:tipoAcesso" +
				"		and (" +
				"				(acessoProjeto.DT_INICIAL<=:hoje and acessoProjeto.DT_FINAL is null) " +
				"				or " +
				"				(acessoProjeto.DT_FINAL is not null and (:hoje between acessoProjeto.DT_INICIAL and acessoProjeto.DT_FINAL))" +
				"			)";
		
		if (ValidatorUtil.isNotEmpty(idAreas))
			sql += " AND "+ SQLUtil.gerarStringIn("areaConhecimento.id_area_avaliacao", idAreas);
		
		if (ValidatorUtil.isNotEmpty(eventos))
			sql += " AND "+ SQLUtil.gerarStringIn("acessoProjeto.ID_EVENTO_SAE",eventos);
		
		Query count = getEntityManager().createNativeQuery(sql);
		count.setParameter("hoje", new Date(), TemporalType.DATE);
		count.setParameter("idTipoEtapa", idTipoEtapa);
		count.setParameter("tipoAcesso", AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA);
		
		return ((BigDecimal) count.getSingleResult()).longValue();
	}

	public boolean existemPropostaMinterDinterPermitida(List<Long> idAreas, long tipoAcesso, List<Long> eventos){
		
		String sql = "SELECT COUNT (*) " +
				"	  FROM PPG_MINTER_DINTER.PERMISSAO_PROD_MD_COORD_AREA " +
				"	  WHERE ((DT_INICIAL <= :hoje AND DT_FINAL IS NULL) " +
				"			OR (DT_FINAL IS NOT NULL AND :hoje BETWEEN DT_INICIAL AND DT_FINAL)) " +
				"		AND TP_ACESSO = :tpAcesso ";
		
		if (ValidatorUtil.isNotEmpty(idAreas))
			sql += "		AND "+ SQLUtil.gerarStringIn("ID_AREA_AVALIACAO", idAreas);
		if (ValidatorUtil.isNotEmpty(eventos))
			sql += "		AND "+ SQLUtil.gerarStringIn("ID_EVENTO_SAE", eventos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("tpAcesso", tipoAcesso);
		
		return ((BigDecimal) q.getSingleResult()).longValue() > 0;
		
	}
	
}
