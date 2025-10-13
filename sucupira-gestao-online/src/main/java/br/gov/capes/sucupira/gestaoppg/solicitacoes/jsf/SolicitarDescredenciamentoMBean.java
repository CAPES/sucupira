package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorDescredenciamento;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação de descrendeciamento de curso/programa
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SolicitarDescredenciamentoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private final static String INDEX = "/portais/coord_programa/index";
	
	private final static String SOLICITACAO = "/portais/coord_programa/descredenciamento/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/descredenciamento/comprovanteSolicitacao";
	
	private final static String OFICIO = "/portais/coord_programa/descredenciamento/oficio";
	
	private final static int MAX_FILE_SIZE = 10485760; //10MB
	
	/** Valida as informasçõaes de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Resposável pelas consultas referentes a solicitação de coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas valições de regra de negócio referentes ao Descredendiamento */
	@EJB
	private ProcessadorDescredenciamento processador;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pela consulta geral de solicitação do consultador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica os cursos do programa */
	private List<Curso> listaCursos;
	
	/** Indica o programa e instituição de ensino do coordenador logado */
	private ProgramaInstituicaoEnsino programaIes;
	
	/** Indica o arquivo anexado no momento da Solicitação de Alteração */
	private UploadedFile anexoSolicitacaoAlteracao;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public SolicitarDescredenciamentoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		programaIes = new ProgramaInstituicaoEnsino();
		listaCursos = new ArrayList<Curso>();
		anexoSolicitacaoAlteracao = null;
		arquivoSolicitacaoAlteracao = null;
	}
	
	/**
	 * Responsável por inicializar a solicitação de desativação de curso/programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacao() throws DAOException{
		checkTransacao("portais.coordPrograma.solicitarDescredenciamento","portais.proReitor.homologarDadosColeta");
		
		if(!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.DESATIVACAO_CURSO_PROGRAMA)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de desativação de curso/programa.");
			return null;
		}	
		
		if((isModuloCoordenadorPrograma() && getUsuarioLogado().getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao())) {			
			addMensagemErro("Não é possível solicitar descredenciamento, pois o programa está em processo de desativação.");
			return null;			
		} else {//Pró-Reitor
			if( ValidatorUtil.isEmpty(getMBean(PortalColetaOnlineMBean.class).getProgramaIes().getPrograma()) ) {
				addMensagemErro("É necessário selecionar um programa.");
				return null;
			} else if(getMBean(PortalColetaOnlineMBean.class).getProgramaIes().getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()){
				addMensagemErro("Não é possível solicitar descredenciamento, pois o programa está em processo de desativação.");
				return null;			
			}
			
		}		
		
		iniciarOperacao();
		reset();
		consultador.reset();
		
		if(isModuloCoordenadorPrograma()) {
			programaIes = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();			
		} else {//Pró-Reitor
			programaIes = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}
		
		listaCursos = getDao(CursoDao.class).findAtivosByPrograma(programaIes.getPrograma().getId(), true);		
		
		if(listaCursos == null || listaCursos.isEmpty()){
			addMensagemErro("Não existem cursos ativos para o seu programa.");
			return null;
		}
		
		long[] idCursos = SucupiraUtil.getIds(listaCursos);		
		List<Long> listaCursoComSolicitacao = dao.getQuaisCursosDaListaSolicitaramDescredenciamento(idCursos);
		
		Boolean existeCursoSemSolicitar = false;
		for(Curso c : listaCursos) {
			if( ! listaCursoComSolicitacao.contains(new Long(c.getId()))) {
				existeCursoSemSolicitar = true;
			} else {
				c.setExisteSolicitacao(true);
			}
		}

		if(!existeCursoSemSolicitar) {
			addMensagemErro("Não é possível realizar a desativação, " +
					"pois já existe solicitação em progresso para todos os cursos do programa.");
			return null;
		}
		
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
			
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Responsável por solicitar o desativação do curso/programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws ServicoDocumentosException 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao("portais.coordPrograma.solicitarDescredenciamento","portais.proReitor.homologarDadosColeta");
			
			if(!validate()){				
				return null;				
			}	 
			
			obj.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
			for (Curso curso : listaCursos) {
				if(curso.isSelecionado()){
					SolicitacaoAlteracaoCurso solAlteracaoCurso = new SolicitacaoAlteracaoCurso();
					solAlteracaoCurso.setSolicitacao(obj);
					solAlteracaoCurso.setCurso(curso);
					solAlteracaoCurso.setNomeNovoCurso(null);
					solAlteracaoCurso.setNovaDataFuncionamento(null);
					solAlteracaoCurso.setAntigaDataFuncionamento(curso.getDataDesativacao());
					obj.getSolicitacaoAlteracaoCurso().add(solAlteracaoCurso);
				}
			}	
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}
			
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.solicitar(obj);
			
			addMensagemInformacao("A solicitação de desativação foi enviada com sucesso.");
			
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
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public boolean validate() throws Exception{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		boolean possuiSelecionado = false;
		for (Curso c : listaCursos) {
			if(c.isSelecionado()){
				possuiSelecionado = true;
				break;
			}
		}
		if(!possuiSelecionado)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Cursos");
		
		for (Curso curso : listaCursos) {
			if(curso.isSelecionado()){
				ValidatorUtil.validateRequiredData(curso.getDataDesativacao(), lista, 
						"Data de Desativação: Campo de preenchimento obrigatório ou a data informada é inválida para o curso de " + curso.getGrauAcademico().getDenominacao() +".");
			}
		}
		
		ValidatorUtil.validateRequired(arquivoSolicitacaoAlteracao, "Anexo da Solicitação de Alteração", lista);
		if (ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao) && arquivoSolicitacaoAlteracao.getTamanho() > MAX_FILE_SIZE)			
			lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovante() throws DAOException{		
				
		if(isModuloCoordenadorPrograma()) {
			obj.setIes(getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino());
			obj.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			obj.setIes(getUsuarioLogado().getProReitor().getIesAtual());
		}		
		
		obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
		return redirect(COMPROVANTE);
	}
	
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao("portais.coordPrograma.solicitarDescredenciamento","portais.proReitor.homologarDadosColeta");
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino());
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
		consultador.setTipo(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
		consultador.setDisabledTipo(true);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao("portais.coordPrograma.solicitarDescredenciamento","portais.proReitor.homologarDadosColeta");
		
		iniciarOperacao();
		
		programaIes = new ProgramaInstituicaoEnsino();
		listaCursos = new ArrayList<Curso>();
		
		obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());		
		
		for (SolicitacaoAlteracaoCurso sol : obj.getSolicitacaoAlteracaoCurso()) {
			sol.getCurso().setDataDesativacao(sol.getAntigaDataFuncionamento());
			sol.getCurso().setSituacao(new SituacaoCurso());
			sol.getCurso().getSituacao().setDataAlteracaoSituacao(sol.getAntigaDataFuncionamento());
			listaCursos.add(sol.getCurso());
		}
		
		carregarDocumentos();
		
		return redirect(SOLICITACAO);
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
	 * Responsável por cancelar a operação de desativação do curso/programa
	 */
	public String cancelar(){
		reset();
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Responsável por visualizar uma solicitação de desativação
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String visualizar(SolicitacaoCoordenador s) throws Exception{
		checkTransacao("portais.coordPrograma.solicitarDescredenciamento");
		
		iniciarOperacao();
		reset();
		
		obj = s;
		obj.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(obj.getId()));
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Responsável por reenviar uma solicitação de desativação
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws ServicoDocumentosException 
	 */
	public String reEnviar() throws Exception{
		try {
			checkTransacao("portais.coordPrograma.solicitarDescredenciamento","portais.proReitor.homologarDadosColeta");
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}
			
			if(!validate()){
				return null;
			}
			
			for (SolicitacaoAlteracaoCurso sol : obj.getSolicitacaoAlteracaoCurso()) {
				sol.setAntigaDataFuncionamento(sol.getCurso().getDataDesativacao());
			}
			
			processador.reEnviar(obj);
			
			addMensagemInformacao("A solicitação de desativação foi enviada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar o ofício
	 * 
	 * @param s
	 * @return
	 * @throws Exception
	 */
	public String visualizarOficio(SolicitacaoCoordenador s) throws Exception{
		checkTransacao("portais.coordPrograma.solicitarDescredenciamento");
		
		iniciarOperacao();
		reset();
		
		obj = s;
		
		return redirect(OFICIO);
	}
	
	private Arquivo anexarArquivo(UploadedFile anexo) throws IOException {
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexo.getSize() > MAX_FILE_SIZE){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		extensoes.add("txt");
		extensoes.add("doc");
		extensoes.add("docx");
		extensoes.add("odt");
		extensoes.add("pdf");
		extensoes.add("jpeg");
		extensoes.add("jpg");
		extensoes.add("png");
		extensoes.add("gif");
		extensoes.add("bmp");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Método responsável pelo anexo de arquivos
	 * 
	 * @throws Exception
	 */
	public void anexarArquivoSolicitacaoAlteracao() throws Exception {
		arquivoSolicitacaoAlteracao = anexarArquivo(anexoSolicitacaoAlteracao);
		
		if (isExisteArquivoSolicitacao()) {
			SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
			solicitacaoDocumento.setArquivo(arquivoSolicitacaoAlteracao);
			solicitacaoDocumento.setSolicitacao(obj);
			solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
			obj.getDocumentos().add(solicitacaoDocumento);
		}
	}

	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerAnexoSolicitacaoAlteracao(){
		for (int i=0; obj.getDocumentos().size() > i; i++) {
			SolicitacaoDocumento sd = obj.getDocumentos().get(i);
			if ((sd.getArquivo().getNome() == arquivoSolicitacaoAlteracao.getNome()) && sd.getArquivo().getTamanho() == arquivoSolicitacaoAlteracao.getTamanho()) {
				obj.getDocumentos().remove(i);
				arquivoSolicitacaoAlteracao = null;
				break;
			}
		}
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de desativação
	 * 
	 * @return
	 */
	public boolean isPermiteEnviar(){
		if(consultador.isView())
			return false;
		else if(isAlterar() && obj.isBotaoRetornado()){
			return true;
		}
		else if(!isAlterar() && obj.getStatus() == null)
			return true;
		else
			return false;
	}
	
	public boolean isGrupoDAV(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV());
	}
	
	public String getInstituicaoEnsino(){
		return programaIes.getInstituicaoEnsino().getNomeSigla();
	}
	
	public String getPrograma(){
		return programaIes.getPrograma().getDescricao();
	}
	
	public Collection<Curso> getCursos(){
		if(isAlterar())
			return obj.getCursos();
					
		Collection<Curso> cursos = new ArrayList<Curso>();
		for(Curso c : programaIes.getPrograma().getCursos())
			if(!c.isDesativado())
				cursos.add(c);
		return cursos;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}

	public List<Curso> getListaCursos() {
		return listaCursos;
	}

	public void setListaCursos(List<Curso> listaCursos) {
		this.listaCursos = listaCursos;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public UploadedFile getAnexoSolicitacaoAlteracao() {
		return anexoSolicitacaoAlteracao;
	}

	public void setAnexoSolicitacaoAlteracao(UploadedFile anexoSolicitacaoAlteracao) {
		this.anexoSolicitacaoAlteracao = anexoSolicitacaoAlteracao;
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
}
