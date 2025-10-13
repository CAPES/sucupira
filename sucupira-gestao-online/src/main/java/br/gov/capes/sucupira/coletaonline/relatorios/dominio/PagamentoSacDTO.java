package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import javax.xml.datatype.XMLGregorianCalendar;

public class PagamentoSacDTO {
	
	private long idPagamento;
	private long idBolsa;
	private String moeda;
	private float valor;
	private String statusPagamento;
	private XMLGregorianCalendar dataPagamento;
	private XMLGregorianCalendar dataReferencia;
	private String tipoPagamento;
	private String tipoLancamento;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (idPagamento ^ (idPagamento >>> 32));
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
		PagamentoSacDTO other = (PagamentoSacDTO) obj;
		if (idPagamento != other.idPagamento)
			return false;
		return true;
	}

	public long getIdPagamento() {
		return idPagamento;
	}

	public void setIdPagamento(long idPagamento) {
		this.idPagamento = idPagamento;
	}

	public long getIdBolsa() {
		return idBolsa;
	}

	public void setIdBolsa(long idBolsa) {
		this.idBolsa = idBolsa;
	}

	public String getMoeda() {
		return moeda;
	}

	public void setMoeda(String moeda) {
		this.moeda = moeda;
	}

	public float getValor() {
		return valor;
	}

	public void setValor(float valor) {
		this.valor = valor;
	}

	public String getStatusPagamento() {
		return statusPagamento;
	}

	public void setStatusPagamento(String statusPagamento) {
		this.statusPagamento = statusPagamento;
	}

	public XMLGregorianCalendar getDataPagamento() {
		return dataPagamento;
	}

	public void setDataPagamento(XMLGregorianCalendar dataPagamento) {
		this.dataPagamento = dataPagamento;
	}

	public XMLGregorianCalendar getDataReferencia() {
		return dataReferencia;
	}

	public void setDataReferencia(XMLGregorianCalendar dataReferencia) {
		this.dataReferencia = dataReferencia;
	}

	public String getTipoPagamento() {
		return tipoPagamento;
	}

	public void setTipoPagamento(String tipoPagamento) {
		this.tipoPagamento = tipoPagamento;
	}

	public String getTipoLancamento() {
		return tipoLancamento;
	}

	public void setTipoLancamento(String tipoLancamento) {
		this.tipoLancamento = tipoLancamento;
	}

}