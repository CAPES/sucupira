package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.Predicate;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EstornoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorEstornoFichaDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;


@SucupiraScoped
public class SolicitarEstornoFichaAvaliacaoDestaqueMBean extends SucupiraMBean<EstornoFichaDestaque> {

    private static final String FORM = "/classificacao_producao/solicitar_estorno_ficha_destaque/formEstornarFichaDestaque";
    private static final String LISTA = "/classificacao_producao/solicitar_estorno_ficha_destaque/listarFichaDestaqueParaEstorno";
    private static final String LISTA_ESTORNO = "/classificacao_producao/solicitar_estorno_ficha_destaque/listaSolicitarEstornoFichasDestaque";

    private static final String TRANSACAO = "sucupira.solicitarEstornoFichaAvaliacaoDestaque.gerenciar";

    @Inject
    private AgendaAvaliacaoDestaqueDao agendaDao;

    @Inject
    private FichaDestaquePreenchidaDao dao;

    @Inject
    private ControladorPaginacaoListagem componentePaginacao;

    @EJB
    private ProcessadorEstornoFichaDestaque processador;

    /**
     * Responsável pelas validações de de dados de CPF e senha
     */
    @Inject
    private ConfirmacaoCpfSenha confirm;

    private boolean checkEvento;
    private boolean checkArea;
    private boolean checkSituacao;
    private boolean checkConsultor;

    private long filtroIdEvento;
    private long filtroIdArea;
    private long filtroIdSituacao;
    private long filtroIdPessoaConsultor;

    private long idAreaConsulta;
    private long idEventoConsulta;

    private String descricaoColunaTitulo;
    private boolean exibeColunaAutor;
    private boolean exibeColunaDocente;

    private List<FichaDestaquePreenchidaDto> fichasPreenchidas;
    private List<Long> idsFichasPreenchidas = new ArrayList<>();

    private String justificativaHomologacaoEmBloco;

    @PostConstruct
    public void init() {
        checkTransacao(TRANSACAO);

        obj = new EstornoFichaDestaque();
        checkEvento = true;
        checkArea = true;
        checkSituacao = true;
        checkConsultor = false;

        filtroIdEvento = isExisteParametro("idEvento") ? getParameterLong("idEvento") : 0;
        filtroIdArea = isExisteParametro("idArea") ? getParameterLong("idArea") : 0;
        filtroIdSituacao = TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA;
        filtroIdPessoaConsultor = 0;
        descricaoColunaTitulo = "";
        fichasPreenchidas = new ArrayList<>();

        idAreaConsulta = filtroIdArea;
        idEventoConsulta = filtroIdEvento;

        String listaIdsSelecionados = getParameter("listaIdsSelecionados");
        if (listaIdsSelecionados != null) {
            String[] strParam = listaIdsSelecionados
                    .replace("[", "")
                    .replace("]", "")
                    .replace("?", "")
                    .split(",");
            for (String id : strParam) {
                idsFichasPreenchidas.add(Long.parseLong(id.trim()));
            }
            carregarDadosListagem();
        }

        if (isExisteParametro("idFichaDestaquePreenchida")) {
            selecionarFicha();
        }
    }

    public void consultar() {
        if (validaConsulta()) {
            componentePaginacao.setPaginacao(new PaginacaoListagem(1));

            idAreaConsulta = filtroIdArea;
            idEventoConsulta = filtroIdEvento;

            carregarDadosListagem();
            if (ValidatorUtil.isEmpty(fichasPreenchidas)) {
                addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            }
        } else {
            redirect(LISTA);
        }
    }

    public void carregarDadosListagem() {
        EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
        boolean isEventoIndicacaoEgresso = evento.getTipoEvento().isEventoIndicacaoEgresso();
        exibeColunaDocente = evento.getTipoEvento().isEventoIndicacaoDocente();
        exibeColunaAutor = !isEventoIndicacaoEgresso;

        if (isEventoIndicacaoEgresso) {
            descricaoColunaTitulo = "Nome do egresso";
            fichasPreenchidas = dao.findElegiveisEstornoByEventoEgresso(filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao());
        } else {
            descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
            fichasPreenchidas = dao.findElegiveisEstornoByEventoProducao(filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao());
        }
        carregarValoresBotoesDaListagem();
    }

