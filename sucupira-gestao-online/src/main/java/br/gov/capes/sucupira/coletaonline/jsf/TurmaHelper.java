package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.List;
import java.util.Map;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;

/**
 * Helper para turmas. Auxiliando em tarefas comum em diferentes partes do sistema
 *
 * @author Jusabe Samuel
 */
public class TurmaHelper {

	/**
	 * Retorna as turmas baseado nos filtros passados
	 * @param bringDocente
	 * @param bringCursos
	 * @param periodo
	 * @param ano
	 * @param dtInicio
	 * @param dtFim
	 * @param nomeTurma
	 * @param idDisciplina
	 * @param nomeDocente
	 * @param idPrograma
	 * @param idIes
	 * @param idMinterDinter
	 * @param paginacao
	 * @param limite
	 * @return
	 */
	public static List<Turma> findGeral(boolean bringDocente, boolean bringCursos, int periodo, int ano, String nomeTurma, long idDisciplina, String nomeDocente, long idPrograma, 
			long idIes, long idMinterDinter, long idProgramaIes, int anoInicial, int anoFinal, PaginacaoListagem paginacao) {
		
		List<Turma> turmas = BeanUtil.getBean(TurmaDao.class).findGeral(periodo,
																		ano,
																		nomeTurma, 
																		idDisciplina, 
																		nomeDocente, 
																		idPrograma,
																		idIes,
																		idMinterDinter,
																		idProgramaIes,
																		anoInicial,
																		anoFinal,
																		paginacao);
		
		
		if(!turmas.isEmpty() && (bringDocente || bringCursos)){
			
			long[] idsTurma = SucupiraUtil.getIds(turmas);
			
			Map<Long,List<DocenteTurma>> mapaDocentesTurma = null;
			if(bringDocente)
				mapaDocentesTurma = BeanUtil.getBean(DocenteTurmaDao.class).findByTurmas(idsTurma);
			
			Map<Long,List<TurmaDisciplinaCurso>> mapaTurmasDisciplinaCurso = null;
			if(bringCursos)
				mapaTurmasDisciplinaCurso = BeanUtil.getBean(TurmaDisciplinaCursoDao.class).findByTurmas(idsTurma);
			
			for(Turma t : turmas) {
				if(bringDocente)
					t.setDocentesTurma(mapaDocentesTurma.get(t.getId()));
				if(bringCursos)
					t.setTurmaDisciplinaCurso(mapaTurmasDisciplinaCurso.get(t.getId()));
			}
		}
		
		return turmas;
	}
}
