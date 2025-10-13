package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RelatorioAcompanhamentoReconsideracaoDAO;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.RelatorioAcompanhamentoReconsideracaoDTO;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Relatório criado para o acompanhamento da Quadrienal
 * Redmine: https://redmine.capes.gov.br/issues/45436
 */

@Named
@SessionScoped
public class RelatorioAcompanhamentoReconsideracaoMBean extends AbstractPreenchimentoFichaMBean {


    public final static String LISTAGEM = "/avaliacao/relatorioReconsideracao/relatorioAcompanhamentoReconsideracao";

    public final static String TRANSACAO = "avaliacaoPrograma_relatorioPareceres_consultar";

    private boolean checkIes;
    private boolean checkPrograma;
    private boolean checkModalidade;
    private boolean checkArea;
    private boolean checkPeriodo;
    private boolean checkEtapa;
    private boolean checkSituacaoAvaliacao;
    private boolean checkSituacaoFicha;


    private boolean disableArea;

    private InstituicaoEnsino instituicaoEnsino;
    private Programa programa;
    private ProgramaModalidade modalidade;
    private AreaAvaliacao areaAvaliacao;
    private List<AreaAvaliacao> listaAreas;
    private PeriodoAvaliacao periodo;
    private EtapaAvaliacao etapa;
    private SituacaoAvaliacaoPrograma situacaoAvaliacao;
    private SituacaoFichaPreenchida situacaoFicha;

    private Programa programaConsulta;



    private long idInstituicaoEnsinoConsulta;
    private Long idPrograma;

    private long idModalidadeConsulta;
    private List<Long> listaIdsAreasConsulta;
    private long idPeriodoConsulta;
    private long idSituacaoFichaConsulta;

    private List<TipoSituacaoFichaPreenchida> situacaoCombo;

    private List<RelatorioAcompanhamentoReconsideracaoDTO> listaRelatorioAcompanhamentoReconsideracao;

    private void reset() {
        checkIes = false;
        checkPrograma = false;
        checkModalidade = false;
        checkArea = false;
        checkPeriodo = true;
        checkEtapa = false;
        checkSituacaoAvaliacao = false;
        checkSituacaoFicha = false;


        disableArea = false;

        instituicaoEnsino = new InstituicaoEnsino();
        programa = new Programa();
        modalidade = new ProgramaModalidade();
        areaAvaliacao = new AreaAvaliacao();
        listaAreas = new ArrayList<AreaAvaliacao>();
        periodo = new PeriodoAvaliacao();
        etapa = new EtapaAvaliacao();
        situacaoAvaliacao = new SituacaoAvaliacaoPrograma();
        situacaoFicha = new SituacaoFichaPreenchida();

        programaConsulta = new Programa();

        listaRelatorioAcompanhamentoReconsideracao = new ArrayList<RelatorioAcompanhamentoReconsideracaoDTO>();

        resetVariaveisConsulta();
    }

    private void resetVariaveisConsulta() {
        idInstituicaoEnsinoConsulta = 0;
        idPrograma = 0L;
        idModalidadeConsulta = 0;
        listaIdsAreasConsulta = new ArrayList<Long>();
        idPeriodoConsulta = 0;
        idSituacaoFichaConsulta = 0;

    }

    public String acessarDav() {
        checkTransacao(TRANSACAO);
        reset();

        return LISTAGEM;
    }

    public String acessarCoordenadorArea() {
        checkTransacao(TRANSACAO);
        reset();

        listaAreas = getUsuarioLogado().getCoordenadorArea().getAreas();
        disableArea = true;
        checkArea = true;

        return LISTAGEM;
    }

