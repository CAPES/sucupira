package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;


/**
 * Responsável por realizar a consulta geral de trabalhos de conclusão.
 * 
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class ConsultaGeralTrabalhoConclusaoMBean extends SucupiraMBean<TrabalhoConclusao> {
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.trabalhoConclusao";
	public final static String TRANSACAO_ALTERACAO_DOCUMENTO = "coletaOnline_manutencaoTrabalhoConclusao_gerenciar";
	public final static String TRANSACAO_VIZUALIZACAO = "coletaOnline_manutencaoTrabalhoConclusao_visualizar";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralTrabalhoConclusao/listaConsultaGeralTrabalhoConclusao";
	private static final String DOCUMENTO_TRABALHO_CONCLUSAO = "/coleta_online/consultaGeralTrabalhoConclusao/formDocumentoTrabalhoConclusao";
	public final static String RELATORIOXLS = "xls";
	
	/** Representa as operações referentes ao Arquivo */
	@Inject
	protected ArquivoMBean arquivoMBean;
	
	/** Indica o arquivo anexado */
	private UploadedFile anexo;
	
	/** Realiza as validações de regra no que diz respeito ao trabalho de conclusão */
	@EJB
	protected ProcessadorTrabalhoConclusao processador;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPrograma, checkPeriodo, filtroSubtipo, filtroTitulo, filtroPeriodoDefesa;
	
	/** Representa uma Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicio, dataFim;
	
	/** Indica o título do trabalho de conclusão */
	private String titulo;
	
	/** HashMap com o resulta da consulta referente ao trabalho de conclusão */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>> resultadoConsulta;
	
	/** Representa uma lista com os programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Representa um sub tipo de produção */
	private SubtipoProducao subtipoProducao;
	
	/** Representa um mapa de Instituições de Ensino e programas de pós graduação */
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
	/** Indica se é a pagina de alteração do documento de trabalho de conclusão */
	private boolean alterarDocumento;
	
	/** Responsável pelos filtros da consulta*/
	private long idProgConsulta;		
	private Date dataInicialConsulta;
	private Date dataFimConsulta;		
	private String tituloConculta;
	private Long idSubTipoProducao;		
	private Long idInstituicao;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {
		checkInstituicao= false;
		checkPrograma= false;		
		checkPeriodo= false;
		filtroTitulo = false;
		filtroPeriodoDefesa = false;
		filtroSubtipo = false;
		
		titulo = "";		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		dataInicio = null;
		dataFim = null;
		subtipoProducao = new SubtipoProducao();
		
		programas = new ArrayList<SelectItem>();
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>>();
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Método responsável por redirecionar para a página da listagem
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String iniciarConsulta() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO, TRANSACAO_ALTERACAO_DOCUMENTO, TRANSACAO_VIZUALIZACAO);		
		reset();		
		
		alterarDocumento = getParameterBoolean("alterarDocumento");
		
		return LISTAGEM;
	}
	
	/**
	 * Método no qual retorna todos os sub tipos de produção
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtipoProducao() throws ConfiguracaoAmbienteException, Exception {
		return toSelectItens(getDao(SubtipoProducaoDao.class).findByTipoProducao(TipoProducao.TRABALHO_CONCLUSAO), "id", "nome");
	}
	
	/**
	 * Método responsável pela realização da consulta referente aos trabalhos de conclusão
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, IOException {
		checkTransacao(TRANSACAO, TRANSACAO_ALTERACAO_DOCUMENTO, TRANSACAO_VIZUALIZACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		boolean checkData = true;
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdf.setLenient(false);
		Date inicio = null;
		try {
			inicio = sdf.parse("02/01/1900");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		if(dataInicio != null && dataInicio.before(inicio)){
			checkData = false;
			dataInicio = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		}
		
		if(dataFim != null && dataFim.before(inicio)){
			checkData = false;
			dataFim = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		}
		
		if(checkInstituicao) 
			ValidatorUtil.validateRequiredIdCampoBusca(instituicaoEnsino.getId(), "Instituição de Ensino", lista);			

		if(checkPrograma)
			ValidatorUtil.validateRequiredIdCampoBusca(programa.getId(), "Programa", lista);
		
		if (filtroTitulo) {
			if (ValidatorUtil.isEmpty(titulo)) {
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Título");
			}
		}

		if (filtroSubtipo) {
			if (ValidatorUtil.isEmpty(subtipoProducao)) {
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA,
						"Tipo de Trabalho de Conclusão");
			}
		} 
		
		if (filtroPeriodoDefesa && checkData) {
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período de Defesa", lista);			
			if ( ! ValidatorUtil.isEmpty(dataInicio) && ! ValidatorUtil.isEmpty(dataFim))
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período de Defesa", lista);			
		} 
		
		if(!lista.isEmpty()) {
			addMensagens(lista);
			return null;
		}
		
		idProgConsulta = 0;		
		dataInicialConsulta = null;
		dataFimConsulta = null;		
		tituloConculta = null;
		idSubTipoProducao = null;		
		idInstituicao = null;
		
		if(checkPrograma)
			idProgConsulta = programa.getId();	
		
		if(filtroPeriodoDefesa && checkData) {
			dataInicialConsulta = dataInicio;
			dataFimConsulta = dataFim;
		}
		
		if(filtroTitulo)
			tituloConculta = titulo;
				
		if(filtroSubtipo)
			idSubTipoProducao = subtipoProducao.getId();
				
		if(checkInstituicao)
			idInstituicao = instituicaoEnsino.getId();
		setPaginacao(new PaginacaoListagem(1));		
		carregarDadosListagem();
		
		if(resultadoConsulta.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			addMensagemAviso(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
	}
	
	
	/**
	 * Método responsável por carregar os dados da listagem 
	 */
	@Override
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, DAOException {
		
		resultadoConsulta = getDao(TrabalhoConclusaoDao.class).findGeralTrabalhoConclusaoByTituloPeriodo(tituloConculta,
																										idSubTipoProducao,
																										null, null,
																										idProgConsulta,
																										idInstituicao,
																										null,
																										dataInicialConsulta, dataFimConsulta,getLimitacaoConsulta());

		mapIdNomeIes = getDao(ConsultaGeralDiscenteDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}

		mapIdNomePrograma = getDao(ConsultaGeralDiscenteDao.class).preencherNomesPrograma(idsPrograma);
	}
	
	/**
	 * Método usado para iniciar o caso de uso de cadastro de documento
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarCadastroDocumento() throws Exception{
		checkTransacao(TRANSACAO_ALTERACAO_DOCUMENTO);
		
		long idTrabalho = getParameterLong("idTrabalhoConclusao");
		
		obj = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, idTrabalho);
		obj.setAutorSelecionado(getDao(TrabalhoConclusaoDao.class).findAutor(obj.getId()));
		obj.setMembrosBancaExaminadora(getDao(BancaExaminadoraDao.class).findByTrabalhoConclusao(obj.getId()));
		
		if(ValidatorUtil.isNotEmpty(obj.getIdArquivo()))
			obj.setArquivo(arquivoMBean.getArquivo(obj.getIdArquivo()));
		
		return DOCUMENTO_TRABALHO_CONCLUSAO;
	}
	
	/**
	 * Método responsável por adicionar um arquivo a ser anexado
	 * 
	 * @return
	 * @throws Exception
	 */
	public String adicionarAnexo() throws Exception {
		
		if(!arquivoMBean.validateDocumentoDAV(anexo))
			return null;
		
		obj.setArquivo(new Arquivo(anexo));
		addMensagemInformacao("Documento anexado com sucesso.");
		
		return DOCUMENTO_TRABALHO_CONCLUSAO;
	}
	
	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerAnexo() {
		obj.setArquivo(null);
		obj.setIdArquivo(null);
	}
	
	/**
	 * Método responsável por salvar o documento ao trabalho de conclusão
	 * @return
	 * @throws DAOException
	 * @throws ArqException
	 */
	public String cadastrarDocumento() throws DAOException, ArqException{
		checkTransacao(TRANSACAO_ALTERACAO_DOCUMENTO);
		
		String retorno = null;
		
		try{
			if(validate()){
				processador.cadastrarDocumentoAnexo(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Trabalho de Conclusão");
				retorno = LISTAGEM;
			}
		} catch (NegocioException ne) {
			if(ne.getListaMensagens() != null && !ne.getListaMensagens().isEmpty())
				addMensagens(ne.getListaMensagens());
			else
				addMensagemErro(ne.getMessage());
			
			retorno = DOCUMENTO_TRABALHO_CONCLUSAO;
		}
		
		return retorno;
	}
		
	/**
	 * Valida os dados para serem salvos
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(obj.getArquivo(), "Documento", lista);
		if(!lista.isEmpty())
			addMensagens(lista);
		return lista.isEmpty();
	}

	/**
	 * Método responsável por retornar a listagem de programas associados a Instituição de Ensino
	 * selecionada
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkInstituicao = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Retorna a descrição da operação do caso de uso: Cadastrar ou Listar/Alterar.
	 * 
	 * @return
	 */
	@Override
	public String getDescricaoOperacao(){
		return alterarDocumento ? "Documentos de Trabalhos de Conclusão" : "Consulta Geral de Trabalhos de Conclusão";
	}
	
	
	/**
	 * Responsável por gerar o relatório em xls
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Nome Programa", "Autor", "Título", "Tipo de Trabalho de Conclusão", "Data da Defesa"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<TrabalhoConclusao>> mapTrabConc : resultConsulta.getValue().entrySet()){
				for (TrabalhoConclusao trab : mapTrabConc.getValue()){
					linhas.add(new String[]{
							mapIdNomeIes.get(resultConsulta.getKey()),
							mapIdNomePrograma.get(mapTrabConc.getKey()),
							trab.getAutorSelecionado().getRelacionamento().getSubPapel().getPessoa().getNmPessoa(),
							trab.getProducao().getNome(),
							trab.getProducao().getSubtipo().getNome(),
							CalendarUtil.format(trab.getProducao().getDataProducao(), "dd/MM/yyyy") 
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	public boolean isAcessoDav(){
		return getUsuarioLogado().isUsuarioDav() && getModuloObjAtual().isColetaOnline();
	}
	
	/**
	 * Volta o fluxo para a listagem de trabalhos.
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return LISTAGEM;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public Date getDataInicial() {
		return dataInicio;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicio = dataInicial;
	}

	public Date getDataFinal() {
		return dataFim;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFim = dataFinal;
	}

	public String getLinhaPesquisa() {
		return titulo;
	}

	public void setLinhaPesquisa(String linhaPesquisa) {
		this.titulo = linhaPesquisa;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

	public Map<Long, String> getMapIdNomeIes() {
		return mapIdNomeIes;
	}

	public void setMapIdNomeIes(Map<Long, String> mapIdNomeIes) {
		this.mapIdNomeIes = mapIdNomeIes;
	}

	public Map<Long, String> getMapIdNomePrograma() {
		return mapIdNomePrograma;
	}

	public void setMapIdNomePrograma(Map<Long, String> mapIdNomePrograma) {
		this.mapIdNomePrograma = mapIdNomePrograma;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public boolean isFiltroSubtipo() {
		return filtroSubtipo;
	}

	public void setFiltroSubtipo(boolean filtroSubtipo) {
		this.filtroSubtipo = filtroSubtipo;
	}

	public boolean isFiltroTitulo() {
		return filtroTitulo;
	}

	public void setFiltroTitulo(boolean filtroTitulo) {
		this.filtroTitulo = filtroTitulo;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public boolean isFiltroPeriodoDefesa() {
		return filtroPeriodoDefesa;
	}

	public void setFiltroPeriodoDefesa(boolean filtroPeriodoDefesa) {
		this.filtroPeriodoDefesa = filtroPeriodoDefesa;
	}

	public boolean isAlterarDocumento() {
		return alterarDocumento;
	}

	public void setAlterarDocumento(boolean alterarDocumento) {
		this.alterarDocumento = alterarDocumento;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
}
