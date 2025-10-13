package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.corporativo.jsf.PaisMBean;
import br.gov.capes.sucupira.coletaonline.dao.EditoraDao;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoEditora;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoNaturezaEditora;
import br.gov.capes.sucupira.coletaonline.dominio.Editora;
import br.gov.capes.sucupira.coletaonline.dominio.TelefoneEditora;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroEditora;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * ManagedBean responsável por manipular o cadastro e listagem das editoras.
 * @author thiagoadelino
 *
 */
@Named
@SessionScoped
public class ManutencaoEditoraMBean extends SucupiraMBean<Editora>{
	
	private static final String LISTAGEM = "/coleta_online/manutencaoEditoras/listaEditoras.xhtml";
	private static final String CADASTRO = "/coleta_online/manutencaoEditoras/formEditoras.xhtml";
	private static final String TRANSACAO = "coletaOnline_editoras_gerenciar";
	
	@Inject
	private ComboBoxMBean comboMBean;
	
	@Inject
	private PaisMBean paisMBean;
	
	@Inject
	private EditoraDao editoraDao;
	
	@Inject
	private SegurancaMBean segurancaMBean;
	
	@EJB
	private ProcessadorCadastroEditora processador;
	
	/* Filtros para o Form */
	private boolean checkSigla;
	private boolean checkNome;
	private boolean checkTpEditora;
	private boolean checkTpNatureza;
	private String sigla;
	private String nome;
	private ETipoEditora tpEditora;
	private ETipoNaturezaEditora tpNatureza;
	
	/* Variáveis para a consulta */
	private String siglaConsulta;
	private String nomeConsulta;
	private String tpEditoraConsulta;
	private String tpNaturezaConsulta;
	
	private TelefoneEditora telefone;
	private List<Editora> editoras;
	private Editora objView;
	private Long idPais;
	private Long idUf;
	
	private boolean operacaoCadastrar;

	/** 
	 * Método que realiza a limpeza dos atributos utilizados no cadastro
	 */
	private void reset(){
		checkSigla = false;
		checkNome = false;
		checkTpEditora = false;
		checkTpNatureza = false;
		
		obj = new Editora();
		obj.setMunicipio(new Municipio());
		editoras = new ArrayList<Editora>();
		telefone = new TelefoneEditora();
		
		idUf = 0L;
		idPais = Pais.PAIS_BRASIL;
		obj.setTelefones(new ArrayList<TelefoneEditora>());
		obj.setTelefonesRemovidos(new ArrayList<TelefoneEditora>());
		
		sigla = null;
		nome = null;
		tpEditora = null;
		tpNatureza = null;
		
		resetFiltrosConsulta();
		
		operacaoCadastrar = false;
	}
	
	private void resetFiltrosConsulta() {
		siglaConsulta = null;
		nomeConsulta = null;
		tpEditoraConsulta = null;
		tpNaturezaConsulta = null;
	}
	
	/**
	 * Método que inicializa e direciona para a operação de cadastro de editora.
	 * @return
	 */
	public String entrarCadastroEditora(){
		checkTransacao(TRANSACAO);
		reset();
		operacaoCadastrar = true;
		return CADASTRO;
	}
	
