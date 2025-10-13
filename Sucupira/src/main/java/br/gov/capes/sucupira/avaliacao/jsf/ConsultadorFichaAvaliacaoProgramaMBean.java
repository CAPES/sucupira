package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dto.FiltroFichaAvaliacaoProgramaDTO;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class ConsultadorFichaAvaliacaoProgramaMBean extends SucupiraMBean<FichaAvaliacaoPrograma> {

	private static final String LISTAGEM = "/avaliacao_programas/consulta/listaFichaAvaliacaoPrograma";
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ConsultadorAvaliacaoMBean controladorFiltrosAvaliacao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	private boolean checkAssociacao;
	private boolean checkDataInicio;
	private boolean checkQntColeta;
	private boolean checkNotaAtual;
	private boolean checkNotaAvaliacao;
	
	private boolean emAssociacao;
	private Date dataInicio;
	private OperadorComparacao operadorDataInicio;
	private Long qntColeta;
	private OperadorComparacao operadorQntColeta;
	private String notaAtual;
	private List<String> notasAtuaisAdicionadas;
	private String notaAvaliacao;
	private List<String> notasAvaliacaoAdicionadas;
	
	private boolean emAssociacaoConsulta;
	private Date dataInicioConsulta;
	private OperadorComparacao operadorDataInicioConsulta;
	private Long qntColetaConsulta;
	private OperadorComparacao operadorQntColetaConsulta;
	private List<String> notasAtuaisConsulta;
	private List<String> notasAvaliacaoConsulta;
	
	private List<AbstractFichaAvaliacao> fichas;
	private FiltroFichaAvaliacaoProgramaDTO filtro; 
	
	@PostConstruct
	private void init(){
		reset();
	}
	
	public void reset(){
		notasAtuaisAdicionadas = new ArrayList<>();
		notasAvaliacaoAdicionadas = new ArrayList<>();
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
		
		controladorFiltrosAvaliacao.reset();
		controladorFiltrosAvaliacao.setExibeNumeroAno(false);
		controladorFiltrosAvaliacao.setCheckTipo(true);
		controladorFiltrosAvaliacao.setDisableTipoAvaliacao(true);
		controladorFiltrosAvaliacao.setDisableCheckTipoAvaliacao(true);
		controladorFiltrosAvaliacao.setObj(new FichaAvaliacaoPrograma());
		controladorFiltrosAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		controladorFiltrosAvaliacao.setCheckPeriodo(true);
		controladorFiltrosAvaliacao.setDisableCheckPeriodo(true);
		controladorFiltrosAvaliacao.setExibeRelatorioLote(true);
		controladorFiltrosAvaliacao.setExibeSituacaoPrograma(true);
		controladorFiltrosAvaliacao.setDisableSituacaoAvaliacao(false);
		controladorFiltrosAvaliacao.setUtilizarAddSituacao(true);
		controladorFiltrosAvaliacao.setExibeAnaliseFicha(true);
		controladorFiltrosAvaliacao.iniciarConversacao();
		
		iniciarConversacao();
	}
	
	public String iniciaListagem(){
		return LISTAGEM;
	}
	
	private void resetFiltroConsulta(){
		controladorFiltrosAvaliacao.resetFiltroConsulta();
		emAssociacaoConsulta = false;
		operadorDataInicioConsulta = null;
		dataInicioConsulta = null;
		operadorQntColetaConsulta = null;
		qntColetaConsulta = null;
		notasAtuaisConsulta = null;
		notasAvaliacaoConsulta = null;
	}
	
	public boolean valida(){
		erros = new ListaMensagens();
		boolean filtrosConsultador = controladorFiltrosAvaliacao.validaFiltros();
		
		if (checkAssociacao) {
			if (ValidatorUtil.validateRequiredFiltroBusca(emAssociacao, "Programas em Forma Associativa?", erros))
				emAssociacaoConsulta = emAssociacao;
		}
		
		if (checkDataInicio) {
			if (ValidatorUtil.validateCampoDate(dataInicio, "Data de Início", erros) && ValidatorUtil.validateRequired(operadorDataInicio, "Data de Início (Operação de Comparação)", erros)) {
				operadorDataInicioConsulta = operadorDataInicio;
				dataInicioConsulta = dataInicio;
			}else
				dataInicio=null;
		}
		
		if (checkQntColeta) {
			if (!controladorFiltrosAvaliacao.isCheckPeriodo() || ValidatorUtil.isEmpty(controladorFiltrosAvaliacao.getPeriodo()))
				erros.addErro("Para utilizar o filtro 'Quantidade de Coletas enviados' é necessário informar o 'Período de Avaliação'.");
			if (ValidatorUtil.validateRequiredFiltroBusca(qntColeta, "Quantidade de Coletas enviados", erros) 
					&& ValidatorUtil.validateRequiredFiltroBusca(operadorQntColeta, "Quantidade de Coletas enviados (Operador de Comparação)", erros)) {
				operadorQntColetaConsulta = operadorQntColeta;
				qntColetaConsulta = qntColeta;
			}
		}
		
		if (checkNotaAtual)
			if (ValidatorUtil.validateRequiredFiltroBusca(notasAtuaisAdicionadas, "Nota do Programa Anterior à Avaliação no Período", erros))
				notasAtuaisConsulta = notasAtuaisAdicionadas;
		
		if (checkNotaAvaliacao) {
			if (!controladorFiltrosAvaliacao.isCheckPeriodo() || ValidatorUtil.isEmpty(controladorFiltrosAvaliacao.getPeriodo()))
				erros.addErro("Para utilizar o filtro 'Nota da Avaliação' é necessário informar o 'Período de Avaliação'.");
			if (ValidatorUtil.validateRequiredFiltroBusca(notasAvaliacaoAdicionadas, "Nota da Avaliação", erros))
				notasAvaliacaoConsulta = notasAvaliacaoAdicionadas;
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return filtrosConsultador;
	}
	
	public String consulta() throws Exception{

		if (!valida())
			return null;
		
//		resetFiltroConsulta();
		carregarDadosListagem();
		
		if (fichas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		FiltroFichaAvaliacaoProgramaDTO filtro = preparaFiltro();
		fichas = getDao(FichaAvaliacaoProgramaDao.class).findFichasAvaliacaoPrograma(filtro, controladorPaginacao.getPaginacao());
		
		Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(this.fichas);
		for (AbstractFichaAvaliacao ficha : this.fichas){
			if (reconsideracaoFichas.containsKey(ficha))
				ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
		}
		
	}
	
	private FiltroFichaAvaliacaoProgramaDTO preparaFiltro() {
		filtro = new FiltroFichaAvaliacaoProgramaDTO();
		filtro.setIdIes(controladorFiltrosAvaliacao.getIdIesConsulta());
		filtro.setNomePrograma(controladorFiltrosAvaliacao.getNomeProgramaConsulta());
		filtro.setIdPeriodo(controladorFiltrosAvaliacao.getIdPeriodoConsulta());
		filtro.setIdEtapa(controladorFiltrosAvaliacao.getIdEtapaConsulta());
		filtro.setIdTipo(controladorFiltrosAvaliacao.getIdTipoConsulta());
		filtro.setIdsSituacaoPreenchimento(controladorFiltrosAvaliacao.getIdSituacaoFichaConsulta());
		filtro.setIdsSituacaoAvaliacaoPrograma(controladorFiltrosAvaliacao.getIdSituacaoProgramaConsulta());
		filtro.setAreaAvaliacao(controladorFiltrosAvaliacao.getIdAreaConsulta());
		filtro.setIdModalidade(controladorFiltrosAvaliacao.getIdModalidadeConsulta());
		filtro.setSomenteReconsideracao(controladorFiltrosAvaliacao.isSomenteReconsideracao());
		filtro.setEmAssociacao(checkAssociacao ? emAssociacaoConsulta : null);
		filtro.setOperadorDataInicio(operadorDataInicio);
		filtro.setDataInicio(dataInicioConsulta);
		filtro.setOperadorQntColeta(operadorQntColetaConsulta);
		filtro.setQntColeta(qntColetaConsulta);
		filtro.setNotasAtual(notasAtuaisConsulta);
		filtro.setNotasAvaliacao(notasAvaliacaoConsulta);
		
		return filtro;
	}
	
	public List<AbstractFichaAvaliacao> getTodasFichas(){
		return getDao(FichaAvaliacaoProgramaDao.class).findFichasAvaliacaoPrograma(filtro, null);
	}
	
	public Collection<SelectItem> getOperadoresComparacao(){
		return toSelectItens(Arrays.asList(OperadorComparacao.values()), "titulo");
	}
	
	public Collection<SelectItem> getQuantidadesColeta(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		int anoAtual = CalendarUtil.getAnoAtual();
		for(int i = anoAtual; i > MENOR_ANO_BASE_COLETA; i--)
			lista.add(new SelectItem(i, String.valueOf(i)));
		
		List<SelectItem> qnts = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(lista)) {
			for (int i = 0 ; i <= lista.size(); i++)
				qnts.add(new SelectItem(i, String.valueOf(i)));
		}
		
		return qnts;
	}
	
	/**
	 * Retorna os valores possíveis para conceito do programa
	 * 
	 * @return
	 */
	public List<SelectItem> getComboCursoConceito() {
		return CursoConceito.getComboCursoConceitoAvaliacao();
	}
	
	public void addNotaAtual(ActionEvent e) {
		if (notasAtuaisAdicionadas.contains(notaAtual)) {
			addMensagemErroAjax("A nota atual do programa já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		notasAtuaisAdicionadas.add(notaAtual);
	}
	
	public void addNotaAvaliacao(ActionEvent e) {
		if (notasAvaliacaoAdicionadas.contains(notaAvaliacao)) {
			addMensagemErroAjax("A nota da avaliação do programa já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		notasAvaliacaoAdicionadas.add(notaAvaliacao);
	}
	
	public void removeNotaAtual(ActionEvent e) {
		if (!isExisteParametro("nAtualAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a nota atual para remoção.", e.getComponent().getClientId());
			return;
		}
		String notaAtualRemove = getParameter("nAtualAdicionada");
		if (!notasAtuaisAdicionadas.contains(notaAtualRemove)) {
			addMensagemErroAjax("A nota atual do programa não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		notasAtuaisAdicionadas.remove(notaAtualRemove);
	}
	
	public void removeNotaAvaliacao(ActionEvent e) {
		if (!isExisteParametro("nAvaliacaoAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a nota da avaliação para remoção.", e.getComponent().getClientId());
			return;
		}
		
		String notaAvaliacaoRemove = getParameter("nAvaliacaoAdicionada");
		if (!notasAvaliacaoAdicionadas.contains(notaAvaliacaoRemove)) {
			addMensagemErroAjax("A nota atual do programa não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		notasAvaliacaoAdicionadas.remove(notaAvaliacaoRemove);
	}
	
	public ConsultadorAvaliacaoMBean getControladorFiltrosAvaliacao() {
		return controladorFiltrosAvaliacao;
	}

	public void setControladorFiltrosAvaliacao(ConsultadorAvaliacaoMBean controlador) {
		this.controladorFiltrosAvaliacao = controlador;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public boolean isCheckAssociacao() {
		return checkAssociacao;
	}
	public void setCheckAssociacao(boolean checkAssociacao) {
		this.checkAssociacao = checkAssociacao;
	}
	public boolean isCheckDataInicio() {
		return checkDataInicio;
	}
	public void setCheckDataInicio(boolean checkDataInicio) {
		this.checkDataInicio = checkDataInicio;
	}
	public boolean isCheckQntColeta() {
		return checkQntColeta;
	}
	public void setCheckQntColeta(boolean checkQntColeta) {
		this.checkQntColeta = checkQntColeta;
	}
	public boolean isCheckNotaAtual() {
		return checkNotaAtual;
	}
	public void setCheckNotaAtual(boolean checkNotaAtual) {
		this.checkNotaAtual = checkNotaAtual;
	}
	public boolean isCheckNotaAvaliacao() {
		return checkNotaAvaliacao;
	}
	public void setCheckNotaAvaliacao(boolean checkNotaAvaliacao) {
		this.checkNotaAvaliacao = checkNotaAvaliacao;
	}
	public boolean isEmAssociacao() {
		return emAssociacao;
	}
	public void setEmAssociacao(boolean emAssociacao) {
		this.emAssociacao = emAssociacao;
	}
	public Date getDataInicio() {
		return dataInicio;
	}
	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}
	public OperadorComparacao getOperadorDataInicio() {
		return operadorDataInicio;
	}
	public void setOperadorDataInicio(OperadorComparacao operadorDataInicio) {
		this.operadorDataInicio = operadorDataInicio;
	}
	public Long getQntColeta() {
		return qntColeta;
	}
	public void setQntColeta(Long qntColeta) {
		this.qntColeta = qntColeta;
	}
	public OperadorComparacao getOperadorQntColeta() {
		return operadorQntColeta;
	}
	public void setOperadorQntColeta(OperadorComparacao operadorQntColeta) {
		this.operadorQntColeta = operadorQntColeta;
	}
	public String getNotaAtual() {
		return notaAtual;
	}
	public void setNotaAtual(String notaAtual) {
		this.notaAtual = notaAtual;
	}
	public List<String> getNotasAtuaisAdicionadas() {
		return notasAtuaisAdicionadas;
	}
	public void setNotasAtuaisAdicionadas(List<String> notasAtuaisAdicionadas) {
		this.notasAtuaisAdicionadas = notasAtuaisAdicionadas;
	}
	public String getNotaAvaliacao() {
		return notaAvaliacao;
	}
	public void setNotaAvaliacao(String notaAvaliacao) {
		this.notaAvaliacao = notaAvaliacao;
	}
	public List<String> getNotasAvaliacaoAdicionadas() {
		return notasAvaliacaoAdicionadas;
	}
	public void setNotasAvaliacaoAdicionadas(List<String> notasAvaliacaoAdicionadas) {
		this.notasAvaliacaoAdicionadas = notasAvaliacaoAdicionadas;
	}

	public FiltroFichaAvaliacaoProgramaDTO getFiltro() {
		return filtro;
	}

	public void setFiltro(FiltroFichaAvaliacaoProgramaDTO filtro) {
		this.filtro = filtro;
	}
	
}
