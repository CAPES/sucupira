package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import java.util.Date;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface SituacaoProgramaAdapter extends IAdapterDominioLog{
	
	public ProgramaAdapter getPrograma();

	public void setPrograma(ProgramaAdapter programa);
	
	public TipoSituacaoAdapter getTipoSituacao();

	public void setTipoSituacao(TipoSituacaoAdapter tipoSituacao);
	
	public Date getDataCadastro();

	public void setDataCadastro(Date dataCadastro);
	
	public Date getDataAlteracaoSituacao();
	
	public void setDataAlteracaoSituacao(Date dataAlteracaoSituacao);
	
}