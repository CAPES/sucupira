package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;

/**
 * Responsável em realizar as consultas de proposta que diz respeito aos Docentes vinculados a Disciplina
 * 
 * @author Mário Melo
 *
 */
public class PropostaDocenteDisciplinaDao extends GenericDao{
	
	/**
	 * Recupera os Docentes associados as disciplinas vinculadas à proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaDocenteDisciplina> findByProposta(long idProposta){
		String hql = "SELECT docenteDisciplina " +
				"FROM PropostaDocenteDisciplina docenteDisciplina " +
				"WHERE docenteDisciplina.propostaDocente.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaDocenteDisciplina> docenteDisciplina = q.getResultList();
		
		return docenteDisciplina;
	}
	
	/**
	 * Recupera os Docentes associados a Disciplinas pelo curso
	 * 
	 * @param idProposta
	 * @param cursos
	 * @return
	 */
	public HashMap<Long,List<PropostaDocenteDisciplina>> findByCurso(Long idProposta, List<PropostaCurso> cursos){
		
		String hql = "SELECT docenteDisc " +
					 "FROM PropostaDocenteDisciplina docenteDisc " +
					 " JOIN docenteDisc.propostaDisciplina disciplina " +
					 " JOIN disciplina.propostaCurso curso " +
					 "WHERE " + SQLUtil.gerarStringInPersistDB("curso.id", cursos)+
					 " AND curso.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaDocenteDisciplina> result = q.getResultList();
		
		HashMap<Long,List<PropostaDocenteDisciplina>> resultado = new HashMap<Long,List<PropostaDocenteDisciplina>>();
		
		for (PropostaDocenteDisciplina docDisc : result){
			
			if(!resultado.containsKey(docDisc.getPropostaDisciplina().getPropostaCurso().getId()))
				resultado.put(docDisc.getPropostaDisciplina().getPropostaCurso().getId(), new ArrayList<PropostaDocenteDisciplina>());
			
			resultado.get(docDisc.getPropostaDisciplina().getPropostaCurso().getId()).add(docDisc);
			
		}
		
		return resultado;
	}

	/**
	 * Recupera a quantidade de disciplinas pelo Docente
	 * 
	 * @param idDocentes
	 * @return
	 */
	public Map<Long , Long> getQuantidadeDisciplinasByDocente(List<Long> idDocentes){
		
		String sql = "SELECT COUNT(discDoc.ID_PROP_DISCIPLINA), discDoc.ID_PROP_DOCENTE " +
					 "FROM PPG_PCN.PROP_DISCIPLINA_DOCENTE discDoc " +
					 "WHERE " + SQLUtil.gerarStringIn("discDoc.ID_PROP_DOCENTE", idDocentes)+
					 "GROUP BY discDoc.ID_PROP_DOCENTE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long,Long> resultado = new HashMap<Long,Long>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			Long totalDisc = ((BigDecimal) obj[i++]).longValue();
			Long idDocente = ((BigDecimal) obj[i++]).longValue();
			
			resultado.put(idDocente, totalDisc);
			
		}
		
		return resultado;
		
	}
	
}
