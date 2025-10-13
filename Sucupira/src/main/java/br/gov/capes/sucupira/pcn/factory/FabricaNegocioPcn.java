package br.gov.capes.sucupira.pcn.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioPcn;
import br.gov.capes.comum.ppg_pcn.adapter.negocio.IProcessadorConcluirProposta;
import br.gov.capes.sucupira.pcn.negocio.concluirProposta.ProcessadorConcluirProposta;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaNegocioPcn implements IFabricaNegocioPcn{
	
	public IProcessadorConcluirProposta getProcessadorConcluirProposta(){
		return BeanUtil.getBean(ProcessadorConcluirProposta.class);
	}
	
}