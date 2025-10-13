package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;

/**
 * MBean responsável por cuidar da consulta pública das disciplinas de um programa
 *
 * @author Caio Cesar
 *
 */
@Named
@ViewScoped
public class DisciplinaPublicaMBean extends BaseConsultaPublicaMBean<Disciplina> {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/disciplina/listaDisciplina";
	private final static String VIEW = "/public/consultas/coleta/disciplina/viewDisciplina";
	
	/** Responsável por realizar as consultas públicas referente a Disciplina */
	@Inject
	private DisciplinaDao disciplinaDao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Representa uma lista de Disciplinas */
	private List<HashMap<String, Object>> listaDisciplinas;
	
	/** Representa uma lista de Disciplinas */
	private List<SelectItem> listaDiciplinasSelectItems;
	
	private HashMap<String, Object> disciplinaSelect;
	
	/** Identificador da Disciplina */
	private long idDisciplina;
	
	/** Usado nos filtros da página */
	private boolean checkDisciplina, checkNivel, checkPeriodo;
	private long idNivel;
	private String nomeDisc;
	private Date dataInicio;
	private Date dataFim;
	
	/** Usadas na consulta da disciplina */
	private long idNivelConsulta;
	private String nomeDiscConsulta;
	private Date inicio;
	private Date fim;

	/**
	 * Construtor padrão
	 */
	public DisciplinaPublicaMBean() throws Exception{
		reset();
	}
	
	public void reset() throws Exception{
		resetCamposBase();
		
		checkDisciplina = false;
		checkNivel = false;
		checkPeriodo = false;
		setExibeAno(false);
		
		nomeDisc = "";
		idNivel = 0;
		dataInicio = null;
		dataFim = null;	
		
		listaDisciplinas = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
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
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}
	
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino Superior", lista);
		ValidatorUtil.validateRequired(programa, "Programa", lista);
		
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", lista);
		if(checkDisciplina)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDisc, "Disciplina", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período de Vigência", lista);
			if(!ValidatorUtil.isEmpty(dataFim))
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, false, "Período de Vigência", lista);			
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por carregar os dados de listagem
	 */
	public void carregarDadosListagem() throws IOException, SQLException{
		listaDisciplinas = disciplinaDao.consultaPUBLICO(programa.getId(), nomeDiscConsulta,  idNivelConsulta, inicio, fim, getPaginacao());
	}
	
	public void consultar() throws Exception {
		
		listaDisciplinas = new ArrayList<HashMap<String, Object>>();
		
		if(!validate())
			return;

		setPaginacao(new PaginacaoListagem(1));
		
		nomeDiscConsulta = "";
		idNivelConsulta = 0;
		inicio = null;
		fim = null;
		
		if(checkDisciplina)
			nomeDiscConsulta = nomeDisc;
		
		if(checkNivel)
			idNivelConsulta = idNivel;
		
		if(checkPeriodo){
			if(!ValidatorUtil.isEmpty(dataInicio))
				inicio = dataInicio;
			if(!ValidatorUtil.isEmpty(dataFim))
				fim = dataFim;			
		}
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(listaDisciplinas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	public String visualizar() throws IOException, SQLException, ContentNotFoundException {
		idDisciplina = getParameterLong("id_disciplina");
		
		getGenericDao().checkExitencia(Disciplina.class, idDisciplina);
		
		disciplinaSelect = disciplinaDao.vizualizarPUBLICO(idDisciplina);
		return null;
	}
	
	public List<HashMap<String, Object>> getListaDisciplinas() {
		return listaDisciplinas;
	}

	public void setListaDisciplinas(List<HashMap<String, Object>> listaDisciplinas) {
		this.listaDisciplinas = listaDisciplinas;
	}
	
	public HashMap<String, Object> getDisciplinaSelect() {
		return disciplinaSelect;
	}

	public void setDisciplinaSelect(HashMap<String, Object> disciplinaSelect) {
		this.disciplinaSelect = disciplinaSelect;
	}

	public long getIdDisciplina() {
		return idDisciplina;
	}
	public void setIdDisciplina(long idDisciplina) {
		this.idDisciplina = idDisciplina;
	}
	
	public List<SelectItem> getListaDiciplinasSelectItems() {
		return listaDiciplinasSelectItems;
	}
	public void setListaDiciplinasSelectItems(
			List<SelectItem> listaDiciplinasSelectItems) {
		this.listaDiciplinasSelectItems = listaDiciplinasSelectItems;
	}
	public boolean isCheckDisciplina() {
		return checkDisciplina;
	}
	public void setCheckDisciplina(boolean checkDisciplina) {
		this.checkDisciplina = checkDisciplina;
	}
	public boolean isCheckNivel() {
		return checkNivel;
	}
	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}
	public long getIdNivel() {
		return idNivel;
	}
	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}
	public String getNomeDisc() {
		return nomeDisc;
	}
	public void setNomeDisc(String nomeDisc) {
		this.nomeDisc = nomeDisc;
	}
	public Date getDataInicio() {
		return dataInicio;
	}
	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}
	public Date getDataFim() {
		return dataFim;
	}
	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

}
