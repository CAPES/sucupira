package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.converter.CnpjConverter;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CNAEDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.NaturezaJuridicaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.SolicitacaoProgramaFomentoExternoDao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorSolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf.ConsultadorSolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf.ConsultadorSolicitacaoMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * MBean que controla as solicitações do programa formento externo
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class SolicitacaoProgramaFomentoExternoMBean extends SucupiraMBean<SolicitacaoProgramaFomentoExterno> implements ConsultadorSolicitacaoCoordenador{

	private static final String CADASTRO = "/portais/coord_programa/solicitacaoProgramaFomento/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/solicitacaoProgramaFomento/comprovanteSolicitacao";
	
	private static final String LISTAGEM = "";
	
	private static final String TRANSACAO = "portais.coordPrograma.solicitarProgramaFomentoExterno";
	
	private static final String TRANSACAO_PRO_REITOR = "portais.proReitor.solicitarProgramaFomentoExterno";
	
	/** Responsável pelas validações de regra referentes a solicitação de Programa de fomento
	 * externo */
	@EJB
	private ProcessadorSolicitacaoProgramaFomentoExterno processador;
	
	/** Responsável pelas operações referentes ao as solicitações de consultador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Representa a confirmação de CPF */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas referentes ao programa de fomento externo */
	@Inject
	private ProgramaFomentoExternoDao programaFomentoExternoDao;
	
	/** Indica a seleção de Financiador */
	private Financiador financiadorSelecionado;
	
	/** Identificador do financiador usado  */
	private Long idFinanciador;
	
	/** Representa a visualização de pessoa jurídica */
	private PessoaJuridica pessoaJuridicaVisualizado;
	
	/** Representa a visualização de pessoa física */
	private PessoaFisica pessoaFisicaVisualizado;
	
	/**
	 * Construtor padrão
	 */
	public SolicitacaoProgramaFomentoExternoMBean(){
		init();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void init(){
		obj = new SolicitacaoProgramaFomentoExterno();
		
		obj.setSolicitacao(new SolicitacaoCoordenador());
		
		financiadorSelecionado = new Financiador();
		financiadorSelecionado.setPapelPessoa(new PapelPessoa());
		financiadorSelecionado.getPapelPessoa().setPessoa(new PessoaJuridica());
	}
	
	/**
	 * Método responsável por inicializar a consulta
	 */
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			consultador.setCheckIes(true);
		}
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		
		
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO);
		consultador.setDisabledTipo(true);
		
		return consultador.redirectConsulta();
	}

	/**
	 * Método responsável por selecionar uma solicitação
	 */
	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj.setSolicitacao(solicitacao);
	}

	/**
	 * Método responsável por concluir a consulta realizada
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		iniciarOperacao();
		
		SolicitacaoCoordenador sol = obj.getSolicitacao();
		
		// setando apenas a descrição, pois o obj 'sol' possui transients preenchidos e a consulta geral da erro ao trazer o campo de descrição.
		sol.setDescricao(getDao(SolicitacaoCoordenadorDao.class).findById(sol.getId()));
		
		obj = getDao(SolicitacaoProgramaFomentoExternoDao.class).findSolicProgFomentoByiDSolicitacao(obj.getSolicitacao().getId());
		obj.setSolicitacao(sol);
		
		obj.getSolicitacao().setHistoricoSolicitacao(getDao(HistoricoSolicitacaoDao.class).findHistorico(obj.getSolicitacao().getId()));
		
		obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		financiadorSelecionado = obj.getFinanciador();
		
		if(financiadorSelecionado.getPapelPessoa().getPessoa() instanceof PessoaJuridica){
			pessoaJuridicaVisualizado = getGenericDao().findByPrimaryKey(PessoaJuridica.class, financiadorSelecionado.getPapelPessoa().getPessoa().getId());
			financiadorSelecionado.setPessoaFisicaSelecionada(false);
		}else{
			pessoaFisicaVisualizado = getGenericDao().findByPrimaryKey(PessoaFisica.class, financiadorSelecionado.getPapelPessoa().getPessoa().getId());
			financiadorSelecionado.setPessoaFisicaSelecionada(true);
			CorreioEletronico email = getDao(PessoaFisicaDao.class).findEmailPessoaFisica(pessoaFisicaVisualizado.getId());
			pessoaFisicaVisualizado.setCorreioEletronico(email);
		}
		preencherIdentificadorRegistrado();
		
		return redirect(CADASTRO);
	}
	
	/**
	 * Inicia dados para a solicitação dado um financiador
	 * 
	 * @param idFinanciador
	 * @throws DAOException 
	 */
	public String iniciarSolicitacaoComFinanciador(long idFinanciador) throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de programa de fomento externo.");
			return null;
		}

		init();
		consultador.reset();
		
		iniciarOperacao();
		
		this.idFinanciador = idFinanciador;
		
		financiadorSelecionado = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		if(financiadorSelecionado.getPessoa() instanceof PessoaFisica){
			
			pessoaFisicaVisualizado = (PessoaFisica) financiadorSelecionado.getPapelPessoa().getPessoa();
			financiadorSelecionado.setPessoaFisicaSelecionada(true);
			pessoaFisicaVisualizado = getGenericDao().findByPrimaryKey(PessoaFisica.class, pessoaFisicaVisualizado.getId());
			CorreioEletronico email = getDao(PessoaFisicaDao.class).findEmailPessoaFisica(pessoaFisicaVisualizado.getId());
			pessoaFisicaVisualizado.setCorreioEletronico(email);
		}else{
			
			pessoaJuridicaVisualizado = (PessoaJuridica) financiadorSelecionado.getPapelPessoa().getPessoa();
			financiadorSelecionado.setPessoaFisicaSelecionada(false);
			pessoaJuridicaVisualizado = getGenericDao().findByPrimaryKey(PessoaJuridica.class, pessoaJuridicaVisualizado.getId());
		}
	
		if(idFinanciador == 0)
			addMensagemErro("Financiador: Campo Obrigatório não informado.");
		else if(financiadorSelecionado.getDhFim() != null)
				addMensagemErro("Não é possível associar um programa de fomento a um financiador inativo.");
		
		preencherIdentificadorRegistrado();
		
		return redirect(CADASTRO);
		
	}
	
	/**
	 * Método responsável por inicializar a solicitação de cadastro de programa
	 * 
	 * @return
	 */
	public String iniciarSolicitacao(){
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de programa de fomento externo.");
			return null;
		}

		init();
		consultador.reset();
		
		iniciarOperacao();
		return redirect(CADASTRO);
	}
	
	/**
	 * Método responsável por iniciar a alteração
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preAlterar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		obj = model.getRowData();
		
		return redirect(CADASTRO);
	}
	
	/**
	 * Método responsável por realizar a alteração de solicitação de programa de fomento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterar() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		if(!validate())
			return null;
		
		obj.getSolicitacao().setRelacionamento(getUsuarioLogado().getRelacionamento());
		obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		processador.alterarSolicitacaoProgramaFomentoExterno(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Solicitação de Programa de fomento");
		
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por realizar o cadastro de programa de fomento externo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		obj.setNmProgramaExterno(obj.getNmProgramaExterno().trim());
		
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
			obj.getSolicitacao().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
		} else if(isModuloProReitor()) {
			RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
			relPessoa.setId(getUsuarioLogado().getProReitor().getId());
			obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
			obj.getSolicitacao().setProgramaInstituicaoEnsino(null);
		}
		
		
		if(!validate())
			return null;
		
		obj.setFinanciador(financiadorSelecionado);
		obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());		
		
		processador.solicitar(obj);
		
		if(obj.getInteressados()!= null && !obj.getInteressados().isEmpty()){
			addMensagemInformacao("Já existe uma solicitação de cadastro para o programa de fomento externo informado, porém sua solicitação será contabilizada e enviada para a CAPES.");
		}else
			addMensagemInformacao("A solicitação de cadastro de programa de fomento externo foi enviada com sucesso.");
		
		finalizarOperacao();
		return gerarComprovante();
	}
	
	/**
	 * Método responsável por selecionar um financiador para ser associado a um programa de fomento
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void selecionarFinanciador(AjaxBehaviorEvent e) throws Exception{
		if(ValidatorUtil.isEmpty(financiadorSelecionado) || ValidatorUtil.isEmpty( financiadorSelecionado.getPapelPessoa().getPessoa().getNmPessoa()))
			addMensagemErro("Financiador: Campo Obrigatório não informado.");
		
		financiadorSelecionado = getGenericDao().findByPrimaryKey(Financiador.class, financiadorSelecionado.getId());
		if(financiadorSelecionado.getPessoa() instanceof PessoaFisica){
			
			pessoaFisicaVisualizado = (PessoaFisica) financiadorSelecionado.getPapelPessoa().getPessoa();
			financiadorSelecionado.setPessoaFisicaSelecionada(true);
			pessoaFisicaVisualizado = getGenericDao().findByPrimaryKey(PessoaFisica.class, pessoaFisicaVisualizado.getId());
			CorreioEletronico email = getDao(PessoaFisicaDao.class).findEmailPessoaFisica(pessoaFisicaVisualizado.getId());
			pessoaFisicaVisualizado.setCorreioEletronico(email);
		}else{
			
			pessoaJuridicaVisualizado = (PessoaJuridica) financiadorSelecionado.getPapelPessoa().getPessoa();
			financiadorSelecionado.setPessoaFisicaSelecionada(false);
			pessoaJuridicaVisualizado = getGenericDao().findByPrimaryKey(PessoaJuridica.class, pessoaJuridicaVisualizado.getId());
		}
	
		if(financiadorSelecionado.getId() == 0)
			addMensagemErro("Financiador: Campo Obrigatório não informado.");
		else if(financiadorSelecionado.getDhFim() != null)
				addMensagemErro("Não é possível associar um programa de fomento a um financiador inativo.");
	}
	
	/**
	 * Método responsável pelo preenchimento das informações referentes a os documentos do Financiador
	 */
	public void preencherIdentificadorRegistrado(){
		List<IdentificadorRegistrado> listaIdentificadores = (List<IdentificadorRegistrado>) financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados();
		
		if(financiadorSelecionado.getPessoa().getPais().isPaisBrasil()){
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
					financiadorSelecionado.getPessoa().setIdentificadorRegistrado(i);
					break;
				}
			}
		}else{
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
					financiadorSelecionado.getPessoa().setIdentificadorRegistrado(i);
					break;
				}
			}
		}
	}
	
	/**
	 * Método responsável por realizar o envio de solicitação de cadastro de programa de fomento externo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String reEnviar() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
			obj.getSolicitacao().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
		} else if(isModuloProReitor()) {
			RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
			relPessoa.setId(getUsuarioLogado().getProReitor().getId());
			obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
			obj.getSolicitacao().setProgramaInstituicaoEnsino(null);
		}
		
		
		if(!validate())
			return null;
		
		obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		getGenericDao().clearSession();
		try {
			processador.reEnviar(obj);
		
		addMensagemInformacao("A solicitação de cadastro de programa de fomento externo foi enviada com sucesso.");
		
		finalizarOperacao();
		
		return gerarComprovante();
		} catch (NegocioException e) {

			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Método responsável pela exibição de CPF referente ao Financiador
	 * 
	 * @return
	 */
	public String mostrarNumeroIdentificadorRegistrado(){
		String retorno = "";
		IdentificadorRegistrado identificadorRegistrado = null;
		
		if(financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados() != null && !financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados().isEmpty()){
			List<IdentificadorRegistrado> listaIdentificadores = (List<IdentificadorRegistrado>) financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados();
			
			if(financiadorSelecionado.getPessoa().getPais().isPaisBrasil()){
				long tpIdentificador = 0;
				if(financiadorSelecionado.getPapelPessoa().getPessoa() instanceof PessoaJuridica)
					tpIdentificador = TipoIdentificadorRegistrado.CNPJ;
				else 
					tpIdentificador = TipoIdentificadorRegistrado.CPF;
				
				for(IdentificadorRegistrado i : listaIdentificadores){
					if(i.getTipoIdentificadorRegistrado().getId() == tpIdentificador){
						identificadorRegistrado = i;
						break;
					}
				}
			}else{
				for(IdentificadorRegistrado i : listaIdentificadores){
					if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
						identificadorRegistrado = i;
						break;
					}
				}
			}
			retorno = identificadorRegistrado.getNumeroIdentificadorRegistrado();
		}
		
		
		if(identificadorRegistrado != null && identificadorRegistrado.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
			CnpjConverter cnpj = new CnpjConverter();
			
			retorno = cnpj.getAsString(null, null, retorno);
		}
		
		return retorno;
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos 
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean validate() throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		RelacionamentoPessoa relSolicitante = null;
		if(isModuloCoordenadorPrograma()) {
			relSolicitante = (getUsuarioLogado().getRelacionamento());			
		} else if(isModuloProReitor()) {			
			RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
			relPessoa.setId(getUsuarioLogado().getProReitor().getId());
			relSolicitante = relPessoa;			
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		if(financiadorSelecionado.getId() == 0)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Financiador");
		else{
			if(financiadorSelecionado.getPapelPessoa().getPessoa().getId() == ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_PESSOA_CAPES))
				lista.addErro("O financiador CAPES não é permitido.");
		}
		
		ValidatorUtil.validateRequired(obj.getNmProgramaExterno(), "Programa Fomento Externo", lista);
		
		ValidatorUtil.validateRequired(obj.getSgProgramaExterno(), "Sigla", lista);
		
		ValidatorUtil.validateRequired(obj.getSolicitacao().getDescricao(), "Justificativa", lista);
		
		ValidatorUtil.validateMaxCaracteres(obj.getSolicitacao().getDescricao(), 4000, "Justificativa", lista);
		
		
		if(!ValidatorUtil.isEmpty(financiadorSelecionado) && !ValidatorUtil.isEmpty(obj.getNmProgramaExterno()) &&
				!ValidatorUtil.isEmpty(programaFomentoExternoDao.findProgramaFomentoExternoByFinanciador(financiadorSelecionado.getId(), obj.getNmProgramaExterno()))) {
			addMensagemErro("O programa de fomento externo solicitado já foi aprovado para uso pela CAPES.");
			return false;
		}
		
		SolicitacaoProgramaFomentoExterno sol = getDao(SolicitacaoProgramaFomentoExternoDao.class).findSolicitacaoProgFomentoExistente(obj.getNmProgramaExterno(), financiadorSelecionado.getId());
		
		if(sol != null){
			List<HistoricoSolicitacao> historicoSolicitacao = (List<HistoricoSolicitacao>) sol.getSolicitacao().getHistoricoSolicitacao();
			
			if(sol.getId() != obj.getId()){
				
				
					if(( 
							sol.getSolicitacao().getRelacionamento().getId() == relSolicitante.getId() ||
							getDao(InteressadoSolicitacaoDao.class).existeInteressado(sol.getSolicitacao().getId(), obj.getSolicitacao().getRelacionamento().getId()))){
						addMensagemErro("Já existe uma solicitação pendente de homologação para o programa de fomento externo informado.");
						
						return false;
					}
				
					
				
				
				
			}
			for (HistoricoSolicitacao historicoSolicitacao2 : historicoSolicitacao) {
				getDao(HistoricoSolicitacaoDao.class).detach(historicoSolicitacao2);
			}
			
		}
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Responsável pela visualização de programa de fomento externo
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		long idProgramaFomentoExterno = getParameterLong("idProgramaFomentoExterno");
		
		obj = getGenericDao().findByPrimaryKey(SolicitacaoProgramaFomentoExterno.class, idProgramaFomentoExterno);
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de descredenciamento
	 * 
	 * @return
	 */
	public boolean isPermiteEnviar(){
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
	 * Método responsável pela geração de comprovante referente a solicitação de programa de fomento
	 * externo
	 * 
	 * @return
	 * @throws DAOException
	 */
	private String gerarComprovante() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);		
		
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
			obj.getSolicitacao().setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			obj.getSolicitacao().setIes(getUsuarioLogado().getProReitor().getIesAtual());
		}		
		
		obj.getSolicitacao().setSolicitacaoAlteracaoCurso(getDao(SolicitacaoCoordenadorDao.class).findCursosBySolicitacao(obj.getSolicitacao().getId()));
		
		financiadorSelecionado = obj.getFinanciador();

		return redirect(COMPROVANTE);
	}
	
	public Collection<SelectItem> getAllComboNaturezaJuridica() throws DAOException, Exception{
		return toSelectItens(getDao(NaturezaJuridicaDao.class).findAllProjetado(), "id", "nmNaturezaJuridica");
	}
	
	public Collection<SelectItem> getAllCNAEClasse() throws DAOException, Exception{
		return toSelectItens(getDao(CNAEDao.class).findAllProjetado(), "id", "nmClasseCNAE");
	}
	
	public Financiador getFinanciadorSelecionado() {
		return financiadorSelecionado;
	}

	public void setFinanciadorSelecionado(Financiador financiadorSelecionado) {
		this.financiadorSelecionado = financiadorSelecionado;
	}

	public PessoaJuridica getPessoaJuridicaVisualizado() {
		return pessoaJuridicaVisualizado;
	}

	public void setPessoaJuridicaVisualizado(
			PessoaJuridica pessoaJuridicaVisualizado) {
		this.pessoaJuridicaVisualizado = pessoaJuridicaVisualizado;
	}

	public PessoaFisica getPessoaFisicaVisualizado() {
		return pessoaFisicaVisualizado;
	}

	public void setPessoaFisicaVisualizado(PessoaFisica pessoaFisicaVisualizado) {
		this.pessoaFisicaVisualizado = pessoaFisicaVisualizado;
	}
	
	/**
	 * Retorna o endereço eletrônico referente ao Financiador
	 * 
	 * @return
	 */
	public String getEnderecoEletronico() {
		EnderecoURL enderecoUrlVisualizado = getDao(EnderecoURLDao.class).findEnderecoByPessoa(financiadorSelecionado.getPapelPessoa().getPessoa().getId());
		if(enderecoUrlVisualizado != null){
			return enderecoUrlVisualizado.getDsUrl();
		}
		return "";
	}

	public Long getIdFinanciador() {
		return idFinanciador;
	}

	public void setIdFinanciador(Long idFinanciador) {
		this.idFinanciador = idFinanciador;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
	
}
