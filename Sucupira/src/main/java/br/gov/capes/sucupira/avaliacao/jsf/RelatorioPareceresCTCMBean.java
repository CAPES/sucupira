package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RelatorioPareceresCTCDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.RelatorioPareceresCTCDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@SessionScoped
public class RelatorioPareceresCTCMBean extends AbstractPreenchimentoFichaMBean {
	
	private static final long serialVersionUID = 7616522694395204933L;

	public final static String LISTAGEM = "/avaliacao/pareceresCTC/dadosConsultaRelatorioPareceresCTC";

	public final static String RECONSIDERACAO = "/avaliacao/pareceresCTC/dadosConsultaRelatorioReconsideracaoCTC";

    public final static String TRANSACAO = "cursosNovos_relatorioParecer_consultar";

    private boolean checkIes;
    private boolean checkPrograma;
    private boolean checkModalidade;
    private boolean checkArea;
    private boolean checkPeriodo;
    private boolean checkEtapa;
    private boolean checkSituacaoFicha;
    
    private InstituicaoEnsino instituicaoEnsino;
    private Programa programa;
    private ProgramaModalidade modalidade;
    private AreaAvaliacao areaAvaliacao;
    private PeriodoAvaliacao periodo;
    private EtapaAvaliacao etapa;
    private SituacaoFichaPreenchida situacaoFicha;
    private List<AreaAvaliacao> listaAreas;

	private List<Long> idAreas;
	
	private List<TipoSituacaoFichaPreenchida> situacoesFicha;
	
	public String entrarListagem(boolean isReconsideracao) {
        checkTransacao(TRANSACAO);
        reset();
        if(isReconsideracao)
            return RECONSIDERACAO;
        else
            return LISTAGEM;
    }
    
    private void reset() {
        checkIes = false;
        checkPrograma = false;
        checkModalidade = false;
        checkArea = false;
        checkPeriodo = true;
        checkEtapa = false;
        checkSituacaoFicha = false;

        instituicaoEnsino = new InstituicaoEnsino();
        programa = new Programa();
        modalidade = new ProgramaModalidade();
        areaAvaliacao = new AreaAvaliacao();
        listaAreas = new ArrayList<>();
        periodo = new PeriodoAvaliacao();
        situacaoFicha = new SituacaoFichaPreenchida();
        etapa = new EtapaAvaliacao();
        
        idAreas = new ArrayList<>();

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
    
    public String gerarXls(boolean isReconsideracao) throws IOException {
        if(!validate())
            return null;
        List<RelatorioPareceresCTCDTO> dto = new ArrayList<RelatorioPareceresCTCDTO>();

        if(isReconsideracao)
            dto = getDao(RelatorioPareceresCTCDao.class).
                    findReconsideracao(checkIes ? instituicaoEnsino.getId() : 0, checkPrograma ? programa.getId() : 0, checkModalidade ? modalidade.getId() : 0,
                            checkArea ? idAreas : null, checkPeriodo ? periodo.getId() : 0 , checkEtapa ? etapa.getId() : 0, checkSituacaoFicha ? situacaoFicha.getId() : 0);
        else
            dto = getDao(RelatorioPareceresCTCDao.class).
        		findGeral(checkIes ? instituicaoEnsino.getId() : 0, checkPrograma ? programa.getId() : 0, checkModalidade ? modalidade.getId() : 0,
        				checkArea ? idAreas : null, checkPeriodo ? periodo.getId() : 0 , checkEtapa ? etapa.getId() : 0, checkSituacaoFicha ? situacaoFicha.getId() : 0);

        if(ValidatorUtil.isEmpty(dto)) {
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            return null;
        }

        List<String[]> linhas = new ArrayList<String[]>();
        linhas.add(new String[] {"Número da proposta", "Código do Programa", "Nome Programa", "Sigla IES", "Nome IES", "Nome Colégio",
        		"Nome Área Avaliação", "Modalidade", "Forma Associativa?", "Situação da Ficha", "Etapa da avaliação",
        		"Parecer 1", "Aprovado 1", "Nome Relator 1", 
        		"Parecer 2", "Aprovado 2", "Nome Relator 2", 
        		"Parecer Final", "Aprovado Final", "Nome Relator Final"});

        for (RelatorioPareceresCTCDTO r : dto) {
            linhas.add(new String[] {r.getNrProposta() + "/" + r.getAnoProposta(), r.getCdPrograma(), r.getNmPrograma(), r.getSiglaIes(), r.getNmIes(), r.getNmColegio(),
            		r.getNmAreaAvaliacao(), r.getModalidadePPG(), r.getFormaAssociativa(), r.getSituacaoFicha(), r.getEtapaAvaliacao(),
            		r.getParecer1() != null ? r.getParecer1() : "-" ,
            		r.getAprovado1() != null ? String.valueOf(r.getAprovado1()) : "-",
            		r.getNmConsultor1() != null ? r.getNmConsultor1() : "-",
                    r.getParecer2() != null ? r.getParecer2() : "-", r.getAprovado2() != null ? r.getAprovado2() : "-",
                    r.getNmConsultor2() != null ? r.getNmConsultor2() : "-", 
                    r.getParecerFinal() != null ? r.getParecerFinal() : "-",
                    r.getAprovadoFinal() != null ? r.getAprovadoFinal() : "-",
                    r.getNmConsultorFinal() != null ? r.getNmConsultorFinal() : "-" });
        }

        return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
    }
    
    public boolean validate() {
        ListaMensagens erros = new ListaMensagens();

        if(checkIes)
            ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino Superior", erros);

        if(checkPrograma)
            ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", erros);

        if(checkModalidade)
            ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros);

        if(checkArea) {
            if (!listaAreas.isEmpty())
                idAreas.addAll(SucupiraUtil.getIdsObjetos(listaAreas));
            else
                erros.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if(checkPeriodo)
            ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", erros);
        
        if(checkEtapa)
            ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", erros);

        if(checkSituacaoFicha)
            ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", erros);

        if(!erros.isEmpty()){
            addMensagens(erros);
            return false;
        }

        return true;
    }
    
    public Collection<SelectItem> getSituacoesFichas() throws DAOException{
        if (ValidatorUtil.isNotEmpty(situacoesFicha))
            return toSelectItens(situacoesFicha, "id", "descricao");

        return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC"), "id", "descricao");
    }

    public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
        return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, 0, 0), "id", "nmPeriodoAvaliacao");
    }
    
    public Collection<SelectItem> getEtapas() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, 
				null, null, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, null), "id", "nmEtapaAvaliacao");
	}
    
    public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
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

	public boolean isCheckSituacaoFicha() {
		return checkSituacaoFicha;
	}

	public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
		this.checkSituacaoFicha = checkSituacaoFicha;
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

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public SituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(SituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}

	public List<AreaAvaliacao> getListaAreas() {
		return listaAreas;
	}

	public void setListaAreas(List<AreaAvaliacao> listaAreas) {
		this.listaAreas = listaAreas;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}


}
