package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa o quantitativo da produção
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoProducao {

	/** Representa uma lista de produção bibliográfica */
	private List<Producao> listaProducaoBibliografica;
	
	/** Representa uma lista de produções artísticas */
	private List<Producao> listaProducaoArtistica;
	
	/** Representa uma lista de produções técnicas */
	private List<Producao> listaProducaoTecnica;
	
	/**
	 * Construtor
	 */
	public QuantitativoProducao(){
		this.listaProducaoBibliografica = new ArrayList<Producao>();
		this.listaProducaoArtistica = new ArrayList<Producao>();
		this.listaProducaoTecnica = new ArrayList<Producao>();
	}

	public List<Producao> getListaProducaoBibliografica() {
		return listaProducaoBibliografica;
	}

	public void setListaProducaoBibliografica(
			List<Producao> listaProducaoBibliografica) {
		this.listaProducaoBibliografica = listaProducaoBibliografica;
	}

	public List<Producao> getListaProducaoArtistica() {
		return listaProducaoArtistica;
	}

	public void setListaProducaoArtistica(
			List<Producao> listaProducaoArtistica) {
		this.listaProducaoArtistica = listaProducaoArtistica;
	}

	public List<Producao> getListaProducaoTecnica() {
		return listaProducaoTecnica;
	}

	public void setListaProducaoTecnica(List<Producao> listaProducaoTecnica) {
		this.listaProducaoTecnica = listaProducaoTecnica;
	}
}
