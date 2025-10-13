package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.jsf.AreaAvaliacaoMBean;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class ControladorConsultaPropostaMBean extends SucupiraMBean<PropostaPrograma>{

	private final static String LISTAGEM = "";
	
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;
	
	@Inject
	private PropostaProgramaDao dao;
	
	/** 
	 * Indicadores de filtro selecionado 
	 * */
	private boolean checkNumeroAno;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkModalidade;
	private boolean checkArea;
	private boolean checkSituacao;
	
	/** 
	 * Variaveis que armazenam o valor do filtro 
	 * */
	private Long numeroProposta;
	private Integer anoProposta;
	private InstituicaoEnsino ies;
	private Programa programa;
	private ProgramaModalidade modalidade;
	private AreaAvaliacao areaAvaliacao;
	private TipoSituacaoProposta situacao;
	
	/**
	 * Configuração de exibição de filtros
	 */
	private boolean exibeNumeroAno;
	private boolean exibeIes;
	private boolean exibePrograma;
	private boolean exibeArea;
	private boolean exibeModalidade;
	private boolean exibeSituacao;
	private boolean exibeSelecionaMultiplos;
	
	/**
	 * Configuração de desabilitar campo
	 */
	private boolean disableNumeroAno;
	private boolean disableIes;
	private boolean disablePrograma;
	private boolean disableArea;
	private boolean disableModalidade;
	private boolean disableSituacao;
	
	/**
	 * Configuração de desabilitar check
	 */
	private boolean disableCheckNumeroAno;
	private boolean disableCheckIes;
	private boolean disableCheckPrograma;
	private boolean disableCheckArea;
	private boolean disableCheckModalidade;
	private boolean disableCheckSituacao;
	
	/** 
	 * Parametros utilizados nas consultas
	 * */
	private List<Long> idIesConsulta;
	private String nomeProgramaConsulta;
	private long idModalidadeConsulta;
	private List<Long> idSituacaoConsulta;
	private long numPropostaConsulta;
	private long anoPropostaConsulta;
	private List<Long> idAreaConsulta;
	
	/**
	 * Listas de itens para popular combos de forma customizada
	 */
	private List<AreaAvaliacao> areasCombo;
	private List<InstituicaoEnsino> iesCombo;
	private List<TipoSituacaoProposta> situacaoCombo;
	
	private List<PropostaPrograma> propostas;
	private Map<PropostaPrograma, Boolean> mapaSelecionados;
	
	
	public void reset(){
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkSituacao = false;
		
		numeroProposta = null;
		anoProposta = null;
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		situacao = new TipoSituacaoProposta();

		exibeNumeroAno = true;
		exibeIes = true;
		exibePrograma = true;
		exibeArea = true;
		exibeModalidade = true;
		exibeSituacao = true;
		exibeSelecionaMultiplos = false;

		disableNumeroAno = false;
		disableIes = false;
		disablePrograma = false;
		disableArea = false;
		disableModalidade = false;
		disableSituacao = false;

		disableCheckNumeroAno = false;
		disableCheckIes = false;
		disableCheckPrograma = false;
		disableCheckArea = false;
		disableCheckModalidade = false;
		disableCheckSituacao = false;
		
		propostas = new ArrayList<PropostaPrograma>();
		mapaSelecionados = new HashMap<PropostaPrograma, Boolean>();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
	}

	/**
	 * Reseta os filtros de busca no consultador
	 */
	public void resetFiltroConsulta(){
		idIesConsulta = new ArrayList<Long>();
		nomeProgramaConsulta = null;
		idModalidadeConsulta = 0;
		idSituacaoConsulta = new ArrayList<Long>();
		numPropostaConsulta = 0;
		anoPropostaConsulta = 0;
		idAreaConsulta = new ArrayList<Long>();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Realiza a validação dos filtros de busca do consultador
	 * @return
	 */
	public boolean validaFiltros(){
		resetFiltroConsulta();
		ListaMensagens erros = new ListaMensagens();
		
		if (checkNumeroAno){
			if (ValidatorUtil.isNotEmpty(numeroProposta))
				numPropostaConsulta = numeroProposta;	
			if (ValidatorUtil.isNotEmpty(anoProposta))
				anoPropostaConsulta = anoProposta;
			
			if (ValidatorUtil.isEmpty(numeroProposta) && ValidatorUtil.isEmpty(anoProposta))
				erros.addErro(String.format(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Número/Ano"));
		}
		
		if (checkIes){
			if (ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", erros))
				idIesConsulta.add(ies.getId());
		} else if (ValidatorUtil.isNotEmpty(iesCombo)){
			idIesConsulta.addAll(SucupiraUtil.getIdsObjetos(iesCombo));
		}
		
		if (checkPrograma){
			if (ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", erros))
				nomeProgramaConsulta = programa.getNome();
		}
		
		if (checkModalidade){
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				idModalidadeConsulta = modalidade.getId();
		}
		
		if (checkArea){
			if (ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
				idAreaConsulta.add(areaAvaliacao.getId());
		} else if (ValidatorUtil.isNotEmpty(areasCombo)){
			idAreaConsulta.addAll(SucupiraUtil.getIdsObjetos(areasCombo));
		}
		
		if (checkSituacao){
			if (ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação da Proposta", erros))
				idSituacaoConsulta.add(situacao.getId());
		} else if (ValidatorUtil.isNotEmpty(situacaoCombo)){
			idSituacaoConsulta.addAll(SucupiraUtil.getIdsObjetos(situacaoCombo));
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}

	public String consulta() throws Exception{
		
		if (!validaFiltros())
			return null;
		
		mapaSelecionados = new HashMap<PropostaPrograma, Boolean>();
		propostas = new ArrayList<PropostaPrograma>();
		carregarDadosListagem();
		
		if (propostas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTAGEM;
		
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		propostas = dao.findGeral(numPropostaConsulta, anoPropostaConsulta, idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, 
				null, idSituacaoConsulta, idAreaConsulta, componentePaginacao.getPaginacao());
		
	}
	
	/**
	 * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoes() throws DAOException{
		if (ValidatorUtil.isNotEmpty(situacaoCombo))
			return toSelectItens(situacaoCombo, "id", "nome");
		
		return toSelectItens(getGenericDao().findAll(TipoSituacaoProposta.class,"nome","ASC"), "id", "nome");
	}
	
	public Collection<SelectItem> getAreas() throws DAOException{
		if (ValidatorUtil.isNotEmpty(areasCombo))
			return toSelectItens(areasCombo, "id", "nome");
		
		return BeanUtil.getBean(AreaAvaliacaoMBean.class).getAreasAvaliacao();
	}
	
	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}
	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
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
	public boolean isCheckSituacao() {
		return checkSituacao;
	}
	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}
	public Long getNumeroProposta() {
		return numeroProposta;
	}
	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}
	public Integer getAnoProposta() {
		return anoProposta;
	}
	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
	}
	public InstituicaoEnsino getIes() {
		return ies;
	}
	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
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
	public TipoSituacaoProposta getSituacao() {
		return situacao;
	}
	public void setSituacao(TipoSituacaoProposta situacao) {
		this.situacao = situacao;
	}
	public boolean isExibeNumeroAno() {
		return exibeNumeroAno;
	}
	public void setExibeNumeroAno(boolean exibeNumeroAno) {
		this.exibeNumeroAno = exibeNumeroAno;
	}
	public boolean isExibeIes() {
		return exibeIes;
	}
	public void setExibeIes(boolean exibeIes) {
		this.exibeIes = exibeIes;
	}
	public boolean isExibePrograma() {
		return exibePrograma;
	}
	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}
	public boolean isExibeArea() {
		return exibeArea;
	}
	public void setExibeArea(boolean exibeArea) {
		this.exibeArea = exibeArea;
	}
	public boolean isExibeModalidade() {
		return exibeModalidade;
	}
	public void setExibeModalidade(boolean exibeModalidade) {
		this.exibeModalidade = exibeModalidade;
	}
	public boolean isExibeSituacao() {
		return exibeSituacao;
	}
	public void setExibeSituacao(boolean exibeSituacao) {
		this.exibeSituacao = exibeSituacao;
	}
	public boolean isExibeSelecionaMultiplos() {
		return exibeSelecionaMultiplos;
	}
	public void setExibeSelecionaMultiplos(boolean exibeSelecionaMultiplos) {
		this.exibeSelecionaMultiplos = exibeSelecionaMultiplos;
	}
	public boolean isDisableNumeroAno() {
		return disableNumeroAno;
	}
	public void setDisableNumeroAno(boolean disableNumeroAno) {
		this.disableNumeroAno = disableNumeroAno;
	}
	public boolean isDisableIes() {
		return disableIes;
	}
	public void setDisableIes(boolean disableIes) {
		this.disableIes = disableIes;
	}
	public boolean isDisablePrograma() {
		return disablePrograma;
	}
	public void setDisablePrograma(boolean disablePrograma) {
		this.disablePrograma = disablePrograma;
	}
	public boolean isDisableArea() {
		return disableArea;
	}
	public void setDisableArea(boolean disableArea) {
		this.disableArea = disableArea;
	}
	public boolean isDisableModalidade() {
		return disableModalidade;
	}
	public void setDisableModalidade(boolean disableModalidade) {
		this.disableModalidade = disableModalidade;
	}
	public boolean isDisableSituacao() {
		return disableSituacao;
	}
	public void setDisableSituacao(boolean disableSituacao) {
		this.disableSituacao = disableSituacao;
	}
	public boolean isDisableCheckNumeroAno() {
		return disableCheckNumeroAno;
	}
	public void setDisableCheckNumeroAno(boolean disableCheckNumeroAno) {
		this.disableCheckNumeroAno = disableCheckNumeroAno;
	}
	public boolean isDisableCheckIes() {
		return disableCheckIes;
	}
	public void setDisableCheckIes(boolean disableCheckIes) {
		this.disableCheckIes = disableCheckIes;
	}
	public boolean isDisableCheckPrograma() {
		return disableCheckPrograma;
	}
	public void setDisableCheckPrograma(boolean disableCheckPrograma) {
		this.disableCheckPrograma = disableCheckPrograma;
	}
	public boolean isDisableCheckArea() {
		return disableCheckArea;
	}
	public void setDisableCheckArea(boolean disableCheckArea) {
		this.disableCheckArea = disableCheckArea;
	}
	public boolean isDisableCheckModalidade() {
		return disableCheckModalidade;
	}
	public void setDisableCheckModalidade(boolean disableCheckModalidade) {
		this.disableCheckModalidade = disableCheckModalidade;
	}
	public boolean isDisableCheckSituacao() {
		return disableCheckSituacao;
	}
	public void setDisableCheckSituacao(boolean disableCheckSituacao) {
		this.disableCheckSituacao = disableCheckSituacao;
	}
	public List<AreaAvaliacao> getAreasCombo() {
		return areasCombo;
	}
	public void setAreasCombo(List<AreaAvaliacao> areasCombo) {
		this.areasCombo = areasCombo;
	}
	public List<InstituicaoEnsino> getIesCombo() {
		return iesCombo;
	}
	public void setIesCombo(List<InstituicaoEnsino> iesCombo) {
		this.iesCombo = iesCombo;
	}
	public List<TipoSituacaoProposta> getSituacaoCombo() {
		return situacaoCombo;
	}
	public void setSituacaoCombo(List<TipoSituacaoProposta> situacaoCombo) {
		this.situacaoCombo = situacaoCombo;
	}
	public List<PropostaPrograma> getPropostas() {
		return propostas;
	}
	public void setPropostas(List<PropostaPrograma> propostas) {
		this.propostas = propostas;
	}
	public Map<PropostaPrograma, Boolean> getMapaSelecionados() {
		return mapaSelecionados;
	}
	public void setMapaSelecionados(Map<PropostaPrograma, Boolean> mapaSelecionados) {
		this.mapaSelecionados = mapaSelecionados;
	}
	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}
	public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
	}
	public List<Long> getIdIesConsulta() {
		return idIesConsulta;
	}
	public String getNomeProgramaConsulta() {
		return nomeProgramaConsulta;
	}
	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}
	public List<Long> getIdSituacaoConsulta() {
		return idSituacaoConsulta;
	}
	public long getNumPropostaConsulta() {
		return numPropostaConsulta;
	}
	public long getAnoPropostaConsulta() {
		return anoPropostaConsulta;
	}
	public List<Long> getIdAreaConsulta() {
		return idAreaConsulta;
	}
}