    public boolean validate() {
        resetVariaveisConsulta();

        ListaMensagens erros = new ListaMensagens();

        if (checkIes)
            if (ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino Superior", erros))
                idInstituicaoEnsinoConsulta = instituicaoEnsino.getId();

        if (checkPrograma)
            if (ValidatorUtil.validateRequiredFiltroBusca(programaConsulta.getNome(), "Programa", erros))
                idPrograma = programaConsulta.getId();

        if (checkModalidade)
            if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
                idModalidadeConsulta = modalidade.getId();

        if (checkArea) {
            if (!listaAreas.isEmpty())
                listaIdsAreasConsulta.addAll(SucupiraUtil.getIdsObjetos(listaAreas));
            else
                erros.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (checkPeriodo)
            if (ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", erros))
                idPeriodoConsulta = periodo.getId();

        if (checkSituacaoFicha)
            if (ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", erros))
                idSituacaoFichaConsulta = situacaoFicha.getId();



        if (!erros.isEmpty()){
            addMensagens(erros);
            return false;
        }

        return true;
    }

    public String gerarXls() throws IOException {
        if(!validate())
            return null;

        listaRelatorioAcompanhamentoReconsideracao = getDao(RelatorioAcompanhamentoReconsideracaoDAO.class).findFichasRelatorioReconsidracao(
                idInstituicaoEnsinoConsulta, idPrograma, idModalidadeConsulta, listaIdsAreasConsulta, idPeriodoConsulta, idSituacaoFichaConsulta);

        if(ValidatorUtil.isEmpty(listaRelatorioAcompanhamentoReconsideracao)) {
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            return null;
        }

        List<String[]> linhas = new ArrayList<String[]>();
        linhas.add(new String[] {"Código do Programa", "Nome Programa", "Sigla IES", "Nome IES", "Nome Colégio", "Nome Área Avaliação", 
        		"Modalidade", "Forma Associativa?", "PROF?", "Situação da Ficha", "Nota da Comissão - Avaliação", "Nota CTC - Avaliação", 
        		"Nota da Comissão - reconsideração", "Parecer 1 reconsideração", "Nota 1 reconsideração", "Aprovado 1 reconsideração", "Nome Consultor 1 reconsideração",
        		"Parecer 2 reconsideração", "Nota 2 reconsideração", "Aprovado 2 reconsideração", "Nome Consultor 2 reconsideração", 
        		"Parecer Final reconsideração", "Nota Final reconsideração", "Aprovado Final reconsideração", "Nome Consultor Final reconsideração"});

        for (RelatorioAcompanhamentoReconsideracaoDTO r : listaRelatorioAcompanhamentoReconsideracao) {
            linhas.add(new String[] {r.getCdPrograma(), r.getNmPrograma(), r.getSiglaIes(), r.getNmIes(), r.getNmColegio(), r.getNmAreaAvaliacao(), 
            		r.getModalidadePPG(), r.getFormaAssociativa(),  r.getProf(),  r.getSituacaoFicha(), String.valueOf(r.getNotaDaComissaoAvaliacao()), 
            		String.valueOf(r.getNotaCTCAvaliacao()), String.valueOf(r.getNotaComissaoReconsideracao()), 
                    r.getParecer1() != null ? r.getParecer1() : "-" , r.getNota1() != null ? String.valueOf(r.getNota1()) : "-", r.getAprovado1() != null ? r.getAprovado1() : "-",
                    r.getNmConsultor1() != null ? r.getNmConsultor1() : "-", 
                    r.getParecer2() != null ? r.getParecer2() : "-", r.getNota2() != null ? String.valueOf(r.getNota2()) : "-", r.getAprovado2() != null ? r.getAprovado2() : "-",
                    r.getNmConsultor2() != null ? r.getNmConsultor2() : "-", 
                    r.getParecerFinal() != null ? r.getParecerFinal() : "-", r.getNotaFinal() != null ? String.valueOf(r.getNotaFinal()) : "-",
                    r.getAprovadoFinal() != null ? r.getAprovadoFinal() : "-", r.getNmConsultorFinal() != null ? r.getNmConsultorFinal() : "-" });
        }

        return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
    }



    public void addAreaAvaliacao(ActionEvent e) {

        if(areaAvaliacao.getId() <= 0)
            return;

        if (listaAreas.contains(areaAvaliacao)) {
            addMensagemErroAjax("A Área de Avaliação já foi adicionada anteriormente.", e.getComponent().getClientId());
            return;
        }

        AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(areaAvaliacao.getId());

        listaAreas.add(area);
    }



    public void removeAreaAvaliacao(ActionEvent e) {
        if (!isExisteParametro("aAvaliacaoAdicionada")) {
            addMensagemErroAjax("Não foi possível identificar a Área de Avaliação para remoção.", e.getComponent().getClientId());
            return;
        }

        Long idAreaAvaliacaoRemove = getParameterLong("aAvaliacaoAdicionada");
        AreaAvaliacao areaRem = new AreaAvaliacao(idAreaAvaliacaoRemove);
        if (!listaAreas.contains(areaRem)) {
            addMensagemErroAjax("A Área de Avaliação não está presente entre as adicionadas.", e.getComponent().getClientId());
            return;
        }

        listaAreas.remove(areaRem);
    }

    /**
     * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo
     *
     * @return
     * @throws DAOException
     */
    public Collection<SelectItem> getSituacoesFichas() throws DAOException{
        if (ValidatorUtil.isNotEmpty(situacaoCombo))
            return toSelectItens(situacaoCombo, "id", "descricao");

        return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC"), "id", "descricao");
    }

    /**
     * Responsável por recuperar todos os períodos de avaliação
     *
     * @return
     * @throws Exception
     */
    public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
        return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0), "id", "nmPeriodoAvaliacao");
    }

    /**
     * Limpa o programa da consulta
     *
     * @param a
     */
    public void limparProgramaConsulta(AjaxBehaviorEvent a){
        programaConsulta = new Programa();
    }

    /**
     * Retorna os valores possíveis para conceito do programa
     *
     * @return
     */
    public List<SelectItem> getComboCursoConceito() {
        return CursoConceito.getComboCursoConceitoAvaliacao();
    }

    public List<SelectItem> getTiposEtapa() {
        return TipoEtapa.getTiposEtapaAvaliacaoPrograma();
    }

    public List<SelectItem> getFasesAvaliacao() {
        return SubtipoEtapa.getSubtiposEtapaAvaliacaoPrograma();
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

    public boolean isCheckModalidade() {
        return checkModalidade;
    }

    public void setCheckModalidade(boolean checkModalidade) {
        this.checkModalidade = checkModalidade;
    }

    public boolean isCheckArea() {
        return checkArea;
    }

    public void setCheckArea(boolean checkArea) {
        this.checkArea = checkArea;
    }

    public boolean isCheckPeriodo() {
        return checkPeriodo;
    }

    public void setCheckPeriodo(boolean checkPeriodo) {
        this.checkPeriodo = checkPeriodo;
    }

    public boolean isCheckEtapa() {
        return checkEtapa;
    }

    public void setCheckEtapa(boolean checkEtapa) {
        this.checkEtapa = checkEtapa;
    }

    public boolean isCheckSituacaoAvaliacao() {
        return checkSituacaoAvaliacao;
    }

    public void setCheckSituacaoAvaliacao(boolean checkSituacaoAvaliacao) {
        this.checkSituacaoAvaliacao = checkSituacaoAvaliacao;
    }

    public boolean isCheckSituacaoFicha() {
        return checkSituacaoFicha;
    }

    public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
        this.checkSituacaoFicha = checkSituacaoFicha;
    }

    public boolean isDisableArea() {
        return disableArea;
    }

    public void setDisableArea(boolean disableArea) {
        this.disableArea = disableArea;
    }

    public InstituicaoEnsino getInstituicaoEnsino() {
        return instituicaoEnsino;
    }

    public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
        this.instituicaoEnsino = instituicaoEnsino;
    }

