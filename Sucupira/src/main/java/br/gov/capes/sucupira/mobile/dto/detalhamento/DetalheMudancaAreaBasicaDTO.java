package br.gov.capes.sucupira.mobile.dto.detalhamento;

import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;

public class DetalheMudancaAreaBasicaDTO {

	private String areaAvaliacaoAtual;
	
	private String novaAreaAvaliacao;

	public String getAreaAvaliacaoAtual() {
		return areaAvaliacaoAtual;
	}

	public void setAreaAvaliacaoAtual(String areaAvaliacaoAtual) {
		this.areaAvaliacaoAtual = areaAvaliacaoAtual;
	}

	public String getNovaAreaAvaliacao() {
		return novaAreaAvaliacao;
	}

	public void setNovaAreaAvaliacao(String novaAreaAvaliacao) {
		this.novaAreaAvaliacao = novaAreaAvaliacao;
	}

	public void parseDetalhe(SolicitacaoCoordenador sol) {
		this.areaAvaliacaoAtual = sol.getAreaAtual().trim() +" ("+sol.getAreaAvaliacaoAtual().trim()+ ")";
		this.novaAreaAvaliacao = sol.getNovaArea().trim()+" ("+sol.getNovaAreaAvaliacao().trim()+ ")";
	}
	
}
