package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;

/**
 * MBean responsável por cuidar da consulta pública dos docentes do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class DocentePublicoMBean extends BaseConsultaPublicaMBean<Docente> {
	
	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/docente/listaDocente";
	private final static String VIEW = "/public/consultas/coleta/docente/viewDocente";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Usado nos filtros da página */
	private boolean checkNome, checkCategoria;
	private String nomeDocente;
	private long idCategoria;
	
	/** Usadas na consulta de docente */
	private String nomeConsulta;
	private long idCategoriaConsulta;
	
	/** Indica os docentes encontrados na consulta. */
	private List<Docente> docentes;
	
	private HashMap<String, Object> docente;
	
	/** Representa a titulação de Docente sendo pessoa física */
	private TituloPessoaFisica tituloPessoaFisica;

	/** Representa o vínculo de emprego */
	private VinculoEmprego vinculoEmprego;
	
	/** Representa a categoria docente */
	private CategoriaDocente categoriaDocente;
	
	private List<DocenteRelacionamentoCategoria> categorias;
	
	private int anoVisualizar;
	
	/**
	 * Construtor padrão
	 */
	public DocentePublicoMBean() throws Exception{
		reset();
	}

	public void reset() throws Exception{
		resetCamposBase();
		
		checkNome = false; 
		checkCategoria = false;
		
		nomeDocente = "";
		idCategoria = 0;
		
		docentes = new ArrayList<Docente>();
		
		tituloPessoaFisica = new TituloPessoaFisica();
		vinculoEmprego = new VinculoEmprego();
		categoriaDocente = new CategoriaDocente();
		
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
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocente, "Docente", lista);
		if(checkCategoria)
			ValidatorUtil.validateRequiredFiltroBusca(idCategoria, "Categoria", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {
		
		docentes = new ArrayList<Docente>();
		
		if(!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		docentes = new ArrayList<Docente>();
		nomeConsulta = "";
		idCategoriaConsulta = 0;
		
		if(checkNome)
			nomeConsulta = nomeDocente;
		if(checkCategoria)
			idCategoriaConsulta = idCategoria;
		
		carregarDadosListagem();
		
		if(docentes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{
		docentes = getDao(DocenteDao.class).findGeral(ano, programa.getId(), nomeConsulta, idCategoriaConsulta > 0 ? Arrays.asList(idCategoriaConsulta) : null, instituicaoEnsino.getId(), null, getPaginacao(), false);
		if(!docentes.isEmpty())
			getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(docentes, ano, false);
	}

	public String visualizar() throws ContentNotFoundException, DAOException  {
		long idDocente = getParameterLong("idDocente");
		
		getGenericDao().checkExitencia(Docente.class, idDocente);
		
		if(getParameterInt("anoVisualizar")==null){
			anoVisualizar=ano;
		}else{
			anoVisualizar = getParameterInt("anoVisualizar");
		}
		
		docente = getDao(DocenteDao.class).findDocentePUBLICO(idDocente, anoVisualizar);
		docente.put("quantitativoAtual", QuantitativoHelper.getQuantitativoDocenteByAno(new Docente(idDocente), anoVisualizar));
		
		Long idPessoa = Long.parseLong(docente.get("idPessoa").toString());
		tituloPessoaFisica = getDao(TituloPessoaFisicaDao.class).findProjetadoTituloMaisRecenteByPessoa(idPessoa);
		
		Long idRelacionamento = Long.parseLong(docente.get("idRelacionamento").toString());
		Long idPrograma = Long.parseLong(docente.get("idPrograma").toString());
		vinculoEmprego = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(idRelacionamento, idPrograma);
		
		categorias = (getGenericDao().findByField(DocenteRelacionamentoCategoria.class, "docente.id", idDocente, "dtInicio", "asc"));
		
		docente.put("associacoesMD", getGenericDao().findByField(AssociacaoDocenteMinterDinter.class, "docente.id", idDocente));
		
		return null;
	}
	

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public long getIdCategoria() {
		return idCategoria;
	}

	public void setIdCategoria(long idCategoria) {
		this.idCategoria = idCategoria;
	}

	public HashMap<String, Object> getDocente() {
		return docente;
	}

	public void setDocente(HashMap<String, Object> docente) {
		this.docente = docente;
	}

	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public VinculoEmprego getVinculoEmprego() {
		return vinculoEmprego;
	}

	public void setVinculoEmprego(VinculoEmprego vinculoEmprego) {
		this.vinculoEmprego = vinculoEmprego;
	}

	public CategoriaDocente getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(CategoriaDocente categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public int getAnoVisualizar() {
		return anoVisualizar;
	}

	public void setAnoVisualizar(int anoVisualizar) {
		this.anoVisualizar = anoVisualizar;
	}

	public List<DocenteRelacionamentoCategoria> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<DocenteRelacionamentoCategoria> categorias) {
		this.categorias = categorias;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}
	
	
	
	
}
