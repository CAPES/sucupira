package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.PeriodoAvaliacaoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioEventoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioModalidadeProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SituacaoProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SociedadeAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.TipoSituacaoAdapter;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioGestao {
	
	ProgramaAdapter newPrograma();
	ProgramaAdapter newPrograma(long id);
	
	ProgramaInstituicaoEnsinoAdapter newProgramaInstituicaoEnsino();
	ProgramaInstituicaoEnsinoAdapter newProgramaInstituicaoEnsino(long id);
	
	ProReitorAdapter newProReitor();
	ProReitorAdapter newProReitor(RelacionamentoPessoa relacionamento);
	
	CoordenadorProgramaAdapter newCoordenadorPrograma();
	
	CalendarioEventoAdapter newCalendarioEvento();
	
	CalendarioModalidadeProgramaAdapter newCalendarioModalidadePrograma();
	
	TipoSituacaoAdapter newTipoSituacao();
	TipoSituacaoAdapter newTipoSituacao(long id);
	
	SituacaoProgramaAdapter newSituacaoPrograma();
	
	SociedadeAdapter newSociedade();
	
	PeriodoAvaliacaoAdapter newPeriodoAvaliacao();
	
}