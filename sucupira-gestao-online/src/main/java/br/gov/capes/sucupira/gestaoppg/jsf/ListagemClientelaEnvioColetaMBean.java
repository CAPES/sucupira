package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por lidar com a listagem de {@link ClientelaDetalhePeriodo} 
 * @author Jusabe Samuel
 */
public class ListagemClientelaEnvioColetaMBean extends SucupiraMBean<ClientelaDetalhePeriodo> {

	public final static String LISTAGEM = "/gestaoppg/clientelaEnvioColeta/listaClientela";
	
	private final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoPlanejamento_clientelaColetaDados_listarVisualizar";
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDetalheDao;
	
	////////// Variáveis usadas no filtro da tela da listagem /////////////
		private boolean checkInstituicaoEnsino, checkPrograma, checkDenominacao; 
		private boolean checkCalendario, checkPeriodo, checkAreaAvaliacao;
		
		private InstituicaoEnsino instituicaoEnsino;
		private AreaAvaliacao areaAvaliacao;
		private String nomePrograma, denominacao;
		private long idCalendario;
		private Date dataInicio, dataFim;
		
	//////////Variáveis usadas na consulta do DAO para listar as clientelas /////////////
		private String nomeProgramaConsulta, denominacaoConsulta;
		private long idCalendarioConsulta, idInstituicaoConsulta, idAreaAvaliacaoConsulta;
		private Date dataInicioConsulta, dataFimConsulta;

	/** Resultado da consulta de clientelas */
	private List<ClientelaDetalhePeriodo> listaClientela;
	
	/**
	 * Reset nos filtros da consulta de clientelas
	 */
	private void resetFiltros(){
		instituicaoEnsino = new InstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		nomePrograma = "";
		denominacao = "";
		idCalendario = 0;
		dataInicio = null;
		dataFim = null;
		listaClientela = null;
		
		checkInstituicaoEnsino = checkPrograma = checkDenominacao = false;
		checkCalendario = checkPeriodo = checkAreaAvaliacao = false;
	}
	
	/**
	 * Entra na tela de listagem de clientelas
	 * @return
	 */
	public String entrarListagem(){
		checkTransacao(ClientelaEnvioColetaMBean.TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		resetFiltros();
		consultar();
		return LISTAGEM;
	}

	/**
	 * Valida os filtros informados na consulta de clientela
	 * @return
	 */
	private boolean validateFiltrosConsulta() {
		ListaMensagens lista = new ListaMensagens();
		if(checkInstituicaoEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		}
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		}
		if(checkDenominacao){
			ValidatorUtil.validateRequiredFiltroBusca(denominacao, "Denominação", lista);
		}
		if(checkCalendario){
			ValidatorUtil.validateRequiredFiltroBusca(idCalendario, "Calendário", lista);
		}
		if(checkPeriodo){
			if(dataInicio == null && dataFim == null){
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período");
			}
		}
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Consulta as clientelas com base nos filtros passados
	 * @return
	 */
	public String consultar(){
		checkTransacao(ClientelaEnvioColetaMBean.TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		if(!validateFiltrosConsulta()){
			return null;
		}
		
		setVariaveisConsulta();
		
		carregarDadosListagem();
		
		if(listaClientela.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return LISTAGEM;
	}

	/**
	 * Seta as variáveis que serão usadas na consulta de clientelas
	 */
	private void setVariaveisConsulta() {
		idInstituicaoConsulta = idCalendarioConsulta = idAreaAvaliacaoConsulta = 0;
		dataInicioConsulta = dataFimConsulta = null;
		nomeProgramaConsulta = denominacaoConsulta = null;
		
		if(checkInstituicaoEnsino){
			idInstituicaoConsulta = instituicaoEnsino.getId();
		}
		if(checkPrograma){
			nomeProgramaConsulta = nomePrograma;
		}
		if(checkDenominacao){
			denominacaoConsulta = denominacao;
		}
		if(checkCalendario){
			idCalendarioConsulta = idCalendario;
		}
		if(checkPeriodo){
			dataInicioConsulta = dataInicio;
			dataFimConsulta = dataFim;
		}
		if(checkAreaAvaliacao){
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		}
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}

	public void carregarDadosListagem(){
		listaClientela = clientelaDetalheDao.findGeralAtivo(dataInicioConsulta, 
															dataFimConsulta, 
															0,
															idCalendarioConsulta, 
															idInstituicaoConsulta, 
															idAreaAvaliacaoConsulta, 
															denominacaoConsulta, 
															null, 
															nomeProgramaConsulta, 
															getPaginacao());
		if(!listaClientela.isEmpty()){
			HashMap<ClientelaDetalhePeriodo, Long> mapaClientelas = clientelaDetalheDao.findQuantidadeClientelaPrograma(SucupiraUtil.getIdsObjetos(listaClientela));
			for(ClientelaDetalhePeriodo clientela : listaClientela){
				if(mapaClientelas.get(clientela) != null){
					clientela.setQtdProgramas(mapaClientelas.get(clientela));
				}
			}
		}
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public long getIdCalendario() {
		return idCalendario;
	}

	public void setIdCalendario(long idCalendario) {
		this.idCalendario = idCalendario;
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

	public boolean isCheckDenominacao() {
		return checkDenominacao;
	}

	public void setCheckDenominacao(boolean checkDenominacao) {
		this.checkDenominacao = checkDenominacao;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public List<ClientelaDetalhePeriodo> getListaClientela() {
		return listaClientela;
	}

	public void setListaClientela(List<ClientelaDetalhePeriodo> listaClientela) {
		this.listaClientela = listaClientela;
	}
	
}
