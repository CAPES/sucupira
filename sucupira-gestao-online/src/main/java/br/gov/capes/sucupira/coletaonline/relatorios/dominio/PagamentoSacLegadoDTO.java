package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import javax.xml.datatype.XMLGregorianCalendar;

public class PagamentoSacLegadoDTO {
	
	private String moeda;
	private float valor;
	private String statusPagamento;
	private XMLGregorianCalendar dataReferencia;
	private String tipoPagamento;
	private String tipoLancamento;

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