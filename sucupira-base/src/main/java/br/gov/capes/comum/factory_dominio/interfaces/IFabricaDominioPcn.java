package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.AcessoPropostasCoordAreaAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.TipoSituacaoPropostaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioPcn {
	
	AcessoPropostasCoordAreaAdapter newAcessoPropostasCoordArea();
	
	PropostaProgramaAdapter newPropostaPrograma();
	
	ProgramaInstituicaoEnsinoAdapter newProgramaInstituicaoEnsino();
	
	TipoSituacaoPropostaAdapter newTipoSituacaoProposta();
	
}