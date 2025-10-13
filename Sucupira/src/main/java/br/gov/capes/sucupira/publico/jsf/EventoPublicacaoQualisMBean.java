package br.gov.capes.sucupira.publico.jsf;

import static br.gov.capes.arq.util.ParserUtil.parseInteger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.ProducaoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualisEventos;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.QualisEvento;
import br.gov.capes.sucupira.qualis.dominio.QualisEventoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

@Named("listaQualisEventos")
@ViewScoped
public class EventoPublicacaoQualisMBean extends BaseConsultaPublicaMBean<VeiculoPublicacao> implements BaseConsultaPublica{

    @Inject
    private ArquivoMBean arquivoMBean;

    @Inject
    protected FiltroConsultaQualisMBean filtroConsulta;

    private static final String LISTA = "/public/consultas/coleta/veiculoPublicacaoQualis/listaConsultaGeralPeriodicos";

    /** Variáveis utilizadas nos filtros */
    private boolean checkIssn;
    private boolean checkTitulo;
    private boolean checkArea;
    private boolean checkEstrato;

    /** Variáveis utilizadas na consulta */
    private String issnConsulta;
    private String tituloConsulta;
    private long estratoConsulta;
    private long classificacaoConsulta;
    private AreaAvaliacao areaAvaliacao;

    String issn;
    String titulo;
    Long estrato;
    List<AreaAvaliacao> areasConsulta;

    private List<AreaAvaliacao> areas;

    private List<QualisEventoPublicacao> classificacoes;

    private List<ArquivoPublicoQualisEventos> arquivos;

    private Map<Long, Long> criteriosAvaliacao;

    private boolean existeAreaMae = true;

    private QualisEvento evento;

    /**
     * Construtor padrão
     */
    public EventoPublicacaoQualisMBean() {
        reset();
    }

    @Override
    public String entrarConsultaPublica() throws Exception {
        return redirect(LISTA);
    }

    @Override
    public void reset() {



        checkIssn = false;
        checkTitulo = false;
        checkArea = false;
        checkEstrato = false;

        issnConsulta = "";
        tituloConsulta = "";
        estratoConsulta = 0;
        classificacaoConsulta = 0;
        areaAvaliacao = new AreaAvaliacao();
        evento = new QualisEvento();

        areas = new ArrayList<AreaAvaliacao>();

        classificacoes = new ArrayList<QualisEventoPublicacao>();
        arquivos = new ArrayList<ArquivoPublicoQualisEventos>();

        criteriosAvaliacao = new HashMap<Long, Long>();

        issn = null;
        titulo = null;
        estrato = null;
        areasConsulta = new ArrayList<AreaAvaliacao>();

        setPaginacao(new PaginacaoListagem(1));
        setPaginaListagem(LISTA);
    }

    @PostConstruct
    public void recuperaFiltro() throws Exception {
        tituloConsulta = filtroConsulta.recuperaTitulo();
        if(ValidatorUtil.isNotEmpty(tituloConsulta)){
            issnConsulta = filtroConsulta.recuperaIssn();
            checkTitulo = true;
            checkIssn = true;
        }

        if(ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(tituloConsulta) && ValidatorUtil.isNotEmpty(issnConsulta))
            consultar();
    }

