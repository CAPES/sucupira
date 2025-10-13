package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dao.EnquadramentoDao;
import br.gov.capes.sucupira.pcn.dao.SolicitacaoCancelamentoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.DocumentoSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.HistoricoSolCancelamento;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.StatusSolicitacaoCancelamento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author thiagoad
 *
 */
@Named
@SessionScoped
public class ConsultaSolCancelamentoPropostaMBean extends SucupiraMBean<SolicitacaoCancelamentoProposta> implements ConsultadorSolicitacaoCancelamentoProposta{
	
	private static final String LISTA_SOLICITACOES = "/cursos_novos/proposta/homologarCancelamento/listaSolicitacaoCancelamento";
	private static final String VIEW_SOLICITACAO = "/cursos_novos/proposta/homologarCancelamento/viewSolicitacaoCancelamento";
	private static final String LISTA_PROPOSTAS = "/cursos_novos/proposta/homologarCancelamento/consultarSolicitacaoPropostas";
	
	private boolean checkNumeroAnoSolicitacao;
	private boolean checkNumeroAnoProposta;
	private boolean checkInstituicaoEnsino;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkCalendario;
	private boolean checkSituacaoSolicitacao;
	private boolean checkModalidade;
	private boolean checkPeriodoSol;
	
	private Long anSolicitacao;
	private Long nrSolicitacao;
	
	private Long anProposta;
	private Long nrProposta;
	
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private AreaAvaliacao areaAvaliacao;
	private CalendarioEvento calendarioEvento;
	private Integer situacaoSolicitacao;
	private ProgramaModalidade modalidade;
	
	private Date inicioPeriodoSol;
	private Date fimPeriodoSol;
	
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;
	
	@Inject
	private HomologacaoCancelamentoPropostaMBean componenteHomologacao;
	
	private List<SolicitacaoCancelamentoProposta> listaSolCancelamentoProposta;
	
	private List<HistoricoSolCancelamento> historicoSolicitacao;
	
	private List<DocumentoSolicitacaoCancelamentoProposta> documentosSolicitacao;
	
	/**
	 * Consultador de propostas
	 */
	@Inject
	private ConsultadorPropostaMBean consultadorProposta;
	
	private boolean listagemSolicitacoes;
	
	/**
	 * Limpa os filtros utilizados.
	 */
	private void resetFiltros(){
		checkNumeroAnoSolicitacao = false;
		checkNumeroAnoProposta = false;
		checkInstituicaoEnsino = false;
		checkPrograma = false;
		checkAreaAvaliacao = true;
		checkCalendario = false;
		checkSituacaoSolicitacao = false;
		checkModalidade =  false;
		checkPeriodoSol = false;
		
		anSolicitacao = null;
		nrSolicitacao = null;
		
		anProposta = null;
		nrProposta = null;
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		calendarioEvento = new CalendarioEvento();
		situacaoSolicitacao = null;
		modalidade = new ProgramaModalidade();
		
		inicioPeriodoSol = null;
		fimPeriodoSol = null;
		listaSolCancelamentoProposta = new ArrayList<SolicitacaoCancelamentoProposta>();
		historicoSolicitacao = new ArrayList<HistoricoSolCancelamento>();
		documentosSolicitacao = new ArrayList<DocumentoSolicitacaoCancelamentoProposta>();
		
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
		componentePaginacao.setPaginaListagem(LISTA_SOLICITACOES);
	}
	
	/**
	 * Método que realiza a seleção de uma solicitação para realizar a homologação ou recusa
	 * @return
	 * @throws ArqException 
	 */
	public String selecionar(SolicitacaoCancelamentoProposta solicitacao) throws ArqException{
		if(solicitacao.getSituacaoAtualSolicitacao().getStatusSolicitacao().isHomologado()){
			addMensagemAviso("A solicitação não pode ser selecionada pois seu cancelamento já foi homologado.");
			return null;
		}
		
		return componenteHomologacao.entrarHomologacao(solicitacao, this);
	}
	
