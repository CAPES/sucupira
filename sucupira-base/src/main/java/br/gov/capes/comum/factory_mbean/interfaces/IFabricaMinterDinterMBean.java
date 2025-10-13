package br.gov.capes.comum.factory_mbean.interfaces;

import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.IRelatorioSolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.ISolicitacaoProgramaMinterDinterMBean;

public interface IFabricaMinterDinterMBean {

	@SuppressWarnings("rawtypes")
	public ISolicitacaoProgramaMinterDinterMBean getSolicitacaoProgramaMinterDinterMBean();
	
	public IRelatorioSolicitacaoProgramaMinterDinterMBean getRelatorioSolicitacaoProgramaMinterDinterMBean();
	
}
