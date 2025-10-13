package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ParecerFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.QuesitoFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.relatorio.RelatorioFichaClassificacaoDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;


@SucupiraScoped
public class VisualizarFichaAvaliacaoDestaquePreenchidaMBean extends SucupiraMBean<FichaDestaquePreenchida> {

    private static final String FORM = "/classificacao_producao/preencher_ficha_destaque/formPreencherFichaDestaque";

    private static final String TRANSACAO = "sucupira_acompanhamentoFichaDestaques_consultar";

    @Inject
    private AgendaAvaliacaoDestaqueDao agendaDao;

    @Inject
    private FichaDestaquePreenchidaDao dao;

    @Inject
    private ControladorPaginacaoListagem componentePaginacao;

    @EJB
    private ProcessadorFichaDestaquePreenchida processador;

    /**
     * Responsável pelas validações de de dados de CPF e senha
     */
    @Inject
    private ConfirmacaoCpfSenha confirm;

    private boolean checkEvento;
    private boolean checkArea;
    private boolean checkSituacao;
    private boolean checkConsultor;
    private boolean checkPrograma;
    private boolean checkInstituicao;
    private boolean checkModalidade;
    private boolean checkAreaBasica;
    private boolean checkTitulo;
    private boolean checkDocente;

    private long filtroIdEvento;
    private long filtroIdArea;
    private long filtroIdSituacao;
    private long filtroIdPessoaConsultor;
    private long filtroIdDocente;
    private long filtroIdModalidade;
    private String filtroTituloObra;
    
    private long idAreaConsulta;
    private long idEventoConsulta;
    
    private AreaConhecimento area;
    private Programa programa;
    private InstituicaoEnsino ies;
    private List<SelectItem> programas;
    private EventoIndicacaoDestaque evento;
	private boolean isRealizarConsulta;
   
    private String descricaoColunaTitulo;
    private boolean exibeColunaAutor;
    private boolean exibeColunaDocente;

    private List<FichaDestaquePreenchidaDto> fichasPreenchidas;
    private List<FichaDestaquePreenchidaDto> fichasSelecionadasParaHomologacao;
    private List<Long> idsFichasPreenchidas = new ArrayList<>();

    private String justificativaHomologacaoEmBloco;

    private boolean homologar;
    
    private int ordenacaoColuna;

