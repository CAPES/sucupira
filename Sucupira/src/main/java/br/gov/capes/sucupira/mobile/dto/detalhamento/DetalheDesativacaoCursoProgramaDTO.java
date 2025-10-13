package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;

public class DetalheDesativacaoCursoProgramaDTO {

	/** Lista de cursos. */
	private List<CursoDesativacaoDTO> cursos;
	
	/**
	 * Método parser de solicitação para detalhamento de desativação de curso.
	 * @param sol
	 */
	public void parseDetalhe(SolicitacaoCoordenador sol){
		cursos = new ArrayList<CursoDesativacaoDTO>();
		for(Curso curso: sol.getCursos()){
			CursoDesativacaoDTO cdDto = new CursoDesativacaoDTO();
			
			cdDto.parseCursoDTO(curso);
			cursos.add(cdDto);
		}
	}
	
	public List<CursoDesativacaoDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoDesativacaoDTO> cursos) {
		this.cursos = cursos;
	}
}