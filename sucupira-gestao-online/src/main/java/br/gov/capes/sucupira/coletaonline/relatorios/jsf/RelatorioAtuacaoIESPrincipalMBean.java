package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;
import javax.persistence.Transient;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.AutocompleteMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPrincipal;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por gerar o relatório de Atuacao de IES como IES principal
 * 
 * @author Udson Domingos
 */
@Named("relatorioAtuacaoIESPrincipalMBean")
@SessionScoped
public class RelatorioAtuacaoIESPrincipalMBean extends SucupiraMBean<RelatorioAtuacaoIESPrincipalMBean> {

	/** Representa o programa de pós-graduação */
	@Transient
	protected Programa programa;

	////////////////// VARIÁVEIS USADAS NOS FILTROS DA LISTAGEM ////////////

	/** Representa a área de avaliação */
	private long idAreaAvaliacao;

	/** Representa a área de avaliação */
	private long idGrandeArea;

	private String tipoExibicaoRelatorio, nomePrograma;

	private InstituicaoEnsino instituicaoEnsino;

	private static final long serialVersionUID = 3420863725967057010L;

	public final static String RELATORIO = "/coleta_online/relatorios/relatorioAtuacaoInstituicaoPrincipal/relatorioAtuacaoInstituicaoPrincipal";
	public final static String FORM = "/coleta_online/relatorios/relatorioAtuacaoInstituicaoPrincipal/formularioAtuacaoInstituicaoPrincipal";

	/** HashMap de Instituições de Ensino */
	private HashMap<Programa, List<ProgramaIesPrincipal>> mapaProgramaIesPrincipal;

	private boolean checkPrograma, checkModalidade, checkInstituicao, checkAreaAvaliacao, checkGrandeArea, checkPeriodo,
			checkInstituicaoEnsino;

	private Date dataInicio, dataFim;

	private AreaAvaliacao areaAvaliacao;

	private List<SelectItem> programas;

	/** Representa o identificador de Modalidade */
	private long idModalidade;

	@SuppressWarnings("unchecked")
	public RelatorioAtuacaoIESPrincipalMBean() {
		checkPrograma = false;
		checkModalidade = false;
		checkPrograma = false;
		checkInstituicao = false;
		checkAreaAvaliacao = false;
		checkPeriodo = false;
		checkGrandeArea = false;
		checkInstituicaoEnsino = false;
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		idAreaAvaliacao = 0;
		tipoExibicaoRelatorio = "html";

	}

	/**
	 * Incializa os objetos
	 */
	public void reset() {
		checkInstituicao = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkGrandeArea = false;
		checkModalidade = false;
		checkPeriodo = false;
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		tipoExibicaoRelatorio = "html";
	}

	public String iniciar() {
		reset();
		return redirect(FORM);
	}

	/**
	 * Redireciona para a página do relatorio
	 * 
	 * @return
	 */
	public String irPaginaRelatorio() {
		return redirect(RELATORIO);
	}

	/**
	 * Consulta os dados no banco de dados
	 */

