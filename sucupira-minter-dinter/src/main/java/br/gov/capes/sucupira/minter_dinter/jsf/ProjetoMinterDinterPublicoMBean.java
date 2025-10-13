package br.gov.capes.sucupira.minter_dinter.jsf;


import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.CalendarioProjetoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.jsf.LoginMBean;

/**
 * Responsável pelas operações dos projetos minter/dinter no portal público 
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class ProjetoMinterDinterPublicoMBean extends AbstractProjetoMinterDinterMBean {
	
	public final static String LOGIN_PROJETOS = "/restrito/solicitacoes/loginPublico";
	
	public final static String INDEX_PROJETOS= "/public/minter_dinter/index_projetos";
	
	public final static String LISTAGEM = "/public/minter_dinter/listaProjetos";
	
	/** Valida as informações referente a CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/**  Responsável por realizar a autenticação do usuário */
	@Inject
	private LoginMBean loginMBean;
	
	/** Responsavel pelas verificações de vigencia de calendário para projetos minter/dinter*/
	@Inject
	private CalendarioProjetoMinterDinterHelper calendarioHelper;
	
	@Inject
	private ManutencaoCadastroProjetoMinterDinterMBean projetoMBean;
	
	/** Processador responsável pelas alterações do projeto minter dinter no banco */
	@EJB
	private ProcessadorPropostaMinterDinter processador;
	
	/** Lista com os projetos minter dinter encontrados na consulta */
	private List<PropostaMinterDinter> projetos;

	public void reset(){
		projetos = new ArrayList<PropostaMinterDinter>();
		obj = new PropostaMinterDinter();
	}
	
	/**
	 * Responsável por listar os projetos de um coordenador
	 * 
	 * @return
	 */
	private String listarProjetos() {
		
		projetos = getDao(PropostaMinterDinterDao.class).findCadastroProjetoMinterDinter(getUsuarioPublico().getPessoaFisica().getId(), 0, 0, 0, 0, null, 0);
		return redirect(INDEX_PROJETOS);
	}
	
	public String selecionarProjeto(PropostaMinterDinter projeto) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		if (getUsuarioLogado() != null){
			addMensagemErro("Um usuário está no momento logado no sistema. Por favor, faça o logout para continuar.");
			return null;
		}
		
		if (projeto.getSituacao().getTipo().isEmDiligenciaTecnica() 
				&& !processador.isPermiteResponderDiligencia(projeto)){
			
			addMensagemErro("O prazo para resposta da diligência técnica solicitado a seu projeto foi expirado. " +
					"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
			return null;
		}
		
		iniciarOperacao();
		obj = carregarDadosProjeto(projeto);
		
		if (ValidatorUtil.isNotEmpty(obj.getCalendario())){
			obj.setCalendario(getGenericDao().findByPrimaryKey(obj.getCalendario()));
		}
		
		if (!validaCalendario(obj))
			return listarProjetos();
		
		if (obj.getSituacao().getTipo().getId() == TipoSituacaoProjeto.PROJETO_CRIADO)
			processador.atualizarSituacao(obj, TipoSituacaoProjeto.EM_PREENCHIMENTO, TipoSituacaoProjeto.EM_PREENCHIMENTO_DESC);
		
		projetoMBean.setUsuarioPublico(true);
		
		return projetoMBean.iniciar(obj);

	}
	
	public boolean isPodeEditar(PropostaMinterDinter projeto){
		
		return (projeto.getCoordenadorPromotora().getPessoa().getId() == getUsuarioPublico().getPessoaFisica().getId() 
				&& (projeto.getSituacao().getTipo().isEmPreenchimento()
					|| projeto.getSituacao().getTipo().isRetornadaProReitoria()
					|| projeto.getSituacao().getTipo().isEmDiligenciaTecnica()
					|| projeto.getSituacao().getTipo().isProjetoCriado()));
	}
	
	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws ParseException 
	 * @throws DAOException 
	 */
	private boolean validaCalendario(PropostaMinterDinter projeto) throws DAOException {
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a projeto minter/dinter foi encerrado.";
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		erros = calendarioHelper.validaPeriodoCalendarioSubmissaoProjeto(projeto, msg);
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}
		return true;
	}
	
	/**
	 * Responsável por realizar o login nos projetos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logon() throws Exception{
		loginMBean.logon();
		
		if(!ValidatorUtil.isEmpty(getUsuarioPublico()))
			return listarProjetos();
		else
			return null;
	}
	
	/**
	 * Responsável por realizar o logout dos projetos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logout() throws Exception{
		loginMBean.logout();
		return LOGIN_PROJETOS;
	}
	
	public String voltarListagem(){
		reset();
		
		return listarProjetos();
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
	
	/**
	 * Responsável redirecionar para a página de autenticação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarListagem(){
		reset();
		return redirect(LOGIN_PROJETOS);
	}
	
	public String meusProjetos() throws Exception{
		finalizarOperacao();
		
		if(existeUsuarioPublicoLogado())
			return listarProjetos();
		else
			return redirect(LOGIN_PROJETOS);
	}
	
	public boolean isProjetoEmDiligenciaTecnica(){
		return obj.getSituacao().getTipo().isEmDiligenciaTecnica();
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
	
	public String getTitulo() {
		return "Meus Projetos Minter/Dinter";
	}
	
	public String getNomeUsuario(){
		return ValidatorUtil.isEmpty(getUsuarioPublico()) ? "" : getUsuarioPublico().getNome();
	}

	public List<PropostaMinterDinter> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<PropostaMinterDinter> projetos) {
		this.projetos = projetos;
	}
	
	
	
}
