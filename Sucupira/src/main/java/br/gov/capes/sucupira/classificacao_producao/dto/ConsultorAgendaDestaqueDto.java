package br.gov.capes.sucupira.classificacao_producao.dto;

import javax.persistence.Transient;

import br.gov.capes.sae.dominio.EventoSAE;

public class ConsultorAgendaDestaqueDto {
	
	
	private String nomeConsultor;
	private String instituicao;
	private String documento;
	private Long idConsultor;
	private Long idInstituicao;
	private boolean isCoordenardor;
	
	@Transient
	private EventoSAE eventoSae;
	
	
	public String getNomeConsultor() {
		return nomeConsultor;
	}
	public void setNomeConsultor(String nomeConsultor) {
		this.nomeConsultor = nomeConsultor;
	}
	
	public Long getIdConsultor() {
		return idConsultor;
	}
	public void setIdConsultor(Long idConsultor) {
		this.idConsultor = idConsultor;
	}
	public Long getIdInstituicao() {
		return idInstituicao;
	}
	public void setIdInstituicao(Long idInstituicao) {
		this.idInstituicao = idInstituicao;
	}
	public String getDocumento() {
		return documento;
	}
	public void setDocumento(String documento) {
		this.documento = documento;
	}
	public String getInstituicao() {
		return instituicao;
	}
	public void setInstituicao(String instituicao) {
		this.instituicao = instituicao;
	}
	public boolean isCoordenardor() {
		return isCoordenardor;
	}
	public void setCoordenardor(boolean isCoordenardor) {
		this.isCoordenardor = isCoordenardor;
	}
	
	public EventoSAE getEventoSae() {
		return eventoSae;
	}
	
	public void setEventoSae(EventoSAE eventoSae) {
		this.eventoSae = eventoSae;
	}
		
}
