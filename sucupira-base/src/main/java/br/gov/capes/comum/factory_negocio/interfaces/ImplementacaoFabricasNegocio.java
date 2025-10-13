package br.gov.capes.comum.factory_negocio.interfaces;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ImplementacaoFabricasNegocio {
	
	public static final String GESTAO = "br.gov.capes.sucupira.gestaoppg.factory.FabricaNegocioGestao";
	
	public static final String ONLINE = "br.gov.capes.sucupira.coletaonline.factory.FabricaNegocioOnline";
	
	public static final String COLETA = "br.gov.capes.sucupira.ppgcoleta.factory.FabricaNegocioColeta";
	
	public static final String AVALIACAO = "br.gov.capes.sucupira.avaliacao.factory.FabricaNegocioAvaliacao";
	
	public static final String PCN = "br.gov.capes.sucupira.pcn.factory.FabricaNegocioPcn";
	
	public static final String MINTER_DINTER = "br.gov.capes.sucupira.minter_dinter.factory.FabricaNegocioMinterDinter";
	
	public static final String QUALIS = "br.gov.capes.sucupira.qualis.factory.FabricaNegocioQualis";
	
}