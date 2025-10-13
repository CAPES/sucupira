package br.gov.capes.sucupira.coletaonline.dominio;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;



public interface PropostaProgramaAdapter extends PersistDBLog {
	
	public static final String IMPLEMENTACAO = "br.gov.capes.sucupira.comum.pcn.dominio.PropostaPrograma"; 
	
	public PropostaInstituicaoEnsinoAdapter getIntituicaoEnsino();

	public void setIntituicaoEnsino(PropostaInstituicaoEnsinoAdapter intituicaoEnsino);
	
	public String getNomePrograma();

	public void setNomePrograma(String nomePrograma);
	
	public PessoaFisica getPessoa();

	public void setPessoa(PessoaFisica pessoa);
	
	public void inicializaIntituicaoEnsino();	
	
	public String getNumeroAno();

}
