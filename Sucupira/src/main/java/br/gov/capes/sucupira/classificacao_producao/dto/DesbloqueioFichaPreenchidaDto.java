package br.gov.capes.sucupira.classificacao_producao.dto;

public class DesbloqueioFichaPreenchidaDto {
	
	
	private Long idFichaDestaquePreenchida;
	private String nmProducao;
	private String nmDiscente;
	private String sgIES;
	private String nmPrograma;
	private String cdPrograma;
	private String dsTpSitFicDestPreenchida;
	private Long idConsultorAgendaDestaque;
	private String nmPessoa;
	
	
	public Long getIdFichaDestaquePreenchida() {
		return idFichaDestaquePreenchida;
	}
	public void setIdFichaDestaquePreenchida(Long idFichaDestaquePreenchida) {
		this.idFichaDestaquePreenchida = idFichaDestaquePreenchida;
	}
	public String getNmProducao() {
		return nmProducao;
	}
	public void setNmProducao(String nmProducao) {
		this.nmProducao = nmProducao;
	}
	public String getNmDiscente() {
		return nmDiscente;
	}
	public void setNmDiscente(String nmDiscente) {
		this.nmDiscente = nmDiscente;
	}
	public String getSgIES() {
		return sgIES;
	}
	public void setSgIES(String sgIES) {
		this.sgIES = sgIES;
	}
	public String getNmPrograma() {
		return nmPrograma;
	}
	public void setNmPrograma(String nmPrograma) {
		this.nmPrograma = nmPrograma;
	}
	public String getCdPrograma() {
		return cdPrograma;
	}
	public void setCdPrograma(String cdPrograma) {
		this.cdPrograma = cdPrograma;
	}
	public String getDsTpSitFicDestPreenchida() {
		return dsTpSitFicDestPreenchida;
	}
	public void setDsTpSitFicDestPreenchida(String dsTpSitFicDestPreenchida) {
		this.dsTpSitFicDestPreenchida = dsTpSitFicDestPreenchida;
	}
	public Long getIdConsultorAgendaDestaque() {
		return idConsultorAgendaDestaque;
	}
	public void setIdConsultorAgendaDestaque(Long idConsultorAgendaDestaque) {
		this.idConsultorAgendaDestaque = idConsultorAgendaDestaque;
	}
	public String getNmPessoa() {
		return nmPessoa;
	}
	public void setNmPessoa(String nmPessoa) {
		this.nmPessoa = nmPessoa;
	}
	

}
