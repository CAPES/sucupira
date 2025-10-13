package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

public class PagamentoCnpqDTO {
	
	private long idPagamento;
	private String statusPagamento;
	private String dataReferencia;
	
	public long getIdPagamento() {
		return idPagamento;
	}
	public void setIdPagamento(long idPagamento) {
		this.idPagamento = idPagamento;
	}
	public String getStatusPagamento() {
		return statusPagamento;
	}
	public void setStatusPagamento(String statusPagamento) {
		this.statusPagamento = statusPagamento;
	}
	public String getDataReferencia() {
		return dataReferencia;
	}
	public void setDataReferencia(String dataReferencia) {
		this.dataReferencia = dataReferencia;
	}
}