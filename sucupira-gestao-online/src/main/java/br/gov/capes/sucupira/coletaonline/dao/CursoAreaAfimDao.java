package br.gov.capes.sucupira.coletaonline.dao;

import java.util.Collection;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.CursoAreaAfim;

/**
 * DAO responsável por realizar consultas no que diz respeito as áreas afins do curso
 * 
 * @author Igor Linnik
 *
 */
@Named
public class CursoAreaAfimDao  extends GenericDao {
	
	/**
	 * Responsável por buscar os {@link CursoAreaAfim} associada ao programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Collection<CursoAreaAfim> buscarCursosAreaAfinsByPrograma(long idPrograma) {	
		
		StringBuilder hql = new StringBuilder(	" select distinct caa " +
												" from  Programa prog " +
												" inner join prog.cursos c " +	
												" inner join c.cursoAreaAfim caa " +												
												" where prog.id = :idPrograma and caa.dataExclusao is null ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idPrograma", idPrograma);
		
		return q.getResultList();

	}
	
	/**
	 * Responsável por buscar os {@link CursoAreaAfim} associada ao curso
	 * 
	 * @param idCurso
	 * @return
	 */
	public Collection<CursoAreaAfim> buscarCursosAreaAfinsByCurso(long idCurso) {		
		StringBuilder hql = new StringBuilder(	" select distinct caa " +
												" from  CursoAreaAfim caa " +																						
												" inner join caa.curso c" +
												" where c.id = :idCurso ");		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idCurso", idCurso);		
		return q.getResultList();

	}
	
	/**
	 * Responsável por buscar os {@link CursoAreaAfim} associada ao curso
	 * 
	 * @param idsCurso
	 * @return
	 */
	
	public Collection<CursoAreaAfim> buscarCursosAreaAfinsByCursos(long[] idsCurso) {		
		StringBuilder hql = new StringBuilder(	" select distinct caa " +
												" from  CursoAreaAfim caa " +																						
												" inner join caa.curso c " +
												" where caa.dataExclusao is not null and c.id in  " + SQLUtil.gerarStringIn(idsCurso));		
		Query q = getEntityManager().createQuery(hql.toString());			
				
		return q.getResultList();

	}
	

}
