package br.gov.capes.comum.ppg_pcn.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface PropostaProgramaAdapter extends IAdapterDominioLog{
	
	public PropostaInstituicaoEnsinoAdapter getIntituicaoEnsino();

	public void setIntituicaoEnsino(PropostaInstituicaoEnsinoAdapter intituicaoEnsino);
	
	public String getNomePrograma();

	public void setNomePrograma(String nomePrograma);
	
	public PessoaFisica getPessoa();

	public void setPessoa(PessoaFisica pessoa);
	
	public void inicializaIntituicaoEnsino();	
	
	public String getNumeroAno();
	
}