package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.SolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class ConsultadorSolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> {

	private static final String LISTAGEM = "/gestao_minter_dinter/solicitacao/listagem";
	
	@Inject
	private SolicitacaoProgramaMinterDinterDao dao;
	
	private Long numero;
	private Integer ano;
	private TipoSolicitacao tipoSolicitacao;
	private StatusSolicitacao statusSolicitacao;
	private Date periodoInicio;
	private Date periodoFim;
	private TipoMinterDinter tipoMinterDinter;
	private Programa programa;
	private InstituicaoEnsino instituicao;
	private AreaAvaliacao areaAvaliacao;
	private ProgramaModalidade modalidade;
	
	private boolean exibeNumeroAno;
	private boolean exibeTipoSolicitacao;
	private boolean exibeStatusSolicitacao;
	private boolean exibePeriodo;
	private boolean exibeTipoMinterDinter;
	private boolean exibePrograma;
	private boolean exibeInstituicao;
	private boolean exibeAreaAvaliacao;
	private boolean exibeModalidade;
	
	private boolean checkNumeroAno;
	private boolean checkTipoSolicitacao;
	private boolean checkStatusSolicitacao;
	private boolean checkPeriodo;
	private boolean checkTipoMinterDinter;
	private boolean checkPrograma;
	private boolean checkInstituicao;
	private boolean checkAreaAvaliacao;
	private boolean checkModalidade;
	
	private boolean disabledNumeroAno;
	private boolean disabledTipoSolicitacao;
	private boolean disabledStatusSolicitacao;
	private boolean disabledPeriodo;
	private boolean disabledTipoMinterDinter;
	private boolean disabledPrograma;
	private boolean disabledInstituicao;
	private boolean disabledAreaAvaliacao;
	private boolean disabledModalidade;
	
	private boolean disabledCheckNumeroAno;
	private boolean disabledCheckTipoSolicitacao;
	private boolean disabledCheckStatusSolicitacao;
	private boolean disabledCheckPeriodo;
	private boolean disabledCheckTipoMinterDinter;
	private boolean disabledCheckPrograma;
	private boolean disabledCheckInstituicao;
	private boolean disabledCheckAreaAvaliacao;
	private boolean disabledCheckModalidade;
	
	private List<InstituicaoEnsino> listaIes;
	
	private List<SolicitacaoProgramaMinterDinter> solicitacoes;
	
	private List<TipoMinterDinter> tiposCombo;
	
	/**
	 * Variaveis utilizadas na consulta
	 */
	private long numeroConsulta;
	private int anoConsulta;
	private List<Integer> statusConsulta;
	private Date periodoInicioConsulta;
	private Date periodoFimConsulta;
	private long tipoMinterDinterConsulta;
	private long idProgramaConsulta;
	private String nmProgramaConsulta;
	private List<Long> iesConsulta;
	private long areaConsulta;
	private long modalidadeConsulta;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	public void reset(){
		obj = new SolicitacaoProgramaMinterDinter();
		objView = new SolicitacaoProgramaMinterDinter();
		
		numero = null;
		ano = new Integer(getAnoAtual());
		tipoSolicitacao = new TipoSolicitacao();
		periodoInicio = null;
		periodoFim = null;
		tipoMinterDinter = new TipoMinterDinter();
		statusSolicitacao = new StatusSolicitacao(0);
		programa = new Programa();
		instituicao = new InstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		modalidade = new ProgramaModalidade();
		
		exibeNumeroAno =
		exibeTipoSolicitacao =
		exibeStatusSolicitacao =
		exibePeriodo =
		exibeTipoMinterDinter =
		exibePrograma =
		exibeInstituicao =
		exibeAreaAvaliacao =
		exibeModalidade = true;
		
		checkNumeroAno =
		checkTipoSolicitacao =
		checkStatusSolicitacao =
		checkPeriodo =
		checkTipoMinterDinter =
		checkPrograma =
		checkInstituicao =
		checkAreaAvaliacao =
		checkModalidade = false;
		
		disabledNumeroAno =
		disabledTipoSolicitacao =
		disabledStatusSolicitacao =
		disabledPeriodo =
		disabledTipoMinterDinter =
		disabledPrograma =
		disabledInstituicao =
		disabledAreaAvaliacao =
		disabledModalidade = false;
		
		disabledCheckNumeroAno =
		disabledCheckTipoSolicitacao =
		disabledCheckStatusSolicitacao =
		disabledCheckPeriodo =
		disabledCheckTipoMinterDinter =
		disabledCheckPrograma =
		disabledCheckInstituicao =
		disabledCheckAreaAvaliacao =
		disabledCheckModalidade = false;
		
		exibePrograma = exibeModalidade = exibeInstituicao = exibeAreaAvaliacao = exibeNumeroAno = 
				exibePeriodo = exibeStatusSolicitacao = exibeTipoMinterDinter = exibeTipoSolicitacao = true;
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
	}
	
	public String iniciaListagem(){
		reset();
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public String iniciaListagemProReitor(){
		
		if (!getUsuarioLogado().proReitor() || !getModuloObjAtual().isPortalProReitor())
			return null;
		
		reset();
		if (getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
			setDisabledCheckInstituicao(true);
			setDisabledInstituicao(true);
			setCheckInstituicao(true);
			setInstituicao(getUsuarioLogado().getProReitor().getInstituicoes().get(0));
		}
		setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
		
		if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getPrograma())){
			setPrograma((Programa) getUsuarioLogado().getPrograma());
			setCheckPrograma(true);
		}
		
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	private boolean validaConsulta(){
		numeroConsulta = 0;
		anoConsulta = 0;
		statusConsulta = new ArrayList<>();
		periodoInicioConsulta = null;
		periodoFimConsulta = null;
		tipoMinterDinterConsulta = 0;
		idProgramaConsulta = 0;
		nmProgramaConsulta = null;
		areaConsulta = 0;
		modalidadeConsulta = 0;
		iesConsulta = new ArrayList<>();
		
		erros = new ListaMensagens();
		
		if (checkNumeroAno){
			if (ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", erros)){
				numeroConsulta = numero;
				anoConsulta = ano;
			}
		}
		
		if (checkStatusSolicitacao){
			if (ValidatorUtil.validateRequiredFiltroBusca(statusSolicitacao.getStatus(), "Situação", erros))
				statusConsulta.add(statusSolicitacao.getStatus());
		}
		
		if (checkTipoMinterDinter){
			if (ValidatorUtil.validateRequiredFiltroBusca(tipoMinterDinter, "Tipo de Projeto", erros))
				tipoMinterDinterConsulta = tipoMinterDinter.getId();
		}
		
		if (checkPeriodo){
			if (ValidatorUtil.isEmpty(periodoInicio) && ValidatorUtil.isEmpty(periodoFim)) {
				erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período da Solicitação");
			} else{
				periodoInicioConsulta = periodoInicio;
				periodoFimConsulta = periodoFim;
				ValidatorUtil.validaDatasNoPeriodoInformado(periodoInicio, periodoFim, "Período da Solicitação", erros);
				ValidatorUtil.validaOrdemTemporalDatas(periodoInicio, periodoFim, true, "Período da Solicitação", erros);
			}
		}
		
		if (checkPrograma){
			if (ValidatorUtil.isEmpty(programa.getId()) && ValidatorUtil.isEmpty(programa.getNome())){
				erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa");
			} else if (ValidatorUtil.isNotEmpty(programa.getId())) {
				idProgramaConsulta = programa.getId();
			} else {
				nmProgramaConsulta = programa.getNome();
			}
		}
		
		if (checkAreaAvaliacao){
			if (ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
				areaConsulta = areaAvaliacao.getId();
		}
		
		if (checkModalidade){
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				modalidadeConsulta = modalidade.getId();
		}
		
		if (checkInstituicao){
			if (ValidatorUtil.validateRequiredFiltroBusca(instituicao, "Instituição de Ensino", erros))
				iesConsulta.add(instituicao.getId());
		} else if (ValidatorUtil.isNotEmpty(listaIes)){
			iesConsulta = SucupiraUtil.getIdsObjetos(listaIes);
		}
		
		if (!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	public String consulta() throws Exception{
		solicitacoes = new ArrayList<>();
		
		if (!validaConsulta())
			return null;
		
		solicitacoes = new ArrayList<SolicitacaoProgramaMinterDinter>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if (ValidatorUtil.isEmpty(solicitacoes))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		solicitacoes = dao.findGeral(numeroConsulta,anoConsulta, tipoMinterDinterConsulta, 
				statusConsulta, periodoInicioConsulta, periodoFimConsulta, 0, idProgramaConsulta,
				nmProgramaConsulta, areaConsulta, modalidadeConsulta, iesConsulta,
				controladorPaginacao.getPaginacao(), tipoSolicitacao.getId());
	}

	public List<SelectItem> getTiposSolicitacao(){
		return toSelectItens(dao.findTipoSolicitacaoMinterDinter(), "id", "descricao");
	}
	
	public List<SelectItem> getTiposMinterDinter(){
		
		if (ValidatorUtil.isNotEmpty(tiposCombo)){
			return toSelectItens(tiposCombo, "id", "descricao");
		}
		
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}
	
	public List<SelectItem> getSituacoesSolicitacao(){
		return toSelectItens(Arrays.asList(
				new StatusSolicitacao(StatusSolicitacao.ENVIADA), 
				new StatusSolicitacao(StatusSolicitacao.RETORNADA),
				new StatusSolicitacao(StatusSolicitacao.RECUSADA),
				new StatusSolicitacao(StatusSolicitacao.AUTORIZADA), 
				new StatusSolicitacao(StatusSolicitacao.CANCELADA), 
				new StatusSolicitacao(StatusSolicitacao.HOMOLOGADA)), "status", "descricao");
	}

	public List<SelectItem> getInstituicaoEnsinoCombo(){
		return toSelectItens(listaIes, "id", "nomeSigla");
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

	public TipoSolicitacao getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(TipoSolicitacao tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public StatusSolicitacao getStatusSolicitacao() {
		return statusSolicitacao;
	}

	public void setStatusSolicitacao(StatusSolicitacao statusSolicitacao) {
		this.statusSolicitacao = statusSolicitacao;
	}

	public Date getPeriodoInicio() {
		return periodoInicio;
	}

	public void setPeriodoInicio(Date periodoInicio) {
		this.periodoInicio = periodoInicio;
	}

	public Date getPeriodoFim() {
		return periodoFim;
	}

	public void setPeriodoFim(Date periodoFim) {
		this.periodoFim = periodoFim;
	}

	public TipoMinterDinter getTipoMinterDinter() {
		return tipoMinterDinter;
	}

	public void setTipoMinterDinter(TipoMinterDinter tipoMinterDinter) {
		this.tipoMinterDinter = tipoMinterDinter;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckTipoSolicitacao() {
		return checkTipoSolicitacao;
	}

	public void setCheckTipoSolicitacao(boolean checkTipoSolicitacao) {
		this.checkTipoSolicitacao = checkTipoSolicitacao;
	}

	public boolean isCheckStatusSolicitacao() {
		return checkStatusSolicitacao;
	}

	public void setCheckStatusSolicitacao(boolean checkStatusSolicitacao) {
		this.checkStatusSolicitacao = checkStatusSolicitacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckTipoMinterDinter() {
		return checkTipoMinterDinter;
	}

	public void setCheckTipoMinterDinter(boolean checkTipoMinterDinter) {
		this.checkTipoMinterDinter = checkTipoMinterDinter;
	}

	public List<SolicitacaoProgramaMinterDinter> getSolicitacoes() {
		return solicitacoes;
	}

	public void setSolicitacoes(List<SolicitacaoProgramaMinterDinter> solicitacoes) {
		this.solicitacoes = solicitacoes;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public boolean isExibeNumeroAno() {
		return exibeNumeroAno;
	}

	public void setExibeNumeroAno(boolean exibeNumeroAno) {
		this.exibeNumeroAno = exibeNumeroAno;
	}

	public boolean isExibeTipoSolicitacao() {
		return exibeTipoSolicitacao;
	}

	public void setExibeTipoSolicitacao(boolean exibeTipoSolicitacao) {
		this.exibeTipoSolicitacao = exibeTipoSolicitacao;
	}

	public boolean isExibeStatusSolicitacao() {
		return exibeStatusSolicitacao;
	}

	public void setExibeStatusSolicitacao(boolean exibeStatusSolicitacao) {
		this.exibeStatusSolicitacao = exibeStatusSolicitacao;
	}

	public boolean isExibePeriodo() {
		return exibePeriodo;
	}

	public void setExibePeriodo(boolean exibePeriodo) {
		this.exibePeriodo = exibePeriodo;
	}

	public boolean isExibeTipoMinterDinter() {
		return exibeTipoMinterDinter;
	}

	public void setExibeTipoMinterDinter(boolean exibeTipoMinterDinter) {
		this.exibeTipoMinterDinter = exibeTipoMinterDinter;
	}

	public boolean isDisabledNumeroAno() {
		return disabledNumeroAno;
	}

	public void setDisabledNumeroAno(boolean disabledNumeroAno) {
		this.disabledNumeroAno = disabledNumeroAno;
	}

	public boolean isDisabledTipoSolicitacao() {
		return disabledTipoSolicitacao;
	}

	public void setDisabledTipoSolicitacao(boolean disabledTipoSolicitacao) {
		this.disabledTipoSolicitacao = disabledTipoSolicitacao;
	}

	public boolean isDisabledStatusSolicitacao() {
		return disabledStatusSolicitacao;
	}

	public void setDisabledStatusSolicitacao(boolean disabledStatusSolicitacao) {
		this.disabledStatusSolicitacao = disabledStatusSolicitacao;
	}

	public boolean isDisabledPeriodo() {
		return disabledPeriodo;
	}

	public void setDisabledPeriodo(boolean disabledPeriodo) {
		this.disabledPeriodo = disabledPeriodo;
	}

	public boolean isDisabledTipoMinterDinter() {
		return disabledTipoMinterDinter;
	}

	public void setDisabledTipoMinterDinter(boolean disabledTipoMinterDinter) {
		this.disabledTipoMinterDinter = disabledTipoMinterDinter;
	}

	public boolean isDisabledCheckNumeroAno() {
		return disabledCheckNumeroAno;
	}

	public void setDisabledCheckNumeroAno(boolean disabledCheckNumeroAno) {
		this.disabledCheckNumeroAno = disabledCheckNumeroAno;
	}

	public boolean isDisabledCheckTipoSolicitacao() {
		return disabledCheckTipoSolicitacao;
	}

	public void setDisabledCheckTipoSolicitacao(boolean disabledCheckTipoSolicitacao) {
		this.disabledCheckTipoSolicitacao = disabledCheckTipoSolicitacao;
	}

	public boolean isDisabledCheckStatusSolicitacao() {
		return disabledCheckStatusSolicitacao;
	}

	public void setDisabledCheckStatusSolicitacao(boolean disabledCheckStatusSolicitacao) {
		this.disabledCheckStatusSolicitacao = disabledCheckStatusSolicitacao;
	}

	public boolean isDisabledCheckPeriodo() {
		return disabledCheckPeriodo;
	}

	public void setDisabledCheckPeriodo(boolean disabledCheckPeriodo) {
		this.disabledCheckPeriodo = disabledCheckPeriodo;
	}

	public boolean isDisabledCheckTipoMinterDinter() {
		return disabledCheckTipoMinterDinter;
	}

	public void setDisabledCheckTipoMinterDinter(boolean disabledCheckTipoMinterDinter) {
		this.disabledCheckTipoMinterDinter = disabledCheckTipoMinterDinter;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public boolean isExibePrograma() {
		return exibePrograma;
	}

	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}

	public boolean isExibeInstituicao() {
		return exibeInstituicao;
	}

	public void setExibeInstituicao(boolean exibeInstituicao) {
		this.exibeInstituicao = exibeInstituicao;
	}

	public boolean isExibeAreaAvaliacao() {
		return exibeAreaAvaliacao;
	}

	public void setExibeAreaAvaliacao(boolean exibeAreaAvaliacao) {
		this.exibeAreaAvaliacao = exibeAreaAvaliacao;
	}

	public boolean isExibeModalidade() {
		return exibeModalidade;
	}

	public void setExibeModalidade(boolean exibeModalidade) {
		this.exibeModalidade = exibeModalidade;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isDisabledPrograma() {
		return disabledPrograma;
	}

	public void setDisabledPrograma(boolean disabledPrograma) {
		this.disabledPrograma = disabledPrograma;
	}

	public boolean isDisabledInstituicao() {
		return disabledInstituicao;
	}

	public void setDisabledInstituicao(boolean disabledInstituicao) {
		this.disabledInstituicao = disabledInstituicao;
	}

	public boolean isDisabledAreaAvaliacao() {
		return disabledAreaAvaliacao;
	}

	public void setDisabledAreaAvaliacao(boolean disabledAreaAvaliacao) {
		this.disabledAreaAvaliacao = disabledAreaAvaliacao;
	}

	public boolean isDisabledModalidade() {
		return disabledModalidade;
	}

	public void setDisabledModalidade(boolean disabledModalidade) {
		this.disabledModalidade = disabledModalidade;
	}

	public boolean isDisabledCheckPrograma() {
		return disabledCheckPrograma;
	}

	public void setDisabledCheckPrograma(boolean disabledCheckPrograma) {
		this.disabledCheckPrograma = disabledCheckPrograma;
	}

	public boolean isDisabledCheckInstituicao() {
		return disabledCheckInstituicao;
	}

	public void setDisabledCheckInstituicao(boolean disabledCheckInstituicao) {
		this.disabledCheckInstituicao = disabledCheckInstituicao;
	}

	public boolean isDisabledCheckAreaAvaliacao() {
		return disabledCheckAreaAvaliacao;
	}

	public void setDisabledCheckAreaAvaliacao(boolean disabledCheckAreaAvaliacao) {
		this.disabledCheckAreaAvaliacao = disabledCheckAreaAvaliacao;
	}

	public boolean isDisabledCheckModalidade() {
		return disabledCheckModalidade;
	}

	public void setDisabledCheckModalidade(boolean disabledCheckModalidade) {
		this.disabledCheckModalidade = disabledCheckModalidade;
	}

	public List<InstituicaoEnsino> getListaIes() {
		return listaIes;
	}

	public void setListaIes(List<InstituicaoEnsino> listaIes) {
		this.listaIes = listaIes;
	}
	
	public List<TipoMinterDinter> getTiposCombo() {
		return tiposCombo;
	}
	
	public void setTiposCombo(List<TipoMinterDinter> tiposCombo) {
		this.tiposCombo = tiposCombo;
	}
}
