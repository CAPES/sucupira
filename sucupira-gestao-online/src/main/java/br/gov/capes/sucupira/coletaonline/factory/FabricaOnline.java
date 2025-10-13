package br.gov.capes.sucupira.coletaonline.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioOnline;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaOnline implements IFabricaDominioOnline{

	@Override
	public TipoProducao newTipoProducao() {
		return new TipoProducao();
	}
	
	@Override
	public TipoProducao newTipoProducao(long id) {
		return new TipoProducao(id);
	}
	
	@Override
	public SubtipoProducao newSubtipoProducao() {
		return new SubtipoProducao();
	}
	
	@Override
	public SubtipoProducao newSubtipoProducao(long id) {
		return new SubtipoProducao(id);
	}
	
}