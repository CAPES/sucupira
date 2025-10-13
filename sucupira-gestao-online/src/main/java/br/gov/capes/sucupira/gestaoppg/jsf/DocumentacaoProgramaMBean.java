package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDetalheDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDocumentoDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorDocumentacaoPrograma;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.Tab;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar as operações de tela necessárias para o cadastro da documentação de programas
 * 
 * @author taeko
 *
 */

@Named
@SessionScoped
public class DocumentacaoProgramaMBean extends AbstractNavigationTabButtons<DocumentacaoDetalhe> {

	private static final String TRANSACAO = "gestaoppg_documentosProgramas_gerenciar";
	
	private static final String DADOS_GERAIS = "/gestaoppg/documentacaoPrograma/formDadosGerais";
	
	private static final String ASSOCIACAO_PROGRAMAS = "/gestaoppg/documentacaoPrograma/formAssociacaoPrograma";
	
	private static final String RESUMO = "/gestaoppg/documentacaoPrograma/formResumo";
	
	private static final String VISUALIZACAO = "/gestaoppg/documentacaoPrograma/viewDocumentacaoPrograma";
	
	private static final String LISTAGEM = "/gestaoppg/documentacaoPrograma/listaDocumentacaoPrograma";
	
	private static final String LISTAGEM_RELATORIO = "/coleta_online/relatorios/relDocumentacaoPrograma/formBuscaRelatorioDocumentacaoPrograma";
	
	/** Reponsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsavél pelo controle da paginação de programas na aba 'Associação de Programas' */
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	/** Responsável por concentrar as consulta do caso de uso */
	@Inject
	private DocumentacaoDetalheDao dao;
	
	/** Processador do caso de uso */
	@EJB
	private ProcessadorDocumentacaoPrograma processador;
	
	/** Utilizadas na seção de documentos do caso de uso para armazenar o arquivo anexado.*/
	private UploadedFile anexo;
	
	/** Utilizado para armazenas os dados temporarios de documento durante a associação de um arquivo */
	private DocumentacaoDocumento documento;
	
	/** Utilizado para armazenar os dados de documentos associados */
	private List<DocumentacaoDocumento> documentos;
	
	/** Utilizado para armazenar resultado da consulta de programas na aba 'Associação de Programas' */
	private List<Programa> programas;
	
	private List<SelectItem> programasIes;
	
	/** Utilizado para armazenar os programas selecionados para associação */
	private Map<Programa,Boolean> mapaProgramasSelecionados;
	
	/** Utilizado como referência para informar se foram selecionados todos os programas da página para associação */
	private boolean marcarTodosPagina;
	
	/** Utilizado para armazenar os programas associados na aba 'Associação de Programas' */
	private List<Programa> programasAssociados;
	
	/** Utilizado para armazenar os programas associados selecionados para desassociação */
	private Map<Programa,Boolean> mapaProgramasAssociadosSelecionados;
	
	/** Utilizado como referência para informar se foram selecionados todos os programas da página para associação */
	private boolean marcarTodosAssociadosPagina;
	
	/** Objetos associados aos filtros na tela de consulta */
	private InstituicaoEnsino instituicao;
	private Programa programa;
	private AreaAvaliacao areaAvaliacao;
	private AreaConhecimento areaConhecimento;
	private ProgramaModalidade modalidade;
	private TipoSituacao tipoSituacao;
	
	/** Variáveis utilizadas para determinar se quais filtros estão ativos para consulta*/
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkAreaConhecimento;
	private boolean checkModalidade;
	private boolean checkTpSituacao;
	private boolean checkDocUtilizadoAvalPrograma;
	
	/** Variáveis utilizadas como parâmetros para consulta */
	private long idProgramaConsulta;
	private String nmProgramaConsulta;
	private long idIesConsulta;
	private long idAreaAvalConsulta;
	private long idAreaConConsulta;
	private long idModalidadeConsulta;
	private long idTpSituacaoConsulta;
	
	/** Variáveis utilizadas na listagem do caso de uso */
	private String assunto;
	private Integer anoBase;
	private String nomePrograma;
	private String nomeDocumento;
	private Long tipoDocumento;
	private boolean avaliacao;
	private boolean checkAssunto;
	private boolean checkAnoBase;
	private boolean checkNomePrograma;
	private boolean checkNomeDocumento;
	private boolean checkTipoDocumento;
	private boolean checkAvaliacao;
	private List<DocumentacaoDetalhe> documentacoes;
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;

	public List<Long> getIdsAreaSubmissaoConsulta() {
		return idsAreaSubmissaoConsulta;
	}

