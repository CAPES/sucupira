package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfExcelUnico;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfProducaoIntelectual;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean central para os relatórios de conferência de programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioConferenciaProgramaMBean")
@SessionScoped
public class RelatorioConferenciaProgramaMBean extends ProgramaIesMBean<Programa>{
	
	private static final long serialVersionUID = -1541719339334808323L;

	private String TRANSACAO = "coletaOnline.relatorio.conferenciaProgramaPeloCoordenador";
	private String TRANSACAO_CAPES = "coletaOnline.relatorio.conferenciaProgramaPelaDAV";
	private static final String FORM_RELATORIO = "/coleta_online/relatorios/conferencia/formRelatorio";
	private static final String FORM_RELATORIO_CAPES = "/coleta_online/relatorios/conferencia/formRelatorioCapes";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelProducoes";
	
	private static final String DOWNLOAD_RELATORIO_PROGRAMA = "/coleta_online/relatorios/conferencia/downloadRelPrograma";
	
	/** Representa a Intituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;	
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Ano para a geração dos relatórios de conferência */
	private Integer ano;
	
	private static Map<Integer, TemplateRelatorioProgramaMBean<?>> mbeans;
	
	private int valor;
	private int valorAgruparDocente;
	
	/** Indica se o agrupamento do relatório do docente é pela categoria */
	private boolean agruparDocenteCategoria;
	
	/** Indica se a categoria selecionada no combo foi a de docente */
	private boolean checkCategoriaDocente;
	
	/** Indica se a categoria selecionada no combo foi a de projeto de pesquisa */
	private boolean checkProjetoPesquisa;
	
	/** Indica se a categoria selecionada no combo foi a de projeto de pesquisa */
	private boolean checkTrabalhoConclusao;
	
	/** Indica se a categoria selecionada no combo foi a de Produção Intelectual */
	private boolean checkProducaoIntelectual;
	
	/** Indica se a categoria selecionada no combo foi a de Discente */
	private boolean checkDiscente;
	
	/** Indica se a categoria selecionada no combo foi a de Linha de Pesquisa */
	private boolean checkLinhaPesquisa;
			
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private int tipoExibicaoRelatorio;
	
	/** Indica a visualização do ano de referência do relatório */
	private boolean exibirAnoReferencia;
	
	/** Indica se o combo de subtipo de produção intelectual está habilitado */
	private boolean desativarSubtipoProducao;
	
	/** Armazena o id do tipo de produção para filtrar o relatório de produção intelectual */
	private long idTipoProducao;
	
	/** Armazena o id do subtipo de produção para filtrar o relatório de produção intelectual */
	private long idSubTipoProducao;
	
	/** Indica se o relatório está com erro */
	private boolean erro; 
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfProducaoIntelectual geradorRelatorio;
	
	/** Responsável pelo arquivo em envio */ 
	private SucupiraTempFile arquivo;
	
	private Future<SucupiraTempFile> result;
	
	private List<TipoProducao> tiposProducao;
	
	/** Indica se irá gerar os relatórios de todos os programas da instituição do pró-reitor */
	private boolean todosProReitor;
	
	private boolean todosProgramas;
	
	@EJB
	private ProcessadorRelConfExcelUnico processadorExcelUnico;
	
	private List<Integer> relatoriosComExcel = new ArrayList<Integer>(Arrays.asList(
			TemplateRelatorioProgramaMBean.DOCENTE,
			TemplateRelatorioProgramaMBean.DISCENTE,
			TemplateRelatorioProgramaMBean.EGRESSO,
			TemplateRelatorioProgramaMBean.POS_DOC,
			TemplateRelatorioProgramaMBean.PARTICIPANTE_EXTERNO,
			TemplateRelatorioProgramaMBean.TURMA,
			TemplateRelatorioProgramaMBean.DISCIPLINA,
			TemplateRelatorioProgramaMBean.PROJETO_PESQUISA,
			TemplateRelatorioProgramaMBean.TRABALHO_CONCLUSAO,
			TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL,
			TemplateRelatorioProgramaMBean.LINHA_PESQUISA
		)) ;
	
