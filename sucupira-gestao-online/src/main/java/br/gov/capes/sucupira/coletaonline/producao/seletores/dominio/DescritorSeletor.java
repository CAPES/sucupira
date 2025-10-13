package br.gov.capes.sucupira.coletaonline.producao.seletores.dominio;

import java.util.ArrayList;
import java.util.List;

public class DescritorSeletor {

	private List<ProjecaoSeletor> projecao;
	
	private String expressao;
	
	private String classe;
	
	private List<ClausulaSeletor> clausulas;
	
	public DescritorSeletor() {
		this.projecao = new ArrayList<>();
		this.clausulas = new ArrayList<>();
	}

	public DescritorSeletor(String classe) {
		this();
		this.classe = classe;
	}

	public List<ProjecaoSeletor> getProjecao() {
		return projecao;
	}

	public void setProjecao(List<ProjecaoSeletor> projecao) {
		this.projecao = projecao;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public List<ClausulaSeletor> getClausulas() {
		return clausulas;
	}

	public void setClausulas(List<ClausulaSeletor> clausulas) {
		this.clausulas = clausulas;
	}

	public String getExpressao() {
		return expressao;
	}

	public void setExpressao(String expressao) {
		this.expressao = expressao;
	}
	
}
