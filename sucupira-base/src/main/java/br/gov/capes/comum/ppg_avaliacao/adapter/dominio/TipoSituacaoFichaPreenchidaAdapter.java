package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioDB;

public interface TipoSituacaoFichaPreenchidaAdapter extends IAdapterDominioDB{

	/** Constante que indica a ficha ainda não foi preenchida */
	public static final long NAO_PREENCHIDA = 1;
	public static final String NAO_PREENCHIDA_DESC = "NÃO PREENCHIDA";
	
	/** Constante que indica a ficha está em uso por outro consultor */
	public static final long EM_USO = 2;
	public static final String EM_USO_DESC = "EM USO";
	
	/** Constante que indica a ficha pode ser preenchida */
	public static final long DISPONIVEL_CONSISTENTE = 3;
	public static final String DISPONIVEL_CONSISTENTE_DESC = "DISPONÍVEL - CONSISTENTE";
	
	/** Constante que indica a ficha pode ser preenchida */
	public static final long DISPONIVEL_INCONSISTENTE = 4;
	public static final String DISPONIVEL_INCONSISTENTE_DESC = "DISPONÍVEL - INCONSISTENTE";

	/** Indica que a ficha foi chancelada pela avaliação */
	public final static long CHANCELADA_AVALIACAO = 6;
	public final static String CHANCELADA_AVALIACAO_DESC = "CHANCELADA AVALIAÇÃO";
	
	/** Indica que a ficha foi homologada pelo CTC */
	public final static long HOMOLOGADA_CTC = 7;
	public final static String HOMOLOGADA_CTC_DESC = "HOMOLOGADA CTC";
	
	/** Indica que a ficha foi solicitada para reconsideração */
	public final static long SOLICITADO_RECONSIDERACAO = 8;
	public final static String SOLICITADO_RECONSIDERACAO_DESC = "SOLICITADO RECONSIDERAÇÃO";

	/** Indica que a ficha foi homologada para reconsideração */
	public final static long CHANCELADA_RECONSIDERACAO = 10;
	public final static String CHANCELADA_RECONSIDERACAO_DESC = "CHANCELADA RECONSIDERAÇÃO";
	
}
