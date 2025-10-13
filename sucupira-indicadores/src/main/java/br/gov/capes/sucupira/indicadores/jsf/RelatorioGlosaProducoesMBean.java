package br.gov.capes.sucupira.indicadores.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import org.codehaus.jackson.JsonParseException;
import org.codehaus.jackson.map.JsonMappingException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.FaseEventoGlosaAreaDao;
import br.gov.capes.sucupira.indicadores.dao.GlosaProducaoDao;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.RelatorioGlosa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por gerar o relatório de produções glosadas.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioGlosaProducoesMBean extends SucupiraMBean<Indicador>{
	
	private final static String TRANSACAO = "indicadores_producoesGlosadas_visualizar";
	
	private final static String RELATORIO = "/indicadores/relatorios/relatorioGlosaProducoes";
	
	/** Indica o programa utilizado na consulta. */
	private Programa programa;
	
	/** Indica o evento utilizado na consulta. */
	private EventoGlosa evento;
	
	/** Indica a Área utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica o tipo de produção utilizado na consulta. */
	private TipoProducao tipoProducao;
	
	/** Indica o subtipo de produção utilizado na consulta. */
	private SubtipoProducao subTipoProducao;
	
	/** Indica se a consulta é pelo programa. */
	private boolean checkPrograma;
		
	/** Indica se a consulta é pelo tipo de produção. */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo subtipo de produção. */
	private boolean checkSubTipo;
	
	private boolean coordenador;
			
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/** Indica as produções glosadas encontradas na consulta. */
	private List<RelatorioGlosa> producoes;
	
	/**
	 * Construtor padrão.
	 */
	public RelatorioGlosaProducoesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		checkPrograma = false;
		checkTipo = false;
		checkSubTipo = false;
		coordenador = false;
		
		programa = new Programa();
		evento = new EventoGlosa();
		area = new AreaAvaliacao();
		tipoProducao = new TipoProducao();
		subTipoProducao = new SubtipoProducao();
		
		tipoExibicaoRelatorio = "html";
		
		producoes = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		coordenador = (getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea());			
		
		return redirect(RELATORIO);
	}
	
	/**
	 * Responsável por realizar a consulta das produções glosadas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonParseException 
	 */
	public String consultar() throws DAOException, IOException{
		checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
				
		ValidatorUtil.validateRequired(evento, "Evento", erros);
		
		if(!coordenador)
			ValidatorUtil.validateRequired(area, "Área de Avaliação", erros);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
		
		if(checkTipo)
			ValidatorUtil.validateRequiredFiltroBusca(tipoProducao, "Tipo de Produção", erros);
		
		if(checkSubTipo)
			ValidatorUtil.validateRequiredFiltroBusca(subTipoProducao, "Subtipo de Produção", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return RELATORIO;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(producoes))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(RELATORIO);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		Long idPrograma = null;
		Long idEvento = null;
		Long idArea = null;
		Long idTipoProducao = null;
		Long idSubtipoProducao = null;
				
		idEvento = evento.getId();
		
		if(coordenador){
			idArea = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();
		} else {
			idArea = area.getId();
		}
		
		if(checkPrograma)
			idPrograma = programa.getId();
		
		if(checkTipo)
			idTipoProducao = tipoProducao.getId();
		
		if(checkSubTipo)
			idSubtipoProducao = subTipoProducao.getId();
		
		producoes = getDao(GlosaProducaoDao.class).findProducoesGlosadas(idPrograma, idEvento, idArea, idTipoProducao, idSubtipoProducao, getPaginacao());
	}
	
	/**
	 * Responsável por montar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		Long idPrograma = null;
		Long idEvento = null;
		Long idArea = null;
		Long idTipoProducao = null;
		Long idSubtipoProducao = null;
				
		idEvento = evento.getId();
		
		if(coordenador){
			idArea = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();
		} else {
			idArea = area.getId();
		}
		
		if(checkPrograma)
			idPrograma = programa.getId();
		
		if(checkTipo)
			idTipoProducao = tipoProducao.getId();
		
		if(checkSubTipo)
			idSubtipoProducao = subTipoProducao.getId();
		
		List<RelatorioGlosa> producoes = getDao(GlosaProducaoDao.class).findProducoesGlosadas(idPrograma, idEvento, idArea, idTipoProducao, idSubtipoProducao, null);
		
		if(producoes.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(RELATORIO);
		}
		
		linhas.add(new String[]{"Título", "Tipo de Produção", "Responsável pela glosa", "Data"});
		
		for(RelatorioGlosa r : producoes){
			linhas.add(new String[]{
						r.getNomeProducao(),
						r.getNomeTipoProducao(),
						r.getNomeResponsavel(),
						StringUtil.formataData(r.getData())
					});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
		
	/**
	 * Responsável por recuperar todos os eventos de glosa ativos.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoGlosaDao.class).findEventosAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(getDao(FaseEventoGlosaAreaDao.class).findAreasByEvento(evento.getId()), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produções.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipos() throws DAOException, Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivosProjetado(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os subtipos de produções.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getSubTipos() throws DAOException, Exception{		
		if(ValidatorUtil.isNotEmpty(tipoProducao))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(tipoProducao.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<SelectItem>(), "id", "nome");
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public EventoGlosa getEvento() {
		return evento;
	}

	public void setEvento(EventoGlosa evento) {
		this.evento = evento;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public SubtipoProducao getSubTipoProducao() {
		return subTipoProducao;
	}

	public void setSubTipoProducao(SubtipoProducao subTipoProducao) {
		this.subTipoProducao = subTipoProducao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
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
	
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<RelatorioGlosa> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<RelatorioGlosa> producoes) {
		this.producoes = producoes;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isCoordenador() {
		return coordenador;
	}

	public void setCoordenador(boolean coordenador) {
		this.coordenador = coordenador;
	}
	
}