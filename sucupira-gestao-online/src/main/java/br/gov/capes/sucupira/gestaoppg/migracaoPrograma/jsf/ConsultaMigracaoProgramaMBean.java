package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.enterprise.inject.spi.BeanManager;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.dominio.ETipoExportacao;
import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamento;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoAreaConcentracao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoConceito;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDiscente;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDisciplina;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDocente;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoFinanciador;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoFormulario;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoLinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoParticipante;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProducao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProducaoRelevante;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoTrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoTurma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

@Named
@ViewScoped
public class ConsultaMigracaoProgramaMBean implements Serializable {

	private static final String INDEX = "/gestao_gerente_dti/index";
	
	private static final String FORM = "/gestaoppg/migracaoPrograma/listagemMigracaoPrograma";
	
	private static final String VIEW = "/gestaoppg/migracaoPrograma/viewDadosMigracaoPrograma";
	
	private InstituicaoEnsino iesOrigem;
	
	private Programa programaOrigem;
	
	private InstituicaoEnsino iesDestino;
	
	private Programa programaDestino;
	
	private TipoMigracaoPrograma tipo;
	
	private ETipoExportacao tipoRetorno;
	
	private boolean checkIesOrigem;
	
	private boolean checkProgramaOrigem;
	
	private boolean checkIesDestino;
	
	private boolean checkProgramaDestino;
	
	private boolean checkTipo;
	
	private boolean checkAreaAvaliacaoOrigem;
	private boolean checkAreaAvaliacaoDestino;
	
	private List<MigracaoPrograma> listaMigracao;
	
	private long iesOrigemConsulta;
	private long programaOrigemConsulta;
	private long iesDestinoConsulta;
	private long programaDestinoConsulta;
	private long idAreaAvaliacaoDestino;
	private long idAreaAvaliacaoOrigem;
	private TipoMigracaoPrograma tipoConsulta;
	
	private MigracaoPrograma migracao;
	
	private List<Future<Boolean>> resultados;
	
	private boolean exibeProgresso;
	
	@Inject
	private ControladorPaginacaoListagem paginacao;
	
	@Inject
	private MigracaoProgramaDao dao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	@Named("genericDao")
	private GenericDao genericDao;
	
	@Inject
	private BeanManager beanManager;
	
	private AreaAvaliacao areaAvaliacaoOrigem;
	private AreaAvaliacao areaAvaliacaoDestino;
	
	@PostConstruct
	private void init() throws NegocioException{
		iesOrigem = new InstituicaoEnsino();
		programaOrigem = new Programa();
		iesDestino = new InstituicaoEnsino();
		programaDestino = new Programa();
		tipo = null;
		areaAvaliacaoDestino = new AreaAvaliacao();
		areaAvaliacaoOrigem = new AreaAvaliacao();
		
		tipoRetorno = ETipoExportacao.HTML;
		
		listaMigracao = new ArrayList<>();
		
		checkIesOrigem = checkIesDestino = checkProgramaOrigem = checkProgramaDestino = checkTipo = false;
		
		if (isExisteParametro("migracao")){
			
			carregaDadosVisualizacaoMigracao();
		}
	}

	private void carregaDadosVisualizacaoMigracao() throws NegocioException {
		Long id = getParameterLong("migracao");
		genericDao.checkExitencia(MigracaoPrograma.class, id);
		
		migracao = genericDao.findByPrimaryKey(MigracaoPrograma.class, id);
		
		Map<Curso,CursoConceito> conceitosOrigem = BeanUtil.getBean(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(migracao.getProgramaOrigem().getCursos()));
		for (Curso c : migracao.getProgramaOrigem().getCursos()){
			if (conceitosOrigem.containsKey(c))
				c.setCursoConceito(conceitosOrigem.get(c));
		}
		
		Map<Curso,CursoConceito> conceitosDestino = BeanUtil.getBean(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(migracao.getProgramaDestino().getCursos()));
		for (Curso c : migracao.getProgramaDestino().getCursos()){
			if (conceitosDestino.containsKey(c))
				c.setCursoConceito(conceitosDestino.get(c));
		}
		
		ExecutorService executorService = Executors.newCachedThreadPool();
		DadosMigradosDto dados = MigracaoProgramaHelper.StringToDadosMigracaoDto(migracao.getDetalheMigracao());
		
		List<Class<? extends ExecutorCarregamento>> carregamentos = Arrays.asList(
				ExecutorCarregamentoAreaConcentracao.class, 
				ExecutorCarregamentoLinhaPesquisa.class,
				ExecutorCarregamentoFinanciador.class,
				ExecutorCarregamentoFormulario.class,
				ExecutorCarregamentoDisciplina.class,
				ExecutorCarregamentoTurma.class,
				ExecutorCarregamentoProjetoPesquisa.class,
				ExecutorCarregamentoDiscente.class,
				ExecutorCarregamentoDocente.class,
				ExecutorCarregamentoParticipante.class,
				ExecutorCarregamentoProducao.class,
				ExecutorCarregamentoProducaoRelevante.class,
				ExecutorCarregamentoTrabalhoConclusao.class,
				ExecutorCarregamentoConceito.class);
		
		resultados = new ArrayList<>();
		exibeProgresso = true;
		for (Class<? extends ExecutorCarregamento> clazz : carregamentos){
			ExecutorCarregamento executor = BeanUtil.getBean(clazz);
			executor.setMigracao(migracao);
			executor.setDados(dados);
			
			resultados.add(executorService.submit(executor));
		}

		executorService.shutdown();
	}

