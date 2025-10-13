package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_pcn.adapter.dao.IAcessoPropostasCoordAreaDao;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável realizar as consultas que diz respeito às permissões de visualização de 
 * propostas pelos coordenadores de área
 *
 * @author Thalisson Muriel
 *
 */
public class AcessoPropostasCoordAreaDao extends GenericDao implements IAcessoPropostasCoordAreaDao{
	
	/**
	 * Recupera as permissões de acordo com a área e as propostas informadas
	 * 
	 * A chave do mapa é o ID da proposta.
	 * 
	 * @param idArea
	 * @param idTipoEtapa
	 * @param tipoAcesso
	 * @param propostas
	 * @return
	 */
	public Map<Long, AcessoPropostasCoordArea> findByAreaProposta(long idArea, long idTipoEtapa, long tipoAcesso, long eventoSAE, List<PropostaPrograma> propostas) {
		String hql = "SELECT permissao.id, permissao.proposta.id, " +
				"permissao.areaAvaliacao.id, permissao.dataInicial, " +
				"permissao.dataFinal " +
				"FROM AcessoPropostasCoordArea permissao " +
				"WHERE permissao.areaAvaliacao.id = :idArea " +
				"AND permissao.tipoEtapa.id = :idTipoEtapa " +
				"AND permissao.tipoAcesso = :tipoAcesso ";
		
		if (eventoSAE > 0) {
			hql += " AND permissao.eventoSAE = :eventoSAE ";
		} else {
			hql += "AND permissao.eventoSAE IS NULL ";
		}
		
		if(ValidatorUtil.isNotEmpty(propostas))
			hql += "AND " + SQLUtil.gerarStringInPersistDB("permissao.proposta.id", propostas);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("tipoAcesso", tipoAcesso);
		if (eventoSAE > 0) {
			q.setParameter("eventoSAE", eventoSAE);
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, AcessoPropostasCoordArea> mapaPermissoes = new HashMap<Long, AcessoPropostasCoordArea>();
		
		for(Object obj : lista){
			Object[] permissao = (Object[])obj;
			
			AcessoPropostasCoordArea p = new AcessoPropostasCoordArea();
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
	
	/**
	 * Recupera as propostas dos coordenadores de área permitidas
	 * 
	 * @param idAreas
	 * @param idTipoEtapa
	 * @param tipoAcesso
	 * @return
	 */
	public List<PropostaPrograma> findPropostasPermitidas(List<Long> idAreas, long idTipoEtapa, long tipoAcesso, List<Long> eventos) {
		String hql = "SELECT distinct proposta " +
				"FROM AcessoPropostasCoordArea acesso " +
				"JOIN acesso.proposta proposta " +
				"WHERE proposta.areaAvaliacao.id = acesso.areaAvaliacao.id " +
				"AND acesso.tipoEtapa.id = :idTipoEtapa " +
				"AND acesso.tipoAcesso = :tipoAcesso " +
				"AND (" +
				"(acesso.dataInicial <= :hoje AND acesso.dataFinal IS NULL) " +
				"OR (:hoje IS NOT NULL AND :hoje BETWEEN acesso.dataInicial AND acesso.dataFinal) " +
				")";
		
		if (ValidatorUtil.isNotEmpty(idAreas))
			hql += " AND "+ SQLUtil.gerarStringIn("acesso.areaAvaliacao.id", idAreas);
		
		if (ValidatorUtil.isNotEmpty(eventos))
			hql += " AND "+ SQLUtil.gerarStringIn("acesso.eventoSAE", eventos);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("hoje", new Date());
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("tipoAcesso", tipoAcesso);
		
		@SuppressWarnings("unchecked")
		List<PropostaPrograma> lista = q.getResultList();
		
		return lista;
	}
	
	public boolean existemPropostaPermitida(List<Long> idAreas, long tipoAcesso, List<Long> eventos){
		
		String sql = "SELECT COUNT (*) " +
				"	  FROM PPG_PCN.PERMISSAO_PROPOSTA_COORD_AREA " +
				"	  WHERE ((DT_INICIAL <= :hoje AND DT_FINAL IS NULL) " +
				"			OR (:hoje IS NOT NULL AND :hoje BETWEEN DT_INICIAL AND DT_FINAL)) " +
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