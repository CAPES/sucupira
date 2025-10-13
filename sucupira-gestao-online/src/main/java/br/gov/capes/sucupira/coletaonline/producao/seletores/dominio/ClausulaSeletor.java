package br.gov.capes.sucupira.coletaonline.producao.seletores.dominio;

public class ClausulaSeletor {

	private String atributo;

	private ETipoClausula tipo;
	
	private EOperadorComparacao comparador;
	
	private boolean filtro;
	
	private Object param;
	
	public ClausulaSeletor() {
		
	}
	
	public ClausulaSeletor(String atributo) {
		this.atributo = atributo;
	}

	public String getAtributo() {
		return atributo;
	}

	public void setAtributo(String atributo) {
		this.atributo = atributo;
	}

	public ETipoClausula getTipo() {
		return tipo;
	}

	public void setTipo(ETipoClausula tipo) {
		this.tipo = tipo;
	}

	public EOperadorComparacao getComparador() {
		return comparador;
	}

	public void setComparador(EOperadorComparacao comparador) {
		this.comparador = comparador;
	}

	public boolean isFiltro() {
		return filtro;
	}

	public void setFiltro(boolean filtro) {
		this.filtro = filtro;
	}

	public Object getParam() {
		return param;
	}

	public void setParam(Object param) {
		this.param = param;
	}

}