	public void isCompleto(){
		if (resultados != null){
			
			for (Future<Boolean> future : resultados){
				if (!future.isDone())
					return;
			}
			exibeProgresso = false;
		}
		
		return;
	}
	
	/**
	 * Acessa o external context do JavaServer Faces
	 **/
	private ExternalContext getExternalContext() {
		if(FacesContext.getCurrentInstance() != null)
			return FacesContext.getCurrentInstance().getExternalContext();
		
		return null;
	}

	/**
	 * Recupera um parâmetro em Reques
	 */
	private String getParameter(String param) {
		return getCurrentRequest().getParameter(param);
	}

	private boolean isExisteParametro(String param){
		return getCurrentRequest().getParameterMap().containsKey(param);
	}

	/**
	 * Recupera um parâmetro em Request e retorna como Integer
	 * 
	 * @param param
	 * @return
	 */
	private Long getParameterLong(String param) {
		String value = getParameter(param);
		Long result = null;

		try {
			result = Long.parseLong(value);
		} catch(Exception e) {	
			result = new Long(0);
		}

		return result;
	}

	private FacesContext getFacesContext() {
		return FacesContext.getCurrentInstance();
	}
	
	/**
	 * Possibilita o acesso ao HttpServletRequest
	 */
	private HttpServletRequest getCurrentRequest() {
		return (HttpServletRequest) getExternalContext().getRequest();
	}
	
	/**
	 * Possibilita o acesso ao HttpServletRequest
	 */
	private HttpServletResponse getCurrentResponse() {
		return (HttpServletResponse) getExternalContext().getResponse();
	}
	