	/**
	 * Método que inicializa e direciona para a operação de listagem de editora.
	 * @return
	 */
	public String entrarListagemEditora(){
		checkTransacao(TRANSACAO);
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Método que valida os campos de cadastro.
	 */
	private boolean validarCadastro(){
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequired(obj.getSiglaEditora(), "Sigla", erros))
			ValidatorUtil.validateMaxCaracteres(obj.getSiglaEditora(), 30, "Sigla", erros);
		
		if (ValidatorUtil.validateRequired(obj.getNomeEditora(), "Nome", erros))
			ValidatorUtil.validateMaxCaracteres(obj.getNomeEditora(), 255, "Nome", erros);
		
		ValidatorUtil.validateRequired(idUf, "Estado", erros);
		ValidatorUtil.validateRequired(obj.getMunicipio(), "Município", erros);
		ValidatorUtil.validateRequired(obj.getTipoEditora(), "Tipo", erros);
		ValidatorUtil.validateRequired(obj.getTipoNatureza(), "Natureza", erros);
		
		if(ValidatorUtil.isNotEmpty(obj.getDsCorreioEletronico())) {
			ValidatorUtil.validateMaxCaracteres(obj.getDsCorreioEletronico(), 255, "E-mail", erros);
			ValidatorUtil.validateEmail(obj.getDsCorreioEletronico(),"E-mail", erros);
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getDsUrl())) {
			ValidatorUtil.validateMaxCaracteres(obj.getDsUrl(), 255, "URL", erros);
			ValidatorUtil.validateUrl(obj.getDsUrl(),"URL", erros);
		}
		
