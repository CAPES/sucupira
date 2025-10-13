package br.gov.capes.sucupira.avaliacao.jsf;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.helper.AgendaClientelaHelper;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorClientelaAvaliacaoPrograma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.Tab;

@Named
@ConversationScoped
public class ClientelaAvaliacaoProgramaMBean extends AbstractNavigationTabButtons<ContextoAvaliacao> {

	private static final String VISUALIZAR = "/avaliacao_programas/clientelaAvaliacaoPrograma/viewAgendaClientelaAvaliacaoPrograma";
	private static final String LISTAGEM = "/avaliacao_programas/clientelaAvaliacaoPrograma/listaAgendaClientelaAvaliacaoPrograma";
	private static final String FORM_AGENDA_PROGRAMAS = "/avaliacao_programas/clientelaAvaliacaoPrograma/formAgendaClientelaAvaliacaoPrograma";
	private static final String FORM_EVENTO_CONSULTORES = "/avaliacao_programas/clientelaAvaliacaoPrograma/formConsultoresAvaliacaoPrograma";
	private static final String FORM_RESUMO = "/avaliacao_programas/clientelaAvaliacaoPrograma/formInfoAgendaClientelaAvaliacaoPrograma";
	
	@EJB
	private ProcessadorClientelaAvaliacaoPrograma processador;
	
	/** Responsável pelas consultas referentes a SAE */
	@Inject
	private ConsultasSAEDao daoSAE;
	
	@Inject
	private AvaliacaoProgramaDao daoPrograma;
	
	/** Representa a fase da etapa que dever ser considerada para cadastro e alteração da clientela (Ex.: Análise, Reconsideração)*/
	private SubtipoEtapa faseEtapa;
	
	/** Representa o tipo de avaliação que a clientela propõe avaliar (Ex.: Cursos novos, minter/dinter)*/
	private TipoAvaliacao tipoAvaliacao;
	
	/** Representa o tipo de etapa de avaliação que a clientela se aplicará (Ex.: Avaliação, Triagem, Homologação CTC, Reconsideração)*/
	private TipoEtapa tipoEtapa;
	
	/** Representa a situação utilizada nas consultas referentes ao avaliação de programa na montagem da clientela */
	private List<TipoSituacaoAvaliacaoPrograma> situacaoAvaliacaoPrograma;
	
	/** Lista de Programas que obedecem aos critérios da avaliação */
	private List<Programa> listaProgramasCriterio;

	/** Lista de Programas que não obedecem aos critérios da avaliação */
	private List<Programa> listaProgramasExcecao;
	
	/** Armazena os consultores relacionados aos critérios da clientela */ 
	private List<RelacionamentoPessoa> listaConsultores;
	
	/** Armazena os contextos de avaliação relacionados a consulta realizada */
	private List<ContextoAvaliacao> listaContextoAvaliacao;

	/** Armazena os programas já associados a clientela */
	private List<EntidadeAvaliativaPrograma> listaProgramasAssociados;
	
	/** Indica a alteração e o cadastro de clientela */
	private boolean alterar;
	
	/** Indicativo das consultas */
	private boolean checkPeriodoAvaliacao, checkEtapa, checkArea, checkModalidade, checkPeriodo;
	
	/** Paramêtros temporários da consulta*/
	private Long idEtapaConsulta, idAreaConsulta, idModalidadeConsulta;
	private Date dataInicioConsulta, dataFimConsulta;
	private PeriodoAvaliacao periodo;
	private EtapaAvaliacao etapa;
	private AreaAvaliacao area;
	private ProgramaModalidade modalidade;
	private Date inicio, fim;
	private String horaInicio;
	private String horaFim;
	
	/** Título da clientela utilizado nos formulários*/
	private String tituloClientela;
	
	/** Indica se serão marcados todos os programas que atentem ou não aos critério da clientela*/
	private boolean marcarTodosCriterio, marcarTodosExcecao, marcarTodosAssociadas;
	
	/** Indica os programas selecionados na listagem de programas associados a clientela da avaliação*/
	private Map<Programa, Boolean> programaAssociadosMarcados;
	
	/** Indica os programas selecionados na listagem de programas dentro dos criterios da avaliação*/
	private Map<Programa, Boolean> programaCriterioMarcados;
	
	/** Indica os programas selecionados na listagem de programas que não estão dentro dos criterios da avaliação*/
	private Map<Programa, Boolean> programaExcecaoMarcados;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoProgramaCriterio;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoProgramaExcecao;
	
	/** Lista de Programas que obedecem aos critérios da avaliação selecionados*/
	private List<Programa> listaProgramasCriterioSelecionados;

	/** Lista de Programas que não obedecem aos critérios da avaliação selecionados*/
	private List<Programa> listaProgramasExcecaoSelecionados;
	
	private Map<ContextoAvaliacao, Boolean> possivelAlterar;
	
	private Map<ContextoAvaliacao, Boolean> possivelRemover;
	
	/** Parâmetros utilizados nos criterios */
	private TipoSituacao tipoSituacaoCriterio;
	private List<TipoSituacao> situacaoProgramaAdicionadas;
	private List<String> notaAtualAdicionadas, notaAvaliacaoAdicionadas;
	private OperadorComparacao operadorCriterio, operadorColeta;
	private Date dataInicioCriterio;
	private int qntColeta; 
	private String notaAtual, notaAvaliacao;
	private boolean emAssociacaoCriterio;
	private boolean checkTpSituacao,checkAssociacao,checkDataInicio, checkQntColeta, checkNotaAtual, checkNotaAvaliacao;
	
	private Map<Programa,Map<CalendarioEvento,Long>> mapaColetaCalendario;
	
	private boolean considerarNaoAvaliados;
	
	private boolean reconsideracaoCTC;
	
	private CoordenacaoArea coordenadorArea;
	
	private CoordenacaoArea coordenadorAdjunto;
	
	private CoordenacaoArea coordenadorAdjuntoProfissional;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		
		obj = new ContextoAvaliacao();
		obj.inicializarDados();
		obj.setPeriodoAvaliacao(new PeriodoAvaliacao());
		obj.setEventoSAE(new EventoSAE());
		obj.setModalidadeSAE(new ModalidadeSAE());
		
		objView = new ContextoAvaliacao();
		objView.inicializarDados();
		
		alterar = false;

		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		listaContextoAvaliacao = new ArrayList<ContextoAvaliacao>();

		checkPeriodoAvaliacao = false;
		checkEtapa = false;
		checkArea = false;
		checkModalidade = false;
		checkPeriodo = false;
		checkNotaAtual = false;
		checkNotaAvaliacao = false;
		
		periodo = new PeriodoAvaliacao();
		modalidade = new ProgramaModalidade();
		area = new AreaAvaliacao();
		etapa = new EtapaAvaliacao();
		horaInicio = "00:00";
		horaFim = "23:59";
		
		tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		mapaAbas = new TreeMap<Integer, Tab>();
		mapaAbas.put(1, new Tab("Dados da Clientela e Programas Associados", true, FORM_AGENDA_PROGRAMAS));
		mapaAbas.put(2, new Tab("Consultores", true, FORM_EVENTO_CONSULTORES));
		mapaAbas.put(3, new Tab("Resumo", true, FORM_RESUMO));
		
