package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.mbean.IConsultadorSolicitacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoDao;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar uma consulta geral das solicitações de coordenador
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class ConsultaSolicitacoesMBean extends ProgramaIesMBean<SolicitacaoCoordenador> {


    public ConsultaSolicitacoesMBean(){
        reset();
    }

    private final static String CONSULTA = "/portais/coord_programa/solicitacoes/consultaSolicitacoes";

    private final static String VIEW = "/portais/coord_programa/solicitacoes/nome/view";

    /** Responsável pelas consultas de alteração de curso/programa feitas pelo coordenador */
    @Inject
    private SolicitacaoDao dao;

    @Inject
    private HistoricoSolicitacaoDao historicoSolicitacaoDao;

    @Inject
    private ArquivoMBean arquivoMBean;

    /** Indica as consultas de solicitação do coordenador */
    private IConsultadorSolicitacao<SolicitacaoCoordenador> consultador;

    private Arquivo arquivoSolicitacaoAlteracao;

    private Arquivo arquivoPortariaCNE;

    /** Indica se a consulta é pelo número/ano da solicitação */
    private boolean checkNumeroAno;

    /** Indica se a consulta é pelo tipo da solicitação */
    private boolean checkTipo;

    /** Indica se a consulta é pela instituição de ensino */
    private boolean checkIes;

    /** Indica se a consulta é pelo programa */
    private boolean checkPrograma;

    /** Indica se a consulta é pela área de avaliação do programa */
    private boolean checkAreaAvaliacao;

    /** Indica se a consulta é pela situação da solicitação */
    private boolean checkSituacao;

    /** Indica se a consulta é pelo período da solicitação */
    private boolean checkPeriodo;

    /** Indica se a consulta é pela modalidade */
    private boolean checkModalidade;

    /** Indica se o campo de consulta para a Instituição de ensino será desabilitado */
    private boolean renderedIes;

    /** Indica se o campo de consulta para o programa será renderizado */
    private boolean renderedPrograma;

    /** Indica se o campo de consulta para a situação atual da solicitação será renderizado */
    private boolean renderedSituacao;

    /** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
    private boolean disabledTipo;

    /** Indica se o campo de consulta para a Instituição de ensino será desabilitado */
    private boolean disabledIes;

    /** Indica se o campo de consulta para a Área de Avaliação será desabilitado */
    private boolean disabledArea;

    /** Armazena o número da solicitação utilizado na consulta */
    private Long numero;

    /** Armazena o id da modalidade utilizado na consulta */
    private Long modalidade;

    /** Armazena o ano da solicitação utilizado na consulta */
    private Integer ano;

    /** Armazena o tipo da solicitação utilizado na consulta */
    private Long tipo;

    /** Armazena o programa utilizado na consulta */
    private Programa programa;

    /** Armazena a AreaAvaliacao utilizada na consulta */
    private AreaAvaliacao areaAvaliacao;

    /** Armazena a instituição de ensino utilizada na consulta */
    private InstituicaoEnsino ies;

    /** Armazena a situação da solicitação utilizada na consulta */
    private Integer situacao;

    /** Armazena outra situação da solicitação para ser utilizada na consulta */
    private Integer situacaoAux;

    /** Indica o período inicial utilizado na consulta */
    private Date dataInicial;

    /** Indica o período final utilizado na consulta */
    private Date dataFinal;

    /** Indica as solicitações encontradas na consulta */
    private Collection<SolicitacaoCoordenador> solicitacoes;

    /** Indica o caso de uso de homologar */
    private boolean homologacao;

    private boolean retorno;

    /** Indica o caso de uso de homologar */
    private boolean view;

    /** Indica os programas da instituição de ensino escolhida*/
    private List<SelectItem> programas;

    /** Indica as instituição de ensino associadas ao pro-reitor */
    private List<InstituicaoEnsino> instituicoesEnsino;

    private Long idModalidade = null;
    private Long numSol = null;
    private Integer anoSol = null;
    private Long idTipo = null;
    private List<InstituicaoEnsino> listaIdIes = null;
    private Long idPrograma = null;
    private Long idAreaAvaliacao = null;
    private Integer idSituacao = 0;
    private Date periodoInicial = null;
    private Date periodoFinal = null;
    private long[] situacoes;


    private List<StatusSolicitacao> listaStatus;



    /**
     * Inicializa os campos utilizados na consulta
     */
    public void reset(){
        solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        checkNumeroAno = false;
        checkTipo = false;
        checkIes = false;
        checkPrograma = false;
        checkAreaAvaliacao = false;
        checkSituacao = false;
        checkPeriodo = false;
        checkModalidade = false;


        renderedIes = true;
        renderedPrograma = true;
        renderedSituacao = true;
        disabledTipo = false;
        disabledArea = false;

        numero = null;
        ano = CalendarUtil.getAnoAtual();
        tipo = null;
        programa = new Programa();
        areaAvaliacao = new AreaAvaliacao();
        programas = new ArrayList<SelectItem>();
        ies = new InstituicaoEnsino();
        situacao = 0;
        situacaoAux = 0;
        dataInicial = null;
        dataFinal = null;
        modalidade = null;
        homologacao = false;
        retorno = false;
        view = false;

        instituicoesEnsino = new ArrayList<InstituicaoEnsino>();

        listaStatus = null;

        setPaginacao(new PaginacaoListagem(1));
    }

    /**
     * Responsável por redirecionar para a página da consulta
     *
     * @return
     */
    public String redirectConsulta(){
        return redirect(CONSULTA);
    }

    public boolean isExisteArquivoSolicitacao() {
        return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
    }

    public boolean isExisteArquivoPortariaCNE() {
        return ValidatorUtil.isNotEmpty(arquivoPortariaCNE);
    }

    /**
     * Responsável por selecionar uma solicitação
     *
     * @param solicitacao
     * @throws ArqException
     */
    public String selecionar(SolicitacaoCoordenador solicitacao) throws ArqException{
        consultador.setSolicitacaoSelecionada(solicitacao);
        return consultador.finalizarConsulta();
    }

    public String botaoSitRetornadaAtivo(SolicitacaoCoordenador solicitacao) throws ArqException{
        if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_VEICULO)){
            addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de veículos.");
            return null;
        }

        solicitacao.setBotaoRetornado(true);
        return selecionar(solicitacao);
    }

    public String botaoVisualizarAtivo(SolicitacaoCoordenador solicitacao) throws ArqException{
        solicitacao.setBotaoRetornado(false);
        consultador.setSolicitacaoSelecionada(solicitacao);
        
        return consultador.visualizacao();
    }

    /**
     * Método que seleciona a solicitação a partir da aba de solicitações do portal do coordenador
     *
     * @param solicitacao
     * @return
     * @throws ArqException
     */
    public String selecionarPortalCoordenador(SolicitacaoCoordenador solicitacao) throws ArqException{
        reset();
        solicitacao.setBotaoRetornado(true);
        consultador = getMBean(SolicitacaoHelper.getSolicitacao(solicitacao.getTipo().getId()));
        consultador.setSolicitacaoSelecionada(solicitacao);

        return consultador.finalizarConsulta();
    }

    /**
     * Responsável por visualizar uma solicitação
     *
     * @param solicitacao
     * @throws Exception
     */
    public String visualizar(SolicitacaoCoordenador solicitacao) throws Exception{
        try {
            if(homologacao){
                homologacao = false;
                getMBean(SolicitacaoHelper.getHomologacao(solicitacao.getTipo().getId())).iniciarConsulta();
            }
            else{
                getMBean(SolicitacaoHelper.getSolicitacao(solicitacao.getTipo().getId())).iniciarConsulta();
                view = true;
            }
        } catch (Exception e) {
            throw new Exception("Não existe este tipo de solicitação.",e);
        }

        consultador.setSolicitacaoSelecionada(solicitacao);
        
        return consultador.visualizacao();
    }


    public String visualizarSolicitacoes(SolicitacaoCoordenador solicitacaoCoordenador) {

        return null;
    }

    /**
     * Responsável por iniciar a homologação de uma solicitação
     *
     * @param solicitacao
     * @throws Exception
     */
    public String homologar(SolicitacaoCoordenador solicitacao) throws Exception{
        try {
            getMBean(SolicitacaoHelper.getHomologacao(solicitacao.getTipo().getId())).iniciarConsulta();
        } catch (Exception e) {
            throw new Exception("Não existe este tipo de solicitação.");
        }

        consultador.setSolicitacaoSelecionada(solicitacao);
        homologacao = true;

        return consultador.finalizarConsulta();
    }

    /**
     * Responsável por consultar as solicitações
     *
     * @return
     * @throws Exception
     */
    public String consultar() throws Exception{
        numSol = null;
        anoSol = null;
        idTipo = null;
        listaIdIes = new ArrayList<InstituicaoEnsino>();
        idPrograma = null;
        idAreaAvaliacao = null;
        idSituacao = 0;
        periodoInicial = null;
        periodoFinal = null;
        idModalidade = null;


        if(isModuloCoordenadorPrograma()) {
            idPrograma = getProgramaAtual().getId();
        }

        ListaMensagens lista = new ListaMensagens();

        if(checkNumeroAno) {
            if(ValidatorUtil.isEmpty(ano))
                ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);

            numSol = numero;
            anoSol = ano;
        }

        if(checkTipo){
            ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Solicitação", lista);
            idTipo = tipo;
        }

        if(ValidatorUtil.isEmpty(idTipo)) {
            idTipo = TipoSolicitacao.MUDANCA_NOME;
        }

        if(checkIes){
            ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
            listaIdIes.add(ies);
        } else {
            listaIdIes.addAll(instituicoesEnsino);
        }

        if(checkPrograma){
            ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
            idPrograma = programa.getId();
        }

        if(checkAreaAvaliacao){
            ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
            idAreaAvaliacao = areaAvaliacao.getId();
        }

        situacoes = new long[]{};
        if(checkSituacao){
            ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
            idSituacao = situacao;
            situacoes = new long[]{idSituacao, situacaoAux};
        }

        if( checkModalidade ) {
            ValidatorUtil.validateRequiredIdCampoBusca(this.modalidade, "Modalidade", lista);
            idModalidade = this.modalidade;
        }

        if(checkPeriodo){
            periodoInicial = dataInicial;
            periodoFinal = dataFinal;
            ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", lista);
            ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", lista);
        }

        if(!lista.isEmpty()){
            addMensagens(lista);
            return CONSULTA;
        }


        getPaginacao().setPaginaAtual(1);
        carregarDadosListagem();


        if(solicitacoes.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

        return redirect(CONSULTA);
    }

    /**
     * Método responsável por carregar os dados da listagem
     */
    @Override
    public void carregarDadosListagem() throws Exception{

        solicitacoes = dao.findGeralPaginacao(numSol,
                anoSol,
                listaIdIes,
                idPrograma,
                idAreaAvaliacao,
                idTipo,
                situacoes,
                periodoInicial, periodoFinal,
                idModalidade,
                getPaginacao());

    }

    /**
     * Responsável por recuperar as últimas solicitações cadastradas
     *
     * @throws SQLException
     * @throws Exception
     */
    public void getUltimasSolicitacoes() throws Exception{
        Long idIes = null;
        Long idPrograma = null;
        Integer idSituacao = null;

        if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA)){
            idIes = getUsuarioLogado().getProgramaIes().getInstituicaoEnsino().getId();
            idPrograma = getUsuarioLogado().getPrograma().getId();
        }
        else if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
            idSituacao = StatusSolicitacao.ENVIADA;
            idIes = getUsuarioLogado().getProReitor().getIesAtual().getId();
        }
        else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
            idSituacao = StatusSolicitacao.AUTORIZADA;

        solicitacoes = dao.findUltimasSolicitacoes(idIes, idPrograma, idSituacao, 10);
    }

    /**
     * Verifica se o caso de uso é de homologação
     */
    public void verificaHomologacao(){
        Boolean homologar = getParameterBoolean("homologar");
        if(homologar != null && homologar)
            homologacao = true;
        else
            homologacao = false;
    }

    /**
     * Autocomplete de programas
     *
     * @param codigoNome
     * @return
     * @throws Exception
     */
    public List<SelectItem> autocompletePrograma(String codigoNome) throws Exception{
        try {
            if(!ValidatorUtil.isEmpty(ies))
                return toSelectItens(getDao(ProgramaDao.class).
                        findByCodigoNomeIES(codigoNome, ies.getId()), "id", "descricao");
            else
                return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(codigoNome, true), "id", "descricao");
        } catch (Exception e) {
            throw new Exception();
        }
    }

    /**
     * Inicializa o programa ao selecionar uma Instituição de Ensino
     *
     * @param e
     */
    public void inicializaPrograma(AjaxBehaviorEvent e){
        if(ies.getId() > 0 && ies.getNmPessoa().isEmpty())
            ies = new InstituicaoEnsino();
        programa = new Programa();
    }

    /**
     * Recupera todos os tipos de solicitações
     *
     * @return
     * @throws Exception
     */
    public Collection<SelectItem> getTipos() throws Exception {
        Collection<SelectItem> itens = new ArrayList<SelectItem>();
        SelectItem i1 = new SelectItem(TipoSolicitacao.MUDANCA_NOME,"MUDANÇA DE NOME DE PROGRAMA/CURSO ");
        SelectItem i2 = new SelectItem(TipoSolicitacao.MUDANCA_NOME_PROGRAMA,"MUDANÇA DE NOME DE PROGRAMA");
        SelectItem i3 = new SelectItem(TipoSolicitacao.MUDANCA_NOME_CURSO,"MUDANÇA DE NOME DE CURSO ");
        itens.add(i1);
        itens.add(i2);
        itens.add(i3);
        return itens;
    }

    /**
     * Recupera todas as situações das solicitações
     *
     * @return
     * @throws Exception
     */
    public Collection<SelectItem> getSituacoes() throws Exception {
        if (ValidatorUtil.isEmpty(listaStatus))
            return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");

        return toSelectItens(listaStatus, "status", "descricao");
    }

    /**
     * Método utilizado por retorna a listagem de Programa associados a IES selecionada
     *
     * @return
     * @throws ConfiguracaoAmbienteException
     * @throws Exception
     */
    public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
        checkIes = true;

        if(ies != null && ies.getId() != 0)
            programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
        else
            programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
    }

    public List<SelectItem> getComboProgramas() throws Exception{
        return programas;
    }

    public List<SelectItem> getIesCombo() throws Exception{
        return toSelectItens(instituicoesEnsino, "id", "nmPessoa");
    }

    /**
     * Retora a modalidade acadêmica
     *
     * @return
     * @throws Exception
     */
    public Collection<SelectItem> getModalidadeAcademica() throws Exception {
        Collection<SelectItem> itens = new ArrayList<SelectItem>();
        itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
        itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
        return itens;

    }

    /**
     * Verifica se é para mostrar a data de homologação da pró-reitoria
     * @return
     */
    public boolean isMostrarHomologacaoProReitor(){

        if(ValidatorUtil.isEmpty(tipo) || !isHomologacao() || !isModuloGestaoPPG())
            return false;

        TipoSolicitacao tpSolicitacao = new TipoSolicitacao();
        tpSolicitacao.setId(tipo.longValue());

        return tpSolicitacao.isMudancaNomeCurso() || tpSolicitacao.isMudancaNomePrograma() || tpSolicitacao.isMudancaNome();
    }    /**
     *
     * @return
     */
    public boolean isPermiteConsultarPorIESPrograma() {
        return getModuloAtual() == Modulo.PORTAL_GESTOR_CAPES;
    }

    /**
     * Verifica se o tipo é mudança de nome de curso
     * @return
     */
    public boolean isTipoMudancaNomeCurso(){
        if(tipo == null)
            return false;
        return tipo == TipoSolicitacao.MUDANCA_NOME_CURSO;
    }

    /**
     * Verifica se o tipo é mudança de nome de programa
     * @return
     */
    public boolean isTipoMudancaNomePrograma(){
        if(tipo == null)
            return false;
        return tipo == TipoSolicitacao.MUDANCA_NOME_PROGRAMA;
    }


    private void carregarDocumentos() throws ArqException {
        List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
        obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
        for (SolicitacaoDocumento d : documentos) {
            try {
                if (d.getTipoDocumento().getId() == TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO) {
                    arquivoSolicitacaoAlteracao = arquivoMBean.getArquivo(d.getIdDocumento());
                    d.setArquivo(arquivoSolicitacaoAlteracao);
                    obj.getDocumentos().add(d);
                } if (d.getTipoDocumento().getId() == TipoDocumento.ATO_NORMATIVO) {
                    arquivoPortariaCNE = arquivoMBean.getArquivo(d.getIdDocumento());
                    d.setArquivo(arquivoPortariaCNE);
                    obj.getDocumentos().add(d);
                }
            } catch (Exception e) {
                throw new ArqException(e);
            }
        }
    }



    public IConsultadorSolicitacao<SolicitacaoCoordenador> getConsultador() {
        return consultador;
    }

    public void setConsultador(IConsultadorSolicitacao<SolicitacaoCoordenador> consultador) {
        this.consultador = consultador;
    }

    public boolean isCheckNumeroAno() {
        return checkNumeroAno;
    }

    public void setCheckNumeroAno(boolean checkNumeroAno) {
        this.checkNumeroAno = checkNumeroAno;
    }

    public boolean isCheckTipo() {
        return checkTipo;
    }

    public void setCheckTipo(boolean checkTipo) {
        this.checkTipo = checkTipo;
    }

    public boolean isCheckIes() {
        return checkIes;
    }

    public void setCheckIes(boolean checkIes) {
        this.checkIes = checkIes;
    }

    public boolean isCheckPrograma() {
        return checkPrograma;
    }

    public void setCheckPrograma(boolean checkPrograma) {
        this.checkPrograma = checkPrograma;
    }

    public boolean isCheckSituacao() {
        return checkSituacao;
    }

    public void setCheckSituacao(boolean checkSituacao) {
        this.checkSituacao = checkSituacao;
    }

    public boolean isCheckPeriodo() {
        return checkPeriodo;
    }

    public void setCheckPeriodo(boolean checkPeriodo) {
        this.checkPeriodo = checkPeriodo;
    }

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public Long getTipo() {
        return tipo;
    }

    public void setTipo(Long tipo) {
        this.tipo = tipo;
    }

    public Programa getPrograma() {
        return programa;
    }

    public void setPrograma(Programa programa) {
        this.programa = programa;
    }

    public InstituicaoEnsino getIes() {
        return ies;
    }

    public void setIes(InstituicaoEnsino ies) {
        this.ies = ies;
    }

    public Integer getSituacao() {
        return situacao;
    }

    public void setSituacao(Integer situacao) {
        this.situacao = situacao;
    }

    public Date getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(Date dataInicial) {
        this.dataInicial = dataInicial;
    }

    public Date getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(Date dataFinal) {
        this.dataFinal = dataFinal;
    }

    public Collection<SolicitacaoCoordenador> getSolicitacoes() {
        return solicitacoes;
    }

    public void setSolicitacoes(Collection<SolicitacaoCoordenador> solicitacoes) {
        this.solicitacoes = solicitacoes;
    }

    public boolean isDisabledTipo() {
        return disabledTipo;
    }

    public void setDisabledTipo(boolean disabledTipo) {
        this.disabledTipo = disabledTipo;
    }

    public boolean isRenderedSituacao() {
        return renderedSituacao;
    }

    public void setRenderedSituacao(boolean renderedSituacao) {
        this.renderedSituacao = renderedSituacao;
    }

    public boolean isRenderedIes() {
        return renderedIes;
    }

    public void setRenderedIes(boolean renderedIes) {
        this.renderedIes = renderedIes;
    }

    public boolean isRenderedPrograma() {
        return renderedPrograma;
    }

    public void setRenderedPrograma(boolean renderedPrograma) {
        this.renderedPrograma = renderedPrograma;
    }

    public boolean isHomologacao() {
        return homologacao;
    }

    public void setHomologacao(boolean homologacao) {
        this.homologacao = homologacao;
    }

    public boolean isView() {
        return view;
    }

    public void setView(boolean view) {
        this.view = view;
    }

    public Integer getSituacaoAux() {
        return situacaoAux;
    }

    public void setSituacaoAux(Integer situacaoAux) {
        this.situacaoAux = situacaoAux;
    }

    public AreaAvaliacao getAreaAvaliacao() {
        return areaAvaliacao;
    }

    public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
        this.areaAvaliacao = areaAvaliacao;
    }

    public boolean isCheckAreaAvaliacao() {
        return checkAreaAvaliacao;
    }

    public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
        this.checkAreaAvaliacao = checkAreaAvaliacao;
    }

    public List<SelectItem> getProgramas() {
        return programas;
    }

    public void setProgramas(List<SelectItem> programas) {
        this.programas = programas;
    }

    public List<InstituicaoEnsino> getInstituicoesEnsino() {
        return instituicoesEnsino;
    }

    public void setInstituicoesEnsino(List<InstituicaoEnsino> instituicoesEnsino) {
        this.instituicoesEnsino = instituicoesEnsino;
    }

    public boolean isDisabledIes() {
        return disabledIes;
    }

    public void setDisabledIes(boolean disabledIes) {
        this.disabledIes = disabledIes;
    }

    public boolean isCheckModalidade() {
        return checkModalidade;
    }

    public void setCheckModalidade(boolean checkModalidade) {
        this.checkModalidade = checkModalidade;
    }

    public Long getModalidade() {
        return modalidade;
    }

    public void setModalidade(Long modalidade) {
        this.modalidade = modalidade;
    }

    public boolean isDisabledArea() {
        return disabledArea;
    }

    public void setDisabledArea(boolean disabledArea) {
        this.disabledArea = disabledArea;
    }

    public List<StatusSolicitacao> getListaStatus() {
        return listaStatus;
    }

    public void setListaStatus(List<StatusSolicitacao> listaStatus) {
        this.listaStatus = listaStatus;
    }

    public boolean isRetorno() {
        return retorno;
    }

    public void setRetorno(boolean retorno) {
        this.retorno = retorno;
    }

    public Arquivo getArquivoSolicitacaoAlteracao() {     return arquivoSolicitacaoAlteracao;  }

    public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {      this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;  }

    public Arquivo getArquivoPortariaCNE() {   return arquivoPortariaCNE;  }

    public void setArquivoPortariaCNE(Arquivo arquivoPortariaCNE) {    this.arquivoPortariaCNE = arquivoPortariaCNE;  }
}