    @PostConstruct
    public void init() throws Exception {

    	if(getModuloAtual() != Modulo.PORTAL_COORDENADOR_AREA && getModuloAtual() != Modulo.PORTAL_CONSULTOR)
    		checkTransacao(TRANSACAO);

        if (isExisteParametro("filtroIdEvento") || isExisteParametro("filtroIdArea") 
        		|| isExisteParametro("filtroIdSituacao") || isExisteParametro("filtroIdPessoaConsultor")
        			|| isExisteParametro("filtroIdDocente") || isExisteParametro("filtroIdModalidade")
        				|| isExisteParametro("filtroTituloObra") || isExisteParametro("programaId")
        					|| isExisteParametro("iesId") || isExisteParametro("areaBasicaId")
        						|| isExisteParametro("programaNome") || isExisteParametro("iesNome")
        							|| isExisteParametro("areaBasicaNome") || isExisteParametro("isRealizarConsulta")) {

            filtroIdEvento = isExisteParametro("filtroIdEvento") ? getParameterLong("filtroIdEvento") : 0;
            filtroIdArea = isExisteParametro("filtroIdArea") ? getParameterLong("filtroIdArea") : 0;
            filtroIdSituacao = isExisteParametro("filtroIdSituacao") ? getParameterLong("filtroIdSituacao") : 0;
            filtroIdPessoaConsultor = isExisteParametro("filtroIdPessoaConsultor") ? getParameterLong("filtroIdPessoaConsultor") : 0;
            
            filtroIdDocente = isExisteParametro("filtroIdDocente") ? getParameterLong("filtroIdDocente") : 0;
            filtroIdModalidade = isExisteParametro("filtroIdModalidade") ? getParameterLong("filtroIdModalidade") : 0;
            filtroTituloObra = isExisteParametro("filtroTituloObra") ? getParameter("filtroTituloObra") : "";
            ordenacaoColuna = isExisteParametro("ordenacaoColuna") ? getParameterInt("ordenacaoColuna") : 0;
            
            long programaId = isExisteParametro("programaId") ? getParameterLong("programaId") : 0;
            long iesId = isExisteParametro("iesId") ? getParameterLong("iesId") : 0;
            long areaBasicaId = isExisteParametro("areaBasicaId") ? getParameterLong("areaBasicaId") : 0;
            String nomePrograma = isExisteParametro("programaNome") ? getParameter("programaNome") : "";
            String nomeIes = isExisteParametro("iesNome") ? getParameter("iesNome") : "";
            String nomeArea = isExisteParametro("areaBasicaNome") ? getParameter("areaBasicaNome") : "";
            
            isRealizarConsulta = isExisteParametro("isRealizarConsulta") ? getParameterBoolean("isRealizarConsulta"): false;
            
            programa = new Programa();
            ies = new InstituicaoEnsino();
            area = new AreaConhecimento();

            programa.setId(programaId);
            programa.setNome(nomePrograma);
            
            ies.setId(iesId);
            ies.setNmPessoa(nomeIes);
            
            area.setId(areaBasicaId);
            area.setNome(nomeArea);
            
            checkEvento = true;
            checkArea = true;
            checkSituacao = filtroIdSituacao > 0;
            checkConsultor = filtroIdPessoaConsultor > 0;

            checkDocente = filtroIdDocente > 0;
            checkModalidade = filtroIdModalidade > 0;
            checkTitulo = ValidatorUtil.isNotEmpty(filtroTituloObra);
            checkPrograma = programaId > 0;
            checkInstituicao = iesId > 0;
            checkAreaBasica = areaBasicaId > 0;
            
            atualizaTipoEvento();
            atualizarProgramasListagem(null);
        } else {
            checkEvento = true;
            checkArea = true;
            checkSituacao = false;
            checkConsultor = false;
            
            checkDocente = false;
            checkModalidade = false;
            checkTitulo = false;
            checkPrograma = false;
            checkInstituicao = false;
            checkAreaBasica = false;

            filtroIdEvento = 0;
            filtroIdArea = 0;
            filtroIdSituacao = 0;
            filtroIdPessoaConsultor = 0;
            descricaoColunaTitulo = "";
            
            filtroIdDocente = 0;
            filtroIdModalidade = 0;
            filtroTituloObra = "";
            
            programa = new Programa();
            ies = new InstituicaoEnsino();
            area = new AreaConhecimento();

            fichasPreenchidas = new ArrayList<>();
        }

        if (isExisteParametro("idIndicacaoSelecionar"))
            selecionarFicha();

        if (isExisteParametro("idIndicacaoVisualizar"))
            visualizarFicha();

        //fichasSelecionadasParaHomologacao = new ArrayList<>();
    }

    public void visualizarFicha() {
        long idIndicacao = getParameterLong("idIndicacaoVisualizar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        populaFichaDestaque(idIndicacao, idEvento, idArea, isIndicacaoEgresso, existeFicha);
    }

    private void populaFichaDestaque(long idIndicacao, long idEvento, long idArea, boolean isIndicacaoEgresso, boolean existeFicha) {
        if (!existeFicha) {
            FichaAvaliacaoDestaqueArea fichaArea = getDao(FichaAvaliacaoDestaqueAreaDao.class).findFichaAreaByEventoArea(idEvento, idArea);
            carregarQuesitosItensPareceres();
            if (obj == null) {
                obj = new FichaDestaquePreenchida();
                obj.setParecer(new ParecerFichaDestaqueArea());
                obj.setQuesitos(new ArrayList<QuesitoFichaDestaquePreenchida>());

                if (ValidatorUtil.isNotEmpty(fichaArea.getQuesitos())) {
                    for (QuesitoFichaDestaqueArea quesitoArea : fichaArea.getQuesitos()) {

                        QuesitoFichaDestaquePreenchida quesito = new QuesitoFichaDestaquePreenchida();
                        quesito.setQuesitoArea(quesitoArea);
                        quesito.setParecerArea(new ParecerFichaDestaqueArea());

                        for (ItemFichaDestaqueArea itemArea : quesitoArea.getItens()) {
                            ItemFichaDestaquePreenchida item = new ItemFichaDestaquePreenchida();
                            item.setParecerArea(new ParecerFichaDestaqueArea());
                            item.setItemArea(itemArea);
                        }
                    }
                }
            }

            if (isIndicacaoEgresso)
                obj.setIndicacaoEgresso(getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, idIndicacao));
            else
                obj.setIndicacaoProducao(getGenericDao().findByPrimaryKey(IndicacaoDestaqueProducao.class, idIndicacao));

        } else {
            carregarDadosFichaPreenchida(isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0, null);
        }
    }

