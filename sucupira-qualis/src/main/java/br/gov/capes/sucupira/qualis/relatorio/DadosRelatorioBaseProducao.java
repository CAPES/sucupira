package br.gov.capes.sucupira.qualis.relatorio;

import java.util.List;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;

/**
 * 
 *
 * @author Igor Linnik
 *
 */
public class DadosRelatorioBaseProducao {
	
	private AreaAvaliacao area;
	
	private EventoClassificacao evento;
	
	private SubtipoProducao subtipoProducao;
	
	private List<ComissaoClientelaQualis> comissao;
	
	private List<AddProducao> producoes;
	

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public List<ComissaoClientelaQualis> getComissao() {
		return comissao;
	}

	public void setComissao(List<ComissaoClientelaQualis> comissao) {
		this.comissao = comissao;
	}

	

	public List<AddProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AddProducao> producoes) {
		this.producoes = producoes;
	}	

}
