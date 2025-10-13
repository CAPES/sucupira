package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * MBean responsável pela consulta geral referente a área de avaliação
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ConsultadorPropostaConsultorMBean extends SucupiraMBean<PropostaPrograma>{

	private final static String LISTAGEM = "/cursos_novos/proposta/consultaPropostasConsultor";
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;
	
	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Integer ano;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;
	
	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;
	
	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;
	
	/** Indica as propostas de programas utilizada na consulta */
	private Map<InstituicaoEnsino,List<PropostaPrograma>> propostas;
	
	/** Indica as áreas de avaliação vinculadas ao consultador */
	private List<AreaAvaliacao> areasConsultor;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorPropostaConsultorMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = null;
		
		setCheckNumeroAno(false);
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkPeriodo = false;
		checkEtapa = false;
		
		setNumero(null);
		setAno(null);
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		propostas = new HashMap<InstituicaoEnsino,List<PropostaPrograma>>();
		
		if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null)
			areasConsultor = new ArrayList<AreaAvaliacao>(getUsuarioLogado().getConsultor().getAreasAvaliacao());
		
	}
	
	/**
	 * Responsável por realizar a consultar das fichas de avaliação de propostas 
	 * de novos cursos
	 * 
	 * @return
	 */
	public String consultarPropostas(){
		Long numSol = null;
		Long anoSol = null;
		Long idIes = null;
		String nomePrograma = null;
		Long idModalidade = null;
		Long idPeriodo = null;
		Long idEtapa = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(isCheckNumeroAno()) {
			if(ValidatorUtil.isEmpty(getNumero()))
				ValidatorUtil.validateRequiredFiltroBusca(getNumero(), "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(getAno()))
				ValidatorUtil.validateRequiredFiltroBusca(getAno(), "Número/Ano", lista);
			numSol = getNumero();
			anoSol = getAno().longValue();
		}

		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			nomePrograma = programa.getNome();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM;
		}
		
		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR && areasConsultor != null)
			propostas = getDao(EntidadeAvaliativaPropostaDao.class).findGeralByConsultor(numSol, anoSol, idEtapa, areasConsultor,
					idModalidade, idPeriodo, nomePrograma, idIes, situacoes, getUsuarioLogado().getConsultor().getEventosSAE());
		
		if(propostas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		if (areasConsultor != null)
			return toSelectItens(areasConsultor, "id", "nome");
		else
			return null;
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(PeriodoAvaliacao.class, "nmPeriodoAvaliacao", "ASC"), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(EtapaAvaliacao.class, "nmEtapaAvaliacao", "ASC"), "id", "nmEtapaAvaliacao");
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

	public Map<InstituicaoEnsino,List<PropostaPrograma>> getPropostas() {
		return propostas;
	}

	public void setPropostas(Map<InstituicaoEnsino,List<PropostaPrograma>> propostas) {
		this.propostas = propostas;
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

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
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
	
}
