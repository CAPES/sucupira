package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * DAO responsável por realizar consultas referentes a disciplina curso
 * 
 * @author Jusabe Samuel
 *
 */

@Named
public class DisciplinaCursoDao extends GenericDao {
	
	/**
	 * Retorna a entidade baseada na {@link DisciplinaCurso}
	 * 
	 * @param idDisciplina
	 * @param idCurso
	 * @return
	 */
	public DisciplinaCurso findByDisciplinaCurso(long idDisciplina, long idCurso){
		String hql = " SELECT dc.id, dc.programa.id, dc.programaInstituicao.id "
					+ " FROM DisciplinaCurso dc "
					+ " WHERE dc.disciplina.id = :idDisciplina "
					+ " AND dc.curso.id = :idCurso ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDisciplina", idDisciplina);
		q.setParameter("idCurso", idCurso);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DisciplinaCurso dc = new DisciplinaCurso();
			dc.setId((Long)obj[i++]);
			dc.setCurso(new Curso(idCurso));
			dc.setDisciplina(new Disciplina(idDisciplina));
			dc.setPrograma(new Programa((Long)obj[i++]));
			dc.setProgramaInstituicao(new ProgramaInstituicaoEnsino((Long)obj[i++]));
			
			return dc;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar todos os cursos de uma disciplina
	 * 
	 * @param idDisciplina
	 * @return
	 */
	public List<DisciplinaCurso> findByDisciplina(long idDisciplina){
		String hql = "SELECT d " +
				"FROM DisciplinaCurso d " +
				"WHERE d.disciplina.id = :idDisciplina ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDisciplina", idDisciplina);
		
		@SuppressWarnings("unchecked")
		List<DisciplinaCurso> cursos = q.getResultList();
		
		return cursos;
	}
	
	/**
	 * Retorna a {@link DisciplinaCurso} de forma projetada baseada na disciplina
	 * 
	 * @param idDisciplina
	 * @param idCurso
	 * @return
	 */
	public List<DisciplinaCurso> findProjetadoByDisciplina(long idDisciplina){
		String hql = " SELECT DISTINCT dc.id, dc.programa.id, dc.programaInstituicao.id, " +
					 " dc.disciplina.id, " +
					 " curso.id, curso.nome, " +
					 " situacaoCurso.id, tipoSituacao.id, tipoSituacao.denominacao, " +
					 " grauAcademico.id, grauAcademico.nome, " +
					 " dc.dataInclusao, dc.dataExclusao " +
					 
					 " FROM DisciplinaCurso dc " +
					 " JOIN dc.curso curso " +
					 " JOIN curso.situacaoCurso situacaoCurso " +
					 " JOIN situacaoCurso.tipoSituacao tipoSituacao " +
					 " JOIN curso.grauAcademico grauAcademico " +
					 " WHERE dc.disciplina.id = :idDisciplina ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDisciplina", idDisciplina);
		
		List<DisciplinaCurso> dcs = new ArrayList<DisciplinaCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DisciplinaCurso dc = new DisciplinaCurso();
			dc.setId((Long)obj[i++]);
			dc.setPrograma(new Programa((Long)obj[i++]));
			dc.setProgramaInstituicao(new ProgramaInstituicaoEnsino((Long)obj[i++]));
			dc.setDisciplina(new Disciplina((Long)obj[i++]));
			
			dc.setCurso(new Curso((Long)obj[i++]));
			dc.getCurso().setNome((String)obj[i++]);
			
			dc.getCurso().setSituacaoCurso(new SituacaoCurso());
			dc.getCurso().getSituacaoCurso().setId(parseLong(obj[i++]));
			dc.getCurso().getSituacaoCurso().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			dc.getCurso().getSituacaoCurso().getTipoSituacao().setDenominacao((String)obj[i++]);
			
			dc.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			dc.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			
			dc.setDataInclusao((Date)obj[i++]);
			dc.setDataExclusao((Date)obj[i++]);
			
			dcs.add(dc);
		}
		
		return dcs;
	}

	/**
	 * Retorna um mapa de {@link Disciplina} baseado na {@link DisciplinaCurso}
	 * 
	 * @param disciplinas
	 * @return
	 */
	public HashMap<Long, List<DisciplinaCurso>> findByDisciplinas(List<Disciplina> disciplinas) {
		
		String hql = 	" SELECT disciplina.id, curso.nome, " +
						" grauAcademico.id, grauAcademico.nome, " +
						" curso.equivalenciaCreditoCargaHoraria, " +
						" curso.id, dc.id " +
						
						" FROM DisciplinaCurso dc " +
						" JOIN dc.disciplina disciplina " +
						" JOIN dc.curso curso " +
						" JOIN curso.grauAcademico grauAcademico " +
						
						" WHERE " + SQLUtil.gerarStringInPersistDB("disciplina.id", disciplinas) ;
		
		Query q = getEntityManager().createQuery(hql);
		
		HashMap<Long, List<DisciplinaCurso>> map = new HashMap<Long, List<DisciplinaCurso>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idDisciplina = (Long)obj[i++];
			
			DisciplinaCurso dc = new DisciplinaCurso();
			dc.getCurso().setNome((String)obj[i++]);
			dc.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			dc.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			dc.getCurso().setEquivalenciaCreditoCargaHoraria((Long)obj[i++]);
			dc.getCurso().setId((Long)obj[i++]);
			dc.setId((Long)obj[i++]);
			
			if(!map.containsKey(idDisciplina))
				map.put(idDisciplina, new ArrayList<DisciplinaCurso>());
			
			map.get(idDisciplina).add(dc);
		}
		
		return map;
	}
	
	/**
	 * Verifica se a disciplina curso possui pendencias
	 * 
	 * @param idDisciplinaCurso
	 * @return
	 */
	public boolean existeDependencia(long idDisciplinaCurso){
		String hql =  " SELECT COUNT(tdc.id) "
					+ " FROM TurmaDisciplinaCurso tdc "
					+ " WHERE tdc.disciplinaCurso.id = :idDisciplinaCurso ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDisciplinaCurso", idDisciplinaCurso);
		
		Long count = (Long) q.getSingleResult();
		
		return count.longValue() > 0;
	}
}
