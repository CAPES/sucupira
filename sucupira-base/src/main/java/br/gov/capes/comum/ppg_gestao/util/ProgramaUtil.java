package br.gov.capes.comum.ppg_gestao.util;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;

public class ProgramaUtil extends SucupiraUtil {

	public static boolean isProgramaEmAssociacao(ProgramaAdapter ppg){
		if (ValidatorUtil.isNotEmpty(ppg))
			return BeanUtil.getBean(IProgramaDao.class).isProgramaEmAssociacao(ppg.getId());
		
		return false;
	}
	
}

