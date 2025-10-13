package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;


import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem.MensagemNegocioSolicitacaoMudancaModalidade;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaArea;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação de mudança de área de conhecimento de um programa.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SolicitarMudancaAreaMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador {

	private static final String TRANSACAO_COORDENADOR = "portais.coordPrograma.solicitarMudancaArea";
	private static final String TRANSACAO_PRO_REITOR = "portais.proReitor.homologarDadosColeta";

	private final static String SOLICITACAO = "/portais/coord_programa/mudanca_area/formSolicitacao";
	private final static String COMPROVANTE = "/portais/coord_programa/mudanca_area/comprovanteSolicitacao";
	
	/** Responsável pelas validações de regra de negócio de mudança de área */
	@EJB
	private ProcessadorMudancaArea processador;
	
	/** Representa a árvore da área de conhecimento utilizada na solicitação de mudança de área */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Representa a validação dos dados de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de solicitação do coordenador */
	@Inject
	private SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Representa as operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Representa a consulta geral de solicitações feita pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica o programa e instituição de ensino do coordenador logado */
	private ProgramaInstituicaoEnsino programaIes;
	private UploadedFile anexoSolicitacao;
	private Arquivo arquivoSolicitacaoAlteracao;
	
	/**
	 * Inicializa os objetos
	 * @throws DAOException 
	 */
	private void reset() throws DAOException{
		obj = new SolicitacaoCoordenador();
		obj.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao());
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		programaIes = new ProgramaInstituicaoEnsino();
		anexoSolicitacao = null;
		arquivoSolicitacaoAlteracao = null;		
		
		arvore.reset();
		consultador.reset();
	}
	
	/**
	 * Responsável por inicializar a solicitação de mudança de área de um programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String iniciarSolicitacao() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_COORDENADOR, TRANSACAO_PRO_REITOR);
		
		reset();
		popularDadosSolicitacao();
		validarIniciarSolicitacao(programaIes);
		
		return SOLICITACAO;
	}

	private void popularDadosSolicitacao() {
		if(isModuloCoordenadorPrograma()) {
			programaIes = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getCoordenador().getRelacionamento()));
			obj.setProgramaInstituicaoEnsino(programaIes);
		} else {
			programaIes = (ProgramaInstituicaoEnsino) getMBean(PortalColetaOnlineMBean.class).getProgramaIes();
			RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
			relPessoa.setId(getUsuarioLogado().getProReitor().getId());
			obj.setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
			obj.setProgramaInstituicaoEnsino(programaIes);
		}
		
		obj.getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
	}

	private void validarIniciarSolicitacao(ProgramaInstituicaoEnsino progIes) throws NegocioException {
		if (ValidatorUtil.isEmpty(progIes.getPrograma()))
			throw new NegocioException("É necessário selecionar um programa.");
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa está em projeto.");
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao())
			throw new NegocioException("Não é possível solicitar mudança de área, pois o programa está em processo de desativação.");
		
		if (progIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado())
			throw new NegocioException("Não é possível solicitar mudança de área, pois o programa foi desativado.");
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_AREA_BASICA))
			throw new NegocioException("Não existe um calendário ativo para a solicitação de mudança de área.");
		
		if (solicitacaoCoordenadorDao.existeSolicitacaoMudancaAreaPendente(progIes.getPrograma().getId()))
			throw new NegocioException("Já existe uma solicitação de mudança de área em andamento para este programa.");
	}
	
	/**
	 * Responsável por solicitar a mudança de área de um programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String cadastrar() throws Exception{
		checkTransacao(TRANSACAO_COORDENADOR, TRANSACAO_PRO_REITOR);
		
		popularDadosCadastro();
		validarCadastro();
		
		processador.solicitar(obj);
		addMensagemInformacao("A solicitação de mudança de área foi enviada com sucesso.");
		
		return COMPROVANTE;
	}

	private void popularDadosCadastro() {
		SolicitacaoAlteracaoPrograma s = new SolicitacaoAlteracaoPrograma();
		s.setPrograma(programaIes.getPrograma());
		s.setAreaAntiga(programaIes.getPrograma().getAreaConhecimento());
		s.setNovaAreaConhecimento(arvore.getAreaSelecionada());
		s.setSolicitacao(obj);
		
		obj.setSolicitacaoAlteracaoPrograma(s);
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validarCadastro() throws NegocioException{
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTipoOrigemSolicitacao(), "Origem da Solicitação", erros);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", erros);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", erros);
		ValidatorUtil.validateRequired(arvore.getAreaSelecionada(), "Nova Área Básica", erros);
		ValidatorUtil.validateRequired(arvore.getAreaSelecionada().getAreaAvaliacao(), "Nova Área de Avaliação", erros);
		
		if (ValidatorUtil.isNotEmpty(arvore.getAreaSelecionada())) {
			if (!isAlterar()){
				if (programaIes.getPrograma().getAreaConhecimento().getId() == arvore.getAreaSelecionada().getId())
					erros.addErro("Não foi possível enviar a solicitação, pois a área básica escolhida deve ser diferente da área básica atual do programa.");
			} else {
				if (obj.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getId() == arvore.getAreaSelecionada().getId())
					erros.addErro("Não foi possível enviar a solicitação, pois a área básica escolhida deve ser diferente da área básica atual do programa.");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		confirm.validate(erros);
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_COORDENADOR, TRANSACAO_PRO_REITOR);
		
		reset();
		popularDadosConsulta();
		
		return consultador.redirectConsulta();
	}

	private void popularDadosConsulta() {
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
		consultador.setTipo(TipoSolicitacao.MUDANCA_AREA_BASICA);
		consultador.setDisabledTipo(true);
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_COORDENADOR, TRANSACAO_PRO_REITOR);
		
		popularDadosSolicitacaoExistente(obj, obj.isBotaoRetornado());
		
		return SOLICITACAO;
	}

	private void popularDadosSolicitacaoExistente(SolicitacaoCoordenador solicitacao, boolean permiteRetornar) throws ArqException {
		obj = getGenericDao().findByPrimaryKey(SolicitacaoCoordenador.class, solicitacao.getId());
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		obj.setBotaoRetornado(permiteRetornar);
		AreaConhecimento area = getGenericDao().findByPrimaryKey(obj.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento());
		arvore.setAreaSelecionada(area);
		
		carregarDocumentos();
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
				Arquivo a = arquivoMBean.getArquivo(d.getIdDocumento());
				d.setArquivo(a);
				obj.getDocumentos().add(d);
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	/**
	 * Responsável por visualizar uma solicitação de mudança de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String visualizar(SolicitacaoCoordenador solicitacao) throws Exception{
		checkTransacao(TRANSACAO_COORDENADOR);
		
		iniciarOperacao();
		reset();
		arvore.reset();
		
		obj = solicitacao;
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		arvore.setAreaSelecionada(obj.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento());
		arvore.setAreaAutocomplete(obj.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento());
		
		return SOLICITACAO;
	}
	
	/**
	 * Responsável por reenviar uma solicitação de mudança de área
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String reEnviar() throws Exception{
		checkTransacao(TRANSACAO_COORDENADOR, TRANSACAO_PRO_REITOR);
		
		validarCadastro();
		obj.setObservacao(obj.getDescricao());
		obj.getSolicitacaoAlteracaoPrograma().setNovaAreaConhecimento(getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada()));
		
		processador.reEnviar(obj);
		addMensagemInformacao("A solicitação de mudança de área foi enviada com sucesso.");
		
		return COMPROVANTE;
	}
	
	/**
	 * Método responsável pelo anexo de arquivos
	 * 
	 * @throws Exception
	 */
	public void anexarArquivoSolicitacao() throws Exception {
		validarAnexo();
		
		Arquivo arquivo = new Arquivo(anexoSolicitacao);
		SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
		solicitacaoDocumento.setArquivo(arquivo);
		solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
		
		obj.getDocumentos().add(solicitacaoDocumento);
	}

	public void removerArquivoSolicitacao(Arquivo documento) {
		Iterator<SolicitacaoDocumento> i = obj.getDocumentos().iterator();
		while (i.hasNext()) {
			if (isMesmoConteudoArquivo(i.next().getArquivo(), documento)) {
				i.remove();
				break;
			}
		}
	}
	
	private boolean isMesmoConteudoArquivo(Arquivo a, Arquivo b){
		if (a.getId() > 0 && b.getId() > 0)
			return a.equals(b);
		return a.getNome().equalsIgnoreCase(b.getNome()) && a.getTamanho() == b.getTamanho() && a.getTipo() == b.getTipo();
	}
	
	private void validarAnexo() throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.isNotEmpty(anexoSolicitacao)) {
			if (anexoSolicitacao.getSize() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)));
			
			String extensao = FilenameUtils.getExtension(anexoSolicitacao.getName()).toLowerCase();
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
				erros.addErro(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS)));
			
			validaExistenciaDocumento(erros);
		} else
			erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG597.getMsg());
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private void validaExistenciaDocumento(ListaMensagens erros) {
		for (SolicitacaoDocumento sd : obj.getDocumentos()) {
			if (anexoSolicitacao.getName().equalsIgnoreCase(sd.getArquivo().getNome()) && anexoSolicitacao.getSize() == sd.getArquivo().getTamanho()) {
				erros.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de mudança de área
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
	
	public Collection<SelectItem> getTiposOrigemSolicitacao() {
		return toSelectItens(getGenericDao().findAll(TipoOrigemSolicitacao.class), "id", "nome");
	}
	
	/**
	 * Recupera a instituição de ensino do coordenador
	 * 
	 * @return
	 */
	public String getInstituicaoEnsino(){
		return programaIes.getInstituicaoEnsino().getNomeSigla();
	}
	
	/**
	 * Recupera o programa do coordenador
	 * 
	 * @return
	 */
	public String getPrograma(){
		return programaIes.getPrograma().getDescricao();
	}
	
	/**
	 * Recupera a área de conhecimento atual do programa do coordenador
	 * 
	 * @return
	 */
	public String getAreaAtual(){
		return programaIes.getPrograma().getAreaConhecimento().getCodigoNome();
	}
	
	/**
	 * Recupera a abrangência da área de conhecimento atual do programa do coordenador
	 * 
	 * @return
	 */
	public String getAbrangenciaAreaAtual(){
		if(!isAlterar())
			return programaIes.getPrograma().getAreaConhecimento().getTipoAreaConhecimento().getDenominacao();
		else
			return obj.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getTipoAreaConhecimento().getDenominacao();
	}
	
	/**
	 * Recupera a área de avaliação da área de conhecimento atual
	 * 
	 * @return
	 */
	public String getAreaAvaliacaoAtual(){
		return programaIes.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
	}
	
	/**
	 * Recupera a abrangência da nova área de conhecimento
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String getAbrangenciaNovaArea() throws DAOException{
		AreaConhecimento area = getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada());
		if(area != null)
			return area.getTipoAreaConhecimento().getDenominacao();
		else
			return "";
	}
	
	/**
	 * Recupera a nova área de avaliação de acordo com a área de conhecimento selecionada na árvore
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getNovaAreaAvaliacao() throws DAOException{
		AreaConhecimento area = getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada());
		if(area != null && area.getAreaAvaliacao() != null)
			return area.getAreaAvaliacao().getNome();
		else
			return "";
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}

	public UploadedFile getAnexoSolicitacao() {
		return anexoSolicitacao;
	}

	public void setAnexoSolicitacao(UploadedFile anexoSolicitacao) {
		this.anexoSolicitacao = anexoSolicitacao;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}