		if(!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método que adiciona um novo telefone a lista de telefones associados a editora.
	 * @param e
	 */
	public void adicionarTelefone(AjaxBehaviorEvent e){
		if(!validarTelefone(e))
			return;
		
		obj.getTelefones().add(telefone);
		telefone = new TelefoneEditora();
	}
	
	/**
	 * Método que realiza o carregamento das informações de editora na visualização.
	 */
	public void visualizar(){
		Long idEditora = getParameterLong("id_editora");
		
		getGenericDao().checkExitencia(Editora.class, idEditora);
		objView = getGenericDao().findByPrimaryKey(Editora.class, idEditora);
	}

	/**
	 * Método que realiza a remoção de uma editora.
	 * @return
	 * @throws Exception 
	 */
	public String remover() throws Exception{
		checkTransacao(TRANSACAO);

		Long idEditora = getParameterLong("id_editora");
		getGenericDao().checkExitencia(Editora.class, idEditora);
		Editora editora = getGenericDao().findByPrimaryKey(Editora.class, idEditora);
		
		try {
			processador.removerEditora(editora);
		} catch (Exception e) {
			throw new Exception(e);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Editora");
		return consultar();
	}
	
	/**
	 * Método que valida se é possível adicionar o telefone passado a lista de telefones da editora.
	 * @param e
	 * @return
	 */
	public boolean validarTelefone(AjaxBehaviorEvent e){
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequired(telefone.getCdArea(), "DDD", erros)) {
			ValidatorUtil.validateMinCaracteres(telefone.getCdArea(), 2, "DDD", erros);
			ValidatorUtil.validateMaxCaracteres(telefone.getCdArea(), 2, "DDD", erros);
		}
		
		if (ValidatorUtil.validateRequired(telefone.getNrTelefone(), "Telefone", erros)) {
			ValidatorUtil.validateMinCaracteres(telefone.getNrTelefone(), 8, "Telefone", erros);
			ValidatorUtil.validateMaxCaracteres(telefone.getNrTelefone(), 9, "Telefone", erros);
		}
		
		if (ValidatorUtil.isNotEmpty(telefone.getDsRamal()))
			ValidatorUtil.validateMaxCaracteres(telefone.getDsRamal(), 4, "Ramal", erros);
		
		if (!erros.isEmpty()) {
			addMensagensAjax(erros, e.getComponent().getClientId());
			return false;
		}
		
		for (TelefoneEditora te : obj.getTelefones()) {
			String dsRamal = te.getDsRamal() != null ? te.getDsRamal().trim() : "";
			
			if (telefone.getCdArea().trim().equals(te.getCdArea().trim()))
				if (telefone.getNrTelefone().trim().equals(te.getNrTelefone().trim()))
					if (telefone.getDsRamal().trim().equals(dsRamal))
						erros.addErro("O telefone informado já foi adicionado.");
		}
		
		if(!erros.isEmpty()) {
			addMensagensAjax(erros, e.getComponent().getClientId());
			return false;
		}
		return true;
	}
	
	public void removerTelefone(TelefoneEditora te) {
		if (ValidatorUtil.isNotEmpty(te))
			obj.getTelefonesRemovidos().add(te);
		obj.getTelefones().remove(te);
	}
	
	/**
	 * Método que realiza o carregamento e direciona para a operação de alterar editora.
	 * @return
	 */
	public String preAlterar(){
		reset();
		
		Long idEditora = getParameterLong("id_editora");
		getGenericDao().checkExitencia(Editora.class, idEditora);
		obj = getGenericDao().findByPrimaryKey(Editora.class, idEditora);
		
		if (ValidatorUtil.isEmpty(obj.getTelefonesRemovidos()))
			obj.setTelefonesRemovidos(new ArrayList<TelefoneEditora>());
		
		this.idUf = obj.getMunicipio().getUf().getId();
		
		return CADASTRO;
	}
	
	/**
	 * Método que realiza o cadastro e alteração de editora.
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		if (!validarCadastro())
			return null;
		
		try {
			processador.cadastrarEditora(obj);
		} catch (Exception e) {
			throw new Exception(e);
		}
		
		if(operacaoCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Editora");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Editora");
		
		return consultar();
	}
	
	/**
	 * Método que realiza a consulta para popular a listagem de editoras.
	 */
	@Override
	public void carregarDadosListagem(){
		editoras = editoraDao.findBySiglaNomeTipoNatureza(siglaConsulta, nomeConsulta, tpEditoraConsulta, tpNaturezaConsulta, getPaginacao());
	}
	
	/**
	 * Método que realiza a consulta para popular a listagem de editoras e direciona para a listagem.
	 * @return
	 */
	public String consultar(){
		if (!validarConsulta())
			return null;
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(editoras))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	public void atribuirValoresConsulta() {
		resetFiltrosConsulta();
		
		if (checkSigla)
			siglaConsulta = sigla;
		
		if (checkNome)
			nomeConsulta = nome;
		
		if (checkTpEditora)
			tpEditoraConsulta = tpEditora.getTpEditora(); 
		
		if (checkTpNatureza)
			tpNaturezaConsulta = tpNatureza.getTpNaturezaEditora();
	}

	/**
	 * Método que valida os filtros da consulta de editoras.
	 */
	public boolean validarConsulta(){
		ListaMensagens erros = new ListaMensagens();
		
		if (checkSigla)
			ValidatorUtil.validateRequired(sigla, "Sigla", erros);
		
		if (checkNome)
			ValidatorUtil.validateRequired(nome, "Nome", erros);
		
		if (checkTpEditora)
			ValidatorUtil.validateRequired(tpEditora, "Tipo", erros);
		
		if (checkTpNatureza)
			ValidatorUtil.validateRequired(tpNatureza, "Natureza", erros);
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		atribuirValoresConsulta();
		return true;
	}
	
	/**
	 * Método que retorna todos os países, para popular um combobox.
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboPais() throws Exception{
		return paisMBean.getAllCombo();
	}
	
	/**
	 * Método que retorna uma lista de estados com base no país passado como parâmetro, 
	 * para popular um combobox.
	 * @param idPais
	 * @return
	 */
	public List<SelectItem> getComboUf(long idPais) {
		
		if(ValidatorUtil.isEmpty(idPais))
			return new ArrayList<SelectItem>();
		
		List<Uf> ufs = getDao(UFDao.class).findAllProjetadaByPais(idPais);
		
		return toSelectItens(ufs, "id", "nmUf");
	}
	
	/**
	 * Método que retorna um município com base o identificador da UF passado como parâmetro,
	 * para popular um combobox.
	 * @param idUf
	 * @return
	 */
	public Collection<SelectItem> getComboMunicipio(long idUf){
		if(ValidatorUtil.isEmpty(idUf))
			return new ArrayList<SelectItem>();
		
		return comboMBean.getMunicipios(idUf);
	}

	/**
	 * Método que retorna uma coleção com os tipos de editora existentes.
	 * @return
	 */
	public Collection<ETipoEditora> getComboTipoEditora(){
		return ETipoEditora.tiposExibicao();
	}
	
	/**
	 * Método que retorna uma coleção com os tipos de natureza existentes.
	 * @return
	 */
	public Collection<ETipoNaturezaEditora> getComboTipoNatureza(){
		return ETipoNaturezaEditora.tiposExibicao();
	}
	
	public boolean isAutorizado() {
		return segurancaMBean.isAutorizado(TRANSACAO);
	}
	
	public String getDescricaoBotao() {
		if (operacaoCadastrar)
			return "Cadastrar";
		return "Alterar";
	}
	
	
	public Long getIdPais() {
		return idPais;
	}

	public void setIdPais(Long idPais) {
		this.idPais = idPais;
	}

	public Long getIdUf() {
		return idUf;
	}

	public void setIdUf(Long idUf) {
		this.idUf = idUf;
	}

	public boolean isCheckSigla() {
		return checkSigla;
	}

	public void setCheckSigla(boolean checkSigla) {
		this.checkSigla = checkSigla;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckTpEditora() {
		return checkTpEditora;
	}

	public void setCheckTpEditora(boolean checkTpEditora) {
		this.checkTpEditora = checkTpEditora;
	}

	public boolean isCheckTpNatureza() {
		return checkTpNatureza;
	}

	public void setCheckTpNatureza(boolean checkTpNatureza) {
		this.checkTpNatureza = checkTpNatureza;
	}

	public PaisMBean getPaisMBean() {
		return paisMBean;
	}

	public void setPaisMBean(PaisMBean paisMBean) {
		this.paisMBean = paisMBean;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public ETipoEditora getTpEditora() {
		return tpEditora;
	}

	public void setTpEditora(ETipoEditora tpEditora) {
		this.tpEditora = tpEditora;
	}

	public ETipoNaturezaEditora getTpNatureza() {
		return tpNatureza;
	}

	public void setTpNatureza(ETipoNaturezaEditora tpNatureza) {
		this.tpNatureza = tpNatureza;
	}

	public String getSiglaConsulta() {
		return siglaConsulta;
	}

	public void setSiglaConsulta(String siglaConsulta) {
		this.siglaConsulta = siglaConsulta;
	}

	public String getNomeConsulta() {
		return nomeConsulta;
	}

	public void setNomeConsulta(String nomeConsulta) {
		this.nomeConsulta = nomeConsulta;
	}

	public ProcessadorCadastroEditora getProcessador() {
		return processador;
	}

	public void setProcessador(ProcessadorCadastroEditora processador) {
		this.processador = processador;
	}

	public boolean isOperacaoCadastrar() {
		return operacaoCadastrar;
	}

	public void setOperacaoCadastrar(boolean operacaoCadastrar) {
		this.operacaoCadastrar = operacaoCadastrar;
	}

	public List<Editora> getEditoras() {
		return editoras;
	}

	public void setEditoras(List<Editora> editoras) {
		this.editoras = editoras;
	}

	public TelefoneEditora getTelefone() {
		return telefone;
	}

	public void setTelefone(TelefoneEditora telefone) {
		this.telefone = telefone;
	}

	public Editora getObjView() {
		return objView;
	}

	public void setObjView(Editora objView) {
		this.objView = objView;
	}

	public String getTpEditoraConsulta() {
		return tpEditoraConsulta;
	}

	public void setTpEditoraConsulta(String tpEditoraConsulta) {
		this.tpEditoraConsulta = tpEditoraConsulta;
	}

	public String getTpNaturezaConsulta() {
		return tpNaturezaConsulta;
	}

	public void setTpNaturezaConsulta(String tpNaturezaConsulta) {
		this.tpNaturezaConsulta = tpNaturezaConsulta;
	}
}
