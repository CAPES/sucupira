package br.gov.capes.sucupira.avaliacao.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;

/**
 * Helper destinado a auxiliar as operações com clientela que utilizam dados oriundos do SAE.
 * 
 * Contém dados referentes a APCN, Minter/Dinter, Diligência, Avaliação de Programa e Qualis.
 * 
 * @author taeko
 *
 */

public class AgendaClientelaHelper {

	public static final Map<TipoEtapa,List<ModalidadeSAE>> SUCUPIRA_SAE_TIPOCOMISSAO_APCN;
	
	public static final Map<TipoEtapa,List<ModalidadeSAE>> SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC;
	
	public static final Map<TipoEtapa,List<ModalidadeSAE>> SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER;
	
	public static final Map<TipoEtapa,List<ModalidadeSAE>> SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA;
	
	static {
		TipoEtapa avaliacao = new TipoEtapa(TipoEtapa.AVALIACAO);
		TipoEtapa triagem = new TipoEtapa(TipoEtapa.TRIAGEM);
		TipoEtapa homologacao = new TipoEtapa(TipoEtapa.HOMOLOGACAO_CTC);
		TipoEtapa reconsideracao = new TipoEtapa(TipoEtapa.RECONSIDERACAO);
		TipoEtapa homologacaoReconsideracao = new TipoEtapa(TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
		
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN = new HashMap<TipoEtapa, List<ModalidadeSAE>>();
 		
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC = new HashMap<TipoEtapa, List<ModalidadeSAE>>();
		
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.put(avaliacao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(avaliacao).add(new ModalidadeSAE(ModalidadeSAE.AVALIACAO_APCN_ANALISE));
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(avaliacao).add(new ModalidadeSAE(ModalidadeSAE.AVALIACAO_APCN_DILIGENCIA));

		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.put(homologacao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(homologacao).add(new ModalidadeSAE(ModalidadeSAE.CTC));
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(homologacao).add(new ModalidadeSAE(ModalidadeSAE.CTC_ES));
		
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.put(reconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(reconsideracao).add(new ModalidadeSAE(ModalidadeSAE.AVALIACAO_APCN_RECONSIDERACAO));
		
		//novo
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC.put(homologacaoReconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC.get(homologacaoReconsideracao).add(new ModalidadeSAE(ModalidadeSAE.CTC));
		//
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA = new HashMap<TipoEtapa, List<ModalidadeSAE>>();

		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.put(avaliacao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(avaliacao).add(new ModalidadeSAE(ModalidadeSAE.AVALIACAO_TRIENAL));
		
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.put(reconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(reconsideracao).add(new ModalidadeSAE(ModalidadeSAE.RECONSIDERACAO));
		
		//novo
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.put(homologacaoReconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(homologacaoReconsideracao).add(new ModalidadeSAE(ModalidadeSAE.RECONSIDERACAO));
		
		
		
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.put(homologacao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(homologacao).add(new ModalidadeSAE(ModalidadeSAE.CTC));
		SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(homologacao).add(new ModalidadeSAE(ModalidadeSAE.CTC_ES));
		
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.put(triagem, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(triagem).add(new ModalidadeSAE(ModalidadeSAE.TRIAGEM));
		
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER = new HashMap<TipoEtapa, List<ModalidadeSAE>>();

		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.put(avaliacao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.get(avaliacao).add(new ModalidadeSAE(ModalidadeSAE.AVALIACAO_MINTER_DINTER));

		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.put(reconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.get(reconsideracao).add(new ModalidadeSAE(ModalidadeSAE.MINTER_DINTER_RECONSIDERACAO));
		
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.put(homologacaoReconsideracao, new ArrayList<ModalidadeSAE>());
		SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.get(homologacaoReconsideracao).add(new ModalidadeSAE(ModalidadeSAE.MINTER_DINTER_RECONSIDERACAO));
		
	}
	
	public static List<ModalidadeSAE> getTipoComissaoClientelaAPCNByTipoEtapa(TipoEtapa tipo){
		if (SUCUPIRA_SAE_TIPOCOMISSAO_APCN.containsKey(tipo))
			return SUCUPIRA_SAE_TIPOCOMISSAO_APCN.get(tipo);
		
		return null;
	}
	
	public static List<ModalidadeSAE> getTipoComissaoClientelaMinterDinterByTipoEtapa(TipoEtapa tipo){
		if (SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC.containsKey(tipo))
			return SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER_CTC.get(tipo);
		if (SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.containsKey(tipo))
			return SUCUPIRA_SAE_TIPOCOMISSAO_MINTER_DINTER.get(tipo);
		
		return null;
	}
	
	public static List<ModalidadeSAE> getTipoComissaoClientelaProgramaByTipoEtapa(TipoEtapa tipo){
		if (SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.containsKey(tipo))
			return SUCUPIRA_SAE_TIPOCOMISSAO_PROGRAMA.get(tipo);
		
		return null;
	}
}