		paginacaoProgramaCriterio = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoProgramaExcecao = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		listaProgramasCriterio = new ArrayList<Programa>();
		listaProgramasExcecao = new ArrayList<Programa>();
		
		marcarTodosCriterio = false;
		programaCriterioMarcados = new HashMap<Programa, Boolean>();
		marcarTodosExcecao = false;
		programaExcecaoMarcados = new HashMap<Programa, Boolean>();
		marcarTodosAssociadas = true;
		programaAssociadosMarcados = new HashMap<Programa, Boolean>();
		
		listaProgramasAssociados = new ArrayList<EntidadeAvaliativaPrograma>();
		
		possivelAlterar = new HashMap<ContextoAvaliacao,Boolean>();
		possivelRemover = new HashMap<ContextoAvaliacao,Boolean>();
		
		tipoSituacaoCriterio = new TipoSituacao();
		situacaoProgramaAdicionadas = new ArrayList<TipoSituacao>();
		notaAtualAdicionadas = new ArrayList<String>();
		notaAvaliacaoAdicionadas = new ArrayList<String>();
		dataInicioCriterio = null;
		operadorCriterio = null;
		checkTpSituacao = false;
		checkAssociacao = false;
		checkDataInicio = false;
		
		considerarNaoAvaliados = false;
		reconsideracaoCTC = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por redirecionar para tela de cadastro de clientela
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarCadastro() throws Exception{
		reset();
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		if (tipoEtapa.isAvaliacao() && faseEtapa.isAnalise())
			considerarNaoAvaliados = true;
		if (tipoEtapa.isHomologacaoCTC() && faseEtapa.isReconsideracao())
			reconsideracaoCTC = true;
		
		return mudarAba(0, 1);
	}
	
	/**
	 * Responsável por receber o contexto selecionado e redirecionar o usuário para tela 
	 * de alteração de clientela
	 * 
	 * @param contexto
	 * @return
	 * @throws Exception 
	 */
	public String iniciarAlteracao(ContextoAvaliacao contexto) throws Exception{
		reset();
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		if (tipoEtapa.isAvaliacao() && faseEtapa.isAnalise())
			considerarNaoAvaliados = true;
		
		if (tipoEtapa.isHomologacaoCTC() && faseEtapa.isReconsideracao())
			reconsideracaoCTC = true;
		
		obj = getGenericDao().findByPrimaryKey(contexto);
		obj.setPeriodoAvaliacao(obj.getEtapaAvaliacao().getPeriodoAvaliacao());
		obj.getPeriodoAvaliacao().setCalendarioEventos(getDao(PeriodoAvaliacaoDao.class).findCalendarios(obj.getPeriodoAvaliacao().getId()));
		obj.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(obj.getIdEventoSAE()));
		
		obj.setModalidadeSAE(new ModalidadeSAE());
		List<ModalidadeSAE> tiposComissao = daoSAE.findTipoComissaoByEventoModalidadeSAE(obj.getIdEventoSAE(), 
				getTiposComissaoPorEtapa(obj.getEtapaAvaliacao()));
		if (!tiposComissao.isEmpty())
			obj.setModalidadeSAE(tiposComissao.get(0));
		
		horaInicio = CalendarUtil.format(obj.getDataInicial(), "HH:mm");
		horaFim = CalendarUtil.format(obj.getDataFinal(), "HH:mm");
		
		setAlterar(true);
		listaProgramasAssociados = getDao(EntidadeAvaliativaProgramaDao.class).findByContextoAvaliacao(obj.getId());
		recuperarCursosConceitosEntidade(listaProgramasAssociados);
		listarProgramasRelacionados();
		listarConsultoresRelacionados();
		marcarProgramasSalvos();
		
