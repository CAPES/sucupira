package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.ConfiguracaoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.ConfiguracaoAvaliacao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Bean responsável pelas operações de consulta referente a configuração de avaliação
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class ConfiguracaoAvaliacaoMBean extends SucupiraMBean<ConfiguracaoAvaliacao> {

	public static final String FORM  = "/avaliacao/configuracaoAvaliacao/formCadastro.xhtml";
	
	public static final String LISTAGEM  = "/avaliacao/configuracaoAvaliacao/formListagem.xhtml";
	
	/** Responsável pelas execuções de regra de negócio de cadastro */
	@EJB
	private ProcessadorSucupira processador;
	
	/** Responsável pelas consultas referentes a configuração de avaliação */
	@Inject
	private ConfiguracaoAvaliacaoDao dao;
	
	/** Indica se a consulta é pelo nome */
	private boolean checkNome;
	
	/** Indica se a consulta pela descrição */
	private boolean checkDescricao;
	
	/** Indica o nome de configuração de avaliação */
	private String nome;
	
	/** Indica a descrição referente a configuração de avaliação */
	private String descricao;
	
	/** Indica as configurações */
	private List<ConfiguracaoAvaliacao> configuracoes;
	
	/**
	 * Construtor
	 */
	public ConfiguracaoAvaliacaoMBean() {
	}
	
	/**
	 * Inicializa os dados
	 */
	public void reset(){
		
		obj = new ConfiguracaoAvaliacao();
		checkNome = false;
		checkDescricao = false;
		
		nome = new String();
		descricao = new String();
		
		configuracoes = new ArrayList<ConfiguracaoAvaliacao>();
		
	}
	
	/**
	 * Método responsável pela inicialização de cadastro
	 * 
	 * @return
	 */
	public String iniciarCadastro(){
		
		reset();
		
		return FORM;
	}
	
	/**
	 * Método responsável por inicializar a listage
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarListagem() throws Exception{
		
		reset();
		
		return consultar();
	}
	
	/**
	 * Responsável por verificar os campos obrigatórios
	 * 
	 * @return
	 */
	private boolean validate(){
		
		ListaMensagens listaMensagens = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", listaMensagens);
		ValidatorUtil.validateRequired(obj.getValor(), "Valor", listaMensagens);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Descrição", listaMensagens);

		
		addMensagens(listaMensagens);
		
		return listaMensagens.isEmpty();
		
	}
	
	/**
	 * Método responsável por verificar os campos obrigatórios na consulta
	 * 
	 * @return
	 */
	private boolean validaBusca(){
		
		ListaMensagens listaMensagens = new ListaMensagens();
		
		if(checkNome){
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", listaMensagens);
		}
		
		if(checkDescricao){
			ValidatorUtil.validateRequiredFiltroBusca(descricao, "Descrição", listaMensagens);
		}
		
		addMensagens(listaMensagens);
		
		return listaMensagens.isEmpty();
		
	}
	
	/**
	 * Responsável por realizar a operação de cadastro
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		
		if(!validate()){
			return null;
		}
		
		obj.setDhUltimaAlteracao(new Date());
		obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getNome());
		
		processador.saveOrUpdate(obj);
		
		if(obj.getId() == 0 )
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Configuração de Avaliação");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Configuração de Avaliação");

		ParametroAvaliacaoHelper.getInstance().resetCache();
		
		obj = new ConfiguracaoAvaliacao();
		
		return consultar();
	}
	
	/**
	 * Método responsável pela ativação ou desativação de configuração de avaliação
	 * 
	 * @param configuracao
	 * @throws DAOException
	 */
	public void ativarOuDesativar(ConfiguracaoAvaliacao configuracao) throws DAOException{
		
		configuracao = dao.findByPrimaryKey(configuracao);
		
		if(ValidatorUtil.isEmpty(configuracao)){
			addMensagemErro("erro");
			return;
		}

		configuracoes.remove(configuracao);
		
		if(configuracao.isAtivo()){
			configuracao.setAtivo(false);
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Configuração de Avaliação");
		}
		else{
			configuracao.setAtivo(true);
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO,"Configuração de Avaliação");
		}
		
		processador.update(configuracao);
		configuracoes.add(configuracao);
		Collections.sort(configuracoes);
		
		ParametroAvaliacaoHelper.getInstance().resetCache();
		
	}
	
	/**
	 * Responsável pela alteração de configuração de avaliação
	 * 
	 * @param configuracao
	 * @return
	 * @throws DAOException
	 */
	public String alterar(ConfiguracaoAvaliacao configuracao) throws DAOException{
		
		obj = configuracao;
		return FORM;
	}
	
	/**
	 * Método responsável pela operação de consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{
		
		if(!validaBusca()){
			return null;
		}
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(configuracoes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return redirect(LISTAGEM);
		
	}

	@Override
	public void carregarDadosListagem() throws Exception {

		configuracoes = dao.findConfiguracaoAvaliacao(checkNome ? nome : null,
				  checkDescricao ? descricao : null,
				  getPaginacao());

	}
	
	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckDescricao() {
		return checkDescricao;
	}

	public void setCheckDescricao(boolean checkDescricao) {
		this.checkDescricao = checkDescricao;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public List<ConfiguracaoAvaliacao> getConfiguracoes() {
		return configuracoes;
	}

	public void setConfiguracoes(List<ConfiguracaoAvaliacao> configuracoes) {
		this.configuracoes = configuracoes;
	}
}
