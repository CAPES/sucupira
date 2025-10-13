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
import br.gov.capes.sucupira.coletaonline.dao.SituacaoProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorSituacaoProjeto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla a situação do projeto
 * 
 * @author Thalisson Muriel
 *
 */
@Named("situacaoProjetoMBean")
@SessionScoped
public class SituacaoProjetoMBean extends SucupiraMBean<SituacaoProjeto>{
	
	private static final String INDEX = "/coleta_online/index";
	
	private static final String CADASTRO = "/coleta_online/situacaoProjeto/formSituacaoProjeto";

	private final static String LISTAGEM = "/coleta_online/situacaoProjeto/listaSituacaoProjeto";
	
	/** Representa uma lista de situações de projeto */
	private List<SituacaoProjeto> situacoesProjeto;
	
	/** Realiza as validações de regra referentes a situação do projeto */
	@EJB
	private ProcessadorSituacaoProjeto processador;
	
	
	private void init(){
		obj = new SituacaoProjeto();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		situacoesProjeto = new ArrayList<SituacaoProjeto>();
		model = new ListDataModel<SituacaoProjeto>(situacoesProjeto);
	}
	
	/**
	 * Responsável por iniciar um cadastro de situação de projeto
	 * 
	 * @return
	 */
	public String preCadastrar(){
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Método responsável pelo cadastro de situação de projeto
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			processador.salvar(obj);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Situação de Projeto de Pesquisa");
		} catch (NegocioException e) {
			
			addMensagens(e.getListaMensagens());
			
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Método responsável por realizar a alteração em uma situação de projeto de pesquisa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String alterar() throws DAOException, NegocioException{
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			processador.alterar(obj);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Situação de Projeto de Pesquisa");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por cancelar uma alteração em um projeto de pesquisa
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Responspavel por iniciar uma alteração em projeto de pesquisa
	 * 
	 * @return
	 */
	public String preAlterar(){
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Situação de Projeto de Pesquisa", lista);
		
		if(obj.getDescricao().replaceAll("\\n|\\r", "").length()>4000)
			lista.addErro("Descrição não pode ter mais que 4000 caracteres.");

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsáveç por redirecionar para a listagem 
	 * 
	 * @return
	 */
	public String irParaListar(){
		return LISTAGEM;
	}
	
	/**
	 * Responsável por preencher os campos da listagem
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void preencherListagem() throws DAOException, ConfiguracaoAmbienteException{
		reset();
		
		situacoesProjeto = getDao(SituacaoProjetoDao.class).findAll(SituacaoProjeto.class);
		model = new ListDataModel<SituacaoProjeto>(situacoesProjeto);
	}
	
	/**
	 * Método responsável por visualizar as informações referentes a situação de projeto
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idSituacaoProjeto = getParameterLong("idSituacaoProjeto");
		
		obj = getGenericDao().findByPrimaryKey(SituacaoProjeto.class, idSituacaoProjeto);
	}
	
	/**
	 * Ativa ou Desativa uma situação de projeto
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processador.ativarDesativar(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Situação de Projeto de Pesquisa");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Situação de Projeto de Pesquisa");
	}

	public List<SituacaoProjeto> getNaturezasProjeto() {
		return situacoesProjeto;
	}

	public void setNaturezasProjeto(List<SituacaoProjeto> naturezasProjeto) {
		this.situacoesProjeto = naturezasProjeto;
	}
	
	
}
