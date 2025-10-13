package br.gov.capes.sucupira.minter_dinter.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_mbean.interfaces.IFabricaMinterDinterMBean;
import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.IRelatorioSolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.ISolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.sucupira.minter_dinter.solicitacao.jsf.RelatorioSolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.sucupira.minter_dinter.solicitacao.jsf.SolicitacaoProgramaMinterDinterMBean;

public class FabricaMBeanMinterDinter implements IFabricaMinterDinterMBean {

	@SuppressWarnings("rawtypes")
	@Override
	public ISolicitacaoProgramaMinterDinterMBean getSolicitacaoProgramaMinterDinterMBean() {
		return BeanUtil.getBean(SolicitacaoProgramaMinterDinterMBean.class);
	}

	@Override
	public IRelatorioSolicitacaoProgramaMinterDinterMBean getRelatorioSolicitacaoProgramaMinterDinterMBean() {
		return BeanUtil.getBean(RelatorioSolicitacaoProgramaMinterDinterMBean.class);
	}

}