	/**
	 * Método que inicializa a consulta de todas as propostas, acessando a listagem.
	 * @return
	 */
	public String iniciarConsultaPropostas(){
		resetFiltros();
		componentePaginacao.iniciarConversacao();
		listagemSolicitacoes = true;
		return redirect(LISTA_PROPOSTAS);
	}
	
	/**
	 * Método que inicializa a consulta, acessando a listagem.
	 * @return
	 */
	public String iniciarConsulta(){
		resetFiltros();
		componentePaginacao.iniciarConversacao();
		checkSituacaoSolicitacao = true;
		listagemSolicitacoes = false;
		situacaoSolicitacao = StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO;
		return redirect(LISTA_SOLICITACOES);
	}
	
	/**
	 * Método que carrega os dados da listagem com base nos filtros, caso tenham sido informados.
	 */
	public void carregarDadosListagem(){
		
		Long anoSol = null; 
		Long numSol = null; 
		Long anoProp = null;
		Long numProp = null; 
		Long idIes = null;
		String nomeProg = null; 
		Long idArea = null;
		Long idCalendario = null;
		Long idModalidade = null;
		Date inicio = null;
		Date fim = null;
		
		if(anSolicitacao!=null)
			anoSol = anSolicitacao;
		if(nrSolicitacao!=null)
			numSol = nrSolicitacao;
		
		if(anProposta != null)
			anoProp = anProposta;
		if(nrProposta!=null)
			numProp = nrProposta;
		
		if(!ValidatorUtil.isEmpty(instituicaoEnsino))
			idIes = instituicaoEnsino.getId();
		
		if(!ValidatorUtil.isEmpty(programa.getNome()))
			nomeProg = programa.getNome();
		
		
		if(!ValidatorUtil.isEmpty(areaAvaliacao))
			idArea = areaAvaliacao.getId();
		if(!ValidatorUtil.isEmpty(calendarioEvento))
			idCalendario = calendarioEvento.getId();
		if(!ValidatorUtil.isEmpty(modalidade))
			idModalidade = modalidade.getId();
		
		if(!ValidatorUtil.isEmpty(inicioPeriodoSol) && !ValidatorUtil.isEmpty(fimPeriodoSol)){
			inicio = CalendarUtil.descartarHoras(inicioPeriodoSol);
			fim = CalendarUtil.descartarHoras(fimPeriodoSol);
		}
		
		Integer situacao = situacaoSolicitacao;
		
		listaSolCancelamentoProposta = getDao(SolicitacaoCancelamentoPropostaDao.class).findSolicitacoesCancelamentoBySituacao(
				numSol, 
				anoSol, 
				numProp, 
				anoProp, 
				idIes, 
				null, 
				nomeProg, 
				idArea, 
				idCalendario, 
				situacao, 
				idModalidade, 
				inicio, 
				fim,
				listagemSolicitacoes,
				componentePaginacao.getPaginacao());
	}
	
