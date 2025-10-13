package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

import java.util.List;

import br.gov.capes.arq.helper.Pair;

public class ComparadorQuesitoFichaDto {

	private String tituloLeft;
	private String tituloRight;
	private List<Pair<String,String>> apreciacao;
	private List<Pair<String,String>> reconsideracao;
	
	public ComparadorQuesitoFichaDto() {
		super();
	}
	
	public ComparadorQuesitoFichaDto(String tituloLeft, String tituloRight, List<Pair<String, String>> apreciacao,
			List<Pair<String, String>> reconsideracao) {
		super();
		this.tituloLeft = tituloLeft;
		this.tituloRight = tituloRight;
		this.apreciacao = apreciacao;
		this.reconsideracao = reconsideracao;
	}

	public String getTituloLeft() {
		return tituloLeft;
	}
	public void setTituloLeft(String tituloLeft) {
		this.tituloLeft = tituloLeft;
	}
	public String getTituloRight() {
		return tituloRight;
	}
	public void setTituloRight(String tituloRight) {
		this.tituloRight = tituloRight;
	}
	public List<Pair<String, String>> getApreciacao() {
		return apreciacao;
	}
	public void setApreciacao(List<Pair<String, String>> apreciacao) {
		this.apreciacao = apreciacao;
	}
	public List<Pair<String, String>> getReconsideracao() {
		return reconsideracao;
	}
	public void setReconsideracao(List<Pair<String, String>> reconsideracao) {
		this.reconsideracao = reconsideracao;
	}
	
	
}
