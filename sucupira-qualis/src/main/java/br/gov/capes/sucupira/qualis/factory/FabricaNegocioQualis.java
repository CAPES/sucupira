package br.gov.capes.sucupira.qualis.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioQualis;
import br.gov.capes.comum.ppg_qualis.adapter.negocio.IProcessadorVeiculo;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorCadastroVeiculo;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaNegocioQualis implements IFabricaNegocioQualis{
	
	public IProcessadorVeiculo getProcessadorVeiculo(){
		return BeanUtil.getBean(ProcessadorCadastroVeiculo.class);
	}
	
}