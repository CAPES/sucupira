package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dao.ParametroDao;
import br.gov.capes.sucupira.indicadores.dominio.ParametroInd;
import br.gov.capes.sucupira.indicadores.dominio.TipoParametro;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorParametro;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ParametroMBean extends SucupiraMBean<ParametroInd> {
	
	private static final String TRANSACAO = "indicadores_manutencaoParametrosIndicadores_gerenciar";
	
	private static final String LISTAGEM = "/indicadores/parametro/listaParametro";
	
	private static final String CADASTRAR = "/indicadores/parametro/formParametro";
	
	// Nome do parametro usado na consulta
	private String nome;
		
	// URL do parametro usado na consulta
	private String url;
	
	// Lista de parametros encontrados na consulta
	private List<ParametroInd> parametros;
	
	// Checks utilizados na consulta
	private boolean checkNome, checkUrl;
	
	@EJB
	private ProcessadorParametro processador;
	
	@Inject
	private ParametroDao dao;
	
	/**
	 * Construtor
	 */
	public ParametroMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados
	 */
	public void reset(){
		
		nome = "";
		url = "";
		checkNome = false;
		checkUrl = false;
		parametros = new ArrayList<ParametroInd>();
		
		obj = new ParametroInd();
		
	}
	
	/**
	 * Entra no caso de uso de cadastrar
	 * 
	 * @return
	 */
	public String iniciarCadastro(){
		checkTransacao(TRANSACAO);
		reset();
		
		return CADASTRAR;
	}
	
	/**
	 * Cadastra um novo parâmetro
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
		
		if (!validate())
			return null;
		
		obj.setAtivo(true);
		obj.setTipoParametro(new TipoParametro(TipoParametro.TEXTO));
		processador.cadastrar(obj);
		addMensagemInformacao("Parâmetro cadastrado com sucesso!");
		
		return iniciarConsulta();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(obj.getUrl(), "Nome na URL", erros);
		
		if (obj.getUrl().contains(" "))
			erros.addErro("O Nome na URL não pode conter espaço em branco");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	public String consultar(){
		checkTransacao(TRANSACAO);
		
		if (!validateConsulta())
			return null;
		
		String nomeConsulta = null;
		String urlConsulta = null;
		
		if (checkNome)
			nomeConsulta = nome;
		if (checkUrl)
			urlConsulta = url;
		
		parametros = dao.findGeral(nomeConsulta, urlConsulta);
		if (parametros.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	public String iniciarConsulta(){
		checkTransacao(TRANSACAO);
		reset();
		
		return LISTAGEM;
	}
	
	
	/**
	 * Verifica se os campos selecionados para a consulta foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		erros = new ListaMensagens();
		
		if (checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", erros);
		
		if (checkUrl)
			ValidatorUtil.validateRequiredFiltroBusca(url, "Nome na URL", erros);
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Remove um parâmetro
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String remover(ParametroInd p) throws DAOException, NegocioException{
		
		obj = dao.findByPrimaryKey(p);
		processador.remover(obj);
		addMensagemInformacao("Parâmetro removido com sucesso!");
		
		return consultar();
	}
	
	/**
	 * Entra no caso de uso de alterar um parâmetro
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar(ParametroInd p) throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		
		obj = dao.findByPrimaryKey(p);
		
		return CADASTRAR;
	}
	
	/**
	 * Altera um parâmetro
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String alterar() throws DAOException, NegocioException{
		
		if (!validate())
			return null;
		
		processador.alterar(obj);
		addMensagemInformacao("Parâmetro alterado com sucesso!");
				
		return LISTAGEM;
	}
	
	/**
	 * Volta para a tela de listagem
	 * @return
	 */
	public String voltarListagem(){
		
		reset();
		
		return LISTAGEM;
	}
	
	/**
	 * Cancela o cadastro de um parametro
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	/**
	 * visualiza dados do parâmetro
	 * @param p
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar() throws DAOException{
		
		long idParametro = getParameterLong("id_parametro");
		obj = dao.findByPrimaryKey(ParametroInd.class, idParametro);
		
		return null;
		
	}

	// ===============================================
	// GETTERS & SETTERS =============================
	// ===============================================
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public List<ParametroInd> getParametros() {
		return parametros;
	}

	public void setParametros(List<ParametroInd> parametros) {
		this.parametros = parametros;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckUrl() {
		return checkUrl;
	}

	public void setCheckUrl(boolean checkUrl) {
		this.checkUrl = checkUrl;
	}
	
	public List<ParametroInd> getParametrosPreDefinidos() {
		List<ParametroInd> lista = new ArrayList<ParametroInd>();
		
		for (ParametroInd p : parametros){
			if (p.getTipoParametro().getId() != TipoParametro.TEXTO)
				lista.add(p);
		}
		
		return lista;
	}
	
	public List<ParametroInd> getParametrosCriados() {
		List<ParametroInd> lista = new ArrayList<ParametroInd>();
		
		for (ParametroInd p : parametros){
			if (p.getTipoParametro().getId() == TipoParametro.TEXTO)
				lista.add(p);
		}
		
		return lista;
	}
	

}
