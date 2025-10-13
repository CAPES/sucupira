package br.gov.capes.arq.componente.dominio;

public class OrdemItemListagem<T> implements Comparable<OrdemItemListagem<T>>{

	private Integer nrOrdem;
	
	private T objeto;
	
	public OrdemItemListagem() {}
	
	public OrdemItemListagem(Integer nrOrdem, T objeto) {
		this.nrOrdem = nrOrdem;
		this.objeto = objeto;
	}

	public Integer getNrOrdem() {
		return nrOrdem;
	}

	public void setNrOrdem(Integer nrOrdem) {
		this.nrOrdem = nrOrdem;
	}

	public T getObjeto() {
		return objeto;
	}

	public void setObjeto(T objeto) {
		this.objeto = objeto;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nrOrdem == null) ? 0 : nrOrdem.hashCode());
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
		OrdemItemListagem other = (OrdemItemListagem) obj;
		if (nrOrdem == null) {
			if (other.nrOrdem != null)
				return false;
		} else if (!nrOrdem.equals(other.nrOrdem))
			return false;
		return true;
	}

	@Override
	public int compareTo(OrdemItemListagem<T> o) {
		return this.nrOrdem.compareTo(o.getNrOrdem());
	}
	
	
}
