package br.gov.capes.sucupira.coletaonline.producao.seletores.dominio;

public class ProjecaoSeletor {

	private String atributo;
	
	private String alias;
	
	private boolean idSeletor;
	
	private boolean vlSeletor;
	
	public ProjecaoSeletor() {
	}

	public ProjecaoSeletor(String atributo) {
		this.atributo = atributo;
	}

	public String getAtributo() {
		return atributo;
	}

	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public boolean isIdSeletor() {
		return idSeletor;
	}

	public void setIdSeletor(boolean idSeletor) {
		this.idSeletor = idSeletor;
	}

	public boolean isVlSeletor() {
		return vlSeletor;
	}

	public void setVlSeletor(boolean vlSeletor) {
		this.vlSeletor = vlSeletor;
	}
	
}
