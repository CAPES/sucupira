package br.gov.capes.sucupira.pcn.dto;

import java.util.List;

public class MensagemGeappDTO {

	private String dsMensagem;
	
	private String dsTitulo;
	
	private List<String> identificadores;
	
	private String nmAppBundle;
	
	private String nmOnesignalAppId;
	
	private String nmOnesignalRestApiKey;
	
	private String nrCpf;
	
	private Integer stMural;
	
	private Integer stNotificar;
	
	private Integer idMobileApp;
	
	public String getDsMensagem() {
		return dsMensagem;
	}

	public void setDsMensagem(String dsMensagem) {
		this.dsMensagem = dsMensagem;
	}

	public String getDsTitulo() {
		return dsTitulo;
	}

	public void setDsTitulo(String dsTitulo) {
		this.dsTitulo = dsTitulo;
	}

	public List<String> getIdentificadores() {
		return identificadores;
	}

	public void setIdentificadores(List<String> identificadores) {
		this.identificadores = identificadores;
	}

	public String getNmAppBundle() {
		return nmAppBundle;
	}

	public void setNmAppBundle(String nmAppBundle) {
		this.nmAppBundle = nmAppBundle;
	}

	public String getNmOnesignalAppId() {
		return nmOnesignalAppId;
	}

	public void setNmOnesignalAppId(String nmOnesignalAppId) {
		this.nmOnesignalAppId = nmOnesignalAppId;
	}

	public String getNmOnesignalRestApiKey() {
		return nmOnesignalRestApiKey;
	}

	public void setNmOnesignalRestApiKey(String nmOnesignalRestApiKey) {
		this.nmOnesignalRestApiKey = nmOnesignalRestApiKey;
	}

	public String getNrCpf() {
		return nrCpf;
	}

	public void setNrCpf(String nrCpf) {
		this.nrCpf = nrCpf;
	}

	public Integer getStMural() {
		return stMural;
	}

	public void setStMural(Integer stMural) {
		this.stMural = stMural;
	}

	public Integer getStNotificar() {
		return stNotificar;
	}

	public void setStNotificar(Integer stNotificar) {
		this.stNotificar = stNotificar;
	}

	public Integer getIdMobileApp() {
		return idMobileApp;
	}

	public void setIdMobileApp(Integer idMobileApp) {
		this.idMobileApp = idMobileApp;
	}
	
	
}
