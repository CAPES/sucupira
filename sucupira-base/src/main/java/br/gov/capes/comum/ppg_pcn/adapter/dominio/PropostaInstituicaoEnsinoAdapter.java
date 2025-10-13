package br.gov.capes.comum.ppg_pcn.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface PropostaInstituicaoEnsinoAdapter extends IAdapterDominioLog{
	
	public InstituicaoEnsino getInstituicao();

	public void setInstituicao(InstituicaoEnsino instituicao);
	
	public ProReitorAdapter getProReitor();

	public void setProReitor(ProReitorAdapter proReitor);
	
	public EnderecoFisico getEndereco();

	public void setEndereco(EnderecoFisico endereco);
	
	public CorreioEletronico getEmail();

	public void setEmail(CorreioEletronico email);	
	
	public Telefone getTelefone();
	
	public void inicializaDados();
	
}