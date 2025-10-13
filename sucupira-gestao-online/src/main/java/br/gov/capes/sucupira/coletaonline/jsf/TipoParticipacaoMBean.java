package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTipoParticipacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla o tipo da participação
 * 
 * @author Jusabe Samuel
 *
 */
@Named("tipoParticipacaoMBean")
@SessionScoped
public class TipoParticipacaoMBean  extends SucupiraMBean<TipoParticipacao>{

	private static final String TRANSACAO = "coletaOnline.participacaoPartExterno.gerenciar";
	
	private static final String INDEX = "/coleta_online/index";
	
	private static final String CADASTRO = "/coleta_online/tipoParticipacao/formTipoParticipacao";

	private final static String LISTAGEM = "/coleta_online/tipoParticipacao/listaTipoParticipacao";
	
	/** Representa uma lista de tipos de participação */
	private List<TipoParticipacao> tiposParticipacao;
	
	/** Responsável por realizar as regras de validação referentes ao tipo de participação */
	@EJB
	private ProcessadorTipoParticipacao processador;
	
	
	private void init(){
		obj = new TipoParticipacao();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		tiposParticipacao = new ArrayList<TipoParticipacao>();
		model = new ListDataModel<TipoParticipacao>(tiposParticipacao);
	}
	
	/**
	 * Método responsável por iniciar a operação de cadastro de tipo de participação
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Realiza a operação de cadastro do tipo de participação
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			obj.setDataInicio(new Date());
			processador.salvar(obj);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Participação do Participante Externo");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Realiza a alteração do tipo de participação
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String alterar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			processador.alterar(obj);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Participação do Participante Externo");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return LISTAGEM;
	}
	
	/**
	 * Cancela uma alteração
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por iniciar uma alteração em relação ao tipo de participação
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Participação do Participante Externo", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável para redirecionar para a página de listagem
	 * 
	 * @return
	 */
	public String irParaListar(){
		checkTransacao(TRANSACAO);
		return LISTAGEM;
	}
	
	/**
	 * Realiza o preenchimento dos dados na página da listagem
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void preencherListagem() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		reset();
		
		tiposParticipacao = getDao(TipoParticipacaoDao.class).findAll(TipoParticipacao.class);
		model = new ListDataModel<TipoParticipacao>(tiposParticipacao);
	}
	
	/**
	 * Responsável por visualizar os dados referente ao tipo de participação
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO);
		long idTipoParticipacao = getParameterLong("idTipoParticipacao");
		
		obj = getGenericDao().findByPrimaryKey(TipoParticipacao.class, idTipoParticipacao);
	}
	
	/**
	 * Ativa ou Desativa um tipo de participação
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO);
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processador.ativarDesativar(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Participação do Participante Externo");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Participação do Participante Externo");
	}

	public List<TipoParticipacao> getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(List<TipoParticipacao> tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
	}

	
}
