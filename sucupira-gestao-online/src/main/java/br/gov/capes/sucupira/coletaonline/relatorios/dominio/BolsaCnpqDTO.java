package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;

public class BolsaCnpqDTO {

	private String modalidadeBolsa;
	private String inicioBolsa;
	private String fimBolsa;
	private List<PagamentoCnpqDTO> listaPagamentos;
	
	public static String NOME_CNPQ = "CONS NAC DE DESENVOLVIMENTO CIENTIFICO E TECNOLOGICO";


	public String getNomeCnpq(){
		
		return NOME_CNPQ;
	}
	
	public String getModalidadeBolsa() {
		return modalidadeBolsa;
	}
	public void setModalidadeBolsa(String modalidadeBolsa) {
		this.modalidadeBolsa = modalidadeBolsa;
	}
	public String getInicioBolsa() {
		return inicioBolsa;
	}
	public void setInicioBolsa(String inicioBolsa) {
		this.inicioBolsa = inicioBolsa;
	}
	public String getFimBolsa() {
		return fimBolsa;
	}
	public void setFimBolsa(String fimBolsa) {
		this.fimBolsa = fimBolsa;
	}
	public List<PagamentoCnpqDTO> getListaPagamentos() {
		return listaPagamentos;
	}
	public void setListaPagamentos(List<PagamentoCnpqDTO> listaPagamentos) {
		this.listaPagamentos = listaPagamentos;
	}
}