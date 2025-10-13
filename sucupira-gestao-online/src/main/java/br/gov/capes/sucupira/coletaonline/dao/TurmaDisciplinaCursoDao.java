package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Dao responsável por realizar as consultas pertinentes a {@link TurmaDisciplinaCurso}
 * 
 * @author Jusabe Samuel
 *
 */
public class TurmaDisciplinaCursoDao extends GenericDao{

	/**
	 * Retorna uma lista de {@link TurmaDisciplinaCurso} baseado na turma
	 * 
	 * @param idTurma
	 * @return
	 */
	public List<TurmaDisciplinaCurso> findByTurma(long idTurma){
		
		String hql = " SELECT tdc.id, tdc.turma.id, tdc.disciplinaCurso.id, dc.curso.id "
					+ " FROM TurmaDisciplinaCurso tdc "
					+ " JOIN tdc.disciplinaCurso dc "
					+ " WHERE tdc.turma.id = :idTurma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTurma", idTurma);
		
		List<TurmaDisciplinaCurso> retorno = new ArrayList<TurmaDisciplinaCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			
			tdc.setId((Long)obj[i++]);
			tdc.getTurma().setId((Long)obj[i++]);
			tdc.getDisciplinaCurso().setId((Long)obj[i++]);
			tdc.getCurso().setId((Long)obj[i++]);
			
			retorno.add(tdc);
		}
		return retorno;
	}

	/**
	 * Retorna uma lista de {@link TurmaDisciplinaCurso} baseado na lista de ids 
	 * de turmas passadas
	 * 
	 * @param idsTurma
	 * @return
	 */
	public Map<Long, List<TurmaDisciplinaCurso>> findByTurmas(long[] idsTurma) {
		
		String hql = 	" SELECT turmaDisciplinaCurso.id, turma.id, disciplinaCurso.id, curso.id, curso.nome, " +
						" grau.id, grau.nome " +
						
						" FROM TurmaDisciplinaCurso turmaDisciplinaCurso " +
						" INNER JOIN turmaDisciplinaCurso.turma turma " +
						" INNER JOIN turmaDisciplinaCurso.disciplinaCurso disciplinaCurso " +
						" INNER JOIN disciplinaCurso.curso curso " +
						" INNER JOIN curso.grauAcademico grau " +
						
						" WHERE turma.id IN  " + SQLUtil.gerarStringIn(idsTurma);

		Query q = getEntityManager().createQuery(hql);
		
		Map<Long,List<TurmaDisciplinaCurso>> mapaDiciplinaCurso = new HashMap<Long, List<TurmaDisciplinaCurso>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			int i = 0;			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.setId((Long)obj[i++]);
			
			tdc.setTurma(new Turma());
			tdc.getTurma().setId((Long)obj[i++]);
			
			tdc.getDisciplinaCurso().setId((Long)obj[i++]);
			tdc.getDisciplinaCurso().setCurso(new Curso());
			tdc.getDisciplinaCurso().getCurso().setId((Long)obj[i++]);
			tdc.getDisciplinaCurso().getCurso().setNome((String)obj[i++]);
			tdc.getDisciplinaCurso().getCurso().getGrauAcademico().setId((Long)obj[i++]);
			tdc.getDisciplinaCurso().getCurso().getGrauAcademico().setNome((String)obj[i++]);
			
			if( ! mapaDiciplinaCurso.containsKey(tdc.getTurma().getId())) {
				List<TurmaDisciplinaCurso> discTurma = new ArrayList<TurmaDisciplinaCurso>();
				discTurma.add(tdc);				
				mapaDiciplinaCurso.put(tdc.getTurma().getId(), discTurma);				
			} else {				
				mapaDiciplinaCurso.get(tdc.getTurma().getId()).add(tdc);
			}			
			
		}
		
		return mapaDiciplinaCurso;
	}
}
