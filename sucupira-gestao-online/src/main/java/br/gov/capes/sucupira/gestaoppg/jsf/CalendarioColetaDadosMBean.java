package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean que controla as operações sobre o Calendário de Coleta de Dados 
 * @author Jusabe Samuel
 */
@Named
@SessionScoped
public class CalendarioColetaDadosMBean extends SucupiraMBean<CalendarioColetaDados>{

	private final static String TRANSACAO_GERENCIAR = "gestaoPlanejamento.calendarioEvento.gerenciar";
	private final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoPlanejamento_calendarioEvento_listarVisualizar";
	
	public final static String CADASTRO = "/gestaoppg/calendarioColetaDados/formCalendarioColetaDados";
	public final static String LISTAGEM = "/gestaoppg/calendarioColetaDados/listaCalendarioColetaDados";
	
	/** Responsável pelas validações de regra referente ao calendário de evento */
	@EJB
	private ProcessadorCalendarioColetaDados processador;
	
	@Inject
	private CalendarioColetaDadosDao calendarioColetaDao;
	
	private boolean checkDenominacao;
	
	private String denominacao;
	
	private String denominacaoConsulta;
	
	private List<CalendarioColetaDados> listaCalendario;
	
	private boolean operacaoCadastrar;
	
	/**
	 * Inicializa os objetos da listagem de calendários
	 */
	public void reset(){
		checkDenominacao = false;
		
		denominacao = "";
		
		obj = new CalendarioColetaDados();
		listaCalendario = new ArrayList<>();
		operacaoCadastrar = false;
	}
	
	public void resetVariaveisConsulta() {
		denominacaoConsulta = "";
	}
	
	/**
	 * Método responsável por inicializar a operação de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		iniciarOperacao();
		reset();
		
		operacaoCadastrar = true;
		
		return redirect(CADASTRO);
	}
	
	/**
	 * Método responsável por inicializar a operação de alteração
	 * 
	 * @return
	 */
	public String preAlterar(Long idCalendario){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		iniciarOperacao();
		
		getGenericDao().checkExitencia(CalendarioColetaDados.class, idCalendario);
		obj = getGenericDao().findByPrimaryKey(CalendarioColetaDados.class, idCalendario);
		
		return redirect(CADASTRO);
	}
	
	/**
	 * Método responsável pelo cadastro de evento 
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String cadastrar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validate())
			return null;
		
		processador.cadastrar(obj);
		
		if(operacaoCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Calendário de Coleta de Dados");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Calendário de Coleta de Dados");
		
		finalizarOperacao();
	
		return entrarListagem();
	}
	
	/**
	 * Método responsável em redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String entrarListagem() {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		reset();
		return consultar();
	}
	
	/**
	 * Método responsável pela consulta de calendário de evento
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar() {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		resetVariaveisConsulta();
		
		if(!validateConsulta())
			return null;

		popularVariaveisConsulta();
		
		listaCalendario = calendarioColetaDao.findGeral(denominacaoConsulta, 0);
		
		if(listaCalendario.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return LISTAGEM;
	}

	private void popularVariaveisConsulta() {
		if(checkDenominacao)
			denominacaoConsulta = denominacao;
	}
	
	/**
	 * Método responsável pela visualização de calendário de evento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idCalendario = getParameterLong("id_calendario");
		
		getGenericDao().checkExitencia(CalendarioColetaDados.class, idCalendario);
		objView = getGenericDao().findByPrimaryKey(CalendarioColetaDados.class, idCalendario);
	}
	
	/**
	 * Método responsável por remover o calendário de evento
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws Exception 
	 */
	public String remover(Long idCalendario) throws NegocioException, DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		getGenericDao().checkExitencia(CalendarioColetaDados.class, idCalendario);
		obj = getGenericDao().findByPrimaryKey(CalendarioColetaDados.class, idCalendario);
		
		processador.remover(obj);

		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Calendário de Coleta de Dados");
		
		return consultar();
	}
	
	/**
	 * Verifica se é possível realizar a consulta
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkDenominacao)
			ValidatorUtil.validateRequiredFiltroBusca(denominacao, "Calendário", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Denominação do Calendário", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDenominacao(), 200, "Denominação do Calendário", lista);
		ValidatorUtil.validateRequired(obj.getEvento(), "Evento", lista);
		ValidatorUtil.validateRequired(obj.getAnoBase(), "Ano Base", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String getDescricaoBotao() {
		if (operacaoCadastrar)
			return "Cadastrar";
		return "Alterar";
	}

	public boolean isCheckDenominacao() {
		return checkDenominacao;
	}

	public void setCheckDenominacao(boolean checkDenominacao) {
		this.checkDenominacao = checkDenominacao;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public List<CalendarioColetaDados> getListaCalendario() {
		return listaCalendario;
	}

	public void setListaCalendario(List<CalendarioColetaDados> listaCalendario) {
		this.listaCalendario = listaCalendario;
	}

	public boolean isOperacaoCadastrar() {
		return operacaoCadastrar;
	}

	public void setOperacaoCadastrar(boolean operacaoCadastrar) {
		this.operacaoCadastrar = operacaoCadastrar;
	}

	public String getDenominacaoConsulta() {
		return denominacaoConsulta;
	}

	public void setDenominacaoConsulta(String denominacaoConsulta) {
		this.denominacaoConsulta = denominacaoConsulta;
	}
	
}
