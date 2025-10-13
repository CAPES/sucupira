package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoComissaoHelper;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorClientelaVisita;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean responsável por centralizar às ações referentes a Clientela Visita
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ManutencaoClientelaVisitaMBean extends SucupiraMBean<ClientelaVisita> {

	private static final String LISTA = "/avaliacao/diligencia/formConsultaClientelaVisita";
	
	private static final String FORM = "/avaliacao/diligencia/formCadastroClientelaVisita";
	
	private static final String FORM_CONSULTOR = "/avaliacao/diligencia/formCadastroConsultorVisita";
	
	private static final String FORM_INFO = "/avaliacao/diligencia/formVisualizacaoClientelaVisita";
	
	private static final String TRANSACAO = "gestaoCursosNovos_agendaClientelaVisita_gerenciar";
	
	/** Responsável pelas validações de regras de negócio */
	@EJB
	private ProcessadorClientelaVisita processadorClientelaVisita;
	
	/** Responsável pelas consultas referentes a proposta de diligência */
	@Inject
	private DiligenciaPropostaDao dao;
	
	/** Responsável pelas consultas referentes a SAE */
	@Inject
	private ConsultasSAEDao daoSAE;
	
	/** Responsável pelas consultas referentes a clientela */
	@Inject
	private ClientelaVisitaDao daoClientela;
	
	/** Indica se permite alteração */
	private boolean alterar;
	
	/** Indica se permite cadastramento */
	private boolean cadastrar;
	
	/** Indica as pendências de clientela */
	private boolean pendencias;
	
	/** Indica a visualização de clientela */
	private boolean visualizacao;
	
	/** Filtros utilizados na consulta */
	private boolean checkNumeroAno;
	private boolean checkArea;
	private boolean disableArea;
	private boolean checkIes;
	private boolean checkIesCadastro;
	
	/** Indica o número da consulta */
	private long numeroConsulta;
	
	/** Indica o período da consulta */
	private long anoConsulta;
	
	/** Indica a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaConsulta;
	
	/** Indica a Instituição de Ensino utilizada na consulta */
	private InstituicaoEnsino iesConsulta;
	
	/** Variável responsável pela Diligência */
	private AbstractDiligencia diligencia;
	
	/** Variável responsável pela lista de Propostas */
	private List<PropostaPrograma> listaPropostas;
	
	/** Map responsável pelas Diligências */
	private Map<PropostaPrograma, List<AbstractDiligencia>> mapaDiligencias;
	
	/** Indica a lista de clientelas */
	private List<ClientelaVisita> listaClientelas;
	
	/** Armazena os consultores relacionados aos critérios da clientela */ 
	private List<RelacionamentoPessoa> listaConsultores;
	
	/** Indica o Tipo de Comissão */
	private long tipoComissao;
	
	/** Variável referente ao Título da Comissão SAE (Secretaria de Assuntos Estudantis) */
	private String tituloComissaSAE;
	
	/** Variável referente aos Eventos SAE (Secretaria de Assuntos Estudantis) */
	private String eventoSAE;
	
	/** Representa os Eventos SAE (Secretaria de Assuntos Estudantis) */
	private Collection<SelectItem> listaEventosSAE;
	
	/**
	 * Construtor padrão
	 */
	public ManutencaoClientelaVisitaMBean() {
		reset();
	}
	
	/**
	 * Limpa todos os dados do MBean para entrar no caso de uso
	 */
	private void reset() {
		obj = new ClientelaVisita();
		obj.setAreaAvaliacao(new AreaAvaliacao());
		obj.setInstituicao(new InstituicaoEnsino());
		obj.setSubDiligencia(new SubDiligencia());
		
		numeroConsulta = 0;
		anoConsulta = 0;
		areaConsulta = new AreaAvaliacao();
		iesConsulta = new InstituicaoEnsino();
		
		checkNumeroAno = false;
		checkArea = false;
		checkIes = false;
		checkIesCadastro = false;
		disableArea = false;
		
		alterar = false;
		cadastrar = false;
		pendencias = false;
		visualizacao = false;
		
		listaPropostas = new ArrayList<PropostaPrograma>();
		mapaDiligencias = null;
		listaClientelas = new ArrayList<ClientelaVisita>();
		
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		tipoComissao = 0;
		eventoSAE = null;
		listaEventosSAE = new ArrayList<SelectItem>();
		
		diligencia = null;
	}
	
	/**
	 * Método responsável por iniciar o Cadastro na Clientela Visita
	 * 
	 * @return
	 */
	public String iniciarCadastro(){
		checkTransacao(TRANSACAO);
		reset();
		cadastrar = true;
		alterar = false;
		pendencias = false;
		visualizacao = false;
		return redirect(FORM);
	}
	
	/**
	 * Responsável pela a inicialização de alteração de Clientela de Visita
	 * 
	 * @param clientela
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String iniciarAlterar(ClientelaVisita clientela) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		reset();
		alterar = true;
		cadastrar = false;
		
		disableArea = true;
		checkIesCadastro = true;
		
		setObj(clientela);
		
		recuperarDados(clientela);
		
		carregarDadosListagemCadastro();
		return redirect(FORM);
	}
	
	/**
	 * Método responsável pelo cadastro na clientela visita
	 *  
	 * @return
	 */
	public String consultaCadastro() {
		
		ListaMensagens lista = new ListaMensagens();
		mapaDiligencias = new HashMap<PropostaPrograma, List<AbstractDiligencia>>();
		listaPropostas = new ArrayList<PropostaPrograma>();
		
		ValidatorUtil.validateRequired(obj.getAreaAvaliacao(), "Área de Avaliação", lista);
		
		if(checkIesCadastro)
			ValidatorUtil.validateRequiredFiltroBusca(obj.getInstituicao(), "Instituição de Ensino", lista);
		else
			obj.setInstituicao(new InstituicaoEnsino());
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return FORM;
		}
		
		carregarDadosListagemCadastro();
		
		if(listaPropostas.isEmpty())
			addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
		
	}
	
	/**
	 * Responsável por carregar os dados da listagem para cadastro
	 */
	public void carregarDadosListagemCadastro(){
		mapaDiligencias = dao.findDiligenciaPropostaByAreaInstituicaoProposta(obj.getAreaAvaliacao().getId(), obj.getInstituicao().getId());
		
		if (!mapaDiligencias.isEmpty())
			listaPropostas = new ArrayList<PropostaPrograma>(mapaDiligencias.keySet());
			
	}
	
	/**
	 * Método responsável por realizar a consulta de pendências na clientela visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsultaPendencias() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		pendencias = true;
		cadastrar = false;
		alterar = false;
		visualizacao = false;
		
		return consulta();
	}
	
	/**
	 * Método responsável por limpar os dados da consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsulta() throws Exception{
		reset();
		return consulta();
	}
	
	/**
	 * Método responsável pela consulta da clientela visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consulta() throws Exception{
			
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroAno){
			if(ValidatorUtil.isEmpty(numeroConsulta))
				ValidatorUtil.validateRequiredFiltroBusca(numeroConsulta, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(anoConsulta))
				ValidatorUtil.validateRequiredFiltroBusca(anoConsulta, "Número/Ano", lista);
		}else {
			numeroConsulta = 0;
			anoConsulta = 0;
		}
		
		if (checkArea){
			if(ValidatorUtil.isEmpty(areaConsulta))
				ValidatorUtil.validateRequiredFiltroBusca(areaConsulta, "Área de Avaliação", lista);
		} else {
			areaConsulta = new AreaAvaliacao();
		}
		
		if (checkIes){
			if(ValidatorUtil.isEmpty(iesConsulta))
				ValidatorUtil.validateRequiredFiltroBusca(iesConsulta, "Instituição de Ensino", lista);
		} else {
			iesConsulta = new InstituicaoEnsino();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTA;
		}
		
		carregarDadosListagem();
		
		if (listaClientelas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}
	
	/**
	 * Método responsável pela a visualização da clientela
	 * 
	 * @param clientela
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String visualizar(ClientelaVisita clientela) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		pendencias = false;
		cadastrar = false;
		alterar = false;
		visualizacao = true;
		recuperarDados(clientela);
		return redirect(FORM_INFO);
	}
	
	/**
	 * Método responsável por selecionar uma diligência
	 * 
	 * @param diligencia
	 * @return
	 */
	public String selecionar(AbstractDiligencia diligencia) throws DAOException{
		checkTransacao(TRANSACAO);
		this.diligencia = diligencia;
		
		if (diligencia.isDiligenciaProposta())
			obj.setInstituicao(((DiligenciaProposta) diligencia).getProposta().getIntituicaoEnsino().getInstituicao());
		
		obj.setAreaAvaliacao(getGenericDao().findByPrimaryKey(obj.getAreaAvaliacao()));
		obj.setSubDiligencia(getDiligencia().getSubDiligencias().get(0));
		
		if (!alterar){
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			tipoComissao = 0;
			eventoSAE = null;
			listaEventosSAE = new ArrayList<SelectItem>();
		} else {
			listaEventosSAE = getEventosSAE();
		}
		
		return redirect(FORM_CONSULTOR);
	}
	
	/**
	 * Método responsável por selecionar uma pedência da clientela
	 * 
	 * @param clientela
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String selecionarPendencia(ClientelaVisita clientela) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao(TRANSACAO);
		recuperarDados(clientela);
		
		return redirect(FORM_INFO);
	}
	
	/**
	 * Método responsável por recuperar as informações referentes a Clientela
	 * 
	 * @param clientela
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarDados(ClientelaVisita clientela) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		obj = clientela;
		diligencia = dao.findByExactField(DiligenciaProposta.class, "diligencia.id", clientela.getSubDiligencia().getDiligencia().getId());
		diligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(diligencia.getDiligencia().getId(),TipoSubDiligencia.VISITA, null));
		
		long idProposta = ((DiligenciaProposta) diligencia).getProposta().getId();	
		((DiligenciaProposta) diligencia).getProposta().setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(idProposta));
		
		List<PessoaFisica> consultoresSae = daoSAE.findConsultoresByIdEvento(obj.getIdEventoSAE());
		
		if (ValidatorUtil.isNotEmpty(consultoresSae))
			listaConsultores = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
		
		obj.setConsultores(listaConsultores);
		
		eventoSAE = daoSAE.findNomeEventoByEventoSAE(obj.getIdEventoSAE());
		
		List<ModalidadeSAE> mods = getDao(ConsultasSAEDao.class).findTipoComissaoByEventoModalidadeSAE(obj.getIdEventoSAE(),null);
		
		for (ModalidadeSAE m : mods){
			if ((diligencia.getDiligencia().getTipoEtapa().getId() == TipoEtapa.AVALIACAO && m.getId() == ModalidadeSAE.VISITA_DILIGENCIA_AREA)
					|| (diligencia.getDiligencia().getTipoEtapa().getId() == TipoEtapa.HOMOLOGACAO_CTC && m.getId() == ModalidadeSAE.VISITA_DILIGENCIA_CTC))
				tipoComissao = m.getId();
		}
		
		tituloComissaSAE = TipoComissaoHelper.getTituloTipoComissaoVisita(tipoComissao);
	}

	/**
	 * Método responsável por carregar os dados da listagem
	 */
	@Override
	public void carregarDadosListagem() throws Exception {
		
		List<Long> tipoSituacao = null;
		
		if (pendencias){
			tipoSituacao = new ArrayList<Long>();
			tipoSituacao.add(TipoSituacaoSubDiligencia.DESACORDO_DATA_VISITA);
		
		}
		
		listaClientelas = daoClientela.findGeral(areaConsulta.getId(), iesConsulta.getId(), null, tipoSituacao,numeroConsulta, anoConsulta,null);
		
	}
	
	/**
	 * Método responsável pelo cadastro da clientela
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public String cadastrar() throws NegocioException, DAOException, IOException, SQLException{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		obj.setConsultores(listaConsultores);
		processadorClientelaVisita.cadastrar(obj, diligencia);
		
		addMensagemInformacao("Clientela de Visita Cadastrada com Sucesso!");
		
		return cancelar();
	}
	
	/**
	 * Método responsável pelo retorno da clientela da visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornar() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		processadorClientelaVisita.retornar(obj, diligencia);
		addMensagemInformacao("Clientela de Visita Retornada com Sucesso!");
		
		return iniciarConsultaPendencias();
	}
	
	/**
	 * Método responsável pela alteração de clientela de visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String alterar() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		obj.setConsultores(listaConsultores);
		processadorClientelaVisita.alterar(obj, diligencia);
		addMensagemInformacao("Clientela de Visita Alterada com Sucesso!");
		
		return iniciarConsulta();
	}
	
	/**
	 * Método responsável pela remoção de uma clientela de visita
	 * 
	 * @param clientela
	 * @return
	 * @throws Exception
	 */
	public String remover(ClientelaVisita clientela) throws Exception{
		checkTransacao(TRANSACAO);
		
		processadorClientelaVisita.remover(clientela);
		addMensagemInformacao("Clientela de Visita Removida com Sucesso!");
		
		return iniciarConsulta();
	}
	
	/**
	 * Responsável por realizar as validações referentes ao consultor
	 * 
	 * @return
	 */
	private boolean validar(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAreaAvaliacao(), "Área de Avaliação", erros);
		ValidatorUtil.validateRequired(obj.getIdEventoSAE(), "Evento Associado", erros);
		ValidatorUtil.validateRequired(obj.getInstituicao(), "Instituição de Ensino", erros);
		ValidatorUtil.validateRequired(obj.getSubDiligencia(), "Diligência", erros);
		
		if (listaConsultores.isEmpty()){
			erros.addErro("Não existem Consultores relacionadas aos dados informados.");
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
		
		ValidatorUtil.validateRequired(getTipoComissao(), "Tipo da Comissão", erros);
		ValidatorUtil.validateRequired(obj.getIdEventoSAE(), "Evento Associado", erros);
		
		if (listaConsultores.isEmpty()){
			erros.addErro("Não existem Consultores relacionadas aos dados informados.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	/**
	 * Responsável por realizar validação e armazenar os dados associados aos consultores da 
	 * clientela utilizado no botão avançar da tela de cadastro de consultores
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String avancarConsultores() throws ArqException{
		
		if (!validaClientela())
			return null;
		
		eventoSAE = daoSAE.findNomeEventoByEventoSAE(obj.getIdEventoSAE());

		return redirect(FORM_INFO);
	}
	
	/**
	 * Operação utilizada no botão voltar na tela de cadastro de consultores da clientela
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String voltarConsultores(){
		
		return redirect(FORM);
	}
	
	/**
	 * Operação utilizada no botão voltar na tela de informações gerais da clientela
	 * 
	 * @return
	 */
	public String voltarInfo(){
		
		return redirect(FORM_CONSULTOR);
	}
	
	public String cancelarAlterar() throws Exception{
		return iniciarConsulta();
	}
	
	/**
	 * Responsável por selecionar a modalidade do programa
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaTipoComissao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idComissao = (Long)e.getNewValue();
		if (idComissao != null){
			obj.setIdEventoSAE(0L);
			tipoComissao = idComissao;
			tituloComissaSAE = TipoComissaoHelper.getTituloTipoComissaoVisita(tipoComissao);
		}
		
		listaEventosSAE = getEventosSAE();
		listarConsultoresRelacionadas();
	}
	
	/**
	 * Responsável por selecionar o evento SAE associado a clientela
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 */
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idEvento = (Long)e.getNewValue();
		if (idEvento != null){
			
			obj.setIdEventoSAE(idEvento);
			
		}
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
	 * Responsável por recuperar todos os tipos de etapas de avaliação disponivéis para 
	 * cursos novos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposComissao() throws Exception {
		
		List<SelectItem> tipos = new ArrayList<SelectItem>();
		
		SelectItem visitaCTC = new SelectItem();
		visitaCTC.setLabel("Visita - Diligência do CTC");
		visitaCTC.setValue(17);
		
		SelectItem visitaAvaliacao = new SelectItem();
		visitaAvaliacao.setLabel("Visita - Diligência da área");
		visitaAvaliacao.setValue(9);
		
		tipos.add(visitaCTC);
		tipos.add(visitaAvaliacao);
		
		return tipos;
	}
	
	/**
	 * Responsável por recuperar todos os Eventos registrados no SAE para o tipo de 
	 * comissão selecionado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventosSAE() throws DAOException{
		return toSelectItens(daoSAE.findEvetosSAEByAreaAvaliacaoTipoComissao(obj.getAreaAvaliacao().getId(), tipoComissao,false), "id", "nmEvento");
	}
	
	/**
	 * Responsável por listar os consultores relacionadas aos filtros selecionados no 
	 * cadastro da clientela
	 * 
	 * @throws DAOException
	 */
	public void listarConsultoresRelacionadas() throws DAOException{
		if (obj.getIdEventoSAE() != 0){
			List<PessoaFisica> consultoresSae = daoSAE.findConsultoresByIdEvento(obj.getIdEventoSAE());
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultores = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
		} else
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
	}
	
	/**
	 * Método responsável por permitir a alteração de clientela de visita
	 * 
	 * @param clientela
	 * @return
	 */
	public boolean permiteAlterar(ClientelaVisita clientela){
		return clientela.getSubDiligencia().getDiligencia().isEmProcessoDiligencia() 
				&& (clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().isAguardandoDefinicaoDataVisita() 
						|| clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().isAguardadoRelatorio() 
						|| clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().isPendenteHomologacaoProReitor());
	}
	
	/**
	 * Método responsável por permitir a remoção de clientela de visita
	 * 
	 * @param clientela
	 * @return
	 */
	public boolean permiteRemover(ClientelaVisita clientela){
		return clientela.getSubDiligencia().getDiligencia().isEmProcessoDiligencia() 
				&& (clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().isAguardandoDefinicaoDataVisita());
	}

	public long qntClientelaVisitaPendenteRetorno(){
		
		return daoClientela.qntClientelaVisitaPendenteRetorno();
	}
	
	public void atualizarComissao() throws DAOException {
		if(ValidatorUtil.isNotEmpty(obj.getIdEventoSAE())) {
			listaConsultores = new ArrayList<RelacionamentoPessoa>();
			listarConsultoresRelacionadas();
		} else
			listaConsultores = new ArrayList<RelacionamentoPessoa>();		
	}
	
	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public boolean isCadastrar() {
		return cadastrar;
	}

	public void setCadastrar(boolean cadastrar) {
		this.cadastrar = cadastrar;
	}

	public AreaAvaliacao getAreaConsulta() {
		return areaConsulta;
	}

	public void setAreaConsulta(AreaAvaliacao areaConsulta) {
		this.areaConsulta = areaConsulta;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public List<PropostaPrograma> getListaPropostas() {
		return listaPropostas;
	}

	public void setListaPropostas(List<PropostaPrograma> listaPropostas) {
		this.listaPropostas = listaPropostas;
	}

	public Map<PropostaPrograma, List<AbstractDiligencia>> getMapaDiligencias() {
		return mapaDiligencias;
	}

	public void setMapaDiligencias(
			Map<PropostaPrograma, List<AbstractDiligencia>> mapaDiligencias) {
		this.mapaDiligencias = mapaDiligencias;
	}

	public AbstractDiligencia getDiligencia() {
		return diligencia;
	}

	public void setDiligencia(AbstractDiligencia diligencia) {
		this.diligencia = diligencia;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}

	public long getTipoComissao() {
		return tipoComissao;
	}

	public void setTipoComissao(long tipoComissao) {
		this.tipoComissao = tipoComissao;
	}

	public String getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(String eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public Collection<SelectItem> getListaEventosSAE() {
		return listaEventosSAE;
	}

	public void setListaEventosSAE(Collection<SelectItem> listaEventosSAE) {
		this.listaEventosSAE = listaEventosSAE;
	}

	public String getTituloComissaSAE() {
		return tituloComissaSAE;
	}

	public void setTituloComissaSAE(String tituloComissaSAE) {
		this.tituloComissaSAE = tituloComissaSAE;
	}

	public boolean isPendencias() {
		return pendencias;
	}

	public void setPendencias(boolean pendencias) {
		this.pendencias = pendencias;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public long getNumeroConsulta() {
		return numeroConsulta;
	}

	public void setNumeroConsulta(long numeroConsulta) {
		this.numeroConsulta = numeroConsulta;
	}

	public long getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(long anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public List<ClientelaVisita> getListaClientelas() {
		return listaClientelas;
	}

	public void setListaClientelas(List<ClientelaVisita> listaClientelas) {
		this.listaClientelas = listaClientelas;
	}

	public boolean isVisualizacao() {
		return visualizacao;
	}

	public void setVisualizacao(boolean visualizacao) {
		this.visualizacao = visualizacao;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public boolean isCheckIesCadastro() {
		return checkIesCadastro;
	}

	public void setCheckIesCadastro(boolean checkIesCadastro) {
		this.checkIesCadastro = checkIesCadastro;
	}

	public boolean isDisableArea() {
		return disableArea;
	}

	public void setDisableArea(boolean disableArea) {
		this.disableArea = disableArea;
	}
	
}
