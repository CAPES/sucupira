package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import javax.xml.datatype.XMLGregorianCalendar;

public class PagamentoScbaDTO {
	
	private String idBolsa;
	private String moeda;
	private float valor;
	private String statusPagamento;
	private XMLGregorianCalendar dataPagamento;
	private String dataReferencia;
	private String tipoPagamento;
	private String tipoLancamento;
	
	public String getIdBolsa() {
		return idBolsa;
	}

	public void setIdBolsa(String idBolsa) {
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
	
	public String getDataReferencia() {
		return dataReferencia;
	}
	
	public void setDataReferencia(String dataReferencia) {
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