    private void carregarValoresBotoesDaListagem() {
        if (ValidatorUtil.isNotEmpty(fichasPreenchidas)) {
            boolean exibeCheckbox = fichasPreenchidas.size() > 1;
            for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
                dto.setExibeBotaoSelecionar(dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA);
                dto.setExibeCheckBox(exibeCheckbox);
            }
        }
    }

    private boolean validaConsulta() {
        erros = new ListaMensagens();
        if (filtroIdEvento <= 0) {
            erros.addErro("Evento de indicação de destaques: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (filtroIdArea <= 0) {
            erros.addErro("Área de avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (checkSituacao && filtroIdSituacao <= 0) {
            erros.addErro("Situação da ficha: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (checkConsultor && filtroIdPessoaConsultor <= 0) {
            erros.addErro("Consultor associado: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (filtroIdEvento > 0 && filtroIdArea > 0) {
            ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(filtroIdEvento, filtroIdArea, getUsuarioLogado().getPessoaFisica().getId());
            if (consultor == null) {
                erros.addErro("Não existe evento de indicação de destaques associado ao consultor/coordenador.");
            }
        }

        if (!erros.isEmpty()) {
            addMensagens(erros);
        }

        return erros.isEmpty();
    }

    private String selecionarFicha() {
        iniciarConversacao();
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
        long idFichaDestaquePreenchida = getParameterLong("idFichaDestaquePreenchida");

        if (!agendaDao.existeAgendaAtivaByAreaEvento(idEvento, idArea)) {
            ListaMensagens listaErros = new ListaMensagens();
            listaErros.addErro("Não existe agenda ativa para avaliação de destaques");
            addMensagens(listaErros);
            return "";
        } else {
            ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(idEvento, idArea, getUsuarioLogado().getPessoaFisica().getId());

            carregarDadosFichaPreenchida(idFichaDestaquePreenchida, consultor);
            return redirect(FORM);
        }
    }

    private void carregarDadosFichaPreenchida(long idFichaDestaquePreenchida, ConsultorAgendaDestaque consultor) {
        FichaDestaquePreenchida fichaPreenchida = getGenericDao().findByPrimaryKey(FichaDestaquePreenchida.class,
                idFichaDestaquePreenchida);

        obj.setFichaDestaquePreenchida(fichaPreenchida);
        if (fichaPreenchida.getConsultor() == null && consultor != null) {
            fichaPreenchida.setConsultor(consultor);
        }

        carregarQuesitosItensPareceres();
    }

    private void carregarQuesitosItensPareceres() {
        if (obj != null && obj.getFichaDestaquePreenchida() != null) {
            FichaDestaquePreenchida fichaPreenchida = obj.getFichaDestaquePreenchida();
            fichaPreenchida.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaquePreenchida.class, "fichaPreenchida.id", fichaPreenchida.getId(), "quesitoArea.ordem", "ASC"));

            for (QuesitoFichaDestaquePreenchida quesito : fichaPreenchida.getQuesitos()) {
                if (quesito.getParecerArea() == null)
                    quesito.setParecerArea(new ParecerFichaDestaqueArea());

                quesito.setItens(getGenericDao().findByField(ItemFichaDestaquePreenchida.class, "quesitoFichaPreenchida.id", quesito.getId()));
                for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
                    if (item.getParecerArea() == null)
                        item.setParecerArea(new ParecerFichaDestaqueArea());
                }
                quesito.getQuesitoArea().setItens(getGenericDao().findByField(ItemFichaDestaqueArea.class, "quesitoArea.id", quesito.getQuesitoArea().getId(), "ordem", "ASC"));
                quesito.getQuesitoArea().setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "quesitoDestaqueArea.id", quesito.getQuesitoArea().getId(), "ordem", "ASC"));
            }

            fichaPreenchida.getFichaArea().setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "fichaDestaqueArea.id", fichaPreenchida.getFichaArea().getId(), "ordem", "ASC"));
            if (fichaPreenchida.getParecer() == null) {
                fichaPreenchida.setParecer(new ParecerFichaDestaqueArea());
            }
        }
    }

    public String getParecerLabel(List<ParecerFichaDestaqueArea> pareceres, final long selectedId) {
        ParecerFichaDestaqueArea parecer = (ParecerFichaDestaqueArea) CollectionUtils.find(pareceres, new Predicate() {
            @Override
            public boolean evaluate(Object object) {
                if (object instanceof ParecerFichaDestaqueArea) {
                    return ((ParecerFichaDestaqueArea) object).getId() == selectedId;
                }
                return false;
            }
        });

        if (parecer != null) {
            return parecer.getDescricao();
        }
        return "";
    }

    public String solicitarEstornoFicha() throws NegocioException, DAOException {
        if (!validarFichaCompleta()) {
            return null;
        }

        processador.solicitarEstono(
                obj.getFichaDestaquePreenchida(),
                obj.getMotivoSolicitacao(),
                getUsuarioLogado());

        addMensagemInformacao("Solicitação de Estorno de Ficha de Avaliação de Destaque efetuada com sucesso");
        return redirect(LISTA);
    }

    public String solicitarEstornoFichasSelecionadas() throws NegocioException, DAOException {
        if (!validarFichaCompleta()) {
            return null;
        }
        List<Long> idsFichas = new ArrayList<>();
        for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
            idsFichas.add(dto.getIdFichaDestaquePreenchida());
        }
        List<FichaDestaquePreenchida> fichas = getGenericDao().findByField(
                FichaDestaquePreenchida.class,
                "id",
                idsFichas);

        processador.solicitarEstornos(
                fichas,
                obj.getMotivoSolicitacao(),
                getUsuarioLogado());

        addMensagemInformacao("Solicitações de Estorno de Fichas de Avaliação de Destaque efetuadas com sucesso");
        return redirect(LISTA);
    }

    public String selecionarFichasParaEstorno() {
        if (validaFichasSelecionadas()) {
            List<Long> selectedIds = new ArrayList<>();
            for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
                if (dto.isSelecionado()) {
                    selectedIds.add(dto.getIdFichaDestaquePreenchida());
                }
            }
            return redirect(LISTA_ESTORNO + "?listaIdsSelecionados=" + selectedIds + "&idEvento=" + filtroIdEvento + "&idArea=" + filtroIdArea + "&");
        }
        return "";
    }

    private boolean validaFichasSelecionadas() {
        erros = new ListaMensagens();
        boolean existeFichaSelecionada = false;
        for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
            if (dto.isSelecionado()) {
                existeFichaSelecionada = true;

                if (dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA) {
                    erros.addErro("Somente fichas com situação homologada poderão ser disponibilizadas para estorno");
                }
            }
        }

        if (!agendaDao.existeAgendaAtivaByAreaEvento(idEventoConsulta, idAreaConsulta)) {
            erros.addErro("Não existe agenda ativa para avaliação de destaques");
        }

        if (!existeFichaSelecionada) {
            erros.addErro("Selecione pelo menos um registro");
        }

        if (!erros.isEmpty()) {
            addMensagens(erros);
        }

        return erros.isEmpty();
    }

    private boolean validarFichaCompleta() {
        erros = new ListaMensagens();
        ValidatorUtil.validateRequired(obj.getMotivoSolicitacao(), "Motivo da solicitação de estorno", erros);

        if (!agendaDao.existeAgendaAtivaByAreaEvento(filtroIdEvento, filtroIdArea)) {
            erros.addErro("Não existe agenda ativa para avaliação de destaques");
        }

        if (isCoordenadorArea()) {
            confirm.validate(erros);
        }

        if (!erros.isEmpty()) {
            addMensagens(erros);
        }

        return erros.isEmpty();
    }

    public Collection<SelectItem> getAreasAvaliacao() throws Exception {
        if (getUsuarioLogado().consultor() && isModuloConsultor()) {
            return toSelectItens(agendaDao.findAreasDeAgendasAtivasByConsultor(getUsuarioLogado().getConsultor().getPessoa().getId()), "id", "nome");
        }

        if (getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea()) {
            return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
        }

        return new ArrayList<>();
    }

    public Collection<SelectItem> getEventosIndicacao() {
        List<AreaAvaliacao> areas = new ArrayList<>();
        if (getUsuarioLogado().consultor() && isModuloConsultor()) {
            areas = agendaDao.findAreasDeAgendasAtivasByConsultor(
                    getUsuarioLogado().getConsultor().getPessoa().getId());
        } else if (getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea()) {
            areas = getUsuarioLogado().getCoordenadorArea().getAreas();
        }

        return toSelectItens(
                getDao(EventoIndicacaoDestaqueDao.class).findEventosComFichaValidadaByAreas(areas),
                "id",
                "nome");
    }

    public Collection<SelectItem> getComboSituacoes() {
        return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaDestaquePreenchida.class, "id", "ASC"), "id", "descricao");
    }

    public Collection<SelectItem> getConsultores() {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(agendaDao.findConsultoresByEventoIndicacaoAreaComAgendasAtivas(filtroIdEvento, filtroIdArea), "id", "nmPessoa");
    }

    public boolean isCheckEvento() {
        return checkEvento;
    }

    public void setCheckEvento(boolean checkEvento) {
        this.checkEvento = checkEvento;
    }

    public boolean isCheckArea() {
        return checkArea;
    }

    public void setCheckArea(boolean checkArea) {
        this.checkArea = checkArea;
    }

    public boolean isCheckSituacao() {
        return checkSituacao;
    }

    public void setCheckSituacao(boolean checkSituacao) {
        this.checkSituacao = checkSituacao;
    }

    public boolean isCheckConsultor() {
        return checkConsultor;
    }

    public void setCheckConsultor(boolean checkConsultor) {
        this.checkConsultor = checkConsultor;
    }

    public long getFiltroIdEvento() {
        return filtroIdEvento;
    }

    public void setFiltroIdEvento(long filtroIdEvento) {
        this.filtroIdEvento = filtroIdEvento;
    }

    public long getFiltroIdArea() {
        return filtroIdArea;
    }

    public void setFiltroIdArea(long filtroIdArea) {
        this.filtroIdArea = filtroIdArea;
    }

    public long getFiltroIdSituacao() {
        return filtroIdSituacao;
    }

    public void setFiltroIdSituacao(long filtroIdSituacao) {
        this.filtroIdSituacao = filtroIdSituacao;
    }

    public List<FichaDestaquePreenchidaDto> getFichasPreenchidas() {
        return fichasPreenchidas;
    }

    public void setFichasPreenchidas(List<FichaDestaquePreenchidaDto> fichasPreenchidas) {
        this.fichasPreenchidas = fichasPreenchidas;
    }

    public ControladorPaginacaoListagem getComponentePaginacao() {
        return componentePaginacao;
    }

    public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
        this.componentePaginacao = componentePaginacao;
    }

    public long getFiltroIdPessoaConsultor() {
        return filtroIdPessoaConsultor;
    }

    public void setFiltroIdPessoaConsultor(long filtroIdPessoaConsultor) {
        this.filtroIdPessoaConsultor = filtroIdPessoaConsultor;
    }

    public String getDescricaoColunaTitulo() {
        return descricaoColunaTitulo;
    }

    public void setDescricaoColunaTitulo(String descricaoColunaTitulo) {
        this.descricaoColunaTitulo = descricaoColunaTitulo;
    }

    public boolean isExibeColunaAutor() {
        return exibeColunaAutor;
    }

    public void setExibeColunaAutor(boolean exibeColunaAutor) {
        this.exibeColunaAutor = exibeColunaAutor;
    }

    public boolean isExibeColunaDocente() {
        return exibeColunaDocente;
    }

    public void setExibeColunaDocente(boolean exibeColunaDocente) {
        this.exibeColunaDocente = exibeColunaDocente;
    }

    public String getTituloTipoDestaque() {
        if (obj == null || obj.getFichaDestaquePreenchida() == null) {
            return "";
        }
        FichaDestaquePreenchida fichaPreenchida = obj.getFichaDestaquePreenchida();

        if (fichaPreenchida.getIndicacaoEgresso() != null) {
            return "Egresso de destaque";
        }

        if (fichaPreenchida.getIndicacaoProducao() != null && fichaPreenchida.getIndicacaoProducao().getAddProducao() != null) {
            if (fichaPreenchida.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO) {
                return "Trabalho de conclusão de destaque";
            } else {
                return "Produção intelectual de destaque";
            }
        }
        return "";
    }

    public String getTituloParecerFicha() {
        if (obj == null || obj.getFichaDestaquePreenchida() == null) {
            return "";
        }
        FichaDestaquePreenchida fichaPreenchida = obj.getFichaDestaquePreenchida();

        if (fichaPreenchida.getIndicacaoEgresso() != null) {
            return "Parecer para o egresso";
        }

        if (fichaPreenchida.getIndicacaoProducao() != null && fichaPreenchida.getIndicacaoProducao().getAddProducao() != null) {
            if (fichaPreenchida.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO) {
                return "Parecer para o trabalho de conclusão";
            } else {
                return "Parecer para a produção intelectual";
            }
        }

        return "";
    }

    public boolean isIndicacaoEgresso() {
        return obj != null && obj.getFichaDestaquePreenchida().getIndicacaoEgresso() != null;
    }

    public boolean isIndicacaoProducao() {
        return obj != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao() != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao().getAddProducao() != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao().getAddProducao().getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO;
    }

    public boolean isIndicacaoTrabalhoConclusao() {
        return obj != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao() != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao().getAddProducao() != null &&
                obj.getFichaDestaquePreenchida().getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO;
    }

    public Collection<SelectItem> getComboPareceres(List<ParecerFichaDestaqueArea> pareceres) {
        return toSelectItens(CloneUtil.clone(pareceres), "id", "descricao");
    }

    public boolean isCoordenadorArea() {
        CoordenacaoArea coordenacaoArea = getUsuarioLogado().getCoordenadorArea();
        FichaDestaquePreenchida fichaPreenchida = obj.getFichaDestaquePreenchida();
        return coordenacaoArea != null &&
                (
                        fichaPreenchida == null
                                || fichaPreenchida.getFichaArea() == null
                                || fichaPreenchida.getFichaArea().getArea().getId() == coordenacaoArea.getAreaAvaliacao().getId()
                ) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;

    }

    public boolean isCoordenadorAreaListagem() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (idAreaConsulta > 0 && idAreaConsulta == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
    }

    public String getJustificativaHomologacaoEmBloco() {
        return justificativaHomologacaoEmBloco;
    }

    public void setJustificativaHomologacaoEmBloco(String justificativaHomologacaoEmBloco) {
        this.justificativaHomologacaoEmBloco = justificativaHomologacaoEmBloco;
    }

}
