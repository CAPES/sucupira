package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dao.ConsultaIndicadoresDao;
import br.gov.capes.sucupira.indicadores.dominio.CategoriaIndicador;
import br.gov.capes.sucupira.indicadores.dominio.FiltroParametroIndicadores;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.parametros.ParametrosIndicadores;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SessionScoped
@Named(value = "consultaIndicadoresMBean")
public class ConsultaIndicadoresMBean extends SucupiraMBean<Indicador> {

	@Inject
	ConsultaIndicadoresDao dao;
	
	private static final String CONSULTA = "/indicadores/visualizar/consultaIndicador";
	private static final String VISUALIZAR = "/indicadores/visualizar/visualizarIndicadores";
	
	/** Armazena os indicadores que serão usados no combo dos filtros de busca. */
	private List<Indicador> indicadores;
	/** Armazena os indicadores encontrados na consulta. */
		
	/** Armazena os filtros que serão usados de acordo com o indicador. */
	private List<FiltroParametroIndicadores> filtros;
	
	/** Armazena a categoria selecionada no filtro da consulta. */
	private CategoriaIndicador categoria;
	
	/** Armazena o indicador selecionado no filtro da consulta. */
	private Indicador indicador;
			
	/** Armazena a url final formada pela url Base e com os parâmetros dos indicadores. */
	private String url;
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
		
	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	private GrauAcademico nivel;
	
	/** Incializador padrão.*/
	public ConsultaIndicadoresMBean(){
		reset();
	}
	
	/**
	 * Inicializa os campos
	 */
	public void reset(){
		indicadores = new ArrayList<Indicador>();		
		filtros =  new ArrayList<FiltroParametroIndicadores>();
		categoria = new CategoriaIndicador();
		indicador = new Indicador();		
		url = "";
		
		resetAuxiliares();	
	}
	
	public void resetAuxiliares(){
		ies = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		nivel = new GrauAcademico();
	}
	
	public String iniciar(){
		reset();
		
		return CONSULTA;		
	}
	
	/**
	 * Responsável por validar as regras de filtros da consulta dos indicadores.
	 * 
	 * @return
	 */	
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(categoria, "Categoria", lista);
		ValidatorUtil.validateRequired(indicador, "Indicador", lista);
				
		for(FiltroParametroIndicadores f: filtros){
			if(f.getParametro().getTipoParametro().isIes()){
				if(ValidatorUtil.isEmpty(ies.getId()))
					lista.addErro("Instituição de Ensino: É necessário informar uma Instituição de Ensino válida.");
			} else if(f.getParametro().getTipoParametro().isPrograma()){
				if(ValidatorUtil.isEmpty(programa.getCodigo()))
					lista.addErro("Programa: É necessário informar um Programa válido.");
			}
		}
		
		addMensagens(lista);
				
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar a URL da visualização do indicador selecionado.
	 * @throws DAOException 
	 */
	public String visualizarIndicador() throws DAOException{
		if(!validate())
			return null;
		
		recuperaUrlBase();
		String urlAux = "";
		
		int i =0;
		for(FiltroParametroIndicadores f: filtros){
			i++;
			
			if(f.getParametro().getTipoParametro().isIes()){
				if(ValidatorUtil.isNotEmpty(ies.getNmPessoa()))
					urlAux += f.getParametro().getUrl() + "=" + ies.getNmPessoa().trim().toUpperCase().replace(" ", "+");
			} else if(f.getParametro().getTipoParametro().isPrograma()){
				if(ValidatorUtil.isNotEmpty(programa.getCodigo()))
					urlAux += f.getParametro().getUrl() + "=" + programa.getCodigo().toUpperCase();
			} else if(f.getParametro().getTipoParametro().isAreaAvaliacao()){
				if(ValidatorUtil.isNotEmpty(areaAvaliacao.getId())){
					areaAvaliacao = dao.findByPrimaryKey(areaAvaliacao);
					urlAux += f.getParametro().getUrl() + "=" + areaAvaliacao.getNome().trim().toUpperCase().replace(" ", "+");
				}
			} else if(f.getParametro().getTipoParametro().isNivel()){
				if(ValidatorUtil.isNotEmpty(nivel.getId())){
					nivel = dao.findByPrimaryKey(nivel);
					urlAux += f.getParametro().getUrl() + "=" + nivel.getNome().trim().toUpperCase().replace(" ", "+");					
				}
			} else {
				if(ValidatorUtil.isNotEmpty(f.getParametro().getValor()))
					urlAux += f.getParametro().getUrl() + "=" + f.getParametro().getValor();
			}
				
			
			if(i < filtros.size())
				urlAux += "&";
			
		}
				
		url += urlAux;
		return VISUALIZAR;
	}
		
