package br.gov.capes.arq.desambiguador.util;

public class IndividuoDicionario implements Comparable<IndividuoDicionario>{
	/** Nome completo. Configurado ao carregar o dicion�rio */
	private String nomeCompleto;
	
	/** Dist�ncia de distanciaLevenshtein */
	private int distanciaLevenshtein;
	
	/** Identificador que pode ser settado pelo cliente.*/
	private int id;
	
	public IndividuoDicionario(){
	}
	
	public IndividuoDicionario(IndividuoDicionario individuo) {
		this.nomeCompleto = individuo.nomeCompleto;
		this.distanciaLevenshtein = individuo.distanciaLevenshtein;
		this.id = individuo.id;
	}

	@Override
	public String toString(){
		return nomeCompleto;
	}
	
	public String getNomeCompleto() {
		return nomeCompleto;
	}
	public void setNomeCompleto(String nome) {
		this.nomeCompleto = nome;
	}
	public Integer getDistanciaLevenshtein() {
		return distanciaLevenshtein;
	}
	public void setDistanciaLevenshtein(Integer distanciaLevenshtein) {
		this.distanciaLevenshtein = distanciaLevenshtein;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}

	@Override
	public int compareTo(IndividuoDicionario individuo) {
		if(this.distanciaLevenshtein == individuo.distanciaLevenshtein){ 
			return 0;
		} else if( this.distanciaLevenshtein < individuo.distanciaLevenshtein ) {
			return -1;
		} else {
			return 1;
		}		
	}
}
