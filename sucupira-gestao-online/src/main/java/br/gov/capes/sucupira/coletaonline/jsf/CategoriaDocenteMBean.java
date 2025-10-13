package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCategoriaDocente;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar a categoria do Docente
 * 
 * @author Thiago Adelino
 *
 */
@Named("categoriaDocenteMBean")
@SessionScoped
public class CategoriaDocenteMBean extends SucupiraMBean<CategoriaDocente>{
		
	private static final String INDEX = "../index.xhtml";
	
	private static final String CADASTRO = "/coleta_online/categoriaDocente/formCategoriaDocente";
	
	private final static String LISTAGEM = "/coleta_online/categoriaDocente/listaCategoriaDocente";
	
	/** Representa as validações de regra do negócio que envolve Docente */
	@EJB
	private ProcessadorCategoriaDocente processadorCategoriaDocente;

	/** Representa uma lista de categoria de Docente */
	private List<CategoriaDocente> categoriasDocentes;
	
	private String nomeAntigo;
	
	/**
	 * Construtor padrão
	 */
	public CategoriaDocenteMBean(){
		init();
	}

	public String init(){
		obj = new CategoriaDocente();
		nomeAntigo = obj.getDenominacao();
		return CADASTRO;
	}
	
	/**
	 * Método responsável por inicializar a operação de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		iniciarOperacao();
		return init();
	}
	
	/**
	 * Método responsável por inicializar a operação de alteração
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		nomeAntigo = obj.getDenominacao();
		
		return CADASTRO;
	}
	
	/**
	 * Edita a categoria Docente
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validateAlterar())
			return null;
		
		processadorCategoriaDocente.alterarCategoriaDocente(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Categoria do Docente");
		
		nomeAntigo = "";
		
		finalizarOperacao();
		
		return listar();
	}
	
	/**
	 * Método reponsável por realizar a visualização das informações do Docente
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idCategoriaDocente = getParameterLong("idCategoriaDocente");
		
		obj = getGenericDao().findByPrimaryKey(CategoriaDocente.class, idCategoriaDocente);
	}
	
	/**
	 * Método que realiza o cancelamento da alteração
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Método realiza o redirecionamento para a página de listagem
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		
		reset();
		categoriasDocentes = getGenericDao().findAll(CategoriaDocente.class);
		
		model = new ListDataModel<CategoriaDocente>(categoriasDocentes);
				
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela limpeza dos dados
	 */
	private void reset() {
		categoriasDocentes = new ArrayList<CategoriaDocente>();
		model = new ListDataModel<CategoriaDocente>(categoriasDocentes);
	}

	/**
	 * Salva os campos de dados da categoria Docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String salvar() throws DAOException{
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validate())
			return null;
	
		obj.setDataInicio(new Date());
		processadorCategoriaDocente.save(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Categoria do Docente");
		
		finalizarOperacao();
		
		return INDEX;
	}
	
	/**
	 * Verifica a validação dos campos de dados da categoria Docente
	 * 
	 * @return
	 */
	public boolean validateAlterar(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Categoria do Docente", lista);
		
		if(!obj.getDenominacao().trim().equals("") && nomeAntigo != null){
			if(!nomeAntigo.trim().equals(obj.getDenominacao().trim())){
				if(getDao(CategoriaDocenteDao.class).existeCategoriaAtivaByName(obj.getDenominacao()))
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Categoria do docente");
			}
		}

		if(obj.getDescricao().replaceAll("\\n|\\r", "").length()>4000)
		lista.addErro("Descrição não pode ter mais que 4000 caracteres.");
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Método responsável pela validação dos campos de dados
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!obj.getDenominacao().trim().equals("")){
			if(getDao(CategoriaDocenteDao.class).existeCategoriaAtivaByName(obj.getDenominacao()))
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Categoria do docente");
		}else
			ValidatorUtil.validateRequired(obj.getDenominacao(), "Categoria do Docente", lista);
		
		if(obj.getDescricao().replaceAll("\\n|\\r", "").length()>4000)
			ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Realiza a ativação ou desativação de uma Categoria Docente
	 *  
	 * @throws DAOException 
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao("coletaOnline.categoriaDocente.gerenciar");
		
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processadorCategoriaDocente.alterarCategoriaDocente(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Categoria do Docente");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Categoria do Docente");
	}
	
	public List<CategoriaDocente> getCategoriasDocentes() {
		return categoriasDocentes;
	}

	public void setCategoriasDocentes(List<CategoriaDocente> categoriasDocentes) {
		this.categoriasDocentes = categoriasDocentes;
	}
	
	/**
	 * Retorna as categorias de docente ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboCategoriaDocenteAtivo() throws Exception{
		return toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
	}
	
	/**
	 * Retorna todas as categorias de docente
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getAllComboCategoriaDocente() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(CategoriaDocente.class), "id", "denominacao");
	}
}
