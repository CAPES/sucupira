package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.time.DateUtils;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DetalhePortaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ListagemProgramaMBean;
import br.gov.capes.sucupira.gestaoppg.jsf.ProgramaViewMBean;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPrograma;


/**
 * MBean que tratar de manter homologação de perda de eficácia do ppg.
 * @author César Awawdeh
 * História de usuário - https://redmine.capes.gov.br/issues/54548
 *
 */
@Named
@SessionScoped
public class HomologarPerdaEficaciaProgramaMBean extends ListagemProgramaMBean<Programa> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final String TRANSACAO_PRO_REITOR_COLETA = "portais.proReitor.homologarDadosColeta";
	private static final String TRANSACAO_LISTAGEM = "gestaoppg_homologacoes_mudancaAreaBasica_listar";
	private static final String TRANSACAO_COORD_AREA = "portais.coordAreaAvaliacao.homologarMudancaArea";
	private static final String TRANSACAO_DAV = "gestaoppg.homologacoes.mudancaAreaBasica";
	private static final String TRANSACAO_PRO_REITOR = "portais.proReitor.homologarMudancaArea";

	private final static String CONSULTA_PERDA_EFICACIA = "/gestaoppg/perdaEficacia/listaProgramaPerdaEficacia";
	
	private final static String FORM_HOMOLOGAR_PERDA_EFICACIA = "/gestaoppg/perdaEficacia/formHomologarPerdaEficacia";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	private InstituicaoEnsino ies;
	
	private AreaAvaliacao areaAvaliacao;
	
	private String nomePrograma;
	
	/** Responsável pelas consultas de solicitação referente ao coordenador */
	@Inject
	private InstituicaoEnsinoDao dao;

	@Inject
	CursoDao cursoDao;

	@Inject
	ProgramaDao programaDao;
	
	/** Responsável pelas validações de regra de negócio referentes a cursos */
	@EJB
	private ProcessadorCurso processadorCurso;

	@EJB
	private ProcessadorPrograma processadorPrograma;
	
	@Inject
	private ProgramaViewMBean programaView;
	
	/**
	 * Indica qual é a operação selecionada: homologar, recusar ou retornar
	 */
	private int operacao;
	
	private boolean checkInstituicaoEnsino, checkPrograma, checkAreaAvaliacao,checkModalidade,checkPeriodo;
	
	private List<ProgramaInstituicaoEnsino> listaProgramaIes;
	
	/** Lista de retorno da consulta das portarias */
	private List<Portaria> portarias;
	
	private long idSituacaoPrograma, idModalidade;
	
	 /** Indica o período inicial utilizado na consulta */
    private Date dataInicial;

    /** Indica o período final utilizado na consulta */
    private Date dataFinal;
    
    /** Indica os programas da instituição de ensino escolhida*/
    private List<SelectItem> programas;
    
    /** Indica se o campo de consulta para a Instituição de ensino será desabilitado */
    private boolean disabledIes;
    
    /** Indica se o campo de consulta para o programa será renderizado */
    private boolean renderedPrograma;
    
    private boolean homologar;
    
    private List<DetalhePortaria> detalhesPortaria; 
    
    private Programa programaPerdaEficacia;
    
    private String justificativaPerdaEficacia;
    
	private long idInstituicaoEnsinoConsulta;
	
	private long idAreaConhecimentoConsulta;
	
	private long idAreaAvaliacaoConsulta;
	
	private long idAreaAvaliacao;
	
	private long idModalidadeConsulta;
	
	private Date dataInicio;
	
	private Date dataFim;
	
	private String nomeIes;
	
	private String dataPubicacao;
	
	private String descricaoCabecalhoPagina;
    
    
    /**
	 * Construtor padrão
	 */
	public HomologarPerdaEficaciaProgramaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		ies = new InstituicaoEnsino();
		listaProgramaIes = new ArrayList<ProgramaInstituicaoEnsino>();
		detalhesPortaria = new ArrayList<DetalhePortaria>();
		areaAvaliacao = new AreaAvaliacao();
		portarias = new ArrayList<Portaria>();
		homologar = false;
		operacao = 0;
		checkInstituicaoEnsino = false;
		checkPrograma = false;
		checkPeriodo = false;
		checkAreaAvaliacao = false;
		checkModalidade = false;
		idAreaAvaliacao = 0;
		idModalidade = 0;
		dataInicio = null;
		dataFim = null;
		nomePrograma = null;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Metodo responsável por recuperar a lista de ppg que entraram no prazo de perda de eficácia.
	 * Data da portária de publicação da portária de reconhecimento acima de 12 meses.
	 * 
	 * */
	public String iniciarConsultaHomologacao() throws Exception {
		checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA, TRANSACAO_LISTAGEM, TRANSACAO_PRO_REITOR_COLETA);
		
		reset();
		
		homologar = true;
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(portarias))
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
		
		return redirect(CONSULTA_PERDA_EFICACIA);
	}
	
	@Override
	public void carregarDadosListagem() {
		
		portarias = getDao(PortariaDao.class).findGeralPortariaProgramaPerdaEficacia(
				checkInstituicaoEnsino ? idInstituicaoEnsinoConsulta : 0l, 
				checkPrograma ? nomePrograma : null, 						 
				checkAreaAvaliacao ? idAreaAvaliacaoConsulta : 0l,  
				checkModalidade ? idModalidadeConsulta : 0l, 	 
				homologar ? false : true,
				homologar ? true : false,
				checkPeriodo ? this.dataInicial : null, 
				checkPeriodo ?  this.dataFinal : null,   
				getPaginacao());
	}
	
	/**
	 * Metodo responsável por recuperar a lista de ppg que ainda não entraram no prazo de perda de eficácia.
	 * Data da portária de publicação da portária de reconhecimento dentro de 12 meses.
	 * 
	 * */
	public String listagemProgramaPerdaDeEficacia() {
		
		checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA, TRANSACAO_LISTAGEM, TRANSACAO_PRO_REITOR_COLETA);

		reset();
		
		homologar = false;

		carregarDadosListagem();

		if(ValidatorUtil.isEmpty(portarias))
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
		
		return redirect(CONSULTA_PERDA_EFICACIA);
	}
	
	public String consultar() {
		
		checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA, TRANSACAO_LISTAGEM, TRANSACAO_PRO_REITOR_COLETA);
		
		if(!validate()) {
			portarias = new ArrayList<>();
			return null;
		}
		
		setVariaveisConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(portarias))
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
		
		return redirect(CONSULTA_PERDA_EFICACIA);
	}

	/**
	 * Responsável realizar a homologação da situação do programa/curso para perda de eficacia.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String homologar() throws Exception{
		
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		getObj();
		
		List<Curso> cursosPPg = getDao(CursoDao.class).findAtivosByPrograma(idPrograma,false);
		
		for (Curso curso : cursosPPg) {
			TipoSituacao tipoPerdaEficacia = new TipoSituacao(TipoSituacao.PERDA_EFICACIA);
			processadorCurso.atualizarSituacaoCurso(curso, tipoPerdaEficacia);
			
		}
		
		this.iniciarConsultaHomologacao();
		
		finalizarOperacao();
		addMensagemInformacao("Operação concluída com sucesso.");
		
		
		return redirect(CONSULTA_PERDA_EFICACIA);
	}
	
	/**
	 * Preenche as variáveis passadas como parametro para a consulta de programas
	 */
	private void setVariaveisConsulta() {
		idInstituicaoEnsinoConsulta = 0;
		idAreaConhecimentoConsulta = 0;
		idAreaAvaliacaoConsulta = 0;
		idModalidadeConsulta = 0;
		this.dataInicial = null;
		this.dataFinal = null;
		
		if(checkInstituicaoEnsino){
			idInstituicaoEnsinoConsulta = ies.getId();
		}
		if(checkPrograma){
			nomePrograma = getNomePrograma(); 
		}
		if(checkAreaAvaliacao){
			idAreaAvaliacaoConsulta = idAreaAvaliacao;
		}
		if(checkModalidade){
			idModalidadeConsulta = idModalidade;
		}
		
		if(checkPeriodo) {
			if(getDataInicio() != null && !getDataInicio().equals("")) {
				this.dataInicial = getDataInicio();
			}
			if(getDataFim() != null && !getDataFim().equals("")) {
				this.dataFinal = getDataFim();
			}

		}
		
	}

	
	/**
	 * Responsável por cancelar uma operação de homologação
	 */
	public String cancelar(){
		reset();
		finalizarOperacao();
		
		
		return redirect(CONSULTA_PERDA_EFICACIA);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		
		if(checkInstituicaoEnsino && ValidatorUtil.isEmpty(ies.getId()))
			lista.addErro("Instituição de Ensino: campo selecionado deve ser de preenchimento obrigatório");;	
			
		if(checkPrograma && ValidatorUtil.isEmpty(nomePrograma))
			lista.addErro("Programa: campo selecionado deve ser de preenchimento obrigatório");

		if(checkAreaAvaliacao && ValidatorUtil.isEmpty(idAreaAvaliacao)) {
			lista.addErro("Área de Avaliação: campo selecionado deve ser de preenchimento obrigatório");
		}
		
		if(checkModalidade && ValidatorUtil.isEmpty(idModalidade)) {
			lista.addErro("Modalidade: campo selecionado deve ser de preenchimento obrigatório");
		}
		
		if(checkPeriodo) {
			if(ValidatorUtil.isEmpty(dataInicio) && ValidatorUtil.isEmpty(dataFim))
				lista.addErro("Data de Publicação da portaria: campo selecionado deve ser de preenchimento obrigatório");
			
			if(ValidatorUtil.isNotEmpty(dataInicio) && ValidatorUtil.isNotEmpty(dataFim)) {
				if(!ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Data da Publicação da Portária", null))
					lista.addErro("Data da Publicação da Portária: Data final deve ser igual ou posterior à data inicial.");
			}

			if (!ValidatorUtil.isEmpty(dataInicio) && !ValidatorUtil.validaDate(dataInicio)) {
				lista.addErro("Data de Publicação da portaria: Data inválida");
			}

			if (!ValidatorUtil.isEmpty(dataFim) && !ValidatorUtil.validaDate(dataFim)) {
				lista.addErro("Data de Publicação da portaria: Data inválida");
			}
		}
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	


	/**
	 * Recupera todos as situações das solicitações de alteração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");
	}
	

	/**
	 * Autocomplete de instituições de ensino nacionais
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteNacionais(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findByCodigoSiglaNomePais(codigoSiglaNome.trim(),Pais.PAIS_BRASIL), "id", "codigoNome");
	}
	
	/**
     * Método utilizado por retorna a listagem de Programa associados a IES selecionada
     *
     * @return
     * @throws ConfiguracaoAmbienteException
     * @throws Exception
     */
    public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
        checkInstituicaoEnsino = true;

        if(ies != null && ies.getId() != 0)
        	programas = toSelectItens(FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsino(ies.getId()), "id", "descricao");
        else
            programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
    }

    public List<SelectItem> getComboProgramas() throws Exception{
        return programas;
    }
    
    public String preAlterar() throws Exception {
    	
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		obj = getGenericDao().findByPrimaryKey(Programa.class, idPrograma);
		obj.setProgramasInstituicaoEnsino(null);
		obj.setCursos(getDao(CursoDao.class).findGeralProjetado(obj.getId()));
		
		obj.setHistoricoTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(obj.getId()));
		obj.setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(obj.getId()));
		obj.setDataRecomendacao(getDao(ProgramaDao.class).findDataRecomendacao(obj.getId()));
		obj.setDataInicioFuncionamento(getDao(ProgramaDao.class).findDataInicioFuncionamento(obj.getId()));
		
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getIes())){
			long idIes = getUsuarioLogado().getIes().getId();
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),idIes));
		}
		else
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),0));
		
		String nomeIes =getParameter("nomeIs");
		String dataPublicacao =getParameter("dataPubicacao");
		
		
		obj.setNomeIes(nomeIes);                                
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss.S");
		Date date = sdf.parse(dataPublicacao);
		
		obj.setDataPublicacaoPortariaReconhecimento(date);
		
		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(obj.getId());
		if(ValidatorUtil.isNotEmpty(progIdioma)) {
			obj.setNomeIngles(progIdioma.getNomeIngles());
		}
		
    	return redirect(FORM_HOMOLOGAR_PERDA_EFICACIA);
    }
    
    public String preAlterarProgramaPerdaEficacia(Portaria portaria) throws Exception {
    	obj = programaDao.findById(portaria.getPrograma().getId());

		//obj = getGenericDao().findByPrimaryKey(Programa.class, portaria.getPrograma().getId());

		obj.setProgramasInstituicaoEnsino(null);
		obj.setCursos(getDao(CursoDao.class).findGeralProjetado(obj.getId()));
		
		obj.setHistoricoTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(obj.getId()));
		obj.setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(obj.getId()));
		obj.setDataRecomendacao(getDao(ProgramaDao.class).findDataRecomendacao(obj.getId()));
		obj.setDataInicioFuncionamento(getDao(ProgramaDao.class).findDataInicioFuncionamento(obj.getId()));
		
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getIes())){
			long idIes = getUsuarioLogado().getIes().getId();
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),idIes));
		} else
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),0));
		
		obj.setNomeIes(portaria.getNomeInstituicaoEnsino());                                
		obj.setDataPublicacaoPortariaReconhecimento(portaria.getDataPubicacao());
		
		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(obj.getId());
		if(ValidatorUtil.isNotEmpty(progIdioma)) {
			obj.setNomeIngles(progIdioma.getNomeIngles());
		}
		
    	return redirect(FORM_HOMOLOGAR_PERDA_EFICACIA);
    }

    
    public String prorrogarPrazoPerdaEficacia() throws NegocioException, DAOException {
    	
		//getGenericDao().checkExitencia(Programa.class, obj.getId());
		
//		getObj();
		
		List<Curso> cursosPPg = cursoDao.findByProgramaESituacao(obj.getId());
		
		for (Curso curso : cursosPPg) {
			TipoSituacao tipoSituacao = new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO);
			obj.getSituacaoPrograma().setTipoSituacao(tipoSituacao);

//			processadorCurso.atualizarSituacaoCurso(curso, tipoSituacao);


			int periodo = calculaPeriodo(obj.getDataPublicacaoPortariaReconhecimento());
			int periodoAProrrogar = 12 - periodo;
			Date dataProrrogacao = DateUtils.addMonths(new Date(), periodoAProrrogar);



			obj.setDataProrrogacaoPerdaEficacia(dataProrrogacao);
			processadorPrograma.cadastrar(obj);

		}
		
		finalizarOperacao();
		addMensagemInformacao("Operação concluída com sucesso.");
    	
    	return redirect(CONSULTA_PERDA_EFICACIA);
    	
    }




	public int calculaPeriodo(Date dataPortaria) {
		Date dataAtual = new Date();

		Calendar dataPortariaCalendar = new GregorianCalendar();
		dataPortariaCalendar.setTime(dataPortaria);
		Calendar hoje = new GregorianCalendar();
		hoje.setTime(dataAtual);




		int periodoRetorno = hoje.get(Calendar.YEAR) - dataPortariaCalendar.get(Calendar.YEAR);

		return periodoRetorno;
	}
    
    public String getDescricaoOperacao() {
    	return isHomologar() ? "Homologar Perda de Eficácia" : "Listagem Perda de Eficácia";
    }
	
	/**
	 * Retorna a operação de homologar
	 * 
	 * @return
	 */
	public int getOperacaoHomologar(){
		return OPERACAO_HOMOLOGAR;
	}
	
	/**
	 * Retorna a operação de recusar
	 * 
	 * @return
	 */
	public int getOperacaoRecusar(){
		return OPERACAO_RECUSAR;
	}
	
	/**
	 * Retorna a operação de retornar
	 * 
	 * @return
	 */
	public int getOperacaoRetornar(){
		return OPERACAO_RETORNAR;
	}

	public int getOperacao() {
		return operacao;
	}

	public void setOperacao(int operacao) {
		this.operacao = operacao;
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

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public List<ProgramaInstituicaoEnsino> getListaProgramaIes() {
		return listaProgramaIes;
	}

	public void setListaProgramaIes(List<ProgramaInstituicaoEnsino> listaProgramaIes) {
		this.listaProgramaIes = listaProgramaIes;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public long getIdSituacaoPrograma() {
		return idSituacaoPrograma;
	}

	public void setIdSituacaoPrograma(long idSituacaoPrograma) {
		this.idSituacaoPrograma = idSituacaoPrograma;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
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

	public InstituicaoEnsinoDao getDao() {
		return dao;
	}

	public void setDao(InstituicaoEnsinoDao dao) {
		this.dao = dao;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public boolean isRenderedPrograma() {
		return renderedPrograma;
	}

	public void setRenderedPrograma(boolean renderedPrograma) {
		this.renderedPrograma = renderedPrograma;
	}

	public List<DetalhePortaria> getDetalhesPortaria() {
		return detalhesPortaria;
	}

	public void setDetalhesPortaria(List<DetalhePortaria> detalhesPortaria) {
		this.detalhesPortaria = detalhesPortaria;
	}

	public Programa getProgramaPerdaEficacia() {
		return programaPerdaEficacia;
	}

	public void setProgramaPerdaEficacia(Programa programaPerdaEficacia) {
		this.programaPerdaEficacia = programaPerdaEficacia;
	}

	public boolean isHomologar() {
		return homologar;
	}

	public void setHomologar(boolean homologar) {
		this.homologar = homologar;
	}

	public List<Portaria> getPortarias() {
		return portarias;
	}

	public void setPortarias(List<Portaria> portarias) {
		this.portarias = portarias;
	}

	public ProgramaViewMBean getProgramaView() {
		return programaView;
	}

	public void setProgramaView(ProgramaViewMBean programaView) {
		this.programaView = programaView;
	}

	public String getJustificativaPerdaEficacia() {
		return justificativaPerdaEficacia;
	}

	public void setJustificativaPerdaEficacia(String justificativaPerdaEficacia) {
		this.justificativaPerdaEficacia = justificativaPerdaEficacia;
	}

	public ProcessadorCurso getProcessadorCurso() {
		return processadorCurso;
	}

	public void setProcessadorCurso(ProcessadorCurso processadorCurso) {
		this.processadorCurso = processadorCurso;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}
	
	public long getIdInstituicaoEnsinoConsulta() {
		return idInstituicaoEnsinoConsulta;
	}

	public void setIdInstituicaoEnsinoConsulta(long idInstituicaoEnsinoConsulta) {
		this.idInstituicaoEnsinoConsulta = idInstituicaoEnsinoConsulta;
	}

	public long getIdAreaConhecimentoConsulta() {
		return idAreaConhecimentoConsulta;
	}

	public void setIdAreaConhecimentoConsulta(long idAreaConhecimentoConsulta) {
		this.idAreaConhecimentoConsulta = idAreaConhecimentoConsulta;
	}

	public long getIdAreaAvaliacaoConsulta() {
		return idAreaAvaliacaoConsulta;
	}

	public void setIdAreaAvaliacaoConsulta(long idAreaAvaliacaoConsulta) {
		this.idAreaAvaliacaoConsulta = idAreaAvaliacaoConsulta;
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

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getDataPubicacao() {
		return dataPubicacao;
	}

	public void setDataPubicacao(String dataPubicacao) {
		this.dataPubicacao = dataPubicacao;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getDescricaoCabecalhoPagina() {
		return descricaoCabecalhoPagina;
	}

	public void setDescricaoCabecalhoPagina(String descricaoCabecalhoPagina) {
		this.descricaoCabecalhoPagina = descricaoCabecalhoPagina;
	}


	public boolean getIsProrrogar() {
		return (calculaPeriodo(obj.getDataPublicacaoPortariaReconhecimento()) <= 2)
				&& obj.getDataProrrogacaoPerdaEficacia() == null;
	}
}
