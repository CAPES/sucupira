package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentosCoordenadorAreaAvaliacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentoCoordenadorAreaAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named("consultadorDocumentosCoordAreaMBean")
@ConversationScoped
public class ConsultadorDocumentosCoordAreaMBean extends SucupiraMBean<DocumentoCoordenadorAreaAvaliacao> {

    private static final String CONSULTA = "/portais/coord_area/documentoAreaAvaliacao/consultadorDocumentosCoordArea";

    List<DocumentoCoordenadorAreaAvaliacao> documentosCoordenacaoAreaAvaliacao;

    public List<DocumentoCoordenadorAreaAvaliacao> getDocumentosCoordenacaoAreaAvaliacao() {
        return documentosCoordenacaoAreaAvaliacao;
    }

    public void setDocumentosCoordenacaoAreaAvaliacao(List<DocumentoCoordenadorAreaAvaliacao> documentosCoordenacaoAreaAvaliacao) {
        this.documentosCoordenacaoAreaAvaliacao = documentosCoordenacaoAreaAvaliacao;
    }

    /**
     * Variáveis utilizadas para determinar se quais filtros estão ativos para consulta
     */
    private boolean checkAno;
    private boolean checkPeriodo;
    private boolean checkAssunto;
    private boolean checkPalavrasChave;

    /**
     * Variáveis utilizadas como parâmetros para obter filtros de consulta
     */
    private Integer anoDocumento;
    private Date dataInicio;
    private Date dataFim;
    private String assuntoDocumento;
    private String palavrasChave;


    /**
     * Variáveis utilizadas como parâmetros para consulta
     */
    private long idAreaAvaliacaoConsulta;
    private Integer anoDocumentoConsulta;
    private Date dataInicioConsulta;
    private Date dataFimConsulta;
    private String assuntoDocumentoConsulta;
    private String palavrasChaveConsulta;


    /**
     * Responsável por inicializar os objetos
     */
    @PostConstruct
    private void reset() {

        documentosCoordenacaoAreaAvaliacao = new ArrayList<>();
        checkAno = false;
        checkPeriodo = false;
        checkAssunto = false;
        checkPalavrasChave = false;
        anoDocumento = 0;
        dataInicio = null;
        dataFim = null;
        assuntoDocumento = "";
        palavrasChave = "";

        setPaginacao(new PaginacaoListagem(1));
        setPaginaListagem(CONSULTA);
    }

    public ConsultadorDocumentosCoordAreaMBean() {
        reset();
    }

    public String iniciaListagem() throws Exception {
        if (!validaConsulta()) return null;
        carregarDadosListagem();
        iniciarConversacao();

        return CONSULTA;
    }

