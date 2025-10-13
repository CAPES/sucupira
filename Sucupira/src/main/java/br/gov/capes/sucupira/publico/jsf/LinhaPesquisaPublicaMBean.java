package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;

/**
 * MBean responsável por cuidar da consulta pública das linhas de pesquisa do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class LinhaPesquisaPublicaMBean extends BaseConsultaPublicaMBean<LinhaPesquisa> {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/linhaPesquisa/listaLinhaPesquisa";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Variáveis usadas no filtro da consulta */
	private boolean checkNomeLinha;
	private boolean checkPrograma;
	
	/** Indica o nome da linha de pesquisa */
	private String nomeLinha;
	
	/** Indica o nome da linha de pesquisa utilizado na consulta */
	private String nomeLinhaConsulta;
	private long idProgramaConsulta;
	
	/** Lista de linhas de pesquisa retornada da consulta */
	private List<HashMap<String, Object>> linhas;
	
	/**
	 * Construtor da Classe
	 * */
	public LinhaPesquisaPublicaMBean() throws Exception{
		reset();
		preencherComboCalendario();
	}

	public void reset() throws Exception {
		resetCamposBase();
		
		checkPrograma = false;
		checkNomeLinha = false;
		nomeLinha = "";
		nomeLinhaConsulta = "";
		idProgramaConsulta = 0;
		
		linhas = new ArrayList<HashMap<String, Object>>();
		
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
		ano = filtroConsulta.recuperaAno();
		instituicaoEnsino = filtroConsulta.recuperaIes();
		if (instituicaoEnsino.getId() > 0)
			atualizarProgramas(null);
		programa = filtroConsulta.recuperaPrograma();
		if(ValidatorUtil.isNotEmpty(programa))
			checkPrograma = true;
		
		if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino))
			consultar();
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if(checkNomeLinha)
			ValidatorUtil.validateRequiredFiltroBusca(nomeLinha, "Linha de Pesquisa", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {
		
		linhas = new ArrayList<HashMap<String, Object>>();
		
		if(!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		nomeLinhaConsulta = "";
		idProgramaConsulta = 0;
		
		if(checkNomeLinha)
			nomeLinhaConsulta = nomeLinha;
		
		if(checkPrograma)
			idProgramaConsulta = programa.getId();
		
		carregarDadosListagem();
		
		if(linhas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{
		linhas = getDao(LinhaPesquisaDao.class).consultaPUBLICA(instituicaoEnsino.getId(), idProgramaConsulta, nomeLinhaConsulta, ano, getPaginacao());
	}

	public String visualizar() {
		return null;
	}

	public boolean isCheckNomeLinha() {
		return checkNomeLinha;
	}

	public void setCheckNomeLinha(boolean checkNomeLinha) {
		this.checkNomeLinha = checkNomeLinha;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public String getNomeLinha() {
		return nomeLinha;
	}

	public void setNomeLinha(String nomeLinha) {
		this.nomeLinha = nomeLinha;
	}

	public List<HashMap<String, Object>> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<HashMap<String, Object>> linhas) {
		this.linhas = linhas;
	}

	@Override
	public boolean isProgramaObrigatorio() {
		return false;
	}
	
}
