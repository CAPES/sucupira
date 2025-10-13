package br.gov.capes.sucupira.avaliacao.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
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
import br.gov.capes.sucupira.avaliacao.dao.AcessoPropostasMinterDinterCoordAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoPropostasMinterDinterCoordArea;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAcessoPropostasMinterDinterCoordArea;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.jsf.ConsultadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.jsf.ConsultadorPropostaMinterDinterMBean;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Entidade que representa o acesso do coordenador de área as propostas de Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class AcessoPropostasMinterDinterCoordAreaMBean extends SucupiraMBean<PropostaMinterDinter> implements ConsultadorMinterDinter {

	private static final String TRANSACAO = "cursosNovos_acessoPropostasCoordArea_gerenciar";
	
	private final static String CONSULTA_AREAS = "/gestao_minter_dinter/permissaoCoordArea/consultaAreaAvaliacao";
	
	private final static String CONSULTA_PROPOSTAS = "/gestao_minter_dinter/permissaoCoordArea/consultaPropostasArea";
	
	private final static String CONSULTA_EVENTO_SAE = "/gestao_minter_dinter/permissaoCoordArea/consultaEventosSAE";
	
	private final static String FORM = "/gestao_minter_dinter/permissaoCoordArea/formPermissaoCoordArea.xhtml";
	
	/** Responsável pelas validações de regra de negócio de acesso do coordenador de área */
	@EJB
	private ProcessadorAcessoPropostasMinterDinterCoordArea processador;
	
	/** Responsável pelas operações do consultador associado a proposta Minter/Dinter */
	@Inject
	private ConsultadorPropostaMinterDinterMBean consultador;
	
	/** Indica se a consulta é pela área de avaliação */
	private boolean checkAreaAvaliacao;
	
	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa o tipo de etapa da área de avaliação */
	private TipoEtapa tipoEtapa;
	
	/** Indica as áreas de avaliação encontradas na consulta */
	private List<AreaAvaliacao> areas;
	
	/** Indica a área de avaliação que foi selecionada para permitir o acesso */
	private AreaAvaliacao areaSelecionada;
	
	/** Indica a data inicial de acesso do coordenador de área */
	private Date dataInicial;
	
	/** Indica a data final de acesso do coordenador de área */
	private Date dataFinal;
	
	/** Indica o nome do coordenador de área de avaliação da área selecionada */
	private String nomeCoordenadorArea;
	
	/** Responsável por armazenar as propostas que foram marcadas no procedimento de 
	 * cadastro da clientela */
	private Map<PropostaMinterDinter, Boolean> checkedPropostas;
	
	/** Indica as propostas de uma área de avaliação */
	private Map<InstituicaoEnsino, List<PropostaMinterDinter>> propostas;
	
	/** Indica que todas as propostas devem ser marcadas, caso seja true */
	private boolean marcarTodas;
	
	/** Indica qual tipo de acesso será manipulado: coordenador ou comissão. */
	private long tipoAcesso;
	
	/** Indica o título da área de avaliação */
	private String titulo;
	
	private long tipoComissao;
	
	private EventoSAE eventoSAE;
	
	private List<EventoSAE> listaEventoSAE;
	
	private List<RelacionamentoPessoa> listaConsultores;
	
	private long[] etapasDisponiveis;
	
	/**
	 * Construtor padrão
	 */
	public AcessoPropostasMinterDinterCoordAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaMinterDinter();
		
		checkAreaAvaliacao = false;
		areaAvaliacao = new AreaAvaliacao();
		tipoEtapa = new TipoEtapa();
		areas = new ArrayList<AreaAvaliacao>();
				
		dataInicial = null;
		dataFinal = null;
		nomeCoordenadorArea = null;
		
		marcarTodas = false;
		checkedPropostas = new HashMap<PropostaMinterDinter, Boolean>();
		
		tipoComissao = 0;
		eventoSAE = new EventoSAE();
		listaEventoSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
	}
	
	/**
	 * Responsável por iniciar o caso de uso de permissão do coordenador de área
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String iniciarAcessoCoordenador() throws DAOException{
		reset();
		titulo = "Manutenção do Acesso às Propostas para Coordenador de Área";
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		etapasDisponiveis = new long[]{TipoEtapa.AVALIACAO, TipoEtapa.RECONSIDERACAO};
		List<TipoEtapa> listaEtapas = getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		if (ValidatorUtil.isNotEmpty(listaEtapas))
			tipoEtapa.setId(listaEtapas.get(0).getId());
		return consultarAreas();
	}
	
	/**
	 * Responsável por iniciar o caso de uso de permissão da comissão
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String iniciarAcessoComissao() throws DAOException{
		reset();
		titulo = "Manutenção do Acesso às Propostas para a Comissão";
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		etapasDisponiveis = new long[]{TipoEtapa.AVALIACAO, TipoEtapa.RECONSIDERACAO};
		List<TipoEtapa> listaEtapas = getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		if (ValidatorUtil.isNotEmpty(listaEtapas))
			tipoEtapa.setId(listaEtapas.get(0).getId());
		return consultarAreas();
	}
	
	/**
	 * Responsável por inicializar todos os filtros da consulta
	 * @throws DAOException 
	 * 
	 * @throws Exception 
	 */
	private void inicializarFiltrosConsulta() throws DAOException{
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setPaginarConsulta(false);
		consultador.setExibirAvaliacao(false);
		
		if(isCoordenadorArea()){
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				consultador.setCheckAreaAvaliacao(true);
				consultador.setDisabledAreaAvaliacao(true);
			}
		}
		
		List<TipoSituacaoProjeto> tipos = new ArrayList<TipoSituacaoProjeto>();
		
		if(tipoEtapa.isAvaliacao()){
			
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.ENVIADA, TipoSituacaoProjeto.ENVIADA_DESC));
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR, TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR_DESC));
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE, TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_DESC));
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS, TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC));
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO, TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO_DESC));
		}else if (tipoEtapa.isReconsideracao()) {
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			tipos.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO, TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC));

		}
		
		if(isCoordenadorArea()){
			if(getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				consultador.setAreas(getUsuarioLogado().getCoordenadorArea().getAreas());
				setAreas(CollectionUtil.toList(getUsuarioLogado().getCoordenadorArea().getAreas()));
			}else{
				consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				consultador.getAreas().add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			}
			    
		}
		else if(isConsultorArea()){
			consultador.setAreas(getUsuarioLogado().getConsultor().getAreasAvaliacao());
			setAreas(CollectionUtil.toList(getUsuarioLogado().getConsultor().getAreasAvaliacao()));
			if(consultador.getAreas().size() == 1){
				consultador.setCheckAreaAvaliacao(true);
				consultador.setDisabledAreaAvaliacao(true);
				consultador.setAreaAvaliacao(consultador.getAreas().iterator().next());
			}
		}
		else{
			consultador.setAreaAvaliacao(areaSelecionada);
			consultador.setCheckAreaAvaliacao(true);
			consultador.setDisabledAreaAvaliacao(true);
			Collections.sort(tipos);
			consultador.setSituacoes(tipos);
		}
		
		
	}
	
	@Override
	public String iniciarConsulta() throws DAOException, SQLException, NegocioException {
		inicializarFiltrosConsulta();
		
		try {
			consultador.consultar();
		} catch (ConfiguracaoAmbienteException e) {
			e.printStackTrace();
		}
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	@Override
	public void recuperarDadosProposta() throws DAOException {
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		return null;
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultarAreas() throws DAOException{
		checkTransacao(TRANSACAO);
		
		Long idAreaAvaliacao = null;
		
		erros = new ListaMensagens();
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros);
			idAreaAvaliacao = areaAvaliacao.getId();
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(ValidatorUtil.isNotEmpty(tipoEtapa.getId()))
			areas = getDao(AreaAvaliacaoDao.class).findVinculadasProposta(idAreaAvaliacao, true, getSituacoesPropostaAcesso());
		
		if(ValidatorUtil.isEmpty(areas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Responsável por selecionar uma área de avaliação para dar permissão às propostas pro 
	 * coordenador
	 * 
	 * @param area
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao area) throws Exception{
		if(!validate())
			return null;
		
		areaSelecionada = getGenericDao().findByPrimaryKey(area);
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		
		iniciarConsulta();
		
		if(consultador.getMapaPropostas().isEmpty())
			return consultarAreas();
		
		nomeCoordenadorArea = getDao(CoordenacaoAreaDao.class).findNomeByArea(areaSelecionada.getId());
		
		List<PropostaMinterDinter> propostas = new ArrayList<PropostaMinterDinter>();
		for(List<PropostaMinterDinter> lista : consultador.getMapaPropostas().values())
			propostas.addAll(lista);
		
		inicializaCheckedPropostas(propostas);
		
		List<Long> eventos = new ArrayList<Long>();
		if (isAcessoComissao())
			eventos = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), true),"id");
		
		Map<Long, AcessoPropostasMinterDinterCoordArea> mapaPermissoes = getDao(AcessoPropostasMinterDinterCoordAreaDao.class).findByAreaProposta(areaSelecionada.getId(), tipoEtapa.getId(), tipoAcesso, propostas,eventos);
		
		if(mapaPermissoes.isEmpty()){
			marcarTodas = true;
			for(PropostaMinterDinter prop : propostas)
				checkedPropostas.put(prop, true);
		}else{
			for(PropostaMinterDinter prop : propostas){
				if(mapaPermissoes.containsKey(prop.getId()))
					checkedPropostas.put(prop, true);
				else
					checkedPropostas.put(prop, false);
			}
		}
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	private void inicializaCheckedPropostas(List<PropostaMinterDinter> propostas){
		checkedPropostas = new HashMap<PropostaMinterDinter, Boolean>();
		for(PropostaMinterDinter prop : propostas)
			checkedPropostas.put(prop, false);
	}
	
	/**
	 * Retorna para a consulta de propostas
	 * 
	 * @return
	 */
	public String voltarPropostas(){
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String isCoordenadorArea(long idPessoa){

		if (ValidatorUtil.isNotEmpty(areaSelecionada.getAdjunto()) && areaSelecionada.getAdjunto().getId() == idPessoa)
			return " (Coordenador Adjunto de Programas Acadêmicos)";
		if (ValidatorUtil.isNotEmpty(areaSelecionada.getCoordenador()) && areaSelecionada.getCoordenador().getId() == idPessoa)
			return " (Coordenador de Área)";
		if (ValidatorUtil.isNotEmpty(areaSelecionada.getAdjuntoProfissional()) && areaSelecionada.getAdjuntoProfissional().getId() == idPessoa)
			return " (Coordenador Adjunto de Programas Profissionais)";
		
		return null;
		
	}
	
	/**
	 * Responsável por marcar as propostas que terão permissão de visualização
	 * 
	 * @param e
	 */
	public void marcarPropostas(ValueChangeEvent e){
		marcarTodas = (boolean) e.getNewValue();
		if (marcarTodas){
			for(List<PropostaMinterDinter> props : consultador.getMapaPropostas().values()){
				for(PropostaMinterDinter prop : props){
					checkedPropostas.put(prop, Boolean.TRUE);
				}
			}
		} else {
			for(List<PropostaMinterDinter> props : consultador.getMapaPropostas().values()){
				for(PropostaMinterDinter prop : props){
					checkedPropostas.put(prop, Boolean.FALSE);
				}
			}
		}	
	}
	
	public void selecionaTipoComissao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		tipoComissao = (Long) e.getNewValue();
		eventoSAE = new EventoSAE();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		if (tipoComissao != 0){
			listaEventoSAE = getDao(ConsultasSAEDao.class).findEvetosSAEByAreaAvaliacaoTipoComissao(areaSelecionada.getId(), tipoComissao, false);
		} else {
			listaEventoSAE = new ArrayList<EventoSAE>();
		}
	}
	
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		long idEventoSAE = (Long) e.getNewValue();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		if (idEventoSAE != 0){
			eventoSAE.setId(idEventoSAE);
			eventoSAE.setNmEvento(getDao(ConsultasSAEDao.class).findNomeEventoByEventoSAE(idEventoSAE));
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(idEventoSAE);
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultores = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
		} else {
			eventoSAE = new EventoSAE();
		}
	}
	
	private boolean validarEvento(){
		
		erros = new ListaMensagens();
		
		if (!isAcessoCoordenadorArea())
			ValidatorUtil.validateRequired(eventoSAE, "Evento Associado", erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método responsável por inicializar os dados de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		
		if(!validarEvento())
			return null;
		
		iniciarOperacao();
		
		propostas = new HashMap<InstituicaoEnsino, List<PropostaMinterDinter>>();
		
		for(PropostaMinterDinter p : checkedPropostas.keySet()){
			if(checkedPropostas.get(p)){
				if(!propostas.containsKey(p.getIesPromotora()))
					propostas.put(p.getIesPromotora(), new ArrayList<PropostaMinterDinter>());
				
				propostas.get(p.getIesPromotora()).add(p);
			}
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipoEtapa, "Etapa de Avaliação", erros);
		ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial do Acesso", erros);
		
		if(dataInicial != null && dataInicial.equals(CalendarUtil.criarData("01/01/1900")))
			dataInicial = null;
		
		if(dataInicial != null && dataFinal != null){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período do Acesso", erros);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, false, "Período do Acesso", erros);
		}
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por dar permissão de visualização às propostas ao coordenador de área
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if (isAcessoCoordenadorArea())
			eventoSAE = null;
		
		processador.cadastrar(dataInicial, dataFinal, areaSelecionada, tipoEtapa, tipoAcesso, checkedPropostas, eventoSAE);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Permissão");
		
		finalizarOperacao();
		
		if (tipoAcesso == AcessoPropostasCoordArea.ACESSO_COMISSAO)
			return iniciarAcessoComissao();
		else if (tipoAcesso == AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA)
			return iniciarAcessoCoordenador();
		
		addMensagemAviso("Não foi possível identificar o tipo de acesso selecionado. Por favor, execute o procedimento novamente.");
		return cancelar();
	}
	
	/**
	 * Responsável por redirecionar para a página de consulta das propostas do 
	 * coordenador de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaPropostasAvaliacaoCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.AVALIACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasReconsideracaoCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.RECONSIDERACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasTriagemCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.TRIAGEM);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	/**
	 * Responsável por redirecionar para a página de consulta das propostas do consultor
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaPropostasComissao() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		tipoEtapa.setId(TipoEtapa.AVALIACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasReconsideracaoComissao() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		tipoEtapa.setId(TipoEtapa.RECONSIDERACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	/**
	 * Responsável por realizar a consulta das propostas do coordenador de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultarPropostas() throws Exception{
		consultador.consultar();
		
		if(!isCoordenadorArea() && !isConsultorArea())
			return redirect(CONSULTA_PROPOSTAS);
		
		List<Long> idAreas = new ArrayList<Long>();
		
		if(consultador.isCheckAreaAvaliacao())
			idAreas.add(consultador.getAreaAvaliacao().getId());
		else
			idAreas = SucupiraUtil.getIdsObjetos(areas);
		
		
		if(ValidatorUtil.isNotEmpty(consultador.getErros()))
			return redirect(CONSULTA_PROPOSTAS);
		
		Map<InstituicaoEnsino, List<PropostaMinterDinter>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaMinterDinter>>();
		
		List<Long> eventos = new ArrayList<Long>();
		if (isAcessoComissao())
			eventos = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), false),"id");
		
		List<PropostaMinterDinter> propostasPermitidas = getDao(AcessoPropostasMinterDinterCoordAreaDao.class).findPropostasPermitidas(idAreas, tipoEtapa.getId(), tipoAcesso, eventos);
		
		int qtdTotalPropostas = 0;
		for(Entry<InstituicaoEnsino, List<PropostaMinterDinter>> entry : consultador.getMapaPropostas().entrySet()){
			for(PropostaMinterDinter p : entry.getValue()){
				if(propostasPermitidas.contains(p)){
					if(!mapaPropostas.containsKey(entry.getKey()))
						mapaPropostas.put(entry.getKey(), new ArrayList<PropostaMinterDinter>());
					
					mapaPropostas.get(entry.getKey()).add(p);
					
					qtdTotalPropostas++;
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(consultador.getMapaPropostas()) && ValidatorUtil.isEmpty(mapaPropostas))
			addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
		
		consultador.setMapaPropostas(mapaPropostas);
		consultador.setQteTotalPropostas(qtdTotalPropostas);
		
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String consultarEventosSAE(){
		
		eventoSAE = new EventoSAE();
		listaEventoSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		
		return redirect(CONSULTA_EVENTO_SAE);
	}
	/**
	 * Informa a quantidade de fichas de avaliacao pci disponiveis
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public long getQtdPropostasAvaliacaoCoordArea() throws DAOException, ConfiguracaoAmbienteException{
		long qtdAvaliacoes = 0;
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) {
			List<Long> eventos = new ArrayList<Long>();
			List<Long> idAreas = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas());
			if (isAcessoComissao())
				eventos = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), false),"id");
			
			qtdAvaliacoes = getDao(AcessoPropostasMinterDinterCoordAreaDao.class).findQtdPropostasAvaliacaoCoordArea(idAreas, eventos, TipoEtapa.AVALIACAO);
		}
		
		return qtdAvaliacoes;
	}
	
	/**
	 * Informa a quantidade de fichas de avaliacaoo pci disponiveis
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public long getQtdPropostasReconsideracaoCoordArea() throws DAOException, ConfiguracaoAmbienteException{
		long qtdAvaliacoes = 0;
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) {
			List<Long> idAreas = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas());
			List<Long> eventos = new ArrayList<Long>();
			if (isAcessoComissao())
				eventos = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), false),"id");
			
			qtdAvaliacoes = getDao(AcessoPropostasMinterDinterCoordAreaDao.class).findQtdPropostasAvaliacaoCoordArea(idAreas, eventos, TipoEtapa.RECONSIDERACAO);
		}
		
		return qtdAvaliacoes;
	}
	
	public void listarAreas(ValueChangeEvent e){
		Long etapa = (Long) e.getNewValue();
		if(ValidatorUtil.isNotEmpty(etapa) && ValidatorUtil.isNotEmpty(tipoEtapa))
			tipoEtapa.setId(etapa);
		
		areas = getDao(AreaAvaliacaoDao.class).findVinculadasProposta(null, true, getSituacoesPropostaAcesso());
		
	}
	
	/**
	 * Resposável por recuperar as situações de acesso as propostas
	 * 
	 * @return
	 */
	public List<Long> getSituacoesPropostaAcesso(){
		List<Long> tipos = new ArrayList<Long>();
		
		if(tipoEtapa.getId() == TipoEtapa.AVALIACAO){
			tipos.add(TipoSituacaoProjeto.ENVIADA);
			tipos.add(TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR);
			tipos.add(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE);
			tipos.add(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS);
			tipos.add(TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO);
		}else if (tipoEtapa.isReconsideracao()) {
			tipos.add(TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			tipos.add(TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO);
		}
		
		return tipos;
	}
	
	/**
	 * Recupera as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Método responsável por recuperar as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapas() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER), "id", "nmTipoEtapa");
	}
	
	public Collection<SelectItem> getEventosSAE() throws Exception {
		return toSelectItens(listaEventoSAE, "id", "nmEvento");
	}
	
	public Collection<SelectItem> getTiposComissao() throws Exception {
		List<Long> modalidades = new ArrayList<Long>();
		modalidades.add(ModalidadeSAE.AVALIACAO_MINTER_DINTER);
		modalidades.add(ModalidadeSAE.MINTER_DINTER_RECONSIDERACAO);
		return toSelectItens(getDao(ConsultasSAEDao.class).findModalidadeSAEByMoodalidadesSAE(modalidades), "id", "nmModalidade");
	}
	
	/**
	 * Método responsável por recuperar a descrição referente as propostas
	 * 
	 * @return
	 */
	public String getDescricao(){
		if(isCoordenadorArea() || isConsultorArea())
			return "Minhas Propostas(Minter/Dinter)";
		else
			return titulo;
	}
	
	public boolean isAcessoCoordenadorArea(){
		return tipoAcesso == AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
	}
	
	public boolean isAcessoComissao(){
		return tipoAcesso == AcessoPropostasCoordArea.ACESSO_COMISSAO;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public boolean isCoordenadorArea(){
		return getUsuarioLogado().coordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean isConsultorArea(){
		return getUsuarioLogado().consultor() && getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}

	public Map<PropostaMinterDinter, Boolean> getCheckedPropostas() {
		return checkedPropostas;
	}

	public void setCheckedPropostas(Map<PropostaMinterDinter, Boolean> checkedPropostas) {
		this.checkedPropostas = checkedPropostas;
	}

	public boolean isMarcarTodas() {
		return marcarTodas;
	}

	public void setMarcarTodas(boolean marcarTodas) {
		this.marcarTodas = marcarTodas;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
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

	public String getNomeCoordenadorArea() {
		return nomeCoordenadorArea;
	}

	public void setNomeCoordenadorArea(String nomeCoordenadorArea) {
		this.nomeCoordenadorArea = nomeCoordenadorArea;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Map<InstituicaoEnsino, List<PropostaMinterDinter>> getPropostas() {
		return propostas;
	}

	public void setPropostas(
			Map<InstituicaoEnsino, List<PropostaMinterDinter>> propostas) {
		this.propostas = propostas;
	}

	public AreaAvaliacao getAreaSelecionada() {
		return areaSelecionada;
	}

	public void setAreaSelecionada(AreaAvaliacao areaSelecionada) {
		this.areaSelecionada = areaSelecionada;
	}

	public long getTipoAcesso() {
		return tipoAcesso;
	}

	public void setTipoAcesso(long tipoAcesso) {
		this.tipoAcesso = tipoAcesso;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public long getTipoComissao() {
		return tipoComissao;
	}

	public void setTipoComissao(long tipoComissao) {
		this.tipoComissao = tipoComissao;
	}

	public EventoSAE getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(EventoSAE eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public List<EventoSAE> getListaEventoSAE() {
		return listaEventoSAE;
	}

	public void setListaEventoSAE(List<EventoSAE> listaEventoSAE) {
		this.listaEventoSAE = listaEventoSAE;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}

}
