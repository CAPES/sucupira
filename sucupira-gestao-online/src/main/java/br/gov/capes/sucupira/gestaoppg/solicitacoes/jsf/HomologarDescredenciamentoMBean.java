package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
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
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorDescredenciamento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação de descrendeciamento de curso/programa.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarDescredenciamentoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private final static String HOMOLOGACAO = "/portais/ies/descredenciamento/formHomologar";
	
	private final static String COMPROVANTE = "/portais/ies/descredenciamento/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Valida as informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas referentes a solicitação de coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra de negócio referente descredenciamento */
	@EJB
	private ProcessadorDescredenciamento processador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pela consulta geral de solicitação feita pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/**
	 * Indica qual é a operação selecionada: homologar, recusar ou retornar
	 */
	
	/**
	 * Construtor padrão
	 */
	public HomologarDescredenciamentoMBean(){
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
	 * Retorna a quantidade de solicitações de descredenciamentos pendentes de homomologação 
	 * pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapes(){
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
	}
	
	/**
	 * Retorna a quantidade de solicitações de descredenciamentos pendentes de homomologação 
	 * pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitor(){
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao("portais.proReitor.homologarDescredenciamento", 
				"gestaoppg.homologacoes.descredenciamentoPrograma",
				"gestaoppg_homologacoes_descredenciamentoPrograma_listar");
		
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
		}else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV())){
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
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
		checkTransacao("portais.proReitor.homologarDescredenciamento", 
				"gestaoppg.homologacoes.descredenciamentoPrograma", 
				"gestaoppg_homologacoes_descredenciamentoPrograma_listar");
		
		iniciarOperacao();
		
		obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
		if(obj.isSolicitacaoProReitor()) {
			for(SolicitacaoAlteracaoCurso sac : obj.getSolicitacaoAlteracaoCurso()) {
				obj.setPrograma(sac.getCurso().getPrograma());
				break;
			}
		}
		
		for (SolicitacaoAlteracaoCurso solicitacao : obj.getSolicitacaoAlteracaoCurso()) {
			solicitacao.getCurso().setDataDesativacao(solicitacao.getAntigaDataFuncionamento());
			
			solicitacao.getCurso().setSituacao(new SituacaoCurso());
			solicitacao.getCurso().getSituacao().setDataAlteracaoSituacao(solicitacao.getAntigaDataFuncionamento());
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		if(obj.isSolicitacaoCoordenador()) {
			obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));
		}
		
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
	 * Responsável realizar a homologação de descredenciamento do curso/programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String homologar() throws NegocioException, DAOException{
		try {
			checkTransacao("portais.proReitor.homologarDescredenciamento", 
					"gestaoppg.homologacoes.descredenciamentoPrograma");
			
			if(!validate())
				return null;
			
			if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
				processador.autorizar(obj);				
				addMensagemInformacao("A solicitação de desativação foi autorizada e enviada com sucesso.");
			} else {
				processador.homologar(obj);
				
				if(isDescredenciamentoCurso())
					addMensagemInformacao("O curso foi desativado com sucesso");
				else
					addMensagemInformacao("O programa foi desativado com sucesso");
			}
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de descredenciamento do curso/programa
	 * 
	 * @return
	 */
	public String retornar() throws NegocioException, DAOException{
		try {
			checkTransacao("portais.proReitor.homologarDescredenciamento", 
					"gestaoppg.homologacoes.descredenciamentoPrograma");
			
			if(!validate())
				return null;
			
			processador.retornar(obj);
			
			addMensagemInformacao("A solicitação de desativação foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recusar uma solicitação de descredenciamento do curso/programa
	 * 
	 * @return
	 */
	public String recusar() throws NegocioException, DAOException{
		try {
			checkTransacao("portais.proReitor.homologarDescredenciamento", 
					"gestaoppg.homologacoes.descredenciamentoPrograma");
			
			if(!validate())
				return null;
			
			processador.recusar(obj);
			
			addMensagemInformacao("A solicitação de desativação foi recusada com sucesso.");
			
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
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getObservacao(), "Descrição", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		for (SolicitacaoAlteracaoCurso sol : obj.getSolicitacaoAlteracaoCurso()) {
			if(sol.getCurso().isSelecionado()){
				ValidatorUtil.validateRequiredData(sol.getCurso().getDataDesativacao(), lista, 
						"Data de Desativação: Campo de preenchimento obrigatório ou a data informada é inválida para o curso de " + sol.getCurso().getGrauAcademico().getDenominacao() +".");
			}
		}
		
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
	 * Responsável por gerar o comprovante de homologação
	 * 
	 * @return
	 */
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
	 * Verifica se faz parte da DAV
	 * 
	 * @return
	 */
	public boolean isGrupoDAV(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV());
	}
	
	/**
	 * Verifica se é um descredenciamento de curso
	 * 
	 * @return
	 */
	private boolean isDescredenciamentoCurso(){
		if(getCursos().size() < 2)
			return true;
		else
			return false;
	}
	
	/**
	 * Recupera os cursos que serão descredenciados
	 * 
	 * @return
	 */
	public Collection<Curso> getCursos(){
		return obj.getCursos();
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
