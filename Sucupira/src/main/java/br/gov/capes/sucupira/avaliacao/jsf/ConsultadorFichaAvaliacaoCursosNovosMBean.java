package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class ConsultadorFichaAvaliacaoCursosNovosMBean extends SucupiraMBean<FichaAvaliacaoProposta> {
	
	private static final String LISTAGEM = "/cursos_novos/proposta/listaFichaAvaliacaoCursosNovos";
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ConsultadorAvaliacaoMBean controladorFiltrosAvaliacao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processadorSolicitacaoAnalise;
	
	private boolean checkPeriodo;
	private boolean checkEtapa;
	
	private PeriodoAvaliacao periodo;
	private EtapaAvaliacao etapa;
	
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	
	private List<AbstractFichaAvaliacao> fichas;
	private Collection<SelectItem> etapas;
	
	@PostConstruct
	private void init() {
		reset();
	}
	
	public void reset() {
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
		
		controladorFiltrosAvaliacao.reset();
		controladorFiltrosAvaliacao.setObj(new FichaAvaliacaoProposta());
		controladorFiltrosAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		controladorFiltrosAvaliacao.setCheckTipo(true);
		controladorFiltrosAvaliacao.setDisableCheckTipoAvaliacao(true);
		controladorFiltrosAvaliacao.setDisableTipoAvaliacao(true);
		controladorFiltrosAvaliacao.setExibeRelatorioLote(true);
		controladorFiltrosAvaliacao.setExibePeriodo(false);
		controladorFiltrosAvaliacao.setExibeConceito(true);
		controladorFiltrosAvaliacao.setExibeEtapa(false);
		controladorFiltrosAvaliacao.setExibeAnaliseFicha(true);
		controladorFiltrosAvaliacao.iniciarConversacao();
		
		iniciarConversacao();
	}
	
	public String iniciaListagem(){
		reset();
		return LISTAGEM;
	}
	
	private void resetFiltrosConsulta() {
		controladorFiltrosAvaliacao.resetFiltroConsulta();
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
	}
	
	public boolean valida() {
		erros = new ListaMensagens();
		
		boolean filtrosConsultador = controladorFiltrosAvaliacao.validaFiltros();
		
		if (checkPeriodo) {
			if (ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", erros))
				idPeriodoConsulta = periodo.getId();
		}
		
		if (checkEtapa) {
			if (ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", erros))
				idEtapaConsulta = etapa.getId();
		}
		if(controladorFiltrosAvaliacao.isCheckConceito()){
			if(controladorFiltrosAvaliacao.isAprovado())
				controladorFiltrosAvaliacao.setSituacaoAprovado(1);
			else
				controladorFiltrosAvaliacao.setSituacaoAprovado(0);
		}else
			controladorFiltrosAvaliacao.setSituacaoAprovado(null);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return filtrosConsultador;
	}
	
	public String consulta() throws Exception {
		resetFiltrosConsulta();
		
		if (!valida())
			return null;
		
		carregarDadosListagem();
		
		if (fichas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		fichas = getDao(FichaAvaliacaoPropostaDao.class).findGeral(controladorFiltrosAvaliacao.getIdIesConsulta(), controladorFiltrosAvaliacao.getNomeProgramaConsulta(), idPeriodoConsulta, idEtapaConsulta, 
				controladorFiltrosAvaliacao.getIdModalidadeConsulta(), controladorFiltrosAvaliacao.getIdSituacaoFichaConsulta(), controladorFiltrosAvaliacao.getNumPropostaConsulta(), 
				controladorFiltrosAvaliacao.getAnoPropostaConsulta(), controladorFiltrosAvaliacao.getIdTipoConsulta(), controladorFiltrosAvaliacao.getIdAreaConsulta(), controladorFiltrosAvaliacao.isSomenteReconsideracao(), controladorFiltrosAvaliacao.getSituacaoAprovado(),
				controladorPaginacao.getPaginacao());
		
		Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(this.fichas);
		for (AbstractFichaAvaliacao ficha : this.fichas){
			if (reconsideracaoFichas.containsKey(ficha))
				ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
		}
	}
	
	public List<AbstractFichaAvaliacao> getTodasFichas() {
		return getDao(FichaAvaliacaoPropostaDao.class).findGeral(controladorFiltrosAvaliacao.getIdIesConsulta(), controladorFiltrosAvaliacao.getNomeProgramaConsulta(), idPeriodoConsulta, idEtapaConsulta, 
				controladorFiltrosAvaliacao.getIdModalidadeConsulta(), controladorFiltrosAvaliacao.getIdSituacaoFichaConsulta(), controladorFiltrosAvaliacao.getNumPropostaConsulta(), 
				controladorFiltrosAvaliacao.getAnoPropostaConsulta(), controladorFiltrosAvaliacao.getIdTipoConsulta(), controladorFiltrosAvaliacao.getIdAreaConsulta(), controladorFiltrosAvaliacao.isSomenteReconsideracao(), null, controladorPaginacao.getPaginacao()
				);
	}
	
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, 0, 0), "id", "nmPeriodoAvaliacao");
	}
	
	public void getEtapasAvaliacao() throws Exception {
		etapas = toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoPeriodo(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, periodo.getId()), "id", "nmEtapaAvaliacao");
	}

	public ConsultadorAvaliacaoMBean getControladorFiltrosAvaliacao() {
		return controladorFiltrosAvaliacao;
	}

	public void setControladorFiltrosAvaliacao(ConsultadorAvaliacaoMBean controladorFiltrosAvaliacao) {
		this.controladorFiltrosAvaliacao = controladorFiltrosAvaliacao;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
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

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public Collection<SelectItem> getEtapas() {
		return etapas;
	}

	public void setEtapas(Collection<SelectItem> etapas) {
		this.etapas = etapas;
	}

}