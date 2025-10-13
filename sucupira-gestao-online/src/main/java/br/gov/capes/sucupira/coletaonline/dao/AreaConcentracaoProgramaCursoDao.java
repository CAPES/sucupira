package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * DAO responsável por realizar consultas no que diz respeito às áreas de 
 * concentração do curso relacionadas ao programa
 * 
 * @author Igor Linnik
 *
 */
@Named
public class AreaConcentracaoProgramaCursoDao  extends GenericDao {
	
	public AreaConcentracaoProgramaCurso buscarAreaConcentracaoProgramaCursoByAreaCursoProjetada(long idArea,long idCurso){
		String sql = "SELECT acpc.ID_AREA_CONCEN_PROGRAMA_CURSO, acpc.DH_INICIO AS DH_INICIO_ACPC, acpc.DH_FIM AS DH_FIM_ACPC, " +
				"			 acp.ID_AREA_CONCENTRACAO_PROGRAMA, acp.NM_AREA_CONCENTRACAO_PROGRAMA, acp.DH_INICIO, acp.DH_FIM," +
				"			 curso.ID_CURSO, curso.CD_CURSO_PPG, curso.NM_CURSO, " +
				"			 programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA " +
				"	  FROM PPG_ONLINE.AREA_CONCENTRACAO_PROG_CURSO acpc " +
				"		JOIN CURSO.CURSO_PPG curso ON curso.ID_CURSO = acpc.ID_CURSO " +
				"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = acpc.ID_PROGRAMA " +
				"		JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA acp ON acp.ID_AREA_CONCENTRACAO_PROGRAMA = acpc.ID_AREA_CONCENTRACAO_PROGRAMA " +
				"	  WHERE curso.ID_CURSO = :idCurso AND acp.ID_AREA_CONCENTRACAO_PROGRAMA = :idArea";
		
		Query q = getEntityManager().createNativeQuery(sql);			
		q.setParameter("idCurso", idCurso);
		q.setParameter("idArea", idArea);
		
		q.setMaxResults(1);
		AreaConcentracaoProgramaCurso acpc = new AreaConcentracaoProgramaCurso();
		try {
			Object[] result = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			acpc.setId(((BigDecimal) result[i++]).longValue());
			acpc.setDataInclusao((Date) result[i++]);
			acpc.setDataInclusao((Date) result[i++]);
			
			acpc.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			acpc.getAreaConcentracaoPrograma().setId(((BigDecimal) result[i++]).longValue());
			acpc.getAreaConcentracaoPrograma().setNome((String) result[i++]);
			acpc.getAreaConcentracaoPrograma().setDataInclusao((Date) result[i++]);
			acpc.getAreaConcentracaoPrograma().setDataExclusao((Date) result[i++]);
			
			acpc.setCurso(new Curso());
			acpc.getCurso().setId(((BigDecimal) result[i++]).longValue());
			acpc.getCurso().setCodigo((String) result[i++]);
			acpc.getCurso().setNome((String) result[i++]);
			
			acpc.setPrograma(new Programa());
			acpc.getPrograma().setId(((BigDecimal) result[i++]).longValue());
			acpc.getPrograma().setCodigo((String) result[i++]);
			acpc.getPrograma().setNome((String) result[i++]);
		} catch (NoResultException nre){
			return null;
		}
		return acpc;
	}
	