    @Override
    public boolean validate() {
        ListaMensagens lista = new ListaMensagens();

        ValidatorUtil.validateRequiredFiltroBusca(evento, "Evento de Classificação", lista);

        if(checkArea){
            if(ValidatorUtil.isEmpty(areas) && ValidatorUtil.isEmpty(areaAvaliacao))
                lista.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if(checkIssn)
            ValidatorUtil.validateRequiredFiltroBusca(issnConsulta, "ISSN", lista);

        if(checkTitulo)
            ValidatorUtil.validateRequiredFiltroBusca(tituloConsulta, "Título", lista);

        if(checkEstrato)
            ValidatorUtil.validateRequiredFiltroBusca(estratoConsulta, "Classificação", lista);

        if(!lista.isEmpty())
            addMensagens(lista);

        return lista.isEmpty();
    }

    @Override
    public String consultar() throws Exception {
        classificacoes.clear();
        areasConsulta = new ArrayList<AreaAvaliacao>();
        if(checkArea){
            if(ValidatorUtil.isNotEmpty(areas))
                areasConsulta.addAll(areas);
            else if(ValidatorUtil.isNotEmpty(areaAvaliacao))
                areasConsulta.add(areaAvaliacao);
        }

        if(checkIssn)
            issn = issnConsulta;

        if(checkTitulo)
            titulo = tituloConsulta;

        if(checkEstrato)
            estrato = estratoConsulta;

            setPaginacao(new PaginacaoListagem(1));

            arquivos = new ArrayList<ArquivoPublicoQualisEventos>();
            criteriosAvaliacao = new HashMap<Long, Long>();
        if(areasConsulta.isEmpty()){
            areasConsulta = getDao(AreaAvaliacaoDao.class).findAllAtivos();
        }
        for (AreaAvaliacao a: areasConsulta) {
            carregarDadosListagem(parseInteger(a.getId()));
        }


            if(classificacoes.isEmpty()){
                addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
                return null;
            }

        arquivos.clear();

        for(QualisEventoPublicacao a : classificacoes) {

            for (AreaAvaliacao e: areasConsulta  ) {
                if (a.getIdAreaAvaliacao() == e.getId()) {
                    ArquivoPublicoQualisEventos b = new ArquivoPublicoQualisEventos();
                    b.setIdDocumento(a.getIdDocumento());
                    b.setId(a.getId());
                    if (e.getNome() == null) {
                        e.setNome(getGenericDao().findByPrimaryKey(e).getNome());
                    }
                    b.setArea(e);
                    arquivos.add(b);
                }
            }
            }


            for(ArquivoPublicoQualisEventos a : arquivos)
                a.setDocumento(arquivoMBean.getArquivo(a.getIdDocumento()));



        return LISTA;
    }

    public void carregarDadosListagem(Integer areaAvaliacao) {
        classificacoes.addAll(getDao(ProducaoPublicacaoQualisDao.class).findPublicacaoEventos(parseInteger(evento.getId()), areaAvaliacao));

    }

    public void adicionarArea(AjaxBehaviorEvent a) throws DAOException{
        if(ValidatorUtil.isNotEmpty(areaAvaliacao) && !areas.contains(areaAvaliacao)){
            areas.add(getGenericDao().findByPrimaryKey(areaAvaliacao));
            Collections.sort(areas);
            areaAvaliacao = new AreaAvaliacao();
        }else{
            addMensagemErroAjax("Esta área de avaliação já foi adicionada.", a.getComponent().getClientId());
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
        return INDEX;
    }

    public void recuperaArquivo(long idArea) throws Exception{
        if(ValidatorUtil.isNotEmpty(criteriosAvaliacao))
            getMBean(ArquivoMBean.class).recuperaArquivo(criteriosAvaliacao.get(idArea));
    }

    public List<SelectItem> getAllEstratos() throws DAOException{
        return toSelectItens(getGenericDao().findByField(Estrato.class, "subtipo.id", SubtipoProducao.ARTIGO_EM_PERIODICO, "sigla", "ASC"), "id", "sigla");
    }

    public Collection<SelectItem> getEventos() throws DAOException, Exception{
        return toSelectItens(getDao(ProducaoPublicacaoQualisDao.class).findEventos(), "id", "nmEventoClassificacao");
    }

    public boolean isVisualizarResultado(){
        return ValidatorUtil.isNotEmpty(classificacoes) || ValidatorUtil.isNotEmpty(arquivos);
    }

    public boolean isCheckIssn() {
        return checkIssn;
    }

    public void setCheckIssn(boolean checkIssn) {
        this.checkIssn = checkIssn;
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

    public String getIssn() {
        return issn;
    }

    public void setIssn(String issn) {
        this.issn = issn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Long getEstrato() {
        return estrato;
    }

    public void setEstrato(Long estrato) {
        this.estrato = estrato;
    }

    public List<QualisEventoPublicacao> getClassificacoes() {
        return classificacoes;
    }

    public void setClassificacoes(List<QualisEventoPublicacao> classificacoes) {
        this.classificacoes = classificacoes;
    }

    public QualisEvento getEvento() {
        return evento;
    }

    public void setEvento(QualisEvento evento) {
        this.evento = evento;
    }

    public List<AreaAvaliacao> getAreas() {
        return areas;
    }

    public void setAreas(List<AreaAvaliacao> areas) {
        this.areas = areas;
    }

    public List<ArquivoPublicoQualisEventos> getArquivos() {
        return arquivos;
    }

    public void setArquivos(List<ArquivoPublicoQualisEventos> arquivos) {
        this.arquivos = arquivos;
    }



}