package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;

public class DetalheMudancaDataInicioCurso {

	private List<CursoMudancaDataInicioDTO> cursos;
	
	public void parseDetalhe(SolicitacaoCoordenador sol) {
		cursos = new ArrayList<CursoMudancaDataInicioDTO>();
		
		for(Curso curso: sol.getPrograma().getCursos()){
			
			CursoMudancaDataInicioDTO cmdto = new CursoMudancaDataInicioDTO();
			cmdto.parseCursoDTO(curso);
			cursos.add(cmdto);
		}
	}
	
	public List<CursoMudancaDataInicioDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoMudancaDataInicioDTO> cursos) {
		this.cursos = cursos;
	}
}