package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoComissaoAdapter;
import br.gov.capes.sae.dominio.ModalidadeSAE;

/**
 * Entidade que representa o tipo de comissão 
 *
 * @author Taeko Elias
 *
 */
public class TipoComissao implements TipoComissaoAdapter{

	public static final long TIPO_AVALIACAO_SAE = 4;
	public static final long TIPO_TRIAGEM_SAE = 22;
	public static final long TIPO_RECONSIDERACAO_SAE = 16;
	public static final long TIPO_HOMOLOGACAO_CTC_SAE = 23;
	public static final long TIPO_AVALIACAO_MINTER_DINTER_SAE = 5;
	
	public static final long TIPO_VISITA_AREA = 9;
	public static final long TIPO_VISITA_CTC = 17;
	
	public static final long TIPO_QUALIS = 10;
	
	public static final long TIPO_AVALIACAO_QUALITATIVA = 26;
	
	/** Representa os tipos de comissão */
	private static Map<Long, Long> tipoComissao = new HashMap<Long, Long>();
	
	/** Indica o título do tipo de comissão */
	private	static Map<Long, String> tituloTipoComissao = new HashMap<Long, String>();
	
	static{
		tipoComissao.put(TipoEtapa.AVALIACAO,ModalidadeSAE.AVALIACAO_APCN_ANALISE);
		tipoComissao.put(TipoEtapa.RECONSIDERACAO, TIPO_RECONSIDERACAO_SAE);
		tipoComissao.put(TipoEtapa.TRIAGEM, TIPO_TRIAGEM_SAE);
		tipoComissao.put(TipoEtapa.HOMOLOGACAO_CTC, TIPO_HOMOLOGACAO_CTC_SAE);
		
		tituloTipoComissao.put(TIPO_VISITA_AREA, "Visita - Diligência da área");
		tituloTipoComissao.put(TIPO_VISITA_CTC, "Visita - Diligência do CTC");
		tituloTipoComissao.put(ModalidadeSAE.QUALIS, "Qualis");
	}
	
	/**
	 * Recupera qual o tipo de comissão da etapa de avaliação
	 * 
	 * @param idTipoEtapa
	 * @return
	 */
	public Long getTipoComissaoSAE (Long idTipoEtapa){
		
		if (tipoComissao.containsKey(idTipoEtapa))
			return tipoComissao.get(idTipoEtapa);
		
		return 0L;
	}
	
	/**
	 * Recupera qual é o tipo de comissão do tipo etapa SAE
	 * 
	 * @param idTipoEtapaSAE
	 * @return
	 */
	public Long getTipoComissao (Long idTipoEtapaSAE){
		
		if (tipoComissao.containsValue(idTipoEtapaSAE)){
			Iterator<Long> i = tipoComissao.keySet().iterator();
			while (i.hasNext()){
				Long atual = i.next();
				if (tipoComissao.get(atual) == idTipoEtapaSAE)
					return atual;
			}
		}
		return 0L;
	}
	
	/**
	 * Recupera o título do tipo de comissão
	 * 
	 * @param idTipoComissao
	 * @return
	 */
	public String getTituloTipoComissaoVisita (Long idTipoComissao){
		tituloTipoComissao.put(TIPO_VISITA_AREA, "Visita - Diligência da área");
		tituloTipoComissao.put(TIPO_VISITA_CTC, "Visita - Diligência do CTC");
		
		if (tituloTipoComissao.containsKey(idTipoComissao))
			return tituloTipoComissao.get(idTipoComissao);
		else
			return null;
		
	}
	
	/**
	 * Recupera o título do tipo de comissão qualis.
	 * 
	 * @param idTipoComissao
	 * @return
	 */
	public String getTituloComissaoQualis(Long idTipoComissao){
		tituloTipoComissao = new HashMap<Long, String>();
		
		tituloTipoComissao.put(ModalidadeSAE.QUALIS, "Qualis");
		
		if(tituloTipoComissao.containsKey(idTipoComissao))
			return tituloTipoComissao.get(idTipoComissao);
		else
			return null;
	}

	@Override
	public long getTipoAvaliacaoSAE() {
		return TIPO_AVALIACAO_SAE;
	}

	@Override
	public long getTipoTriagemSAE() {
		return TIPO_TRIAGEM_SAE;
	}

	@Override
	public long getTipoReconsideracaoSAE() {
		return TIPO_RECONSIDERACAO_SAE;
	}

	@Override
	public long getTipoAvaliacaoCTCSAE() {
		return TIPO_HOMOLOGACAO_CTC_SAE;
	}

	@Override
	public long getTipoAvaliacaoMinterDinterSAE() {
		return TIPO_AVALIACAO_MINTER_DINTER_SAE;
	}

	@Override
	public long getTipoVisitaArea() {
		return TIPO_VISITA_AREA;
	}

	@Override
	public long getTipoVisitaCTC() {
		return TIPO_VISITA_CTC;
	}

	@Override
	public long getTipoQualis() {
		return TIPO_QUALIS;
	}
	
}