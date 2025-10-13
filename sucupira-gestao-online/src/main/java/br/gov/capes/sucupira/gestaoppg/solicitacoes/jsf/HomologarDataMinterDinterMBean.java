package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.SolicitacaoAlteracaoDataMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoDataMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaDataMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
/**
 * 
 * Responsável por realizar a homologação da solicitação de início de funcionamento de programa minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class HomologarDataMinterDinterMBean  extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final String TRANSACAO_INICIO = "minterDinter_inicioFuncionamentoProjeto_homologar";
	
	private static final String TRANSACAO_FIM = "minterDinter_alteracaoFimProjeto_homologar";

	private final static String HOMOLOGACAO_INICIO = "/portais/ies/inicio_minter_dinter/formHomologar";
	
	private final static String COMPROVANTE_INICIO = "/portais/ies/inicio_minter_dinter/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;

	/** Responsável pelas consultas referentes as solicitações associadas ao coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	@Inject
	private SolicitacaoAlteracaoDataMinterDinterDao solicitacaoDataMinterDinter;
	
	/** Responsável pelas validações de regra de negócio de início e fim de funcionamento de minter/dinter */
	@Inject 
	private ProcessadorMudancaDataMinterDinter processador;
	
	/** Realiza as validações de informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas gerais de solicitações referentes ao consultador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Lista com os programas minter e/ou dinter a serem homologados */
	private List<ProgramaMinterDinter> programas;
	
	/** Indica se a operação é da data de início */
	private boolean inicio;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		programas = new ArrayList<ProgramaMinterDinter>();
		arquivoSolicitacaoAlteracao = null;
	}	
	
	@Override
	public String iniciarConsulta() throws Exception {
		inicio = getParameterBoolean("inicio");
		if (inicio)
			checkTransacao(TRANSACAO_INICIO);
		else
			checkTransacao(TRANSACAO_FIM);
		
		reset();

		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(isModuloProReitor()){
			consultador.setRenderedIes(true);
			
			if(inicio && !consultador.isHomologacao()) {
				consultador.getListaStatus().add(new StatusSolicitacao(StatusSolicitacao.ENVIADA));
				consultador.getListaStatus().add(new StatusSolicitacao(StatusSolicitacao.AUTORIZADA));
				consultador.getListaStatus().add(new StatusSolicitacao(StatusSolicitacao.HOMOLOGADA));
				consultador.getListaStatus().add(new StatusSolicitacao(StatusSolicitacao.RETORNADA));
				consultador.getListaStatus().add(new StatusSolicitacao(StatusSolicitacao.RECUSADA));
			}

			if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
				consultador.setIes(getUsuarioLogado().getIes());
				consultador.setCheckIes(true);
				consultador.setDisabledIes(true);
			} else {
				consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
				consultador.setCheckIes(false);
				consultador.setDisabledIes(false);
			}
			
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.ENVIADA);
		}else if(isModuloGestaoPPG()){
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(inicio ? TipoSolicitacao.INICIO_MINTER_DINTER : TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else {
			if(consultador.getTipo() == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES)
				consultador.setDisabledTipo(false);
			
			return consultador.redirectConsulta();
		}
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
		
		iniciarOperacao();
		
		if(obj.getTipo().getId() == TipoSolicitacao.INICIO_MINTER_DINTER)
			inicio = true;
		else if (obj.getTipo().getId() == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES || obj.getTipo().getId() == TipoSolicitacao.FIM_MINTER_DINTER)
			inicio = false;
		else {
			addMensagemErro("Não foi possível identificar a solicitação selecionada. Por favor, tente novamente.");
			return null;
		}
		
		obj.setSolicitacaoAlteracaoMinterDinter(solicitacaoDataMinterDinter.findMinterDinterBySolicitacao(obj.getId()));
		obj.setPrograma(obj.getSolicitacaoAlteracaoMinterDinter().iterator().next().getMinterDinter().getPrograma());
		
		programas = new ArrayList<ProgramaMinterDinter>();
		for (SolicitacaoAlteracaoDataMinterDinter sol : obj.getSolicitacaoAlteracaoMinterDinter()){
			if (sol.getMinterDinter().getInicio() != null)
				sol.getMinterDinter().setNovaDataInicio(sol.getMinterDinter().getInicio());
			else
				sol.getMinterDinter().setNovaDataInicio(sol.getDataInicioNova());
			sol.getMinterDinter().setNovaDataFim(sol.getDataFimNova());
			programas.add(sol.getMinterDinter());	
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		carregarDocumentos();
		
		return redirect(HOMOLOGACAO_INICIO);
	}
	
	/**
	 * Método responsável pelo carregamento de documentos associados a Solicitação
	 * 
	 * @throws ArqException
	 */
	private void carregarDocumentos() throws ArqException {
		List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		for (SolicitacaoDocumento d : documentos) {
			try {
				if (d.getTipoDocumento().getId() == TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO) {
					arquivoSolicitacaoAlteracao = arquivoMBean.getArquivo(d.getIdDocumento());
					d.setArquivo(arquivoSolicitacaoAlteracao);
					obj.getDocumentos().add(d);
				}
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	/**
	 * Responsável realizar a homologação da solicitação de alteração do curso/programa
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ArqException 
	 */
	public String homologar() throws ArqException, Exception{
		try {
			checkTransacao(TRANSACAO_INICIO,TRANSACAO_FIM);
			
			if(!validate())
				return null;
			
			if(isModuloProReitor()){
				processador.autorizar(obj);
				addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
						" foi autorizada e enviada com sucesso.");
			}
			else{
				processador.homologar(obj);
				addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
						" foi homologada com sucesso.");
			}
			
			finalizarOperacao();
			
			return gerarComprovanteInicio();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String retornar() throws ArqException{
		try {
			checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
			
			if(!validate())
				return null;
			
			processador.retornar(obj);
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovanteInicio();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recusar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String recusar() throws ArqException{
		try {
			checkTransacao(TRANSACAO_INICIO, TRANSACAO_FIM);
			
			if(!validate())
				return null;
			
			processador.recusar(obj);
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi recusada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovanteInicio();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getObservacao(), "Descrição", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesInicioPendentes() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.INICIO_MINTER_DINTER);
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesFimPendentes() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação de data de inicio do minter/dinter pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesInicioPendentesProReitor() {
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.INICIO_MINTER_DINTER, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação de data de fim do minter/dinter pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesFimPendentesProReitor() {
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovanteInicio(){
		return redirect(COMPROVANTE_INICIO);
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de homologação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR))
			return "Portal da Instituição de Ensino";
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return "Gestão de Programas";
		else
			return "";
	}

	public boolean isApenasVisualizar(){
		if(!consultador.isHomologacao())
			return true;
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && obj.getStatus().isRetornada())
			return false;
		if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getStatus().isEnviado())
			return false;
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getStatus().isAutorizado())
			return false;
		else
			return true;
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
	
	public List<ProgramaMinterDinter> getProgramas() {
		return programas;
	}

	public void setProgramas(List<ProgramaMinterDinter> programas) {
		this.programas = programas;
	}

	public boolean isInicio() {
		return inicio;
	}

	public void setInicio(boolean inicio) {
		this.inicio = inicio;
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}
