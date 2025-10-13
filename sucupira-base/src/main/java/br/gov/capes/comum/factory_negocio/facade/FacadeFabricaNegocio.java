package br.gov.capes.comum.factory_negocio.facade;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioAvaliacao;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioColeta;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioGestao;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioMinterDinter;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioOnline;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioPcn;
import br.gov.capes.comum.factory_negocio.interfaces.IFabricaNegocioQualis;
import br.gov.capes.comum.factory_negocio.interfaces.ImplementacaoFabricasNegocio;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FacadeFabricaNegocio {
	
	public static IFabricaNegocioOnline getFabricaOnline(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.ONLINE);
	}
	
	public static IFabricaNegocioGestao getFabricaGestao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.GESTAO);
	}
	
	public static IFabricaNegocioColeta getFabricaColeta(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.COLETA);
	}
	
	public static IFabricaNegocioAvaliacao getFabricaAvaliacao(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.AVALIACAO);
	}
	
	public static IFabricaNegocioPcn getFabricaPcn(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.PCN);
	}
	
	public static IFabricaNegocioMinterDinter getFabricaMinterDinter(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.MINTER_DINTER);
	}
	
	public static IFabricaNegocioQualis getFabricaQualis(){
		return ReflectionUtil.newInstance(ImplementacaoFabricasNegocio.QUALIS);
	}
	
}