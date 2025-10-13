package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinterCurso;

public class DisciplinaMinterDinterCursoDao extends GenericDao {

	public List<DisciplinaMinterDinterCurso> findByDisciplina(Long idDisciplina) {
		
		String sql = " SELECT discCurso.ID_DISCI_MINTER_DINTER_CURSO, " +
					 "		  discCurso.ID_CURSO, " +
					 "		  discCurso.NM_CURSO, " +
					 "		  discCurso.CD_CURSO_PPG, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER_CURSO discCurso " +
					 " 	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discCurso.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE disc.ID_DISCIPLINA_MINTER_DINTER = :idDisciplina ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDisciplina", idDisciplina);
		
		List<Object[]> lista = q.getResultList();
		List<DisciplinaMinterDinterCurso> resultado = new ArrayList<DisciplinaMinterDinterCurso>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DisciplinaMinterDinterCurso discCurso = new DisciplinaMinterDinterCurso();
			discCurso.setId(parseLong(obj[i++]));
			discCurso.setIdCurso(parseLong(obj[i++]));
			discCurso.setNomeCurso(parseString(obj[i++]));
			discCurso.setCodigoCurso(parseString(obj[i++]));
			discCurso.setDisciplinaMinterDinter(new DisciplinaMinterDinter());
			discCurso.getDisciplinaMinterDinter().setId(parseLong(obj[i++]));
			discCurso.getDisciplinaMinterDinter().setIdDisciplina(parseLong(obj[i++]));
			
			resultado.add(discCurso);
		}
		
		return resultado;
	}
	
	public Map<Long,List<DisciplinaMinterDinterCurso>> findByDisciplinas(List<Long> idDisciplinas) {
		
		String sql = " SELECT discCurso.ID_DISCIPLINA_MINT_DINT_CURS, " +
					 "		  discCurso.ID_CURSO, " +
					 "		  discCurso.NM_CURSO, " +
					 "		  discCurso.CD_CURSO_PPG, " +
					 "		  grau.ID_GRAU_ACADEMICO, " +
					 "		  grau.NM_GRAU_ACADEMICO, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER_CURSO discCurso " +
					 " 	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discCurso.ID_DISCIPLINA_MINTER_DINTER " +
					 "	JOIN CURSO.CURSO_PPG curso on curso.ID_CURSO = discCurso.ID_CURSO " +
					 "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
					 " WHERE "+SQLUtil.gerarStringIn("disc.ID_DISCIPLINA_MINTER_DINTER",idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long,List<DisciplinaMinterDinterCurso>> resultado = new HashMap<Long,List<DisciplinaMinterDinterCurso>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DisciplinaMinterDinterCurso discCurso = new DisciplinaMinterDinterCurso();
			discCurso.setId(parseLong(obj[i++]));
			discCurso.setIdCurso(parseLong(obj[i++]));
			discCurso.setNomeCurso(parseString(obj[i++]));
			discCurso.setCodigoCurso(parseString(obj[i++]));
			discCurso.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			discCurso.setDisciplinaMinterDinter(new DisciplinaMinterDinter());
			discCurso.getDisciplinaMinterDinter().setId(parseLong(obj[i++]));
			discCurso.getDisciplinaMinterDinter().setIdDisciplina(parseLong(obj[i++]));
			
			if (!resultado.containsKey(discCurso.getDisciplinaMinterDinter().getId()))
				resultado.put(discCurso.getDisciplinaMinterDinter().getId(), new ArrayList<DisciplinaMinterDinterCurso>());
			if (!resultado.get(discCurso.getDisciplinaMinterDinter().getId()).contains(discCurso))
				resultado.get(discCurso.getDisciplinaMinterDinter().getId()).add(discCurso);
		}
		
		return resultado;
	}

	public List<DisciplinaMinterDinterCurso> findByProjetoDisciplinas(Long idProjeto,List<Long> idDisciplinas) {
		
		String sql = " SELECT discCurso.ID_DISCI_MINTER_DINTER_CURSO, " +
					 "		  discCurso.ID_CURSO, " +
					 "		  discCurso.NM_CURSO, " +
					 "		  discCurso.CD_CURSO_PPG, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER_CURSO discCurso " +
					 " 	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discCurso.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(idProjeto))
			sql += " AND disc.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		if (ValidatorUtil.isNotEmpty(idDisciplinas))
			sql += "	AND "+SQLUtil.gerarStringIn("disc.ID_DISCIPLINA_MINTER_DINTER",idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(idProjeto))
			q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DisciplinaMinterDinterCurso> resultado = new ArrayList<DisciplinaMinterDinterCurso>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DisciplinaMinterDinterCurso discCurso = new DisciplinaMinterDinterCurso();
			discCurso.setId(parseLong(obj[i++]));
			discCurso.setIdCurso(parseLong(obj[i++]));
			discCurso.setNomeCurso(parseString(obj[i++]));
			discCurso.setCodigoCurso(parseString(obj[i++]));
			discCurso.setDisciplinaMinterDinter(new DisciplinaMinterDinter());
			discCurso.getDisciplinaMinterDinter().setId(parseLong(obj[i++]));
			discCurso.getDisciplinaMinterDinter().setIdDisciplina(parseLong(obj[i++]));
			
			if (!resultado.contains(discCurso))
				resultado.add(discCurso);
		}
		
		return resultado;
	}
	
}