	public String consulta() throws IOException{
		iesOrigemConsulta =
		programaOrigemConsulta =
		iesDestinoConsulta =
		programaDestinoConsulta = 0;
		tipoConsulta = null;
		
		if(!validate())
			return null;
		
		if (tipoRetorno.equals(ETipoExportacao.HTML)){
			paginacao.setPaginacao(new PaginacaoListagem(1));
			carregaDadosListagem();
			
			if (ValidatorUtil.isEmpty(listaMigracao))
				ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (tipoRetorno.equals(ETipoExportacao.XLS)){
			List<MigracaoPrograma> migracoesXls = dao.findGeral(iesOrigemConsulta, programaOrigemConsulta, 0, iesDestinoConsulta, programaDestinoConsulta, tipoConsulta, idAreaAvaliacaoDestino, idAreaAvaliacaoOrigem, null);
			
			if (ValidatorUtil.isEmpty(migracoesXls)){
				ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			XlsReportBuilder builder = new XlsReportBuilder();
			builder.addReport("Migração de Programa", new MigracaoXlsReportBuilder(migracoesXls));
			
			realizaDownload(builder.finish());
		} else {
			ListaMensagemUtil.addMensagemErro("A opção de exportação selecionada não está disponível no momento.");
		}
		
		return null;
		
	}

	private boolean validate() {
		ListaMensagens erros = new ListaMensagens();
		
		if (checkIesOrigem && ValidatorUtil.validateRequired(iesOrigem, "Instituição de Origem", erros))
			iesOrigemConsulta = iesOrigem.getId();
		
		if (checkProgramaOrigem && ValidatorUtil.validateRequired(programaOrigem, "Programa de Origem", erros))
			programaOrigemConsulta = programaOrigem.getId();
		
		if (checkIesDestino && ValidatorUtil.validateRequired(iesDestino, "Instituição de Destino", erros))
			iesDestinoConsulta = iesDestino.getId();
		
		if (checkProgramaDestino && ValidatorUtil.validateRequired(programaDestino, "Programa de Destino", erros))
			programaDestinoConsulta = programaDestino.getId();
		
		if (checkTipo && ValidatorUtil.validateRequired(tipo, "Tipo de Migracao", erros))
			tipoConsulta = tipo;
		
		if (checkAreaAvaliacaoDestino && ValidatorUtil.validateRequired(areaAvaliacaoDestino, "Área de avaliação destino", erros))
			idAreaAvaliacaoDestino = areaAvaliacaoDestino.getId();
		
		if (checkAreaAvaliacaoOrigem && ValidatorUtil.validateRequired(areaAvaliacaoOrigem, "Área de avaliação origem", erros))
			idAreaAvaliacaoOrigem = areaAvaliacaoOrigem.getId();
		
		if (!erros.isEmpty()){
			ListaMensagemUtil.addMensagens(erros);
		}
		
		return erros.isEmpty();
	}
	
	public String cancelar(){
		return INDEX;
	}
	
	private void realizaDownload(SucupiraTempFile file) throws IOException{
		getCurrentResponse().setContentType("application/vnd.ms-excel");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio_migracao_programa.xls");
		
		OutputStream out = getCurrentResponse().getOutputStream();
		InputStream is = new FileInputStream(file);
		byte[] buf = new byte[819200];
		int c = 0;
		while ((c = is.read(buf, 0, buf.length)) > 0) {
			out.write(buf, 0, c);
			out.flush();
		}
		is.close();

		getFacesContext().responseComplete();
	}
	
	public void carregaDadosListagem(){
		listaMigracao = dao.findGeral(iesOrigemConsulta, programaOrigemConsulta, 0, iesDestinoConsulta, programaDestinoConsulta, tipoConsulta, idAreaAvaliacaoDestino, idAreaAvaliacaoOrigem, paginacao.getPaginacao());
	}
	
	public String gerarRelatorioDiscente() throws NegocioException, ConfiguracaoAmbienteException, IOException {
		
		if(!validate())
			return null;
		
		return BeanUtil.getBean(RelatorioMigracaoMBean.class, beanManager).gerarRelatorioDiscente(checkIesOrigem ? iesOrigemConsulta : 0, 
				checkProgramaOrigem ? programaOrigemConsulta : 0, checkIesDestino ? iesDestinoConsulta : 0,
						checkProgramaDestino ? programaDestinoConsulta : 0, checkTipo ? tipoConsulta : null, checkAreaAvaliacaoDestino ? idAreaAvaliacaoDestino : 0,
								checkAreaAvaliacaoOrigem ? idAreaAvaliacaoOrigem : 0);
	}
	
	public void carregaProgramaOrigem(AjaxBehaviorEvent e){
		programaOrigem = new Programa();
	}
	
	public void carregaProgramaDestino(AjaxBehaviorEvent e){
		programaDestino = new Programa();
	}
	
	public List<SelectItem> getProgramasPorIesOrigem(){
		if (ValidatorUtil.isNotEmpty(iesOrigem))
			return ComboBoxUtil.toSelectItens(programaDao.findByIES(iesOrigem.getId(), true, true),"id","descricao");
		
		return null;
	}
	
	public List<SelectItem> autocompletePrograma(String nomePrograma) throws Exception{
		return ComboBoxUtil.toSelectItens(programaDao.findNomeAndIES(nomePrograma.trim(), iesOrigem.getId(), true, true), "id", "descricao");
	}
	
	public List<SelectItem> getProgramasPorIesDestino(){
		if (ValidatorUtil.isNotEmpty(iesDestino))
			return ComboBoxUtil.toSelectItens(programaDao.findByIES(iesDestino.getId(), true, true),"id","descricao");
		
		return null;
	}
	
	public List<SelectItem> getTiposMigracao(){
		return ComboBoxUtil.toSelectItens(Arrays.asList(TipoMigracaoPrograma.NOVO_PROGRAMA, TipoMigracaoPrograma.FUSAO));
	}

	public List<SelectItem> getTiposExportacao(){
		return ComboBoxUtil.toSelectItens(Arrays.asList(ETipoExportacao.HTML,ETipoExportacao.XLS), "nome");
	}
	
	public InstituicaoEnsino getIesOrigem() {
		return iesOrigem;
	}

	public void setIesOrigem(InstituicaoEnsino iesOrigem) {
		this.iesOrigem = iesOrigem;
	}

	public Programa getProgramaOrigem() {
		return programaOrigem;
	}

	public void setProgramaOrigem(Programa programaOrigem) {
		this.programaOrigem = programaOrigem;
	}

	public InstituicaoEnsino getIesDestino() {
		return iesDestino;
	}

	public void setIesDestino(InstituicaoEnsino iesDestino) {
		this.iesDestino = iesDestino;
	}

	public Programa getProgramaDestino() {
		return programaDestino;
	}

	public void setProgramaDestino(Programa programaDestino) {
		this.programaDestino = programaDestino;
	}

	public TipoMigracaoPrograma getTipo() {
		return tipo;
	}

	public void setTipo(TipoMigracaoPrograma tipo) {
		this.tipo = tipo;
	}

	public boolean isCheckIesOrigem() {
		return checkIesOrigem;
	}

	public void setCheckIesOrigem(boolean checkIesOrigem) {
		this.checkIesOrigem = checkIesOrigem;
	}

	public boolean isCheckProgramaOrigem() {
		return checkProgramaOrigem;
	}

	public void setCheckProgramaOrigem(boolean checkProgramaOrigem) {
		this.checkProgramaOrigem = checkProgramaOrigem;
	}

	public boolean isCheckIesDestino() {
		return checkIesDestino;
	}

	public void setCheckIesDestino(boolean checkIesDestino) {
		this.checkIesDestino = checkIesDestino;
	}

	public boolean isCheckProgramaDestino() {
		return checkProgramaDestino;
	}

	public void setCheckProgramaDestino(boolean checkProgramaDestino) {
		this.checkProgramaDestino = checkProgramaDestino;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public List<MigracaoPrograma> getListaMigracao() {
		return listaMigracao;
	}

	public void setListaMigracao(List<MigracaoPrograma> listaMigracao) {
		this.listaMigracao = listaMigracao;
	}

	public ControladorPaginacaoListagem getPaginacao() {
		return paginacao;
	}

	public void setPaginacao(ControladorPaginacaoListagem paginacao) {
		this.paginacao = paginacao;
	}
	
	public MigracaoPrograma getMigracao() {
		return migracao;
	}
	
	public boolean isExibeProgresso() {
		return exibeProgresso;
	}
	
	public ETipoExportacao getTipoRetorno() {
		return tipoRetorno;
	}
	
	public void setTipoRetorno(ETipoExportacao tipoRetorno) {
		this.tipoRetorno = tipoRetorno;
	}
	
	private class MigracaoXlsReportBuilder extends AbstractXlsReportBuilder<MigracaoPrograma>{

		private List<MigracaoPrograma> migracoes;
		
		public MigracaoXlsReportBuilder(List<MigracaoPrograma> migracoes) {
			this.migracoes = migracoes;
		}
		
		@Override
		public void buildHeader() {
			addRow("Instituição de Ensino de Origem","Programa de Origem", "Área de Avaliação de Origem", "Código do Programa de Origem", "Instituição de Ensino de Destino",
					"Programa de Destino", "Área de Avaliação de Destino", "Código do Programa de Destino", "Tipo de Migração", "Data de Referência","Data da Migração");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(migracoes))
				buildRows(migracoes);
			
		}

		@Override
		public void buildRow(MigracaoPrograma obj) {
			addRow(obj.getIesOrigem().getNomeSigla(),obj.getProgramaOrigem().getNome(), obj.getProgramaOrigem().getAreaConhecimento().getAreaAvaliacao().getNome(), obj.getProgramaOrigem().getCodigoSNPG(), obj.getIesDestino().getNomeSigla(),
					obj.getProgramaDestino().getNome(), obj.getProgramaDestino().getAreaConhecimento().getAreaAvaliacao().getNome(), obj.getProgramaDestino().getCodigoSNPG() ,obj.getTipo().toString(), CalendarUtil.formatDate(obj.getDataReferencia()),
					CalendarUtil.formatDate(obj.getDataMigracao()));
		}
		
	}

	public boolean isCheckAreaAvaliacaoOrigem() {
		return checkAreaAvaliacaoOrigem;
	}

	public void setCheckAreaAvaliacaoOrigem(boolean checkAreaAvaliacaoOrigem) {
		this.checkAreaAvaliacaoOrigem = checkAreaAvaliacaoOrigem;
	}

	public boolean isCheckAreaAvaliacaoDestino() {
		return checkAreaAvaliacaoDestino;
	}

	public void setCheckAreaAvaliacaoDestino(boolean checkAreaAvaliacaoDestino) {
		this.checkAreaAvaliacaoDestino = checkAreaAvaliacaoDestino;
	}

	public AreaAvaliacao getAreaAvaliacaoOrigem() {
		return areaAvaliacaoOrigem;
	}

	public void setAreaAvaliacaoOrigem(AreaAvaliacao areaAvaliacaoOrigem) {
		this.areaAvaliacaoOrigem = areaAvaliacaoOrigem;
	}

	public AreaAvaliacao getAreaAvaliacaoDestino() {
		return areaAvaliacaoDestino;
	}

	public void setAreaAvaliacaoDestino(AreaAvaliacao areaAvaliacaoDestino) {
		this.areaAvaliacaoDestino = areaAvaliacaoDestino;
	}	
}
