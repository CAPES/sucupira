package br.gov.capes.comum.ppg_coleta.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface FilaProcessamentoAdapter extends IAdapterDominioLog{
	
	public long NAO_PROCESSADO();
	
	public long ERRO_PROCESSAMENTO();
	
	public long PROCESSAMENTO_CONCLUIDO();
	
	public long EM_PROCESSAMENTO();
	
	public boolean isSituacaoNaoProcessado();
	
	public boolean isSituacaoErro();
	
	public boolean isSituacaoConcluido();
	
	public boolean isSituacaoEmProcessamento();
	
}