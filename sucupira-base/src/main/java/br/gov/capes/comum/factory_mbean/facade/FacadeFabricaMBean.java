package br.gov.capes.comum.factory_mbean.facade;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.comum.factory_mbean.interfaces.IFabricaMinterDinterMBean;
import br.gov.capes.comum.factory_mbean.interfaces.IFabricaOnlineMBean;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FacadeFabricaMBean {
	
	public static IFabricaOnlineMBean getFabricaOnline(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasMBean.ONLINE);
	}
	
	public static IFabricaMinterDinterMBean getFabricaMinterDinter(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasMBean.MINTER_DINTER);
	}
}