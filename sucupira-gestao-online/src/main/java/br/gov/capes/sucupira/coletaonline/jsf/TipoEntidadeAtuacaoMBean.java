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
import br.gov.capes.sucupira.coletaonline.dao.TipoEntidadeAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoEntidadeAtuacao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTipoEntidadeAtuacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * ManagedBean que controlao tipo deentidade de atuação
 * 
 * @author Rafael Amorim
 *
 */

@Named("tipoEntidadeAtuacaoMBean")
@SessionScoped
public class TipoEntidadeAtuacaoMBean extends SucupiraMBean<TipoEntidadeAtuacao>{
	
	private static final String TRANSACAO = "coletaOnline.tipoEntidadeAtuacao.gerenciar";
	
	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/coleta_online/tipoEntidadeAtuacao/formTipoEntidadeAtuacao";
	
	private final static String LISTAGEM = "/coleta_online/tipoEntidadeAtuacao/listaTipoEntidadeAtuacao";
	
	
	private String nomeAntigo;
	
	private String novoNome;
	
	/** Variável que representa o tipo de entidade de atuação */
	private TipoEntidadeAtuacao tipoEntidadeAtuacao;
	
	/** Variável que representa a lista de tipos de entidade de atuação encontrados */
	private List<TipoEntidadeAtuacao> tiposEntidadeAtuacao;
	
	/** Responsável por realizar as validações de regra referente ao tipo de entidade de atuação */
	@EJB
	private ProcessadorTipoEntidadeAtuacao processadorTipoEntidadeAtuacao;
	
	/**
	 * Construtor padrão
	 */
	public void init(){
		obj = new TipoEntidadeAtuacao();
		tiposEntidadeAtuacao = new ArrayList<TipoEntidadeAtuacao>();
	}
	
	/**
	 * Limpa os dados 
	 */
	public void reset(){
		
	}
	
	/**
	 * Método responsável por iniciar a operação de cadastro de tipo de entidade de atuação
	 * 
	 * @return
	 */
	public String preCadastrar(){
		init();
		return CADASTRO;
	}
	
	/**
	 * Método responsável por iniciar a alteração de tipo de entidade de atuação
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		obj = model.getRowData();
		
		nomeAntigo = obj.getNmTipoEntidade();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pela listagem de tipos de entidade de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		init();
		tiposEntidadeAtuacao = getGenericDao().findAll(TipoEntidadeAtuacao.class);
		
		model = new ListDataModel<TipoEntidadeAtuacao>(tiposEntidadeAtuacao);
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pelo cadastro de tipo de entidade de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		if (!validate())
			return null;
		
		obj.setDhUltimaAlteracao(new Date());
		obj.setInAtivo(true);
		
		processadorTipoEntidadeAtuacao.salvar(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de Entidade de Atuação");
		finalizarOperacao();
		
		return INDEX;
	}
	
	/**
	 * Método responsável pela visualização dos dados de tipo de entidade de atuação
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idTipoEntidade = getParameterInt("idTipoEntidadeAtuacao");
		
		obj = getGenericDao().findByPrimaryKey(TipoEntidadeAtuacao.class, idTipoEntidade);
	}
	
	/**
	 * Método responsável pela alteração de tipos de entidade de atuação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if (!validate())
			return null;
		
		processadorTipoEntidadeAtuacao.alterar(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo de Entidade de Atuação");
		
		nomeAntigo = "";
		
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por realizar a remoção de tipos de entidade de atuação
	 * 
	 * @throws DAOException
	 */
	public void remover() throws DAOException{
		checkTransacao(TRANSACAO);
		
		obj = model.getRowData();
		
		boolean emUso = getDao(TipoEntidadeAtuacaoDao.class).existeReferencia(obj.getId());
		if (emUso){
			addMensagemErro("Não é possível realizar a remoção, pois há referência(s) de Entidade(s) associado(s) a este Tipo de Entidade.");
			return;
		} else {
			processadorTipoEntidadeAtuacao.remover(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Tipo de Entidade de Atuação");
		}
		
		listar();
		
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNmTipoEntidade(), "Tipo de Entidade de Atuação", lista);
		
		boolean existeNome = getDao(TipoEntidadeAtuacaoDao.class).existeEntidadePorNome(obj.getNmTipoEntidade());
		if(existeNome && (nomeAntigo == null || !obj.getNmTipoEntidade().equals(nomeAntigo)))
			lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Tipo de Entidade de Atuação");
		
		addMensagens(lista);
		
		if (lista.isEmpty())
			return true;
		return false;
	}

	/**
	 * Realiza a ativação ou desativação de um Tipo de Entidade de Atuação
	 *  
	 * @throws DAOException 
	 */
	public void ativarDesativar() throws DAOException{
		obj = model.getRowData();
		obj.setInAtivo(!obj.isInAtivo());
		
		processadorTipoEntidadeAtuacao.alterar(obj);
		
		if (obj.isInAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Tipo de Entidade de Atuação");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de Entidade de Atuação");
	}
	
	public String getNomeAntigo() {
		return nomeAntigo;
	}

	public void setNomeAntigo(String nomeAntigo) {
		this.nomeAntigo = nomeAntigo;
	}

	public String getNovoNome() {
		return novoNome;
	}

	public void setNovoNome(String novoNome) {
		this.novoNome = novoNome;
	}

	public TipoEntidadeAtuacao getTipoEntidadeAtuacao() {
		return tipoEntidadeAtuacao;
	}

	public void setTipoEntidadeAtuacao(TipoEntidadeAtuacao tipoEntidadeAtuacao) {
		this.tipoEntidadeAtuacao = tipoEntidadeAtuacao;
	}

	public List<TipoEntidadeAtuacao> getTiposEntidadeAtuacao() {
		return tiposEntidadeAtuacao;
	}

	public void setTiposEntidadeAtuacao(
			List<TipoEntidadeAtuacao> tiposEntidadeAtuacao) {
		this.tiposEntidadeAtuacao = tiposEntidadeAtuacao;
	}
}
