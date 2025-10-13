package br.gov.capes.comum.factory_dao.interfaces;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ImplementacaoFabricasDao {
	
	public static final String GESTAO = "br.gov.capes.sucupira.gestaoppg.factory.FabricaDaoGestao";
	
	public static final String ONLINE = "br.gov.capes.sucupira.coletaonline.factory.FabricaDaoOnline";
	
	public static final String COLETA = "br.gov.capes.sucupira.ppgcoleta.factory.FabricaDaoColeta";
	
	public static final String AVALIACAO = "br.gov.capes.sucupira.avaliacao.factory.FabricaDaoAvaliacao";
	
	public static final String PCN = "br.gov.capes.sucupira.pcn.factory.FabricaDaoPcn";
	
	public static final String MINTER_DINTER = "br.gov.capes.sucupira.minter_dinter.factory.FabricaDaoMinterDinter";
	
	public static final String QUALIS = "br.gov.capes.sucupira.qualis.factory.FabricaDaoQualis";
	
	public static final String ELEICAO = "br.gov.capes.sucupira.eleicao.factory.FabricaDaoEleicao";
	
}