package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.VeiculoPublicacaoAdapterQualisDao;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCadastroVeiculoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Responsável por realizar a solicitação do cadastro de um veículo
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class SolicitarCadastroVeiculoMBean extends SucupiraMBean<SolicitacaoCadastroVeiculo> implements ConsultadorSolicitacaoCoordenador{
	
	private static final String TRANSACAO = "portais.coordPrograma.solicitarVeiculo";
	private static final String TRANSACAO_PRO_REITOR = "portais.proReitor.homologarDadosColeta";
	
	private final static String INDEX = "/portais/coord_programa/index";
	
	private final static String SOLICITACAO = "/portais/coord_programa/veiculo/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/veiculo/comprovanteSolicitacao";
	
	private final static String SOLICITACAO_APCN = "/public/proposta/formSolicitacaoVeiculo";
	
	private final static String COMPROVANTE_APCN = "/public/proposta/comprovanteSolicitacao";

	/** Nome da IES da solicitação */
	private String nomeIes;
	
	/** Nome do programa da solicitação */
	private String nomePrograma;

	/** Responsável por validar as informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de solicitação de  cadastro de veículo */
	@Inject
	private SolicitacaoCadastroVeiculoDao dao;
	
	/** Realiza as validações de regra de negócio de cadastro de veículo */
	@EJB
	private ProcessadorSolicitacaoCadastroVeiculo processador;
	
	/** Representa a consulta geral solicitações do coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica se esta no portal público */
	private boolean publico;
	
	/** Indica se o combo de Subtipo de Produção está habilitado */
	private boolean disableSubtipo;
	
	/** Indica se o combo do Tipo do Identificador está habilitado */
	private boolean disableTipoIdentificador;
	
	private boolean mostrarSimplificado;
	
	/**
	 * Construtor padrão
	 */
	public SolicitarCadastroVeiculoMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset() {
		obj = new SolicitacaoCadastroVeiculo();
		publico = false;
		disableSubtipo = false;
		disableTipoIdentificador = false;
		mostrarSimplificado = false;
	}
	
	/**
	 * Responsável por inicializar a solicitação do cadastro de um veículo
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacao() throws DAOException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_VEICULO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de veículos.");
			return null;
		}
		
		iniciarOperacao();
		reset();
		
		obj.getSubtipoProducao().setId(SubtipoProducao.ARTIGO_EM_PERIODICO);
		obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().setId(FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao().getISSN());
		disableSubtipo = true;
		disableTipoIdentificador = true;
		
		consultador.reset();
		
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Responsável por inicializar a solicitação do cadastro de um veículo
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacaoAPCN() throws DAOException {
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_VEICULO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de veículos.");
			return null;
		}
		
		iniciarOperacao();
		reset();
		consultador.reset();
		long idProposta = getParameterLong("idProposta");
		PropostaProgramaAdapter prop = FacadeFabricaDominio.getFabricaPcn().newPropostaPrograma();
		prop = dao.findByPrimaryKey(prop.getClass(), idProposta);
		obj.setPropostaPrograma(prop);
		obj.setIdPropostaPrograma(prop.getId());
		
		obj.getSubtipoProducao().setId(SubtipoProducao.ARTIGO_EM_PERIODICO);
		obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().setId(FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao().getISSN());
		disableSubtipo = true;
		disableTipoIdentificador = true;
		
		return redirect(SOLICITACAO_APCN);
	}
	
	/**
	 * Responsável por solicitar o cadastro do veículo
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public String cadastrar(Boolean portalPublico) throws NegocioException, DAOException {
		try {
			
			boolean isSolicitacaoPrograma = ValidatorUtil.isNotEmpty(getUsuarioLogado());
			
			if (isSolicitacaoPrograma)
				checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
				
			if(!validate(portalPublico))
				return null;
			
			identificaRelacionamentoSolicitante();
			populaVariaveisSolicitacaoCadastroVeiculo();
			
			SolicitacaoCadastroVeiculo solicitacaoAnterior = getDao(SolicitacaoCadastroVeiculoDao.class).findSolicitacaoCadastroVeiculo(obj.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());
			
			processador.solicitar(obj);
			
			if (ValidatorUtil.isNotEmpty(solicitacaoAnterior)) {
				if (solicitacaoAnterior.getStatus().isRecusada())
					addMensagemInformacao("A solicitação de cadastro de veículo foi enviada com sucesso.");
				else if (solicitacaoAnterior.getStatus().isSolicitacaoPendente()) {
					addMensagemAviso("Já existe uma solicitação pendente de homologação para o veículo informado. Para maiores informações, envie um e-mail para qualis@capes.gov.br.");
					populaDadosComprovante(solicitacaoAnterior);
					mostrarSimplificado = true;
				} else
					addMensagemAviso("O veículo com o ISSN informado já se encontra cadastrado na Plataforma Sucupira. ");
			}else
				addMensagemInformacao("A solicitação de cadastro de veículo foi enviada com sucesso.");
			
			finalizarOperacao();
			
			if (isSolicitacaoPrograma)
				return gerarComprovante();
			else
				return gerarComprovanteAPCN();
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}

	private void populaDadosComprovante(SolicitacaoCadastroVeiculo solicitacaoAnterior) {
		TipoIdentificadorVeiculoPublicacaoAdapter tipoIdentificadorVeiculo = FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao();
		tipoIdentificadorVeiculo = getGenericDao().findByPrimaryKey(tipoIdentificadorVeiculo.getClass(), obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId());
		
		obj = getGenericDao().findByPrimaryKey(SolicitacaoCadastroVeiculo.class, solicitacaoAnterior.getId());
		obj.getSolicitacao().setStatus(new StatusSolicitacao(solicitacaoAnterior.getStatus().getStatus()));
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setTipoIdentificadorVeiculo(tipoIdentificadorVeiculo);
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(solicitacaoAnterior.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setIdTipoIdentificadorVeiculo(tipoIdentificadorVeiculo.getId());
	}

	private void populaVariaveisSolicitacaoCadastroVeiculo() {
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(obj.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado().toUpperCase());
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setSolicitacaoCadastroVeiculo(obj);
		obj.getSolicitacao().setObservacao(obj.getDescricao());
		obj.setSubtipoProducao(getGenericDao().findByPrimaryKey(obj.getSubtipoProducao()));
		obj.setTipoProducaoQualis(obj.getSubtipoProducao().getTipoProducaoQualis());			
		
		TipoIdentificadorVeiculoPublicacaoAdapter tipoIdentificadorVeiculo = FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao();
		tipoIdentificadorVeiculo = getGenericDao().findByPrimaryKey(tipoIdentificadorVeiculo.getClass(), obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId());
		
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setTipoIdentificadorVeiculo(tipoIdentificadorVeiculo);
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setIdTipoIdentificadorVeiculo(tipoIdentificadorVeiculo.getId());
		obj.getIdentificadorSolicitacaoCadastroVeiculo().setSubtipo(obj.getSubtipoProducao());
	}

	private void identificaRelacionamentoSolicitante() {
		if (isModuloCoordenadorPrograma() && obj.getPropostaPrograma() == null) {				
			obj.getSolicitacao().setRelacionamento(getUsuarioLogado().getRelacionamento());
			obj.getSolicitacao().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
		} else if (isModuloProReitor() && obj.getPropostaPrograma() == null) {
			obj.getSolicitacao().setRelacionamento((RelacionamentoPessoa) getUsuarioLogado().getProReitor());
			obj.getSolicitacao().setProgramaInstituicaoEnsino(null);
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(Boolean portalPublico) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNmVeiculo(), "Título", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNmVeiculo(), 255, "Título", lista);
		ValidatorUtil.validateRequired(obj.getSubtipoProducao(), "Subtipo de Produção - Tipo de Veículo", lista);
		
		if(ValidatorUtil.validateRequired(obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo(), "Tipo do Identificador", lista) && ValidatorUtil.validateRequired(obj.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado(), "Valor do Identificador", lista)){
			
			String cdIR = obj.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado();
			if(ValidatorUtil.isNotEmpty(cdIR)){
				TipoIdentificadorVeiculoPublicacaoAdapter tipoIdent = obj.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo();
				
				if(tipoIdent.isIssn()){
					if(!StringUtil.isIssn(cdIR)){
						lista.addErro("O formato do ISSN informado não é válido.");
					}
				}else if(tipoIdent.isIsbn()){
					if(!StringUtil.isIsbn(cdIR)){
						lista.addErro("O formato do ISBN informado não é válido. O ISBN deve ter 10 ou 13 dígitos numéricos. O ISBN-10 pode terminar com dígito 'X'.");
					}
				}
			}
		}

		if(ValidatorUtil.isNotEmpty(obj.getDescricao()))
			ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		if (!portalPublico)
			confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovante() throws DAOException {
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());		
			obj.getSolicitacao().setPrograma((Programa) getUsuarioLogado().getPrograma());
		}
		
		obj.setSubtipoProducao(getGenericDao().findByPrimaryKey(obj.getSubtipoProducao()));
		
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação na APCN
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovanteAPCN() throws DAOException {
		obj.setSubtipoProducao(getGenericDao().findByPrimaryKey(obj.getSubtipoProducao()));
		
		return redirect(COMPROVANTE_APCN);
	}
	
	/**
	 * Método responsável por iniciar a consulta de solicitação 
	 */
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
		}
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_VEICULO);
		consultador.setDisabledTipo(true);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = new SolicitacaoCadastroVeiculo();
		obj.setSolicitacao(solicitacao);
		
		if(!ValidatorUtil.isEmpty(obj.getSolicitacao().getIes().getNmPessoa())){
			nomeIes = obj.getSolicitacao().getIes().getNmPessoa();
		}else {
			nomeIes = "-";
		}
		
		if(!ValidatorUtil.isEmpty(obj.getSolicitacao().getPrograma().getNome())){
			nomePrograma = obj.getSolicitacao().getPrograma().getNome();
		}else {
			nomePrograma = "-";
		}		
	}

	/**
	 * Método responsável por finalizar a consulta
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		iniciarOperacao();
		
		SolicitacaoCoordenador solCoord = obj.getSolicitacao();
		boolean temValor = dao.temValor(solCoord.getId());
			
		if (temValor)
			obj = dao.findBySolicitacaoCoordenador(solCoord.getId());
		else{ 
			obj = dao.findBySolicitacaoCoordenadorIdentNull(solCoord.getId());
		}
		
		if(!ValidatorUtil.isEmpty(obj)) {
			if(!temValor && !ValidatorUtil.isEmpty(obj.getIdVeiculoPublicacao())){
				IdentificadorVeiculoAdapter iv = getDao(VeiculoPublicacaoAdapterQualisDao.class).findIdentificadorByVeiculo(obj.getIdVeiculoPublicacao());
				
				obj.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
				obj.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(iv.getCodigo());
				obj.getIdentificadorSolicitacaoCadastroVeiculo().setTipoIdentificadorVeiculo(iv.getTipo());
			}

			obj.setSolicitacao(dao.findByPrimaryKey(obj.getSolicitacao()));
			
			StatusSolicitacao statusAtual = dao.findStatusAtualBySolicitacao(obj.getId());
			obj.getSolicitacao().setStatus(statusAtual);
			
			obj.setProgramasInteressados(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
			obj.setInstituicoesInteressadas(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
			obj.setInteressados(new ArrayList<InteressadoSolicitacao>());
			obj.getInteressados().addAll(obj.getProgramasInteressados());
			obj.getInteressados().addAll(obj.getInstituicoesInteressadas());						
			
			obj.getSolicitacao().setHistoricoSolicitacao(dao.findHistorico(obj.getId()));
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			if(getParameterBoolean("formulario")!= null) {
				obj.getSolicitacao().setBotaoRetornado(getParameterBoolean("formulario"));
			}
			

 			return redirect(SOLICITACAO);
		}
		
		return cancelar();
	}
	
	/**
	 * Visualiza dados de uma solicitação atraves da APCN
	 * @throws ArqException
	 */
	public String visualizarAPCN() throws ArqException{
		
		iniciarOperacao();
		long idSolicitacao = getParameterLong("idSolicitacao");
		long idProposta = getParameterLong("idProposta");
		if (idSolicitacao > 0){
			obj = dao.findByPrimaryKey(SolicitacaoCadastroVeiculo.class, idSolicitacao);
			SolicitacaoCoordenador solCoord = obj.getSolicitacao();
			boolean temValor = dao.temValor(solCoord.getId());
				
			if (temValor)
				obj = dao.findBySolicitacaoCoordenador(solCoord.getId());
			else {
				obj = dao.findBySolicitacaoCoordenadorIdentNull(solCoord.getId());
				IdentificadorVeiculoAdapter identificador = FacadeFabricaDao.getFabricaQualis().getVeiculoPublicacaoDao().findIdentificadorByVeiculo(obj.getIdVeiculoPublicacao());
				IdentificadorSolicitacaoCadastroVeiculo ident = new IdentificadorSolicitacaoCadastroVeiculo();
				ident.setTipoIdentificadorVeiculo(identificador.getTipo());
				ident.setCdIdentificadorRegistrado(identificador.getCodigo());
				
				obj.setIdentificadorSolicitacaoCadastroVeiculo(ident);
			}
			
			if(!ValidatorUtil.isEmpty(obj)) {
				obj.setSolicitacao(dao.findByPrimaryKey(obj.getSolicitacao()));
				obj.getSolicitacao().setStatus(dao.findStatusAtualBySolicitacao(obj.getId()));			
				obj.setInteressados(dao.findInteressados(obj.getSolicitacao().getId()));
				obj.getSolicitacao().setHistoricoSolicitacao(dao.findHistorico(obj.getId()));
				obj.setUsuarioUltimaAlteracao(getUsuarioPublico().getLogin());
				
				if(getParameterBoolean("formulario")!= null) {
					obj.getSolicitacao().setBotaoRetornado(getParameterBoolean("formulario"));
				}
				
				if (idProposta > 0){					
					PropostaProgramaAdapter prop = FacadeFabricaDominio.getFabricaPcn().newPropostaPrograma();					
					obj.setPropostaPrograma(dao.findByPrimaryKey(prop.getClass(), idProposta));					
					obj.setIdPropostaPrograma(obj.getPropostaPrograma().getId());
				}
				publico = true;
				return redirect(SOLICITACAO_APCN);
			}
		}
		return cancelar();
		
	}
	
	/**
	 * Responsável por cancelar a operação de solicitação de cadastro
	 */
	public String cancelar() {
		reset();
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Responsável por reenviar uma solicitação de cadastro de veículo
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String reEnviar(Boolean portalPublico) throws NegocioException, DAOException {
		try {
			
			boolean isSolicitacaoPrograma = ValidatorUtil.isEmpty(obj.getPropostaPrograma());
			
			if (isSolicitacaoPrograma)
				checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);

			if(!validate(portalPublico))
				return null;			
			
			populaVariaveisSolicitacaoCadastroVeiculo();
			
			processador.reEnviar(obj);
			addMensagemInformacao("A solicitação de cadastro de veículo foi enviada com sucesso.");

			mostrarSimplificado = true;
			finalizarOperacao();
			
			if (isSolicitacaoPrograma)
				return gerarComprovante();
			else
				return gerarComprovanteAPCN();
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Prepara para reenviar uma solicitação pelo portal público
	 * @return
	 * @throws ArqException 
	 */
	public String iniciarReenviarPublico() throws ArqException{		
		/*
		if (!getDao(CalendarioEventoDao.class).calendarioAtivoSolicitacoes(Evento.CADASTRO_VEICULO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de veículos.");
			return null;
		}
		*/
		iniciarOperacao();
		reset();
		consultador.reset();
		long idProposta = getParameterLong("idProposta");
		
		PropostaProgramaAdapter pp = FacadeFabricaDominio.getFabricaPcn().newPropostaPrograma();
		pp.setId(idProposta);
		obj.setPropostaPrograma(pp);
		obj.setIdPropostaPrograma(pp.getId());
		obj.getSolicitacao().setBotaoRetornado(true);
		
		disableSubtipo = true;
		
		return visualizarAPCN();
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de cadastro de veículo
	 * 
	 * @return
	 */
	public boolean isPermiteEnviar() {
		if(consultador.isView())
			return false;
		else if(isAlterar() && obj.getSolicitacao().isBotaoRetornado()){
			return true;
		}
			
		else if(!isAlterar() && obj.getSolicitacao().getStatus() == null)
			return true;
		else
			return false;
	}
	
	/**
	 * Verifica se a solicitação está em homologação
	 * 
	 * @return
	 */
	public boolean isHomologacao(){
		Boolean homologar = getParameterBoolean("homologar");
		
		return homologar != null && homologar;
	}	
	
	/**
	 * Retorna a instituição de ensino que solicitação o cadastro de veículo
	 * 
	 * @return
	 */
	public String getInstituicaoEnsino(){
		if(isModuloCoordenadorPrograma()) {		
			return getUsuarioLogado().getIes().getNmPessoa();
		}
		return "-";
	}
	
	/**
	 * Retorna programa que solicitação o cadastro de veículo
	 * 
	 * @return
	 */
	public String getPrograma(){
		if(isModuloCoordenadorPrograma()) {		
			return getUsuarioLogado().getPrograma().getNome();
		}
		return "-";
	}
	
	/*
	public List<SelectItem> getTiposProducaoQualis() throws DAOException, Exception{
		return toSelectItens(getDao(TipoProducaoQualisDao.class).findTiposProducaoQualisComIdentificadores(), "id", "nmTipoProducao");
	}
	*/
	
	/**
	 * Recupera os veículos pelo sub tipo de produção
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getTiposIdentificadorVeiculosBySubTipoProducao() throws DAOException, Exception{
		if(!ValidatorUtil.isEmpty(obj.getSubtipoProducao())) {
			TipoProducaoQualis  tipoProducaoQualis = getGenericDao().findByPrimaryKey(obj.getSubtipoProducao()).getTipoProducaoQualis();
			return toSelectItens(FacadeFabricaDao.getFabricaQualis().getITipoIdentificadorVeiculoPublicacaoDao().findByTipoProducao(tipoProducaoQualis.getId()), "id", "sigla");
		}
		return new ArrayList<SelectItem>();
	}

	public boolean isPublico() {
		return publico;
	}

	public void setPublico(boolean publico) {
		this.publico = publico;
	}

	public boolean isDisableSubtipo() {
		return disableSubtipo;
	}

	public void setDisableSubtipo(boolean disableSubtipo) {
		this.disableSubtipo = disableSubtipo;
	}

	public boolean isDisableTipoIdentificador() {
		return disableTipoIdentificador;
	}

	public void setDisableTipoIdentificador(boolean disableTipoIdentificador) {
		this.disableTipoIdentificador = disableTipoIdentificador;
	}

	public boolean isMostrarSimplificado() {
		return mostrarSimplificado;
	}

	public void setMostrarSimplificado(boolean mostrarSimplificado) {
		this.mostrarSimplificado = mostrarSimplificado;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomeCodigoPrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}
		
	
	
}
