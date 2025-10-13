package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioParticipanteExternoConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioParticipanteExternoConferenciaDTO> {

	private static final long serialVersionUID = -4054386902694458727L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idPessoa;
	
	private Long idParticipanteExterno;
	
	private String nomeParticipanteExterno;
	
	private String tipoDocumento;
	
	private String numeroDocumento;
	
	private String orcid;

	private String email;

	private String abreviatura;
	
	private String dataNascimento;
	
	private String genero;
	
	private String pais;
	
	private String nacionalidade;
	
	private String paisInstituicaoOrigem;
	
	private String nomeInstituicaoOrigem;
	
	private String tiposParticipacao;
	
	private String titulacao;
	
	private Long anoTitulacao;
	
	private String areaConhecimentoTitulacao;
	
	private String paisTitulacao;
	
	private String siglaIesTitulacao;
	
	private String nomeIesTitulacao;

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public Long getIdParticipanteExterno() {
		return idParticipanteExterno;
	}

	public void setIdParticipanteExterno(Long idEgresso) {
		this.idParticipanteExterno = idEgresso;
	}

	public Long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(Long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public String getNomeParticipanteExterno() {
		return nomeParticipanteExterno;
	}

	public void setNomeParticipanteExterno(String nomeEgresso) {
		this.nomeParticipanteExterno = nomeEgresso;
	}

	public String getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	public String getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(String dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public String getPais() {
		return pais;
	}

	public void setPais(String pais) {
		this.pais = pais;
	}

	public String getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
	}

	public String getOrcid() {
		return orcid;
	}

	public void setOrcid(String orcid) {
		this.orcid = orcid;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTitulacao() {
		return titulacao;
	}

	public void setTitulacao(String titulacao) {
		this.titulacao = titulacao;
	}

	public Long getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(Long anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}

	public String getAreaConhecimentoTitulacao() {
		return areaConhecimentoTitulacao;
	}

	public void setAreaConhecimentoTitulacao(String areaConhecimentoTitulacao) {
		this.areaConhecimentoTitulacao = areaConhecimentoTitulacao;
	}

	public String getPaisTitulacao() {
		return paisTitulacao;
	}

	public void setPaisTitulacao(String paisTitulacao) {
		this.paisTitulacao = paisTitulacao;
	}

	public String getSiglaIesTitulacao() {
		return siglaIesTitulacao;
	}

	public void setSiglaIesTitulacao(String siglaIesTitulacao) {
		this.siglaIesTitulacao = siglaIesTitulacao;
	}

	public String getNomeIesTitulacao() {
		return nomeIesTitulacao;
	}

	public void setNomeIesTitulacao(String nomeIesTitulacao) {
		this.nomeIesTitulacao = nomeIesTitulacao;
	}

	public String getPaisInstituicaoOrigem() {
		return paisInstituicaoOrigem;
	}

	public void setPaisInstituicaoOrigem(String paisInstituicaoOrigem) {
		this.paisInstituicaoOrigem = paisInstituicaoOrigem;
	}

	public String getNomeInstituicaoOrigem() {
		return nomeInstituicaoOrigem;
	}

	public void setNomeInstituicaoOrigem(String nomeInstituicaoOrigem) {
		this.nomeInstituicaoOrigem = nomeInstituicaoOrigem;
	}

	public String getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(String tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
	}

	@Override
	public int compareTo(RegistroRelatorioParticipanteExternoConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					return this.getNomeParticipanteExterno().compareTo(o.getNomeParticipanteExterno());
				}
			}
		}
		return 0;
	}
	
}
