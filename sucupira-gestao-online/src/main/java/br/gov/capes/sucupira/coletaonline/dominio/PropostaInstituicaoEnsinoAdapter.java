package br.gov.capes.sucupira.coletaonline.dominio;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;


public interface PropostaInstituicaoEnsinoAdapter extends PersistDBLog {
	
	public InstituicaoEnsino getInstituicao();

	public void setInstituicao(InstituicaoEnsino instituicao);
	
	public ProReitor getProReitor();

	public void setProReitor(ProReitor proReitor);
	
	public EnderecoFisico getEndereco();

	public void setEndereco(EnderecoFisico endereco);
	
	public CorreioEletronico getEmail();

	public void setEmail(CorreioEletronico email);	
	
	public Telefone getTelefone();
	
	public void inicializaDados();
	

}
