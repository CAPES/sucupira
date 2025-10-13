package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorClientelaEnvioColeta;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.Tab;

/**
 * Responsável por definir o período de envio e quem poderá enviar os dados do 
 * coleta nesse período
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class ClientelaEnvioColetaMBean extends AbstractNavigationTabButtons<ClientelaDetalhePeriodo>{
	
	public static final String TRANSACAO_GERENCIAR = "gestaoPlanejamento.clientelaColetaDados.gerenciar";
	
	public final static String FORM_DADOS_BASICOS = "/gestaoppg/clientelaEnvioColeta/form/formDadosBasicos";
	public final static String FORM_DADOS_CLIENTELA = "/gestaoppg/clientelaEnvioColeta/form/formDadosClientela";
	public final static String FORM_RESUMO_DADOS = "/gestaoppg/clientelaEnvioColeta/form/formResumoDados";
	
	public final static String VIEW = "/gestaoppg/clientelaEnvioColeta/viewClientela";
	
	@Inject
	private ListagemClientelaEnvioColetaMBean executorListagem;
	
	@Inject
	private ClientelaProgramaDao clientelaProgramaDao;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDetalhePeriodoDao;
	
	@EJB
	private ProcessadorClientelaEnvioColeta processadorClientela;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private AreaAvaliacao areaAvaliacao;
	
	private TreeSet<AreaAvaliacao> listaAreaAvaliacao;
	
	private String nomePrograma;
	
	private long idSituacaoPrograma, idGrauAcademico, idRegiao, idEstado; 
	private long idModalidade, idCalendarioProgramaPendente;
	
	private Date dataInicialInicioFuncionamento, dataFinalInicioFuncionamento;
	private Character csStatusJuridico;
	
	private boolean checkInstituicaoEnsino, checkPrograma, checkSituacaoPrograma, checkNivel; 
	private boolean checkRegiao, checkEstado, checkNaturezaJuridica, checkModalidade;
	private boolean checkPeriodo, checkCalendarioProgramaPendente, checkAreaAvaliacao;
	private boolean checkProgramasSemDiscentes = false;
	
	private Map<InstituicaoEnsino, List<Programa>> mapaInstuicaoEnsinoProgramas;
	
	/** Indica a hora inicial informada no cadastro */
	private String horaInicial;
	
	/** Indica a hora final informada no cadastro */
	private String horaFinal;
	
	/** Indica a hora final para homologação do pró-reitor informada no cadastro */
	private String horaFinalHomologacao;
	
	private boolean checkTodasIesEPrograma;
	
	private List<Programa> programasRemovidos;
	
	@PostConstruct
	public void init() {
		programasRemovidos = new ArrayList<>();
	}
	
	public void resetMapaAbas(boolean alterar){
		int i = 1;
		mapaAbas = new TreeMap<Integer, Tab>();
		mapaAbas.put(i++, new Tab("Dados Básicos", true, FORM_DADOS_BASICOS));
		mapaAbas.put(i++, new Tab("Dados da Clientela", alterar, FORM_DADOS_CLIENTELA));
		mapaAbas.put(i++, new Tab("Resumo dos Dados", alterar, FORM_RESUMO_DADOS));
	}
	
	@Override
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		if(!validateDadosAba(abaOrigem)){
			return null;
		}
		if(abaDestino == 2){
			resetDadosListagemProgramas();
		}
		return redirect(mapaAbas.get(abaDestino).getPagina());
	}

	private boolean validateDataHora(){
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateCampoDate(obj.getDataInicio(), "Data de Início", erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora de Início", horaInicial, erros);
		ValidatorUtil.validateCampoDate(obj.getDataFim(), "Data de Fim", erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora de Fim", horaFinal, erros);
		ValidatorUtil.validateCampoDate(obj.getDataFinalHomologacao(), "Data Final para Homologação", erros);
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicio(), obj.getDataFim(), true, "Data de início e Fim", erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora Final para Homologação", horaFinalHomologacao, erros);
		
		if (erros.isEmpty())
			return true;
		
		addMensagens(erros);
		return false;
	}
	
	@Override
	public String avancar(int abaAtual) throws Exception {
		
		if(abaAtual == 1){
			if(!validateDataHora())
				return null;
		}
		
		if(!validateDadosAba(abaAtual)){
			return null;
		}
		
		mapaAbas.get(abaAtual).setHabilitada(true);
		
		String paginaRetorno = null;
		
		if(abaAtual == 1){
			
			CalendarioEvento calendario = getDao(CalendarioEventoDao.class).findCalendarioByCalendario(obj.getCalendario().getId());
			obj.getCalendario().setDenominacao(calendario.getDenominacao());
			
			setHorasNasDatasClientela();
			
			resetDadosListagemProgramas();
			
		}
		if(ultimaAba(abaAtual)){
			paginaRetorno = finalizar();
			
		}
		
		if(paginaRetorno == null && abaAtual != 3){
			paginaRetorno = mapaAbas.get(abaAtual+1).getPagina();
		}
		
		return redirect(paginaRetorno);
	}

	public String finalizar() throws ArqException {
		if(!validateClientelaComFila(obj))
			return redirect(mapaAbas.get(3).getPagina());
		
		processadorClientela.cadastrarOuAlterar(obj);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Clientela da Coleta de Dados");
		
		executorListagem.consultar();
		return ListagemClientelaEnvioColetaMBean.LISTAGEM;
	}
	
	private boolean validateClientelaComFila(ClientelaDetalhePeriodo obj) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(!programasRemovidos.isEmpty() && obj.getId() != 0) {
			for(Programa p : programasRemovidos) {
				ClientelaPrograma clientela = clientelaProgramaDao.findByProgramaClientelaDetalhePeriodo(p.getId(), obj.getId());
				if(clientela != null) {
				Boolean isClientelaNaFilaProcessamento = clientelaProgramaDao.isClientelaNaFilaProcessamento(clientela.getId());
				
				if(isClientelaNaFilaProcessamento) {
					lista.addErro("Não foi possível remover o programa " + p.getNome()+ "(" + p.getCodigo() + ")" + " da clientela, pois existe uma fila de processamento associada.");
				}
			}
		}
	}
		
		if(!lista.isEmpty())
			addMensagemErro(lista);
			
		return lista.isEmpty();
	}
	/**
	 * Seta as horas nas datas da clientela
	 */
	private void setHorasNasDatasClientela() {
		if(obj.getDataInicio() != null && ValidatorUtil.isNotEmpty(horaInicial)){
			obj.setDataInicio(CalendarUtil.setHoraMinutos(obj.getDataInicio(), horaInicial));
		}
		if(obj.getDataFim() != null && ValidatorUtil.isNotEmpty(horaFinal)){
			obj.setDataFim(CalendarUtil.setHoraMinutos(obj.getDataFim(), horaFinal));
		}
		if(obj.getDataFinalHomologacao() != null && ValidatorUtil.isNotEmpty(horaFinalHomologacao)){
			obj.setDataFinalHomologacao(CalendarUtil.setHoraMinutos(obj.getDataFinalHomologacao(), horaFinalHomologacao));
		}
	}

	@Override
	public String voltar(int abaAtual) throws Exception {
		return mudarAba(abaAtual, abaAtual-1);
	}

	@Override
	public boolean ultimaAba(int abaAtual) {
		return mapaAbas.size() == abaAtual;
	}
	
	/**
	 * Valida os dados apresentados em cada aba do cadastro
	 * @param abaAtual
	 * @return
	 */
	private boolean validateDadosAba(int abaAtual) {
		ListaMensagens lista = new ListaMensagens();
		
		if(abaAtual == 1){
			
			ValidatorUtil.validateRequired(obj.getDenominacao(), "Denominação", lista);
			ValidatorUtil.validateRequired(obj.getCalendario(), "Calendário", lista);
			ValidatorUtil.validateRequired(obj.getDataInicio(), "Data de Início", lista);
			ValidatorUtil.validateRequired(obj.getDataFim(), "Data de Fim", lista);
			ValidatorUtil.validateRequired(obj.getDataFinalHomologacao(), "Data de Homologação", lista);
			
			ValidatorUtil.validateRequired(horaInicial, "Hora de Início", lista);
			ValidatorUtil.validateRequired(horaFinal, "Hora de Fim", lista);
			ValidatorUtil.validateRequired(horaFinalHomologacao, "Hora Final de Homologação", lista);

			ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicio(), obj.getDataFim(), true, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(obj.getDataFim(), obj.getDataFinalHomologacao(), true, 
													"Data/Hora Final para Homologação deve ser igual ou posterior à Data/Hora do fim da clientela.", 
													false, lista);
			
		}else if(abaAtual == 2){
			
			if(ValidatorUtil.isEmpty(obj.getClientelaPrograma())){
				lista.addErro("É necessário adicionar pelo menos um programa a clientela.");
			}
			
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Reseta todos os dados referentes a listagem de programas para serem adicionados a clientela
	 */
	public void resetDadosListagemProgramas(){
		checkInstituicaoEnsino = checkPrograma = checkSituacaoPrograma = checkNivel = false; 
		checkRegiao = checkEstado = checkNaturezaJuridica = checkModalidade = false;
		checkPeriodo = checkCalendarioProgramaPendente = checkAreaAvaliacao = false;
		checkProgramasSemDiscentes = false;
		instituicaoEnsino = new InstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		listaAreaAvaliacao = new TreeSet<>(new Comparator<AreaAvaliacao>() {
			public int compare(AreaAvaliacao o1, AreaAvaliacao o2) {
				return o1.getNome().compareTo(o2.getNome());
			}
		});
		nomePrograma = "";
		idSituacaoPrograma = idGrauAcademico = idRegiao = idEstado = 0; 
		idModalidade = idCalendarioProgramaPendente = 0;
		
		dataInicialInicioFuncionamento = null;
		dataFinalInicioFuncionamento = null;
		
		csStatusJuridico = new Character(' ');
		
		mapaInstuicaoEnsinoProgramas = null;
	}
	
	/**
	 * Adiciona uma área de avaliação a lista de áreas para o filtro de programas
	 */
	public void addAreaAvaliacaoFiltro(){
		listaAreaAvaliacao.add(areaAvaliacao);
		areaAvaliacao = new AreaAvaliacao();
		checkAreaAvaliacao = true;
	}
	
	/**
	 * Remove uma área de avaliação a lista de áreas para o filtro de programas
	 * @param area
	 */
	public void removeAreaAvaliacaoFiltro(AreaAvaliacao area){
		listaAreaAvaliacao.remove(area);
		if(listaAreaAvaliacao.isEmpty()){
			checkAreaAvaliacao = false;
		}
		areaAvaliacao = new AreaAvaliacao();
	}
	
	/**
	 * Valida os filtros informados pelo usuário para a consulta de programas.
	 * @return
	 */
	private boolean validateConsultarProgramas(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicaoEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição Ensino", lista);
		}
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		}
		if(checkSituacaoPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(idSituacaoPrograma, "Situação do Programa", lista);
		}
		if(checkNivel){
			ValidatorUtil.validateRequiredFiltroBusca(idGrauAcademico, "Nível", lista);
		}
		if(checkRegiao){
			ValidatorUtil.validateRequiredFiltroBusca(idRegiao, "Região", lista);
		}
		if(checkEstado){
			ValidatorUtil.validateRequiredFiltroBusca(idEstado, "Estado", lista);
		}
		if(checkNaturezaJuridica){
			ValidatorUtil.validateRequiredFiltroBusca(csStatusJuridico, "Natureza Jurídica", lista);
		}
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade do Programa", lista);
		}
		if(checkPeriodo){
			if(dataInicialInicioFuncionamento == null && dataFinalInicioFuncionamento == null){
				ValidatorUtil.validateRequiredFiltroBusca(dataInicialInicioFuncionamento, "Período de Inicio de Funcionamento", lista);
			}
		}
		if(checkCalendarioProgramaPendente){
			ValidatorUtil.validateRequiredFiltroBusca(idCalendarioProgramaPendente, "Programas Pendentes de Envio de Dados para o Calendário", lista);
		}
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(listaAreaAvaliacao, "Área de Avaliação", lista);
		}
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	
	
	public String consultarProgramas(){
		if(!validateConsultarProgramas()){
			return null;
		}
		setCheckTodasIesEPrograma(false);
		long idInstituicaoConsulta = 0; 
		long idSituacaoProgramaConsulta = 0; 
		long idGrauAcademicoConsulta =  0;
		long idRegiaoConsulta = 0;
		long idEstadoConsulta = 0;
		long idModalidadeConsulta = 0;
		long idCalendarioProgramaPendenteConsulta = 0;
		List<Long> idsAreaAvaliacaoConsulta = null;
		
		String nomeProgramaConsulta = null;
		Character csStatusJuridicoConsulta = 0;
		
		Date dataFinalInicioFuncionamentoConsulta = null;
		Date dataInicialInicioFuncionamentoConsulta = null;
		
		if(checkInstituicaoEnsino){
			idInstituicaoConsulta = instituicaoEnsino.getId();
		}
		if(checkPrograma){
			nomeProgramaConsulta = nomePrograma;
		}
		if(checkSituacaoPrograma){
			idSituacaoProgramaConsulta = idSituacaoPrograma;
		}
		if(checkNivel){
			idGrauAcademicoConsulta = idGrauAcademico;
		}
		if(checkRegiao){
			idRegiaoConsulta = idRegiao;
		}
		if(checkEstado){
			idEstadoConsulta = idEstado;
		}
		if(checkNaturezaJuridica){
			csStatusJuridicoConsulta = csStatusJuridico;
		}
		if(checkModalidade){
			idModalidadeConsulta = idModalidade;
		}
		if(checkPeriodo){
			dataInicialInicioFuncionamentoConsulta = dataInicialInicioFuncionamento;
			dataFinalInicioFuncionamentoConsulta = dataFinalInicioFuncionamento;
		}
		if(checkCalendarioProgramaPendente){
			idCalendarioProgramaPendenteConsulta = idCalendarioProgramaPendente;
		}
		if(checkAreaAvaliacao){
			idsAreaAvaliacaoConsulta = SucupiraUtil.getIdsObjetos(listaAreaAvaliacao);
		}
		
		mapaInstuicaoEnsinoProgramas = clientelaDetalhePeriodoDao.findProgramasRemovendoSemDiscentes(idInstituicaoConsulta, 
																				nomeProgramaConsulta, 
																				idSituacaoProgramaConsulta, 
																				idGrauAcademicoConsulta, 
																				idRegiaoConsulta, 
																				idEstadoConsulta, 
																				csStatusJuridicoConsulta, 
																				idCalendarioProgramaPendenteConsulta, 
																				null, 
																				idsAreaAvaliacaoConsulta,
																				idModalidadeConsulta, 
																				dataInicialInicioFuncionamentoConsulta,
																				dataFinalInicioFuncionamentoConsulta,
																				this.checkProgramasSemDiscentes,
																				(List<Long>)SucupiraUtil.getIdsObjetos(obj.getClientelaPrograma(), "programa.id"));
		
		return mapaAbas.get(2).getPagina();
	}
	
	private void resetDadosCadastro(){
		obj = new ClientelaDetalhePeriodo();
		obj.setCalendario(new CalendarioColetaDados());
		obj.setClientelaPrograma(new HashSet<ClientelaPrograma>());
		
		Comparator<InstituicaoEnsino> comparator = new Comparator<InstituicaoEnsino>() {
			public int compare(InstituicaoEnsino o1, InstituicaoEnsino o2) {
				return o1.getNomeSigla().compareTo(o2.getNomeSigla());
			}
		};
		obj.setMapaProgramaIes(new TreeMap<InstituicaoEnsino, Collection<Programa>>(comparator));
		
		horaInicial = null;
		horaFinal = null;
		horaFinalHomologacao = null;
	}
	
	/**
	 * Ponto de entrada para se cadastrar uma nova clientela
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		resetMapaAbas(false);
		resetDadosCadastro();
		return redirect(mapaAbas.get(1).getPagina());
	}
	
	/**
	 * Ponto de entrara para se alterar uma nova clientela
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);

		long idClientela = getParameterLong("id_clientela");
		
		getGenericDao().checkExitencia(ClientelaDetalhePeriodo.class, idClientela);
		
		iniciarConversacao();
		
		resetMapaAbas(true);
		
		obj = getGenericDao().findByPrimaryKey(ClientelaDetalhePeriodo.class, idClientela);
		
		horaInicial = CalendarUtil.format(obj.getDataInicio(), "HH:mm");
		horaFinal = CalendarUtil.format(obj.getDataFim(), "HH:mm");
		horaFinalHomologacao = CalendarUtil.format(obj.getDataFinalHomologacao(), "HH:mm");
		
		obj.setClientelaPrograma(clientelaProgramaDao.findGeral(0, obj.getId()));
		
		obj.setMapaProgramaIes(clientelaProgramaDao.findMapaProgramaIesByClientelaDetalhePeriodo(obj.getId()));;
		
		return redirect(mapaAbas.get(1).getPagina());
	}
	
	/**
	 * Ponto de entrara para copiar uma nova clientela
	 * @return
	 */
	public String preCopiar(){
		preAlterar();
		
		obj.setId(0);
		
		HashSet<ClientelaPrograma> novoSetClientelaPrograma = new HashSet<>();
		
		for(ClientelaPrograma clientelaPrograma : obj.getClientelaPrograma()){
			clientelaPrograma.setId(0);
			clientelaPrograma.setClientela(obj);
			clientelaPrograma.setCalendario(obj.getCalendario());
			novoSetClientelaPrograma.add(clientelaPrograma);
		}
		
		obj.setClientelaPrograma(novoSetClientelaPrograma);
		
		return redirect(mapaAbas.get(1).getPagina()); 
	}
	
	/**
	 * Adiciona os programas a clientela
	 */
	public String addProgramas(){
		Comparator<Programa> comparatorPrograma = new Comparator<Programa>() {
			public int compare(Programa o1, Programa o2) {
				return o1.getDescricao().compareTo(o2.getDescricao());
			}
		};
		
		boolean alguemFoiSelecionado = false;
		
		Collection<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>(mapaInstuicaoEnsinoProgramas.keySet());
		
		for(InstituicaoEnsino instituicaoEnsino : listaIes){
			
			List<Programa> listaProgramaMapa = mapaInstuicaoEnsinoProgramas.get(instituicaoEnsino);
			Collection<Programa> listaProgramaCopia = new ArrayList<>(listaProgramaMapa);
			
			for(Programa programa : listaProgramaCopia){
				if(programa.isSelecionado()){
					
					if(!obj.getMapaProgramaIes().containsKey(instituicaoEnsino)){
						obj.getMapaProgramaIes().put(instituicaoEnsino, new TreeSet<Programa>(comparatorPrograma));
					}
					
					ClientelaPrograma clientelaPrograma = new ClientelaPrograma(obj, programa, obj.getCalendario());
					obj.getClientelaPrograma().add(clientelaPrograma);
					
					alguemFoiSelecionado = true;
					listaProgramaMapa.remove(programa);
					obj.getMapaProgramaIes().get(instituicaoEnsino).add(programa);
				}
			}
			
			if(listaProgramaMapa.isEmpty()){
				mapaInstuicaoEnsinoProgramas.remove(instituicaoEnsino);
			}
			
		}
		
		if(alguemFoiSelecionado){
			addMensagemInformacao("Programa(s) adicionado(s) a clientela com sucesso.");
		}else{
			addMensagemErro("Para adicionar programas a clientela é necessário selecionar pelo menos um programa.");
		}
		
		return redirect(mapaAbas.get(2).getPagina());
	}
	
	/**
	 * Remove da clientela uma instituição de ensino e todos os programas associados a ela
	 * @param instituicao
	 */
	public void removerInstituicaoEnsinoClientela(InstituicaoEnsino instituicao){
		Collection<Programa> programas = obj.getMapaProgramaIes().remove(instituicao);
		for(Programa programa : programas){
			programasRemovidos.add(programa);
			obj.getClientelaPrograma().remove(new ClientelaPrograma(obj,  programa, obj.getCalendario()));
		}
	}
	
	/**
	 * Remove um programa da clientela
	 * @param instituicao
	 * @param programa
	 */
	public void removerProgramaClientela(InstituicaoEnsino instituicao, Programa programa){
		Collection<Programa> programas = obj.getMapaProgramaIes().get(instituicao);
		for(Programa programaFromMapa : programas){
			if(programaFromMapa.equals(programa)){
				obj.getClientelaPrograma().remove(new ClientelaPrograma(obj,  programa, obj.getCalendario()));
				programasRemovidos.add(programa);
				programas.remove(programa);
				break;
			}
		}
		if(programas.isEmpty()){
			obj.getMapaProgramaIes().remove(instituicao);
		}
	}
	
	/**
	 * Verifica se já existe pelo menos um programa adicionado a clientela
	 * @return
	 */
	public boolean isExisteProgramaAdicionado(){
		return ValidatorUtil.isNotEmpty(obj.getClientelaPrograma());
	}
	
	/**
	 * Carrega os dados para a visualização da {@link ClientelaDetalhePeriodo}
	 */
	public void visualizar(){
		long idClientela = getParameterLong("id_clientela");
		
		getGenericDao().checkExitencia(ClientelaDetalhePeriodo.class, idClientela);
		
		objView = getGenericDao().findByPrimaryKey(ClientelaDetalhePeriodo.class, idClientela);
		
		objView.setMapaProgramaIes(clientelaProgramaDao.findMapaProgramaIesByClientelaDetalhePeriodo(objView.getId()));;
	}
	
	/**
	 * Remove uma clientela 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String removerClientela() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		long idClientela = getParameterLong("id_clientela");
		
		ClientelaDetalhePeriodo clientela = getGenericDao().findByPrimaryKey(ClientelaDetalhePeriodo.class, idClientela);
		if(clientela != null){
			processadorClientela.remover(clientela);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Clientela da Coleta de Dados");
		
		return executorListagem.consultar();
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

	public long getIdSituacaoPrograma() {
		return idSituacaoPrograma;
	}

	public void setIdSituacaoPrograma(long idSituacaoPrograma) {
		this.idSituacaoPrograma = idSituacaoPrograma;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

	public long getIdRegiao() {
		return idRegiao;
	}

	public void setIdRegiao(long idRegiao) {
		this.idRegiao = idRegiao;
	}

	public long getIdEstado() {
		return idEstado;
	}

	public void setIdEstado(long idEstado) {
		this.idEstado = idEstado;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdCalendarioProgramaPendente() {
		return idCalendarioProgramaPendente;
	}

	public void setIdCalendarioProgramaPendente(long idCalendarioProgramaPendente) {
		this.idCalendarioProgramaPendente = idCalendarioProgramaPendente;
	}

	public TreeSet<AreaAvaliacao> getListaAreaAvaliacao() {
		return listaAreaAvaliacao;
	}

	public void setListaAreaAvaliacao(TreeSet<AreaAvaliacao> listaAreaAvaliacao) {
		this.listaAreaAvaliacao = listaAreaAvaliacao;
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

	public boolean ischeckProgramasSemDiscentes() {
		return checkProgramasSemDiscentes;
	}

	public void setcheckProgramasSemDiscentes(boolean checkPrograma) {
		this.checkProgramasSemDiscentes = checkPrograma;
	}

	public boolean isCheckSituacaoPrograma() {
		return checkSituacaoPrograma;
	}

	public void setCheckSituacaoPrograma(boolean checkSituacaoPrograma) {
		this.checkSituacaoPrograma = checkSituacaoPrograma;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckRegiao() {
		return checkRegiao;
	}

	public void setCheckRegiao(boolean checkRegiao) {
		this.checkRegiao = checkRegiao;
	}

	public boolean isCheckEstado() {
		return checkEstado;
	}

	public void setCheckEstado(boolean checkEstado) {
		this.checkEstado = checkEstado;
	}

	public boolean isCheckNaturezaJuridica() {
		return checkNaturezaJuridica;
	}

	public void setCheckNaturezaJuridica(boolean checkNaturezaJuridica) {
		this.checkNaturezaJuridica = checkNaturezaJuridica;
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

	public boolean isCheckCalendarioProgramaPendente() {
		return checkCalendarioProgramaPendente;
	}

	public void setCheckCalendarioProgramaPendente(boolean checkCalendarioProgramaPendente) {
		this.checkCalendarioProgramaPendente = checkCalendarioProgramaPendente;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public ListagemClientelaEnvioColetaMBean getExecutorListagem() {
		return executorListagem;
	}

	public void setExecutorListagem(ListagemClientelaEnvioColetaMBean executorListagem) {
		this.executorListagem = executorListagem;
	}

	public String getHoraInicial() {
		return horaInicial;
	}

	public void setHoraInicial(String horaInicial) {
		this.horaInicial = horaInicial;
	}

	public String getHoraFinal() {
		return horaFinal;
	}

	public void setHoraFinal(String horaFinal) {
		this.horaFinal = horaFinal;
	}

	public Character getCsStatusJuridico() {
		return csStatusJuridico;
	}

	public void setCsStatusJuridico(Character csStatusJuridico) {
		this.csStatusJuridico = csStatusJuridico;
	}

	public Date getDataInicialInicioFuncionamento() {
		return dataInicialInicioFuncionamento;
	}

	public void setDataInicialInicioFuncionamento(Date dataInicialInicioFuncionamento) {
		this.dataInicialInicioFuncionamento = dataInicialInicioFuncionamento;
	}

	public Date getDataFinalInicioFuncionamento() {
		return dataFinalInicioFuncionamento;
	}

	public void setDataFinalInicioFuncionamento(Date dataFinalInicioFuncionamento) {
		this.dataFinalInicioFuncionamento = dataFinalInicioFuncionamento;
	}

	public Map<InstituicaoEnsino, List<Programa>> getMapaInstuicaoEnsinoProgramas() {
		return mapaInstuicaoEnsinoProgramas;
	}

	public void setMapaInstuicaoEnsinoProgramas(Map<InstituicaoEnsino, List<Programa>> mapaInstuicaoEnsinoProgramas) {
		this.mapaInstuicaoEnsinoProgramas = mapaInstuicaoEnsinoProgramas;
	}

	public boolean isCheckTodasIesEPrograma() {
		return checkTodasIesEPrograma;
	}

	public void setCheckTodasIesEPrograma(boolean checkTodasIesEPrograma) {
		this.checkTodasIesEPrograma = checkTodasIesEPrograma;
	}

	public String getHoraFinalHomologacao() {
		return horaFinalHomologacao;
	}

	public void setHoraFinalHomologacao(String horaFinalHomologacao) {
		this.horaFinalHomologacao = horaFinalHomologacao;
	}

	@Override
	public String salvar(int abaAtual) {
		// TODO Auto-generated method stub
		return null;
	}

}
