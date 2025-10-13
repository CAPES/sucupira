package br.gov.capes.sucupira.avaliacao.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class AnaliseFichaDTO {
	
	private Object dados;
	private List<TipoAnaliseDTO> tiposAnalise;

	@JsonIgnore
	private Long idFichaPreenchida;
	
	@JsonIgnore
	private Long idSolicitacaoFicha;
	
	public Object getDados() {
		return dados;
	}

	public void setDados(Object dados) {
		this.dados = dados;
	}

	public List<TipoAnaliseDTO> getTiposAnalise() {
		return tiposAnalise;
	}

	public void setTiposAnalise(List<TipoAnaliseDTO> tiposAnalise) {
		this.tiposAnalise = tiposAnalise;
	}

	public Long getIdFichaPreenchida() {
		return idFichaPreenchida;
	}

	public void setIdFichaPreenchida(Long idFichaPreenchida) {
		this.idFichaPreenchida = idFichaPreenchida;
	}

	public Long getIdSolicitacaoFicha() {
		return idSolicitacaoFicha;
	}

	public void setIdSolicitacaoFicha(Long idSolicitacaoFicha) {
		this.idSolicitacaoFicha = idSolicitacaoFicha;
	}

}