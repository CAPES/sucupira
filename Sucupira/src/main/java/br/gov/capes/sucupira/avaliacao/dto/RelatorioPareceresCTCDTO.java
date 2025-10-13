package br.gov.capes.sucupira.avaliacao.dto;

public class RelatorioPareceresCTCDTO {

	private String cdPrograma;
    private String nmPrograma;
    private String siglaIes;
    private String nmIes;
    private String nmColegio;
    private String nmAreaAvaliacao;
    private String modalidadePPG;
    private String formaAssociativa;
    private String situacaoFicha;
    private String parecerComissao;
    private String parecer1;
    private String aprovado1;
    private String nmConsultor1;
    private String parecer2;
    private String aprovado2;
    private String nmConsultor2;    
    private String parecerFinal;
    private String aprovadoFinal;
    private String nmConsultorFinal;
    private String nrProposta;
    private String anoProposta;
    private String justificativaCTC;
    private String etapaAvaliacao;
    private long idGrauAcademico;
    
    
	public String getCdPrograma() {
		return cdPrograma;
	}
	
	public void setCdPrograma(String cdPrograma) {
		this.cdPrograma = cdPrograma;
	}
	
	public String getNmPrograma() {
		return nmPrograma;
	}
	
	public void setNmPrograma(String nmPrograma) {
		this.nmPrograma = nmPrograma;
	}
	
	public String getSiglaIes() {
		return siglaIes;
	}
	
	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}
	
	public String getNmIes() {
		return nmIes;
	}
	
	public void setNmIes(String nmIes) {
		this.nmIes = nmIes;
	}
	
	public String getNmColegio() {
		
		return nmColegio;
	}
	public void setNmColegio(String nmColegio) {
		this.nmColegio = nmColegio;
	}
	
	public String getNmAreaAvaliacao() {
		return nmAreaAvaliacao;
	}
	
	public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
		this.nmAreaAvaliacao = nmAreaAvaliacao;
	}
	
	public String getModalidadePPG() {
		return modalidadePPG;
	}
	
	public void setModalidadePPG(String modalidadePPG) {
		this.modalidadePPG = modalidadePPG;
	}

	public String getSituacaoFicha() {
		return situacaoFicha;
	}
	
	public void setSituacaoFicha(String situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}
	
	public String getParecerComissao() {
		return parecerComissao;
	}
	
	public void setParecerComissao(String parecerComissao) {
		this.parecerComissao = parecerComissao;
	}
	
	public String getParecer1() {
		return parecer1;
	}
	
	public void setParecer1(String parecer1) {
		this.parecer1 = parecer1;
	}
	
	public String getAprovado1() {
		return aprovado1;
	}
	
	public void setAprovado1(String aprovado1) {
		this.aprovado1 = aprovado1;
	}
	
	public String getNmConsultor1() {
		return nmConsultor1;
	}
	
	public void setNmConsultor1(String nmConsultor1) {
		this.nmConsultor1 = nmConsultor1;
	}
	
	public String getParecer2() {
		return parecer2;
	}
	
	public void setParecer2(String parecer2) {
		this.parecer2 = parecer2;
	}
	
	public String getAprovado2() {
		return aprovado2;
	}
	
	public void setAprovado2(String aprovado2) {
		this.aprovado2 = aprovado2;
	}
	
	public String getNmConsultor2() {
		return nmConsultor2;
	}
	
	public void setNmConsultor2(String nmConsultor2) {
		this.nmConsultor2 = nmConsultor2;
	}
	
	public String getParecerFinal() {
		return parecerFinal;
	}
	
	public void setParecerFinal(String parecerFinal) {
		this.parecerFinal = parecerFinal;
	}
	
	public String getAprovadoFinal() {
		return aprovadoFinal;
	}
	
	public void setAprovadoFinal(String aprovadoFinal) {
		this.aprovadoFinal = aprovadoFinal;
	}
	
	public String getNmConsultorFinal() {
		return nmConsultorFinal;
	}
	
	public void setNmConsultorFinal(String nmConsultorFinal) {
		this.nmConsultorFinal = nmConsultorFinal;
	}
	
	public String getNrProposta() {
		return nrProposta;
	}
	
	public void setNrProposta(String nrProposta) {
		this.nrProposta = nrProposta;
	}
	
	public String getAnoProposta() {
		return anoProposta;
	}
	
	public void setAnoProposta(String anoProposta) {
		this.anoProposta = anoProposta;
	}

	public String getFormaAssociativa() {
		return formaAssociativa;
	}

	public void setFormaAssociativa(String formaAssociativa) {
		this.formaAssociativa = formaAssociativa;
	}

	public String getJustificativaCTC() {
		return justificativaCTC;
	}

	public void setJustificativaCTC(String justificativaCTC) {
		this.justificativaCTC = justificativaCTC;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((anoProposta == null) ? 0 : anoProposta.hashCode());
		result = prime * result + ((nrProposta == null) ? 0 : nrProposta.hashCode());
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
		RelatorioPareceresCTCDTO other = (RelatorioPareceresCTCDTO) obj;
		if (anoProposta == null) {
			if (other.anoProposta != null)
				return false;
		} else if (!anoProposta.equals(other.anoProposta))
			return false;
		if (nrProposta == null) {
			if (other.nrProposta != null)
				return false;
		} else if (!nrProposta.equals(other.nrProposta))
			return false;
		return true;
	}

	public String getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(String etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}
	

    
}
