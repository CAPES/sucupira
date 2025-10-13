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
import br.gov.capes.sucupira.coletaonline.dao.NaturezaProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorNaturezaProjeto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla a natureza do projeto
 * 
 * @author Thalisson Muriel
 *
 */
@Named("naturezaProjetoMBean")
@SessionScoped
public class NaturezaProjetoMBean extends SucupiraMBean<NaturezaProjeto>{
	
	private static final String INDEX = "/coleta_online/index";
	
	private static final String CADASTRO = "/coleta_online/naturezaProjeto/formNaturezaProjeto";

	private final static String LISTAGEM = "/coleta_online/naturezaProjeto/listaNaturezaProjeto";
	
	/** Representa uma lista de naturezas de projeto */
	private List<NaturezaProjeto> naturezasProjeto;
	
	/** Realiza as validações de regra referentes a natureza de projeto */
	@EJB
	private ProcessadorNaturezaProjeto processador;
	
	private void init(){
		obj = new NaturezaProjeto();
	}
	
	/**
	 * Limpa os dados de natureza de projeto no cadastro
	 */
	private void reset(){
		naturezasProjeto = new ArrayList<NaturezaProjeto>();
		model = new ListDataModel<NaturezaProjeto>(naturezasProjeto);
	}
	
	/**
	 * Responsável por carregar os dados de natureza de projeto para o cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Método responsável por realizar o cadastro de natureza de projeto 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			processador.salvar(obj);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Natureza de Projeto");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Método responsável pela alteração de natureza de projeto
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String alterar() throws DAOException, NegocioException{
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			processador.alterar(obj);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Natureza de Projeto");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return LISTAGEM;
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
	 * Método responsável por carregar os dados para a alteração
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Valida os campos de dados para cadastro
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Natureza de Projeto", lista);
		
		if(obj.getDescricao().replaceAll("\\n|\\r", "").length() > 4000)
			ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);


		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável em redirecionar para listagem
	 * 
	 * @return
	 */
	public String irParaListar(){
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por preencher os dados da listagem
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void preencherListagem() throws DAOException, ConfiguracaoAmbienteException{
		reset();
		
		naturezasProjeto = getDao(NaturezaProjetoDao.class).findAll(NaturezaProjeto.class);
		model = new ListDataModel<NaturezaProjeto>(naturezasProjeto);
	}
	
	/**
	 * Método responsável pela visualização de natureza de projeto
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		long idNaturezaProjeto = getParameterLong("idNaturezaProjeto");
		
		obj = getGenericDao().findByPrimaryKey(NaturezaProjeto.class, idNaturezaProjeto);
	}
	
	/**
	 * Ativa ou Desativa uma natureza de projeto
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao("coletaOnline.naturezaProjeto.gerenciar");
		
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processador.ativarDesativar(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Natureza de Projeto");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Natureza de Projeto");
	}

	public List<NaturezaProjeto> getNaturezasProjeto() {
		return naturezasProjeto;
	}

	public void setNaturezasProjeto(List<NaturezaProjeto> naturezasProjeto) {
		this.naturezasProjeto = naturezasProjeto;
	}
	
	
}