    public Programa getPrograma() {
        return programa;
    }

    public void setPrograma(Programa programa) {
        this.programa = programa;
    }

    public ProgramaModalidade getModalidade() {
        return modalidade;
    }

    public void setModalidade(ProgramaModalidade modalidade) {
        this.modalidade = modalidade;
    }

    public AreaAvaliacao getAreaAvaliacao() {
        return areaAvaliacao;
    }

    public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
        this.areaAvaliacao = areaAvaliacao;
    }

    public List<AreaAvaliacao> getListaAreas() {
        return listaAreas;
    }

    public void setListaAreas(List<AreaAvaliacao> listaAreas) {
        this.listaAreas = listaAreas;
    }

    public PeriodoAvaliacao getPeriodo() {
        return periodo;
    }

    public void setPeriodo(PeriodoAvaliacao periodo) {
        this.periodo = periodo;
    }

    public EtapaAvaliacao getEtapa() {
        return etapa;
    }

    public void setEtapa(EtapaAvaliacao etapa) {
        this.etapa = etapa;
    }

    public SituacaoAvaliacaoPrograma getSituacaoAvaliacao() {
        return situacaoAvaliacao;
    }

    public void setSituacaoAvaliacao(SituacaoAvaliacaoPrograma situacaoAvaliacao) {
        this.situacaoAvaliacao = situacaoAvaliacao;
    }

    public SituacaoFichaPreenchida getSituacaoFicha() {
        return situacaoFicha;
    }

    public void setSituacaoFicha(SituacaoFichaPreenchida situacaoFicha) {
        this.situacaoFicha = situacaoFicha;
    }

    public long getIdInstituicaoEnsinoConsulta() {
        return idInstituicaoEnsinoConsulta;
    }

    public void setIdInstituicaoEnsinoConsulta(long idInstituicaoEnsinoConsulta) {
        this.idInstituicaoEnsinoConsulta = idInstituicaoEnsinoConsulta;
    }

    public Long getIdPrograma() {
        return idPrograma;
    }

    public void setIdPrograma(Long idPrograma) {
        this.idPrograma = idPrograma;
    }

    public long getIdModalidadeConsulta() {
        return idModalidadeConsulta;
    }

    public void setIdModalidadeConsulta(long idModalidadeConsulta) {
        this.idModalidadeConsulta = idModalidadeConsulta;
    }

    public List<Long> getListaIdsAreasConsulta() {
        return listaIdsAreasConsulta;
    }

    public void setListaIdsAreasConsulta(List<Long> listaIdsAreasConsulta) {
        this.listaIdsAreasConsulta = listaIdsAreasConsulta;
    }

    public long getIdPeriodoConsulta() {
        return idPeriodoConsulta;
    }

    public void setIdPeriodoConsulta(long idPeriodoConsulta) {
        this.idPeriodoConsulta = idPeriodoConsulta;
    }

    public long getIdSituacaoFichaConsulta() {
        return idSituacaoFichaConsulta;
    }

    public void setIdSituacaoFichaConsulta(long idSituacaoFichaConsulta) {
        this.idSituacaoFichaConsulta = idSituacaoFichaConsulta;
    }


    public List<TipoSituacaoFichaPreenchida> getSituacaoCombo() {
        return situacaoCombo;
    }

    public void setSituacaoCombo(List<TipoSituacaoFichaPreenchida> situacaoCombo) {
        this.situacaoCombo = situacaoCombo;
    }


    public Programa getProgramaConsulta() {
        return programaConsulta;
    }

    public void setProgramaConsulta(Programa programaConsulta) {
        this.programaConsulta = programaConsulta;
    }

}
