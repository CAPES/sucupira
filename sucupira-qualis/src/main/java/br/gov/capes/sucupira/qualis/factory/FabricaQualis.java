package br.gov.capes.sucupira.qualis.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaQualis implements IFabricaDominioQualis{

	@Override
	public VeiculoPublicacao newVeiculoPublicacao() {
		return new VeiculoPublicacao();
	}

	@Override
	public IdentificadorVeiculo newIdentificadorVeiculo() {
		return new IdentificadorVeiculo();
	}

	@Override
	public TipoIdentificadorVeiculoPublicacao newTipoIdentificadorVeiculoPublicacao() {
		return new TipoIdentificadorVeiculoPublicacao();
	}
	
	@Override
	public Estrato newEstrato() {
		return new Estrato();
	}
	
	@Override
	public ClassificacaoVeiculo newClassificacaoVeiculo() {
		return new ClassificacaoVeiculo();
	}
	
}