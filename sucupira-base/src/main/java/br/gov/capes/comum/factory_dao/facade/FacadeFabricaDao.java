package br.gov.capes.comum.factory_dao.facade;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoAvaliacao;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoColeta;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoEleicao;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoGestao;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoMinterDinter;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoOnline;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoPcn;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoQualis;
import br.gov.capes.comum.factory_dao.interfaces.ImplementacaoFabricasDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FacadeFabricaDao {
	
	public static IFabricaDaoOnline getFabricaOnline(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.ONLINE);
	}
	
	public static IFabricaDaoGestao getFabricaGestao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.GESTAO);
	}
	
	public static IFabricaDaoColeta getFabricaColeta(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.COLETA);
	}
	
	public static IFabricaDaoAvaliacao getFabricaAvaliacao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.AVALIACAO);
	}
	
	public static IFabricaDaoPcn getFabricaPcn(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.PCN);
	}
	
	public static IFabricaDaoMinterDinter getFabricaMinterDinter(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.MINTER_DINTER);
	}
	
	public static IFabricaDaoQualis getFabricaQualis(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.QUALIS);
	}
	
	public static IFabricaDaoEleicao getFabricaEleicao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDao.ELEICAO);
	}
	
}