package br.gov.capes.sucupira.gestaoppg.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioGestao;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorCalendarioVigente;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaNegocioGestao implements IFabricaNegocioGestao{
	
	public IProcessadorCalendarioVigente getProcessadorCalendarioVigente(){
		return BeanUtil.getBean(IProcessadorCalendarioVigente.class);
	}
	
}