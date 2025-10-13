package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PendenciaChancelaTriagemDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PendenciaChancelaTriagem;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean responsável pela geração de relatório de parecer de triagem
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class RelatorioParecerTriagemMBean extends SucupiraMBean<PendenciaChancelaTriagem> {

	private static final String CONSULTA = "/cursos_novos/relatorios/parecerTriagem/consultaRelatorioParecerTriagem";
	private static final String RELATORIO = "/cursos_novos/relatorios/parecerTriagem/relatorioParecerTriagem";
	private static final String TRANSACAO = "cursosNovos_parecerTriagem_gerarRelatorio";
	
	/** Responsável pelas consultas referentes a pendência, chancela e triagem */
	@Inject
	private PendenciaChancelaTriagemDao dao;
	
	/** Indica se a consulta é pela numero de solicitação da proposta */
	private boolean checkNumeroAno;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;
	
	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;
	
	/** Indica se a consulta é pela área de avaliação atual */
	private boolean checkAreaAvaliacaoAtual;
	
	/** Indica se a consulta é pela área de avaliação anterior */
	private boolean checkAreaAvaliacaoAnterior;
	
	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;
	
	/** Indica se a consulta é pela situacao */
	private boolean checkSituacao;
	
	/** Indica a desabilitação da área de avaliação de origem na consulta */
	private boolean disableAreaOrigem;
	
	private long numero;
	
	private long ano;
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Armazena a Area de Avaliacao atual utilizada na consulta */
	private AreaAvaliacao areaAvaliacaoAtual;
	
	/** Armazena a Area de Avaliacao anterior utilizada na consulta. */
	private AreaAvaliacao areaAvaliacaoAnterior;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	/** Indica a situação do objeto de avaliação */
	private TipoSituacaoProposta situacao;
	
	/** Indica se o campo de tipo de relatório será exibido na consulta */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/** Representa uma lista de pendências */
	private List<PendenciaChancelaTriagem> listaPendencias;
	
	/**
	 * Construtor
	 */
	public RelatorioParecerTriagemMBean() {
		reset();
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	private void reset() {
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkAreaAvaliacaoAtual = false;
		checkAreaAvaliacaoAnterior = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkSituacao = false;
		
		disableAreaOrigem = false;
		
		numero = 0;
		ano = 0;
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacaoAtual = new AreaAvaliacao();
		areaAvaliacaoAnterior = new AreaAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacao = new TipoSituacaoProposta();
		
		tipoExibicaoRelatorio = "html";
		exibirTipoRelatorio = true;
		
		listaPendencias = new ArrayList<PendenciaChancelaTriagem>();
	}

	/**
	 * Método responsável por inicializar a consulta
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		reset();
		checkTransacao(TRANSACAO);
		
		if(getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA && !getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
			checkAreaAvaliacaoAnterior = true;
			disableAreaOrigem = true;
			areaAvaliacaoAnterior = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		}
		
		return redirect(CONSULTA);
	}
	
	/**
	 * Método responsável por inicializar os dados para a realização da consulta
	 * 
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public String consultar() throws IOException, SQLException{
		
		long numConsulta = 0;
		long anoConsulta = 0;
		long idIes = 0;
		String nmPrograma = null;
		long idModal = 0;
		long idAreaAtual = 0;
		long idAreaAnterior = 0;
		long idPeriodo = 0;
		long idEtapa = 0;
		long idSituacao = 0;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero))
				ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", lista);
			numConsulta = numero;
			anoConsulta = ano;
		}
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nmPrograma = programa.getNome();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModal = modalidade.getId();
		}
		
		if(checkAreaAvaliacaoAtual){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacaoAtual, "Área de Avaliação Atual", lista);
			idAreaAtual = areaAvaliacaoAtual.getId();
		}
		
		if(checkAreaAvaliacaoAnterior){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacaoAnterior, "Área de Avaliação Anterior", lista);
			idAreaAnterior = areaAvaliacaoAnterior.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", lista);
			idPeriodo = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", lista);
			idEtapa = etapa.getId();
		}
		
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
			idSituacao = situacao.getId();
		}
		
		if (lista.isEmpty()){
			
			listaPendencias = dao.findPendeciasRelatorio(numConsulta, anoConsulta, idPeriodo, idEtapa, idAreaAnterior, idAreaAtual, idModal, nmPrograma, idIes, idSituacao);
			
			if (listaPendencias.isEmpty())
				addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			else{
				if(tipoExibicaoRelatorio.equals("xls"))
					return gerarXLS();
				else
					return redirect(RELATORIO);
			}
		
		} else {
			addMensagens(lista);
		}
		
		return null;
	
	}
	
	/**
	 * Método responsável pela geração do relatório em formato xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {

		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Número/Ano", "Programa", "Instituição de Ensino", "Sigla" , "Coordenador", "Área de Avaliação Original", "Área Básica Original", "Área de Avaliação Destino", "Área Básica Destino", "Modalidade", "Situação", "Parecer"});
		
		for (PendenciaChancelaTriagem pendencia : listaPendencias) {
			linhas.add(new String[]{
					pendencia.getProposta().getNumeroAno(),
					pendencia.getProposta().getDescricaoPrograma(),
					pendencia.getProposta().getIntituicaoEnsino().getInstituicao().getNmPessoa(),
					pendencia.getProposta().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino(),
					pendencia.getProposta().getPessoa().getNmPessoa(),
					pendencia.getAreaConhecimentoAtual().getAreaAvaliacao().getNome().trim(),
					pendencia.getAreaConhecimentoAtual().getNome().trim(),
					pendencia.getProposta().getAreaAvaliacao().getNome().trim(),
					pendencia.getProposta().getAreaConhecimento().getNome().trim(),
					pendencia.getProposta().getModalidade().getNome(),
					pendencia.getProposta().getSituacao().getTipo().getNome(),
					ValidatorUtil.isEmpty(pendencia.getJustificativa()) ? "-" : pendencia.getJustificativa().trim()
			});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	/**
	 * Recupera todas as situações das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		
		return toSelectItens(getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Recupera todas as modalidades das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, TipoEtapa.TRIAGEM, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, TipoEtapa.TRIAGEM, SubtipoEtapa.ANALISE, null, null), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as áreas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		if(getUsuarioLogado().coordenadorArea() && getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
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

	public boolean isCheckAreaAvaliacaoAtual() {
		return checkAreaAvaliacaoAtual;
	}

	public void setCheckAreaAvaliacaoAtual(boolean checkAreaAvaliacaoAtual) {
		this.checkAreaAvaliacaoAtual = checkAreaAvaliacaoAtual;
	}

	public boolean isCheckAreaAvaliacaoAnterior() {
		return checkAreaAvaliacaoAnterior;
	}

	public void setCheckAreaAvaliacaoAnterior(boolean checkAreaAvaliacaoAnterior) {
		this.checkAreaAvaliacaoAnterior = checkAreaAvaliacaoAnterior;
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

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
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

	public AreaAvaliacao getAreaAvaliacaoAtual() {
		return areaAvaliacaoAtual;
	}

	public void setAreaAvaliacaoAtual(AreaAvaliacao areaAvaliacaoAtual) {
		this.areaAvaliacaoAtual = areaAvaliacaoAtual;
	}

	public AreaAvaliacao getAreaAvaliacaoAnterior() {
		return areaAvaliacaoAnterior;
	}

	public void setAreaAvaliacaoAnterior(AreaAvaliacao areaAvaliacaoAnterior) {
		this.areaAvaliacaoAnterior = areaAvaliacaoAnterior;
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

	public TipoSituacaoProposta getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProposta situacao) {
		this.situacao = situacao;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<PendenciaChancelaTriagem> getListaPendencias() {
		return listaPendencias;
	}

	public void setListaPendencias(List<PendenciaChancelaTriagem> listaPendencias) {
		this.listaPendencias = listaPendencias;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public boolean isDisableAreaOrigem() {
		return disableAreaOrigem;
	}

	public void setDisableAreaOrigem(boolean disableAreaOrigem) {
		this.disableAreaOrigem = disableAreaOrigem;
	}
	
}
