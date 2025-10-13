package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_coleta.adapter.dominio.FilaProcessamentoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioColeta {
	
	FilaProcessamentoAdapter newFilaProcessamento();
	FilaProcessamentoAdapter newFilaProcessamento(long id);
	
}