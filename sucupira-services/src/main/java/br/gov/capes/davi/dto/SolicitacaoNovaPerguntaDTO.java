package br.gov.capes.davi.dto;

import java.util.Map;

public class SolicitacaoNovaPerguntaDTO {
	
	private String pergunta;
	
	private Map<String, Object> parametrizacao;
	
	public SolicitacaoNovaPerguntaDTO() {}
	
	public SolicitacaoNovaPerguntaDTO(String pergunta) {
		this.pergunta = pergunta;
	}

	public SolicitacaoNovaPerguntaDTO(String pergunta, Map<String,Object> parametrizacao) {
		this.pergunta = pergunta;
		this.parametrizacao = parametrizacao;
	}
	
	public String getPergunta() {
		return pergunta;
	}

	public void setPergunta(String pergunta) {
		this.pergunta = pergunta;
	}

	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
	}

}