	static{
		mbeans = new HashMap<Integer, TemplateRelatorioProgramaMBean<?>>();
		mbeans.put(TemplateRelatorioProgramaMBean.DADOS_CADASTRAIS, BeanUtil.getBean(RelatorioDadosCadastraisConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.PROPOSTA, BeanUtil.getBean(RelatorioPropostaConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.LINHA_PESQUISA, BeanUtil.getBean(RelatorioLinhaPesquisaConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.PROJETO_PESQUISA, BeanUtil.getBean(RelatorioProjetoPesquisaConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.DISCIPLINA, BeanUtil.getBean(RelatorioDisciplinaConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.TURMA, BeanUtil.getBean(RelatorioTurmaConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.DOCENTE, BeanUtil.getBean(RelatorioDocenteConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.DISCENTE, BeanUtil.getBean(RelatorioDiscenteConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.PARTICIPANTE_EXTERNO, BeanUtil.getBean(RelatorioParticipanteExternoConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.FINANDICADOR, BeanUtil.getBean(RelatorioFinanciadorConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.TRABALHO_CONCLUSAO, BeanUtil.getBean(RelatorioTrabalhoConclusaoConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL, BeanUtil.getBean(RelatorioProducaoIntelectualConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.POS_DOC, BeanUtil.getBean(RelatorioPosDocConferenciaMBean.class));
		mbeans.put(TemplateRelatorioProgramaMBean.EGRESSO, BeanUtil.getBean(RelatorioEgressoConferenciaMBean.class));
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		programas = new ArrayList<SelectItem>();
		ano = CalendarUtil.getAnoAtual();	
		valor = 0;
		valorAgruparDocente = 0;
		tipoExibicaoRelatorio = 1;
		agruparDocenteCategoria = false;
		checkCategoriaDocente = false;
		checkProjetoPesquisa = false;
		checkTrabalhoConclusao = false;
		checkDiscente = false;
		checkLinhaPesquisa = false;
		exibirAnoReferencia = true;		
		desativarSubtipoProducao = true;
		checkProducaoIntelectual = false;
		setIdTipoProducao(0L);
		setIdSubTipoProducao(0L);
		arquivo = null;
		result = null;
		todosProReitor = false;
	}
	
	/**
	 * Método responsável por redirecionar para a página do relatório
	 * 
	 * @return
	 */
	public String entrarRelatorio(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM_RELATORIO);
	}
	
	/**
	 * Método responsável por redirecionar para a página de relatorio Capes
	 * 
	 * @return
	 */
	public String entrarRelatorioCAPES(){		
		checkTransacao(TRANSACAO_CAPES);
		reset();
		return redirect(FORM_RELATORIO_CAPES);	
	}
	
	
	/**
	 * Método responsável por redirecionar para o gerador do relatório
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preGerarRelProducao() throws Exception{
		checkTransacao(TRANSACAO);
		if (tipoExibicaoRelatorio == TemplateRelatorioProgramaMBean.XLS)
			return gerarRelatorio();
		instituicaoEnsino.setId(getProgramaIesAtual().getInstituicaoEnsino().getId());
		programa.setId(getProgramaIesAtual().getPrograma().getId());
		return gerarRelProducao();
	}
	
	/**
	 * Método responsável por redirecionar para o gerador de relatorio Capes
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preGerarRelProducaoCAPES() throws Exception{		
		checkTransacao(TRANSACAO_CAPES);
		return gerarRelProducao();
	}
	/**
	 * Método responsável pela geração do relatótio
	 * 
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate(false))
			return null;
		
		if(valor == TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL){
			Long[] params = {idTipoProducao, idSubTipoProducao};		
			return mbeans.get(valor).realizarConsulta(getProgramaIesAtual(), ano, params, tipoExibicaoRelatorio, todosProReitor);
		} else		
			return mbeans.get(valor).realizarConsulta(getProgramaIesAtual(), ano, null, tipoExibicaoRelatorio, todosProReitor);
		
	}
	
	public String gerarExcelUnicoDoPrograma(boolean todosProgramas) throws Exception {
		checkTransacao(TRANSACAO);
		
		if(!validate(true))
			return null;
		
		this.todosProgramas = todosProgramas;
		
		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
		
		arquivo = null;
		result = processadorExcelUnico.processarExcelUnicoDoPrograma(relatoriosComExcel, getProgramaIesAtual(), isModuloProReitor(), todosProgramas, ano);
		
		return redirect(DOWNLOAD_RELATORIO_PROGRAMA);	
	}

	/**
	 * Método responsável pela geração de relatório Capes
	 * 
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorioCAPES() throws Exception {
		checkTransacao(TRANSACAO_CAPES);
		
		ListaMensagens lista = new ListaMensagens();
		
		if(ano <= 0)
			ValidatorUtil.validateRequired(ano, "Ano de Referência", lista);
		else{
			if(ano > CalendarUtil.getAnoAtual()){
				addMensagemErro("Ano de Referência: informe um valor menor ou igual ao ano atual");
				return null;
			}
			
			if(ano < MENOR_ANO_BASE_COLETA){
				addMensagemErro("Ano de Referência: informe um valor maior ou igual a " + MENOR_ANO_BASE_COLETA + ".");
				return null;
			}
		}
		
		ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino", lista);
		ValidatorUtil.validateRequired(programa, "Programa", lista);
		ValidatorUtil.validateRequired(valor, "Categoria", lista);		
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		ProgramaInstituicaoEnsino pIes = getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoByProgramaInstituicaoEnsino(instituicaoEnsino.getId(), programa.getId());
		
		if(valor == TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL){
			Long[] params = {idTipoProducao, idSubTipoProducao};	
			return mbeans.get(valor).realizarConsulta(pIes, ano, params, tipoExibicaoRelatorio, todosProReitor);
		} else
			return mbeans.get(valor).realizarConsulta(pIes, ano, null, tipoExibicaoRelatorio, todosProReitor);
		
	}
	
	/**
	 * Responsável por gerar o relatório assíncrono para produções intelectuais
	 * 
	 * @return
	 * @throws Exception
	 */
	public String gerarRelProducao() throws Exception{
		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
		
		if (!validate(false))
			return null;
		
		arquivo = null;
		erro = false;
		
		ProgramaInstituicaoEnsino pIes = getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoByProgramaInstituicaoEnsino(instituicaoEnsino.getId(), programa.getId());
		
		long totalProducoes = getDao(ProducaoDao.class).findTotalProducoes(	pIes.getPrograma().getId(), 
																			pIes.getPrincipal() ? 0 : pIes.getInstituicaoEnsino().getId(), 
																			ano.intValue(), 
																			idTipoProducao,
																			idSubTipoProducao);
		
		if(totalProducoes == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(pIes.getInstituicaoEnsino().getId(), pIes.getPrograma().getId(), pIes.getPrincipal(), idTipoProducao, idSubTipoProducao, ano.intValue());
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
		
		return redirect(DOWNLOAD_RELATORIO);
	}
	
	/**
	 * Método responsável por realizar o downlioad do pdf de ficha
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		
		realizarDownloadArquivo(arquivo, "pdf", "conferencia_producoes_intelectuais");
		
		return null;
	}
	
	public String realizarDownloadExcelPrograma() throws Exception{
		
		realizarDownloadArquivo(arquivo, "xls", "conferencia_programa");
		
		return null;
	}
	
	/**
	 * Método utilizado por retornar a listagem de Programas associados a IES selecionada
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public List<SelectItem> getItens(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.DADOS_CADASTRAIS, "Dados Cadastrais"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.PROPOSTA, "Proposta"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.LINHA_PESQUISA, "Linha de Pesquisa"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.PROJETO_PESQUISA, "Projeto de Pesquisa"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.DISCIPLINA, "Disciplina"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.TURMA, "Turma"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.DOCENTE, "Docente"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.DISCENTE, "Discente"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.EGRESSO, "Egresso"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.PARTICIPANTE_EXTERNO, "Participante Externo"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.POS_DOC, "Pós-Doc"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.FINANDICADOR, "Financiador"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.TRABALHO_CONCLUSAO, "Trabalho de Conclusão"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL, "Produção Intelectual"));
		
		return itens;
	}
	
	/**
	 * Método repsonsável por agrupar Docente por nome e categoria
	 * 
	 * @return
	 */
	public List<SelectItem> getAgruparDocente(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.AGRUPAR_NOME, "Nome"));
		itens.add(new SelectItem(TemplateRelatorioProgramaMBean.AGRUPAR_CATEGORIA, "Categoria"));
		
		return itens;
	}
	
	
	public List<SelectItem> getTiposProducaoIntelectual(){
		if(tiposProducao == null){
			tiposProducao = getDao(TipoProducaoDao.class).findAtivosProjetado();
			tiposProducao.remove(new TipoProducao(TipoProducao.TRABALHO_CONCLUSAO));
		}
		return toSelectItens(tiposProducao, "id", "nome");
	}
	
	public List<SelectItem> getSubtiposProducaoIntelectual(){	
		if(ValidatorUtil.isEmpty(getIdTipoProducao())){
			setDesativarSubtipoProducao(true);
			return null;
		}else{
			setDesativarSubtipoProducao(false);
			return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(getIdTipoProducao()), "id", "nome");
		}			
		
	}
	
	/**
	 * Retorna as linhas de pesquisa do programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<SelectItem> getLinhasPesquisa() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nomeLinhaArea");
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(boolean excelUnico){
		ListaMensagens lista = new ListaMensagens();
		
		if(ano <= 0)
			ValidatorUtil.validateRequired(ano, "Ano de Referência", lista);
		else{
			if(ano > CalendarUtil.getAnoAtual()){
				lista.addErro("Ano de Referência: informe um valor menor ou igual ao ano atual");
				addMensagens(lista);
				return false;
			}
			
			if(ano < MENOR_ANO_BASE_COLETA){
				lista.addErro("Ano de Referência: informe um valor maior ou igual a " + MENOR_ANO_BASE_COLETA + ".");
				addMensagens(lista);
				return false;
			}
		}

		if (!excelUnico) {
			ValidatorUtil.validateRequired(valor, "Categoria", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public int getValor() {
		return valor;
	}

	public void setValor(int valor) {
		this.valor = valor;
		
		if(valor == TemplateRelatorioProgramaMBean.DOCENTE)
			setCheckCategoriaDocente(true);
		else
			setCheckCategoriaDocente(false);
		
		setCheckProjetoPesquisa(valor == TemplateRelatorioProgramaMBean.PROJETO_PESQUISA);
		setCheckProducaoIntelectual( valor == TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL );
		setCheckDiscente(valor == TemplateRelatorioProgramaMBean.DISCENTE);
		setCheckTrabalhoConclusao(valor == TemplateRelatorioProgramaMBean.TRABALHO_CONCLUSAO);
		setCheckLinhaPesquisa(valor == TemplateRelatorioProgramaMBean.LINHA_PESQUISA);
		
		setExibirAnoReferencia(true);				
	}
	
	/**
	 * Indica se o relatório escolhido possui implamentacao em html e em xls
	 * @return
	 */
	public boolean isExibirTipos() {
		return relatoriosComExcel.contains(valor);
	}
	
	public boolean isXls() {
		return tipoExibicaoRelatorio == TemplateRelatorioProgramaMBean.XLS;
	}
	
	public boolean isProReitor() {
		return isModuloProReitor();
	}
	
	public boolean isAbrirNovaAba() {
		return isExibirTipos() && isXls();
	}
	
	public List<SelectItem> getTiposExibicaoRelatorio(){
		
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		if (valor == TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL) {
			lista.add(new SelectItem(TemplateRelatorioProgramaMBean.PDF, "PDF"));
			if (tipoExibicaoRelatorio != TemplateRelatorioProgramaMBean.PDF && tipoExibicaoRelatorio != TemplateRelatorioProgramaMBean.XLS)
				tipoExibicaoRelatorio = TemplateRelatorioProgramaMBean.PDF;
		} else {
			lista.add(new SelectItem(TemplateRelatorioProgramaMBean.HTML, "HTML"));
			if (tipoExibicaoRelatorio != TemplateRelatorioProgramaMBean.HTML && tipoExibicaoRelatorio != TemplateRelatorioProgramaMBean.XLS)
				tipoExibicaoRelatorio = TemplateRelatorioProgramaMBean.HTML;
		}
		lista.add(new SelectItem(TemplateRelatorioProgramaMBean.XLS, "XLS"));
		
		return lista;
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

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public int getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(int tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public int getValorAgruparDocente() {
		return valorAgruparDocente;
	}

	public void setValorAgruparDocente(int valorAgruparDocente) {
		this.valorAgruparDocente = valorAgruparDocente;
		if(valorAgruparDocente == TemplateRelatorioProgramaMBean.AGRUPAR_CATEGORIA)
			setAgruparDocenteCategoria(true);
		else
			setAgruparDocenteCategoria(false);
	}

	public boolean isAgruparDocenteCategoria() {
		return agruparDocenteCategoria;
	}

	public void setAgruparDocenteCategoria(boolean agruparDocenteCategoria) {
		this.agruparDocenteCategoria = agruparDocenteCategoria;
	}

	public boolean isCheckCategoriaDocente() {
		return checkCategoriaDocente;
	}

	public void setCheckCategoriaDocente(boolean checkCategoriaDocente) {
		this.checkCategoriaDocente = checkCategoriaDocente;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public boolean isExibirAnoReferencia() {
		return exibirAnoReferencia;
	}

	public void setExibirAnoReferencia(boolean exibirAnoReferencia) {
		this.exibirAnoReferencia = exibirAnoReferencia;
	}

	public boolean isCheckProjetoPesquisa() {
		return checkProjetoPesquisa;
	}

	public void setCheckProjetoPesquisa(boolean checkProjetoPesquisa) {
		this.checkProjetoPesquisa = checkProjetoPesquisa;
	}
	
	public boolean isCheckTrabalhoConclusao() {
		return checkTrabalhoConclusao;
	}

	public void setCheckTrabalhoConclusao(boolean checkTrabalhoConclusao) {
		this.checkTrabalhoConclusao = checkTrabalhoConclusao;
	}
	
	public boolean isCheckDiscente() {
		return checkDiscente;
	}

	public void setCheckDiscente(boolean checkDiscente) {
		this.checkDiscente = checkDiscente;
	}
	
	public long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public long getIdSubTipoProducao() {
		return idSubTipoProducao;
	}

	public void setIdSubTipoProducao(long idSubTipoProducao) {
		this.idSubTipoProducao = idSubTipoProducao;
	}

	public boolean isCheckProducaoIntelectual() {
		return checkProducaoIntelectual;
	}

	public void setCheckProducaoIntelectual(boolean checkProducaoIntelectual) {
		this.checkProducaoIntelectual = checkProducaoIntelectual;
	}

	public boolean isDesativarSubtipoProducao() {
		return desativarSubtipoProducao;
	}

	public void setDesativarSubtipoProducao(boolean desativarSubtipoProducao) {
		this.desativarSubtipoProducao = desativarSubtipoProducao;
	}
	
	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}
	
	/**
	 * Informa se o relatório foi concluído
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				arquivo = null;
				throw new Exception(e);
			}
			
			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	/**
	 * Informa se o download é permitido, ou seja, se a consulta retornou alguma producao 
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isDownloadPronto() throws Exception{
		
		if(isRelatorioPronto()){
			if(arquivo.length() != 0)
				return true;
		}
		
		return false;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public boolean isTodosProReitor() {
		return todosProReitor;
	}

	public void setTodosProReitor(boolean todosProReitor) {
		this.todosProReitor = todosProReitor;
	}

	public boolean isTodosProgramas() {
		return todosProgramas;
	}

	public void setTodosProgramas(boolean todosProgramas) {
		this.todosProgramas = todosProgramas;
	}

	public boolean isCheckLinhaPesquisa() {
		return checkLinhaPesquisa;
	}

	public void setCheckLinhaPesquisa(boolean checkLinhaPesquisa) {
		this.checkLinhaPesquisa = checkLinhaPesquisa;
	}
	
}
