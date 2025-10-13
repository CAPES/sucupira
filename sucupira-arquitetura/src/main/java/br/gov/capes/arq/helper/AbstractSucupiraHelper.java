package br.gov.capes.arq.helper;

import java.io.Serializable;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.BeanUtil;

public abstract class AbstractSucupiraHelper implements Serializable{

	@Inject
	@Named
	protected GenericDao genericDao;
	
	/**
	 * Responsável por recuperar um DAO
	 * 
	 * @param type
	 * @return
	 */
	protected static <T> T getDao(Class<T> type){
		return BeanUtil.getBean(type);
	}
	
}
