package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.EmailDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Email;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorEmail;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Classe responsável por realizar operações no que diz respeito ao Email
 * 
 * @author Alysson Lima
 *
 */

@Named("emailMBean")
@SessionScoped
public class EmailMBean extends SucupiraMBean<Email>{
	
	/** Páginas utilizadas no caso de uso de email */
	private static final String LISTAGEM = "/adm/email/listaEmail";	
	private static final String VIEW = "/adm/email/viewEmail";
	
	/** Variáveis utilizadas nos filtros*/
	private boolean checkEmail;
	private boolean checkAssunto;
	private boolean checkPeriodo;
	
	/** Variáveis utilizadas na consulta */
	private String emailConsulta;
	private String assuntoConsulta;
	private Date dataInicio;
	private Date dataFim;
	
	/** Resposável por armazenas os dados do email a ser visualizado */
	private Email emailView;
	private String nome;
	
	/** Armazena a coleção de emails. */
	private List<Email> emails;

	/** Associa a entidade ProcessadorEmail a entidade EmailMBean */
	@EJB
	private ProcessadorEmail processadorEmail;
	
	/** Associa a entidade EmailDao a entidade EmailMBean */
	@Inject
	private EmailDao emailDao;
	
	/**
	 * Construtor padrão.
	 */
	public EmailMBean(){
		reset();
	}
	
	/**
	 * Inicializa as variáveis.
	 * 
	 */
	public void reset(){
		obj = new Email();
		emailView = new Email();
		checkEmail = false;
		checkAssunto = false;
		checkPeriodo = false;
		
		emailConsulta = null;
		assuntoConsulta = null;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Inicia o processo de consulta de email.
	 * @return
	 * @throws DAOException
	 */
	public String iniciarConsulta() throws DAOException{
		checkTransacao("administracao_reenviarEmail_gerenciar");
		reset();
		return consultar();
	}
	
	/**
	 * Realiza a consulta dos emails enviados.
	 * 	
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws DAOException{
		checkTransacao("administracao_reenviarEmail_gerenciar");
		
		if(!validate())
			return null;
		
		emailConsulta = checkEmail ? obj.getEmailDestinatario() : null;
		assuntoConsulta = checkAssunto ? obj.getAssunto() : null;
		if(!checkPeriodo){
			dataInicio = null;
			dataFim = null;
		}
		
		getPaginacao().setPaginaAtual(1);		
		carregarDadosListagem();
		
		if(emails.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Método que carrega os dados da listagem.
	 * 
	 * @throws DAOException
	 */
	public void carregarDadosListagem() throws DAOException{
		checkTransacao("administracao_reenviarEmail_gerenciar");
		
		emails = emailDao.findGeral(emailConsulta, assuntoConsulta, dataInicio, dataFim, getPaginacao());
	}

	/**
	 * Visualiza um email
	 * 
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void visualizar() throws DAOException, IOException, SQLException{
		checkTransacao("administracao_reenviarEmail_gerenciar");
		
		long idEmail = getParameterLong("idEmail"); 
		emailView = emailDao.findEmailView(idEmail);		
	}
		
	/**
	 * Responsável por reenviar um email.
	 * 
	 * @param email
	 * @throws DAOException
	 */
	public void reenviarEmail(Email email) throws DAOException {
		checkTransacao("administracao_reenviarEmail_gerenciar");
		
		processadorEmail.reenviarEmail(email);
		addMensagemInformacao("Email reenviado com sucesso.");
		
		consultar();
	}
	
	/**
	 * Realiza a validação dos filtros de busca de um email.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkEmail)
			ValidatorUtil.validateRequiredFiltroBusca(obj.getEmailDestinatario(), "Email", lista);
		
		if(checkAssunto)
			ValidatorUtil.validateRequiredFiltroBusca(obj.getAssunto(), "Assunto", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período", lista);
			if(!ValidatorUtil.isEmpty(dataFim))
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período", lista);
		}
		
		addMensagens(lista);
				
		return lista.isEmpty();
	}
		
	public List<Email> getEmails() {
		return emails;
	}

	public void setEmails(List<Email> emails) {
		this.emails = emails;
	}

	public boolean isCheckEmail() {
		return checkEmail;
	}

	public void setCheckEmail(boolean checkEmail) {
		this.checkEmail = checkEmail;
	}

	public boolean isCheckAssunto() {
		return checkAssunto;
	}

	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getEmailConsulta() {
		return emailConsulta;
	}

	public void setEmailConsulta(String emailConsulta) {
		this.emailConsulta = emailConsulta;
	}

	public String getAssuntoConsulta() {
		return assuntoConsulta;
	}

	public void setAssuntoConsulta(String assuntoConsulta) {
		this.assuntoConsulta = assuntoConsulta;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Email getEmailView() {
		return emailView;
	}

	public void setEmailView(Email emailView) {
		this.emailView = emailView;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
}
