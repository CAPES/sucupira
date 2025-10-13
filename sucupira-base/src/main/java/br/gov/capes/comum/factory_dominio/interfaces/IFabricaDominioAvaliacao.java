package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.ParametrosGeraisAvaliacaoAdapter;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoAvaliacaoAdapter;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoComissaoAdapter;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoEtapaAdapter;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoSubDiligenciaAdapter;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioAvaliacao {
	
	TipoEtapaAdapter newTipoEtapa();
	
	TipoAvaliacaoAdapter newTipoAvaliacao();
	TipoAvaliacaoAdapter newTipoAvaliacao(long id);
	
	TipoSituacaoSubDiligenciaAdapter newTipoSituacaoSubDiligencia();
	
	ParametrosGeraisAvaliacaoAdapter newParametrosGeraisAvaliacao();
	
	TipoComissaoAdapter newTipoComissao();
	
}