	public void setIdsAreaSubmissaoConsulta(List<Long> idsAreaSubmissaoConsulta) {
		this.idsAreaSubmissaoConsulta = idsAreaSubmissaoConsulta;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	/** Indica as areas de avaliação */
	private List<AreaAvaliacao> areas;

	private List<Long> idsAreaSubmissaoConsulta;

	/** Indica a listagem de áreas de avaliação */
	private List<AreaAvaliacao> listaAreaAvaliacao;
	
	@PostConstruct
	private void reset(){
		
		obj = new DocumentacaoDetalhe();
		
		assunto = "";
		anoBase = null;
		nomePrograma = null;
		nomeDocumento = null;
		tipoDocumento = null;
		avaliacao = false;
		checkAssunto = false;
		checkAnoBase = false;
		checkNomePrograma = false;
		checkNomeDocumento = false;
		checkTipoDocumento = false;
		checkAvaliacao = false;
		checkDocUtilizadoAvalPrograma = false;
		documentacoes = new ArrayList<DocumentacaoDetalhe>();
		
		documento = new DocumentacaoDocumento();
		documento.inicializar();
		
		instituicao = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		areaConhecimento = new AreaConhecimento();
		modalidade = new ProgramaModalidade();
		tipoSituacao = new TipoSituacao();
		
		checkIes = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		checkModalidade = false;
		checkTpSituacao = false;
		
		documentos = new ArrayList<DocumentacaoDocumento>();
		programas = new ArrayList<Programa>();
		programasAssociados = new ArrayList<Programa>();
		resetaMarcacoesListagem();
		resetaMarcacoesAssociadosListagem();
		
		mapaAbas = new TreeMap<Integer, Tab>();
		mapaAbas.put(1, new Tab("Dados Gerais", true, DADOS_GERAIS));
		mapaAbas.put(2, new Tab("Associação de Programas", true, ASSOCIACAO_PROGRAMAS));
		mapaAbas.put(3, new Tab("Resumo", true, RESUMO));
		
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1, 50));
		setPaginacao(new PaginacaoListagem(1));

		areas = new ArrayList<AreaAvaliacao>();

