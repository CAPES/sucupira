package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar a consulta geral de disciplinas.
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class ConsultaGeralDisciplinaMBean extends SucupiraMBean<Disciplina> {
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.disciplina";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralDisciplina/listaConsultaGeralDisciplina";
	
	public final static String VIEW = "/coleta_online/consultaGeralDisciplina/viewDisciplina";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Representa uma lista de programas e as categorias das disciplinas */
	private List<SelectItem> programas, categorias;
	
	/** HashMap com o resultado das consultas referentes a Disciplina */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> resultadoConsulta;
	
	/** Representa um mapa de Instituições de Ensino */
	private Map<Long, String> mapIdNomeIes;
	
	/** Representa um mapa com os programas de pós-graduação */
	private Map<Long, String> mapIdNomePrograma;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPrograma, checkNivel, checkPeriodo, checkDisciplina;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Indica a Disciplina visualizada */
	private Disciplina disciplinaVisualizada;
	
	/** Representa o nome da Disciplina */
	private String nomeDisciplina;
	
	private long nivel;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	/** Representa a consulta em relação a Disciplina */
	@Inject
	private ConsultaGeralDisciplinaDao dao;
	
	/**
	 * Inicializa os dados
	 */
	private void reset() {
		checkInstituicao= false;
		checkPrograma= false;
		checkNivel= false;
		checkPeriodo= false;
		checkDisciplina=false;
		
		nomeDisciplina = "";
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		
		programas = new ArrayList<SelectItem>();
		categorias = new ArrayList<SelectItem>();
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>>();
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		
		disciplinaVisualizada = new Disciplina();
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Método responsável por inicializar a consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String iniciarConsulta() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);
		
		reset();
		
		categorias = toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
		
		return LISTAGEM;
	}
	
	/**
	 * Realiza a consulta de Disciplinas
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception {
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
				
		if(!valitate())
			return null;
		
		long idInstConsulta = 0;
		long idProgConsulta = 0;
		long idNivelConsulta = 0;
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
		
		if(checkInstituicao)
			idInstConsulta = instituicaoEnsino.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkNivel)
			idNivelConsulta = nivel;
		
		if(checkPeriodo) {
			dataInicialConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		String nmDisciplina = "";
		if(checkDisciplina){
			nmDisciplina = nomeDisciplina;
		}
			
		resultadoConsulta = getDao(ConsultaGeralDisciplinaDao.class).findDisciplinasConsultaGeral(idInstConsulta, idProgConsulta, idNivelConsulta, dataInicialConsulta, dataFimConsulta, nmDisciplina, getLimitacaoConsulta());
		
		if(resultadoConsulta.isEmpty()) {
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		mapIdNomeIes = dao.preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}
		
		mapIdNomePrograma = dao.preencherNomesPrograma(idsPrograma);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
	}
	
	/**
	 * Valida os campos de dados referentes a Disciplina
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
		
		if(checkDisciplina)
			ValidatorUtil.validateRequiredFiltroBusca(getNomeDisciplina(), "Disciplina", lista);
		
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(nivel, "Nível", lista);
		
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
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		String dataExclusao = "";
		linhas.add(new String[]{"Nome da IES", "Sigla da IES", "Nome do Programa", "Código do Programa", "Disciplina", "Sigla", "Número", "Créditos", "Data de Início", "Data de Fim"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<Disciplina>> mapaDisciplina : resultConsulta.getValue().entrySet()){
				for (Disciplina discp : mapaDisciplina.getValue()){
					
					dataExclusao = "-";
					
					if(discp.getDataExclusao() != null)
						dataExclusao = discp.getDataExclusao().toString();
					
					linhas.add(new String[]{
							discp.getPrograma().getNomeIes(),
							discp.getProgramaInstituicao().getInstituicaoEnsino().getSgInstituicaoEnsino(),
							discp.getPrograma().getNome(),
							discp.getPrograma().getCodigoSNPG(),
							discp.getNome(),
							discp.getSigla(),
							discp.getNumero(),
							String.valueOf(discp.getCreditos()),
							discp.getDataInclusao().toString(),
							dataExclusao
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<SelectItem> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<SelectItem> categorias) {
		this.categorias = categorias;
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

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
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

	public long getNivel() {
		return nivel;
	}

	public void setNivel(long nivel) {
		this.nivel = nivel;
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

	public Disciplina getDisciplinaVisualizada() {
		return disciplinaVisualizada;
	}

	public void setDisciplinaVisualizada(Disciplina disciplinaVisualizada) {
		this.disciplinaVisualizada = disciplinaVisualizada;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> resultadoConsulta) {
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

	public boolean isCheckDisciplina() {
		return checkDisciplina;
	}

	public void setCheckDisciplina(boolean checkDisciplina) {
		this.checkDisciplina = checkDisciplina;
	}

	public String getNomeDisciplina() {
		return nomeDisciplina;
	}

	public void setNomeDisciplina(String nomeDisciplina) {
		this.nomeDisciplina = nomeDisciplina;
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

