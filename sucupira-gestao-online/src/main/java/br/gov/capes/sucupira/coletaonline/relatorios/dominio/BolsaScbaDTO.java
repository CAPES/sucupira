package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;

import javax.xml.datatype.XMLGregorianCalendar;

import br.gov.capes.arq.util.ValidatorUtil;

public class BolsaScbaDTO {

	private String idBolsa;
	private Long idDiscente;
	private String nomeBolsa;
	private String siglaBolsa;
	private String siglaIes;
	private String modalidadeBolsa;
	private String situacaoBolsa;
	private XMLGregorianCalendar dataSituacao;
	private XMLGregorianCalendar inicioBolsa;
	private XMLGregorianCalendar fimBolsa;
	private List<PagamentoScbaDTO> listaPagamentos;

    private Long   idAgenciaFomento;
    private String nomeAgenciaFomento;
    private String tipoDocumentoAgenciaFomento;
    private String documentoAgenciaFomento;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idBolsa == null) ? 0 : idBolsa.hashCode());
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
		BolsaScbaDTO other = (BolsaScbaDTO) obj;
		if (idBolsa == null) {
			if (other.idBolsa != null)
				return false;
		} else if (!idBolsa.equals(other.idBolsa))
			return false;
		return true;
	}

	public String getIdBolsa() {
		return idBolsa;
	}

	public void setIdBolsa(String idBolsa) {
		this.idBolsa = idBolsa;
	}

	public String getNomeBolsa() {
		return nomeBolsa;
	}

	public void setNomeBolsa(String nomeBolsa) {
		this.nomeBolsa = nomeBolsa;
	}

	public String getSiglaBolsa() {
		return siglaBolsa;
	}

	public void setSiglaBolsa(String siglaBolsa) {
		this.siglaBolsa = siglaBolsa;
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

	public List<PagamentoScbaDTO> getListaPagamentos() {
		return listaPagamentos;
	}

	public void setListaPagamentos(List<PagamentoScbaDTO> listaPagamentos) {
		this.listaPagamentos = listaPagamentos;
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

    public String getNomeSiglaBolsa() {
		if (ValidatorUtil.isNotEmpty(nomeBolsa) && ValidatorUtil.isNotEmpty(siglaBolsa))
			return nomeBolsa + " (" + siglaBolsa + ")";
		else if (ValidatorUtil.isNotEmpty(nomeBolsa) && ValidatorUtil.isEmpty(siglaBolsa))
			return nomeBolsa;
		else if (ValidatorUtil.isEmpty(nomeBolsa) && ValidatorUtil.isNotEmpty(siglaBolsa))
			return siglaBolsa;
		else
			return "-";
	}

	public Long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}
}