		idsAreaSubmissaoConsulta = new ArrayList<Long>();
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		tipoExibicaoRelatorio = "html";
	}
	
	/**
	 * Inicia o processo de listagem
	 * @return
	 */
	public String iniciaListagem(){
		checkTransacao(TRANSACAO);
		reset();
		iniciarConversacao();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Inicia o processo de listagem da documentação dos programas.
	 * @return
	 */
	public String iniciaListagemDocumentacao(){
		checkTransacao(TRANSACAO);
		reset();
		iniciarConversacao();
		
		return redirect(LISTAGEM_RELATORIO);
	}	
	
	/**
	 * Inicia o processo de cadastro
	 * @return
	 * @throws Exception
	 */
	public String iniciaCadastro() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		iniciarConversacao();
		
		return mudarAba(0, 1);
	}
	
	/**
	 * Inicia o processo de alteração
	 * @param detalhe
	 * @return
	 * @throws Exception
	 */
	public String iniciaAlteracao(DocumentacaoDetalhe detalhe) throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		iniciarConversacao();
		
		obj = detalhe;
		documentos = getDao(DocumentacaoDocumentoDao.class).findByDocumentacaoDetalhe(obj.getId());
		for (DocumentacaoDocumento doc : documentos)
			doc.setArquivo(arquivoMBean.getArquivo(doc.getIdDocumento()));
		programasAssociados = getDao(DocumentacaoProgramaDao.class).findProgramaByDocumentacaoDetalhe(obj.getId());
		
		return mudarAba(0, 1);
	}
	
	/**
	 * executa o processo de remoção no caso de uso
	 * 
	 * @param detalhe
	 * @return
	 * @throws DAOException
	 */
	public String iniciaRemocao(DocumentacaoDetalhe detalhe) throws DAOException{
		checkTransacao(TRANSACAO);
		iniciarConversacao();
		
		processador.remove(detalhe);
		addMensagemInformacao("Documentação de programa removida com sucesso.");
		finalizarConversacao();
		
		return iniciaListagem();
	}
	
	/**
	 * Método que carrega os dados para visualização
	 * 
	 * @throws ServicoDocumentosException
	 */
	public void visualizar() throws ServicoDocumentosException{
		
		long idDocumentacao = getParameterLong("documentacaoDetalhe");
		getGenericDao().checkExitencia(DocumentacaoDetalhe.class, idDocumentacao);
		
		iniciarConversacao();
		
		objView = getGenericDao().findByPrimaryKey(DocumentacaoDetalhe.class, idDocumentacao);
		objView.setDocumentacaoDocumento(getDao(DocumentacaoDocumentoDao.class).findByDocumentacaoDetalhe(objView.getId()));
		
		for (DocumentacaoDocumento doc : objView.getDocumentacaoDocumento())
			doc.setArquivo(arquivoMBean.getArquivo(doc.getIdDocumento()));
		
		objView.setDocumentacaoPrograma(getDao(DocumentacaoProgramaDao.class).findByDocumentacaoDetalhe(objView.getId()));
		
	}
	
	/**
	 * Consulta utilizada na listagem do caso de uso
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{
		if(!validate())
			return null;

		getPaginacao().setPaginaAtual(1);

		ListaMensagens lista = validaFiltros();
		if(!lista.isEmpty()) {
			addMensagens(lista);
			return null;
		}
		
		carregarDadosListagem();
		
		if (documentacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Consulta utilizada na listagem do caso de uso
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultarDocumentacaoPrograma() throws Exception{
		if(!validate())
			return null;

		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		getPaginacao().setPaginaAtual(1);

//		ListaMensagens lista = validaFiltros();
//		if(!lista.isEmpty()) {
//			addMensagens(lista);
//			return null;
//		}
		if(tipoExibicaoRelatorio.equals("html")) {
			setParameterRequest("relatorioDoc");
			carregarDadosListagem();
		}else {
			relatorioXls();
		}
		
		if (documentacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		
		return LISTAGEM_RELATORIO;
	}

	public List<Long> popularListaArea(){
		List<Long> idsArea = new ArrayList<Long>();


			/*if(checkAreaAvaliacao){
				idsArea.add(areaAvaliacao.getId());
			} else {
				for (AreaAvaliacao a : listaAreaAvaliacao)
					idsArea.add(a.getId());
			}
*/


		if(ValidatorUtil.isNotEmpty(areas)){
			for(AreaAvaliacao a : areas){
				idsArea.add(a.getId());
			}
		}

		return idsArea;
	}

	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkAssunto){
			ValidatorUtil.validateRequiredFiltroBusca(assunto, "Assunto", lista);
			ValidatorUtil.validateMaxCaracteres(assunto, 1000, "Assunto", lista);
		}
		
		if (checkAnoBase){
			ValidatorUtil.validateRequiredFiltroBusca(anoBase, "Ano Base", lista);
			ValidatorUtil.validateRequired(anoBase,lista,String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Ano Base"));
		}
		
		if (checkNomePrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		
		if (checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(instituicao.getId(), "Instituição de Ensino", lista);
		
		if (checkNomeDocumento)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocumento, "Nome do Documento", lista);
		
		if (checkTipoDocumento)
			ValidatorUtil.validateRequiredFiltroBusca(tipoDocumento, "Tipo do Documento", lista);
		
		if (checkAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(avaliacao, "Utilizado na Avaliação?", lista);
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequired(idAreaAvalConsulta, "Área de Avaliação", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	
	public void carregarDadosListagem() throws Exception {
		
		String fluxoConsultaDocumentacaoPPG = getParameter("relatorioDoc");
		long IdIes = 0;
		long idPrograma = 0;
		
		if (checkIes)
			IdIes = instituicao.getId();
		
		if(fluxoConsultaDocumentacaoPPG != null && !fluxoConsultaDocumentacaoPPG.isEmpty()) {
			if(programa != null && programa.getId() > 0) {
				idPrograma = programa.getId();
			}
			documentacoes = getDao(DocumentacaoDetalheDao.class).findGeralDocumentacaoPrograma(assunto , anoBase ,idPrograma , nomePrograma ,IdIes,nomeDocumento, tipoDocumento, checkDocUtilizadoAvalPrograma , idAreaAvalConsulta ,"html",controladorPaginacao.getPaginacao());
			resetFiltrosConsulta();
		}else {
		
			documentacoes = getDao(DocumentacaoDetalheDao.class).findGeral((checkAssunto ? assunto : null), (checkAnoBase ? anoBase : 0), (checkNomePrograma ? nomePrograma : null), 
									(checkNomeDocumento ? nomeDocumento : null), (checkTipoDocumento ? tipoDocumento : null), 
									(checkAvaliacao ? true : null), (checkAreaAvaliacao ? idsAreaSubmissaoConsulta : null ), getPaginacao());
		}
	}
	
public void carregarDadosListagemDocumentacao() throws Exception {
		
		long IdIes = 0;
		long idPrograma = 0;
		
 		if (checkIes)
			IdIes = instituicao.getId();
		if(programa != null && programa.getId() > 0) {
				idPrograma = programa.getId();
			}
		
 		documentacoes = getDao(DocumentacaoDetalheDao.class).findGeralDocumentacaoPrograma(assunto , anoBase ,idPrograma , nomePrograma ,IdIes,nomeDocumento, tipoDocumento, checkDocUtilizadoAvalPrograma , idAreaAvalConsulta ,"html", controladorPaginacao.getPaginacao());
			
		
	}
	
	private String relatorioXls() throws IOException {
		
		long IdIes = 0;	
		long idPrograma = 0;
		
		List<String[]> linhas = addLinhasRelatorioDocumentacaoPrograma();
		if (checkIes)
			IdIes = instituicao.getId();
		
		if(programa != null && programa.getId() > 0) {
			idPrograma = programa.getId();
		}
		
		documentacoes = getDao(DocumentacaoDetalheDao.class).findGeralDocumentacaoPrograma(assunto , anoBase ,idPrograma , nomePrograma ,IdIes,nomeDocumento, tipoDocumento, checkDocUtilizadoAvalPrograma , idAreaAvalConsulta,"excel", null);
		
		gerarXlsDocumentacaoProgramas(linhas, documentacoes);
		
		return assunto;
	
	}
	
	private List<String[]> addLinhasRelatorioDocumentacaoPrograma() {
		List<String[]> linhas = new ArrayList<>();
		//"Tipo de Solicitação","Número da Solicitação","Ano da Solicitação",
		linhas.add(new String[]{"Código do Programa", "Nome do Programa", "Sigla da IES","Nome da Ies","Modalidade","Nível","Área de Avaliação","Ano Base","Assunto","Nome do documento","Tipo de documento","Documento utilizado na Avaliação"});
		return linhas;
	}
	
	
	
	private void gerarXlsDocumentacaoProgramas(List<String[]> linhas, List<DocumentacaoDetalhe> documentacoes) {
		
		for(DocumentacaoDetalhe d : documentacoes) {
			linhas.add(new String[] {
//						d.getTipoSolicitacao(),
//						String.valueOf(d.getNumeroSolicitacao()),
//						String.valueOf(d.getAnoSolicitacao()),
						d.getCodigoPrograma(),
						d.getNomePrograma(),
						d.getSiglaIes(),
						d.getNomeIes(), 
						d.getNomeModalidade(),
						d.getGrauAcademico(),
						d.getAreaAvaliacao(),
						String.valueOf(d.getAnoBase()),
						d.getAssunto(),
						d.getNomeDocumento(),
						d.getNmTpDocumento(),
						d.getDocUtilizadoNaAvaliacao()
			});
		}
		
		try {
			realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhas, "Documentação PPG"), "xlsx", "Documentação PPG");
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro na geração do relatório");
			e.printStackTrace();
		}
	}
	
	/**
	 * Realiza a mudança de aba ao clique na guia superior
	 * 
	 */
	@Override
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		if (!validarAba(abaOrigem, abaDestino)) 
			return null;
		
		if (mapaAbas.containsKey(abaOrigem))
			mapaAbas.get(abaOrigem).setHabilitada(true);

		mapaAbas.get(abaDestino).setHabilitada(false);		
		return redirect(mapaAbas.get(abaDestino).getPagina());
	}

	/**
	 * Método executado no clique do botão 'Voltar'
	 */
	@Override
	public String voltar(int abaAtual) throws Exception {
		// TODO Auto-generated method stub
		return mudarAba(abaAtual, abaAtual-1);
	}

	/**
	 * Verifica se a aba atual é a ultima no caso de uso
	 */
	@Override
	public boolean ultimaAba(int abaAtual) {
		// TODO Auto-generated method stub
		return abaAtual == mapaAbas.lastKey();
	}
	
	/**
	 * Executa as validações de todas as abas do processo
	 * @param abaOrigem
	 * @param abaDestino
	 * @return
	 */
	private boolean validarAba(int abaOrigem, int abaDestino) {
		
		if (!mapaAbas.containsKey(abaDestino)) 
			return false;
		
		if (abaOrigem == 1)
			return validaDadosGerais();
		
		if (abaOrigem == 2)
			return validaAssociacaoPrograma();
		
		return true;
	}

	/**
	 * Executa validação dos dados informados na aba 'Dados Gerais'
	 * @return
	 */
	private boolean validaDadosGerais() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAssunto(), "Assunto", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getAssunto(), 1000, "Assunto", lista);
		ValidatorUtil.validateNumeroInteiro(String.valueOf(obj.getAnoBase()), "Ano Base", lista);
		ValidatorUtil.validateRequired(obj.getAnoBase(),lista,String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Ano Base"));
		
		if (documentos.isEmpty())
			lista.addErro("É necessário adicionar, ao menos, um documento para continuar o cadastro.");
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}

	/**
	 * Executa validação dos dados informados na aba 'Associação de Programas';
	 * @return
	 */
	private boolean validaAssociacaoPrograma(){
		ListaMensagens lista = new ListaMensagens();
		
		if (programasAssociados.isEmpty())
			lista.addErro("É necessário associar, ao menos, um programa para continuar o cadastro.");
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Reseta os filtros da consulta de programas na aba 'Associação de Programas'
	 */
	private void resetFiltrosConsulta(){
		idProgramaConsulta = 0;
		nmProgramaConsulta = "";
		nomePrograma = new String();
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		idAreaConConsulta = 0;
		idModalidadeConsulta = 0;
		idTpSituacaoConsulta = 0;
		//anoBase = 0;
		//checkAnoBase = false;
		checkNomePrograma = false;
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		checkModalidade = false;
		checkTpSituacao = false;
		checkDocUtilizadoAvalPrograma = false;
		idsAreaSubmissaoConsulta = new ArrayList<>();


	}
	
	/**
	 * Realiza a validação dos filtros e executa a consulta de programas na aba 'Associação de Programas'
	 * 
	 * @param event
	 * @throws Exception
	 */
	public void consultaProgramas(AjaxBehaviorEvent event) throws Exception{
		ListaMensagens lista = validaFiltros();


		if (!lista.isEmpty()){
			addMensagensErroAjax(lista, event.getComponent().getClientId());
			return;
		}
				
		resetaMarcacoesListagem();
		carregarDadosListagemProgramas();
		
		if (programas.isEmpty()){
			addMensagemAvisoAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS, event.getComponent().getClientId());
			return;
		}
	}

	private ListaMensagens validaFiltros() {
		resetFiltrosConsulta();
		ListaMensagens lista = new ListaMensagens();

		if (checkIes && ValidatorUtil.validateRequiredFiltroBusca(instituicao, "Instituição de Ensino", lista))
			idIesConsulta = instituicao.getId();

		if (checkPrograma){
			if (ValidatorUtil.isNotEmpty(programa))
				idProgramaConsulta = programa.getId();
			else if (ValidatorUtil.isNotEmpty(programa.getNome()))
				nmProgramaConsulta = programa.getNome();
			else
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa");
		}

		if (checkAreaAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(areas, "Área de Avaliação", lista)) {
			idsAreaSubmissaoConsulta.clear();
			idsAreaSubmissaoConsulta = popularListaArea();
		}
		if (checkAreaConhecimento && ValidatorUtil.validateRequiredFiltroBusca(idAreaAvalConsulta, "Área de Conhecimento", lista))
			idAreaConConsulta = areaConhecimento.getId();

		if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista))
			idModalidadeConsulta = modalidade.getId();

		if (checkTpSituacao && ValidatorUtil.validateRequiredFiltroBusca(tipoSituacao, "Situação do Programa", lista))
			idTpSituacaoConsulta = tipoSituacao.getId();
		return lista;
	}

	/**
	 * Reseta as marcações de programas selecionado na listagem de programas para associação
	 */
	private void resetaMarcacoesListagem() {
		mapaProgramasSelecionados = new HashMap<Programa, Boolean>();
		marcarTodosPagina = false;
	}
	
	/**
	 * Reseta as marcações de programas selecionado na listagem de programas para desassociação
	 */
	private void resetaMarcacoesAssociadosListagem() {
		mapaProgramasAssociadosSelecionados = new HashMap<Programa, Boolean>();
		marcarTodosAssociadosPagina = false;
	}
	
	/**
	 * Método executado na paginação de programas para associação
	 * @throws Exception
	 */
	public void carregarDadosListagemProgramas() throws Exception {
		marcarTodosPagina = false;
		programas = getDao(ProgramaDao.class).findGeral(idProgramaConsulta, nmProgramaConsulta, idIesConsulta, 
				idAreaConConsulta, idAreaAvalConsulta, idModalidadeConsulta, idTpSituacaoConsulta, controladorPaginacao.getPaginacao());
	}

	/**
	 * Método executado ao adicionar um anexo na aba 'Dados Gerais'
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException{
		
		if (!validaAnexo())
			return null;
		
		if (!validaExistenciaDocumento())
			return null;
		
		ListaMensagens lista = new ListaMensagens();
		if (!ValidatorUtil.validateRequired(documento.getTipoDocumento(), "Tipo do Documento", lista)){
			addMensagens(lista);
			return null;
		}
		
		documento.setTipoDocumento(getGenericDao().findByPrimaryKey(TipoDocumento.class, documento.getTipoDocumento().getId()));
		documento.setArquivo(new Arquivo(anexo));
		documento.getArquivo().setTipo(documento.getTipoDocumento().getId());
		documentos.add(documento);
		
		documento = new DocumentacaoDocumento();
		documento.inicializar();
		anexo = null;
		
		return null;
	}

	/**
	 * Valida se o documento já foi anexado anteriormente 
	 * 
	 * @return
	 */
	private boolean validaExistenciaDocumento() {
		ListaMensagens lista = new ListaMensagens();
		for (DocumentacaoDocumento docs : documentos){
			if (anexo.getName().equalsIgnoreCase(docs.getArquivo().getNome())
					&& anexo.getSize() == docs.getArquivo().getTamanho()){
				lista.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Valida os dados do arquivo anexado
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	private boolean validaAnexo() throws IOException, DAOException, SQLException, ServicoDocumentosException{
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo != null){
			if(anexo.getSize() > (DocumentacaoDocumento.LIMITE_TAMANHO_ARQUIVO*2))		
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a "+((DocumentacaoDocumento.LIMITE_TAMANHO_ARQUIVO*2)/1024/1024)+" MB.");
			
			Arquivo arquivo = new Arquivo(anexo);
			if(!arquivoMBean.existeExtensaoArquivo(arquivo))
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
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
	 * Remove um documento anexado
	 * 
	 * @param documento
	 */
	public void removerDocumento(DocumentacaoDocumento documento){
		
		if (ValidatorUtil.isNotEmpty(documento.getTipoDocumento())
				&& ValidatorUtil.isNotEmpty(documento.getArquivo())){
			
			for (int i = 0; i <= documentos.size(); i++){
				DocumentacaoDocumento docs = documentos.get(i);
				
				if (docs.isDocumentoAvaliacao() == documento.isDocumentoAvaliacao()
						&& docs.getTipoDocumento().getId() == documento.getTipoDocumento().getId()
						&& docs.getArquivo().getNome().equalsIgnoreCase(documento.getArquivo().getNome())){
					documentos.remove(i);
				}
			}
			
		}
		
	}
	
	/**
	 * Responsável por marcar/desmarcar todos os programas listados na página para associação
	 * @param event
	 */
	public void marcaTodosPagina(ValueChangeEvent event){
		marcarTodosPagina = (boolean) event.getNewValue();
		for (Programa p : programas)
			mapaProgramasSelecionados.put(p, marcarTodosPagina);
	}
	
	/**
	 * Recupera quantos programas foram selecionado até o momento para associação
	 * @return
	 */
	public int getQntProgramasSelecionados(){
		int qnt = 0;
		if (ValidatorUtil.isNotEmpty(mapaProgramasSelecionados)){
			for(Boolean checked : mapaProgramasSelecionados.values())
				if(checked)
					qnt++;
		}
		
		return qnt;
	}
	
	/**
	 * Método executado para associar todos os programas selecionados para associação
	 * @param e
	 */
	public void associarSelecionados(AjaxBehaviorEvent e){
		boolean associouPrograma = false;
		if (ValidatorUtil.isNotEmpty(mapaProgramasSelecionados)){
			for(Entry<Programa,Boolean> programaSelecao : mapaProgramasSelecionados.entrySet()){
				if (programaSelecao.getValue() && !programasAssociados.contains(programaSelecao.getKey())){
					programasAssociados.add(programaSelecao.getKey());
					if (!associouPrograma)
						associouPrograma = true;
				}
			}
		}
		
		if (!associouPrograma){
			addMensagemAvisoAjax("Nenhum programa novo foi associado.", e.getComponent().getClientId());
		} else {
			addMensagemInformacaoAjax("Programa(s) associado(s) com sucesso.", e.getComponent().getClientId());
		}
		return;
	}
	
	/**
	 * Método executado para associar todos os programas retornados na conculta para associação
	 * 
	 * @param e
	 */
	public void associarTodos(AjaxBehaviorEvent e){
		List<Programa> todosProgramas = getDao(ProgramaDao.class).findGeral(idProgramaConsulta, nmProgramaConsulta, idIesConsulta, 
				idAreaConConsulta, idAreaAvalConsulta, idModalidadeConsulta, idTpSituacaoConsulta, null);
		
		if (!todosProgramas.isEmpty()) {
			for (Programa ppg : todosProgramas){
				if (!programasAssociados.contains(ppg))
					programasAssociados.add(ppg);
			}
			addMensagemInformacaoAjax("Programa(s) associado(s) com sucesso.", e.getComponent().getClientId());
		} else {
			addMensagemAvisoAjax("Nenhum programa novo foi associado.", e.getComponent().getClientId());
		}
		return;
	}
	
	/**
	 * Recupera quantos programas foram selecionado até o momento para desassociação
	 * @return
	 */
	public int getQntAssociadosSelecionados(){
		int qnt = 0;
		if (ValidatorUtil.isNotEmpty(mapaProgramasAssociadosSelecionados)){
			for(Boolean checked : mapaProgramasAssociadosSelecionados.values())
				if(checked)
					qnt++;
		}
		
		return qnt;
	}
	
	/**
	 * Método executado para deaassociar todos os programas selecionados para desassociação
	 * @param e
	 */
	public void desassociarSelecionados(AjaxBehaviorEvent e){
		boolean desassociouPrograma = false;
		if (ValidatorUtil.isNotEmpty(mapaProgramasAssociadosSelecionados)){
			for(Entry<Programa,Boolean> programaSelecao : mapaProgramasAssociadosSelecionados.entrySet()){
				if (programaSelecao.getValue() && programasAssociados.contains(programaSelecao.getKey())){
					programasAssociados.remove(programaSelecao.getKey());
					mapaProgramasAssociadosSelecionados.put(programaSelecao.getKey(), false);
					if (!desassociouPrograma)
						desassociouPrograma = true;
				}
			}
		}
		
		if (!desassociouPrograma){
			addMensagemAvisoAjax("Nenhum programa novo foi desassociado.", e.getComponent().getClientId());
		} else {
			marcarTodosAssociadosPagina = false;
			addMensagemInformacaoAjax("Programa(s) desassociado(s) com sucesso.", e.getComponent().getClientId());
		}
		return;
	}

	/**
	 * Método executado para desassociar todos os programas associados
	 * 
	 * @param e
	 */
	public void desassociarTodos(AjaxBehaviorEvent e){
		
		if (!programasAssociados.isEmpty()) {
			programasAssociados.clear();
			marcarTodosAssociadosPagina = false;
			addMensagemInformacaoAjax("Programa(s) desassociado(s) com sucesso.", e.getComponent().getClientId());
		} else {
			addMensagemAvisoAjax("Nenhum programa novo foi desassociado.", e.getComponent().getClientId());
		}
		return;
	}
	
	/**
	 * Método responsável pelo cadastro/alteração de documentação
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String finalizar() throws ArqException {
		checkTransacao(TRANSACAO);
		
		if (!validaDadosGerais() || !validaAssociacaoPrograma())
			return null;
		
		boolean isAlteracao = obj.getId() != 0;
		
		processador.cadastra(obj,documentos,programasAssociados);
		
		if (!isAlteracao)
			addMensagemInformacao("Cadastro realizado com sucesso!");
		else
			addMensagemInformacao("Alteração realizada com sucesso!");
		
		return iniciaListagem();
	}
	/**
	 * Responsável por adicionar uma área de avaliação à lista de áreas consideradas
	 * na consulta
	 *
	 * @param e
	 */
	public void addArea(AjaxBehaviorEvent e){
		if(ValidatorUtil.isEmpty(areaAvaliacao)){
			addMensagemErroAjax("Selecione uma área de avaliação.", e.getComponent().getClientId());
			return;
		}

		if(areas.contains(areaAvaliacao)){
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", e.getComponent().getClientId());
			return;
		}

		areas.add(areaAvaliacao);
		areaAvaliacao = new AreaAvaliacao();

		if(!checkAreaAvaliacao)
			checkAreaAvaliacao = true;
	}
	/**
	 * Responsável por remover uma área de avaliação da lista de áreas consideradas na consulta
	 */
	public void removerAreaAvaliacao(){
		AreaAvaliacao area = new AreaAvaliacao();
		area.setId(getParameterLong("id_area_avaliacao"));
		areas.remove(area);

		if(ValidatorUtil.isEmpty(areas))
			checkAreaAvaliacao = false;
	}
	
	public Collection<SelectItem> getTiposDocumento() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoDocumento.class, "nome", "ASC"), "id", "nome");
	}
	
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkIes = true;
		setCheckIes(true);
		if(instituicao != null && instituicao.getId() > 0)
			programasIes = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicao.getId()), "id", "descricao");
		else
			programasIes = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programa = new Programa();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	/**
	 * Retorna todas as áreas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllAreaAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}

	
	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public List<DocumentacaoDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentacaoDocumento> documentos) {
		this.documentos = documentos;
	}

	public DocumentacaoDocumento getDocumento() {
		return documento;
	}

	public void setDocumento(DocumentacaoDocumento documento) {
		this.documento = documento;
	}

	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public TipoSituacao getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacao tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckTpSituacao() {
		return checkTpSituacao;
	}

	public void setCheckTpSituacao(boolean checkTpSituacao) {
		this.checkTpSituacao = checkTpSituacao;
	}

	public List<Programa> getProgramas() {
		return programas;
	}

	public void setProgramas(List<Programa> programas) {
		this.programas = programas;
	}

	public Map<Programa, Boolean> getMapaProgramasSelecionados() {
		return mapaProgramasSelecionados;
	}

	public void setMapaProgramasSelecionados(
			Map<Programa, Boolean> mapaProgramasSelecionados) {
		this.mapaProgramasSelecionados = mapaProgramasSelecionados;
	}

	public boolean isMarcarTodosPagina() {
		return marcarTodosPagina;
	}

	public void setMarcarTodosPagina(boolean marcarTodosPagina) {
		this.marcarTodosPagina = marcarTodosPagina;
	}

	public List<Programa> getProgramasAssociados() {
		return programasAssociados;
	}

	public void setProgramasAssociados(List<Programa> programasAssociados) {
		this.programasAssociados = programasAssociados;
	}

	public Map<Programa, Boolean> getMapaProgramasAssociadosSelecionados() {
		return mapaProgramasAssociadosSelecionados;
	}

	public void setMapaProgramasAssociadosSelecionados(
			Map<Programa, Boolean> mapaProgramasAssociadosSelecionados) {
		this.mapaProgramasAssociadosSelecionados = mapaProgramasAssociadosSelecionados;
	}

	public boolean isMarcarTodosAssociadosPagina() {
		return marcarTodosAssociadosPagina;
	}

	public void setMarcarTodosAssociadosPagina(boolean marcarTodosAssociadosPagina) {
		this.marcarTodosAssociadosPagina = marcarTodosAssociadosPagina;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public Integer getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(Integer anoBase) {
		this.anoBase = anoBase;
	}

	public boolean isCheckAssunto() {
		return checkAssunto;
	}

	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(
			ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public List<DocumentacaoDetalhe> getDocumentacoes() {
		return documentacoes;
	}

	public void setDocumentacoes(List<DocumentacaoDetalhe> documentacoes) {
		this.documentacoes = documentacoes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNomeDocumento() {
		return nomeDocumento;
	}

	public void setNomeDocumento(String nomeDocumento) {
		this.nomeDocumento = nomeDocumento;
	}

	public Long getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(Long tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public boolean isAvaliacao() {
		return avaliacao;
	}

	public void setAvaliacao(boolean avaliacao) {
		this.avaliacao = avaliacao;
	}

	public boolean isCheckNomePrograma() {
		return checkNomePrograma;
	}

	public void setCheckNomePrograma(boolean checkNomePrograma) {
		this.checkNomePrograma = checkNomePrograma;
	}

	public boolean isCheckNomeDocumento() {
		return checkNomeDocumento;
	}

	public void setCheckNomeDocumento(boolean checkNomeDocumento) {
		this.checkNomeDocumento = checkNomeDocumento;
	}

	public boolean isCheckTipoDocumento() {
		return checkTipoDocumento;
	}

	public void setCheckTipoDocumento(boolean checkTipoDocumento) {
		this.checkTipoDocumento = checkTipoDocumento;
	}

	public boolean isCheckAvaliacao() {
		return checkAvaliacao;
	}

	public void setCheckAvaliacao(boolean checkAvaliacao) {
		this.checkAvaliacao = checkAvaliacao;
	}

	@Override
	public String salvar(int abaAtual) {
		// TODO Auto-generated method stub
		return null;
	}

	public List<SelectItem> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<SelectItem> programasIes) {
		this.programasIes = programasIes;
	}

	public boolean isCheckDocUtilizadoAvalPrograma() {
		return checkDocUtilizadoAvalPrograma;
	}

	public void setCheckDocUtilizadoAvalPrograma(boolean checkDocUtilizadoAvalPrograma) {
		this.checkDocUtilizadoAvalPrograma = checkDocUtilizadoAvalPrograma;
	}

	public long getIdIesConsulta() {
		return idIesConsulta;
	}

	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}
	
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public long getIdAreaAvalConsulta() {
		return idAreaAvalConsulta;
	}

	public void setIdAreaAvalConsulta(long idAreaAvalConsulta) {
		this.idAreaAvalConsulta = idAreaAvalConsulta;
	}

	

}
