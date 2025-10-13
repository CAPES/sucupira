package br.gov.capes.arq.jsf;

/**
 * Classe auxiliar para controlar mecanismo de paginação em relatório
 * 
 * @author Thiago Adelino
 *
 */
public class PaginacaoListagem {
	
	/** Quantidade de registros que devem ser exibidos por página */
	private int quantidadeRegistrosPagina;
	
	/** Total de Registros encontrados na consulta. */
	private int totalRegistros;
	
	/** Página Atual da consulta. */
	private int paginaAtual;
	
	/** Construtor da classe PaginacaoListagem. */
	public PaginacaoListagem(int paginaAtual){
		 this.quantidadeRegistrosPagina = 50;
		 this.paginaAtual = paginaAtual;
	}
	
	/** Construtor da classe PaginacaoListagem. */
	public PaginacaoListagem(int paginaAtual, int quantidadeRegistrosPagina){
		 this.paginaAtual = paginaAtual;
		 this.quantidadeRegistrosPagina = quantidadeRegistrosPagina;
	}

	/**
	 * Retorna um boolean que indica se o botão Anterior deve ser desabilitado.
	 * 
	 */
	public boolean isAnteriorDesabilitado(){
		return paginaAtual == 1;
	}
	
	/**
	 * Retorna um boolean que indica se o botão próximo deve ser desabilitado.
	 * 
	 */
	public boolean isProximoDesabilitado(){
		return paginaAtual == (getQuantidadePaginas());
	}
	
	/**
	 * Método que retorna a quantidade de páginas necessárias para a listagem
	 * (Dependente do número de resultados da consulta e da quantidade de itens por página)
	 * 
	 * @return
	 */
	public int getQuantidadePaginas() {
		
		double totalReg = totalRegistros;
		double quantRegPag = quantidadeRegistrosPagina;
		if((totalReg % quantRegPag) == 0){
			int qtPag = (totalRegistros/quantidadeRegistrosPagina);
			if(qtPag > 0)
				return qtPag;
			else 
				return 1;
		}
		else
			return (totalRegistros/quantidadeRegistrosPagina)+1;
	}

	/** Método que retorna o valor a ser colocado no FirstResult da Query */
	public int getFirstResult(){
		if(paginaAtual != 1){
			int firstResult = ((paginaAtual)*(quantidadeRegistrosPagina))-quantidadeRegistrosPagina;
			return firstResult < 0 ? 0 : firstResult;
		}else
			return 0;
	}
	
	public int getMaxResult(){

		return getQuantidadeRegistrosPagina();
	}
	
	public int getQuantidadeRegistrosPagina() {
		return quantidadeRegistrosPagina;
	}

	public void setQuantidadeRegistrosPagina(int quantidadeRegistrosPagina) {
		this.quantidadeRegistrosPagina = quantidadeRegistrosPagina;
	}

	public int getTotalRegistros() {
		return totalRegistros;
	}

	public void setTotalRegistros(int totalRegistros) {
		this.totalRegistros = totalRegistros;
	}

	public int getPaginaAtual() {
		return paginaAtual;
	}

	public void setPaginaAtual(int paginaAtual) {
		this.paginaAtual = paginaAtual;
	}

}