	/**
	 * Retorna os cursos associados a área
	 * @param idCurso
	 * @param idArea
	 * @return
	 */
	public List<AreaConcentracaoProgramaCurso> findByCursoArea(long idCurso, long idArea){
		String sql = 	" SELECT DISTINCT acpc.ID_AREA_CONCEN_PROGRAMA_CURSO, acpc.DH_INICIO AS DH_INICIO_ACPC, acpc.DH_FIM AS DH_FIM_ACPC, " +
						" acp.ID_AREA_CONCENTRACAO_PROGRAMA, acp.NM_AREA_CONCENTRACAO_PROGRAMA, acp.DH_INICIO, acp.DH_FIM," +
						" curso.ID_CURSO, curso.CD_CURSO_PPG, curso.NM_CURSO, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA " +
						
						" FROM PPG_ONLINE.AREA_CONCENTRACAO_PROG_CURSO acpc " +
						" JOIN CURSO.CURSO_PPG curso ON curso.ID_CURSO = acpc.ID_CURSO " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
						" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = acpc.ID_PROGRAMA " +
						" JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA acp ON acp.ID_AREA_CONCENTRACAO_PROGRAMA = acpc.ID_AREA_CONCENTRACAO_PROGRAMA " +
						
						" WHERE 1=1 ";
		
		if(idCurso > 0){
			sql += " AND curso.ID_CURSO = :idCurso ";
		}
		
		if(idArea > 0){
			sql += " AND acp.ID_AREA_CONCENTRACAO_PROGRAMA = :idArea ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idCurso > 0){
			q.setParameter("idCurso", idCurso);
		}
		if(idArea > 0){
			q.setParameter("idArea", idArea);
		}
		
		List<AreaConcentracaoProgramaCurso> areas = new ArrayList<AreaConcentracaoProgramaCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] result : lista) {
			
			int i = 0;
			
			AreaConcentracaoProgramaCurso acpc = new AreaConcentracaoProgramaCurso();
			acpc.setId(((BigDecimal) result[i++]).longValue());
			acpc.setDataInclusao((Date) result[i++]);
			acpc.setDataInclusao((Date) result[i++]);
			
			acpc.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			acpc.getAreaConcentracaoPrograma().setId(((BigDecimal) result[i++]).longValue());
			acpc.getAreaConcentracaoPrograma().setNome((String) result[i++]);
			acpc.getAreaConcentracaoPrograma().setDataInclusao((Date) result[i++]);
			acpc.getAreaConcentracaoPrograma().setDataExclusao((Date) result[i++]);
			
			acpc.setCurso(new Curso());
			acpc.getCurso().setId(((BigDecimal) result[i++]).longValue());
			acpc.getCurso().setCodigo((String) result[i++]);
			acpc.getCurso().setNome((String) result[i++]);
			
			acpc.getCurso().setGrauAcademico(new GrauAcademico(((BigDecimal) result[i++]).longValue()));
			acpc.getCurso().getGrauAcademico().setNome((String) result[i++]);
			
			acpc.setPrograma(new Programa());
			acpc.getPrograma().setId(((BigDecimal) result[i++]).longValue());
			acpc.getPrograma().setCodigo((String) result[i++]);
			acpc.getPrograma().setNome((String) result[i++]);
			
			areas.add(acpc);
		}
		
		return areas;
	}
	
	/**
	 * Retorna as associações entre os cursos e as áreas de concentração
	 * @param idCurso
	 * @param idArea
	 * @return
	 */
	public List<AreaConcentracaoProgramaCurso> findByCursoArea(List<Long> idsCurso){
		String sql = 	" SELECT acpc.ID_AREA_CONCEN_PROGRAMA_CURSO, acpc.DH_INICIO AS DH_INICIO_ACPC, acpc.DH_FIM AS DH_FIM_ACPC, " +
						" acp.ID_AREA_CONCENTRACAO_PROGRAMA, acp.NM_AREA_CONCENTRACAO_PROGRAMA, " +
						" curso.ID_CURSO, curso.CD_CURSO_PPG, curso.NM_CURSO, " +
						" grau.id_grau_academico, grau.nm_grau_academico " +
						" FROM PPG_ONLINE.AREA_CONCENTRACAO_PROG_CURSO acpc " +
						" JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA acp ON acp.ID_AREA_CONCENTRACAO_PROGRAMA = acpc.ID_AREA_CONCENTRACAO_PROGRAMA " +
						" JOIN CURSO.CURSO_PPG curso ON curso.ID_CURSO = acpc.ID_CURSO " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
						" WHERE "+SQLUtil.gerarStringIn("curso.ID_CURSO", idsCurso);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<AreaConcentracaoProgramaCurso> areas = new ArrayList<AreaConcentracaoProgramaCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] result : lista) {
			
			int i = 0;
			
			AreaConcentracaoProgramaCurso acpc = new AreaConcentracaoProgramaCurso();
			acpc.setId(((BigDecimal) result[i++]).longValue());
			acpc.setDataInclusao((Date) result[i++]);
			acpc.setDataExclusao((Date) result[i++]);
			
			acpc.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			acpc.getAreaConcentracaoPrograma().setId(((BigDecimal) result[i++]).longValue());
			acpc.getAreaConcentracaoPrograma().setNome((String) result[i++]);
			
			acpc.setCurso(new Curso());
			acpc.getCurso().setId(((BigDecimal) result[i++]).longValue());
			acpc.getCurso().setCodigo((String) result[i++]);
			acpc.getCurso().setNome((String) result[i++]);		
			acpc.getCurso().setGrauAcademico(new GrauAcademico(((BigDecimal) result[i++]).longValue()));
			acpc.getCurso().getGrauAcademico().setNome((String) result[i++]);
			
			areas.add(acpc);
		}
		
		return areas;
	}
}