	@SuppressWarnings("unused")
	public String consultar() throws DAOException, IOException {
		Long idIES = null;
		Long idPrograma = null;
		Date dataInicio = null, dataFim = null;
		Long idArea = null;
		Long grandeAreaConsulta = null;
		Long modalidadeEnsinoConsulta = null;

		if (!validate())
			return null;

		if (checkInstituicao)
			idIES = instituicaoEnsino.getId();

		if (checkPrograma)
			idPrograma = programa.getId();

		if (checkAreaAvaliacao)
			idArea = idAreaAvaliacao;

		if (checkGrandeArea)
			grandeAreaConsulta = idGrandeArea;

		if (checkModalidade)
			modalidadeEnsinoConsulta = idModalidade;

		if (checkPeriodo) {

			if (!ValidatorUtil.isEmpty(this.dataInicio))
				dataInicio = this.dataInicio;

			if (!ValidatorUtil.isEmpty(this.dataFim))
				dataFim = this.dataFim;
		}

		mapaProgramaIesPrincipal = getDao(ProgramaDao.class).findAtuacaoIESPrincipal(idIES, idPrograma, idArea,
				grandeAreaConsulta, modalidadeEnsinoConsulta, dataInicio, dataFim);

		if (ValidatorUtil.isEmpty(mapaProgramaIesPrincipal)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		if (tipoExibicaoRelatorio.equals("xls")) {
			gerarXLS(mapaProgramaIesPrincipal);

		} else {
			return RELATORIO;

		}

		return null;

	}

	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 * @throws ParseException
	 */
	private void gerarXLS(HashMap<Programa, List<ProgramaIesPrincipal>> mapaProgramaIesPrincipal)
			throws FileNotFoundException, IOException {

	
		if (ValidatorUtil.isNotEmpty(mapaProgramaIesPrincipal)) {

			List<String[]> linhas = new ArrayList<String[]>();

			linhas.add(new String[] { "Código do Programa", "Nome do Programa", "Área de Avaliação", "Grande Área",
					"Modalidade Programa","Modalidade de Ensino","IES","Código IES","Sigla IES", "UF IES",
					"Data Ínicio IES Principal", "Data Fim IES Principal" });

			for (Programa p : mapaProgramaIesPrincipal.keySet()) {
				for (ProgramaIesPrincipal pIes : mapaProgramaIesPrincipal.get(p)) {
					
						linhas.add(new String[] { p.getCodigo(), p.getNome(), p.getNmAreaAvaliacao(),
								p.getNmGrandeArea(), p.getNmProgramaModalidade(), p.getNmModalidadeEnsino(),
								pIes.getNmIES(),pIes.getCdIES(), pIes.getSgIES(), pIes.getSgUF(),
								pIes.getDataInclusao() != null ? StringUtil.formataData(pIes.getDataInclusao()) : "-",
								pIes.getDataExclusao() != null ? StringUtil.formataData(pIes.getDataExclusao())
										: "-", });

				}
			}
			realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhas, "relatorio_atuacao_ies_principal"), "xlsx",
					"relatorio_atuacao_ies_principal");

		}

	}

	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();

		if (checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);

		if (checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);

		if (checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(idAreaAvaliacao, "Área de Avaliação", lista);

		if (checkGrandeArea)
			ValidatorUtil.validateRequiredFiltroBusca(idGrandeArea, "Grande Área", lista);

		if (checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade de Ensino", lista);

		if (checkPeriodo) {
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período de Vigência", lista);
			if (dataInicio != null && dataFim != null) {
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataInicio, true, "Período de Vigência", lista);
			}
		}

		addMensagens(lista);

		return lista.isEmpty();
	}

	/**
	 * Responsável pelo autocomplete de Programa de pós-graduação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception {
		return getMBean(AutocompleteMBean.class).programas(codigoNome);
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES
	 * selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkInstituicao = true;

		if (instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id",
					"descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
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

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckGrandeArea() {
		return checkGrandeArea;
	}

	public void setCheckGrandeArea(boolean checkGrandeArea) {
		this.checkGrandeArea = checkGrandeArea;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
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

	public void setCheckInstituicaoEnsino(boolean checkInstituicaoEnsino) {
		this.checkInstituicaoEnsino = checkInstituicaoEnsino;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public boolean isTipoExibicaoHtml() {
		return tipoExibicaoRelatorio.equals("html");
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isCheckInstituicaoEnsino() {
		return checkInstituicaoEnsino;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public long getIdGrandeArea() {
		return idGrandeArea;
	}

	public void setIdGrandeArea(long idGrandeArea) {
		this.idGrandeArea = idGrandeArea;
	}

	public HashMap<Programa, List<ProgramaIesPrincipal>> getMapaProgramaIesPrincipal() {
		return mapaProgramaIesPrincipal;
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

	/**
	 * Combo de modalidades de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
		itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
		return itens;
	}

	public List<SelectItem> getGrandeArea() throws Exception {
		return toSelectItens(getDao(AreaConhecimentoDao.class).findByGrandeArea(), "id", "nome");
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

}