		return mudarAba(0, 1);
	}
	
	public String iniciarListagem(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por validar os campos da consulta
	 * 
	 * @return
	 */
	private boolean validarConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(area.getId(), "Área de Avaliação", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(inicio, fim, "Período", lista);
			
			if(fim != null && inicio != null)
				ValidatorUtil.validaOrdemTemporalDatas(inicio, fim, true, "Data Final", lista);
		}
		
		if(checkEtapa)
			ValidatorUtil.validateRequiredFiltroBusca(etapa.getId(), "Etapa de Avaliação", lista);
		
		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade.getId(), "Modalidade do Programa", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	
	/**
	 * Responsável por realizar a consulta das agendas/clientelas de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String consultar() throws DAOException{

		idAreaConsulta = null;
		idEtapaConsulta = null;
		idModalidadeConsulta = null;
		dataInicioConsulta = null;
		dataFimConsulta = null;
		
		if(!validarConsulta())
			return null;
		
		if(checkEtapa){
			idEtapaConsulta = etapa.getId();
			periodo = getGenericDao().findByPrimaryKey(periodo);
		}
		
		if(checkArea)
			idAreaConsulta = area.getId();
		
		if(checkModalidade)
			idModalidadeConsulta = modalidade.getId();
		
		if(checkPeriodo){
			dataInicioConsulta = inicio;
			dataFimConsulta = fim;
		}

		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(listaContextoAvaliacao.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		//possivelAlterar = getDao(EntidadeAvaliativaProgramaDao.class).existeProgramaAlteradoByContexto(tipoEtapa.getId(), faseEtapa.getId(), getSituacaoAlteracao(), false);
		possivelRemover = getDao(EntidadeAvaliativaProgramaDao.class).existeProgramaAlteradoByContexto(tipoEtapa.getId(), faseEtapa.getId(), getSituacaoAlteracao(), true);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 */
	public void carregarDadosListagem(){
		
		listaContextoAvaliacao = getDao(ContextoAvaliacaoDao.class).findGeral(null, periodo.getId(), idEtapaConsulta, 
				faseEtapa.getId(), idAreaConsulta, idModalidadeConsulta, dataInicioConsulta, dataFimConsulta, tipoEtapa.getId(), 
				tipoAvaliacao.getId(), getPaginacao());
	}
	
	public String visualizar(long idContexto) throws DAOException{
		objView = getGenericDao().findByPrimaryKey(ContextoAvaliacao.class, idContexto);
		
		if (ValidatorUtil.isNotEmpty(objView)){
			objView.setConsultores(getDao(ContextoRelacionamentoDao.class).findRelacionamentoPessoaByContextoAvaliacao(objView.getId()));
			objView.setPeriodoAvaliacao(objView.getEtapaAvaliacao().getPeriodoAvaliacao());
			objView.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(objView.getIdEventoSAE()));
			List<ModalidadeSAE> tiposComissao = daoSAE.findTipoComissaoByEventoModalidadeSAE(objView.getIdEventoSAE(), 
					getTiposComissaoPorEtapa(objView.getEtapaAvaliacao()));
			if (!tiposComissao.isEmpty())
				objView.setModalidadeSAE(tiposComissao.get(0));
			
			listaProgramasAssociados = getDao(EntidadeAvaliativaProgramaDao.class).findByContextoAvaliacao(objView.getId());
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			List<ContextoRelacionamento> consultoresClientela = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(objView.getId());
			if (!consultoresClientela.isEmpty()){
				List<Long> lista = new ArrayList<Long>();
				for(ContextoRelacionamento cr : consultoresClientela)
					lista.add(cr.getRelacionamento().getSubPapel().getPessoa().getId());
				
				Map<Long, IdentificadorRegistrado> mapaIdentificador = getDao(IdentificadorRegistradoDao.class)
						.findIdentificadorByPessoaTipoDocumento(lista, TipoIdentificadorRegistrado.CPF);
				
				for(ContextoRelacionamento c : consultoresClientela){
					if (mapaIdentificador.containsKey(c.getRelacionamento().getPessoaFisica().getId()))
						c.getRelacionamento().getPessoaFisica().setIdentificadorRegistrado(mapaIdentificador.get(c.getRelacionamento().getPessoaFisica().getId()));
					
					listaConsultores.add(c.getRelacionamento());
				}
				
			}
			carregaCoordenadoresArea(objView);
			return redirect(VISUALIZAR);
		}
		
		return null;
	}
	
	@Override
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		if (!mapaAbas.containsKey(abaDestino)) 
			return null;
		
		if (!validarAba(abaOrigem))
			return null;
		
		if (mapaAbas.containsKey(abaOrigem))
			mapaAbas.get(abaOrigem).setHabilitada(true);
		
		carregarDadosAba(abaOrigem);

		if (abaDestino == 2 && ValidatorUtil.isEmpty(obj.getModalidadeSAE().getId()) && isAlterar() && ValidatorUtil.isNotEmpty(obj.getEventoSAE())) {
				addMensagemAviso("O evento '" + obj.getEventoSAE().getNmEvento().toUpperCase() + "', selecionado para esta clientela, "
						+ "foi desassociado no SAE para a modalidade (Tipo de Comissão) correspondente a este tipo de clientela.");
		}
		mapaAbas.get(abaDestino).setHabilitada(false);		
		return redirect(mapaAbas.get(abaDestino).getPagina());
	}

	private boolean validarAba(int abaOrigem) {
		
		if (abaOrigem == 1)
			return validaDadosAgenda();
		
		if (abaOrigem == 2)
			return validaClientela();
		
		return true;
	}
	
	/**
	 * Verifica se os dados gerais obrigatórios da agenda/clientela foram preenchidos
	 * 
	 * @return
	 */
	private boolean validaDadosAgenda(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getPeriodoAvaliacao(), "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(obj.getEtapaAvaliacao(), "Etapa de Avaliação", erros);
		ValidatorUtil.validateRequired(obj.getAreaAvaliacao(), "Área de Avaliação", erros);
		ValidatorUtil.validateCampoDate(obj.getDataInicial(), "Data Inicial", erros);
		ValidatorUtil.validateCampoDate(obj.getDataFinal(), "Data Final", erros);
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), true, "Período", erros);
		ValidatorUtil.validateRequired(horaInicio, "Hora de Início", erros);
		ValidatorUtil.validateRequired(horaFim, "Hora de Fim", erros);
		//30/09/21 - Comentado para atender redmine 
		//ValidatorUtil.validateCampoHoraMinuto("Hora de Início", horaInicio, erros);
		//ValidatorUtil.validateCampoHoraMinuto("Hora de Fim", horaFim, erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		Date horaInicial = null;
		Date horaFinal = null;
		String pattern = "HH:mm";
		DateFormat sdf = new SimpleDateFormat(pattern);
		sdf.setLenient(false);



		if(!ValidatorUtil.isEmpty(horaInicio)) {
			try {
				horaInicial = sdf.parse(this.horaInicio);   //CalendarUtil.setHoraMinutos(new Date(), horaInicio);
			} catch (ParseException e) {
				erros.addErro("Horas e/ou minutos em formato inválido. Exemplo de formato válido: 00:00.");
			}
		}
		if(!ValidatorUtil.isEmpty(horaFim)) {
			try {
				horaFinal = sdf.parse(horaFim);//CalendarUtil.setHoraMinutos(new Date(), horaFim);
			} catch (ParseException e) {
				erros.addErro("Horas e/ou minutos em formato inválido. Exemplo de formato válido: 23:59.");
			}
		}
		
		//Caso as horas estejam preenchidas, converte e compara a hora inicial com a final.
		if(!ValidatorUtil.isEmpty(horaInicial)&&!ValidatorUtil.isEmpty(horaFinal)){
			if(CalendarUtil.equals(obj.getDataInicial(), obj.getDataFinal(), true) && horaInicial.after(horaFinal))
				erros.addErro("Hora final deve ser posterior à hora inicial.");
		}
		
		if (!programaCriterioMarcados.containsValue(Boolean.TRUE) 
				&& !programaExcecaoMarcados.containsValue(Boolean.TRUE) 
				&& !programaAssociadosMarcados.containsValue(Boolean.TRUE))
			erros.addErro("Não foram selecionados programas para constituir a clientela.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	/**
	 * Verifica se os dados da comissão obrigatórios da agenda/clientela foram preenchidos
	 * 
	 * @return
	 */
	private boolean validaClientela(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getModalidadeSAE().getId(), "Tipo da Comissão", erros);
		ValidatorUtil.validateRequired(obj.getIdEventoSAE(), "Evento Associado", erros);
		
		if (listaConsultores.isEmpty()){
			erros.addErro("Não existem Consultores relacionadas aos dados informados.");
		}else{
			boolean existe = false;
			for(RelacionamentoPessoa rel : listaConsultores){
				if(rel.isSelecionado()){
					existe=true;
					break;
				}
			}
			
			if(!existe)
				erros.addErro("É necessário selecionar pelo menos um consultor.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	private void carregarDadosAba(int abaOrigem) throws DAOException {
		if (abaOrigem == 1)
			carregarDadosGeraisClientela();
		
		if (abaOrigem == 2)
			carregarDadosComissao();
		
	}

	private void carregarDadosComissao() throws DAOException {
			obj.setModalidadeSAE(daoSAE.findModalidadeSAEByModalidadesSAE(obj.getModalidadeSAE().getId()));
			obj.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(obj.getIdEventoSAE()));
			obj.getPeriodoAvaliacao().setCalendarioEventos(getDao(PeriodoAvaliacaoDao.class).findCalendarios(obj.getPeriodoAvaliacao().getId()));
	}

	private void carregarDadosGeraisClientela() {
		obj.setPeriodoAvaliacao(getDao(PeriodoAvaliacaoDao.class).findById(obj.getPeriodoAvaliacao().getId()));
		obj.setEtapaAvaliacao(getDao(EtapaAvaliacaoDao.class).findEtapaByIdEtapa(obj.getEtapaAvaliacao().getId()));
		obj.setAreaAvaliacao(getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(obj.getAreaAvaliacao().getId()));
		if (ValidatorUtil.isNotEmpty(obj.getModalidade()))
			obj.setModalidade(getGenericDao().findByPrimaryKey(obj.getModalidade()));
		else
			obj.setModalidade(new ProgramaModalidade());
		
		obj.setDataInicial(CalendarUtil.setHoraMinutos(obj.getDataInicial(), horaInicio));
		obj.setDataFinal(CalendarUtil.setHoraMinutos(obj.getDataFinal(), horaFim));
		
		listaProgramasCriterioSelecionados = new ArrayList<Programa>();
		for (Entry<Programa, Boolean> entry : programaCriterioMarcados.entrySet())
			if (entry.getValue())
				listaProgramasCriterioSelecionados.add(entry.getKey());
		
		listaProgramasExcecaoSelecionados = new ArrayList<Programa>();
		for (Entry<Programa, Boolean> entry : programaExcecaoMarcados.entrySet())
			if (entry.getValue())
				listaProgramasExcecaoSelecionados.add(entry.getKey());
		
		if (!listaProgramasAssociados.isEmpty())
			for (Entry<Programa, Boolean> entry : programaAssociadosMarcados.entrySet())
				if (entry.getValue())
					listaProgramasCriterioSelecionados.add(entry.getKey());
		
		recuperarCursosConceitos(listaProgramasCriterioSelecionados);
		recuperarCursosConceitos(listaProgramasExcecaoSelecionados);
		
		carregaCoordenadoresArea(obj);
	}

	/**
	 * carrega os dados dos coordenadores de área de acordo com o contexto de avaliação informado.
	 */
	private void carregaCoordenadoresArea(ContextoAvaliacao contexto) {
		coordenadorArea = getDao(CoordenacaoAreaDao.class).findByAreaAvaliacaoTipoPeriodo(contexto.getAreaAvaliacao().getId(), 
				CoordenacaoArea.TIPO_COORDENADOR, contexto.getDataInicial(), contexto.getDataFinal());
		
		coordenadorAdjunto = getDao(CoordenacaoAreaDao.class).findByAreaAvaliacaoTipoPeriodo(contexto.getAreaAvaliacao().getId(), 
				CoordenacaoArea.TIPO_ADJUNTO, contexto.getDataInicial(), contexto.getDataFinal());
		
		coordenadorAdjuntoProfissional = getDao(CoordenacaoAreaDao.class).findByAreaAvaliacaoTipoPeriodo(contexto.getAreaAvaliacao().getId(), 
				CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL, contexto.getDataInicial(), contexto.getDataFinal());
	}

	/**
	 * Operação utilizada no botão voltar durante cadastro/alteração da clientela
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String voltar(int abaAtual) throws Exception{
		
		return mudarAba(abaAtual, abaAtual-1);
	}

	@Override
	public boolean ultimaAba(int abaAtual) {
		return abaAtual == mapaAbas.lastKey();
	}

	/**
	 * Responsável por realizar o processo de cadastro/alteração de clientelas
	 * @throws Exception 
	 */
	public String finalizar() throws ArqException{
		
		if (!validaDadosAgenda() || !validaClientela())
			return null;
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		List<Programa> allProgramas = new ArrayList<Programa>();
		allProgramas.addAll(listaProgramasCriterioSelecionados);
		allProgramas.addAll(listaProgramasExcecaoSelecionados);
		
		processador.cadastrar(obj,allProgramas, listaConsultores);
		if (isAlterar())
			addMensagemInformacao("Clientela alterada com sucesso.");
		else
			addMensagemInformacao("Clientela cadastrada com sucesso.");
		
		finalizarConversacao();
		iniciarConversacao();
		return iniciarListagem();
	}
	
	/**
	 * Responsável por encaminhar o pedido de remoção de clientela com o objeto selecionado
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String remover(ContextoAvaliacao con) throws Exception{
		
		processador.remover(con);
		addMensagemInformacao("Clientela removida com sucesso!");
		
		return consultar();
	}
	
	public void selecionaPeriodo(){
		obj.inicializarDados();
		obj.setIdEventoSAE(null);
		obj.setEventoSAE(new EventoSAE());
		obj.setModalidadeSAE(new ModalidadeSAE());
		if (ValidatorUtil.isNotEmpty(obj.getPeriodoAvaliacao()))
			obj.getPeriodoAvaliacao().setCalendarioEventos(getDao(PeriodoAvaliacaoDao.class).findCalendarios(obj.getPeriodoAvaliacao().getId()));
		
		listaProgramasCriterio.clear();
		paginacaoProgramaCriterio.setPaginacao(new PaginacaoListagem(1));
		programaCriterioMarcados = new HashMap<Programa, Boolean>();
		setMarcarTodosCriterio(false);

		listaProgramasExcecao.clear();
		paginacaoProgramaExcecao.setPaginacao(new PaginacaoListagem(1));
		programaExcecaoMarcados = new HashMap<Programa, Boolean>();
		setMarcarTodosExcecao(false);
	}
	
	public void alterarAreaAvaliacao() throws DAOException{
		obj.setIdEventoSAE(null);
		obj.setEventoSAE(new EventoSAE());
		obj.setModalidadeSAE(new ModalidadeSAE());
		listarConsultoresRelacionados();
		aplicaCriterios(null);
	}
	
	public void alterarModalidade() throws DAOException{
		paginacaoProgramaCriterio.setPaginacao(new PaginacaoListagem(1));
		paginacaoProgramaExcecao.setPaginacao(new PaginacaoListagem(1));
		aplicaCriterios(null);
	}
	
	public void listarProgramasRelacionados() {
		listaProgramasCriterio.clear();
		paginacaoProgramaCriterio.setPaginacao(new PaginacaoListagem(1));
		programaCriterioMarcados = new HashMap<Programa, Boolean>();
		setMarcarTodosCriterio(false);

		listaProgramasExcecao.clear();
		paginacaoProgramaExcecao.setPaginacao(new PaginacaoListagem(1));
		programaExcecaoMarcados = new HashMap<Programa, Boolean>();
		setMarcarTodosExcecao(false);

		carregarProgramasCriterios();
	}

	public void aplicaCriterios(ActionEvent e){
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkTpSituacao)
			ValidatorUtil.validateRequired(situacaoProgramaAdicionadas, "Situação do Programa", lista);
		
		if (checkNotaAtual)
			ValidatorUtil.validateRequired(notaAtualAdicionadas, "Nota Atual", lista);
		
		if (checkNotaAvaliacao)
			ValidatorUtil.validateRequired(notaAvaliacaoAdicionadas, "Nota da Avaliação", lista);
		
		if (checkDataInicio) {
			ValidatorUtil.validateCampoDate(dataInicioCriterio, "Data de Início", lista);
			ValidatorUtil.validateRequired(operadorCriterio, "Data de Início (Operação de Comparação)", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagensErroAjax(lista, e.getComponent().getClientId());
			return;
		}
		
		listarProgramasRelacionados();
		if (checkAssociacao || checkDataInicio || checkTpSituacao || checkQntColeta || checkNotaAtual || checkNotaAvaliacao)
			carregarProgramasExcecao();
	}
	
	public void limpaCriterios(){
		checkAssociacao = false;
		checkDataInicio = false;
		checkTpSituacao = false;
		checkQntColeta = false;
		checkNotaAtual = false;
		checkNotaAvaliacao = false;
		tipoSituacaoCriterio = new TipoSituacao();
		situacaoProgramaAdicionadas = new ArrayList<TipoSituacao>();
		notaAtualAdicionadas = new ArrayList<String>();
		notaAvaliacaoAdicionadas = new ArrayList<String>();
		dataInicioCriterio = null;
		emAssociacaoCriterio = false;
		operadorCriterio = null;
		qntColeta = 0;
		
		listarProgramasRelacionados();
	}
	
	public void addSituacaoPrograma(ActionEvent e){
		
		if (ValidatorUtil.isEmpty(tipoSituacaoCriterio)){
			addMensagemErroAjax("Não foi encontrada situação para adicionar.", e.getComponent().getClientId());
			return;
		}
		
		if (situacaoProgramaAdicionadas.contains(tipoSituacaoCriterio)){
			addMensagemErroAjax("A situação já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		situacaoProgramaAdicionadas.add(getGenericDao().findByPrimaryKey(tipoSituacaoCriterio));
	}
	
	public void addNotaAtual(ActionEvent e) {
		if (notaAtualAdicionadas.contains(notaAtual)) {
			addMensagemErroAjax("A nota atual do programa já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		notaAtualAdicionadas.add(notaAtual);
	}
	
	public void addNotaAvaliacao(ActionEvent e) {
		if (notaAvaliacaoAdicionadas.contains(notaAvaliacao)) {
			addMensagemErroAjax("A nota da avaliação do programa já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		notaAvaliacaoAdicionadas.add(notaAvaliacao);
	}
	
	public void removeSituacaoAdicionada(ActionEvent e){
		
		if (!isExisteParametro("idSituacao")){
			addMensagemErroAjax("Não foi possível identificar a situação para remoção.", e.getComponent().getClientId());
			return;
		}
		
		TipoSituacao situacao = new TipoSituacao(getParameterLong("idSituacao"));
		if (!situacaoProgramaAdicionadas.contains(situacao)){
			addMensagemErroAjax("A situação selecionada não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		situacaoProgramaAdicionadas.remove(situacao);
	}
	
	public void removeNotaAtual(ActionEvent e) {
		if (!isExisteParametro("nAtualAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a nota atual para remoção.", e.getComponent().getClientId());
			return;
		}
		
		String notaAtualRemove = getParameter("nAtualAdicionada");
		if (!notaAtualAdicionadas.contains(notaAtualRemove)) {
			addMensagemErroAjax("A nota atual do programa não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		notaAtualAdicionadas.remove(notaAtualRemove);
	}
	
	public void removeNotaAvaliacao(ActionEvent e) {
		if (!isExisteParametro("nAvaliacaoAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a nota da avaliação para remoção.", e.getComponent().getClientId());
			return;
		}
		
		String notaAvaliacaoRemove = getParameter("nAvaliacaoAdicionada");
		if (!notaAvaliacaoAdicionadas.contains(notaAvaliacaoRemove)) {
			addMensagemErroAjax("A nota atual do programa não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		notaAvaliacaoAdicionadas.remove(notaAvaliacaoRemove);
	}
	
	public void carregarProgramasExcecao() {
		listaProgramasExcecao.clear();
		listaProgramasExcecao = daoPrograma.findProgramasByCriteriosAvaliacao(obj.getPeriodoAvaliacao().getId(), SucupiraUtil.getIdsObjetos(situacaoAvaliacaoPrograma), 
				obj.getAreaAvaliacao().getId(), ValidatorUtil.isNotEmpty(obj.getModalidade()) ? obj.getModalidade().getId() : 0, 
				checkTpSituacao ? SucupiraUtil.getIdsObjetos(situacaoProgramaAdicionadas) : null, checkDataInicio ? operadorCriterio : null, 
				checkDataInicio ? dataInicioCriterio : null, checkAssociacao ? emAssociacaoCriterio : null, true, considerarNaoAvaliados, 
				checkQntColeta ? operadorColeta : null, checkQntColeta ? qntColeta : null, checkNotaAtual ? notaAtualAdicionadas : null, checkNotaAvaliacao ? notaAvaliacaoAdicionadas : null, reconsideracaoCTC,
				paginacaoProgramaExcecao.getPaginacao());
		recuperarCursosConceitos(listaProgramasExcecao);
		recuperarColetaProgramas();
	}
	
	public void carregarProgramasCriterios() {
		listaProgramasCriterio.clear();
		listaProgramasCriterio = daoPrograma.findProgramasByCriteriosAvaliacao(obj.getPeriodoAvaliacao().getId(), SucupiraUtil.getIdsObjetos(situacaoAvaliacaoPrograma), 
				obj.getAreaAvaliacao().getId(), ValidatorUtil.isNotEmpty(obj.getModalidade()) ? obj.getModalidade().getId() : 0, 
				checkTpSituacao ? SucupiraUtil.getIdsObjetos(situacaoProgramaAdicionadas)  : null, checkDataInicio ? operadorCriterio : null, 
				checkDataInicio ? dataInicioCriterio : null, checkAssociacao ? emAssociacaoCriterio : null, false, considerarNaoAvaliados, 
				checkQntColeta ? operadorColeta : null,checkQntColeta ? qntColeta : null, checkNotaAtual ? notaAtualAdicionadas : null, checkNotaAvaliacao ? notaAvaliacaoAdicionadas : null, reconsideracaoCTC,
				paginacaoProgramaCriterio.getPaginacao());
		recuperarCursosConceitos(listaProgramasCriterio);
		recuperarColetaProgramas();
		
	}

	private void marcarProgramasSalvos() {
		programaAssociadosMarcados = new HashMap<Programa, Boolean>();
		for (EntidadeAvaliativaPrograma entidade : listaProgramasAssociados) 
			programaAssociadosMarcados.put(entidade.getPrograma(), Boolean.TRUE);
		
	}

	private void recuperarCursosConceitos(List<Programa> listaProgramas) {
		if(ValidatorUtil.isNotEmpty(listaProgramas)){
			List<Long> idsPrograma = SucupiraUtil.getIdsObjetos(listaProgramas);
			Map<Programa, List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByPrograma(idsPrograma);
			for(Programa p : listaProgramas){
				p.setCursos(mapaProgramaCurso.get(p));
			}
		}
	}

	private void recuperarCursosConceitosEntidade(List<EntidadeAvaliativaPrograma> listaEntidades) {
		if(ValidatorUtil.isNotEmpty(listaEntidades)){
			List<Long> idsPrograma = SucupiraUtil.getIdsObjetos(listaEntidades,"programa.id");
			Map<Programa, List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByPrograma(idsPrograma);
			for(EntidadeAvaliativaPrograma entidade : listaEntidades){
				entidade.getPrograma().setCursos(mapaProgramaCurso.get(entidade.getPrograma()));
			}
		}
	}
	
	private void recuperarColetaProgramas(){
		List<Long> listaProgramas = new ArrayList<Long>();
		mapaColetaCalendario = new HashMap<Programa, Map<CalendarioEvento,Long>>();
		
		if (!listaProgramasCriterio.isEmpty())
			listaProgramas.addAll(SucupiraUtil.getIdsObjetos(listaProgramasCriterio));
		if (!listaProgramasExcecao.isEmpty())
			listaProgramas.addAll(SucupiraUtil.getIdsObjetos(listaProgramasExcecao));
		if (!listaProgramasAssociados.isEmpty())
			listaProgramas.addAll(SucupiraUtil.getIdsObjetos(listaProgramasAssociados,"programa.id"));
		
		if (!listaProgramas.isEmpty()){
			List<Long> idCalendarios = SucupiraUtil.getIdsObjetos(obj.getPeriodoAvaliacao().getCalendarioEventos());
			mapaColetaCalendario = getDao(EnvioColetaDao.class).findIdEnvioHomologadoAgrupadoPorProgramaCalendario(listaProgramas, idCalendarios);
		}
	}
	
	public void listarConsultoresRelacionados() throws DAOException {
		if(ValidatorUtil.isNotEmpty(obj.getIdEventoSAE())){
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			
			carregarConsultoresClientela();
			carregarConsultoresEventoSAE();
		}else
			listaConsultores = new ArrayList<RelacionamentoPessoa>();

	}

	private void carregarConsultoresEventoSAE() throws DAOException {
		List<PessoaFisica> consultoresSae = daoSAE.findConsultoresByIdEvento(obj.getIdEventoSAE());
		
		List<RelacionamentoPessoa> listaConsultoresSae = new ArrayList<RelacionamentoPessoa>();
		if (ValidatorUtil.isNotEmpty(consultoresSae))
			listaConsultoresSae = getDao(RelacionamentoPessoaDao.class)
				.findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),
						TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
		
		for(RelacionamentoPessoa r : listaConsultoresSae){
			if(!listaConsultores.contains(r))
				listaConsultores.add(r);
		}
	}

	private void carregarConsultoresClientela() {
		List<ContextoRelacionamento> consultoresClientela = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(obj.getId());
		if (!consultoresClientela.isEmpty()){
			List<Long> lista = new ArrayList<Long>();
			for(ContextoRelacionamento cr : consultoresClientela)
				lista.add(cr.getRelacionamento().getSubPapel().getPessoa().getId());
			
			Map<Long, IdentificadorRegistrado> mapaIdentificador = getDao(IdentificadorRegistradoDao.class)
					.findIdentificadorByPessoaTipoDocumento(lista, TipoIdentificadorRegistrado.CPF);
			
			for(ContextoRelacionamento c : consultoresClientela){
				if (mapaIdentificador.containsKey(c.getRelacionamento().getPessoaFisica().getId()))
					c.getRelacionamento().getPessoaFisica().setIdentificadorRegistrado(mapaIdentificador.get(c.getRelacionamento().getPessoaFisica().getId()));
				
				listaConsultores.add(c.getRelacionamento());
			}
		}
	}
	
	public void selecionarTodosCriterio() {
		List<Programa> programas = daoPrograma.findProgramasByCriteriosAvaliacao(obj.getPeriodoAvaliacao().getId(), SucupiraUtil.getIdsObjetos(situacaoAvaliacaoPrograma), obj.getAreaAvaliacao().getId(), 
				ValidatorUtil.isNotEmpty(obj.getModalidade()) ? obj.getModalidade().getId() : 0, checkTpSituacao ? SucupiraUtil.getIdsObjetos(situacaoProgramaAdicionadas)  : null, 
				checkDataInicio ? operadorCriterio : null, checkDataInicio ? dataInicioCriterio : null, 
				checkAssociacao ? emAssociacaoCriterio : null, false, considerarNaoAvaliados, 
				checkQntColeta ? operadorColeta : null,checkQntColeta ? qntColeta : null, checkNotaAtual ? notaAtualAdicionadas : null, checkNotaAvaliacao ? notaAvaliacaoAdicionadas : null, reconsideracaoCTC, null);
		for (Programa ppg : programas)
			programaCriterioMarcados.put(ppg, marcarTodosCriterio);
	}
	
	public void selecionarTodosExcecao() {
		for (Programa ppg : listaProgramasExcecao)
			programaExcecaoMarcados.put(ppg, marcarTodosExcecao);
	}
	
	public void selecionarTodosAssociados() {
		programaAssociadosMarcados = new HashMap<Programa, Boolean>();
		for (EntidadeAvaliativaPrograma entidade : listaProgramasAssociados) {
			if (!entidade.isAtivo())
				programaAssociadosMarcados.put(entidade.getPrograma(), Boolean.TRUE);
			else
				programaAssociadosMarcados.put(entidade.getPrograma(), marcarTodosAssociadas);
		}
	}
	
	public void alterarTipoComissao() throws DAOException{
		obj.setIdEventoSAE(null);
		listarConsultoresRelacionados();
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área  para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorArea(long idPessoa){

		return ValidatorUtil.isNotEmpty(coordenadorArea) && coordenadorArea.getRelacionamentoPessoa().getSubPapel().getPessoa().getId() == idPessoa;

	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto 
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjunto(long idPessoa){

		return ValidatorUtil.isNotEmpty(coordenadorAdjunto) && coordenadorAdjunto.getRelacionamentoPessoa().getSubPapel().getPessoa().getId() == idPessoa;

	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto profissional
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjuntoProfissional(long idPessoa){

		return ValidatorUtil.isNotEmpty(coordenadorAdjuntoProfissional) && coordenadorAdjuntoProfissional.getRelacionamentoPessoa().getSubPapel().getPessoa().getId() == idPessoa;

	}
	
	private List<Long> getTiposComissaoPorEtapa(EtapaAvaliacao etapa) {
		return SucupiraUtil.getIdsObjetos(AgendaClientelaHelper.getTipoComissaoClientelaProgramaByTipoEtapa(etapa.getTipoEtapa()), "id");
	}
	
	/**
	 * Método que retorna a situação possivel para alteração da proposta em uma clientela
	 * 
	 * @param p
	 * @return
	 */
	private long getSituacaoAlteracao(){

		if(tipoEtapa.isAvaliacao())
			return TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO;
		if(tipoEtapa.isHomologacaoCTC() && faseEtapa.isAnalise())
			return TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC;
		if(tipoEtapa.isHomologacaoCTC() && faseEtapa.isReconsideracao())
			return TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO;
		if(tipoEtapa.isReconsideracao())
			return TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO;

		return 0;
	}
	
	public boolean permiteAlterar(ContextoAvaliacao contexto){
		if (possivelAlterar.containsKey(contexto))
			return possivelAlterar.get(contexto);
		
		return true;
	}
	
	public boolean permiteRemover(ContextoAvaliacao contexto){
		if (possivelRemover.containsKey(contexto))
			return possivelRemover.get(contexto);
		
		return true;
	}
	
	/**
	 * Método que retorna o número de consultores associadas a clientela
	 * 
	 * @return
	 */
	public int getQtdConsultoresAssociadas(){
		int qnt = 0;
		
		for (RelacionamentoPessoa consultor : listaConsultores)
			if (consultor.isSelecionado())
				qnt++;
		
		return qnt;
	}
	
	public Collection<SelectItem> getQuantidadesColeta(){
		
		List<SelectItem> qnts = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getPeriodoAvaliacao())) {
			if(obj.getPeriodoAvaliacao().getCalendarioEventos() != null) {
				for (int i = 0 ; i <= obj.getPeriodoAvaliacao().getCalendarioEventos().size(); i++)
					qnts.add(new SelectItem(i, String.valueOf(i)));
				}
			}
		
		return qnts;
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação para cursos novos
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws ConfiguracaoAmbienteException{
		
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(tipoAvaliacao.getId(), 
				tipoEtapa.getId(), faseEtapa.getId()), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação para o período selecionado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws DAOException{
		
		List<EtapaAvaliacao> etapas = new ArrayList<EtapaAvaliacao>();
		if (tipoEtapa.isHomologacaoCTC())
			etapas = getDao(EtapaAvaliacaoDao.class).findEtapaByPeriodoTipoEtapaFase(obj.getPeriodoAvaliacao().getId(), tipoEtapa.getId(), faseEtapa.getId());
		else 
			etapas = getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(tipoAvaliacao.getId(), obj.getPeriodoAvaliacao().getId(), tipoEtapa.getId());
		
		return toSelectItens(etapas, "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação para o período selecionado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapas() throws DAOException{
		
		List<EtapaAvaliacao> etapas = new ArrayList<EtapaAvaliacao>();
		if (tipoEtapa.isHomologacaoCTC())
			etapas = getDao(EtapaAvaliacaoDao.class).findEtapaByPeriodoTipoEtapaFase(periodo.getId(), tipoEtapa.getId(), faseEtapa.getId());
		else 
			etapas = getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(tipoAvaliacao.getId(), periodo.getId(), tipoEtapa.getId());
		
		return toSelectItens(etapas, "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as modalidades de programa disponíveis
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws DAOException{
		List<ProgramaModalidade> modalidades = getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC");
		
		ProgramaModalidade mod = new ProgramaModalidade();
		mod.setId(-1);
		mod.setNome("AMBAS");
		modalidades.add(mod);
			
		return toSelectItens(modalidades, "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as modalidades de programa disponíveis
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesCadastro() throws DAOException{
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de etapas de avaliação disponivéis para 
	 * cursos novos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public Collection<SelectItem> getTiposComissao() throws DAOException {
		return toSelectItens(daoSAE.findModalidadeSAEByMoodalidadesSAE(getTiposComissaoPorEtapa(obj.getEtapaAvaliacao())), "id", "nmModalidade");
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
		List<EventoSAE> eventos = new ArrayList<EventoSAE>();
		
		if (ValidatorUtil.isNotEmpty(obj.getModalidadeSAE().getId())){
			if(obj.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC())
				eventos.addAll(daoSAE.findEventosCTC(alterar ? false : true));
			else
				eventos.addAll(daoSAE.findEvetosSAEByAreaAvaliacaoTipoComissao(obj.getAreaAvaliacao().getId(), 
						obj.getModalidadeSAE().getId(), alterar ? false : true));
		}
		return toSelectItens(eventos, "id", "nmEvento");
	}
	
	public Collection<SelectItem> getOperadoresComparacao(){
		return toSelectItens(Arrays.asList(OperadorComparacao.values()), "titulo");
	}
	
	/**
	 * Retorna os valores possíveis para conceito do programa
	 * 
	 * @return
	 */
	public List<SelectItem> getComboCursoConceito() {
		return CursoConceito.getAllComboCursoConceito();
	}
	
	public void atualizarComissao() throws DAOException {
		if(ValidatorUtil.isNotEmpty(obj.getIdEventoSAE())) {
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			carregarConsultoresEventoSAE();
		} else
			listaConsultores = new ArrayList<RelacionamentoPessoa>();		
	}
	
	public SubtipoEtapa getFaseEtapa() {
		return faseEtapa;
	}

	public void setFaseEtapa(SubtipoEtapa faseEtapa) {
		this.faseEtapa = faseEtapa;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}

	public List<ContextoAvaliacao> getListaContextoAvaliacao() {
		return listaContextoAvaliacao;
	}

	public void setListaContextoAvaliacao(
			List<ContextoAvaliacao> listaContextoAvaliacao) {
		this.listaContextoAvaliacao = listaContextoAvaliacao;
	}

	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public boolean isCheckPeriodoAvaliacao() {
		return checkPeriodoAvaliacao;
	}

	public void setCheckPeriodoAvaliacao(boolean checkPeriodoAvaliacao) {
		this.checkPeriodoAvaliacao = checkPeriodoAvaliacao;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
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

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public String getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(String horaInicio) {
		this.horaInicio = horaInicio;
	}

	public String getHoraFim() {
		return horaFim;
	}

	public void setHoraFim(String horaFim) {
		this.horaFim = horaFim;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public String getTituloClientela() {
		return tituloClientela;
	}

	public void setTituloClientela(String tituloClientela) {
		this.tituloClientela = tituloClientela;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public List<Programa> getListaProgramasCriterio() {
		return listaProgramasCriterio;
	}

	public void setListaProgramasCriterio(List<Programa> listaProgramasCriterio) {
		this.listaProgramasCriterio = listaProgramasCriterio;
	}

	public List<Programa> getListaProgramasExcecao() {
		return listaProgramasExcecao;
	}

	public void setListaProgramasExcecao(List<Programa> listaProgramasExcecao) {
		this.listaProgramasExcecao = listaProgramasExcecao;
	}

	public ControladorPaginacaoListagem getPaginacaoProgramaCriterio() {
		return paginacaoProgramaCriterio;
	}

	public void setPaginacaoProgramaCriterio(
			ControladorPaginacaoListagem paginacaoProgramaCriterio) {
		this.paginacaoProgramaCriterio = paginacaoProgramaCriterio;
	}

	public ControladorPaginacaoListagem getPaginacaoProgramaExcecao() {
		return paginacaoProgramaExcecao;
	}

	public void setPaginacaoProgramaExcecao(
			ControladorPaginacaoListagem paginacaoProgramaExcecao) {
		this.paginacaoProgramaExcecao = paginacaoProgramaExcecao;
	}

	public boolean isMarcarTodosCriterio() {
		return marcarTodosCriterio;
	}

	public void setMarcarTodosCriterio(boolean marcarTodosCriterio) {
		this.marcarTodosCriterio = marcarTodosCriterio;
	}

	public boolean isMarcarTodosExcecao() {
		return marcarTodosExcecao;
	}

	public void setMarcarTodosExcecao(boolean marcarTodosExcecao) {
		this.marcarTodosExcecao = marcarTodosExcecao;
	}

	public Map<Programa, Boolean> getProgramaCriterioMarcados() {
		return programaCriterioMarcados;
	}

	public void setProgramaCriterioMarcados(
			Map<Programa, Boolean> programaCriterioMarcados) {
		this.programaCriterioMarcados = programaCriterioMarcados;
	}

	public Map<Programa, Boolean> getProgramaExcecaoMarcados() {
		return programaExcecaoMarcados;
	}

	public void setProgramaExcecaoMarcados(
			Map<Programa, Boolean> programaExcecaoMarcados) {
		this.programaExcecaoMarcados = programaExcecaoMarcados;
	}

	public List<Programa> getListaProgramasCriterioSelecionados() {
		return listaProgramasCriterioSelecionados;
	}

	public void setListaProgramasCriterioSelecionados(
			List<Programa> listaProgramasCriterioSelecionados) {
		this.listaProgramasCriterioSelecionados = listaProgramasCriterioSelecionados;
	}

	public List<Programa> getListaProgramasExcecaoSelecionados() {
		return listaProgramasExcecaoSelecionados;
	}

	public void setListaProgramasExcecaoSelecionados(
			List<Programa> listaProgramasExcecaoSelecionados) {
		this.listaProgramasExcecaoSelecionados = listaProgramasExcecaoSelecionados;
	}

	public List<EntidadeAvaliativaPrograma> getListaProgramasAssociados() {
		return listaProgramasAssociados;
	}

	public void setListaProgramasAssociados(
			List<EntidadeAvaliativaPrograma> listaProgramasAssociados) {
		this.listaProgramasAssociados = listaProgramasAssociados;
	}

	public TipoSituacao getTipoSituacaoCriterio() {
		return tipoSituacaoCriterio;
	}

	public void setTipoSituacaoCriterio(TipoSituacao tipoSituacaoCriterio) {
		this.tipoSituacaoCriterio = tipoSituacaoCriterio;
	}

	public OperadorComparacao getOperadorCriterio() {
		return operadorCriterio;
	}

	public void setOperadorCriterio(OperadorComparacao operadorCriterio) {
		this.operadorCriterio = operadorCriterio;
	}

	public Date getDataInicioCriterio() {
		return dataInicioCriterio;
	}

	public void setDataInicioCriterio(Date dataInicioCriterio) {
		this.dataInicioCriterio = dataInicioCriterio;
	}

	public Boolean getEmAssociacaoCriterio() {
		return emAssociacaoCriterio;
	}

	public void setEmAssociacaoCriterio(Boolean emAssociacaoCriterio) {
		this.emAssociacaoCriterio = emAssociacaoCriterio;
	}

	public boolean isCheckTpSituacao() {
		return checkTpSituacao;
	}

	public void setCheckTpSituacao(boolean checkTpSituacao) {
		this.checkTpSituacao = checkTpSituacao;
	}

	public boolean isCheckAssociacao() {
		return checkAssociacao;
	}

	public void setCheckAssociacao(boolean checkAssociacao) {
		this.checkAssociacao = checkAssociacao;
	}

	public boolean isCheckDataInicio() {
		return checkDataInicio;
	}

	public void setCheckDataInicio(boolean checkDataInicio) {
		this.checkDataInicio = checkDataInicio;
	}

	public List<TipoSituacao> getSituacaoProgramaAdicionadas() {
		return situacaoProgramaAdicionadas;
	}

	public void setSituacaoProgramaAdicionadas(
			List<TipoSituacao> situacaoProgramaAdicionadas) {
		this.situacaoProgramaAdicionadas = situacaoProgramaAdicionadas;
	}

	public void setEmAssociacaoCriterio(boolean emAssociacaoCriterio) {
		this.emAssociacaoCriterio = emAssociacaoCriterio;
	}
	
	public List<TipoSituacaoAvaliacaoPrograma> getSituacaoAvaliacaoPrograma() {
		return situacaoAvaliacaoPrograma;
	}

	public void setSituacaoAvaliacaoPrograma(
			List<TipoSituacaoAvaliacaoPrograma> situacaoAvaliacaoPrograma) {
		this.situacaoAvaliacaoPrograma = situacaoAvaliacaoPrograma;
	}

	public boolean isMarcarTodosAssociadas() {
		return marcarTodosAssociadas;
	}

	public void setMarcarTodosAssociadas(boolean marcarTodosAssociadas) {
		this.marcarTodosAssociadas = marcarTodosAssociadas;
	}

	public Map<Programa, Boolean> getProgramaAssociadosMarcados() {
		return programaAssociadosMarcados;
	}

	public void setProgramaAssociadosMarcados(
			Map<Programa, Boolean> programaAssociadosMarcados) {
		this.programaAssociadosMarcados = programaAssociadosMarcados;
	}

	public Map<Programa, Map<CalendarioEvento, Long>> getMapaColetaCalendario() {
		return mapaColetaCalendario;
	}

	public void setMapaColetaCalendario(
			Map<Programa, Map<CalendarioEvento, Long>> mapaColetaCalendario) {
		this.mapaColetaCalendario = mapaColetaCalendario;
	}

	public int getQntColeta() {
		return qntColeta;
	}

	public void setQntColeta(int qntColeta) {
		this.qntColeta = qntColeta;
	}

	public boolean isCheckQntColeta() {
		return checkQntColeta;
	}

	public void setCheckQntColeta(boolean checkQntColeta) {
		this.checkQntColeta = checkQntColeta;
	}

	public OperadorComparacao getOperadorColeta() {
		return operadorColeta;
	}

	public void setOperadorColeta(OperadorComparacao operadorColeta) {
		this.operadorColeta = operadorColeta;
	}

	public List<String> getNotaAtualAdicionadas() {
		return notaAtualAdicionadas;
	}

	public void setNotaAtualAdicionadas(List<String> notaAtualAdicionadas) {
		this.notaAtualAdicionadas = notaAtualAdicionadas;
	}

	public List<String> getNotaAvaliacaoAdicionadas() {
		return notaAvaliacaoAdicionadas;
	}

	public void setNotaAvaliacaoAdicionadas(List<String> notaAvaliacaoAdicionadas) {
		this.notaAvaliacaoAdicionadas = notaAvaliacaoAdicionadas;
	}

	public String getNotaAtual() {
		return notaAtual;
	}

	public void setNotaAtual(String notaAtual) {
		this.notaAtual = notaAtual;
	}

	public String getNotaAvaliacao() {
		return notaAvaliacao;
	}

	public void setNotaAvaliacao(String notaAvaliacao) {
		this.notaAvaliacao = notaAvaliacao;
	}

	public boolean isCheckNotaAtual() {
		return checkNotaAtual;
	}

	public void setCheckNotaAtual(boolean checkNotaAtual) {
		this.checkNotaAtual = checkNotaAtual;
	}

	public boolean isCheckNotaAvaliacao() {
		return checkNotaAvaliacao;
	}

	public void setCheckNotaAvaliacao(boolean checkNotaAvaliacao) {
		this.checkNotaAvaliacao = checkNotaAvaliacao;
	}

	public boolean isReconsideracaoCTC() {
		return reconsideracaoCTC;
	}

	public void setReconsideracaoCTC(boolean reconsideracaoCTC) {
		this.reconsideracaoCTC = reconsideracaoCTC;
	}

	@Override
	public String salvar(int abaAtual) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
