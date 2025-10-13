package br.gov.capes.davi.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class SolicitacaoAnaliseFichaDTO {
	
	private Object dados;
	private List<SolicitacaoTipoAnaliseDTO> tiposAnalise;
	private Map<String,Object> parametrizacao;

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

	public List<SolicitacaoTipoAnaliseDTO> getTiposAnalise() {
		return tiposAnalise;
	}

	public void setTiposAnalise(List<SolicitacaoTipoAnaliseDTO> tiposAnalise) {
		this.tiposAnalise = tiposAnalise;
	}

	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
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