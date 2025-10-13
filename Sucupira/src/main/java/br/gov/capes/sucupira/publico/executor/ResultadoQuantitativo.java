package br.gov.capes.sucupira.publico.executor;

public class ResultadoQuantitativo {

	boolean finalizado;
	long resultado;
	
	public boolean isFinalizado() {
		return finalizado;
	}
	public void setFinalizado(boolean finalizado) {
		this.finalizado = finalizado;
	}
	public long getResultado() {
		return resultado;
	}
	public void setResultado(long resultado) {
		this.resultado = resultado;
	}
	
}