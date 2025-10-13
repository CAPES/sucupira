package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.ArquivoPublicoQualisDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.DocumentoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;

/**
 * Responsável pela consulta pública de produções do Qualis.
 * 
 * @author Igor Linnik
 *
 */
@Named
@ViewScoped
public class ProducaoQualisPublicoMBean extends BaseConsultaPublicaMBean<AddProducao> implements BaseConsultaPublica{
	
	private static final String LISTA = "/public/consultas/coleta/producaoQualis/listaConsultaGeralPeriodicos";
	
	@Inject
	private ArquivoMBean arquivoMBean;	
	
	private boolean checkTitulo;
	
	private boolean checkArea;
	
	private boolean checkEstrato;
	
	private boolean checkSubTipoProducao;	
	
	private String tituloConsulta;
	
	private String estratoConsulta;
	
	private long classificacaoConsulta;
	
	private EventoClassificacao evento;
	
	private AreaAvaliacao areaAvaliacao;
	
	private List<AreaAvaliacao> areas;
	
	private List<ClassificacaoProducao> classificacoes;
	
	private List<ArquivoPublicoQualis> arquivos;
	
	private Map<Long, Long> criteriosAvaliacao;
	
	private List<Estrato> estratos;
	
	private SubtipoProducao subtipoProducao;
	
	/**
	 * Construtor padrão
	 */
	public ProducaoQualisPublicoMBean() {
		reset();
	}
	
	@Override
	public void reset() {
		checkTitulo = false;
		checkArea = false;
		checkEstrato = false;
		checkSubTipoProducao = false;
		
		tituloConsulta = "";
		estratoConsulta = new String();
		classificacaoConsulta = 0;
		subtipoProducao = new SubtipoProducao();
		
		areaAvaliacao = new AreaAvaliacao();
		evento = new EventoClassificacao();
		
		areas = new ArrayList<AreaAvaliacao>();
		
		classificacoes = new ArrayList<ClassificacaoProducao>();
		arquivos = new ArrayList<ArquivoPublicoQualis>();
		
		criteriosAvaliacao = new HashMap<Long, Long>();
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		if( ValidatorUtil.isEmpty(getEventos()) ) {
			addMensagemErro("Em processo de avaliação.");
			return null;
		}			
		return redirect(LISTA);
	}
	
	@Override
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(checkArea)
			if(ValidatorUtil.isEmpty(areas) && ValidatorUtil.isEmpty(areaAvaliacao))
				lista.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");		
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(tituloConsulta, "Título", lista);
		
		if(checkSubTipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Produção", lista);
		
		if(checkEstrato)
			ValidatorUtil.validateRequiredFiltroBusca(estratoConsulta, "Classificação:", lista);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	@Override
	public String consultar() throws Exception {
		String titulo = null;
		String estrato = null;
		Long subTipoProducao = null;
		List<AreaAvaliacao> areasConsulta = new ArrayList<AreaAvaliacao>();
		
		if(!validate())
			return null;
		
		if(checkArea){
			if(ValidatorUtil.isNotEmpty(areas))
				areasConsulta.addAll(areas);
			else if(ValidatorUtil.isNotEmpty(areaAvaliacao))
				areasConsulta.add(areaAvaliacao);
		}
		
		if(checkTitulo)
			titulo = tituloConsulta;
		
		if(checkEstrato)
			estrato = estratoConsulta;
		
		if(checkSubTipoProducao)
			subTipoProducao = subtipoProducao.getId();
		
		if(checkTitulo || checkEstrato){
			arquivos = new ArrayList<ArquivoPublicoQualis>();
			criteriosAvaliacao = new HashMap<Long, Long>();
			
			classificacoes = getDao(ClassificacaoProducaoDao.class).findGeralPublico(titulo, estrato, evento.getId(), areasConsulta,subTipoProducao);
		
			if(classificacoes.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
		}else {
			classificacoes = new ArrayList<ClassificacaoProducao>();
			
			arquivos = getDao(ArquivoPublicoQualisDao.class).findByEventoAreas(evento.getId(), areasConsulta);
			
			if(ValidatorUtil.isNotEmpty(areasConsulta))
				criteriosAvaliacao = getDao(DocumentoClassificacaoDao.class).findCriteriosAvaliacaoByEventoAreas(evento.getId(), SucupiraUtil.getIdsObjetos(areasConsulta));
			
			if(arquivos.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			for(ArquivoPublicoQualis a : arquivos)
				a.setDocumento(arquivoMBean.getArquivo(a.getIdDocumento()));
		}
		
		return LISTA;
	}
	
	public void adicionarArea() throws DAOException{
		if(ValidatorUtil.isNotEmpty(areaAvaliacao) && !areas.contains(areaAvaliacao)){
			areas.add(getGenericDao().findByPrimaryKey(areaAvaliacao));
			Collections.sort(areas);
			areaAvaliacao = new AreaAvaliacao();
		}
	}
	
	public void removerArea(AreaAvaliacao a){
		if(ValidatorUtil.isNotEmpty(areas))
			areas.remove(a);
	}
	
	@Override
	public String visualizar() throws Exception {
		return null;
	}
	
	@Override
	public String cancelar(){
		finalizarOperacao();
		return CONSULTAS;
	}
	
	public void recuperaArquivo(long idArea) throws Exception{
		if(ValidatorUtil.isNotEmpty(criteriosAvaliacao))
			getMBean(ArquivoMBean.class).recuperaArquivo(criteriosAvaliacao.get(idArea));
	}
	
	public List<SelectItem> getAllEstratos() throws DAOException{
		return toSelectItens(getGenericDao().findByField(Estrato.class, "subtipo.id", SubtipoProducao.ARTES_CENICAS, "sigla", "ASC"), "sigla", "sigla");
	}
	
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosPublicoArtistico(), "id", "nome");
	}
	
	public boolean isVisualizarResultado(){
		return ValidatorUtil.isNotEmpty(classificacoes) || ValidatorUtil.isNotEmpty(arquivos);
	}
	
	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getTituloConsulta() {
		return tituloConsulta;
	}

	public void setTituloConsulta(String tituloConsulta) {
		this.tituloConsulta = tituloConsulta;
	}

	public String getEstratoConsulta() {
		return estratoConsulta;
	}

	public void setEstratoConsulta(String estratoConsulta) {
		this.estratoConsulta = estratoConsulta;
	}

	public long getClassificacaoConsulta() {
		return classificacaoConsulta;
	}

	public void setClassificacaoConsulta(long classificacaoConsulta) {
		this.classificacaoConsulta = classificacaoConsulta;
	}

	public List<ClassificacaoProducao> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoProducao> classificacoes) {
		this.classificacoes = classificacoes;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public List<ArquivoPublicoQualis> getArquivos() {
		return arquivos;
	}

	public void setArquivos(List<ArquivoPublicoQualis> arquivos) {
		this.arquivos = arquivos;
	}

	public List<Estrato> getEstratos() {
		return estratos;
	}

	public void setEstratos(List<Estrato> estratos) {
		this.estratos = estratos;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public boolean isCheckSubTipoProducao() {
		return checkSubTipoProducao;
	}

	public void setCheckSubTipoProducao(boolean checkSubTipoProducao) {
		this.checkSubTipoProducao = checkSubTipoProducao;
	}
	
	public Map<Long, Long> getCriteriosAvaliacao() {
		return criteriosAvaliacao;
	}

	public void setCriteriosAvaliacao(Map<Long, Long> criteriosAvaliacao) {
		this.criteriosAvaliacao = criteriosAvaliacao;
	}
	
}