    public String selecionarFicha() throws DAOException {
        iniciarConversacao();

        long idIndicacao = getParameterLong("idIndicacaoSelecionar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
//        long idFicha = getParameterLong("idFicha");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(idEvento, idArea, getUsuarioLogado().getPessoaFisica().getId());
        if (!existeFicha) {
            FichaAvaliacaoDestaqueArea fichaArea = getDao(FichaAvaliacaoDestaqueAreaDao.class).findFichaAreaByEventoArea(idEvento, idArea);

            if (fichaArea != null) {
                obj = processador.criarFichaPreenchimento(fichaArea, consultor, isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0);
            }

            carregarQuesitosItensPareceres();

            if (isIndicacaoEgresso)
                obj.setIndicacaoEgresso(getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, idIndicacao));
            else
                obj.setIndicacaoProducao(getGenericDao().findByPrimaryKey(IndicacaoDestaqueProducao.class, idIndicacao));


        } else {
            carregarDadosFichaPreenchida(isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0, consultor);
        }

        return redirect(FORM);
    }

    private void carregarDadosFichaPreenchida(long idIndicacaoEgresso, long idIndicacaoProducao, ConsultorAgendaDestaque consultor) {
        if (idIndicacaoEgresso > 0) {
            obj = getGenericDao().findByExactField(FichaDestaquePreenchida.class, "indicacaoEgresso.id", idIndicacaoEgresso);
        } else if (idIndicacaoProducao > 0) {
            obj = getGenericDao().findByExactField(FichaDestaquePreenchida.class, "indicacaoProducao.id", idIndicacaoProducao);
        }

        if (obj.getConsultor() == null && consultor != null) {
            obj.setConsultor(consultor);
        }
        carregarQuesitosItensPareceres();
    }

