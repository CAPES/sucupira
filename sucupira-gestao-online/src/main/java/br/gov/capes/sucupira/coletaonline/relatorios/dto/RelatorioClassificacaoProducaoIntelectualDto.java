package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RelatorioClassificacaoProducaoIntelectualDto {
	
	private String cdPrograma;
	
	private String nomePrograma;
	
	private String sgIes;
	
	private String nomeIes;
	
	private int anoBase;
	
	private String nomeProducao;
	
	private String nomeEventoClassificacao;
	
	private Long idTpProducao;
	
	private Long idSubTpProducao;
	
	private String nomeTpProducao;
	
	private String nomeSubTpProducao;
	
	private String estrato;
	
	private String cdIdentificadorVeiculo;
	
	private String tituloPadronizado;
	
	private String pttCorrespondencia;
	
	private String eventoAnais;
	
	private String nomeAutor;
	
	private Long idAddProducao;
	
	private Boolean inGlosa;

	public String getCdPrograma() {
		return cdPrograma;
	}

	public void setCdPrograma(String cdPrograma) {
		this.cdPrograma = cdPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getSgIes() {
		return sgIes;
	}

	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public String getNomeEventoClassificacao() {
		return nomeEventoClassificacao;
	}

	public void setNomeEventoClassificacao(String nomeEventoClassificacao) {
		this.nomeEventoClassificacao = nomeEventoClassificacao;
	}

	public String getNomeTpProducao() {
		return nomeTpProducao;
	}

	public void setNomeTpProducao(String nomeTpProducao) {
		this.nomeTpProducao = nomeTpProducao;
	}

	public String getNomeSubTpProducao() {
		return nomeSubTpProducao;
	}

	public void setNomeSubTpProducao(String nomeSubTpProducao) {
		this.nomeSubTpProducao = nomeSubTpProducao;
	}

	public String getEstrato() {
		return estrato;
	}

	public void setEstrato(String estrato) {
		this.estrato = estrato;
	}

	public String getCdIdentificadorVeiculo() {
		return cdIdentificadorVeiculo;
	}

	public void setCdIdentificadorVeiculo(String cdIdentificadorVeiculo) {
		this.cdIdentificadorVeiculo = cdIdentificadorVeiculo;
	}

	public String getTituloPadronizado() {
		return tituloPadronizado;
	}

	public void setTituloPadronizado(String tituloPadronizado) {
		this.tituloPadronizado = tituloPadronizado;
	}

	public String getPttCorrespondencia() {
		return pttCorrespondencia;
	}

	public void setPttCorrespondencia(String pttCorrespondencia) {
		this.pttCorrespondencia = pttCorrespondencia;
	}

	public String getEventoAnais() {
		return eventoAnais;
	}

	public void setEventoAnais(String eventoAnais) {
		this.eventoAnais = eventoAnais;
	}

	public Long getIdTpProducao() {
		return idTpProducao;
	}

	public void setIdTpProducao(Long idTpProducao) {
		this.idTpProducao = idTpProducao;
	}

	public Long getIdSubTpProducao() {
		return idSubTpProducao;
	}

	public void setIdSubTpProducao(Long idSubTpProducao) {
		this.idSubTpProducao = idSubTpProducao;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public Long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(Long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idAddProducao == null) ? 0 : idAddProducao.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RelatorioClassificacaoProducaoIntelectualDto other = (RelatorioClassificacaoProducaoIntelectualDto) obj;
		if (idAddProducao == null) {
			if (other.idAddProducao != null)
				return false;
		} else if (!idAddProducao.equals(other.idAddProducao))
			return false;
		return true;
	}

	public Boolean getInGlosa() {
		return inGlosa;
	}

	public void setInGlosa(Boolean inGlosa) {
		this.inGlosa = inGlosa;
	}

}
