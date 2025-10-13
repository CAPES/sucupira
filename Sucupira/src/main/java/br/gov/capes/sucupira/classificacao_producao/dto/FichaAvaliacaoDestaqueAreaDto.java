package br.gov.capes.sucupira.classificacao_producao.dto;

public class FichaAvaliacaoDestaqueAreaDto {
	
	private long idFichaArea;
	
	private long idFicha;
	
	private String nomeEvento;
	
	private String nomeFicha;

	public long getIdFichaArea() {
		return idFichaArea;
	}

	public void setIdFichaArea(long idFichaArea) {
		this.idFichaArea = idFichaArea;
	}

	public long getIdFicha() {
		return idFicha;
	}

	public void setIdFicha(long idFicha) {
		this.idFicha = idFicha;
	}

	public String getNomeEvento() {
		return nomeEvento;
	}

	public void setNomeEvento(String nomeEvento) {
		this.nomeEvento = nomeEvento;
	}

	public String getNomeFicha() {
		return nomeFicha;
	}

	public void setNomeFicha(String nomeFicha) {
		this.nomeFicha = nomeFicha;
	}
	
}
