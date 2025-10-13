package br.gov.capes.comum.ppg_gestao.adapter.dominio;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface CoordenadorProgramaAdapter extends IAdapterDominioLog{
	
	public ProgramaAdapter getPrograma();

	public void setPrograma(ProgramaAdapter programa);
	
	public Pessoa getPessoa();
	
	public PessoaFisica getPessoaFisica();
	
	public ProgramaInstituicaoEnsinoAdapter getProgramaIes();
	
	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes);
	
	public List<ProgramaInstituicaoEnsinoAdapter> getProgramasIes();
	
	public void setProgramasIes(List<ProgramaInstituicaoEnsinoAdapter> programasIes);
	
	public RelacionamentoPessoa getRelacionamento();

	public void setRelacionamento(RelacionamentoPessoa relacionamento);
	
	public Pessoa getPessoaIes();
	
	public String getNome();

}