package br.gov.capes.sucupira.publico.jsf;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Named;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.publico.executor.EQuantitativo;
import br.gov.capes.sucupira.publico.executor.ExecutorQuantitativo;
import br.gov.capes.sucupira.publico.executor.ObserverQuantitativo;

@Named
@ViewScoped
public class FiltroConsultaColetaMBean extends BaseConsultaPublicaMBean {
	
	private static final String ANO_DESCRICAO = "ano";
	private static final String IES = "instituicaoEnsino";
	private static final String PROGRAMA_DESCRICAO = "programa";
	
	private ObserverQuantitativo observer;
	
	private boolean mostraBadge;


	public void iniciarFiltros() throws Exception {
		resetCamposBase();
		reset();
		recuperarFiltro();
		
		observer = new ObserverQuantitativo();
		
		if(ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa) && ano > 0)
			buscaQuantitativo();
		
	}
	
	public void reset(){
		mostraBadge = false;
	}

	public void salvarFiltros() throws Exception {
		HttpSession session = getCurrentSession();
		if (ano != 0)
			session.setAttribute(ANO_DESCRICAO, ano);
		else
			session.removeAttribute(ANO_DESCRICAO);
		
		if (ValidatorUtil.isNotEmpty(instituicaoEnsino))
			session.setAttribute(IES, instituicaoEnsino.getId());
		else
			session.removeAttribute(IES);
		
		if (ValidatorUtil.isNotEmpty(programa))
			session.setAttribute(PROGRAMA_DESCRICAO, programa.getId());
		else
			session.removeAttribute(PROGRAMA_DESCRICAO);
		
		if ((ano > 0) && (ValidatorUtil.isNotEmpty(instituicaoEnsino)) && (ValidatorUtil.isNotEmpty(programa))) {
			reset();
			buscaQuantitativo();
		} else
			mostraBadge = false;
	}
	
	public void recuperarFiltro() throws Exception {
		ano = recuperaAno();
		instituicaoEnsino = recuperaIes();
		if(ValidatorUtil.isNotEmpty(instituicaoEnsino))
			atualizarProgramas(null);
		programa = recuperaPrograma();
	}

	public Programa recuperaPrograma() {
		HttpSession session = getCurrentSession();
		if (session.getAttribute(PROGRAMA_DESCRICAO) != null){
			Long idProgramaFiltro = (Long) session.getAttribute(PROGRAMA_DESCRICAO);
			if (idProgramaFiltro > 0){
				return (Programa) getDao(ProgramaDao.class).findById(idProgramaFiltro);
			}
		}
		return new Programa();
	}

	public InstituicaoEnsino recuperaIes() throws Exception {
		HttpSession session = getCurrentSession();
		if (session.getAttribute(IES) != null){
			Long idIesFiltro = (Long) session.getAttribute(IES);
			if (idIesFiltro > 0){
				return getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(idIesFiltro);
			}
		}
		return new InstituicaoEnsino();
	}

	public int recuperaAno() {
		HttpSession session = getCurrentSession();
		if (session.getAttribute(ANO_DESCRICAO) != null) {
			return (int) session.getAttribute(ANO_DESCRICAO);
		}
		return getAnoAtual();
	}
	
	public void limpaFiltro() throws Exception {
		HttpSession session = getCurrentSession();
		session.removeAttribute(ANO_DESCRICAO);
		session.removeAttribute(IES);
		session.removeAttribute(PROGRAMA_DESCRICAO);
		resetCamposBase();
		reset();
		mostraBadge = false;
	}
	
	public void buscaQuantitativo() {
		mostraBadge = true;
		ExecutorService executorService = Executors.newCachedThreadPool();
		
		for(EQuantitativo e : EQuantitativo.values()){
			observer.adicionarQuantitativo(e);
			ExecutorQuantitativo eQ = BeanUtil.getBean(e.getExecutor());
			eQ.setObserver(observer);
			eQ.setAno(ano);
			eQ.setIdIes(instituicaoEnsino.getId());
			eQ.setIdPrograma(programa.getId());
			executorService.execute(eQ);
		}
		
		executorService.shutdown();
	}
	
	public boolean isMostraBadge() {
		return mostraBadge;
	}
	
	public boolean isMostraDados() {
		return getObserverPrograma() && getObserverDiscente() && getObserverDisciplina() && 
				getObserverDocente() && getObserverEgresso() && getObserverFinanciador() && getObserverLinhaPesquisa() &&
				getObserverPosDoc() && getObserverParticipanteExterno() && getObserverProducaoIntelectual() &&
				getObserverProjetoPesquisa() && getObserverTrabalhoConclusao() && getObserverTurma();
	}
	
	public boolean getObserverPrograma() {
		return observer.isProcedimentoFinalizado(EQuantitativo.DADOSPROGRAMA);
	}
	
	public long getResultadoPrograma() {
		return observer.getResultado(EQuantitativo.DADOSPROGRAMA).getResultado();
	}
	
	public boolean getObserverDiscente() {
		return observer.isProcedimentoFinalizado(EQuantitativo.DISCENTE);
	}
	
	public long getResultadoDiscente() {
		return observer.getResultado(EQuantitativo.DISCENTE).getResultado();
	}
	
	public boolean getObserverDisciplina() {
		return observer.isProcedimentoFinalizado(EQuantitativo.DISCIPLINA);
	}
	
	public long getResultadoDisciplina() {
		return observer.getResultado(EQuantitativo.DISCIPLINA).getResultado();
	}
	
	public boolean getObserverDocente() {
		return observer.isProcedimentoFinalizado(EQuantitativo.DOCENTE);
	}
	
	public long getResultadoDocente() {
		return observer.getResultado(EQuantitativo.DOCENTE).getResultado();
	}
	
	public boolean getObserverEgresso() {
		return observer.isProcedimentoFinalizado(EQuantitativo.EGRESSO);
	}
	
	public long getResultadoEgresso() {
		return observer.getResultado(EQuantitativo.EGRESSO).getResultado();
	}
	
	public boolean getObserverFinanciador() {
		return observer.isProcedimentoFinalizado(EQuantitativo.FINANCIADOR);
	}
	
	public long getResultadoFinanciador() {
		return observer.getResultado(EQuantitativo.FINANCIADOR).getResultado();
	}
	
	public boolean getObserverLinhaPesquisa() {
		return observer.isProcedimentoFinalizado(EQuantitativo.LINHAPESQUISA);
	}
	
	public long getResultadoLinhaPesquisa() {
		return observer.getResultado(EQuantitativo.LINHAPESQUISA).getResultado();
	}
	
	public boolean getObserverParticipanteExterno() {
		return observer.isProcedimentoFinalizado(EQuantitativo.PARTICIPANTEEXTERNO);
	}
	
	public long getResultadoParticipanteExterno() {
		return observer.getResultado(EQuantitativo.PARTICIPANTEEXTERNO).getResultado();
	}
	
	public boolean getObserverPosDoc() {
		return observer.isProcedimentoFinalizado(EQuantitativo.POSDOC);
	}
	
	public long getResultadoPosDoc() {
		return observer.getResultado(EQuantitativo.POSDOC).getResultado();
	}
	
	public boolean getObserverProducaoIntelectual() {
		return observer.isProcedimentoFinalizado(EQuantitativo.PRODUCAOINTELECTUAL);
	}
	
	public long getResultadoProducaoIntelectual() {
		return observer.getResultado(EQuantitativo.PRODUCAOINTELECTUAL).getResultado();
	}
	
	public boolean getObserverProjetoPesquisa() {
		return observer.isProcedimentoFinalizado(EQuantitativo.PROJETOPESQUISA);
	}
	
	public long getResultadoProjetoPesquisa() {
		return observer.getResultado(EQuantitativo.PROJETOPESQUISA).getResultado();
	}
	
	public boolean getObserverTrabalhoConclusao() {
		return observer.isProcedimentoFinalizado(EQuantitativo.TRABALHOCONCLUSAO);
	}
	
	public long getResultadoTrabalhoConclusao() {
		return observer.getResultado(EQuantitativo.TRABALHOCONCLUSAO).getResultado();
	}
	
	public boolean getObserverTurma() {
		return observer.isProcedimentoFinalizado(EQuantitativo.TURMA);
	}
	
	public long getResultadoTurma() {
		return observer.getResultado(EQuantitativo.TURMA).getResultado();
	}

	public ObserverQuantitativo getObserver() {
		return observer;
	}

	public void setObserver(ObserverQuantitativo observer) {
		this.observer = observer;
	}
	
}