	/**
	 * Método que valida os filtros da consulta e gera uma lista de mensagens caso exista algum campo a ser criticado.
	 * @return
	 */
	private ListaMensagens findErrosFiltrosConsultar(){
		ListaMensagens linhaErro = new ListaMensagens();
		
		if(checkNumeroAnoSolicitacao) {
			if(ValidatorUtil.isEmpty(nrSolicitacao) || ValidatorUtil.isEmpty(anSolicitacao)){
				linhaErro.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano Solicitação");
			}
		}else{
			nrSolicitacao = null;
			anSolicitacao = null;
		}
		if(checkNumeroAnoProposta) {
			if(ValidatorUtil.isEmpty(nrProposta) || ValidatorUtil.isEmpty(anProposta)){
				linhaErro.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano Proposta");
			}
		}else{
			nrProposta = null;
			anProposta = null;
		}
		
		if(checkInstituicaoEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", linhaErro);
		}else{
			instituicaoEnsino = new InstituicaoEnsino();
		}

		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", linhaErro);
		}else{
			programa.setNome("");
		}

		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", linhaErro);
		}else{
			modalidade = new ProgramaModalidade();
		}

		if(checkCalendario){
			ValidatorUtil.validateRequiredFiltroBusca(calendarioEvento.getId(), "Calendário", linhaErro);
		}else{
			calendarioEvento = new CalendarioEvento();
		}

		if(checkSituacaoSolicitacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacaoSolicitacao, "Situação da Proposta", linhaErro);
		}else{
			situacaoSolicitacao = 0;
		}

 		if(checkPeriodoSol){
			if(ValidatorUtil.validateCampoDate(inicioPeriodoSol, "Data Inicial", linhaErro) && ValidatorUtil.validateCampoDate(fimPeriodoSol, "Data Final", linhaErro)){
				ValidatorUtil.validaDatasNoPeriodoInformado(inicioPeriodoSol, fimPeriodoSol, "Período da Solicitação", linhaErro);
				ValidatorUtil.validaOrdemTemporalDatas(inicioPeriodoSol, fimPeriodoSol, true, "Período da Solicitação", linhaErro);
			}
		}else{
			inicioPeriodoSol = null;
			fimPeriodoSol = null;
		}

		addMensagens(linhaErro);
		
		return linhaErro;
	}
	
	/**
	 * Método que realiza a chamada a consulta
	 */
	public String consultar(){
		erros = findErrosFiltrosConsultar();
		if(!erros.isEmpty())
			return redirect(LISTA_SOLICITACOES);
		componentePaginacao.iniciarConversacao();
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(listaSolCancelamentoProposta))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(LISTA_SOLICITACOES);
	}

	
	/**
	 * Método que realiza a chamada a consulta
	 */
	public String consultarPropostas(){
		erros = findErrosFiltrosConsultar();
		if(!erros.isEmpty())
			return redirect(LISTA_SOLICITACOES);
		componentePaginacao.iniciarConversacao();
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(listaSolCancelamentoProposta))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA_PROPOSTAS);
	}
	/**
	 * Método que cancela a operação e direciona para a página do módulo.
	 */
	public String cancelar(){
		componentePaginacao.finalizarConversacao();
		return super.cancelar();
	}
	
	/**
	 * Método utilizado para exibir em tela a quantidade de solicitações pendentes de homologação.
	 * @return
	 */
	public long getHomologacoesPendentes(){
		return getDao(SolicitacaoCancelamentoPropostaDao.class).qtSolicitacoesPendentes();
	}
	
	/**
	 * Método visualizar que recebe uma solicitação de cancelamento de proposta e direciona para a tela de visualização.
	 * @param solicitacao
	 * @return
	 * @throws ArqException
	 */
	public String visualizar(SolicitacaoCancelamentoProposta solicitacao) throws ArqException{
		
		consultadorProposta.visualizar(solicitacao.getPropostaPrograma());
		historicoSolicitacao = getGenericDao().findByField(HistoricoSolCancelamento.class, "solicitacao.id", solicitacao.getId(), "dataSituacao", "desc");
		documentosSolicitacao = getGenericDao().findByField(DocumentoSolicitacaoCancelamentoProposta.class, "solicitacaoCancelamento.id", solicitacao.getId());
		
		return redirect(VIEW_SOLICITACAO);
	}
	
	/**
	 * Método que é utilizado para popular o combo de áreas de avaliação.
	 * @return
	 */
	public List<SelectItem> getAreasAvaliacao() {
		List<AreaAvaliacao> areas = getDao(EnquadramentoDao.class).findAreaAvaliacaoVinculadaProposta();
		areas.add(new AreaAvaliacao(0,"TODAS AS ÁREAS DE AVALIAÇÃO"));
		return toSelectItens(areas, "id", "nome");
	}

	public List<SelectItem> getSituacoes(){
		return toSelectItens(StatusSolicitacaoCancelamento.getSituacoes(), "status", "descricao");
	}
	
	/**
	 * Recupera todos os calendários de proposta de programa/curso
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendarios() throws Exception {
		return toSelectItens(getDao(CalendarioCursosNovosDao.class).findGeral(null, 0, null, null, null), "id", "denominacao");
	}
	
	public boolean isCheckNumeroAnoSolicitacao() {
		return checkNumeroAnoSolicitacao;
	}

	public void setCheckNumeroAnoSolicitacao(boolean checkNumeroAnoSolicitacao) {
		this.checkNumeroAnoSolicitacao = checkNumeroAnoSolicitacao;
	}

	public boolean isCheckNumeroAnoProposta() {
		return checkNumeroAnoProposta;
	}

	public void setCheckNumeroAnoProposta(boolean checkNumeroAnoProposta) {
		this.checkNumeroAnoProposta = checkNumeroAnoProposta;
	}

	public boolean isCheckInstituicaoEnsino() {
		return checkInstituicaoEnsino;
	}

	public void setCheckInstituicaoEnsino(boolean checkInstituicaoEnsino) {
		this.checkInstituicaoEnsino = checkInstituicaoEnsino;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckSituacaoSolicitacao() {
		return checkSituacaoSolicitacao;
	}

	public void setCheckSituacaoSolicitacao(boolean checkSituacaoSolicitacao) {
		this.checkSituacaoSolicitacao = checkSituacaoSolicitacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckPeriodoSol() {
		return checkPeriodoSol;
	}

	public void setCheckPeriodoSol(boolean checkPeriodoSol) {
		this.checkPeriodoSol = checkPeriodoSol;
	}

	public Long getAnSolicitacao() {
		return anSolicitacao;
	}

	public void setAnSolicitacao(Long anSolicitacao) {
		this.anSolicitacao = anSolicitacao;
	}

	public Long getNrSolicitacao() {
		return nrSolicitacao;
	}

	public void setNrSolicitacao(Long nrSolicitacao) {
		this.nrSolicitacao = nrSolicitacao;
	}

	public Long getAnProposta() {
		return anProposta;
	}

	public void setAnProposta(Long anProposta) {
		this.anProposta = anProposta;
	}

	public Long getNrProposta() {
		return nrProposta;
	}

	public void setNrProposta(Long nrProposta) {
		this.nrProposta = nrProposta;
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

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public CalendarioEvento getCalendarioEvento() {
		return calendarioEvento;
	}

	public void setCalendarioEvento(CalendarioEvento calendarioEvento) {
		this.calendarioEvento = calendarioEvento;
	}

	public Integer getSituacaoSolicitacao() {
		return situacaoSolicitacao;
	}

	public void setSituacaoSolicitacao(Integer situacaoSolicitacao) {
		this.situacaoSolicitacao = situacaoSolicitacao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public Date getInicioPeriodoSol() {
		return inicioPeriodoSol;
	}

	public void setInicioPeriodoSol(Date inicioPeriodoSol) {
		this.inicioPeriodoSol = inicioPeriodoSol;
	}

	public Date getFimPeriodoSol() {
		return fimPeriodoSol;
	}

	public void setFimPeriodoSol(Date fimPeriodoSol) {
		this.fimPeriodoSol = fimPeriodoSol;
	}

	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
	}

	public List<SolicitacaoCancelamentoProposta> getListaSolCancelamentoProposta() {
		return listaSolCancelamentoProposta;
	}

	public void setListaSolCancelamentoProposta(List<SolicitacaoCancelamentoProposta> listaSolCancelamentoProposta) {
		this.listaSolCancelamentoProposta = listaSolCancelamentoProposta;
	}

	public List<HistoricoSolCancelamento> getHistoricoSolicitacao() {
		return historicoSolicitacao;
	}

	public void setHistoricoSolicitacao(List<HistoricoSolCancelamento> historicoSolicitacao) {
		this.historicoSolicitacao = historicoSolicitacao;
	}

	public List<DocumentoSolicitacaoCancelamentoProposta> getDocumentosSolicitacao() {
		return documentosSolicitacao;
	}

	public void setDocumentosSolicitacao(List<DocumentoSolicitacaoCancelamentoProposta> documentosSolicitacao) {
		this.documentosSolicitacao = documentosSolicitacao;
	}

	public boolean isListagemSolicitacoes() {
		return listagemSolicitacoes;
	}

	public void setListagemSolicitacoes(boolean listagemSolicitacoes) {
		this.listagemSolicitacoes = listagemSolicitacoes;
	}
	
}
