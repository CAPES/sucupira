package br.gov.capes.sucupira.qualis.relatorio;

import java.util.List;
import java.util.Map;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class DadosRelatorioBaseVeiculo {
	
	private AreaAvaliacao area;
	
	private EventoClassificacao evento;
	
	private SubtipoProducao subtipoProducao;
	
	private List<ComissaoClientelaQualis> comissao;
	
	private List<VeiculoPublicacao> veiculos;
	
	private Map<VeiculoPublicacao, List<BaseIndexadora>> veiculosBase;
	
	private Map<Long, List<VeiculoPublicacao>> mapaAreaVeiculos;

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

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}

	public Map<VeiculoPublicacao, List<BaseIndexadora>> getVeiculosBase() {
		return veiculosBase;
	}

	public void setVeiculosBase(
			Map<VeiculoPublicacao, List<BaseIndexadora>> veiculosBase) {
		this.veiculosBase = veiculosBase;
	}

	public Map<Long, List<VeiculoPublicacao>> getMapaAreaVeiculos() {
		return mapaAreaVeiculos;
	}

	public void setMapaAreaVeiculos(
			Map<Long, List<VeiculoPublicacao>> mapaAreaVeiculos) {
		this.mapaAreaVeiculos = mapaAreaVeiculos;
	}

}
