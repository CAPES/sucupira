package br.gov.capes.sucupirabase.seguranca.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISociedadeCientificaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TipoPapelPessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;

/**
 * MBean responsável por centralizar as ações referentes a autenticação de um usuário
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class LogarComoMBean extends AbstractSucupiraMBean{

	public static final String FORM = "/adm/logar_como/form";
	public static final String FORM_FILTROS = "/adm/logar_como/formFiltros";
	public static final String MENU_ADM = "/adm/index";
	
	/** Responsável pelo login do usuário */
	private String login;
	
	private String nome;
	
	/** Representa o id da Área de Avaliação*/
	private long idAreaAvaliacao;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	private List<PessoaFisica> resultadoConsulta;
	
	/** Representa uma lista de programas e categorias docente */
	private List<SelectItem> programas;
	private List<SelectItem> sociedades;
	
	private List<SelectItem> areasAvaliacao;
	
	private List<SelectItem> listaTipoPapel;
	
	private ProgramaAdapter programa;
		
	private boolean checkFiltros;
	/** Responsável pela autenticação do usuário */
	@Inject
	private LoginMBean loginMBean;
	
	@Inject
	private ISociedadeCientificaDao sociedadeCientificaDao;
	
	/** Responsável pelo serviço de autenticação */
	@EJB
	private ProcessadorLogon processador;
	
	/** Variáveis utilizadas para determinar filtros para consulta*/
	
	private long idSelecionado;
	private Long idUsuarioSelecionado;
	private long idTipoPapel;
	private long idSociedade;
	
	private boolean checkIes;
	private boolean checkArea;
	private boolean checkPapel;
	private boolean checkNome;
	private boolean checkPrograma;
	private boolean checkSociedade;
	
	private boolean exibeIes;
	private boolean exibeArea;
	private boolean exibePrograma;
	private boolean exibeSociedade;
	
	private PessoaFisica usuarioSelecionado;
	
	@PostConstruct
	private void init() throws NegocioException, IOException {
		if (isExisteParametro("acao")) {
			String acao = getParameter("acao");
			if (acao.equalsIgnoreCase("logout")) {
				logout();
				HttpServletRequest req = getCurrentRequest();
				FacesContext.getCurrentInstance().getExternalContext().redirect(req.getContextPath() + PortaisMBean.INDEX + ".jsf");
			}
		}
		Usuario usuarioALogar = getUsuarioLogado().getUsuarioLogado();
		
		if(usuarioALogar != null){
			login = getUsuarioLogado().getLogin();
		}
		
	}
	
	/**
	 * Inicia o caso de uso apenas direcionando para o FORM
	 * 
	 * @return
	 */
	public String iniciar(){
		
		return FORM;
	}
	
	/**
	 * Inicia o caso de uso apenas direcionando para o FORM
	 * 
	 * @return
	 */
	public String iniciarComFiltros(){
		reset();
		
		return FORM_FILTROS;
	}
	
	/**
	 * Método utilizado para limpar os filtros
	 */
	private void reset() {
		instituicaoEnsino = new InstituicaoEnsino();
		idAreaAvaliacao = 0;
		idTipoPapel = 0;
		idSociedade =0;
		programa = FacadeFabricaDominio.getFabricaGestao().newPrograma();
		nome = "";
		resultadoConsulta = new ArrayList<PessoaFisica>();
		listaTipoPapel = new ArrayList<SelectItem>();
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(FORM_FILTROS);
		getPaginacao().setQuantidadeRegistrosPagina(50);
		checkArea = false;
		checkIes = false;
		checkNome = false;
		checkPapel = false;
		checkPrograma = false;
		exibeIes = false;
		exibeArea = false;
		exibePrograma = false;
		exibeSociedade = false;
	}

	/**
	 * Realiza o login do usuário selecionado
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logar() throws Exception{
		
		if(ValidatorUtil.isEmpty(login)){
			addMensagemErro("Informe um login válido.");
			return FORM;
		}
		
		PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(login, TipoIdentificadorRegistrado.LOGIN);
		
		if(ValidatorUtil.isEmpty(pf)){
			addMensagemErro("O login informado não corresponde a um usuário válido.");
			return FORM;
		}
		
		try{
			UsuarioSucupira usuarioALogar = processador.realizarLogarComo(pf.getId(), getUsuarioLogado());
			
			loginMBean.realizarLoginSistema(usuarioALogar);
			return redirect(PortaisMBean.INDEX);
		}catch(NegocioException e){
			addMensagemErro(e.getMessage());
			return FORM;
		}
		
	}
	
	/**
	 * Realiza o login do usuário selecionado a partir do filtro
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logarComo(){
		if(usuarioSelecionado!=null) {
			try{
				UsuarioSucupira usuarioALogar = processador.realizarLogarComo(usuarioSelecionado.getId(), getUsuarioLogado());
				
				loginMBean.realizarLoginSistema(usuarioALogar);
				return PortaisMBean.INDEX;
			}catch(Exception e){
				addMensagemErro(e.getMessage());
				return FORM_FILTROS;
			}
		}else {
			addMensagemErro("Selecione um usuário.");
			return FORM_FILTROS;
		}
	}
	
	/**
	 * Seleciona o usuário e realiza o login
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String selecionar() throws DAOException, IOException, SQLException{
		idSelecionado = getParameterLong("id");
		if(idSelecionado!=0) {
			usuarioSelecionado = getDao(PessoaDao.class).findByPrimaryKey(PessoaFisica.class,  idSelecionado);
			return logarComo();
		}else {
			addMensagemErro("Não foi possível efetuar a operação.");
			return FORM_FILTROS;
		}
	}
	
	public void selecionaTipoPapel(ValueChangeEvent e) throws DAOException{
		Long idPapel = (Long)e.getNewValue();
		Long isIes[] = {new Long(18), new Long(45), new Long(14), new Long(262)};
		reset();
		if(idPapel != null){
			idTipoPapel = idPapel;
			exibeIes = Arrays.asList(isIes).contains(idPapel) ? true : false;
			exibeArea = idPapel == 262 ? true : false;
			exibePrograma = idTipoPapel== 14 ? true : false;
			exibeSociedade = idPapel == 305 ? true : false;
		}
		if(exibeSociedade) {
			sociedades = toSelectItens(sociedadeCientificaDao.findGeral(), "id", "nome");	
		}
		
	}
	
	public String getLabelNome() {
		if(idTipoPapel!=0) {
			if(idTipoPapel== 14) {
				return "Coordenador de Programa";
			}
			if(idTipoPapel== 262) {
				return "Coordenador de Área";
			}
			if(idTipoPapel== 18) {
				return "Consultor";
			}
			if(idTipoPapel== 21) {
				return "Gestor DAV";
			}
			if(idTipoPapel== 45) {
				return "Pro-Reitor";
			}
		}
		return "Nome";
	}
	
	/**
	 * Realiza o logout do usuário
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public String logout() throws NegocioException {
		
		Usuario usuarioALogar = getUsuarioLogado().getUsuarioLogado();
		
		if(usuarioALogar == null){
			addMensagemErro("O operação já processada.");
			return cancelar();
		}
			
		loginMBean.realizarLoginSistema((UsuarioSucupira) usuarioALogar);
		setModuloAtual(Modulo.PORTAL_MODULOS);
		
		return redirect(PortaisMBean.INDEX);
	}
	
	/**
	 * Autocomplete de instituições de ensino nacionais
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteInstituicoes(String codigoSiglaNome) throws Exception{
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findCodigoSiglaNome(codigoSiglaNome.trim(),null), "id", "codigoNomePais");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		setAreasAvaliacao(null);
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsino(instituicaoEnsino.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<ProgramaAdapter>(), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação que o usuário coordena
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException{
		if(areasAvaliacao==null) {
			areasAvaliacao = toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
		}
			
		return areasAvaliacao;
	}
	
	/**
	 * Consulta usuário a partir do filtro
	 * @throws Exception 
	 */
	public void consultar() throws Exception{
		if (ValidatorUtil.isEmpty(idTipoPapel)) {
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Tipo de Papel"));
			return;
		}
		ListaMensagens erros = new ListaMensagens();
		
		if (checkIes && ValidatorUtil.isEmpty(instituicaoEnsino.getId())) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Instituição de Ensino");
		}
		
		if (checkArea && ValidatorUtil.isEmpty(idAreaAvaliacao)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Área de avaliação");
		}
		
		if (checkPrograma && ValidatorUtil.isEmpty(programa.getId())) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa");
		}
		
		if (checkSociedade && ValidatorUtil.isEmpty(idSociedade)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Sociedade Científica");
		}
		
		if (checkNome && ValidatorUtil.isEmpty(nome)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, getLabelNome());
		}
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return;
		}
		
		resultadoConsulta = new ArrayList<PessoaFisica>();
		Map<String, Object> filtros = carregaFiltros();
		
		
		if(!filtros.isEmpty() && idTipoPapel!= 305){
			resultadoConsulta = getDao(PessoaDao.class).findByFiltros(filtros, getPaginacao());			
		}else {
			resultadoConsulta = getDao(PessoaDao.class).findSociedadeByFiltros(filtros, getPaginacao());
		}
		
		if(resultadoConsulta.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return;
		} 
		
	}
	public void carregarDadosListagem(){
		Map<String, Object> filtros = carregaFiltros();
		
		if(!filtros.isEmpty() && idTipoPapel!= 305){
			resultadoConsulta = getDao(PessoaDao.class).findByFiltros(filtros, getPaginacao());			
		}else {
			resultadoConsulta = getDao(PessoaDao.class).findSociedadeByFiltros(filtros, getPaginacao());
		}
	}
	
	private Map<String, Object> carregaFiltros(){
		Map<String, Object> filtros = new HashMap<String, Object>();
		
		filtros.put("idTipoPapel", idTipoPapel);
		
		if(isCheckIes()) 
			filtros.put("idInstituicao", instituicaoEnsino.getId());	
		
		if(isCheckArea()) 
			filtros.put("idArea", idAreaAvaliacao);
		
		if(isCheckPrograma()) 
			filtros.put("idPrograma", programa.getId());
		
		if(isCheckSociedade()) 
			filtros.put("idSociedade", idSociedade);
			
		if(isCheckNome()) 
			filtros.put("nome", nome);
		
		return filtros;
	}
	
	/**
	 * Método utilizado para voltar ao menu anterior
	 * @return
	 */
	public String cancelar() {
		finalizarOperacao();
		return MENU_ADM;
	}
	
	/**
	 * Retorna a lista de tipos papeis que serão utilizadas no caso de uso.
	 * @return
	 * @throws DAOException
	 */
	public List<SelectItem> getListaTipoPapel() throws DAOException {
			
		if(listaTipoPapel.size()==0)
			listaTipoPapel = toSelectItens(getDao(TipoPapelPessoaDao.class).findTiposPapeisLogarComo(), "id", "descricao"); 
		
		return listaTipoPapel;
	}
	
	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}
	
	public boolean isCheckFiltros() {
		return checkFiltros;
	}

	public void setCheckFiltros(boolean checkFiltros) {
		this.checkFiltros = checkFiltros;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		if(instituicaoEnsino==null) {
			instituicaoEnsino = new InstituicaoEnsino();
		}
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public ProgramaAdapter getPrograma() {
		if(programa==null)
			programa = FacadeFabricaDominio.getFabricaGestao().newPrograma();
		return programa;
	}

	public void setPrograma(ProgramaAdapter programa) {
		this.programa = programa;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public List<PessoaFisica> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(List<PessoaFisica> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}
	
	public Long getIdSelecionado() {
		return idSelecionado;
	}

	public void setIdSelecionado(Long idSelecionado) {
		this.idSelecionado = idSelecionado;
	}

	public Long getIdUsuarioSelecionado() {
		return idUsuarioSelecionado;
	}

	public void setIdUsuarioSelecionado(Long idUsuarioSelecionado) {
		this.idUsuarioSelecionado = idUsuarioSelecionado;
	}

	public PessoaFisica getUsuarioSelecionado() {
		return usuarioSelecionado;
	}

	public void setUsuarioSelecionado(PessoaFisica usuarioSelecionado) {
		this.usuarioSelecionado = usuarioSelecionado;
	}

	public void setAreasAvaliacao(List<SelectItem> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public void setIdSelecionado(long idSelecionado) {
		this.idSelecionado = idSelecionado;
	}

	public void setListaTipoPapel(List<SelectItem> listaTipoPapel) {
		this.listaTipoPapel = listaTipoPapel;
	}

	public long getIdTipoPapel() {
		return idTipoPapel;
	}

	public void setIdTipoPapel(long idTipoPapel) {
		this.idTipoPapel = idTipoPapel;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckPapel() {
		return checkPapel;
	}

	public void setCheckPapel(boolean checkPapel) {
		this.checkPapel = checkPapel;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public boolean isExibeIes() {
		return exibeIes;
	}

	public void setExibeIes(boolean exibeIes) {
		this.exibeIes = exibeIes;
	}

	public boolean isExibeArea() {
		return exibeArea;
	}

	public void setExibeArea(boolean exibeArea) {
		this.exibeArea = exibeArea;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isExibePrograma() {
		return exibePrograma;
	}

	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}

	public boolean isExibeSociedade() {
		return exibeSociedade;
	}

	public void setExibeSociedade(boolean exibeSociedade) {
		this.exibeSociedade = exibeSociedade;
	}

	public boolean isCheckSociedade() {
		return checkSociedade;
	}

	public void setCheckSociedade(boolean checkSociedade) {
		this.checkSociedade = checkSociedade;
	}

	public long getIdSociedade() {
		return idSociedade;
	}

	public void setIdSociedade(long idSociedade) {
		this.idSociedade = idSociedade;
	}

	public List<SelectItem> getSociedades() {
		return sociedades;
	}

	public void setSociedades(List<SelectItem> sociedades) {
		this.sociedades = sociedades;
	}

}