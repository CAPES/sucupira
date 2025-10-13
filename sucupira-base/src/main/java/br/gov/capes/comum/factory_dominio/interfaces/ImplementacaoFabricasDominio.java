package br.gov.capes.comum.factory_dominio.interfaces;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ImplementacaoFabricasDominio {
	
	public static final String GESTAO = "br.gov.capes.sucupira.gestaoppg.factory.FabricaGestao";
	
	public static final String ONLINE = "br.gov.capes.sucupira.coletaonline.factory.FabricaOnline";
	
	public static final String COLETA = "br.gov.capes.sucupira.ppgcoleta.factory.FabricaColeta";
	
	public static final String AVALIACAO = "br.gov.capes.sucupira.avaliacao.factory.FabricaAvaliacao";
	
	public static final String PCN = "br.gov.capes.sucupira.pcn.factory.FabricaPcn";
	
	public static final String MINTER_DINTER = "br.gov.capes.sucupira.minter_dinter.factory.FabricaMinterDinter";
	
	public static final String QUALIS = "br.gov.capes.sucupira.qualis.factory.FabricaQualis";
	
}