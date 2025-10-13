package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFichaReconsideracao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

@Named
@SessionScoped
public class ChancelarPreenchimentoFichaReconsideracaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorReconsideracao{

	private static final String FORM = "/avaliacao/reconsideracao/chancelaCoordenador/chancelaIndividual";
	
	private static final String FORM_LISTA = "/avaliacao/reconsideracao/chancelaCoordenador/chancelaVariasFichas";
	
	private final static String TRANSACAO_CURSOS_NOVOS = "cursosNovos_FichaReconsideracao_homologar";
	
	private final static String TRANSACAO_PROGRAMAS = "avaliacaoPrograma_fichasReconsideracao_homologar";
	
	private final static String TRANSACAO_MINTER_DINTER = "minterDinter_FichaReconsideracao_homologar";
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	@EJB
	private ProcessadorPreenchimentoFichaReconsideracao processador;
	
	@Inject
	private ConsultadorReconsideracaoMBean consultador;
	
	@Inject
	private PreenchimentoFichaReconsideracaoMBean preenchimentoReconsideracao;
	
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Seleciona as fichas de avaliação para a chancela */
	private Map<AbstractFichaAvaliacao, Boolean> checkedFichas;
	
	/** Indica uma lista de fichas de avaliação */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	private UploadedFile anexo;
	
	private Arquivo arquivo;
	
	private boolean exibirDocumentacaoAvaliacao;
	
	public ChancelarPreenchimentoFichaReconsideracaoMBean() {
		reset();
	}
	
	private void reset(){
		obj = null;
		arquivo = null;
		exibirDocumentacaoAvaliacao = false;
	}
	
	public String listarAvaliacaoCursosNovos() throws Exception{
		reset();
		obj = new FichaAvaliacaoProposta();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		
		return consultador.consultar();
	}
	
	public long getQtdReconsideracaoCursosNovos() throws Exception {
		return consultador.getQntFichasCursosNovos();
	}
	public long getQtdReconsideracaoPrograma() throws Exception {
		return consultador.getQntFichasProgramas();
	}
	
	
	public String listarAvaliacaoProgramas() throws Exception{
		reset();
		obj = new FichaAvaliacaoPrograma();
		
		setInfoConsultador();
		consultador.setDisableCheckPeriodo(true);
		consultador.setExibirPaginacao(true);
		consultador.setCheckPeriodo(true);
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		
		return consultador.voltarListagem();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de proposta Minter/Dinter
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarMinterDinter() throws Exception{
		reset();
		obj = new FichaAvaliacaoMinterDinter();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		
		return consultador.consultar();
	}
	
	/**
	 * Seta as informações em comum de todas as propostas no consultador
	 */
	private void setInfoConsultador(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Fichas de Reconsideração");
		consultador.setBloqueioSelecionar(false);
		consultador.setConsiderarValidadeClientela(true);
		consultador.setExibirCheckListagem(true);
		consultador.setChancelaReconsideracao(true);
		consultador.setCheckArea(true);
		consultador.setDisabledCheckArea(true);
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		
		consultador.setExibirSituacaoFicha(true);
		consultador.setDisableSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC));
		consultador.setPeriodo(getDao(PeriodoAvaliacaoDao.class).findAvaliacaoQuadrienalAtualizada());

		consultador.setExibirSituacao(true);
		consultador.setDisableSituacao(true);
		consultador.setCheckSituacao(true);
		
		List<SelectItem> situacoes = new ArrayList<SelectItem>();
		
