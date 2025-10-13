package br.gov.capes.sucupira.indicadores.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

public class AssociacaoConsultorPrograma {

	private List<RelacionamentoPessoa> consultores;
	
	private List<Programa> programas;
	
	public AssociacaoConsultorPrograma(){
		
	}
	
	public void inicializar(){
		consultores = new ArrayList<RelacionamentoPessoa>();
		programas = new ArrayList<Programa>();
	}

	public List<RelacionamentoPessoa> getConsultores() {
		return consultores;
	}

	public void setConsultores(List<RelacionamentoPessoa> consultores) {
		this.consultores = consultores;
	}

	public List<Programa> getProgramas() {
		return programas;
	}

	public void setProgramas(List<Programa> programas) {
		this.programas = programas;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((consultores == null) ? 0 : consultores.hashCode());
		result = prime * result + ((programas == null) ? 0 : programas.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AssociacaoConsultorPrograma other = (AssociacaoConsultorPrograma) obj;
		if (consultores == null) {
			if (other.consultores != null)
				return false;
		} else if (!consultores.equals(other.consultores))
			return false;
		if (programas == null) {
			if (other.programas != null)
				return false;
		} else if (!programas.equals(other.programas))
			return false;
		return true;
	}
	
	
	
}
