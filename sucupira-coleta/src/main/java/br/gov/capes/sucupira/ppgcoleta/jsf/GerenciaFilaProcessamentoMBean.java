package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorColetaBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorGerenciaFilaProcessamento;

@Named
@SessionScoped
public class GerenciaFilaProcessamentoMBean extends ProgramaIesMBean<ProgramaInstituicaoEnsino>{

	private static String LISTA_PROGRAMA = "/ppg_coleta/gerencia_fila_processamento/listaPrograma";
	private static String COLETA_BOLSA_DISCENTE = "/ppg_coleta/gerencia_fila_processamento/coletaBolsaDiscente";
	private static String FORM = "/ppg_coleta/gerencia_fila_processamento/formGerenciaFilaProcessamento";
	
	private static String TRANSACAO = "coletaOnline_filaProcessamentoEnvio_gerenciar";
	
	private static Integer MATRICULADO = 1;
	private static Integer TITULADO = 2;
	private static Integer DESLIGADO = 3;
	private static Integer ABANDONOU = 4;
	private static Integer MUDANCA_NIVEL_SEM_DEFESA = 5;
	private static Integer MUDANCA_NIVEL_COM_DEFESA = 6;
	
	@Inject @Named
	private GenericDao genericDao;
	
	@EJB
	ProcessadorGerenciaFilaProcessamento processador;
	
	@EJB
	ProcessadorColetaBolsaDiscente processadorColetaBolsaDiscente;	
	
	/** Instituição de Ensino do filtro */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Area de conhecimento do filtro */
	private AreaConhecimento areaBasica;
	
	/** Área de avaliação do filtro */
	private AreaAvaliacao areaAvaliacao;
	
	/** Nome ou codigo do programa do filtro */
	private String nomePrograma;
	
	/** Situação do programa no filtro */
	private long idSituacao;
	
	/** Checks para o filtro */
	private boolean checkInstituicao, checkPrograma, checkSituacao, checkAreaBasica, checkAreaAvaliacao;
	
	/** Variáveis passadas para a consulta dos programas */
	private long idInstituicaoEnsinoConsulta, idAreaBasicaConsulta, idAreaAvaliacaoConsulta, idSituacaoConsulta;
	
	/** Variáveis passadas para a consulta dos programas */
	private String nomeProgramaConsulta;
	
	/** Lista de programas retornados */
	private List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino;
	
	/** Identificador do calendário a ser inserido na fila */
	private long idCalendario;
	
	/** Clientela Detalhe Periodo selecionado para ser inserido na fila */
	private long idClientelaDetalhePeriodo;
	
	private List<Integer> idSituacaoDiscente;
	
	/**
	 * Ponto de entrada para o caso de uso de gerência
	 * @return
	 */
	public String entrarGerenciaFila(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(LISTA_PROGRAMA);
	}
	
	public String entrarColetaBolsaDiscente(){
		this.idSituacaoDiscente = new ArrayList<>();
		this.idSituacaoDiscente.add(TITULADO);
		this.idSituacaoDiscente.add(MUDANCA_NIVEL_COM_DEFESA);
		checkTransacao(TRANSACAO);
		reset();
		return redirect(COLETA_BOLSA_DISCENTE);
	}
	
	/**
	 * Limpa todos os dados do MBean
	 */
	private void reset() {
		instituicaoEnsino = new InstituicaoEnsino();
		areaBasica = new AreaConhecimento();
		areaAvaliacao = new AreaAvaliacao();
		nomePrograma = "";
		idSituacao = 0;
		
		checkInstituicao = false;
		checkPrograma = false;
		checkSituacao = false;
		checkAreaBasica = false;
		checkAreaAvaliacao = false;
		
		setPaginacao(new PaginacaoListagem(1));
		programasInstituicaoEnsino = new ArrayList<ProgramaInstituicaoEnsino>();
	}
	
	/**
	 * Busca os progrmaas com base nos filtros
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validateFiltros())
			return null;
		
		updateVariaveisConsulta();
		
		carregarDadosListagem();
		
		if(programasInstituicaoEnsino.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return redirect(LISTA_PROGRAMA);
	}

	public String coletar() throws DAOException {
		System.out.println(this.idSituacaoDiscente);
		processadorColetaBolsaDiscente.executarColetaDados(this.idSituacaoDiscente);
		addMensagemInformacao("Bolsas coletadas com sucesso!");
		return redirect(COLETA_BOLSA_DISCENTE);
	}
	
	
	/**
	 * Atualiza as variáveis necessárias para a consulta dos programas
	 */
	private void updateVariaveisConsulta() {
		idInstituicaoEnsinoConsulta = idAreaBasicaConsulta = idAreaAvaliacaoConsulta = idSituacaoConsulta = 0;
		nomeProgramaConsulta = null;
		
		if(checkInstituicao)
			idInstituicaoEnsinoConsulta = instituicaoEnsino.getId();
		if(checkAreaBasica)
			idAreaBasicaConsulta = areaBasica.getId();
		if(checkAreaAvaliacao)
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		if(checkSituacao)
			idSituacaoConsulta = idSituacao;
		if(checkPrograma)
			nomeProgramaConsulta = nomePrograma;
		
		setPaginacao(new PaginacaoListagem(1));
	}

