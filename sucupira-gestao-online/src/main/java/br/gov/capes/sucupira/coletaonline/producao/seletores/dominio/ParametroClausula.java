package br.gov.capes.sucupira.coletaonline.producao.seletores.dominio;

public class ParametroClausula {

	private int posicao;
	
	private Object valor;

	private ClausulaSeletor clausula;
	
	public ParametroClausula() {
	}

	public ParametroClausula(int posicao, ClausulaSeletor clausula, Object valor) {
		this();
		this.posicao = posicao;
		this.clausula = clausula;
		this.valor = valor;
	}

	public int getPosicao() {
		return posicao;
	}

	public void setPosicao(int posicao) {
		this.posicao = posicao;
	}

	public Object getValor() {
		return valor;
	}

	public void setValor(Object valor) {
		this.valor = valor;
	}

	public ClausulaSeletor getClausula() {
		return clausula;
	}

	public void setClausula(ClausulaSeletor clausula) {
		this.clausula = clausula;
	}
	
}
