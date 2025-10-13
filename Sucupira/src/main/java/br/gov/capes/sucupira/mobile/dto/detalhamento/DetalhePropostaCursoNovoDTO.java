package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class DetalhePropostaCursoNovoDTO {

	private List<CursoPropostaProgramaDTO> cursos;

	public void parseDetalhe(PropostaPrograma prop) {
		cursos = new ArrayList<CursoPropostaProgramaDTO>();
		for(PropostaCurso curso: prop.getPropostasCurso()){
			CursoPropostaProgramaDTO cDTO = new CursoPropostaProgramaDTO();
			cDTO.parseCursoDTO(curso);
			cursos.add(cDTO);
		}
	}
	
	public List<CursoPropostaProgramaDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoPropostaProgramaDTO> cursos) {
		this.cursos = cursos;
	}
	
}
