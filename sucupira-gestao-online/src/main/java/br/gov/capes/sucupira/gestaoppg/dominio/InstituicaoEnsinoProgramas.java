package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

public class InstituicaoEnsinoProgramas {

	private InstituicaoEnsino instituicaoEnsino;
	
	private Set<Programa> programas;
	
	public InstituicaoEnsinoProgramas() {
		instituicaoEnsino = new InstituicaoEnsino();
		programas = new TreeSet<>(new Comparator<Programa>() {
			public int compare(Programa o1, Programa o2) {
				return o1.getDescricao().compareTo(o2.getDescricao());
			}
		});
	}
	
	public boolean addPrograma(Programa programa){
		return programas.add(programa);
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public Set<Programa> getProgramas() {
		return programas;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((instituicaoEnsino == null) ? 0 : instituicaoEnsino.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		
		if (obj == null || getClass() != obj.getClass())
			return false;
		
		InstituicaoEnsinoProgramas other = (InstituicaoEnsinoProgramas) obj;
		if (instituicaoEnsino == null || other.instituicaoEnsino == null) {
			return false;
		}
		
		return instituicaoEnsino.equals(other.instituicaoEnsino);
	}
	
}
