package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralTurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar a consulta geral do docente
 * 
 * @author Jusabe Samuel
 *
 */
@Named("consultaGeralDocenteMBean")
@SessionScoped
public class ConsultaGeralDocenteMBean extends SucupiraMBean<Docente> {
	
	private static final String TRANSACAO = "coletaOnline.consultaGeral.docente";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralDocente/listaConsultaGeralDocente";
	
	public final static String VIEW = "/coleta_online/consultaGeralDocente/viewDocente";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Representa o id da Área de Avaliação*/
	private long idAreaAvaliacao;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Indica o nome do Docente */
	private String nomeDocente;
	
	/** Indica o cpf do Docente */
	private String cpfDocente;
	
	/** Indica a bolsa de produtividade */
	private String bolsaProdutividade;
	
	/** Representa uma lista de programas e categorias docente */
	private List<SelectItem> programas, categorias;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPeriodo, checkPrograma, checkCategoria, checkDocente, checkBolsaProdutividade, checkAreaAvaliacao, checkCpf;
	
	/** Representa a categoria Docente */
	private CategoriaDocente categoria;
	
	/** HashMap com o resultado das consultas em relação aos Docentes */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> resultadoConsulta;
	
	/** Representa um mapa de Instituições de Enisno e programas de pós-graduação */
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;

	private boolean statusVinculo = false;

	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	/**
	 * Incializa os objetos
	 */
	private void reset(){
		statusVinculo = false;

		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		categoria = new CategoriaDocente();
		nomeDocente = cpfDocente = "";
		bolsaProdutividade = "";
		dataInicial = null;
		dataFinal = null;

		checkInstituicao= false;
		checkPeriodo= false;
		checkPrograma= false;
		checkCategoria = false;
		checkDocente = false;
		checkBolsaProdutividade = false;
		exibirTipoRelatorio = true;
		checkAreaAvaliacao = false;
		tipoExibicaoRelatorio = "html";

		programas = new ArrayList<SelectItem>();
		categorias = new ArrayList<SelectItem>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Método que rediriciona para a página de consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsultar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		categorias = toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por realizar a consulta referente aos Docentes
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, IOException{
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		if(!valitate())
			return null;
		
		long  idInstConsulta = 0;
		if(checkInstituicao)
			idInstConsulta = instituicaoEnsino.getId();
		
		long  idProgConsulta = 0;
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		String nmDocente = "";
		if(checkDocente)
			nmDocente = nomeDocente;
		
		String cpf = "";
		if(checkCpf)
			cpf = cpfDocente;
		
		long  idCategConsulta = 0;
		if(checkCategoria)
			idCategConsulta = categoria.getId();
		
		String bolsaProdutividadeConsulta = null;
		if(checkBolsaProdutividade)
			bolsaProdutividadeConsulta = bolsaProdutividade;
		
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
		if(checkPeriodo){
			dataInicialConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		long idArea= 0;
		if(checkAreaAvaliacao)
			idArea = idAreaAvaliacao;
		
		resultadoConsulta = getDao(ConsultaGeralDocenteDao.class).consultaGeral(idInstConsulta, 
																				idProgConsulta, 
																				idCategConsulta, 
																				idArea,
																				dataInicialConsulta,
																				dataFimConsulta,
																				nmDocente, 
																				bolsaProdutividadeConsulta,
																				getLimitacaoConsulta(),
																				statusVinculo, cpf);
		
		if(resultadoConsulta.isEmpty()) {
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		mapIdNomeIes = getDao(ConsultaGeralTurmaDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralTurmaDao.class).preencherNomesPrograma(idsPrograma);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
	}
	
	/**
	 * Valida os campos de dados de Docente
	 * 
	 * @return
	 */
	private boolean valitate() {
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
		
		if(dataInicial != null && dataInicial.before(inicio)){
			checkData = false;
			dataInicial = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		}
		
		if(dataFinal != null && dataFinal.before(inicio)){
			checkData = false;
			dataFinal = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		}
		
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkCategoria)
			ValidatorUtil.validateRequiredFiltroBusca(categoria, "Categoria", lista);
		
		if(checkDocente)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocente, "Docente", lista);
		
		if(checkCpf)
			ValidatorUtil.validateRequiredFiltroBusca(cpfDocente, "CPF", lista);
		
		if(checkBolsaProdutividade)
			ValidatorUtil.validateRequiredFiltroBusca(bolsaProdutividade, "Bolsa de Produtividade e Pesquisa", lista);
		
		if(checkPeriodo && checkData){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Sigla IES", "Nome Programa", "Código Programa", "Nome Docente", "Categoria", "Status"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<DocenteRelacionamentoCategoria>> mapaDocente : resultConsulta.getValue().entrySet()){
				for (DocenteRelacionamentoCategoria docent : mapaDocente.getValue()){
					String status = docent.getDocente().getCategoriaDocente().getDataFim()!=null ? "Inativo" : "Ativo";
					linhas.add(new String[]{
							docent.getDocente().getPrograma().getIesPrincipal().getNmPessoa(),
							docent.getDocente().getPrograma().getIesPrincipal().getSgInstituicaoEnsino(),
							docent.getDocente().getPrograma().getNome(),
							docent.getDocente().getPrograma().getCodigoSNPG(),
							docent.getDocente().getPessoa().getNmPessoa(),
							docent.getDocente().getCategoriaDocente().getDenominacao(),
							status,
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public List<SelectItem> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<SelectItem> categorias) {
		this.categorias = categorias;
	}

	public CategoriaDocente getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaDocente categoria) {
		this.categoria = categoria;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>> resultadoConsulta) {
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

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public long getAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setAreaAvaliacao(long areaAvaliacao) {
		this.idAreaAvaliacao = areaAvaliacao;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	public boolean isCheckBolsaProdutividade() {
		return checkBolsaProdutividade;
	}

	public void setCheckBolsaProdutividade(boolean checkBolsaProdutividade) {
		this.checkBolsaProdutividade = checkBolsaProdutividade;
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

	public boolean getStatusVinculo() {
		return statusVinculo;
	}

	public String getStatusCategoria (Docente docente){
		return docente.getCategoriaDocente().getDataFim()!=null?"Inativo":"Ativo";
	}


	public void setStatusVinculo(boolean statusVinculo) {
		this.statusVinculo = statusVinculo;
	}

	public String getCpfDocente() {
		return cpfDocente;
	}

	public void setCpfDocente(String cpfDocente) {
		this.cpfDocente = cpfDocente;
	}

	public boolean isCheckCpf() {
		return checkCpf;
	}

	public void setCheckCpf(boolean checkCpf) {
		this.checkCpf = checkCpf;
	}
}
