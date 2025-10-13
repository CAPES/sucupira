package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorInicioFuncionamentoCurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação da solicitação de início de funcionamento de curso
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class HomologarInicioFuncCursoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final String TRANSACAO_DAV = "gestaoppg.homologacoes.homologarRegistroFuncionamentoCurso";

	private static final String TRANSACAO_PROREITOR = "portais.proReitor.homologarRegistroFuncionamentoCurso";

	private final static String HOMOLOGACAO = "/portais/ies/inicio_func_curso/formHomologar";
	
	private final static String COMPROVANTE = "/portais/ies/inicio_func_curso/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Responsável pelas consultas referentes as solicitações associadas ao coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra de negócio de início de funcionamento de curso */
	@Inject 
	private ProcessadorInicioFuncionamentoCurso processador;
	
	/** Realiza as validações de informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas gerais de solicitações referentes ao consultador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/**
	 * Indica qual é a operação atual
	 */
	
	/**
	 * Construtor padrão
	 */
	public HomologarInicioFuncCursoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		arquivoSolicitacaoAlteracao = null;
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesPendentes() {
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO);
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesPendentesProReitor() {
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO_PROREITOR, 
				TRANSACAO_DAV, "gestaoppg_homologacoes_homologarRegistroFuncionamentoCurso_listar","portais.proReitor.homologarDadosColeta");
		
		reset();
		
		obj.setTipo(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO);
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(isModuloProReitor()){
			consultador.setRenderedIes(true);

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
		consultador.setTipo(obj.getTipo().getId());
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_PROREITOR, 
				TRANSACAO_DAV, "gestaoppg_homologacoes_homologarRegistroFuncionamentoCurso_listar","portais.proReitor.homologarDadosColeta");
		
		iniciarOperacao();
		
		obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
		obj.setPrograma(obj.getSolicitacaoAlteracaoCurso().iterator().next().getCurso().getPrograma());
		obj.getPrograma().setCursos(new ArrayList<Curso>());
		
		HashMap<Long, ArrayList<Portaria>> mapPortarias = getDao(PortariaDao.class).findByCurso(SucupiraUtil.getIdsObjetos(obj.getSolicitacaoAlteracaoCurso(), "curso.id"));

		for(SolicitacaoAlteracaoCurso solAltCurso : obj.getSolicitacaoAlteracaoCurso()){
			Curso c = solAltCurso.getCurso();
			c.setPortarias(mapPortarias.get(c.getId()));
			c.setSelecionado(true);
			c.setNovaDataInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
			obj.getPrograma().getCursos().add(c);
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		carregarDocumentos();
		
		return redirect(HOMOLOGACAO);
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
	 * @throws DAOException 
	 */
	public String homologar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_PROREITOR, 
					TRANSACAO_DAV,"portais.proReitor.homologarDadosColeta");
			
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
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}catch (Exception e) {
			addMensagemErro(e.getMessage());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String retornar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_PROREITOR, 
					TRANSACAO_DAV);
			
			if(!validate())
				return null;
			
			processador.retornar(obj);
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recusar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String recusar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_PROREITOR, 
					TRANSACAO_DAV);
			
			if(!validate())
				return null;
			
			processador.recusar(obj);
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi recusada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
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
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		return redirect(COMPROVANTE);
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
