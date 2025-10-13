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
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.HistoricoProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;

/**
 * 
 * MBean responsável por cuidar da consulta pública dos projetos de pesquisa do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class ProjetoPesquisaPublicoMBean extends BaseConsultaPublicaMBean<ProjetoPesquisa> {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/projetoPesquisa/listaProjetoPesquisa";
	
	@Inject
	private ProjetoLinhaPesquisaDao projetoLinhaPesquisaDao;
	
	@Inject
	private ProjetoPesquisaDao projetoPesquisaDao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Variáveis usadas no filtro da consulta */
	private boolean checkProjeto, checkNatureza, checkSituacao, checkArea, checkLinha, checkMembro;
	
	/** Identificadores das entidade */
	private long idNatureza, idSituacao, idArea, idLinha;
	
	/** Representa o nome de projeto */
	private String nomeProjeto;
	
	/** Representa o membro de projeto */
	private String membroProjeto;
	
	/** Variáveis passadas como parâmetro no método da consulta */
	private long idNaturezaConsulta, idSituacaoConsulta, idAreaConsulta, idLinhaConsulta;
	
	/** Indica o nome do projeto para ser utilizado na consulta */
	private String nomeProjetoConsulta;
	
	/** Indica o nome do membro utilizado na consulta*/
	private String membroProjetoConsulta;
	
	/** Indica os projetos de pesquisa encontrados na consulta */
	private List<ProjetoPesquisa> projetos;
	private HashMap<String, Object> projeto;
	
	/**
	 * Construtor padrão
	 */
	public ProjetoPesquisaPublicoMBean() throws Exception{
		reset();
	}

	public void reset() throws Exception{
		resetCamposBase();
		
		checkProjeto = false; 
		checkNatureza = false; 
		checkSituacao = false;
		checkArea = false;
		checkLinha = false;
		checkMembro = false;
		
		idNatureza = 0; 
		idSituacao = 0;
		idArea = 0;
		idLinha = 0;
		nomeProjeto = "";
		membroProjeto = "";
		
		projetos = new ArrayList<ProjetoPesquisa>();
		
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
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		validateCamposBase(lista);
		
		if(checkProjeto)
			ValidatorUtil.validateRequiredFiltroBusca(nomeProjeto, "Projeto de Pesquisa", lista);
		if(checkNatureza)
			ValidatorUtil.validateRequiredFiltroBusca(idNatureza, "Natureza do Projeto", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação do Projeto", lista);
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(idArea, "Área de Concentração", lista);
		if(checkLinha)
			ValidatorUtil.validateRequiredFiltroBusca(idLinha, "Linha de Pesquisa", lista);
		if(checkMembro)
			ValidatorUtil.validateRequiredFiltroBusca(membroProjeto, "Membro do Projeto de Pesquisa", lista);
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {
		
		projetos = new ArrayList<ProjetoPesquisa>();

		if(!validate())
			return;
		
		idNaturezaConsulta = 0;
		idAreaConsulta = 0;
		idLinhaConsulta = 0;
		idSituacaoConsulta = 0;
		nomeProjetoConsulta = "";
		membroProjetoConsulta = "";
		
		if(checkProjeto)
			nomeProjetoConsulta =  nomeProjeto;
		if(checkSituacao)
			idSituacaoConsulta = idSituacao;
		if(checkNatureza)
			idNaturezaConsulta = idNatureza;
		if(checkArea)
			idAreaConsulta = idArea;
		if(checkLinha)
			idLinhaConsulta = idLinha;
		if(checkMembro)
			membroProjetoConsulta = membroProjeto;
		
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(projetos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{	
		if(!validate())
			return;
		projetos = projetoPesquisaDao.findGeral(ano, 
												nomeProjetoConsulta, 
												idLinhaConsulta, 
												idAreaConsulta, 
												idNaturezaConsulta, 
												idSituacaoConsulta, 
												programa.getId(), 
												0, 
												0, 
												membroProjetoConsulta, 
												null, 
												getPaginacao(), 
												null, dataInicial, dataFinal);
		if(!projetos.isEmpty()){
			HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapa = projetoLinhaPesquisaDao.findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(projetos), ano);
			for(ProjetoPesquisa projeto : projetos){
				ProjetoLinhaPesquisa projetoLinhaPesquisa = mapa.get(projeto);
				if(projetoLinhaPesquisa != null){
					projeto.setLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa());
				}
			}
		}
	}

	public String visualizar() throws DAOException, ContentNotFoundException {
		long idProjeto = getParameterLong("idProjeto");
		getGenericDao().checkExitencia(ProjetoPesquisa.class, idProjeto);
		
		obj = getGenericDao().findByPrimaryKey(ProjetoPesquisa.class, idProjeto);
		obj.setSituacaoAno(getDao(HistoricoProjetoPesquisaDao.class).findSituacaoAtual(idProjeto));
		
		HistoricoProjetoPesquisa inicial = getDao(HistoricoProjetoPesquisaDao.class).findSituacaoInicial(obj.getId());
		if(inicial != null)
			obj.setDataInicio(inicial.getDataSituacao());

		obj.setHistoricoLinha(getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisa(obj.getId()));
		obj.setMembros(getDao(MembroProjetoDao.class).findMembrosVisualizacaoPortalPublico(idProjeto, ano));
		obj.setFinanciadores(getDao(FinanciadorProjetoDao.class).findByProjeto(obj.getId()));
		
		return null;
	}
	
	/**
	 * Retorna o combo de area de concentração
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getComboArea() throws ConfiguracaoAmbienteException, Exception{
		if(programa.getId() > 0)
			return toSelectItens(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(programa.getId()), "id", "nome");
		
		return new ArrayList<SelectItem>();
	}
	
	/**
	 * Retorna o combo de linha de pesquisa
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getComboLinha() throws ConfiguracaoAmbienteException, Exception{
		if(programa.getId() > 0){
			if(checkArea && idArea > 0)
				return toSelectItens(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(idArea), "id", "nome");
			else
				return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(programa.getId()), "id", "nome");
		}
		
		return new ArrayList<SelectItem>();
	}

	public boolean isCheckProjeto() {
		return checkProjeto;
	}

	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}

	public boolean isCheckNatureza() {
		return checkNatureza;
	}

	public void setCheckNatureza(boolean checkNatureza) {
		this.checkNatureza = checkNatureza;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}
	
	public HashMap<String, Object> getProjeto() {
		return projeto;
	}

	public void setProjeto(HashMap<String, Object> projeto) {
		this.projeto = projeto;
	}

	public long getIdNatureza() {
		return idNatureza;
	}

	public void setIdNatureza(long idNatureza) {
		this.idNatureza = idNatureza;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeProjeto) {
		this.nomeProjeto = nomeProjeto;
	}

	public long getIdArea() {
		return idArea;
	}

	public void setIdArea(long idArea) {
		this.idArea = idArea;
	}

	public long getIdLinha() {
		return idLinha;
	}

	public void setIdLinha(long idLinha) {
		this.idLinha = idLinha;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckLinha() {
		return checkLinha;
	}

	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}

	public boolean isCheckMembro() {
		return checkMembro;
	}

	public void setCheckMembro(boolean checkMembro) {
		this.checkMembro = checkMembro;
	}

	public String getMembroProjeto() {
		return membroProjeto;
	}

	public void setMembroProjeto(String membroProjeto) {
		this.membroProjeto = membroProjeto;
	}

	public List<ProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}

	public String getMembroProjetoConsulta() {
		return membroProjetoConsulta;
	}

	public void setMembroProjetoConsulta(String membroProjetoConsulta) {
		this.membroProjetoConsulta = membroProjetoConsulta;
	}

}
