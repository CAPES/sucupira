package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioDocenteConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioDocenteConferenciaDTO> {

	private static final long serialVersionUID = 1583288946848404800L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idDocente;
	
	private Long idPessoa;
	
	private String nomeDocente;
	
	private String tipoDocumento;
	
	private String numeroDocumento;
	
	private String numeroCurriculoLattes;
	
	private String tipoVinculoEmpregaticio;
	
	private String regimeTrabalho;
	
	private String dataAdmissao;
	
	private String dataDesligamento;
	
	private String categoria;
	
	private String inicioCategoria;
	
	private String fimCategoria;
	
	private Long cargaHorariaSemanalPrograma;
	
	private String siglaIesDocente;
	
	private String nomeIesDocente;
	
	private String tipoBolsaCNPq;
	
	private String modalidadeBolsaCNPq;
	
	private String categoriaBolsaCNPq;
	
	private String pais;
	
	private String nacionalidade;
	
	private String dataNascimento;
	
	private String email;
	
	private String orcid;
	
	private String abreviatura;
	
	private String titulacao;
	
	private Long anoTitulacao;
	
	private String areaConhecimentoTitulacao;
	
	private String paisTitulacao;
	
	private String siglaIesTitulacao;
	
	private String nomeIesTitulacao;
	
	private Long quantidadeOrientacoesMestrado;
	
	private Long quantidadeOrientacoesDoutorado;
	
	private Long quantidadeCoorientacoesMestrado;
	
	private Long quantidadeCoorientacoesDoutorado;
	
	private Long quantidadeOrientacoesMonografia;
	
	private Long numeroDisciplinasGraduacao;
	
	private Long quantidadeOrientacoesIniciacaoCientifica;
	
	private Long quantidadeOrientacoesTutoria;
	
	private Long cargaHorariaAnualGraduacao;
	
	private Long quantidadeOrientacoesExternasMestrado;
	
	private Long quantidadeOrientacoesExternasMestradoProfissional;
	
	private Long quantidadeOrientacoesExternasDoutorado;
	
	private Long quantidadeOrientacoesExternasDoutoradoProfissional;
	
	private Long quantidadeCoorientacoesExternasMestrado;
	
	private Long quantidadeCoorientacoesExternasMestradoProfissional;
	
	private Long quantidadeCoorientacoesExternasDoutorado;
	
	private Long quantidadeCoorientacoesExternasDoutoradoProfissional;
	
	private Long quantidadeAfastamento;
	
	private String motivoAfastamento;
	
	private String dataInicioAfastamento;
	
	private String dataFimAfastamento;
	
	private String possuiVinculoPCI;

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

	public Long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(Long idDocente) {
		this.idDocente = idDocente;
	}

	public Long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(Long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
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

	public String getNumeroCurriculoLattes() {
		return numeroCurriculoLattes;
	}

	public void setNumeroCurriculoLattes(String numeroCurriculoLattes) {
		this.numeroCurriculoLattes = numeroCurriculoLattes;
	}

	public String getTipoVinculoEmpregaticio() {
		return tipoVinculoEmpregaticio;
	}

	public void setTipoVinculoEmpregaticio(String tipoVinculoEmpregaticio) {
		this.tipoVinculoEmpregaticio = tipoVinculoEmpregaticio;
	}

	public String getRegimeTrabalho() {
		return regimeTrabalho;
	}

	public void setRegimeTrabalho(String regimeTrabalho) {
		this.regimeTrabalho = regimeTrabalho;
	}

	public String getDataAdmissao() {
		return dataAdmissao;
	}

	public void setDataAdmissao(String dataAdmissao) {
		this.dataAdmissao = dataAdmissao;
	}

	public String getDataDesligamento() {
		return dataDesligamento;
	}

	public void setDataDesligamento(String dataDesligamento) {
		this.dataDesligamento = dataDesligamento;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getInicioCategoria() {
		return inicioCategoria;
	}

	public void setInicioCategoria(String inicioCategoria) {
		this.inicioCategoria = inicioCategoria;
	}

	public String getFimCategoria() {
		return fimCategoria;
	}

	public void setFimCategoria(String fimCategoria) {
		this.fimCategoria = fimCategoria;
	}

	public Long getCargaHorariaSemanalPrograma() {
		return cargaHorariaSemanalPrograma;
	}

	public void setCargaHorariaSemanalPrograma(Long cargaHorariaSemanalPrograma) {
		this.cargaHorariaSemanalPrograma = cargaHorariaSemanalPrograma;
	}

	public String getSiglaIesDocente() {
		return siglaIesDocente;
	}

	public void setSiglaIesDocente(String siglaIesDocente) {
		this.siglaIesDocente = siglaIesDocente;
	}

	public String getNomeIesDocente() {
		return nomeIesDocente;
	}

	public void setNomeIesDocente(String nomeIesDocente) {
		this.nomeIesDocente = nomeIesDocente;
	}

	public String getTipoBolsaCNPq() {
		return tipoBolsaCNPq;
	}

	public void setTipoBolsaCNPq(String tipoBolsaCNPq) {
		this.tipoBolsaCNPq = tipoBolsaCNPq;
	}

	public String getModalidadeBolsaCNPq() {
		return modalidadeBolsaCNPq;
	}

	public void setModalidadeBolsaCNPq(String modalidadeBolsaCNPq) {
		this.modalidadeBolsaCNPq = modalidadeBolsaCNPq;
	}

	public String getCategoriaBolsaCNPq() {
		return categoriaBolsaCNPq;
	}

	public void setCategoriaBolsaCNPq(String categoriaBolsaCNPq) {
		this.categoriaBolsaCNPq = categoriaBolsaCNPq;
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

	public String getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(String dataNascimento) {
		this.dataNascimento = dataNascimento;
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

	public Long getQuantidadeOrientacoesMestrado() {
		return quantidadeOrientacoesMestrado;
	}

	public void setQuantidadeOrientacoesMestrado(Long quantidadeOrientacoesMestrado) {
		this.quantidadeOrientacoesMestrado = quantidadeOrientacoesMestrado;
	}

	public Long getQuantidadeOrientacoesDoutorado() {
		return quantidadeOrientacoesDoutorado;
	}

	public void setQuantidadeOrientacoesDoutorado(Long quantidadeOrientacoesDoutorado) {
		this.quantidadeOrientacoesDoutorado = quantidadeOrientacoesDoutorado;
	}

	public Long getQuantidadeOrientacoesMonografia() {
		return quantidadeOrientacoesMonografia;
	}

	public void setQuantidadeOrientacoesMonografia(Long quantidadeOrientacoesMonografia) {
		this.quantidadeOrientacoesMonografia = quantidadeOrientacoesMonografia;
	}

	public Long getNumeroDisciplinasGraduacao() {
		return numeroDisciplinasGraduacao;
	}

	public void setNumeroDisciplinasGraduacao(Long numeroDisciplinasGraduacao) {
		this.numeroDisciplinasGraduacao = numeroDisciplinasGraduacao;
	}

	public Long getQuantidadeOrientacoesIniciacaoCientifica() {
		return quantidadeOrientacoesIniciacaoCientifica;
	}

	public void setQuantidadeOrientacoesIniciacaoCientifica(Long quantidadeOrientacoesIniciacaoCientifica) {
		this.quantidadeOrientacoesIniciacaoCientifica = quantidadeOrientacoesIniciacaoCientifica;
	}

	public Long getQuantidadeOrientacoesTutoria() {
		return quantidadeOrientacoesTutoria;
	}

	public void setQuantidadeOrientacoesTutoria(Long quantidadeOrientacoesTutoria) {
		this.quantidadeOrientacoesTutoria = quantidadeOrientacoesTutoria;
	}

	public Long getCargaHorariaAnualGraduacao() {
		return cargaHorariaAnualGraduacao;
	}

	public void setCargaHorariaAnualGraduacao(Long cargaHorariaAnualGraduacao) {
		this.cargaHorariaAnualGraduacao = cargaHorariaAnualGraduacao;
	}

	public Long getQuantidadeOrientacoesExternasMestrado() {
		return quantidadeOrientacoesExternasMestrado;
	}

	public void setQuantidadeOrientacoesExternasMestrado(Long quantidadeOrientacoesExternasMestrado) {
		this.quantidadeOrientacoesExternasMestrado = quantidadeOrientacoesExternasMestrado;
	}

	public Long getQuantidadeOrientacoesExternasMestradoProfissional() {
		return quantidadeOrientacoesExternasMestradoProfissional;
	}

	public void setQuantidadeOrientacoesExternasMestradoProfissional(
			Long quantidadeOrientacoesExternasMestradoProfissional) {
		this.quantidadeOrientacoesExternasMestradoProfissional = quantidadeOrientacoesExternasMestradoProfissional;
	}

	public Long getQuantidadeOrientacoesExternasDoutorado() {
		return quantidadeOrientacoesExternasDoutorado;
	}

	public void setQuantidadeOrientacoesExternasDoutorado(Long quantidadeOrientacoesExternasDoutorado) {
		this.quantidadeOrientacoesExternasDoutorado = quantidadeOrientacoesExternasDoutorado;
	}

	public Long getQuantidadeOrientacoesExternasDoutoradoProfissional() {
		return quantidadeOrientacoesExternasDoutoradoProfissional;
	}

	public void setQuantidadeOrientacoesExternasDoutoradoProfissional(
			Long quantidadeOrientacoesExternasDoutoradoProfissional) {
		this.quantidadeOrientacoesExternasDoutoradoProfissional = quantidadeOrientacoesExternasDoutoradoProfissional;
	}
	
	public Long getQuantidadeAfastamento() {
		return quantidadeAfastamento;
	}

	public void setQuantidadeAfastamento(Long quantidadeAfastamento) {
		this.quantidadeAfastamento = quantidadeAfastamento;
	}

	public String getMotivoAfastamento() {
		return motivoAfastamento;
	}

	public void setMotivoAfastamento(String motivoAfastamento) {
		this.motivoAfastamento = motivoAfastamento;
	}

	public String getDataInicioAfastamento() {
		return dataInicioAfastamento;
	}

	public void setDataInicioAfastamento(String dataInicioAfastamento) {
		this.dataInicioAfastamento = dataInicioAfastamento;
	}

	public String getDataFimAfastamento() {
		return dataFimAfastamento;
	}

	public void setDataFimAfastamento(String dataFimAfastamento) {
		this.dataFimAfastamento = dataFimAfastamento;
	}

	public String getPossuiVinculoPCI() {
		return possuiVinculoPCI;
	}

	public void setPossuiVinculoPCI(String possuiVinculoPCI) {
		this.possuiVinculoPCI = possuiVinculoPCI;
	}

	@Override
	public int compareTo(RegistroRelatorioDocenteConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					return this.getNomeDocente().compareTo(o.getNomeDocente());
				}
			}
		}
		return 0;
	}

	public Long getQuantidadeCoorientacoesMestrado() {
		return quantidadeCoorientacoesMestrado;
	}

	public void setQuantidadeCoorientacoesMestrado(Long quantidadeCoorientacoesMestrado) {
		this.quantidadeCoorientacoesMestrado = quantidadeCoorientacoesMestrado;
	}

	public Long getQuantidadeCoorientacoesDoutorado() {
		return quantidadeCoorientacoesDoutorado;
	}

	public void setQuantidadeCoorientacoesDoutorado(Long quantidadeCoorientacoesDoutorado) {
		this.quantidadeCoorientacoesDoutorado = quantidadeCoorientacoesDoutorado;
	}

	public Long getQuantidadeCoorientacoesExternasMestrado() {
		return quantidadeCoorientacoesExternasMestrado;
	}

	public void setQuantidadeCoorientacoesExternasMestrado(Long quantidadeCoorientacoesExternasMestrado) {
		this.quantidadeCoorientacoesExternasMestrado = quantidadeCoorientacoesExternasMestrado;
	}

	public Long getQuantidadeCoorientacoesExternasMestradoProfissional() {
		return quantidadeCoorientacoesExternasMestradoProfissional;
	}

	public void setQuantidadeCoorientacoesExternasMestradoProfissional(
			Long quantidadeCoorientacoesExternasMestradoProfissional) {
		this.quantidadeCoorientacoesExternasMestradoProfissional = quantidadeCoorientacoesExternasMestradoProfissional;
	}

	public Long getQuantidadeCoorientacoesExternasDoutorado() {
		return quantidadeCoorientacoesExternasDoutorado;
	}

	public void setQuantidadeCoorientacoesExternasDoutorado(Long quantidadeCoorientacoesExternasDoutorado) {
		this.quantidadeCoorientacoesExternasDoutorado = quantidadeCoorientacoesExternasDoutorado;
	}

	public Long getQuantidadeCoorientacoesExternasDoutoradoProfissional() {
		return quantidadeCoorientacoesExternasDoutoradoProfissional;
	}

	public void setQuantidadeCoorientacoesExternasDoutoradoProfissional(
			Long quantidadeCoorientacoesExternasDoutoradoProfissional) {
		this.quantidadeCoorientacoesExternasDoutoradoProfissional = quantidadeCoorientacoesExternasDoutoradoProfissional;
	}
	
}