		if(isAvaliacaoPrograma()){
			consultador.setExibirNumeroAno(false);
			consultador.setSituacao(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC));
		}else{
			consultador.setSituacao(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC));
		}
		
		consultador.setComboSituacaoAvaliacao(situacoes);
		
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			if (getUsuarioLogado().getCoordenadorArea().getAreas().isEmpty()){
				consultador.getListaAreaAvaliacao().add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				consultador.setDisabledArea(true);
			}else {
				consultador.getListaAreaAvaliacao().addAll(getUsuarioLogado().getCoordenadorArea().getAreas());
				consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas().iterator().next());
			}
		}
	}
	
	@Override
	public String selecionar(Reconsideracao reconsideracao) throws ConfiguracaoAmbienteException, Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String selecionarFicha(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception {
		carregaDadosFichaAreaAvaliacao(ficha);
		consultador.visualizar(ficha);
		setObj(consultador.getObj());
		
		verificaEcarregaDocumentoAvaliacao();
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a chancela de várias fichas de avaliação de uma 
	 * área de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarChancelarVarios() throws Exception{
		fichasAvaliacao = consultador.getAllFichasSelecionadas();
		
		if(ValidatorUtil.isEmpty(fichasAvaliacao)){
			addMensagemErro("É necessário selecionar pelo menos uma ficha de avaliação.");
			return null;
		}
		
		carregarDadosFicha();
		
		verificaEcarregaDocumentoAvaliacao();
		
		return redirect(FORM_LISTA);
	}

	private void carregarDadosFicha() throws DAOException, ServicoDocumentosException {
		List<AbstractFichaAvaliacao> fichasAvaliacaoAux = new ArrayList<>();
		
		for(AbstractFichaAvaliacao f : fichasAvaliacao) {
			fichasAvaliacaoAux.add(helper.carregaDadosFichaAreaAvaliacao(f));
		}
		
		fichasAvaliacao.clear();
		fichasAvaliacao.addAll(fichasAvaliacaoAux);
	}
	
	private void verificaEcarregaDocumentoAvaliacao() throws DAOException,ServicoDocumentosException {
		if (isAvaliacaoPrograma()){
			exibirDocumentacaoAvaliacao = exibirDocumentoAvaliacao();
			if(exibirDocumentacaoAvaliacao){
				DocumentoAvaliacaoArea documento = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(consultador.getPeriodo().getId(), 
						consultador.getAreaAvaliacao().getId(), TipoEtapa.RECONSIDERACAO);
				
				if (ValidatorUtil.isNotEmpty(documento))
					arquivo = BeanUtil.getBean(ArquivoMBean.class).getArquivo(documento.getIdDocumento());
			}
				
		}
	}
	
	/**
	 * Responsável por informar se o campo de anexo do relatório da avaliação de área deve ser exibido.
	 * 
	 * @return
	 */
	private boolean exibirDocumentoAvaliacao(){
		if (isAvaliacaoPrograma()){
			
			List<Long> idsPrograma = new ArrayList<Long>();
			if (ValidatorUtil.isNotEmpty(obj)){
				idsPrograma.add(getFichaPrograma().getPrograma().getId());
			} else {
				for (AbstractFichaAvaliacao ficha : fichasAvaliacao){
					idsPrograma.add(((FichaAvaliacaoPrograma) ficha).getPrograma().getId());
				}
			}
			
			return !getDao(FichaAvaliacaoProgramaDao.class).existePendenteChancelaCoordenadorAreaReconsideracao(consultador.getPeriodo().getId(), 
					consultador.getAreaAvaliacao().getId(), idsPrograma);
		}
		
		return false;
	}
	
	/**
	 * Valida os dados do arquivo anexado como relatório da área
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validaAnexo() throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo != null){
			if(anexo.getSize() > TAMANHO_MAXIMO_ARQUIVO_BYTE)		
				lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");
			
			Arquivo arquivo;
			try {
				arquivo = new Arquivo(anexo);
				if(!BeanUtil.getBean(ArquivoMBean.class).existeExtensaoArquivo(arquivo))
					lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
			} catch (IOException | ConfiguracaoAmbienteException | ServicoDocumentosException e) {
				throw new NegocioException("Ocorreu um erro ao validar o arquivo inserido.", e);
			}
		} else {
			lista.addErro("Nenhum arquivo foi anexado.");
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public void removeDocumento(){
		arquivo = null;
	}
	
	public String chancelar() throws Exception{
		checarTransacao(obj);
		
		erros = new ListaMensagens();
		confirm.validate(getUsuarioLogado().getCoordenadorArea().getPessoa(), erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(anexo != null) {
			if(!validaExtensao(anexo)){
				addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
				return null;
			}
		}

		try {
			processador.validarDiligenciaEmAndamento(obj);
		} catch (NegocioException erro) {
			addMensagemErro("Não é possível homologar a ficha pois a Proposta possui diligência em andamento.");
			return null;
		}

		if (isAvaliacaoPrograma() && exibirDocumentacaoAvaliacao){
			if (arquivo == null){
				if (!validaAnexo()){
					return null;
				} else {
					Arquivo relatorio = new Arquivo(anexo);
					processador.chancelarAvaliacaoPrograma(obj, relatorio,true);
				}
			} else {
				processador.chancelarAvaliacaoPrograma(obj, arquivo,true);
			}
		} else {
			processador.chancelarPreenchimento(obj,true);				
		}
		
		addMensagemInformacao("Ficha de Reconsideração da Avaliação homologada com sucesso.");
		
		finalizarOperacao();
		
		return consultador.consultar();
	}

	public String chancelarVarios() throws Exception{
		checarTransacao(obj);
		
		erros = new ListaMensagens();
		ListaMensagens errosDiligencia = new ListaMensagens();
		confirm.validate(getUsuarioLogado().getPessoaFisica(), erros);

		Iterator<AbstractFichaAvaliacao> iterator = fichasAvaliacao.iterator();
		while (iterator.hasNext()) {
			AbstractFichaAvaliacao ficha = iterator.next();
			try {
				processador.validarDiligenciaEmAndamento(ficha);
			} catch (NegocioException error) {
				iterator.remove();
				errosDiligencia.addErro("Não é possível homologar a ficha " + ficha.getNumeroAno() + "  pois a Proposta possui diligência em andamento");
			}
		}

		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(anexo != null) {
			if(!validaExtensao(anexo)){
				addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
				return null;
			}
		}
		
		if (!fichasAvaliacao.isEmpty()) {
			if (isAvaliacaoPrograma() && exibirDocumentacaoAvaliacao){
				if (arquivo == null){
					if (!validaAnexo()){
						return null;
					} else {
						Arquivo relatorio = new Arquivo(anexo);
						processador.chancelarAvaliacaoPrograma(fichasAvaliacao, relatorio,true);
					}
				} else {
					processador.chancelarAvaliacaoPrograma(fichasAvaliacao, arquivo,true);
				}
			} else {
				processador.chancelarPreenchimento(fichasAvaliacao,true);
			}
		}

		if (!errosDiligencia.isEmpty()) {
			erros.addAll(errosDiligencia);
			addMensagens(erros);
		}else {

			addMensagemInformacao("Ficha de Reconsideração da Avaliação homologada com sucesso.");
		}
		finalizarOperacao();
		
		return consultador.consultar();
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
	
	public String alterar() throws ConfiguracaoAmbienteException, Exception{
		checarTransacao(obj);
		return preenchimentoReconsideracao.selecionarFicha(obj);
	}
	
	public void checarTransacao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			checkTransacao(TRANSACAO_CURSOS_NOVOS);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			checkTransacao(TRANSACAO_PROGRAMAS);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			checkTransacao(TRANSACAO_MINTER_DINTER);
	}
	
	
	/**
	 * Método responsável por cancelar uma operação e voltar para listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){

		finalizarOperacao();
	
		return consultador.voltarListagem();
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isExibirDocumentacaoAvaliacao() {
		return exibirDocumentacaoAvaliacao;
	}

	public void setExibirDocumentacaoAvaliacao(boolean exibirDocumentacaoAvaliacao) {
		this.exibirDocumentacaoAvaliacao = exibirDocumentacaoAvaliacao;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}
	
}
