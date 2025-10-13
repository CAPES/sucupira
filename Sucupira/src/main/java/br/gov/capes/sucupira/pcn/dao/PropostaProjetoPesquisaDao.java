package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;

/**
 * Responsável realizar as consultas que diz respeito ao projetos de pesquisa vinculados às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaProjetoPesquisaDao extends GenericDao{
	
	/**
	 * Recupera os projetos de pesquisa vinculados à proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaProjetoPesquisa> findByProposta(long idProposta){
		String hql = "SELECT projeto " +
				" FROM PropostaProjetoPesquisa projeto " +
				" WHERE projeto.propostaPrograma.id = :idProposta ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaProjetoPesquisa> projetos = q.getResultList();
		
		for(PropostaProjetoPesquisa d : projetos)
			d.getDocentes().iterator();
		
		return projetos;
	}

	
	/**
	 * Recupera os projetos de pesquisa vinculados à proposta, com opção de paginação da consulta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaProjetoPesquisa> findByProposta(long idProposta, PaginacaoListagem paginacao){
		String select = "SELECT projeto ";
		String hql = " FROM PropostaProjetoPesquisa projeto " +
				"WHERE projeto.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idProposta", idProposta);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(projeto.id) "+hql);
			count.setParameter("idProposta", idProposta);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<PropostaProjetoPesquisa> projetos = q.getResultList();
		
		for(PropostaProjetoPesquisa d : projetos)
			d.getDocentes().iterator();
		
		return projetos;
	}

	
	
	/**
	 * Recupera os docentes vinculados aos projetos de pesquisa da proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public Map<Long, List<PropostaDocenteProjeto>> findDocentesByPropostaProjetoPesquisa(List<PropostaProjetoPesquisa> propostasProjetoPesquisa){
		
		String hql = "SELECT docenteProjeto.propostaProjeto.id, docenteProjeto " +
				"FROM PropostaDocenteProjeto docenteProjeto " +
				"WHERE " +SQLUtil.gerarStringInPersistDB("docenteProjeto.propostaProjeto.id", propostasProjetoPesquisa);
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaDocenteProjeto>> mapaDocentesProposta = new HashMap<Long, List<PropostaDocenteProjeto>>();
		
		for(Object[] obj: result){
			int i = 0;
			
			Long idPropostaProjeto = (Long)obj[i++];
			PropostaDocenteProjeto doc = (PropostaDocenteProjeto) obj[i++];
			
			List<PropostaDocenteProjeto> docentes = mapaDocentesProposta.get(idPropostaProjeto);
			
			if(ValidatorUtil.isEmpty(docentes)){
				docentes = new ArrayList<PropostaDocenteProjeto>();
				docentes.add(doc);
				mapaDocentesProposta.put(idPropostaProjeto, docentes);
			}else{
				if(!docentes.contains(doc))
					docentes.add(doc);
			}
		}
		
		return mapaDocentesProposta;
	}
	
	/**
	 * Método que retorna as associações do docente em todos os projetos de pesquisa
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public List<PropostaDocenteProjeto> findByDocente(long idPropostaDocente){
		String hql = "select docenteProjeto from PropostaDocenteProjeto docenteProjeto "
				+ " where docenteProjeto.propostaDocente.id = :idPropostaDocente ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPropostaDocente", idPropostaDocente);
		return q.getResultList();
	}
	
	/**
	 * Recupera o número de projetos de pesquisa baseado nos Docentes
	 * 
	 * @param idsDocente
	 * @return
	 */
	public Map<Long, Map<Boolean, Long>> getQuantitativoProjPesqByDocente(List<Long> idsDocente){
		String sql = "SELECT COUNT(docProj.ID_PROP_DOCENTE_PROJETO),docProj.IN_RESPONSAVEL,docProj.ID_PROP_DOCENTE " +
				" FROM PPG_PCN.PROP_DOCENTE_PROJETO docProj " +
				" WHERE " + SQLUtil.gerarStringIn("docProj.ID_PROP_DOCENTE", idsDocente)+
				" GROUP BY docProj.IN_RESPONSAVEL,docProj.ID_PROP_DOCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, Map<Boolean, Long>> resultado = new HashMap<Long, Map<Boolean,Long>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			Long totalProj = ((BigDecimal) obj[i++]).longValue();
			boolean responsavel = ((BigDecimal) obj[i++]).longValue() == 0 ? Boolean.FALSE : Boolean.TRUE;
			Long idDocente = ((BigDecimal) obj[i++]).longValue();
			
			if(!resultado.containsKey(idDocente)){
				resultado.put(idDocente, new HashMap<Boolean,Long>());
				resultado.get(idDocente).put(Boolean.TRUE,0L);
				resultado.get(idDocente).put(Boolean.FALSE,0L);
			}
			
			resultado.get(idDocente).put(responsavel,totalProj);
			
		}
		
		return resultado;
	}
	
	/**
	 * Método que retorna as associações do docente em todos os projetos de pesquisa da proposta de programa
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public Map<PropostaProjetoPesquisa, List<PropostaDocenteProjeto>> findPropostaDocenteProjetoByPropostaPrograma(long idProposta){
		String hql = "select docenteProjeto " +
					 "from PropostaDocenteProjeto docenteProjeto "+ 
					 "where docenteProjeto.propostaPrograma.id = :idProposta ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		List<PropostaDocenteProjeto> lista = q.getResultList();
		Map<PropostaProjetoPesquisa, List<PropostaDocenteProjeto>> resultado = new HashMap<PropostaProjetoPesquisa, List<PropostaDocenteProjeto>>();
		
		for (PropostaDocenteProjeto propDocenteProjeto : lista){
			
			if (!resultado.containsKey(propDocenteProjeto.getPropostaProjeto()))
				resultado.put(propDocenteProjeto.getPropostaProjeto(), new ArrayList<PropostaDocenteProjeto>());
			
			resultado.get(propDocenteProjeto.getPropostaProjeto()).add(propDocenteProjeto);
		}
		
		return resultado;
	}
}