	/**
	 * Valida os filtros que o usuário preencheu
	 * @return
	 */
	private boolean validateFiltros() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);	
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		if(checkAreaBasica)
			ValidatorUtil.validateRequiredFiltroBusca(areaBasica, "Área Básica", lista);
		if(checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação do Programa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{		
		programasInstituicaoEnsino = getDao(ProgramaInstituicaoEnsinoDao.class).findGeral(	nomeProgramaConsulta, 
																							idInstituicaoEnsinoConsulta, 
																							idAreaBasicaConsulta, 
																							idAreaAvaliacaoConsulta, 
																							null, 
																							idSituacaoConsulta, 
																							0, 
																							false,
																							false,
																							0,
																							0,
																							false,
																							false,
																							getPaginacao());
	}

	/**
	 * Carrega os dados do programa selecionado
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 */
	public String selecionarPrograma() throws DAOException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		idCalendario = 0;
		idClientelaDetalhePeriodo = 0;
		
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		obj = getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoPrincipalByProgramaInstituicaoEnsino(0, idPrograma);

		obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByProgramaIes(obj.getPrograma().getId(), obj.getInstituicaoEnsino().getId(), null));
		
		if(ValidatorUtil.isNotEmpty(obj.getPrograma().getCoordenadorPrograma())){
			PessoaFisica fisica = obj.getPrograma().getCoordenadorPrograma().getPessoaFisica();
			fisica.setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(fisica.getId()));
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Cadastra o programa na fila de processamento
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		ClientelaPrograma clientelaPrograma = getDao(ClientelaProgramaDao.class).findByProgramaClientelaDetalhePeriodo(obj.getPrograma().getId(), idClientelaDetalhePeriodo);
		
		CoordenadorPrograma coordenador = obj.getPrograma().getCoordenadorPrograma();
		
		IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(coordenador.getPessoaFisica().getId(), TipoIdentificadorRegistrado.LOGIN);
		
		processador.addProgramaFilaProcessamento(clientelaPrograma, coordenador, coordenador.getPessoaFisica().getEmail(), ir.getNumeroIdentificadorRegistrado());
		
		addMensagemInformacao("Programa adicionado a fila de processamento com sucesso.");
		
		return redirect(LISTA_PROGRAMA);
	}

	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj, "Programa e Instituição de Ensino", lista);
		if(ValidatorUtil.validateRequired(obj.getPrograma().getCoordenadorPrograma(), "Coordenador", lista)){
			ValidatorUtil.validateRequired(obj.getPrograma().getCoordenadorPrograma().getPessoaFisica().getEmail(), "Email Coordenador", lista);
		}
		ValidatorUtil.validateRequired(idCalendario, "Calendário", lista);
		ValidatorUtil.validateRequired(idClientelaDetalhePeriodo, "Clientela da Coleta de Dados", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public AreaConhecimento getAreaBasica() {
		return areaBasica;
	}

	public void setAreaBasica(AreaConhecimento areaBasica) {
		this.areaBasica = areaBasica;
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

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckAreaBasica() {
		return checkAreaBasica;
	}

	public void setCheckAreaBasica(boolean checkAreaBasica) {
		this.checkAreaBasica = checkAreaBasica;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasInstituicaoEnsino() {
		return programasInstituicaoEnsino;
	}

	public void setProgramasInstituicaoEnsino(
			List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino) {
		this.programasInstituicaoEnsino = programasInstituicaoEnsino;
	}

	public long getIdCalendario() {
		return idCalendario;
	}

	public void setIdCalendario(long idCalendario) {
		this.idCalendario = idCalendario;
	}

	public long getIdClientelaDetalhePeriodo() {
		return idClientelaDetalhePeriodo;
	}

	public void setIdClientelaDetalhePeriodo(long idClientelaDetalhePeriodo) {
		this.idClientelaDetalhePeriodo = idClientelaDetalhePeriodo;
	}

	public void setIdSituacaoDiscente(List<Integer> idSituacaoDiscente) {
		this.idSituacaoDiscente = idSituacaoDiscente;
	}
	
	public List<Integer> getIdSituacaoDiscente() {
		return this.idSituacaoDiscente;
	}
	
	public Collection<SelectItem> getListaSituacaoDiscentes(){
		return ComboBoxUtil.toSelectItens(processadorColetaBolsaDiscente.getListaSituacaoDiscentes(), "id", "nome");
	}
}
