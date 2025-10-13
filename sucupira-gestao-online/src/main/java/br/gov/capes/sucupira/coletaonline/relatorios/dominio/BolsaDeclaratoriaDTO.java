package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import javax.xml.datatype.XMLGregorianCalendar;

public class BolsaDeclaratoriaDTO {
	
	private long idBolsa;
	private Long idDiscente;
	private String siglaIes;
	private String modalidadeBolsa;
	private String situacaoBolsa;
	private XMLGregorianCalendar dataSituacao;
	private XMLGregorianCalendar inicioBolsa;
	private XMLGregorianCalendar fimBolsa;

    private Long   idAgenciaFomento;
    private String nomeAgenciaFomento;
    private String tipoDocumentoAgenciaFomento;
    private String documentoAgenciaFomento;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (idBolsa ^ (idBolsa >>> 32));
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
		BolsaDeclaratoriaDTO other = (BolsaDeclaratoriaDTO) obj;
		if (idBolsa != other.idBolsa)
			return false;
		return true;
	}

	public long getIdBolsa() {
		return idBolsa;
	}

	public void setIdBolsa(long idBolsa) {
		this.idBolsa = idBolsa;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getModalidadeBolsa() {
		return modalidadeBolsa;
	}

	public void setModalidadeBolsa(String modalidadeBolsa) {
		this.modalidadeBolsa = modalidadeBolsa;
	}

	public String getSituacaoBolsa() {
		return situacaoBolsa;
	}

	public void setSituacaoBolsa(String situacaoBolsa) {
		this.situacaoBolsa = situacaoBolsa;
	}

	public XMLGregorianCalendar getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(XMLGregorianCalendar dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public XMLGregorianCalendar getInicioBolsa() {
		return inicioBolsa;
	}

	public void setInicioBolsa(XMLGregorianCalendar inicioBolsa) {
		this.inicioBolsa = inicioBolsa;
	}

	public XMLGregorianCalendar getFimBolsa() {
		return fimBolsa;
	}

	public void setFimBolsa(XMLGregorianCalendar fimBolsa) {
		this.fimBolsa = fimBolsa;
	}

    public Long getIdAgenciaFomento() {
        return idAgenciaFomento;
    }

    public void setIdAgenciaFomento(Long idAgenciaFomento) {
        this.idAgenciaFomento = idAgenciaFomento;
    }

    public String getNomeAgenciaFomento() {
        return nomeAgenciaFomento;
    }

    public void setNomeAgenciaFomento(String nomeAgenciaFomento) {
        this.nomeAgenciaFomento = nomeAgenciaFomento;
    }

    public String getTipoDocumentoAgenciaFomento() {
        return tipoDocumentoAgenciaFomento;
    }

    public void setTipoDocumentoAgenciaFomento(String tipoDocumentoAgenciaFomento) {
        this.tipoDocumentoAgenciaFomento = tipoDocumentoAgenciaFomento;
    }

    public String getDocumentoAgenciaFomento() {
        return documentoAgenciaFomento;
    }

    public void setDocumentoAgenciaFomento(String documentoAgenciaFomento) {
        this.documentoAgenciaFomento = documentoAgenciaFomento;
    }

	public Long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}
}