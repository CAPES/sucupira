package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class GerenciaReferenciasPosDocMBean extends SucupiraMBean<PosDoc> {

    @Inject
    private PosDocValidador posDocValidador;

    @Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private ProjetoPesquisaDao projetoPesquisaDao;

    @Inject
    private TrabalhoConclusaoDao trabalhoConclusaoDao;

    @Inject
    private ProducaoDao producaoDao;

    @Inject
    private OrientacaoDao orientacaoDao;

    @Inject
    private DocenteTurmaDao docenteTurmaDao;

    private int anoReferencias;
    private List<ProjetoPesquisa> projetosPesquisa;
    private List<TrabalhoConclusao> trabalhosConclusao;
    private List<Producao> producoes;
    private List<Orientacao> orientacoes;
    private List<DocenteTurma> docentesTurma;
    private HashMap<Long, String> mapaTurmas;


    private boolean checkAno,checkPeriodo;

    private Date dataInicial, dataFinal;
    
    private Map<Long, List<Date>> datasMembro = new HashMap<Long, List<Date>>();

    @PostConstruct
    public void init() throws DAOException {
        posDocValidador.isAutorizadoOperacao();
        checkPeriodo = false;
        checkAno = true;
        dataInicial = null;
        dataFinal = null;

        iniciarConversacao();

        getGenericDao().checkExitencia(PosDoc.class, getParameterLong("idPosDoc"));
        obj = getGenericDao().findByPrimaryKey(PosDoc.class, getParameterLong("idPosDoc"));
        obj.getPessoaFisica().setCorreioEletronico(correioEletronicoDao.findCorreioEletronicoByPessoa(obj.getPessoa().getId()));

        anoReferencias = CalendarUtil.getAnoAtual();
        datasMembro = new HashMap<Long, List<Date>>();
        atualizarReferencias();
    }

    public void atualizarReferencias() throws DAOException {
        ListaMensagens lista = new ListaMensagens();
        if(checkPeriodo && validaPeriodo() ){
            ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista );
            projetosPesquisa = projetoPesquisaDao.findByCategoriaProgramaPeriodo(dataInicial, dataFinal, 0, 0, 0, 0, obj.getId(), 0);
            trabalhosConclusao = trabalhoConclusaoDao.findByMembroBanca(obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial, dataFinal);
            producoes = producaoDao.findQuantitativoProducaoByRelacionamentoPeriodo(0,	obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial, dataFinal);
            orientacoes = orientacaoDao.findByProgramaPessoaTipoRelacionamentoAnoPeriodo(obj.getProgramaInstituicaoEnsino().getPrograma().getId(), obj.getPessoa().getId(), TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC, dataInicial, dataFinal);
            docentesTurma = docenteTurmaDao.findDocenteTurmaProjetadoByDocentePeriodo(0, obj.getRelacionamentoPessoa().getId(), obj.getPrograma().getId(), dataInicial, dataFinal);

        } else if (checkAno) {
            ValidatorUtil.validateRequiredFiltroBusca(anoReferencias, "Ano", lista);
        projetosPesquisa = projetoPesquisaDao.findByCategoriaPrograma(anoReferencias, 0, 0, 0, obj.getId(),0);
        trabalhosConclusao = trabalhoConclusaoDao.findByMembroBanca(obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId(), anoReferencias);
        producoes = producaoDao.findQuantitativoProducaoByRelacionamento(0,	obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId(), anoReferencias);
        orientacoes = orientacaoDao.findByProgramaPessoaTipoRelacionamentoAno(obj.getProgramaInstituicaoEnsino().getPrograma().getId(), obj.getPessoa().getId(), TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC, anoReferencias);
        docentesTurma = docenteTurmaDao.findDocenteTurmaProjetadoByDocente(0, obj.getRelacionamentoPessoa().getId(), obj.getPrograma().getId(), anoReferencias);


        }
        List<MembroProjeto> vinculos = getDao(MembroProjetoDao.class).findByCategoriaPrograma(0, 0, 0, obj.getId(), 0);

		carregaDatasMembro(vinculos);

        // Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
        if (ValidatorUtil.isNotEmpty(docentesTurma)){
            HashSet<Long> idsTurma = new HashSet<>();
            for (DocenteTurma dt : docentesTurma){
                idsTurma.add(dt.getTurma().getId());
            }
            mapaTurmas = docenteTurmaDao.findGrauAcademicoTurma(idsTurma);
        }
    }
    private void carregaDatasMembro(List<MembroProjeto> vinculos) {
		List<Date> periodo = null;
		for (MembroProjeto membroProjeto : vinculos) {
			periodo = new ArrayList<Date>();
			periodo.add(membroProjeto.getDataInicio());
			periodo.add(membroProjeto.getDataFim());
			datasMembro.put(membroProjeto.getProjeto().getId(), periodo);
		}
	}
	
	public Date getMembroDataInicio(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(0);
		else
			return null;
	}
	
	public Date getMembroDataFim(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(1);
		else
			return null;
	}

    public int getAnoReferencias() {
        return anoReferencias;
    }

    public void setAnoReferencias(int anoReferencias) {
        this.anoReferencias = anoReferencias;
    }

    public List<ProjetoPesquisa> getProjetosPesquisa() {
        return projetosPesquisa;
    }

    public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
        this.projetosPesquisa = projetosPesquisa;
    }

    public List<TrabalhoConclusao> getTrabalhosConclusao() {
        return trabalhosConclusao;
    }

    public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
        this.trabalhosConclusao = trabalhosConclusao;
    }

    public List<Producao> getProducoes() {
        return producoes;
    }

    public void setProducoes(List<Producao> producoes) {
        this.producoes = producoes;
    }

    public List<Orientacao> getOrientacoes() {
        return orientacoes;
    }

    public void setOrientacoes(List<Orientacao> orientacoes) {
        this.orientacoes = orientacoes;
    }

    public List<DocenteTurma> getDocentesTurma() {
        return docentesTurma;
    }

    public void setDocentesTurma(List<DocenteTurma> docentesTurma) {
        this.docentesTurma = docentesTurma;
    }

    public HashMap<Long, String> getMapaTurmas() {
        return mapaTurmas;
    }

    public void setMapaTurmas(HashMap<Long, String> mapaTurmas) {
        this.mapaTurmas = mapaTurmas;
    }

    public void limpaPeriodo(){
        dataInicial = null;
        dataFinal = null;
        anoReferencias = CalendarUtil.getAnoAtual();
    }

    public boolean isCheckAno() {
        return checkAno;
    }

    public void setCheckAno(boolean checkAno) {
        this.checkPeriodo = !checkAno;
        this.checkAno = checkAno;
    }

    public boolean isCheckPeriodo() {
        return checkPeriodo;
    }

    public void setCheckPeriodo(boolean checkPeriodo) {
        this.checkAno = !checkPeriodo;
        this.checkPeriodo = checkPeriodo;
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

    private boolean validaPeriodo(){
        ListaMensagemNegocio lista = new ListaMensagemNegocio();
        if(ValidatorUtil.isEmpty(dataInicial) || ValidatorUtil.isEmpty(dataFinal))
            lista.addErro("Data de inicio e fim de período: campo selecionado deve ser de preenchimento obrigatório");
        addMensagemErro(lista);
        return lista.isEmpty();
    }
}