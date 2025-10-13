package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TipoExpectativaAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTipoExpectativaAtuacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla o tipo da expectativa de atuação
 * 
 * @author Rafael Santos
 *
 */
@Named("tipoExpectativaAtuacaoMBean")
@SessionScoped
public class TipoExpectativaAtuacaoMBean extends SucupiraMBean<TipoExpectativaAtuacao> {

	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/coleta_online/tipoExpectativaAtuacao/formTipoExpectativaAtuacao";
	
	private final static String LISTAGEM = "/coleta_online/tipoExpectativaAtuacao/listaTipoExpectativaAtuacao";
	
	/** Responsável por realizar as validações de regra referentes ao tipo de expectativa de 
	 * atuação */
	@EJB
	private ProcessadorTipoExpectativaAtuacao processadorTipoExpectativaAtuacao;
	
	/** Representa uma lista de tipo de expectativa de atuações */
	private List<TipoExpectativaAtuacao> tipoExpectativasAtuacoes;
	
	private String nomeAntigo;
	
	/**
	 * Construtor padrão
	 */
	public TipoExpectativaAtuacaoMBean(){
		init();
	}
	

	public String init(){
		obj = new TipoExpectativaAtuacao();
		return CADASTRO;
	}
	
	/**
	 * Responsável por iniciar as operações de cadastro de tipo de expectativa de atuação
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		iniciarOperacao();
		return init();
	}
	
	/**
	 * Responsável pela listagem de tipo de expectativa de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		
		reset();
		tipoExpectativasAtuacoes = getGenericDao().findAll(TipoExpectativaAtuacao.class);
		
		model = new ListDataModel<TipoExpectativaAtuacao>(tipoExpectativasAtuacoes);
		return LISTAGEM;
	}
	
	/**
	 * Realiza a limpeza dos dados
	 */
	public void reset(){
		tipoExpectativasAtuacoes = new ArrayList<TipoExpectativaAtuacao>();
		model = new ListDataModel<TipoExpectativaAtuacao>(tipoExpectativasAtuacoes);
	}
	
	/**
	 * Método responsável por salvar os dados de cadastro de tipo de expectativa de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String salvar() throws DAOException{
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		if (!validate())
			return null;
		
		obj.setDhInicio(new Date());
		processadorTipoExpectativaAtuacao.save(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de Expectativa de Atuação do Discente");
		finalizarOperacao();
		
		return INDEX;
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		if(!obj.getNmExpectativaAtuacao().equals("")){
			if(getDao(TipoExpectativaAtuacaoDao.class).existeExpectativaAtuacaoAtivaByName(obj.getNmExpectativaAtuacao()))
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Tipo de Expectativa de Atuação");
		} else
			ValidatorUtil.validateRequired(obj.getNmExpectativaAtuacao(), "Tipo de Expectativa de Atuação do Discente", lista);
		
		addMensagens(lista);
		if (lista.isEmpty())
			return true;
		else
			return false;
	}
	
	/**
	 * Responsável pela visualização dos dados referente ao tipo de expectativa de atuação
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idTipoExpectativaAtuacao = getParameterLong("idTipoExpectativaAtuacao");
		
		obj = getGenericDao().findByPrimaryKey(TipoExpectativaAtuacao.class, idTipoExpectativaAtuacao);
	}
	
	/**
	 * Método responsável por iniciar a alteração de tipo de expectativa de atuação
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		nomeAntigo = obj.getNmExpectativaAtuacao();
		
		return CADASTRO;
	}
	
	/**
	 * Método no qual realiza a alteração de tipo de expectativa de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterar() throws DAOException{
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		
		obj.setNmExpectativaAtuacao(obj.getNmExpectativaAtuacao().trim());
		
		if(!validateAlterar())
			return null;
		
		processadorTipoExpectativaAtuacao.alterarTipoExpectativaAtuacao(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo de Expectativa de Atuação do Discente");
		
		nomeAntigo = "";
		
		finalizarOperacao();
		
		return listar();
	}
	
	/**
	 * Método responsável por cancelar a alteração
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validateAlterar(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNmExpectativaAtuacao(), "Tipo de Expectativa de Atuação do Discente", lista);
		
		if(!obj.getNmExpectativaAtuacao().trim().equals("") && nomeAntigo != null){
			if(!nomeAntigo.trim().equals(obj.getNmExpectativaAtuacao().trim())){
				if(getDao(TipoExpectativaAtuacaoDao.class).existeExpectativaAtuacaoAtivaByName(obj.getNmExpectativaAtuacao()))
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Tipo de Expectativa de Atuação do Discente");
			}
		}
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Ativa ou Desativa o tipo de expectativa de atuação
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao("coletaOnline.tipoExpectativaAtuacaoDiscente.gerenciar");
		obj = model.getRowData();
		
		if(obj.getDhFim() == null)
			obj.setDhFim(new Date());
		else
			obj.setDhFim(null);
			
		processadorTipoExpectativaAtuacao.alterarTipoExpectativaAtuacao(obj);
		
		if(obj.getDhFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Tipo de Expectativa de Atuação do Discente");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de Expectativa de Atuação do Discente");	
			
	}
	
}
