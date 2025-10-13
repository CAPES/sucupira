package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável realizar as consultas que diz respeito às disciplinas vinculadas às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaDisciplinaDao extends GenericDao{
	
	/**
	 * Recupera as disciplinas vinculadas à proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaDisciplina> findByProposta(long idProposta){
		String hql = "SELECT disciplina " +
				"FROM PropostaDisciplina disciplina " +
				"WHERE disciplina.propostaCurso.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaDisciplina> disciplinas = q.getResultList();
		
		for(PropostaDisciplina d : disciplinas)
			d.getAreasDisciplina().iterator();
		
		return disciplinas;
	}
	
	
	
	/**
	 * Recupera as disciplinas vinculadas à proposta, podendo utilizar na consulta paginada
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaDisciplina> findByProposta(long idProposta, PaginacaoListagem paginacao){
		
		String select = " SELECT disciplina ";
		
		String hql = " FROM PropostaDisciplina disciplina " +
				" WHERE disciplina.propostaCurso.propostaPrograma.id = :idProposta " +
				" ORDER BY disciplina.nome";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idProposta", idProposta);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(disciplina.id) "+hql);
			count.setParameter("idProposta", idProposta);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<PropostaDisciplina> disciplinas = q.getResultList();
		
		for(PropostaDisciplina d : disciplinas)
			d.getAreasDisciplina().iterator();
		
		return disciplinas;
	}
	
	/**
	 * Busca as associações que o docente possui, com as disciplinas
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public List<PropostaDocenteDisciplina> findByDocente(long idPropostaDocente){
		String hql = "select docenteDisciplina from PropostaDocenteDisciplina docenteDisciplina "
				+ " where docenteDisciplina.propostaDocente.id = :idPropostaDocente ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPropostaDocente", idPropostaDocente);

		return q.getResultList();
	}
	
	public PropostaDisciplina findById(long idPropostaDisciplina){
		String sql = " SELECT disciplina.ID_PROP_DISCIPLINA, disciplina.NM_PROP_DISCIPLINA, " +
					 "        curso.ID_PROP_CURSO, curso.NM_PROP_CURSO, " +
					 "        grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, " +
					 "        proposta.ID_PROP_PROGRAMA, proposta.NR_SOLICITACAO, proposta.AN_SOLICITACAO " +
					 " FROM PPG_PCN.PROP_DISCIPLINA disciplina " +
					 " 	JOIN PPG_PCN.PROP_CURSO curso ON curso.ID_PROP_CURSO = disciplina.ID_PROP_CURSO " +
					 " 	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
					 " 	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = curso.ID_PROP_PROGRAMA " +
					 " WHERE disciplina.ID_PROP_DISCIPLINA = :idPropDisciplina ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPropDisciplina", idPropostaDisciplina);
		
		try{
		Object[] obj = (Object[]) q.getSingleResult();
		int i = 0;
		
		PropostaDisciplina propDisciplina = new PropostaDisciplina();
		propDisciplina.setId(parseLong(obj[i++]));
		propDisciplina.setNome(parseString(obj[i++]));
		propDisciplina.setPropostaCurso(new PropostaCurso());
		propDisciplina.getPropostaCurso().setId(parseLong(obj[i++]));
		propDisciplina.getPropostaCurso().setNomeCurso(parseString(obj[i++]));
		propDisciplina.getPropostaCurso().setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
		propDisciplina.getPropostaCurso().setPropostaPrograma(new PropostaPrograma(parseLong(obj[i++])));
		propDisciplina.getPropostaCurso().getPropostaPrograma().setNumero(parseLong(obj[i++]));
		propDisciplina.getPropostaCurso().getPropostaPrograma().setAno(parseLong(obj[i++]));
		
		return propDisciplina;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	public Map<PropostaDisciplina,List<PropostaAreaConcDisciplina>> findPropostaAreaDisciplinaByPropostaPrograma(long idProposta){
		String hql = "SELECT areaDisciplina " +
					 "FROM PropostaAreaConcDisciplina areaDisciplina " +
					 "	JOIN areaDisciplina.propostaCurso curso " +
					 "WHERE curso.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		List<PropostaAreaConcDisciplina> lista = q.getResultList();
		Map<PropostaDisciplina,List<PropostaAreaConcDisciplina>> resultado = new HashMap<PropostaDisciplina,List<PropostaAreaConcDisciplina>>();
		
		for (PropostaAreaConcDisciplina areaDisciplina : lista){
			
			if (!resultado.containsKey(areaDisciplina.getPropostaDisciplina())){
				resultado.put(areaDisciplina.getPropostaDisciplina(), new ArrayList<PropostaAreaConcDisciplina>());
			}
			
			resultado.get(areaDisciplina.getPropostaDisciplina()).add(areaDisciplina);
		}
		
		return resultado;
	}
}