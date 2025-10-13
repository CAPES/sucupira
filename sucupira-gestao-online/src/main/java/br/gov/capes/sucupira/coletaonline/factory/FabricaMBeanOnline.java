package br.gov.capes.sucupira.coletaonline.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_mbean.interfaces.IFabricaOnlineMBean;
import br.gov.capes.comum.ppg_online.adapter.mbean.IEnquenteColetaMBean;
import br.gov.capes.sucupira.coletaonline.jsf.EnqueteColetaMBean;

public class FabricaMBeanOnline implements IFabricaOnlineMBean{

	@Override
	public IEnquenteColetaMBean getEnquenteColetaMBean() {
		return BeanUtil.getBean(EnqueteColetaMBean.class);
	}

}