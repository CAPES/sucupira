package br.gov.capes.sucupira.ppgcoleta.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioColeta;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaColeta implements IFabricaDominioColeta{
	
	@Override
	public FilaProcessamento newFilaProcessamento() {
		return new FilaProcessamento();
	}
	
	@Override
	public FilaProcessamento newFilaProcessamento(long id) {
		return new FilaProcessamento(id);
	}
	
}