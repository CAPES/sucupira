package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;

public class DetalheMudancaNomeCursoDTO {

	private List<CursoMudancaNomeDTO> cursos;

	public List<CursoMudancaNomeDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoMudancaNomeDTO> cursos) {
		this.cursos = cursos;
	}

	public void parseDetalhe(SolicitacaoCoordenador sol) {
		
		cursos = new ArrayList<CursoMudancaNomeDTO>();
		for(Curso curso: sol.getPrograma().getCursos()){
			CursoMudancaNomeDTO cdto = new CursoMudancaNomeDTO();
			cdto.parseCursoDTO(curso);
			cursos.add(cdto);
		}
		
	}
	
}
