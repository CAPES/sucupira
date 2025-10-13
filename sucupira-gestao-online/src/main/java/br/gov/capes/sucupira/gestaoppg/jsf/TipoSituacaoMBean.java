package br.gov.capes.sucupira.gestaoppg.jsf;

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
import br.gov.capes.sucupira.gestaoppg.dao.TipoSituacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoSituacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar operações que envolvem o tipo da situação
 * 
 * @author Jusabe Samuel
 *
 */
@Named("tipoSituacaoMBean")
@SessionScoped
public class TipoSituacaoMBean extends SucupiraMBean<TipoSituacao>{
	
	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/gestaoppg/tipoSituacao/formTipoSituacao";
	
	private final static String LISTAGEM = "/gestaoppg/tipoSituacao/listaTipoSituacao";
	
	/** Realiza as operações de persistência referente ao tipo de situação */
	@EJB
	private ProcessadorTipoSituacao processadorTipoSituacao;
	
	/** Lista os tipo de situações que um programa pode assumir */
	private List<TipoSituacao> tiposSituacoes;
	
	/** Indica se a consulta é feita pela denominação */
	private boolean checkDenominacao;
	
	/** Consulta feita pela denominação */
	private String consultaDenominacao;
	
	/**
	 * Construtor padrão
	 */
	public TipoSituacaoMBean(){
		init();
	}
	
	public void init(){
		obj = new TipoSituacao();
	}
	
	/**
	 * Responsável pelo início de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		init();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pela listagem do tipo de situações
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		reset();
		tiposSituacoes = getGenericDao().findAll(TipoSituacao.class);
		
		model = new ListDataModel<TipoSituacao>(tiposSituacoes);
				
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela consulta de tipos de situação
	 * 
	 * @throws DAOException
	 */
	public void consultar() throws DAOException{
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		reset();
		if(checkDenominacao){
			tiposSituacoes = getDao(TipoSituacaoDao.class).consultarPeloNome(consultaDenominacao);
		}else{
			tiposSituacoes = getGenericDao().findAll(TipoSituacao.class);
		}
		if(tiposSituacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		model = new ListDataModel<TipoSituacao>(tiposSituacoes);
	}
	
	/**
	 * Método responsável por limpar a consulta
	 */
	public void reset(){
		tiposSituacoes = new ArrayList<TipoSituacao>();
		
		model = new ListDataModel<TipoSituacao>(tiposSituacoes);
	}

	public String cancelar(){
		return INDEX;
	}
	
	/**
	 * 
	 * @return
	 */
	public String exibirFinalidadeView(){
		String retorno = "";
		
		if(obj.getFinalidade() == 'A'){
			retorno = "Ambos";
		}else if(obj.getFinalidade() == 'C'){
			retorno = "Curso";
		}else
			retorno = "Programa";
	
		return retorno;
	}
	
	/**
	 * Exibe a finalidade do tipo de situação
	 * 
	 * @return
	 */
	public String exibirFinalidade(){
		String retorno = "";
		
		obj = model.getRowData();
		
		if(obj.getFinalidade() == 'A'){
			retorno = "Ambos";
		}else if(obj.getFinalidade() == 'C'){
			retorno = "Curso";
		}else
			retorno = "Programa";
	
		return retorno;
	}
	
	/**
	 * Inicia a alteração do tipo de situação do curso programa
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Altera o tipo de situação do curso programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() {
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		try {
			if(!validate())
				return null;
			
				processadorTipoSituacao.alterarTipoSituacao(obj);
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo Situação");
			
			finalizarOperacao();
			
			return LISTAGEM;
		} catch (DAOException e) {
			
		}
		
		return "";
	}
	
	/**
	 * Remove um tipo de situação de programa
	 * 
	 * @return
	 */
	public String remover(){
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		try {
			processadorTipoSituacao.removerTipoSituacao(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Tipo Situação");
			
			
			
			return listar();
		} catch (DAOException e) {
			
		}
		return "";
	}
	
	/**
	 * Realiza a ativação ou desativação de uma tipo Área Conhecimento
	 *  
	 * @throws DAOException 
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processadorTipoSituacao.alterarTipoSituacao(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Tipo de Situação");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de Situação");
		
	}
	
	/**
	 * Método responsável pela visualização do tipo de situação
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idTipoSituacao = getParameterLong("idTipoSituacao");
		
		obj = getGenericDao().findByPrimaryKey(TipoSituacao.class, idTipoSituacao);
	}
	
	/**
	 * Método responsável pelo cadastro do tipo de situação do curso programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		checkTransacao("gestaoppg.tipoSituacao.gerenciar");
		
		try {
			if(!validate())
				return null;
		
			processadorTipoSituacao.salvarTipoSituacao(obj);
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo Situação Curso Programa");
		} catch (DAOException e) {
			throw new Exception();
		}
		
		return cancelar();
	}
	
	/**
	 * Valida os dados do tipo de situação
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Tipo de Situação", lista);
		ValidatorUtil.validateRequired(obj.getPeso(), "Peso", lista);
		ValidatorUtil.validateRequired(obj.getDataInicio(), "Data Início", lista);
		
		
		if(obj.getFinalidade() == 'X'){
			lista.addErro("Finalidade : Campo de preenchimento obrigatório."); 
		}
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}

	public List<TipoSituacao> getTiposSituacoes() {
		return tiposSituacoes;
	}

	public void setTiposSituacoes(List<TipoSituacao> tiposSituacoes) {
		this.tiposSituacoes = tiposSituacoes;
	}

	public boolean isCheckDenominacao() {
		return checkDenominacao;
	}

	public void setCheckDenominacao(boolean checkDenominacao) {
		this.checkDenominacao = checkDenominacao;
	}

	public String getConsultaDenominacao() {
		return consultaDenominacao;
	}

	public void setConsultaDenominacao(String consultaDenominacao) {
		this.consultaDenominacao = consultaDenominacao;
	}
	
	
}
