package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import br.gov.capes.sae.dominio.ModalidadeSAE;

/**
 * Entidade que representa o tipo de comissão 
 *
 * @author Taeko Elias
 *
 */
public class TipoComissaoHelper {
	
	/** HashMap que representa o tipo de comessão */
	private static Map<Long, List<Long>> tipoComissao = new HashMap<Long, List<Long>>();
	
	/** Mapa que repreenta o título do tipo de comissão*/
	private	static Map<Long, String> tituloTipoComissao = new HashMap<Long, String>();
	
	/**
	 * Recupera qual o tipo de comissão da etapa de avaliação
	 * 
	 * @param idTipoEtapa
	 * @return
	 */
	public static List<Long> getTipoComissaoSAE (Long idTipoEtapa){
		
		inicializarTipos();
		
		if (tipoComissao.containsKey(idTipoEtapa))
			return tipoComissao.get(idTipoEtapa);
		
		return null;
	}
	
	/**
	 * Recupera qual é o tipo de comissão do tipo etapa SAE
	 * 
	 * @param idTipoEtapaSAE
	 * @return
	 */
	public static Long getTipoComissao (Long idTipoEtapaSAE){
		
		inicializarTipos();
		
		Iterator<Long> i = tipoComissao.keySet().iterator();
		while (i.hasNext()){
			Long atual = i.next();
			if (tipoComissao.get(atual).contains(idTipoEtapaSAE))
				return atual;
		}
		
		return 0L;
	}
	
	/**
	 * Recupera o título do tipo de comissão
	 * 
	 * @param idTipoComissao
	 * @return
	 */
	public static String getTituloTipoComissaoVisita (Long idTipoComissao){
		inicializarTipos();
		
		if (tituloTipoComissao.containsKey(idTipoComissao))
			return tituloTipoComissao.get(idTipoComissao);
		else
			return null;
		
	}
	
	private static void inicializarTipos(){
		tipoComissao.put(TipoEtapa.AVALIACAO,new ArrayList<Long>());
		tipoComissao.get(TipoEtapa.AVALIACAO).add(ModalidadeSAE.AVALIACAO_APCN_ANALISE);
		tipoComissao.get(TipoEtapa.AVALIACAO).add(ModalidadeSAE.AVALIACAO_APCN_DILIGENCIA);
		tipoComissao.get(TipoEtapa.AVALIACAO).add(ModalidadeSAE.AVALIACAO_MINTER_DINTER);
		
		tipoComissao.put(TipoEtapa.RECONSIDERACAO, new ArrayList<Long>());
		tipoComissao.get(TipoEtapa.RECONSIDERACAO).add(ModalidadeSAE.AVALIACAO_APCN_RECONSIDERACAO);
		tipoComissao.get(TipoEtapa.RECONSIDERACAO).add(ModalidadeSAE.MINTER_DINTER_RECONSIDERACAO);
		tipoComissao.get(TipoEtapa.RECONSIDERACAO).add(ModalidadeSAE.AVALIACAO_APCN_DILIGENCIA);
		
		tipoComissao.put(TipoEtapa.TRIAGEM, new ArrayList<Long>());
		tipoComissao.get(TipoEtapa.TRIAGEM).add(ModalidadeSAE.TRIAGEM);
		
		tipoComissao.put(TipoEtapa.HOMOLOGACAO_CTC, new ArrayList<Long>());
		tipoComissao.get(TipoEtapa.HOMOLOGACAO_CTC).add(ModalidadeSAE.CTC);
		tipoComissao.get(TipoEtapa.HOMOLOGACAO_CTC).add(ModalidadeSAE.CTC_ES);
		
		tipoComissao.put(TipoEtapa.ACOMPANHAMENTO, new ArrayList<Long>());
		tipoComissao.get(TipoEtapa.ACOMPANHAMENTO).add(ModalidadeSAE.VISITA_3x3);
		tipoComissao.get(TipoEtapa.ACOMPANHAMENTO).add(ModalidadeSAE.VISITA_ACOMPANHAMENTO);
		
		tituloTipoComissao.put(ModalidadeSAE.VISITA_DILIGENCIA_AREA, "Visita - Diligência da área");
		tituloTipoComissao.put(ModalidadeSAE.VISITA_DILIGENCIA_CTC, "Visita - Diligência do CTC");
	}
	
}