	public String cancelar(){
		return super.cancelar();
	}
	
	public String voltar(){				
		return CONSULTA;
	}
			
	public void selecionaCategoria() throws DAOException{
		filtros = new ArrayList<FiltroParametroIndicadores>();		
		indicadores =  dao.findIndicadoresByCategoria(categoria.getId(), getUsuarioLogado().coordenadorArea());
	}
	
	public void selecionaIndicador() throws DAOException, ConfiguracaoAmbienteException{	
		resetAuxiliares();
		filtros = dao.findFiltrosByIndicador(indicador.getId());
		
		for(FiltroParametroIndicadores filtro: filtros){
			String valor = (filtro.getParametro().getValor()).trim().toUpperCase().replace("+", " ");
			
			if(filtro.getParametro().getTipoParametro().isIes()){
				ies = (getDao(InstituicaoEnsinoDao.class).findByCodigoSiglaNomePais(valor, null)).get(0);
			} else if(filtro.getParametro().getTipoParametro().isAreaAvaliacao()){				
				areaAvaliacao = (getDao(AreaAvaliacaoDao.class).findProjetadoByNomeCodigoTipo(valor)).get(0);
			} else if(filtro.getParametro().getTipoParametro().isNivel()){
				nivel = dao.findNivelByNome(valor);				
			} else if(filtro.getParametro().getTipoParametro().isPrograma()){				
				programa = dao.findProgramaByCodigo(valor);
				programa.setNome(programa.getDescricao());
			}			
		}
	}
	
	private void recuperaUrlBase() throws DAOException{
		url = ParametroHelper.getInstance().getParametro(ParametrosIndicadores.URL_SAS);
	}
	
	public List<SelectItem> getCategorias() throws DAOException{		
		return toSelectItens(dao.findAll(CategoriaIndicador.class), "id", "nome");
	}
	
	public List<SelectItem> getIndicadoresCombo() throws DAOException{		
		return toSelectItens(indicadores, "id", "nome");
	}
	
	public List<SelectItem> getNiveisCombo() throws DAOException{
		List<SelectItem> itens = new ArrayList<SelectItem>();		
		itens.add(new SelectItem(GrauAcademico.MESTRADO_ACADEMICO, "Mestrado Acadêmico"));
		itens.add(new SelectItem(GrauAcademico.MESTRADO_PROFISSIONAL, "Mestrado Profissional"));
		itens.add(new SelectItem(GrauAcademico.DOUTORADO, "Doutorado"));
		return itens;
	}
		
	public List<SelectItem> getAreasCombo() throws DAOException{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		if(getUsuarioLogado().coordenadorArea()){
			itens = toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		} else {
			itens = toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
		}
		
		return itens;
	}
	
	/**
	 * Autocomplete com os valores de programa.
	 * 
	 * @param valorAutocomplete
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getAutocompleteValoresPrograma(String valorAutocomplete) throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(valorAutocomplete, true), "codigo", "descricao");
	}

	public List<SelectItem> autocompleteIes(String codigoSiglaNome) throws Exception{	
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findByCodigoSiglaNomePais(codigoSiglaNome.trim(),null), "id", "nmPessoa");		
	}
	
	public boolean isExisteParametroAtivo(){
		if (ValidatorUtil.isNotEmpty(filtros)){
			for (FiltroParametroIndicadores filtro : filtros){
				if (filtro.getParametro().isAtivo())
					return true;
			}
		}
		
		return false;
			
	}
	
	public String getLinkSiapg() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_SIAPG);
	}
	
	public List<Indicador> getIndicadores() {
		return indicadores;
	}

	public void setIndicadores(List<Indicador> indicadores) {
		this.indicadores = indicadores;
	}

	public List<FiltroParametroIndicadores> getFiltros() {
		return filtros;
	}

	public void setFiltros(List<FiltroParametroIndicadores> filtros) {
		this.filtros = filtros;
	}

	public CategoriaIndicador getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaIndicador categoria) {
		this.categoria = categoria;
	}

	public Indicador getIndicador() {
		return indicador;
	}

	public void setIndicador(Indicador indicador) {
		this.indicador = indicador;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public GrauAcademico getNivel() {
		return nivel;
	}

	public void setNivel(GrauAcademico nivel) {
		this.nivel = nivel;
	}
}
