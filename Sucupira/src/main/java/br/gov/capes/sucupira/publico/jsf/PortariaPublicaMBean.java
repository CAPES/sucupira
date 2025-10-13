package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.DetalhePortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;

/**
 * MBean responsável pelas consultas públicas de Portarias Homologadas
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class PortariaPublicaMBean extends BaseConsultaPublicaMBean<Portaria> implements BaseConsultaPublica {

	private static final String LISTA = "/public/consultas/coleta/portaria/listaPortariaPublico";

	/** Checks usados nos filtros da listagem das portarias */
	private boolean checkInstituicao;
	private boolean checkPrograma;
	private boolean checkNrPortaria;
	private boolean checkCurso;
	private boolean checkAssuntoNormativo;
	private boolean checkTipoAssuntoNormativo;
	private boolean checkPeriodo;
	
	/** Variáveis usadas nos filtros das portarias */
	private String nrPortaria;
	private String nomePrograma;
	private String nomeCurso;
	private long idAssuntoNormativo, idTipoAssuntoNormativo;
	private Date dtInicio;
	private Date dtFim;
	
	/** Variáveis usadas na consulta das portarias */
	private String nrPortariaConsulta;
	private long idIesConsulta;
	private String nomeCursoConsulta;
	private String nomeProgramaConsulta;
	private long idAssuntoNormativoConsulta, idTipoAssuntoNormativoConsulta;
	private Date dtInicioConsulta;
	private Date dtFimConsulta;
	
	/** Lista de retorno da consulta das portarias */
	private List<Portaria> portarias;
	
	/**
	 * Construtor padrão
	 */
	public PortariaPublicaMBean() throws Exception{
		reset();
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		reset();
		return LISTA;
	}

	@Override
	public void reset() throws Exception {
		resetCamposBase();
		
		setExibeAno(false);
		
		checkPrograma = 
		checkInstituicao =
		checkNrPortaria = 
		checkCurso = 
		checkAssuntoNormativo =
		checkTipoAssuntoNormativo = 
		checkPeriodo = false;
		
		nomePrograma = "";
		nrPortaria = "";
		nomeCurso = "";
		idAssuntoNormativo = idTipoAssuntoNormativo = 0;
		dtInicio = dtFim = null;
		
		portarias = new ArrayList<Portaria>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}

	@Override
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNrPortaria)
			ValidatorUtil.validateRequiredFiltroBusca(nrPortaria, "Número do Ato Normativo", lista);
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituicao Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		if(checkCurso)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCurso, "Curso", lista);
		if(checkAssuntoNormativo)
			ValidatorUtil.validateRequiredFiltroBusca(idAssuntoNormativo, "Assunto Normativo", lista);
		if(checkTipoAssuntoNormativo)
			ValidatorUtil.validateRequiredFiltroBusca(idTipoAssuntoNormativo, "Tipo de Ato Normativo", lista);
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dtInicio, dtFim, "Período de Publicação", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dtInicio, dtFim, true, "Período de Publicação", lista);
		}
		
		addMensagens(lista);
			
		return lista.isEmpty();
	}
	
	/**
	 * Atualiza as variáveis do filtro de consulta da portarias
	 */
	private void updateVariaveisConsulta() {
		nrPortariaConsulta = "";
		nomeProgramaConsulta = ""; 
		nomeCursoConsulta = "";
		idIesConsulta = 0;
		idAssuntoNormativoConsulta = idTipoAssuntoNormativoConsulta = 0;
		dtInicioConsulta = dtFimConsulta = null;
		
		if(checkNrPortaria)
			nrPortariaConsulta = nrPortaria;
		if(checkInstituicao)
			idIesConsulta = instituicaoEnsino.getId();
		if(checkPrograma)
			nomeProgramaConsulta = nomePrograma;
		if(checkCurso)
			nomeCursoConsulta = nomeCurso;
		if(checkAssuntoNormativo)
			idAssuntoNormativoConsulta = idAssuntoNormativo;
		if(checkTipoAssuntoNormativo)
			idTipoAssuntoNormativoConsulta = idTipoAssuntoNormativo;
		if(checkPeriodo){
			dtInicioConsulta = dtInicio;
			dtFimConsulta = dtFim;
		}
		
	}

	@Override
	public String consultar() throws Exception {
		
		if(!validate())
			return null;
		
		updateVariaveisConsulta();
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(portarias.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTA;
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{
		portarias = getDao(PortariaDao.class).findGeral(nrPortariaConsulta,
														idIesConsulta, 
														nomeProgramaConsulta, 
														0,
														nomeCursoConsulta, 
														idAssuntoNormativoConsulta,
														idTipoAssuntoNormativoConsulta,
														dtInicioConsulta, dtFimConsulta,
														0,
														getPaginacao());
		
	}

	@Override
	public String visualizar() throws Exception {

		long idPortaria = getParameterLong("id_portaria");
		getGenericDao().checkExitencia(Portaria.class, idPortaria);
		
		obj = getGenericDao().findByPrimaryKey(Portaria.class, idPortaria);
		obj.setDetalhes(getDao(DetalhePortariaDao.class).findGeral(obj.getId()));
		
		return null;
	}
	
	public boolean isCheckNrPortaria() {
		return checkNrPortaria;
	}

	public void setCheckNrPortaria(boolean checkNrPortaria) {
		this.checkNrPortaria = checkNrPortaria;
	}

	public boolean isCheckCurso() {
		return checkCurso;
	}

	public void setCheckCurso(boolean checkCurso) {
		this.checkCurso = checkCurso;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getNrPortaria() {
		return nrPortaria;
	}

	public void setNrPortaria(String nrPortaria) {
		this.nrPortaria = nrPortaria;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public Date getDtInicio() {
		return dtInicio;
	}

	public void setDtInicio(Date dtInicio) {
		this.dtInicio = dtInicio;
	}

	public Date getDtFim() {
		return dtFim;
	}

	public void setDtFim(Date dtFim) {
		this.dtFim = dtFim;
	}

	public List<Portaria> getPortarias() {
		return portarias;
	}

	public void setPortarias(List<Portaria> portarias) {
		this.portarias = portarias;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isCheckAssuntoNormativo() {
		return checkAssuntoNormativo;
	}

	public void setCheckAssuntoNormativo(boolean checkAssuntoNormativo) {
		this.checkAssuntoNormativo = checkAssuntoNormativo;
	}

	public boolean isCheckTipoAssuntoNormativo() {
		return checkTipoAssuntoNormativo;
	}

	public void setCheckTipoAssuntoNormativo(boolean checkTipoAssuntoNormativo) {
		this.checkTipoAssuntoNormativo = checkTipoAssuntoNormativo;
	}

	public long getIdAssuntoNormativo() {
		return idAssuntoNormativo;
	}

	public void setIdAssuntoNormativo(long idAssuntoNormativo) {
		this.idAssuntoNormativo = idAssuntoNormativo;
	}

	public long getIdTipoAssuntoNormativo() {
		return idTipoAssuntoNormativo;
	}

	public void setIdTipoAssuntoNormativo(long idTipoAssuntoNormativo) {
		this.idTipoAssuntoNormativo = idTipoAssuntoNormativo;
	}

}
