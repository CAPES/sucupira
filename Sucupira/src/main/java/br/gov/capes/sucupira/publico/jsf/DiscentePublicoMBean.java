package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;

/**
 * MBean responsável por cuidar da consulta pública dos discentes do programa
 * 
 * @author Jusabe Samuel
 *
 */

@Named
@ViewScoped
public class DiscentePublicoMBean extends BaseConsultaPublicaMBean<Discente> {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/discente/listaDiscente";
	private final static String VIEW = "/public/consultas/coleta/discente/viewDiscente";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Usado nos filtros da página */
	private boolean checkDiscente, checkNivel, checkSituacao, checkMostrarTodasIes;
	private String nomeDiscente;
	private long idNivel, idSituacao;
	private List<SelectItem> comboSituacao;
	
	/** Usadas na consulta de discente */
	private String nomeConsulta;
	private long idNivelConsulta, idSituacaoConsulta;
	
	
	/** Indica os discentes encontrados na consulta */
	private List<HashMap<String, Object>> discentes;
	HashMap<String, Object> discente;
	
	/**
	 * Construtor padrão
	 */
	public DiscentePublicoMBean() throws Exception{
		reset();
	}
	
	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}

	public void reset() throws Exception{
		resetCamposBase();
		
		checkDiscente = false; 
		checkNivel = false; 
		checkSituacao = false;
		
		setExibeTodasIes(true);
		
		nomeDiscente = "";
		idNivel = 0;
		idSituacao = 0;
		
		discentes = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if(checkDiscente)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDiscente, "Discente", lista);
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível de Ensino", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {
		
		discentes = new ArrayList<HashMap<String, Object>>();

		if(!validate())
			return;

		setPaginacao(new PaginacaoListagem(1));
		
		nomeConsulta = "";
		idNivelConsulta = 0;
		idSituacaoConsulta = 0;
		
		if(checkDiscente)
			nomeConsulta = nomeDiscente;
		if(checkNivel)
			idNivelConsulta = idNivel;
		if(checkSituacao)
			idSituacaoConsulta = idSituacao;
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(discentes))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{
		long idIesConsulta = 0;
		
		if (!buscarTodasIes)
			idIesConsulta = instituicaoEnsino.getId();
		
		discentes = getDao(DiscenteDao.class).consultaPUBLICO(	idIesConsulta, 
																programa.getId(), 
																nomeConsulta, 
																idNivelConsulta, 
																idSituacaoConsulta, 
																ano,
																getPaginacao());
		
	}

	public String visualizar() throws ContentNotFoundException {
		long idDiscente = getParameterLong("idDiscente");
		
		getGenericDao().checkExitencia(Discente.class, idDiscente);
		
		int anoView;
		if(getParameterInt("anoView")==null){
			anoView=ano;
		}else{
			anoView = getParameterInt("anoView");
		}
		discente = getDao(DiscenteDao.class).findDiscentePUBLICO(idDiscente, anoView);
		
		if(discente.get("racaCor")!=null)
			discente.put("racaCor", getGenericDao().findByPrimaryKey(((RacaCor)discente.get("racaCor"))));
		
		return null;
	}
	
	public boolean isCheckDiscente() {
		return checkDiscente;
	}

	public void setCheckDiscente(boolean checkDiscente) {
		this.checkDiscente = checkDiscente;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public List<HashMap<String, Object>> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<HashMap<String, Object>> discentes) {
		this.discentes = discentes;
	}

	public HashMap<String, Object> getDiscente() {
		return discente;
	}

	public void setDiscente(HashMap<String, Object> discente) {
		this.discente = discente;
	}

	public List<SelectItem> getComboSituacao() throws ConfiguracaoAmbienteException, Exception {
		if(comboSituacao == null || comboSituacao.isEmpty())
			comboSituacao = toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
		
		return comboSituacao;
	}

	public void setComboSituacao(List<SelectItem> comboSituacao) {
		this.comboSituacao = comboSituacao;
	}

	public boolean isCheckMostrarTodasIes() {
		return checkMostrarTodasIes;
	}

	public void setCheckMostrarTodasIes(boolean checkMostrarTodasIes) {
		this.checkMostrarTodasIes = checkMostrarTodasIes;
	}
	
	
	

}
