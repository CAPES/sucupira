package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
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
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.helper.AgendaClientelaHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorClientelaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.Tab;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar uma consulta geral das clientelas do minter/dinter
 *
 * @author Thalisson Muriel
 *
 */
@Named
@ConversationScoped
public class ConsultadorClientelaMinterDinterMBean extends AbstractNavigationTabButtons<ContextoAvaliacao>{
	
	private static final String VISUALIZAR = "/gestao_minter_dinter/clientela/viewClientelaMinterDinter";
	private static final String LISTAGEM = "/gestao_minter_dinter/clientela/listaClientelaMinterDinter";
	private static final String FORM_AGENDA_PROJETOS = "/gestao_minter_dinter/clientela/formClientelaMinterDinter";
	private static final String FORM_EVENTO_CONSULTORES = "/gestao_minter_dinter/clientela/formConsultoresMinterDinter";
	private static final String FORM_RESUMO = "/gestao_minter_dinter/clientela/formInfoClientelaMinterDinter";
	
	private static final String TRANSACAO_GERENCIAR_AVALIACAO = "minterDinter_agendaClientelaAvaliacao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR_AVALIACAO = "minterDinter_agendaClientelaAvaliacao_listarVisualizar";
	private static final String TRANSACAO_GERENCIAR_RECON = "minterDinter_agendaClientelaReconsideracao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR_RECON = "minterDinter_agendaClientelaReconsideracao_visualizar";
	
	/** Responsável pelas consultas referentes a proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;
	
	/** Responsável pelas consultas referentes a Reconsideração de Proposta */
	@Inject
	private ReconsideracaoDao reconsideracaoDao;

	
	/** Responsável pelas consultas referentes ao Sistema de Auxílio Educacional */
	@Inject
	private ConsultasSAEDao daoSAE;
	
	@EJB
	private ProcessadorClientelaMinterDinter processador;
	
	/** Lista das propostas relacionadas aos critérios da clientela */
	private List<PropostaMinterDinter> listaPropostas;
	
	/** Map utilizado para armazenar as proposta marcada como associadas a clientela no momento do cadastro/alteração */
	private List<PropostaMinterDinter> listaPropostasMarcadas;
	
	/** Map utilizado para armazenar as propostas associadas a um contexto de avaliação */
	private List<EntidadeAvaliativaMinterDinter> listaPropostasAssociadas;
	
	/** Armazena os consultores relacionados aos critérios da clientela */ 
	private List<RelacionamentoPessoa> listaConsultores;
	
	/** Armazena os contextos de avaliação relacionados a consulta realizada */
	private List<ContextoAvaliacao> listaContextoAvaliacao;
	
	/** Responsável por armazenar as propostas que foram marcadas no procedimento de 
	 * cadastro da clientela */
	private Map<PropostaMinterDinter, Boolean> checkedPropostas;
	
	/** Indica o tipo de avaliação da clientela */
	private TipoAvaliacao tipoAvaliacao;
	
	/** Indica o tipo de etapa */
	private TipoEtapa tipoEtapa;
	
	/** Indica a fase da etapa utilizada na clientela */
	private SubtipoEtapa faseEtapa;

	private boolean alterar;
	
	/** Textos dinâmicos utilizados nas páginas do cadastro e listagem de clientela */
	private String tituloClientela;
	
	/** Lista de situações de propostas que devem ser listadas no cadastro da clientela */
	private List<TipoSituacaoProjeto> situacoes;
	
	/** Indicativo das consultas */
	private boolean checkPeriodoAvaliacao, checkEtapa, checkArea, checkPeriodo, checkModalidade;
	
	/** Paramêtros temporários da consulta*/
	private Long idEtapaConsulta;
	
	/** Identificador da área de consulta */
	private Long idAreaConsulta;
	
	/** Identificador da área de consulta */
	private Long idModalidadeConsulta;
	
	/** Representa a data de início de consulta */
	private Date dataInicioConsulta;
	
	/** Representa data de fim da consulta */
	private Date dataFimConsulta;
	
