package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import javax.xml.datatype.XMLGregorianCalendar;

public class PagamentoSgbDTO {
	
	private long idBolsa;
	private float valor;
	private String statusPagamento;
	private XMLGregorianCalendar dataPagamento;
	private String dataReferencia;
	
	public long getIdBolsa() {
		return idBolsa;
	}
	
	public void setIdBolsa(long idBolsa) {
		this.idBolsa = idBolsa;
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
	
}