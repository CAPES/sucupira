package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ProgramaAdapter extends IAdapterDominioLog{
	
	public String getNome();
	
	public void setNome(String nome);
	
	public String getCodigo();
	
	public void setCodigo(String codigo);
	
	public String getDescricao();
	
	public SituacaoProgramaAdapter getSituacaoPrograma();

	public void setSituacaoPrograma(SituacaoProgramaAdapter situacaoPrograma);
	
	public CoordenadorProgramaAdapter getCoordenadorPrograma();

	public void setCoordenadorPrograma(CoordenadorProgramaAdapter coordenadorPrograma);
	
	public boolean isProgramaFormacao();
	
	public void setProgramaFormacao(boolean programaEmRede);
	
	public void setRede(boolean rede);
	
	public boolean isRede();
	
}