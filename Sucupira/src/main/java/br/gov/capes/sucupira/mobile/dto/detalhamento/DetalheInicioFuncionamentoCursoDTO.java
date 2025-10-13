package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;

public class DetalheInicioFuncionamentoCursoDTO {

	private List<CursoInicioFuncionamentoDTO> cursos;

	public void parseDetalhe(SolicitacaoCoordenador sol) {
		cursos = new ArrayList<CursoInicioFuncionamentoDTO>();
		for(Curso curso: sol.getPrograma().getCursos()){
			CursoInicioFuncionamentoDTO cDTO = new CursoInicioFuncionamentoDTO();
			cDTO.parseCursoDTO(curso);
			cursos.add(cDTO);
		}
	}
	
	public List<CursoInicioFuncionamentoDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoInicioFuncionamentoDTO> cursos) {
		this.cursos = cursos;
	}

}
