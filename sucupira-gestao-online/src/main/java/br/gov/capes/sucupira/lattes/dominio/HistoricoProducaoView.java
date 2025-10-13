package br.gov.capes.sucupira.lattes.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class HistoricoProducaoView {
	
	private List<String> nomes;
	
	private List<String> abreviaturas;
	
	private List<AssociacaoProducao> associacoes;
	
	private List<AssociacaoPessoa> associacoesPessoa;
	
	private Map<String, List<HistoricoAssociacaoPessoa>> mapaAssociacoesAutores;
	
	public void inicializa(){
		nomes = new ArrayList<String>();
		abreviaturas = new ArrayList<String>();
		associacoes = new ArrayList<AssociacaoProducao>();
		associacoesPessoa = new ArrayList<AssociacaoPessoa>();
		mapaAssociacoesAutores = new HashMap<String, List<HistoricoAssociacaoPessoa>>();
	}

	public List<String> getNomes() {
		return nomes;
	}

	public void setNomes(List<String> nomes) {
		this.nomes = nomes;
	}

	public List<String> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<String> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public List<AssociacaoProducao> getAssociacoes() {
		return associacoes;
	}

	public void setAssociacoes(List<AssociacaoProducao> associacoes) {
		this.associacoes = associacoes;
	}

	public List<AssociacaoPessoa> getAssociacoesPessoa() {
		return associacoesPessoa;
	}

	public void setAssociacoesPessoa(List<AssociacaoPessoa> associacoesPessoa) {
		this.associacoesPessoa = associacoesPessoa;
	}

	public Map<String, List<HistoricoAssociacaoPessoa>> getMapaAssociacoesAutores() {
		return mapaAssociacoesAutores;
	}

	public void setMapaAssociacoesAutores(Map<String, List<HistoricoAssociacaoPessoa>> mapaAssociacoesAutores) {
		this.mapaAssociacoesAutores = mapaAssociacoesAutores;
	}
	
}