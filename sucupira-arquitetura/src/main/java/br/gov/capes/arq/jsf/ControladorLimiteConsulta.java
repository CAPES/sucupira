package br.gov.capes.arq.jsf;

/**
 * Classe auxiliar responsável pela limitação da quantidade de registros recuperados nas 
 * consultas
 * 
 * @author Cristiano Gomes
 *
 */
public class ControladorLimiteConsulta {

	/** Definie o valor padrão do limite de resultados recuperados na consulta */
	private final static Integer MAX_REGISTROS = 300;
	
	/** Indica a quantidade total de registros retornados na consulta */
	private int quantidadeTotalRegistro;
	
	/** Define o limite maximo de registros a serem exibidos na tela */
	private int limiteMaximoConsulta;
	
	
	/**
	 * Contrutor padrão, define o tamanho máximo da consulta
	 */
	public ControladorLimiteConsulta(){
		limiteMaximoConsulta = MAX_REGISTROS;
	}
	
	/**
	 * Construtor onde é possivel definir o limite maximo da consulta
	 * 
	 * @param limiteMaximoConsulta
	 */
	public ControladorLimiteConsulta(int limiteMaximoConsulta){
		this.limiteMaximoConsulta = limiteMaximoConsulta;
	}

	public int getQuantidadeTotalRegistro() {
		return quantidadeTotalRegistro;
	}

	public void setQuantidadeTotalRegistro(int quantidadeTotalRegistro) {
		this.quantidadeTotalRegistro = quantidadeTotalRegistro;
	}

	public int getLimiteMaximoConsulta() {
		return limiteMaximoConsulta;
	}

	public void setLimiteMaximoConsulta(int limiteMaximoConsulta) {
		this.limiteMaximoConsulta = limiteMaximoConsulta;
	}
}