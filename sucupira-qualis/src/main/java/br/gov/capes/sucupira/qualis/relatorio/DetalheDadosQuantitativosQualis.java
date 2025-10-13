package br.gov.capes.sucupira.qualis.relatorio;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DetalheDadosQuantitativosQualis {
	
	private VeiculoPublicacao veiculo;;
	
	private EventoClassificacao evento;
	
	private AreaAvaliacao area;
	
	private Producao producao;
	
	private int anoProducao;
	
	private String estrato;
	
	public DetalheDadosQuantitativosQualis(){
		veiculo = new VeiculoPublicacao();
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		producao = new Producao();
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public int getAnoProducao() {
		return anoProducao;
	}

	public void setAnoProducao(int anoProducao) {
		this.anoProducao = anoProducao;
	}

	public String getEstrato() {
		return estrato;
	}

	public void setEstrato(String estrato) {
		this.estrato = estrato;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DetalheDadosQuantitativosQualis){
			if(ValidatorUtil.isNotEmpty(this.getEvento()) && ValidatorUtil.isNotEmpty(this.getArea()))
				return ((DetalheDadosQuantitativosQualis)obj).getEvento().equals(this.getEvento()) 
					&& ((DetalheDadosQuantitativosQualis)obj).getArea().equals(this.getArea());
		}
		return false;
	}
	
}