package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaAcompanhamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoComissaoHelper;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ClientelaVisitaAcompanhamentoMBean extends SucupiraMBean {

	private static final String FORM_CADASTRO = "/avaliacao_programas/acompanhamentoProgramas/visita/formCadastroClientela";
	
	private static final String FORM_CONSULTOR = "/avaliacao_programas/acompanhamentoProgramas/visita/formCadastroConsultores";
	
	private static final String FORM_RESUMO = "/avaliacao_programas/acompanhamentoProgramas/visita/viewClientelaVisitaAcompanhamento";
	
	@Inject
	private ConsultasSAEDao daoSAE;
	
	@Inject
	private ClientelaVisitaAcompanhamentoDao dao;
	
	private long formAtual;
	
	private boolean alterar;
	
	private PeriodoAvaliacao periodoAvaliacao;
	
	private EtapaAvaliacao etapaAvaliacao;
	
	private AreaAvaliacao areaAvaliacao;
	
	private ProgramaModalidade modalidade;
	
	private InstituicaoEnsino instituicao;
	
	private Programa programa;
	
	private Date dataInicial;
	
	private Date dataFinal;
	
	private boolean checkIes;
	
	/** Indica o tipo de comissão */
	private ModalidadeSAE tipoComissao;
	
	/** Indica um evento SAE */
	private EventoSAE eventoSAE;
	
	/** Armazena em uma lista os eventos SAE (Secretaria de Assuntos Estudantis) */
	private List<EventoSAE> listaEventosSAE;
	
	private List<RelacionamentoPessoa> listaConsultores;
	
	private Map<RelacionamentoPessoa,Boolean> consultoresAssociados;
	
	private long idEventoSAE;
	
	private long idTipoComissao;
	
	public ClientelaVisitaAcompanhamentoMBean() {
		reset();
	}
	
	private void reset(){
		formAtual = 1;
		
		alterar = false;
		
		periodoAvaliacao = new PeriodoAvaliacao();
		etapaAvaliacao = new EtapaAvaliacao();
		areaAvaliacao = new AreaAvaliacao();
		modalidade = new ProgramaModalidade();
		instituicao = new InstituicaoEnsino();
		programa = new Programa();
		dataInicial = null;
		dataFinal = null;
		
		checkIes = false;
		
		idTipoComissao = 0;
		idEventoSAE = 0;
		listaEventosSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		consultoresAssociados = new HashMap<RelacionamentoPessoa,Boolean>();
		
		eventoSAE = new EventoSAE();
		tipoComissao = new ModalidadeSAE();
	}
	
	public String iniciarCadastro(){
		reset();
		alterar = false;
		
		return redirect(FORM_CADASTRO);
	}
	
	public String iniciarAlterar(){
		reset();
		alterar = true;
		
		return redirect(FORM_CADASTRO);
	}
	
	public boolean validaDadosPrograma(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(periodoAvaliacao, "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(etapaAvaliacao, "Etapa de Avaliação", erros);
		ValidatorUtil.validateRequired(areaAvaliacao, "Área de Avaliação", erros);
		ValidatorUtil.validateRequired(modalidade, "Modalidade do Programa", erros);
		
		if (checkIes)
			ValidatorUtil.validateRequired(instituicao, "Instituição de Ensino", erros);
		
		ValidatorUtil.validateRequired(programa, "Programa", erros);
		ValidatorUtil.validateRequiredData(dataInicial, "Data Inicial", erros);
		ValidatorUtil.validateRequiredData(dataFinal, "Data Final", erros);
		ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, false,"Período da Clientela", erros);
		
		if (erros.isEmpty())
			return true;
		else{
			addMensagens(erros);
			return false;
		}
	}
	

	public boolean validaDadosConsultores(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(idEventoSAE, "Evento Associado", erros);

		if (!consultoresAssociados.containsValue(Boolean.TRUE))
			erros.addErro("É necessário selecionar ao menos um consultor para prosseguir.");
		
		if (erros.isEmpty())
			return true;
		else{
			addMensagens(erros);
			return false;
		}
	}
	
	public String avancarPrograma(){
		
		if (!validaDadosPrograma())
			return null;
		
		programa = dao.findProgramaByPrograma(programa.getId());
		
		formAtual++;
		
		if(!alterar) {
			idEventoSAE = 0;
			idTipoComissao = 0;
			listaEventosSAE = new ArrayList<EventoSAE>();
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			consultoresAssociados = new HashMap<RelacionamentoPessoa, Boolean>();
		}
		
		return redirect(FORM_CONSULTOR);
	}
	
	public String avancarConsultores() throws DAOException{
		
		if (!validaDadosConsultores())
			return null;
		
		formAtual++;
		
		eventoSAE = daoSAE.findEventoSAEByEventoSAE(idEventoSAE);
		tipoComissao = daoSAE.findModalidadeSAEByModalidadesSAE(idTipoComissao);
		
		return redirect(FORM_RESUMO);
	}
	
	public String voltar(){
		if (formAtual > 1)
			formAtual--;
		
		if (formAtual == 1)
			return redirect(FORM_CADASTRO);
		else if (formAtual == 2)
			return redirect(FORM_CONSULTOR);
		
		return null;
		
	}
	
	/**
	 * Responsável por listar os consultores associados a um evento do sae.
	 * 
	 * @throws DAOException
	 */
	public void listarConsultoresEvento() throws DAOException{
		if(idEventoSAE != 0){
			consultoresAssociados = new HashMap<RelacionamentoPessoa, Boolean>();
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(idEventoSAE);
			List<RelacionamentoPessoa> listaConsultoresSae = null;
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultoresSae = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
			listaConsultores.addAll(listaConsultoresSae);
			
			for(RelacionamentoPessoa r : listaConsultoresSae){
				if(!consultoresAssociados.containsKey(r))
					consultoresAssociados.put(r, false);
			}
		}else {
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			consultoresAssociados = new HashMap<RelacionamentoPessoa, Boolean>();
		}
	}
	
	/**
	 * Responsável por selecionar o Período de Avaliação relacionada a etapa associada
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public void selecionaPeriodoAvaliacao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idPeriodo = (Long)e.getNewValue();
		if (idPeriodo != null && idPeriodo != 0){
			
			periodoAvaliacao = getGenericDao().findByPrimaryKey(PeriodoAvaliacao.class, idPeriodo);
		}
	}
	
	/**
	 * Responsável por selecionar a Etapa de Avaliação
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public void selecionaEtapaAvaliacao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idEtapa = (Long)e.getNewValue();
		if (idEtapa != null && idEtapa != 0){
			
			etapaAvaliacao = getGenericDao().findByPrimaryKey(EtapaAvaliacao.class, idEtapa);
			
		}
	}
	
	/**
	 * Responsável por selecionar a Área de Avaliação
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaAreaAvaliacao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idArea = (Long)e.getNewValue();
		if (idArea != null && idArea != 0){
			programa = new Programa();
			areaAvaliacao = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idArea);
		}
	}
	
	/**
	 * Responsável por selecionar a Modalidade do programa
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaModalidade(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idModalidade = (Long)e.getNewValue();
		if (idModalidade != null && idModalidade != 0){
			programa = new Programa();
			modalidade =  getGenericDao().findByPrimaryKey(ProgramaModalidade.class, idModalidade);
			
		}
	}
	
	public void selecionaIes(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		checkIes = (boolean) e.getNewValue();
		if (!checkIes){
			
			instituicao = new InstituicaoEnsino();
			programa = new Programa();
			
		}
	}
	
	/**
	 * Responsável por selecionar a Modalidade do programa
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaTipoComissao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idComissao = (Long)e.getNewValue();
		
		if (idComissao != null){
			idEventoSAE = 0;
			idTipoComissao = idComissao;
		} 
		
		listaEventosSAE = daoSAE.findEvetosSAEByAreaAvaliacaoTipoComissao(areaAvaliacao.getId(), idTipoComissao,false);

		listarConsultoresEvento();
	}
	
	/**
	 * Responsável por selecionar o Evento SAE associado a clientela
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idEvento = (Long)e.getNewValue();
		if (idEvento != null){
			
			idEventoSAE = idEvento;
			
		}
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação para cursos novos
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws ConfiguracaoAmbienteException, Exception{
		
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, TipoEtapa.ACOMPANHAMENTO, 0), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação para o período selecionado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws DAOException, Exception{
		
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, periodoAvaliacao.getId(), TipoEtapa.ACOMPANHAMENTO), "id", "nmEtapaAvaliacao");
	
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as modalidades de programa disponíveis
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Autocomplete de instituições de ensino
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteIes(String codigoSiglaNome) throws Exception{

		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findByCodigoSiglaNomePais(codigoSiglaNome.trim(),null), "id", "codigoNome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de comissões
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposComissao() throws Exception {
		return toSelectItens(daoSAE.findModalidadeSAEByMoodalidadesSAE(TipoComissaoHelper.getTipoComissaoSAE(TipoEtapa.ACOMPANHAMENTO)), "id", "nmModalidade");
	}
	
	/**
	 * Responsável por recuperar todos os Eventos registrados no SAE para o tipo de comissão 
	 * selecionado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventosSAE() throws DAOException{
		return toSelectItens(listaEventosSAE, "id", "nmEvento");
	}
	
	public Collection<SelectItem> getProgramas(){
		return toSelectItens(dao.findProgramasAcompanhamento(null, areaAvaliacao.getId(), modalidade.getId(), instituicao.getId()), "id","descricao");
	}
	
	public List<SelectItem> autocompletePrograma(String codigoNome) {
		return toSelectItens(dao.findProgramasAcompanhamento(codigoNome, areaAvaliacao.getId(), modalidade.getId(), instituicao.getId()), "id","descricao");
	}
	
	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public EtapaAvaliacao getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(EtapaAvaliacao etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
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

	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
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

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public List<EventoSAE> getListaEventosSAE() {
		return listaEventosSAE;
	}

	public void setListaEventosSAE(List<EventoSAE> listaEventosSAE) {
		this.listaEventosSAE = listaEventosSAE;
	}

	public Map<RelacionamentoPessoa, Boolean> getConsultoresAssociados() {
		return consultoresAssociados;
	}

	public void setConsultoresAssociados(
			Map<RelacionamentoPessoa, Boolean> consultoresAssociados) {
		this.consultoresAssociados = consultoresAssociados;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}

	public ModalidadeSAE getTipoComissao() {
		return tipoComissao;
	}

	public void setTipoComissao(ModalidadeSAE tipoComissao) {
		this.tipoComissao = tipoComissao;
	}

	public EventoSAE getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(EventoSAE eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public long getIdEventoSAE() {
		return idEventoSAE;
	}

	public void setIdEventoSAE(long idEventoSAE) {
		this.idEventoSAE = idEventoSAE;
	}

	public long getIdTipoComissao() {
		return idTipoComissao;
	}

	public void setIdTipoComissao(long idTipoComissao) {
		this.idTipoComissao = idTipoComissao;
	}
	
}
