package br.gov.capes.sucupira.publico.jsf;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.jsf.ProjetoMinterDinterPublicoMBean;
import br.gov.capes.sucupira.pcn.jsf.SolicitacaoPropostaProgramaMBean;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;
import br.gov.capes.sucupirabase.seguranca.jsf.LoginMBean;

@Named
@SessionScoped
public class SolicitacoesMBean extends PortalPublicoMBean {

	private static final String INDEX = "/public/index";
	
	private static final String LOGIN_PUBLICO = "/restrito/solicitacoes/loginPublico";
	
	@Inject
	private ProjetoMinterDinterPublicoMBean minterDinter;
	
	@Inject
	private SolicitacaoPropostaProgramaMBean apcn;
	
	@Inject
	private LoginMBean loginMBean;
	
	private String titulo;
	
	private boolean projetoMinterDinter;
	
	private boolean propostaAPCN;
	
	private void reset() {
		titulo = "";
		projetoMinterDinter = false;
		propostaAPCN = false;
	}
	
	public void carregaMinhasPropostasMeusProjetos() {
		String modo = getParameter("modo");
		if (modo != null) {
			if (modo.equalsIgnoreCase("PCI")) {
				iniciarProjetoMinterDinter();
			} else if (modo.equalsIgnoreCase("APCN")) {
				iniciarPropostaAPCN();
			}
		}
	}
	
	public String iniciarProjetoMinterDinter(){
		reset();
		projetoMinterDinter = true;
		propostaAPCN = false;
		titulo = "Meus Projetos Minter/Dinter";
		
		return redirect(LOGIN_PUBLICO);
	}
	
	public String iniciarPropostaAPCN(){
		reset();
		propostaAPCN = true;
		projetoMinterDinter = false;
		titulo = "Minhas Propostas de Cursos Novos";
		
		return redirect(LOGIN_PUBLICO);
	}
	
	/**
	 * Responsável por redirecionar para o serviço do segurança para que altere a senha
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String getAlterarSenha() throws DAOException{
		return loginMBean.getEnderecoServicoAlterarSenha();
	}
	
	public void logon() throws Exception{
		loginMBean.logonPublico();
		String redirect = "";
		
		if(!ValidatorUtil.isEmpty(getUsuarioPublico())){
			if (isPropostaAPCN())
				redirect = apcn.minhasPropostas();
			else if (isProjetoMinterDinter())
				redirect = minterDinter.meusProjetos();
			else
				addMensagemErro("O caminho escolhido não pode ser acessado no momento.");
		} else {
			addMensagemErro("Não foi possível realizar a autenticação. Por favor, tente novamente.");
			redirect = INDEX;
		}
		
		redirectExternal(redirect);
	}

	public String logout() throws Exception{
		return loginMBean.logout();
	}
	
	public boolean isProjetoMinterDinter() {
		return projetoMinterDinter;
	}

	public void setProjetoMinterDinter(boolean projetoMinterDinter) {
		this.projetoMinterDinter = projetoMinterDinter;
	}

	public boolean isPropostaAPCN() {
		return propostaAPCN;
	}

	public void setPropostaAPCN(boolean propostaAPCN) {
		this.propostaAPCN = propostaAPCN;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getLogin() {
		return loginMBean.getLogin();
	}

	public void setLogin(String login) {
		loginMBean.setLogin(login);
	}

	public String getSenha() {
		return loginMBean.getSenha();
	}

	public void setSenha(String senha) {
		loginMBean.setSenha(senha);
	}
	
}