	/** Indica o período de avaliação */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa de avaliação */
	private EtapaAvaliacao etapa;
	
	/** Indica a área de avaliação */
	private AreaAvaliacao area;
	
	private ProgramaModalidade modalidade;
	
	private Date inicio, fim;
	
	/** Representa a hora de início e fim da consulta */
	private String horaInicio, horaFim;
	
	private Map<ContextoAvaliacao, Boolean> possivelAlterar;
	
	private Map<ContextoAvaliacao, Boolean> possivelRemover;
	
	private CoordenacaoArea coordenadorArea;
	
	private CoordenacaoArea coordenadorAdjunto;
	
	private CoordenacaoArea coordenadorAdjuntoProfissional;
	
	private boolean exibirRelator;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorClientelaMinterDinterMBean() {
		reset();
	}
	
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
		
		alterar = false;
		
		listaPropostas = new ArrayList<PropostaMinterDinter>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		listaPropostasAssociadas = new ArrayList<EntidadeAvaliativaMinterDinter>();
		checkedPropostas = new HashMap<PropostaMinterDinter, Boolean>();
		listaContextoAvaliacao = new ArrayList<ContextoAvaliacao>();
		
		checkPeriodoAvaliacao = false;
		checkEtapa = false;
		checkArea = false;
		checkModalidade = false;
		checkPeriodo = false;
		
		periodo = new PeriodoAvaliacao();
		area = new AreaAvaliacao();
		etapa = new EtapaAvaliacao();
		modalidade = new ProgramaModalidade();
		horaInicio = "00:00";
		horaFim = "23:59";
		
		possivelAlterar = new HashMap<ContextoAvaliacao,Boolean>();
		possivelRemover = new HashMap<ContextoAvaliacao,Boolean>();
		
		mapaAbas = new TreeMap<Integer, Tab>();
		mapaAbas.put(1, new Tab("Dados da Clientela e Projetos Associadas", true, FORM_AGENDA_PROJETOS));
		mapaAbas.put(2, new Tab("Consultores", true, FORM_EVENTO_CONSULTORES));
		mapaAbas.put(3, new Tab("Resumo", true, FORM_RESUMO));
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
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
	
	/**
	 * Responsável pela navegação por abas no caso de uso
	 */
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		
		if (!mapaAbas.containsKey(abaDestino)) 
			return null;
		
		if (!validarAba(abaOrigem))
			return null;
		
		if (mapaAbas.containsKey(abaOrigem))
			mapaAbas.get(abaOrigem).setHabilitada(true);
		
		carregarDadosAba(abaOrigem);

		if (abaDestino == 2 && ValidatorUtil.isEmpty(obj.getModalidadeSAE().getId()) && isAlterar())
			addMensagemAviso("O evento '"+obj.getEventoSAE().getNmEvento().toUpperCase()+"', selecionado para esta clientela, "
					+ "foi desassociado no SAE para a modalidade (Tipo de Comissão) correspondente a este tipo de clientela.");
		
