package br.gov.capes.sucupira.coletaonline.jsf;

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
import br.gov.capes.sucupira.coletaonline.dominio.TipoBolsa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTipoBolsa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla o tipo de bolsa
 * 
 * @author Jusabe Samuel
 *
 */
@Named("tipoBolsaMBean")
@SessionScoped
public class TipoBolsaMBean extends SucupiraMBean<TipoBolsa>{

	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/coleta_online/tipoBolsa/formTipoBolsa";
	
	public final static String LISTAGEM = "/coleta_online/tipoBolsa/listaTipoBolsa";
	
	/** Representa as validações de regra referentes ao tipo de bolsa */
	@EJB
	private ProcessadorTipoBolsa processadorTipoBolsa;
	
	/** Lista os tipo de Bolsa */
	private List<TipoBolsa> tiposBolsas;
	
	/**
	 * Construtor padrão
	 */
	public TipoBolsaMBean(){
		init();
	}
	
	public String init(){
		obj = new TipoBolsa();
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por iniciar as operações de cadastro de tipo de bolsa
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("coletaOnline.tipoBolsa.gerenciar");
		
		return init();
	}
	
	/**
	 * Responsável por iniciar a alteração de tipo de bolsa
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("coletaOnline.tipoBolsa.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pela listagem de tipos de bolsas
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao("coletaOnline.tipoBolsa.gerenciar");
		
		reset();
		tiposBolsas = getGenericDao().findAll(TipoBolsa.class);
		
		model = new ListDataModel<TipoBolsa>(tiposBolsas);
				
		return LISTAGEM;
		
	}
	
	/**
	 * Limpa os campos de dados de tipos de bolsas
	 */
	private void reset() {
		tiposBolsas = new ArrayList<TipoBolsa>();
		model = new ListDataModel<TipoBolsa>(tiposBolsas);
	}

	/**
	 * Método responsável por salvar os dados de cadastro do tipo de bolsa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String salvar() throws DAOException{
		checkTransacao("coletaOnline.tipoBolsa.gerenciar");
		
		if(!validate())
			return null;
	
		obj.setAtivo(true);
		processadorTipoBolsa.salvarTipoBolsa(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de bolsa");
		
		return cancelar();
	}
	
	public String cancelar(){
		return INDEX;
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Nome", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Realiza a ativação ou desativação de um Tipo de Bolsa
	 *  
	 * @throws DAOException 
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao("coletaOnline.tipoBolsa.gerenciar");
		
		obj = model.getRowData();
		
		if(obj.isAtivo())
			obj.setAtivo(false);
		else
			obj.setAtivo(true);
		
		processadorTipoBolsa.alterarTipoBolsa(obj);
		
		if(obj.isAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Tipo de bolsa");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de bolsa");
	}
}
