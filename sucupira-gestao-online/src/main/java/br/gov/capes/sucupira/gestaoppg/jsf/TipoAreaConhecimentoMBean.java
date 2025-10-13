package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.TipoAreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoAreaConhecimento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar operações que envolvem o tipo de área de conhecimento
 * 
 * @author Jusabe Samuel
 *
 */
@Named("tipoAreaConhecimentoMBean")
@SessionScoped
public class TipoAreaConhecimentoMBean extends SucupiraMBean<TipoAreaConhecimento>{

	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/gestaoppg/tipoAreaConhecimento/formTipoAreaConhecimento";
	
	private final static String LISTAGEM = "/gestaoppg/tipoAreaConhecimento/listaTipoAreaConhecimento";
	
	/** Realiza as operações de persistência referentes ao tipo de área
	 * de conhecimento */
	@EJB
	private ProcessadorTipoAreaConhecimento processadorTipoAreaConhecimento;
	
	/** Indica uma lista de áreas de conhecimento */
	private List<TipoAreaConhecimento> tipoAreasConhecimentos;
	
	/** Indica se a consulta é filtrada pela denominação */
	private boolean checkDenominacao;
	
	/** Indica consulta feita pela denominação */
	private String consultaDenominacao;
	
	/**
	 * Construtor padrão
	 */
	public TipoAreaConhecimentoMBean(){
		init();
	}
	
	public void init(){
		obj = new TipoAreaConhecimento();
	}
	
	/**
	 * Método responsável pelo início da ação de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		init();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pela listagem das áreas de conhecimento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		reset();
		tipoAreasConhecimentos = getGenericDao().findAll(TipoAreaConhecimento.class);
		
		model = new ListDataModel<TipoAreaConhecimento>(tipoAreasConhecimentos);
				
		return LISTAGEM;
	}
	
	/**
	 * Realiza a consulta das áreas de conhecimento
	 * 
	 * @throws DAOException
	 */
	public void consultar() throws DAOException{
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		reset();
		if(checkDenominacao){
			tipoAreasConhecimentos = getDao(TipoAreaConhecimentoDao.class).consultarPeloNome(consultaDenominacao);
		}else{
			tipoAreasConhecimentos = getGenericDao().findAll(TipoAreaConhecimento.class);
		}
		if(tipoAreasConhecimentos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				
		model = new ListDataModel<TipoAreaConhecimento>(tipoAreasConhecimentos);
	}
	
	/**
	 * Limpa a listagem dos tipos de área do conhecimento
	 */
	public void reset(){
		tipoAreasConhecimentos = new ArrayList<TipoAreaConhecimento>();
		
		model = new ListDataModel<TipoAreaConhecimento>(tipoAreasConhecimentos);
	}
	
	public String cancelar(){
		return INDEX;
	}
	
	/**
	 * Método responsável pelo início do cadastro do tipo de área de conhecimento
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável por alterar o tipo de situação curso programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException {
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		if(!validate())
			return null;
		
		processadorTipoAreaConhecimento.alterarTipoAreaConhecimento(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo Área Conhecimento");
		
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Remove um tipo de área de conhecimento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String remover() throws DAOException{
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		processadorTipoAreaConhecimento.removerTipoAreaConhecimento(obj);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Tipo Área Conhecimento");

		return listar();
	}
	
	/**
	 * Método responsável pela visualização do tipo de área de conhecimento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idTipoAreaConhecimento = getParameterLong("idTipoAreaConhecimento");
		
		obj = getGenericDao().findByPrimaryKey(TipoAreaConhecimento.class, idTipoAreaConhecimento);
	}
	
	/**
	 * Método responsável pelo cadastro do tipo de área de conhecimento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		checkTransacao("gestaoppg.tipoAreaConhecimento.gerenciar");
		
		if(!validate())
			return null;
	
		processadorTipoAreaConhecimento.salvarTipoAreaConhecimento(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo Área Conhecimento");
		
		return cancelar();
	}
	
	/**
	 * Valida os campos do tipo de área de conhecimento
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Tipo de Área Conhecimento", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}

	public List<TipoAreaConhecimento> getTipoAreasConhecimentos() {
		return tipoAreasConhecimentos;
	}

	public void setTipoAreasConhecimentos(
			List<TipoAreaConhecimento> tipoAreasConhecimentos) {
		this.tipoAreasConhecimentos = tipoAreasConhecimentos;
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
