package br.gov.capes.comum.factory_dominio.facade;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioAvaliacao;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioColeta;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioGestao;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioMinterDinter;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioOnline;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioPcn;
import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioQualis;
import br.gov.capes.comum.factory_dominio.interfaces.ImplementacaoFabricasDominio;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FacadeFabricaDominio {
	
	public static IFabricaDominioOnline getFabricaOnline(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.ONLINE);
	}
	
	public static IFabricaDominioGestao getFabricaGestao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.GESTAO);
	}
	
	public static IFabricaDominioColeta getFabricaColeta(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.COLETA);
	}
	
	public static IFabricaDominioAvaliacao getFabricaAvaliacao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.AVALIACAO);
	}
	
	public static IFabricaDominioPcn getFabricaPcn(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.PCN);
	}
	
	public static IFabricaDominioMinterDinter getFabricaMinterDinter(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.MINTER_DINTER);
	}
	
	public static IFabricaDominioQualis getFabricaQualis(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasDominio.QUALIS);
	}
	
}