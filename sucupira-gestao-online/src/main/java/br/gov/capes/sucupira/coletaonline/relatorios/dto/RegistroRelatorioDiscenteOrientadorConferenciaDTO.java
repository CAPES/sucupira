package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioDiscenteOrientadorConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioDiscenteOrientadorConferenciaDTO> {

	private static final long serialVersionUID = 2689224276986877189L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private String siglaIesDiscente;
	
	private String nomeIesDiscente;

	private Long idDiscente;
	
	private Long idPessoa;
	
	private String tipoDocumento;
	
	private String numeroDocumento;
	
	private String nomeDiscente;
	
	private String genero;
	
	private String dataNascimento;
	
	private String racaCor;
	
	private String portadorDeficiencia;
	
	private String pais;
	
	private String nacionalidade;
	
	private String email;
	
	private String orcid;
	
	private String abreviatura;
	
	private String nivel;
	
	private String situacao;
	
	private String dataMatricula;
	
	private String dataTitulacao;
	
	private Long idPessoaOrientador;
	
	private String nomeOrientador;
	
	private String tipoOrientador;
	
	private String inicioOrientacao;
	
	private String fimOrientacao;
	
	private String orientadorPrincipal;
	
	private String categoriaDocenteOrientador;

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

	public String getSiglaIesDiscente() {
		return siglaIesDiscente;
	}

	public void setSiglaIesDiscente(String siglaIesDiscente) {
		this.siglaIesDiscente = siglaIesDiscente;
	}

	public String getNomeIesDiscente() {
		return nomeIesDiscente;
	}

	public void setNomeIesDiscente(String nomeIesDiscente) {
		this.nomeIesDiscente = nomeIesDiscente;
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

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public String getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(String dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public String getRacaCor() {
		return racaCor;
	}

	public void setRacaCor(String racaCor) {
		this.racaCor = racaCor;
	}

	public String getPortadorDeficiencia() {
		return portadorDeficiencia;
	}

	public void setPortadorDeficiencia(String portadorDeficiencia) {
		this.portadorDeficiencia = portadorDeficiencia;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getDataMatricula() {
		return dataMatricula;
	}

	public void setDataMatricula(String dataMatricula) {
		this.dataMatricula = dataMatricula;
	}

	public String getDataTitulacao() {
		return dataTitulacao;
	}

	public void setDataTitulacao(String dataTitulacao) {
		this.dataTitulacao = dataTitulacao;
	}

	public String getNomeOrientador() {
		return nomeOrientador;
	}

	public void setNomeOrientador(String nomeOrientador) {
		this.nomeOrientador = nomeOrientador;
	}

	public String getTipoOrientador() {
		return tipoOrientador;
	}

	public void setTipoOrientador(String tipoOrientador) {
		this.tipoOrientador = tipoOrientador;
	}

	public String getInicioOrientacao() {
		return inicioOrientacao;
	}

	public void setInicioOrientacao(String inicioOrientacao) {
		this.inicioOrientacao = inicioOrientacao;
	}

	public String getFimOrientacao() {
		return fimOrientacao;
	}

	public void setFimOrientacao(String fimOrientacao) {
		this.fimOrientacao = fimOrientacao;
	}

	public String getOrientadorPrincipal() {
		return orientadorPrincipal;
	}

	public void setOrientadorPrincipal(String orientadorPrincipal) {
		this.orientadorPrincipal = orientadorPrincipal;
	}

	public String getCategoriaDocenteOrientador() {
		return categoriaDocenteOrientador;
	}

	public void setCategoriaDocenteOrientador(String categoriaDocenteOrientador) {
		this.categoriaDocenteOrientador = categoriaDocenteOrientador;
	}

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public Long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(Long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public Long getIdPessoaOrientador() {
		return idPessoaOrientador;
	}

	public void setIdPessoaOrientador(Long idPessoaOrientador) {
		this.idPessoaOrientador = idPessoaOrientador;
	}

	@Override
	public int compareTo(RegistroRelatorioDiscenteOrientadorConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIesDiscente().compareTo(o.getNomeIesDiscente());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeDiscente = this.getNomeDiscente().compareTo(o.getNomeDiscente());
					if (cNomeDiscente != 0) {
						return cNomeDiscente;
					} else {
						int cNivel = this.getNivel().compareTo(o.getNivel());
						if (cNivel != 0) {
							return cNivel;
						} else {
							if (this.getNomeOrientador() == null && o.getNomeOrientador() == null) {
								return 0;
							} else if (this.getNomeOrientador() != null && o.getNomeOrientador() == null) {
								return 1;
							} else if (this.getNomeOrientador() == null && o.getNomeOrientador() != null) {
								return -1;
							} else {
								return this.getNomeOrientador().compareTo(o.getNomeOrientador());
							}
						}
					}
				}
			}
		}
		return 0;
	}
	
}
