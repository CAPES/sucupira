package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * MBean responsável por cuidar da consulta pública das producao Intelectuals de um programa
 * 
 * @author Caio Cesar
 *
 */
@Named
@ViewScoped
public class ProducaoIntelectualPublicoMBean extends BaseConsultaPublicaMBean {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/producaoIntelectual/listaProducaoIntelectual";
	private final static String VIEW = "/public/consultas/coleta/producaoIntelectual/viewProducaoIntelectual";
	
	/** Representa as consultas públicas referente a produção intelectual */
	@Inject
	private ProducaoDao producaoIntelectualDao;
	
	/** Representa as consultas referente a produção intelectual */
	@Inject
	private ProducaoDao dao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Indica uma lista de produções intelectuais */
	private List<Producao> listaProducoes;
	
	/** Indica uma seleção de produções intelectuais */
	private HashMap<String, Object> producaoIntelectualSelect;
	
	/** Identificador de produção intelectual */
	private long idProducaoIntelectual;
	
	/** Filtros utilizados na consulta */
	private boolean checkTitulo;
	private boolean checkAutor;
	private boolean checkTipo;
	private boolean checkSubTipo;
	private boolean checkAno;
	
	/** Representa o título de uma produção intelectual */
	private String titulo;
	
	/** Representa o autor da produção intelectual */
	private String autor;
	
	/** Identificador do tipo de produção intelectual */
	private long idTipo;
	
	/** Identificador do sub tipo de produção intelectual */
	private long idSubTipo;
	
	/** Indica o ano de publicação */
	private int anoPub;

	/**
	 * Construtor padrão
	 */
	public ProducaoIntelectualPublicoMBean() throws Exception{
		reset();
		preencherComboCalendario();
	}
	
	public void reset() throws Exception{
		resetCamposBase();
		checkAno = false;
		checkAutor = false;
		checkSubTipo = false;
		checkTipo = false;
		checkTitulo = false;

		titulo = "";
		autor = "";
		idSubTipo = 0;
		idTipo = 0;
		anoPub = 0;
		listaProducoes = new ArrayList<Producao>();
		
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
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		}
		if(checkAutor){
			ValidatorUtil.validateRequiredFiltroBusca(autor, "Autor", lista);
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(idTipo, "Tipo de Produção", lista);
		}
		
		if(checkSubTipo){
			ValidatorUtil.validateRequiredFiltroBusca(idSubTipo, "Subtipo de Produção", lista);
		}
		
