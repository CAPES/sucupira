package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ProgramaInstituicaoEnsinoAdapter extends IAdapterDominioLog{
	
	public ProgramaAdapter getPrograma();
	
	public void setPrograma(ProgramaAdapter programa);
	
	public InstituicaoEnsino getInstituicaoEnsino();
	
	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino);
	
	public Boolean getPrincipal();
	
	public void setPrincipal(Boolean principal);
	
}