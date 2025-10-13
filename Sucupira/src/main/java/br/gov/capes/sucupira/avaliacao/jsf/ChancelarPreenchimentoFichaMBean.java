package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.*;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por chancelar o preenchimento das fichas de avaliação de uma área de avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ChancelarPreenchimentoFichaMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{
	
	private final static String CHANCELAR_VARIOS = "/avaliacao/chancelaCoordenador/chancelaVariasFichas";
	
	private final static String CHANCELAR_INDIVIDUAL = "/avaliacao/chancelaCoordenador/chancelaIndividual";
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	/** Responsável por realizar as operações de regra de negócio referentes ao preenchimento
	 * de ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;
	
	/** Responsável pelo consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/** Responsável por validar as informações de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Seleciona todos os campos da consulta */
	private boolean checkAll;
	
	/** Seleciona as fichas de avaliação para a consulta */
	private Map<AbstractFichaAvaliacao, Boolean> checkedFichas;
	
	/** Indica uma lista de fichas de avaliação */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	private UploadedFile anexo;
	
	private Arquivo arquivo;
	
	private boolean exibirDocumentacaoAvaliacao;
	
	private List<DiligenciaPci> diligenciasPci;
	
	/**
	 * Construtor padrão
	 */
	public ChancelarPreenchimentoFichaMBean(){
		
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		checkAll = false;
		checkedFichas = new HashMap<>();
		fichasAvaliacao = new ArrayList<>();
		arquivo = null;
		exibirDocumentacaoAvaliacao = false;
		
		diligenciasPci = new ArrayList<>();
	}
	
	/**
	 * Busca informações sobre a consulta
	 */
	private void setInfoConsultador(){
		consultador.setConsultador(this);
		consultador.reset();
		consultador.setDescricao("Homologar Ficha de Avaliação");
		consultador.setBloqueioSelecionar(false);
		
		consultador.setChancelar(true);
		
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setCheckArea(true);
		consultador.setDisableCheckArea(true);
		consultador.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE));
		consultador.setPeriodo(getDao(PeriodoAvaliacaoDao.class).findAvaliacaoQuadrienalAtualizada());

		if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
			consultador.setDisabledArea(true);
			consultador.setAreaAvaliacao(getDao(AreaAvaliacaoDao.class)
					.findProjetadoByNomeCodigoTipo(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getNome()).get(0));
		}
		
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws Exception {
		iniciarOperacao();
		
		consultador.setChancelar(true);
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		carregarDadosComplementares(false);
		
		consultador.setObj(obj);
		
		consultador.setDiligencia(ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getDiligenciasAvaliacao()));
		
		verificaEcarregaDocumentoAvaliacao();
		
		if(abstractFicha.isAvaliacaoMinterDinter())
			diligenciasPci = getDao(DiligenciaPciDao.class).findDiligenciasProjeto(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId());
		
		return redirect(CHANCELAR_INDIVIDUAL);
	}

	private void verificaEcarregaDocumentoAvaliacao() throws DAOException,
			ServicoDocumentosException {
		if (isAvaliacaoPrograma()){
			exibirDocumentacaoAvaliacao = exibirDocumentoAvaliacao();
			if(exibirDocumentacaoAvaliacao){
				DocumentoAvaliacaoArea documento = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(consultador.getPeriodo().getId(), 
						consultador.getAreaAvaliacao().getId(), TipoEtapa.AVALIACAO);
				
				if (ValidatorUtil.isNotEmpty(documento))
					arquivo = BeanUtil.getBean(ArquivoMBean.class).getArquivo(documento.getIdDocumento());
			}
				
		}
	}

	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoCursosNovos() throws Exception{
		reset();
		obj = new FichaAvaliacaoProposta();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		
		return consultador.consultar();
	}
	
	public long getQtdAvaliacaoCursosNovos() throws Exception{
		reset();
		obj = new FichaAvaliacaoProposta();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		return consultador.getQtdAvaliacaoCursosNovos();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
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
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO);
		
		return consultador.consultar();
	}
	
	public long getQtdAvaliacaoMinterDinter() throws Exception{
		return consultador.getQtdFichasChancelaMinterDinter();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
     */
	public String listarAvaliacaoPrograma() {
		checkTransacao("avaliacaoPrograma_fichaAvaliacao_homologar");
		
		reset();
		obj = new FichaAvaliacaoPrograma();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setDisabledTipo(true);
		consultador.setCheckPeriodo(true);
		consultador.setDisableCheckPeriodo(true);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO);
		
		return consultador.getPaginaListagem();
	}
	
	public long getQtdAvaliacaoPrograma() {
		setInfoConsultador();
		obj = new FichaAvaliacaoPrograma();
		
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setDisabledTipo(true);
		consultador.setCheckPeriodo(true);
		consultador.setDisableCheckPeriodo(true);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO);
		return consultador.getQtdFichasPrograma();
	}
	/**
	 * Responsável por realizar as consultas
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar() throws Exception{
		reset();
		
		consultador.consultar();
				
		return consultador.voltarListagem();
	}

	/**
	 * Responsável por marcar todas as propostas
	 * 
	 * @param e
	 */
	public void selecionarTodas(ValueChangeEvent e){
		checkAll = (boolean) e.getNewValue();
		
		checkedFichas = new HashMap<AbstractFichaAvaliacao, Boolean>();
		
		if(checkAll)
			for(AbstractFichaAvaliacao ficha : consultador.getFichasAvaliacao())
				checkedFichas.put(ficha, Boolean.TRUE);
		else
			for(AbstractFichaAvaliacao ficha : consultador.getFichasAvaliacao())
				checkedFichas.put(ficha, Boolean.FALSE);
	}
	
	/**
	 * Responsável por chancelar uma ficha de avaliação de uma área de avaliação
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws IOException 
	 * @throws DAOException 
	 */
	public String chancelar() throws NegocioException, IOException, DAOException {
		erros = new ListaMensagens();
		confirm.validate(getUsuarioLogado().getCoordenadorArea().getPessoa(), erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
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
			processador.chancelarCoordenadorArea(obj,true);				
		}
		
		reset();
		
		addMensagemInformacao("Ficha de Avaliação homologada com sucesso.");
		
		finalizarOperacao();
		
		return consultador.consultar();
	}
	
	/**
	 * Responsável por redirecionar para a chancela de várias fichas de avaliação de uma 
	 * área de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarChancelarVarios() throws Exception{
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		
		for(Entry<AbstractFichaAvaliacao, Boolean> e : checkedFichas.entrySet())
			if(e.getValue())
				fichasAvaliacao.add(e.getKey());
		
		if(ValidatorUtil.isEmpty(fichasAvaliacao)){
			addMensagemErro("É necessário selecionar pelo menos uma ficha de avaliação.");
			return null;
		}
		
		verificaEcarregaDocumentoAvaliacao();
		
		return redirect(CHANCELAR_VARIOS);
	}
	
	/**
	 * Responsável por chancelar várias fichas de avaliação de uma área de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws Exception
	 */
	public String chancelarVarios() throws DAOException, IOException {
		try {
			erros = new ListaMensagens();
			ListaMensagens errosDiligencia = new ListaMensagens();
			confirm.validate(getUsuarioLogado().getCoordenadorArea().getPessoa(), erros);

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
			
			if (!fichasAvaliacao.isEmpty()) {
				if (isAvaliacaoPrograma() && exibirDocumentacaoAvaliacao){
					if (arquivo == null){
						if (!validaAnexo()){
							return null;
						} else {
							Arquivo relatorio = new Arquivo(anexo);
							processador.chancelarAvaliacaoPrograma(fichasAvaliacao, relatorio);
						}
					} else {
						processador.chancelarAvaliacaoPrograma(fichasAvaliacao, arquivo);
					}
				} else {
					processador.chancelarCoordenadorArea(fichasAvaliacao);
				}
			}
			
			reset();

			if (!errosDiligencia.isEmpty()) {
				erros.addAll(errosDiligencia);
				addMensagens(erros);
			}else {
				addMensagemInformacao("Fichas de Avaliação homologadas com sucesso.");
			}
			finalizarOperacao();
			
			return consultador.consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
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
			
			return !getDao(FichaAvaliacaoProgramaDao.class).existePendenteChancelaCoordenadorArea(consultador.getPeriodo().getId(), 
					consultador.getAreaAvaliacao().getId(), idsPrograma);
		}
		
		return false;
	}
	
	public boolean isExibirHomologacaoProgramas() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITAR_HOMOLOGACAO_PROGRAMA);
	}
	
	public void removeDocumento(){
		arquivo = null;
	}
	
	public boolean isCheckAll() {
		return checkAll;
	}
	
	public void setCheckAll(boolean checkAll) {
		this.checkAll = checkAll;
	}
	
	public Map<AbstractFichaAvaliacao, Boolean> getCheckedFichas() {
		return checkedFichas;
	}

	public void setCheckedFichas(Map<AbstractFichaAvaliacao, Boolean> checkedFichas) {
		this.checkedFichas = checkedFichas;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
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

	public List<DiligenciaPci> getDiligenciasPci() {
		return diligenciasPci;
	}

	public void setDiligenciasPci(List<DiligenciaPci> diligenciasPci) {
		this.diligenciasPci = diligenciasPci;
	}
	
}