		if(checkAno){
			ValidatorUtil.validateRequiredFiltroBusca(anoPub, "Ano", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public void carregarDadosNormal() throws IOException, SQLException{
		listaProducoes = producaoIntelectualDao.consultaPUBLICO(getPrograma().getId(), ano, titulo, autor, idTipo, idSubTipo,  getPaginacao());
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, IOException, SQLException{
		carregarDadosNormal();
		
		if(ValidatorUtil.isNotEmpty(listaProducoes)){
			Map<Long, List<AutorProducao>> mapaAutores = getDao(AutorProducaoDao.class).findByProducoes(listaProducoes);		
			if( ! ValidatorUtil.isEmpty(mapaAutores) && ! ValidatorUtil.isEmpty(listaProducoes)) {
				for(Producao p : listaProducoes) {
					if(mapaAutores.containsKey(p.getId())) {
						p.setAutorPrincipal(mapaAutores.get(p.getId()).get(0));
						for(AutorProducao a : mapaAutores.get(p.getId())) {
							if(a.getNumeroOrdem() < p.getAutorPrincipal().getNumeroOrdem()) {
								p.setAutorPrincipal(a);
							}
						}
					}
				}
			}
		}
	}
	
	public void consultar() throws ConfiguracaoAmbienteException, IOException, SQLException, DAOException {
		listaProducoes = new ArrayList<>();
		
		if(!checkAutor){
			autor = "";
		}
		if(!checkTitulo){
			titulo = "";
		}
		if(!checkTipo){
			idTipo = 0;
		}
		
		if(!checkSubTipo){
			idSubTipo = 0;
		}
		
		if(!checkAno){
			anoPub = 0;
		}
		
		if(!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(listaProducoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	public String visualizar() throws ContentNotFoundException {
		
		idProducaoIntelectual = getParameterLong("id_producao");
		getGenericDao().checkExitencia(Producao.class, idProducaoIntelectual);
		producaoIntelectualSelect = producaoIntelectualDao.visualizarPUBLICO(idProducaoIntelectual);
			
		return null;
	}

	@Override
	public String cancelar(){
		finalizarOperacao();
	//	conversation.end();
		return INDEX;
	}
	
	public HashMap<String, Object> getProducaoIntelectualSelect() {
		return producaoIntelectualSelect;
	}

	public void setProducaoIntelectualSelect(HashMap<String, Object> producaoIntelectualSelect) {
		this.producaoIntelectualSelect = producaoIntelectualSelect;
	}

	public long getIdProducaoIntelectual() {
		return idProducaoIntelectual;
	}
	public void setIdProducaoIntelectual(long idProducaoIntelectual) {
		this.idProducaoIntelectual = idProducaoIntelectual;
	}
		
	public List<Producao> getListaProducoes() {
		return listaProducoes;
	}

	public void setListaProducoes(List<Producao> listaProducoes) {
		this.listaProducoes = listaProducoes;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckAutor() {
		return checkAutor;
	}

	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubTipo() {
		return checkSubTipo;
	}

	public void setCheckSubTipo(boolean checkSubTipo) {
		this.checkSubTipo = checkSubTipo;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}

	public long getIdSubTipo() {
		return idSubTipo;
	}

	public void setIdSubTipo(long idSubTipo) {
		this.idSubTipo = idSubTipo;
	}

	public int getAnoPub() {
		return anoPub;
	}

	public void setAnoPub(int anoPub) {
		this.anoPub = anoPub;
	}

	public List<SelectItem> getTiposProducaoConsulta() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivosProjetado(), "id", "nome");
	}
	
	public List<SelectItem> getTiposProducaoConsultaProdIntelectual() throws Exception{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		SelectItem artistica = new SelectItem(TipoProducao.ARTISTICA,"ARTÍSTICA" );
		SelectItem bibliografica = new SelectItem(TipoProducao.BIBLIOGRAFICA,"BIBLIOGRÁFICA" );
		SelectItem tecnica = new SelectItem(TipoProducao.TECNICA,"TÉCNICA" );
		itens.add(artistica);
		itens.add(bibliografica);
		itens.add(tecnica);
		return itens;
	}
	
	/**
	 * Recupera todos os subtipos de produção intelectual de acordo com o tipo, utilizado na consulta.
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducaoConsulta() throws Exception{
		if(ValidatorUtil.isEmpty(idTipo))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findAllProjetado(), "id", "nome");
		
		return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(idTipo), "id", "nome");
	}
	
	public List<ValorItemFormularioProducao> getValores() throws DAOException{
		return dao.findValoresItens(getParameterLong("id_producao"));
	}
	
	/**
	 * Responsável por recuperar o valor do item.
	 * 
	 * @param item
	 * @param valor
	 * @return
	 * @throws Exception
	 */
	public String getValorCombo(ItemFormularioProducao item, String valor) throws Exception{
		if(item.getListaValor().getTipoDado().getClasse() != null)
			return ((AbstractSeletor)getMBean(Class.forName(item.getListaValor().getTipoDado().getClasse()))).getValor(valor);
		
		ListaValorItem it = getGenericDao().findByPrimaryKey(ListaValorItem.class, Long.parseLong(valor));
		
		if(!ValidatorUtil.isEmpty(it))
			return it.getNome();
		
		return null;
	}

}
