package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoDataMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.helper.InicioFuncionamentoCursoHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorInicioFuncionamentoCurso;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação de cadastro de início de um curso
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class SolicitarCadastroInicioFuncCursoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	public static final String PARAMETRO_MESES = ParametrosGerais.MESES_PRAZO_INICIO_CURSO;
	
	private static final String TRANSACAO = "coletaOnline.funcionamentoCurso.registrar";
	
	private final static String INDEX = "/portais/coord_programa/index";
	
	private final static String SOLICITACAO = "/portais/coord_programa/inicio_func_curso/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/inicio_func_curso/comprovanteSolicitacao";
	
	private final static int MAX_FILE_SIZE = 10485760; //10MB
	
	/** Representa a validação de CPF/Senha*/
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de solicitação do coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra de negócio referentes ao início de 
	 * funcionameno do curso */
	@EJB
	private ProcessadorInicioFuncionamentoCurso processador;
	
	/** Responsável pelas ações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Representa a consulta geral de solicitações feitas pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica o programa e instituição de ensino do coordenador logado */
	private ProgramaInstituicaoEnsino programaIes;

	/** Representa uma lista de modelos de curso */
	private ListDataModel<Curso> modelCursos;

	/** Representa uma coleção de visualização de cursos */
	private Collection<Curso> cursosVisualizacao;
	
	/** Indica a visualização de cursos */
	private boolean visualizar;
	
	/** Indica o arquivo anexado no momento da Solicitação de Alteração */
	private UploadedFile anexoSolicitacaoAlteracao;
	
	private Arquivo arquivoSolicitacaoAlteracao;

	/**
	 * Construtor padrão
	 */
	public SolicitarCadastroInicioFuncCursoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		programaIes = new ProgramaInstituicaoEnsino();
		anexoSolicitacaoAlteracao = null;
		arquivoSolicitacaoAlteracao = null;
		visualizar = false;
	}
	
	/**
	 * Responsável por inicializar a solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacao() throws DAOException{
		checkTransacao(TRANSACAO,"portais.proReitor.homologarDadosColeta");
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.REGISTRO_FUNCIONAMENTO_CURSO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de registro de funcionamento de curso.");
			return null;
		}		
		
		
		iniciarOperacao();
		reset();
		consultador.reset();
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}
		
		if( ValidatorUtil.isEmpty( progIesAtual.getPrograma() ) ) {
			addMensagemErro("É necessário selecionar um programa.");
			return null;
		}
		
		programaIes = progIesAtual;
		
		obj.setProgramaInstituicaoEnsino(programaIes);
		
		programaIes.getPrograma().setCursos(getDao(CursoDao.class).findByPrograma(programaIes.getPrograma().getId()));
		
		modelCursos = new ListDataModel<Curso>(new ArrayList<>(getCursos()));
		
		obj.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
		
		Collection<Curso> cursos = getCursos();
		
		if(cursos == null || cursos.isEmpty()){
			addMensagemErro("Não é possível solicitar registro de funcionamento de início do curso, pois não há cursos em projeto para o programa.");
			return null;
		}
		
		ParametroHelper parametro = ParametroHelper.getInstance();
		
		List<Portaria> portarias = getDao(PortariaDao.class).findGeral(parametro.getParametroLong(ParametrosGerais.ID_ASSUNTO_NORMATIVO_INICIO_CURSO), programaIes.getPrograma().getId());
		
		Portaria portaria = null;
		if(!portarias.isEmpty()){
			portaria = portarias.get(0);
		}
		
		if(ValidatorUtil.isNotEmpty(portaria) && ValidatorUtil.isNotEmpty(portaria.getDataPubicacao())) {
			int meses = parametro.getParametroInt(PARAMETRO_MESES);
			
			GregorianCalendar dataLimite = new GregorianCalendar();
			
			InicioFuncionamentoCursoHelper.popularDataLimite(portaria.getDataPubicacao(), meses, dataLimite);
			
			GregorianCalendar dataAtual = new GregorianCalendar();
			
			InicioFuncionamentoCursoHelper.zerarAtributosData(dataAtual);
			
			if(!dataAtual.before(dataLimite)) {
				addMensagemErro("Não é possível registrar o início de funcionamento do curso. O prazo máximo para o envio foi expirado.");
				return null;
			}
		}
		
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Responsável por cadastrar a solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws NegocioException
	 * @throws ArqException
	 */
	public String cadastrar() throws NegocioException, DAOException,ArqException, Exception{
		try {
			checkTransacao(TRANSACAO,"portais.proReitor.homologarDadosColeta");
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}			
			
			if(!validate()){				
				return null;				
			}			 
			
			obj.setSolicitacaoAlteracaoMinterDinter(new ArrayList<SolicitacaoAlteracaoDataMinterDinter>());
			
			if(getCursosSelecionados() != null){
				for (Curso c : getCursosSelecionados()) {
					SolicitacaoAlteracaoCurso sol = new SolicitacaoAlteracaoCurso();
					sol.setSolicitacao(obj);
					sol.setCurso(getGenericDao().findByPrimaryKey(c));
					sol.setNovaDataFuncionamento(c.getNovaDataInicioFuncionamento());
					obj.getSolicitacaoAlteracaoCurso().add(sol);
				}
			}
			
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			obj.setPrograma(programaIes.getPrograma());
			
			processador.solicitar(obj);
			
			addMensagemInformacao("A solicitação de cadastro de início de curso foi enviada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por reenviar uma solicitação retornada
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String reEnviar() throws NegocioException, DAOException, Exception{
		try {
			checkTransacao(TRANSACAO,"portais.proReitor.homologarDadosColeta");
			
			if(isModuloCoordenadorPrograma()) {
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
				obj.setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.setProgramaInstituicaoEnsino(null);
			}
			
			if(!validate())
				return null;				
			
			if(getCursosSelecionados() != null){
				for (Curso c : getCursosSelecionados()) {
					for(SolicitacaoAlteracaoCurso sol: obj.getSolicitacaoAlteracaoCurso()){
						if(c.getId() == sol.getCurso().getId()){
							sol.setNovaDataFuncionamento(c.getNovaDataInicioFuncionamento());						
						}
					}
				}
			}
			
			obj.setPrograma(programaIes.getPrograma());
			
			processador.reEnviar(obj);
			
			addMensagemInformacao("A solicitação de cadastro de início de curso foi enviada com sucesso.");
			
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
		
		if(ValidatorUtil.isEmpty(getCursosSelecionados())) {
			lista.addErro("É necessário selecionar no mínimo um curso.");
		} else {
			for (Curso c : getCursosSelecionados()) {
				if(ValidatorUtil.isEmpty(c.getNovaDataInicioFuncionamento())) {
					lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início de Funcionamento");
					break;
				}
			}
		}
		if (ValidatorUtil.isEmpty(getAnexoSolicitacaoAlteracao())) {
			lista.addErro("Anexo: Upload de imagem obrigatório.");
		}
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	public List<Curso> getCursosSelecionados() {
		List<Curso> cursos = new ArrayList<>();
		
		for(Curso c: getCursos()) {
			if(c.isSelecionado()) {
				cursos.add(c);
			}
		}
		
		return cursos;
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação.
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
			obj.setPrograma((Programa) getMBean(PortalColetaOnlineMBean.class).getProgramaIes().getPrograma());
		}
		
		obj.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por iniciar a consulta de solicitação
	 */
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO,"portais.proReitor.homologarDadosColeta");
		
		reset();
		
		ProgramaInstituicaoEnsino progIesAtual = null;
		if(isModuloCoordenadorPrograma()) {			
			progIesAtual = (ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes();
		} else {
			progIesAtual = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();			
		}		
		
		programaIes = progIesAtual;		
		programaIes.getPrograma().setCursos(getDao(CursoDao.class).findByPrograma(programaIes.getPrograma().getId()));
		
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
		consultador.setTipo(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO);
		consultador.setDisabledTipo(true);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	/**
	 * Responsável por finalizar a consulta de solicitação
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO,"portais.proReitor.homologarDadosColeta");
		
		iniciarOperacao();
		
		Collection<SolicitacaoAlteracaoCurso> solicitacoes = dao.findCursosBySolicitacao(obj.getId());
		
		obj.setSolicitacaoAlteracaoCurso(solicitacoes);
		obj.setPrograma(obj.getSolicitacaoAlteracaoCurso().iterator().next().getCurso().getPrograma());
		
		cursosVisualizacao = new ArrayList<Curso>();
		
		for (SolicitacaoAlteracaoCurso sol : solicitacoes) {
			sol.getCurso().setSelecionado(true);
			
			cursosVisualizacao.add(sol.getCurso());
		}
		
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		Map<Long, Date> dataCurso = new HashMap<Long, Date>();
		
		for (SolicitacaoAlteracaoCurso sol : obj.getSolicitacaoAlteracaoCurso()) {
			dataCurso.put(sol.getCurso().getId(), sol.getNovaDataFuncionamento());
		}
		
		for (Curso c : cursosVisualizacao) {
			c.setNovaDataInicioFuncionamento(dataCurso.get(c.getId()));
			c.setSelecionado(true);
		}
		
		visualizar = true;
		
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
	 * Responsável por cancelar a operação de descredenciamento do curso/programa
	 */
	public String cancelar(){
		reset();
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação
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
	
	public String getInstituicaoEnsino(){
		return programaIes.getInstituicaoEnsino().getNomeSigla();
	}
	
	public String getPrograma(){
		return programaIes.getPrograma().getDescricao();
	}

	/**
	 * Retorna os curso
	 * 
	 * @return
	 */
	public Collection<Curso> getCursos(){
		Collection<Curso> cursos = new ArrayList<Curso>();
		
		if(visualizar)
			return cursosVisualizacao;
		
		for(Curso c : programaIes.getPrograma().getCursos()) {
 			if(!c.isDesativado() && isSituacaoValidaCurso(c))
				cursos.add(c);
		}
		
		return cursos;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}

	private boolean isSituacaoValidaCurso(Curso c) {
		return c.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.PROJETO;
	}

	public ListDataModel<Curso> getModelCursos() {
		return modelCursos;
	}

	public void setModelCursos(ListDataModel<Curso> modelCursos) {
		this.modelCursos = modelCursos;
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
