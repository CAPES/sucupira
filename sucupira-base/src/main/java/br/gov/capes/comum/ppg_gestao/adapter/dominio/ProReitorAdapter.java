package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ProReitorAdapter extends IAdapterDominioLog{
	
	public void inicializaDados();
	
	public Pessoa getPessoa();
	
	public void setPessoa(Pessoa pessoa);
	
	public List<InstituicaoEnsino> getInstituicoes();

	public void setInstituicoes(List<InstituicaoEnsino> instituicoes);
	
	public ProgramaInstituicaoEnsinoAdapter getProgramaIes();

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes);
	
	public InstituicaoEnsino getIesAtual();
	
}