		mapaAbas.get(abaDestino).setHabilitada(false);		
		return redirect(mapaAbas.get(abaDestino).getPagina());
	}
	
	public boolean ultimaAba(int abaAtual) {
		return abaAtual == mapaAbas.lastKey();
	}
	
	private boolean validarAba(int abaOrigem) {
		
		if (abaOrigem == 1)
			return validaDadosAgenda();
		
		if (abaOrigem == 2)
			return validaClientela();
		
		return true;
	}
	
	private void carregarDadosAba(int abaOrigem) throws DAOException {
		exibirRelator = this.tipoEtapa.isHomologacaoReconsideracaoCTC() ? true : false;
		
		if (abaOrigem == 1)
			carregarDadosGeraisClientela();
		
		if (abaOrigem == 2)
			carregarDadosComissao();
		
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
		
		return mudarAba(0, 1);
	}
	
	/**
	 * Responsável por realizar o processo de cadastro/alteração de clientelas
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String finalizar() throws ArqException {
		
		if (!validaDadosAgenda() || !validaClientela())
			return null;
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		processador.cadastrar(obj,listaPropostasMarcadas, listaConsultores);

		if(!alterar)
			addMensagemInformacao("Clientela cadastrada com sucesso.");
		else
			addMensagemInformacao("Clientela alterada com sucesso.");
		
		return iniciarListagem();
	}
	
	/**
	 * Responsável por receber o contexto selecionado e redirecionar o usuário para tela 
	 * de alteração de clientela
	 * 
	 * @param contexto
	 * @return
	 * @throws Exception 
	 */
	public String iniciarAlterar(ContextoAvaliacao contexto) throws Exception{
		reset();
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		obj = getGenericDao().findByPrimaryKey(contexto);
		//24/07/24 - seta o tipo de avaliação para evitar nullpointer.
		tipoAvaliacao = obj.getEtapaAvaliacao().getTipoAvaliacao();
		contexto.getEtapaAvaliacao().setTipoAvaliacao(tipoAvaliacao);
		//
		obj.setPeriodoAvaliacao(obj.getEtapaAvaliacao().getPeriodoAvaliacao());
		obj.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(obj.getIdEventoSAE()));
		
		obj.setModalidadeSAE(new ModalidadeSAE());
		List<ModalidadeSAE> tiposComissao = daoSAE.findTipoComissaoByEventoModalidadeSAE(obj.getIdEventoSAE(), 
				getTiposComissaoPorEtapa(obj.getEtapaAvaliacao()));
		if (!tiposComissao.isEmpty())
			obj.setModalidadeSAE(tiposComissao.get(0));
		
		horaInicio = CalendarUtil.format(obj.getDataInicial(), "HH:mm");
		horaFim = CalendarUtil.format(obj.getDataFinal(), "HH:mm");
		
		setAlterar(true);
		listaPropostasAssociadas = getDao(EntidadeAvaliativaMinterDinterDao.class).findEntidadesByContexto(obj.getId());
		listarPropostasRelacionadas();
		listarConsultoresRelacionadas();
		
		return mudarAba(0, 1);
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
	
	/**
	 * Operação utilizada no botão voltar na tela de cadastro de consultores da clientela
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String iniciarListagem() throws DAOException{
		
		return consultar();
	}
	
	/**
	 * Responsável por visualizar uma agenda/clientela de avaliação
	 * 
	 * @throws DAOException 
	 * @throws Exception
	 */
	public String visualizar(Long idContexto) throws DAOException{
		objView = getGenericDao().findByPrimaryKey(ContextoAvaliacao.class, idContexto);
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		if (ValidatorUtil.isNotEmpty(objView)){
			objView.setConsultores(getDao(ContextoRelacionamentoDao.class).findRelacionamentoPessoaByContextoAvaliacao(objView.getId()));
			objView.setPeriodoAvaliacao(objView.getEtapaAvaliacao().getPeriodoAvaliacao());
			objView.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(objView.getIdEventoSAE()));
			List<ModalidadeSAE> tiposComissao = daoSAE.findTipoComissaoByEventoModalidadeSAE(objView.getIdEventoSAE(), 
					getTiposComissaoPorEtapa(objView.getEtapaAvaliacao()));
			if (!tiposComissao.isEmpty())
				objView.setModalidadeSAE(tiposComissao.get(0));
			
			listaPropostasAssociadas = getDao(EntidadeAvaliativaMinterDinterDao.class).findEntidadesByContexto(objView.getId());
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
	
	private List<Long> getTiposComissaoPorEtapa(EtapaAvaliacao etapa) {
		return SucupiraUtil.getIdsObjetos(AgendaClientelaHelper.getTipoComissaoClientelaMinterDinterByTipoEtapa(etapa.getTipoEtapa()), "id");
	}
	
	/**
	 * Responsável por validar os campos da consulta
	 * 
	 * @return
	 */
	private boolean validarConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(area.getId(), "Área de Avaliacação", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(inicio, fim, "Período", lista);
			if(fim != null && inicio != null)
				ValidatorUtil.validaOrdemTemporalDatas(inicio, fim, true, "Data Final", lista);
		}
		
		if(checkEtapa)
			ValidatorUtil.validateRequiredFiltroBusca(etapa.getId(), "Etapa de Avaliação", lista);
	
		if (checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade.getId(), "Modalidade", lista);
		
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
		
		ListaMensagens lista = new ListaMensagens();
		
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
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			addMensagens(lista);
			return LISTAGEM;
		}
		
		possivelAlterar = getDao(EntidadeAvaliativaMinterDinterDao.class).existeProjetoAlteradaByContexto(tipoEtapa.getId(), faseEtapa.getId(), getSituacaoAlteracao(), false);
		
		if(tipoEtapa.isAvaliacao())
			possivelRemover = getDao(EntidadeAvaliativaMinterDinterDao.class).existeFichaAvaliada(tipoEtapa.getId(), faseEtapa.getId());
		else
			//A situação que não permite a remoção será "reconsideração analisada pelo CTC".
			possivelRemover = getDao(EntidadeAvaliativaMinterDinterDao.class).existeProjetoAlteradaByContexto(tipoEtapa.getId(), faseEtapa.getId(), getSituacaoAlteracao(),true);
			
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 */
	public void carregarDadosListagem(){
		listaContextoAvaliacao = getDao(ContextoAvaliacaoDao.class).findGeral(null, periodo.getId(), idEtapaConsulta, 
				faseEtapa.getId(), idAreaConsulta, idModalidadeConsulta, dataInicioConsulta, dataFimConsulta, tipoEtapa.getId(), 
				tipoAvaliacao.getId(), getPaginacao());
	}
	
	/**
	 * Usado para cancelar a operação alterar
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		finalizarOperacao();
		return LISTAGEM;
	}
	
	private void carregarDadosComissao() throws DAOException {
		obj.setModalidadeSAE(daoSAE.findModalidadeSAEByModalidadesSAE(obj.getModalidadeSAE().getId()));
		obj.setEventoSAE(daoSAE.findEventoSAEByEventoSAE(obj.getIdEventoSAE()));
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
		
		listaPropostasMarcadas = new ArrayList<PropostaMinterDinter>();
		for (Entry<PropostaMinterDinter, Boolean> entry : checkedPropostas.entrySet()){
			if (entry.getValue())
				listaPropostasMarcadas.add(entry.getKey());
		}
		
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
	 * Verifica se os campos obrigatórios da agenda/clientela de avaliação foram preenchidos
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
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), true, "Data Inicial e Final", erros);
		ValidatorUtil.validateRequired(horaInicio, "Hora de Início", erros);
		ValidatorUtil.validateRequired(horaFim, "Hora de Fim", erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora de Início", horaInicio, erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora de Fim", horaFim, erros);
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		Date horaInicial = null;
		Date horaFinal = null;
		
		if(!ValidatorUtil.isEmpty(horaInicio))
			horaInicial = CalendarUtil.setHoraMinutos(new Date(), horaInicio);
		if(!ValidatorUtil.isEmpty(horaFim))
			horaFinal = CalendarUtil.setHoraMinutos(new Date(), horaFim);
		
		//Caso as horas estejam preenchidas, converte e compara a hora inicial com a final.
		if(!ValidatorUtil.isEmpty(horaInicial)&&!ValidatorUtil.isEmpty(horaFinal)){
			if(CalendarUtil.equals(obj.getDataInicial(), obj.getDataFinal(), true) && horaInicial.after(horaFinal))
				erros.addErro("Hora final deve ser posterior à hora inicial.");
		}
		
		boolean selecionado = false;
		
		for (PropostaMinterDinter id : getCheckedPropostas().keySet()){
			if (id != null && getCheckedPropostas().get(id)){
				selecionado = true;
				break;
			}
			
		}
		
		if (listaPropostas.isEmpty() && !alterar){
			erros.addErro("Não existem projetos relacionadas aos dados informados.");
		} else if (!selecionado){
			erros.addErro("É necessário associar ao menos um projeto a clientela.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	/**
	 * Verifica se os campos obrigatórios da agenda/clientela de avaliação foram preenchidos
	 *
	 * @return
	 */
	private boolean validaClientela(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getModalidadeSAE().getId(), "Tipo da Comissão", erros);
		ValidatorUtil.validateRequired(obj.getIdEventoSAE(), "Evento Associado", erros);
		
		
		if (listaConsultores.isEmpty()){
			erros.addErro("Não existem consultores relacionadas aos dados informados.");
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
			//30/08/24 - Validação será feita somente para homologação da reconsideração
			if(this.tipoEtapa.isHomologacaoReconsideracaoCTC()) {
				boolean existeRelator = false;
				for(RelacionamentoPessoa rel : listaConsultores){
					if(rel.isRelator()){
						existeRelator=true;
						break;
					}
				}
				if(!existeRelator)
					erros.addErro("É necessário selecionar pelo menos um relator.");
	
				}
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	/**
	 * Responsável por marcar o checkbox das propostas asociadas a clientela quando 
	 * selecionada a opção de alterar uma clientela
	 * 
	 * @param entidades
	 */
	private void marcarPropostasSalvas(){
		for(EntidadeAvaliativaMinterDinter entidade : listaPropostasAssociadas)
			checkedPropostas.put(entidade.getProposta(), Boolean.TRUE);
	}
	
	/**
	 * Responsável por listar as propostas relacionadas aos filtros selecionados no 
	 * cadastro da clientela
	 * Redmine 62368 - Manter Agenda/Clientela de Homologação de Reconsideração de projetos de cooperação entre instituições - PCI
	 * Alteração da consulta para contemplar a nova etapa Homologação de Reconsideração.
	 */
	public void listarPropostasRelacionadas(){
		checkedPropostas = new HashMap<PropostaMinterDinter,Boolean>();

		//Fluxo Homologação da reconsideração
		if (this.tipoEtapa.getId() == TipoEtapa.HOMOLOGACAO_RECONSIDERACAO) {
			
			listaPropostas = dao.findPropostasByAreaModalidadeSituacaoHomologacaoReconsideracao(obj.getAreaAvaliacao().getId(), 
					ValidatorUtil.isNotEmpty(obj.getModalidade()) ? obj.getModalidade().getId() : null, 
					getTiposSituacaoAssociacao());
			
		}else {
		
		listaPropostas = dao.findPropostasByAreaModalidadeSituacao(obj.getAreaAvaliacao().getId(), 
				ValidatorUtil.isNotEmpty(obj.getModalidade()) ? obj.getModalidade().getId() : null, 
				getTiposSituacaoAssociacao());
		}
		
		if(isAlterar()){
			checkedPropostas = new HashMap<PropostaMinterDinter, Boolean>();
			
			marcarPropostasSalvas();
		}
	}
	
	private List<Long> getTiposSituacaoAssociacao() {
		return SucupiraUtil.getIdsObjetos(situacoes);
	}
	
	/**
	 * Responsável por listar os consultores relacionadas aos filtros selecionados no cadastro da clientela
	 * 
	 * @throws DAOException
	 */
	public void listarConsultoresRelacionadas() throws DAOException{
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

	public boolean isConsultorAssociadoClientela(){
		return getDao(ContextoRelacionamentoDao.class).consultorPossuiClientela(getUsuarioLogado().getConsultor().getPessoa().getId());
	}
	
	/**
	 * Método que verifica se uma alteração na proposta é permitida
	 * 
	 * @param p
	 * @return
	 */
	public boolean permiteAlteracao(EntidadeAvaliativaMinterDinter e){
		
		if (e.isAtivo()){
			if(tipoEtapa.isAvaliacao())
				return (e.getProposta().getSituacao().getTipo().isPendenteAnaliseMerito());
			if(tipoEtapa.isReconsideracao())
				return (e.getProposta().getSituacao().getTipo().isPendenteAvaliacaoReconsideracao());
			if(tipoEtapa.isHomologacaoReconsideracaoCTC())
				return (e.getProposta().getSituacao().getTipo().isPendenteAnaliseReconsideracaoCTC());
		}
		
		return false;
	}
	
	public boolean permiteAlterar(ContextoAvaliacao contexto){
		if (possivelAlterar.containsKey(contexto))
			return possivelAlterar.get(contexto);
		
		return true;
	}
	
	public boolean permiteRemover(ContextoAvaliacao contexto){
		
		return possivelRemover.containsKey(contexto);
	}
	
	public void alterarTipoComissao() throws DAOException{
		obj.setIdEventoSAE(null);
		listarConsultoresRelacionadas();
	}
	
	public void alterarAreaAvaliacao() throws DAOException{
		obj.setIdEventoSAE(null);
		obj.setEventoSAE(new EventoSAE());
		obj.setModalidadeSAE(new ModalidadeSAE());
		listarConsultoresRelacionadas();
		listarPropostasRelacionadas();
	}
	
	/**
	 * Método que retorna a situação possivel para alteração da proposta em uma clientela
	 * 21/11/24 - Redmine 66341 - Regra para remover a clientela para homologação da reconsideração. 
	 * @param p
	 * @return
	 */
	private long getSituacaoAlteracao(){

		if(tipoEtapa.isAvaliacao())
			return TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO;
		if(tipoEtapa.isReconsideracao())
			return TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO;
		if(tipoEtapa.isHomologacaoReconsideracaoCTC())
			return TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC;


		return 0;
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área  para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorArea(long idPessoa){

		if (ValidatorUtil.isEmpty(objView))
			return ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao()) && 
					ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao().getCoordenador()) && obj.getAreaAvaliacao().getCoordenador().getId() == idPessoa;
		else
			return ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao()) && 
					ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao().getCoordenador()) && objView.getAreaAvaliacao().getCoordenador().getId() == idPessoa;
		
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto 
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjunto(long idPessoa){

		if (ValidatorUtil.isEmpty(objView))
			return ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao()) 
					&& ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao().getAdjunto()) && obj.getAreaAvaliacao().getAdjunto().getId() == idPessoa;
		else
			return ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao()) 
					&& ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao().getAdjunto()) && objView.getAreaAvaliacao().getAdjunto().getId() == idPessoa;
		
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área adjunto profissional
	 * para preenchimento na listagem
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isCoordenadorAreaAdjuntoProfissional(long idPessoa){

		if (ValidatorUtil.isEmpty(objView))
			return ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao()) 
					&& ValidatorUtil.isNotEmpty(obj.getAreaAvaliacao().getAdjuntoProfissional()) && obj.getAreaAvaliacao().getAdjuntoProfissional().getId() == idPessoa;
		else
			return ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao()) 
					&& ValidatorUtil.isNotEmpty(objView.getAreaAvaliacao().getAdjuntoProfissional()) && objView.getAreaAvaliacao().getAdjuntoProfissional().getId() == idPessoa;
		
	}
	
	public boolean isAutorizadoGerenciar(){
		if (tipoEtapa.isAvaliacao())
			return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_GERENCIAR_AVALIACAO);
		if (tipoEtapa.isReconsideracao())
			return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_GERENCIAR_RECON);
		if (tipoEtapa.isHomologacaoReconsideracaoCTC())
			return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_GERENCIAR_RECON);
		
		return false;
	}
	
	public boolean isAutorizadoVisualizar(){
		if (tipoEtapa.isAvaliacao())
			return !isAutorizadoGerenciar() && getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_LISTAR_VISUALIZAR_AVALIACAO);
		if (tipoEtapa.isReconsideracao())
			return !isAutorizadoGerenciar() && getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_LISTAR_VISUALIZAR_RECON);
		if (tipoEtapa.isHomologacaoReconsideracaoCTC())
			return !isAutorizadoGerenciar() && getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO_LISTAR_VISUALIZAR_RECON);

		
		return false;
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação para cursos novos
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws ConfiguracaoAmbienteException{
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(ValidatorUtil.isNotEmpty(tipoAvaliacao) ? tipoAvaliacao.getId(): null, 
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
		if (tipoEtapa.isHomologacaoCTC() || tipoEtapa.isHomologacaoReconsideracaoCTC())
			etapas = getDao(EtapaAvaliacaoDao.class).findEtapaByPeriodoTipoEtapaFase(obj.getPeriodoAvaliacao().getId(), tipoEtapa.getId(), faseEtapa.getId());
		else 
			etapas = getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(tipoAvaliacao.getId(), obj.getPeriodoAvaliacao().getId(), tipoEtapa.getId());
		
		return toSelectItens(etapas, "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação para o período selecionado na listagem de clientelas
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapas() throws DAOException{

		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(tipoAvaliacao.getId(), periodo.getId(), tipoEtapa.getId()), 
				"id", "nmEtapaAvaliacao");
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
			//15/08/24 - Força a consulta para recuperar apenas eventos cadastrados no período.
			if(obj.getEtapaAvaliacao().getTipoEtapa().isHomologacaoReconsideracaoCTC())
				eventos.addAll(daoSAE.findEventosCTC(true));
			
			else
				eventos.addAll(daoSAE.findEvetosSAEByAreaAvaliacaoTipoComissao(obj.getAreaAvaliacao().getId(), 
						obj.getModalidadeSAE().getId(), alterar ? false : true));
		}
		return toSelectItens(eventos, "id", "nmEvento");
	}

	public Map<PropostaMinterDinter, Boolean> getCheckedPropostas() {
		return checkedPropostas;
	}

	public void setCheckedPropostas(Map<PropostaMinterDinter, Boolean> checkedPropostas) {
		this.checkedPropostas = checkedPropostas;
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

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(
			List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}
	
	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public void setCadastro(boolean cadastrar) {
		this.alterar = !cadastrar;
	}

	public String getTituloClientela() {
		return tituloClientela;
	}

	public void setTituloClientela(String tituloClientela) {
		this.tituloClientela = tituloClientela;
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

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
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

	public List<PropostaMinterDinter> getListaPropostas() {
		return listaPropostas;
	}

	public void setListaPropostas(List<PropostaMinterDinter> listaPropostas) {
		this.listaPropostas = listaPropostas;
	}

	public List<PropostaMinterDinter> getListaPropostasMarcadas() {
		return listaPropostasMarcadas;
	}

	public void setListaPropostasMarcadas(
			List<PropostaMinterDinter> listaPropostasMarcadas) {
		this.listaPropostasMarcadas = listaPropostasMarcadas;
	}

	public List<EntidadeAvaliativaMinterDinter> getListaPropostasAssociadas() {
		return listaPropostasAssociadas;
	}

	public void setListaPropostasAssociadas(
			List<EntidadeAvaliativaMinterDinter> listaPropostasAssociadas) {
		this.listaPropostasAssociadas = listaPropostasAssociadas;
	}

	public List<ContextoAvaliacao> getListaContextoAvaliacao() {
		return listaContextoAvaliacao;
	}

	public void setListaContextoAvaliacao(
			List<ContextoAvaliacao> listaContextoAvaliacao) {
		this.listaContextoAvaliacao = listaContextoAvaliacao;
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

	public SubtipoEtapa getFaseEtapa() {
		return faseEtapa;
	}

	public void setFaseEtapa(SubtipoEtapa faseEtapa) {
		this.faseEtapa = faseEtapa;
	}

	public List<TipoSituacaoProjeto> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<TipoSituacaoProjeto> situacoes) {
		this.situacoes = situacoes;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	@Override
	public String salvar(int abaAtual) {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean isExibirRelator() {
		return exibirRelator;
	}

	public void setExibirRelator(boolean exibirRelator) {
		this.exibirRelator = exibirRelator;
	}

}