    public void carregarDadosListagem() throws Exception {

        idAreaAvaliacaoConsulta = 0;
        anoDocumentoConsulta = 0;
        dataInicioConsulta = null;
        dataFimConsulta = null;
        assuntoDocumentoConsulta = "";
        palavrasChaveConsulta = "";
        long idPrograma = 0;

        if (getUsuarioLogado().proReitor() || getUsuarioLogado().coordenador())
            idPrograma = getUsuarioLogado().getPrograma().getId();

        idAreaAvaliacaoConsulta = getDao(AreaAvaliacaoDao.class).findAreaAvaliacaoIdByProgramaId(idPrograma);
        if (checkAno) anoDocumentoConsulta = anoDocumento;
        if (checkPeriodo) {
            if (dataInicio != null) dataInicioConsulta = dataInicio;
            if (dataFim != null) dataFimConsulta = dataFim;
        }
        if (checkAssunto) assuntoDocumentoConsulta = assuntoDocumento;
        if (checkPalavrasChave) palavrasChaveConsulta = palavrasChave;

        setDocumentosCoordenacaoAreaAvaliacao(getDao(DocumentosCoordenadorAreaAvaliacaoDao.class)
                .findAllDocumentosCoordAreaAvaliacaoWithDocumentoName(idAreaAvaliacaoConsulta,
                        anoDocumentoConsulta,
                        dataInicioConsulta,
                        dataFimConsulta,
                        assuntoDocumentoConsulta,
                        palavrasChaveConsulta,
                        getPaginacao()));

        if (documentosCoordenacaoAreaAvaliacao.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

    }

    private boolean validaConsulta() {
        ListaMensagens lista = new ListaMensagens();
        if (checkAno)
            ValidatorUtil.validateRequiredFiltroBusca(anoDocumento, "Ano", lista);

        if (checkPeriodo) {
            if (dataInicio == null && dataFim == null)
                lista.addErro("Período: Campo selecionado deve ser de preenchimento obrigatório.");
            else if (dataInicio != null && dataFim != null) {
                ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Data Final", lista);
            } else {
                if (dataInicio != null)
                    ValidatorUtil.validateCampoDate(dataInicio, "Data Inicial", lista);
                if (dataFim != null)
                    ValidatorUtil.validateCampoDate(dataFim, "Data Final", lista);
            }
        }

        if (checkAssunto)
            ValidatorUtil.validateRequiredFiltroBusca(assuntoDocumento, "Assunto do documento", lista);

        if (checkPalavrasChave)
            ValidatorUtil.validateRequiredFiltroBusca(palavrasChave, "Palavra-chave", lista);


        addMensagens(lista);

        return lista.isEmpty();
    }

    public boolean isCheckAno() {
        return checkAno;
    }

    public void setCheckAno(boolean checkAno) {
        this.checkAno = checkAno;
    }

    public boolean isCheckPeriodo() {
        return checkPeriodo;
    }

    public void setCheckPeriodo(boolean checkPeriodo) {
        this.checkPeriodo = checkPeriodo;
    }

    public boolean isCheckAssunto() {
        return checkAssunto;
    }

    public void setCheckAssunto(boolean checkAssunto) {
        this.checkAssunto = checkAssunto;
    }

    public boolean isCheckPalavrasChave() {
        return checkPalavrasChave;
    }

    public void setCheckPalavrasChave(boolean checkPalavrasChave) {
        this.checkPalavrasChave = checkPalavrasChave;
    }

    public Integer getAnoDocumento() {
        return anoDocumento;
    }

    public void setAnoDocumento(Integer anoDocumento) {
        this.anoDocumento = anoDocumento;
    }

    public Date getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(Date dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Date getDataFim() {
        return dataFim;
    }

    public void setDataFim(Date dataFim) {
        this.dataFim = dataFim;
    }

    public String getAssuntoDocumento() {
        return assuntoDocumento;
    }

    public void setAssuntoDocumento(String assuntoDocumento) {
        this.assuntoDocumento = assuntoDocumento;
    }

    public String getPalavrasChave() {
        return palavrasChave;
    }

    public void setPalavrasChave(String palavrasChave) {
        this.palavrasChave = palavrasChave;
    }

    public long getIdAreaAvaliacaoConsulta() {
        return idAreaAvaliacaoConsulta;
    }

    public void setIdAreaAvaliacaoConsulta(long idAreaAvaliacaoConsulta) {
        this.idAreaAvaliacaoConsulta = idAreaAvaliacaoConsulta;
    }

    public Integer getAnoDocumentoConsulta() {
        return anoDocumentoConsulta;
    }

    public void setAnoDocumentoConsulta(Integer anoDocumentoConsulta) {
        this.anoDocumentoConsulta = anoDocumentoConsulta;
    }

    public Date getDataInicioConsulta() {
        return dataInicioConsulta;
    }

    public void setDataInicioConsulta(Date dataInicioConsulta) {
        this.dataInicioConsulta = dataInicioConsulta;
    }

    public Date getDataFimConsulta() {
        return dataFimConsulta;
    }

    public void setDataFimConsulta(Date dataFimConsulta) {
        this.dataFimConsulta = dataFimConsulta;
    }

    public String getAssuntoDocumentoConsulta() {
        return assuntoDocumentoConsulta;
    }

    public void setAssuntoDocumentoConsulta(String assuntoDocumentoConsulta) {
        this.assuntoDocumentoConsulta = assuntoDocumentoConsulta;
    }

    public String getPalavrasChaveConsulta() {
        return palavrasChaveConsulta;
    }

    public void setPalavrasChaveConsulta(String palavrasChaveConsulta) {
        this.palavrasChaveConsulta = palavrasChaveConsulta;
    }


}