    private void carregarQuesitosItensPareceres() {
        if (obj != null) {
            obj.setQuesitos(getDao(QuesitoFichaDestaquePreenchidaDao.class).findByFichaPreenchida(obj.getId()));

            for (QuesitoFichaDestaquePreenchida quesito : obj.getQuesitos()) {
                if (quesito.getParecerArea() == null)
                    quesito.setParecerArea(new ParecerFichaDestaqueArea());

                quesito.setItens(getDao(ItemFichaDestaquePreenchidaDao.class).findByQuesitoFichaPreenchida(quesito.getId()));
                for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
                    if (item.getParecerArea() == null)
                        item.setParecerArea(new ParecerFichaDestaqueArea());
                }

                quesito.getQuesitoArea().setItens(getDao(ItemFichaDestaqueAreaDao.class).findByQuesitoArea(quesito.getQuesitoArea().getId()));
                quesito.getQuesitoArea().setPareceres(getDao(ParecerFichaDestaqueAreaDao.class).findByQuesito(quesito.getQuesitoArea().getId()));
            }

            obj.getFichaArea().setPareceres(getDao(ParecerFichaDestaqueAreaDao.class).findByFicha(obj.getFichaArea().getId()));

            if (obj.getParecer() == null)
                obj.setParecer(new ParecerFichaDestaqueArea());
        }
    }

    public Collection<SelectItem> getComboSituacoes() throws Exception {
        return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaDestaquePreenchida.class, "id", "ASC"), "id", "descricao");
    }

    public Collection<SelectItem> getConsultores() throws Exception {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(agendaDao.findConsultoresByEventoIndicacaoAreaComAgendasAtivas(filtroIdEvento, filtroIdArea), "id", "nmPessoa");
    }
    
    public Collection<SelectItem> getDocentes() throws Exception {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(getDao(IndicacaoDestaqueDocenteDao.class).findDocentesComIndicacaoByEventoArea(filtroIdEvento, filtroIdArea), "id", "nome");
    }
    
    public void atualizaTipoEvento() throws Exception {
        if (filtroIdEvento != 0)
        	evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
    }
    
    public Collection<SelectItem> getModalidades() throws Exception {
        return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "id", "ASC"), "id", "nome");
    }
    
	public List<SelectItem> autocompleteAreaBasica(String nome) throws Exception {
		return toSelectItens(getDao(AreaConhecimentoDao.class).findAutoCompleteAreaConhecimento(nome), "id", "nome") ;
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
        if (obj == null)
            return "";

        if (obj.getIndicacaoEgresso() != null)
            return "Egresso de destaque";
        if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
            if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
                return "Trabalho de conclusão de destaque";
            else
                return "Produção intelectual de destaque";
        }

        return "";
    }

    public String getTituloParecerFicha() {
        if (obj == null)
            return "";

        if (obj.getIndicacaoEgresso() != null)
            return "Parecer para o egresso";

        if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
            if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
                return "Parecer para o trabalho de conclusão";
            else
                return "Parecer para a produção intelectual";
        }

        return "";
    }

    public String getTituloProducao() {
        if (obj == null)
            return "";

        if (obj.getIndicacaoEgresso() != null)
            return "Egresso de Destaque";

        if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
            if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
                return "Trabalho de Conclusão de Destaque";
            else
                return "Produção Intelectual de Destaque";
        }

        return "";
    }

    public boolean isIndicacaoEgresso() {
        return obj != null && obj.getIndicacaoEgresso() != null;
    }

    public boolean isIndicacaoProducao() {
        return obj != null &&
                obj.getIndicacaoProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO;
    }
    
    public boolean renderizarIndicacaoProducao(FichaDestaquePreenchidaDto destaquePreenchidaDto) {
        return destaquePreenchidaDto.getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO && !destaquePreenchidaDto.isEventoEgresso();
    }    

    public boolean isIndicacaoTrabalhoConclusao() {
        return obj != null &&
                obj.getIndicacaoProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO;
    }
    
    public boolean renderizarIndicacaoTrabalhoConclusao(FichaDestaquePreenchidaDto destaquePreenchidaDto) {
        return destaquePreenchidaDto.getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO && !destaquePreenchidaDto.isEventoEgresso();
    }    

    public Collection<SelectItem> getComboPareceres(List<ParecerFichaDestaqueArea> pareceres) throws Exception {
        return toSelectItens(CloneUtil.clone(pareceres), "id", "descricao");
    }

    public boolean isCoordenadorArea() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (obj.getFichaArea() == null || obj.getFichaArea().getArea().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;

    }
    
    public boolean isCoordenadorAreaHomologacao() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (obj.getFichaArea() == null || obj.getFichaArea().getArea().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA && this.homologar;

    }

    public boolean isCoordenadorAreaListagem() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (idAreaConsulta > 0 && idAreaConsulta == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
    }
    
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programa = new Programa();
	}
	
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{		
		
		if(ies != null && ies.getId() > 0) {
			checkInstituicao = true;
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
		}
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

    public boolean isHomologar() {
        return homologar;
    }

    public void setHomologar(boolean homologar) {
        this.homologar = homologar;
    }

    public String getJustificativaHomologacaoEmBloco() {
        return justificativaHomologacaoEmBloco;
    }

    public void setJustificativaHomologacaoEmBloco(String justificativaHomologacaoEmBloco) {
        this.justificativaHomologacaoEmBloco = justificativaHomologacaoEmBloco;
    }

    public List<FichaDestaquePreenchidaDto> getFichasSelecionadasParaHomologacao() {
        return fichasSelecionadasParaHomologacao;
    }

    public void setFichasSelecionadasParaHomologacao(List<FichaDestaquePreenchidaDto> fichasSelecionadasParaHomologacao) {
        this.fichasSelecionadasParaHomologacao = fichasSelecionadasParaHomologacao;
    }

    public List<Long> getIdsFichasPreenchidas() {
        return idsFichasPreenchidas;
    }

    public void setIdsFichasPreenchidas(List<Long> idsFichasPreenchidas) {
        this.idsFichasPreenchidas = idsFichasPreenchidas;
    }

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckAreaBasica() {
		return checkAreaBasica;
	}

	public void setCheckAreaBasica(boolean checkAreaBasica) {
		this.checkAreaBasica = checkAreaBasica;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public long getFiltroIdDocente() {
		return filtroIdDocente;
	}

	public void setFiltroIdDocente(long filtroIdDocente) {
		this.filtroIdDocente = filtroIdDocente;
	}

	public long getFiltroIdModalidade() {
		return filtroIdModalidade;
	}

	public void setFiltroIdModalidade(long filtroIdModalidade) {
		this.filtroIdModalidade = filtroIdModalidade;
	}

	public String getFiltroTituloObra() {
		return filtroTituloObra;
	}

	public void setFiltroTituloObra(String filtroTituloObra) {
		this.filtroTituloObra = filtroTituloObra;
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public boolean isRealizarConsulta() {
		return isRealizarConsulta;
	}

	public void setRealizarConsulta(boolean isRealizarConsulta) {
		this.isRealizarConsulta = isRealizarConsulta;
	}

    public synchronized void gerarRelatorio(FichaDestaquePreenchidaDto fichaDestaquePreenchidaDTO) throws Exception {

        long idIndicacao = getParameterLong("idIndicacaoVisualizar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        populaFichaDestaque(idIndicacao, idEvento, idArea, isIndicacaoEgresso, existeFicha);
        FichaDestaquePreenchida fichaDestaquePreenchida = obj;

        SucupiraTempFile retorno = new RelatorioFichaClassificacaoDestaque()
                .gerar(fichaDestaquePreenchidaDTO,
                fichaDestaquePreenchida,
                getTituloParecerFicha(),
                getUsuarioRequisicao(false),
                new String[]{"FICHA DE AVALIAÇÃO DE DESTAQUE",
                        getTituloProducao()
        });
        SucupiraTempFile relatorioComMarca = SucupiraPdfReportIText.adicionaMarcaDagua(retorno, getUsuarioRequisicao(false), false);

        realizarDownloadNewTab(relatorioComMarca,"pdf","RelatorioFichaAvaliacaoDestaque");

        relatorioComMarca.delete();
        retorno.delete();
    }

    public String realizarDownloadNewTab(File arquivo, String extensao, String nomeArquivo)  throws Exception{
        try(InputStream is = new FileInputStream(arquivo)){
            OutputStream out = getCurrentResponse().getOutputStream();
            int c = 0;
            byte[] buf = new byte[8192];
            while((c = is.read(buf, 0, buf.length)) > 0){
                out.write(buf, 0, c);
                out.flush();
            }
            getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "." + extensao + "\"");
            getFacesContext().responseComplete();
        }
        return null;
    }

    protected String getUsuarioRequisicao(boolean publico){

        String identificador = "", nome = "", logadoComo = "";
        if (publico && ValidatorUtil.isNotEmpty(getUsuarioPublico())){
            IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(getUsuarioPublico().getId(), TipoIdentificadorRegistrado.CPF.getId());
            if (ValidatorUtil.isNotEmpty(ir))
                identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
            else
                identificador = "(CPF NÃO ENCONTRADO)";
            nome = "USUÁRIO PÚBLICO";
        } else if (ValidatorUtil.isNotEmpty(getModuloObjAtual()) && ValidatorUtil.isNotEmpty(getUsuarioLogado())){

            Usuario pessoaLogada;
            if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getUsuarioLogado())){
                pessoaLogada = getUsuarioLogado().getUsuarioLogado();
                logadoComo = " - LOGADO COMO: "+getUsuarioLogado().getNome();
            } else {
                pessoaLogada = getUsuarioLogado();
            }

            IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaLogada.getId(), TipoIdentificadorRegistrado.CPF.getId());
            if (ValidatorUtil.isNotEmpty(ir))
                identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
            else
                identificador = "(CPF NÃO ENCONTRADO)";
            nome = "GERADO POR: " + pessoaLogada.getNome().toUpperCase();
        }

        return nome + " " + identificador + " " + logadoComo;
    }




}
