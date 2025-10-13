package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralTurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar a consulta geral das turmas.
 * @author Jusabe Samuel
 *
 */

@Named
@SessionScoped
public class ConsultaGeralTurmaMBean extends SucupiraMBean<Turma>{
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.turma";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralTurma/listaConsultaGeralTurma";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Representa um Intituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa um programa de pós-graduação */
	private Programa programa;
	
	/** Representa o tipo de regime de letivo */
	private TipoRegimeLetivo tipoRegimeLetivo;
	
	/** Indica o regime letivo */
	private RegimeLetivo regimeLetivo;
	
	/** Indica o período utilizado na consulta */
	private int anoInicio, anoFim;
	
	/** Representa um mapa com as Intituições de Ensino */
	private Map<Long, String> mapIdNomeIes;
	
	/** Representa um mapa com os programas de pós-graduação */
	private Map<Long, String> mapIdNomePrograma;
	
	private List<SelectItem> programas, tipoRegimesLetivos, regimesLetivos;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPrograma, checkTurma, checkPeriodo;
	
	/** HashMap responsável pelos resultados da da consulta referente a turma */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>> resultadoConsulta;
	
	/** Representa o nome da turma */
	private String nomeTurma;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		tipoRegimeLetivo = new TipoRegimeLetivo();
		regimeLetivo = new RegimeLetivo();
		
		checkInstituicao= false;
		checkPrograma= false;
		checkPeriodo = false;
		checkTurma=false;
		
		nomeTurma = "";
		anoInicio = 0;
		anoFim = 0;
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		programas = new ArrayList<SelectItem>();
		tipoRegimesLetivos = new ArrayList<SelectItem>();
		regimesLetivos = new ArrayList<SelectItem>();
		
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsultar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		tipoRegimesLetivos = toSelectItens(getDao(TipoRegimeLetivoDao.class).findAllAtivos(), "id", "denominacao");
		
		return LISTAGEM;
	}
	
	/** Método responsável pela consulta de turmas
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String consultar() throws ConfiguracaoAmbienteException, IOException, SQLException{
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
		
		String nmTurma = "";
		if(checkTurma){
			nmTurma = nomeTurma;
		}
		
		int anoInicioConsulta = 0;
		int anoFimConsulta = 0;
		if(checkPeriodo){
			anoInicioConsulta =  anoInicio;
			anoFimConsulta = anoFim;
		}
		
		resultadoConsulta = getDao(ConsultaGeralTurmaDao.class).consultaGeral(idInstConsulta, 
																			  idProgConsulta, 
																			  anoInicioConsulta, anoFimConsulta,
																			  nmTurma, 
																			  getLimitacaoConsulta());
		
		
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
	 * Método responsável pela validação dos campos da consulta
	 * 
	 * @return
	 */
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTurma)
			ValidatorUtil.validateRequiredFiltroBusca(getNomeTurma(), "Turma", lista);
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkPeriodo){
			if(anoInicio == 0 && anoFim == 0)
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Anos");
			if(anoFim != 0 && anoInicio > anoFim)
				lista.addErro(MensagensArquitetura.ANO_INICIAL_MENOR_FINAL, "Anos");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Nome Programa", "Período/Ano", "Disciplina", "Curso"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<Turma>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<Turma>> mapTurma : resultConsulta.getValue().entrySet()){
				for (Turma turm : mapTurma.getValue()){
					linhas.add(new String[]{
							mapIdNomeIes.get(resultConsulta.getKey()),
							mapIdNomePrograma.get(mapTurma.getKey()),
							turm.getPeriodoAno(),
							turm.getDisciplina().getNome(),
							turm.getDescricaoCursos()
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS) && !resultadoConsulta.isEmpty())
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}

	/**
	 * Método utilizado por retorna a listagem de programa associados a IES selecionada.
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
	 * Método utilizado por retorna a listagem de Regimes Letivos associados ao Tipo Regime 
	 * Letivo selecionado
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */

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

	public TipoRegimeLetivo getTipoRegimeLetivo() {
		return tipoRegimeLetivo;
	}

	public void setTipoRegimeLetivo(TipoRegimeLetivo tipoRegimeLetivo) {
		this.tipoRegimeLetivo = tipoRegimeLetivo;
	}

	public List<SelectItem> getTipoRegimesLetivos() {
		return tipoRegimesLetivos;
	}

	public void setTipoRegimesLetivos(List<SelectItem> tipoRegimesLetivos) {
		this.tipoRegimesLetivos = tipoRegimesLetivos;
	}

	public List<SelectItem> getRegimesLetivos() {
		return regimesLetivos;
	}

	public void setRegimesLetivos(List<SelectItem> regimesLetivos) {
		this.regimesLetivos = regimesLetivos;
	}

	public RegimeLetivo getRegimeLetivo() {
		return regimeLetivo;
	}

	public void setRegimeLetivo(RegimeLetivo regimeLetivo) {
		this.regimeLetivo = regimeLetivo;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>> resultadoConsulta) {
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

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckTurma() {
		return checkTurma;
	}

	public void setCheckTurma(boolean checkTurma) {
		this.checkTurma = checkTurma;
	}

	public String getNomeTurma() {
		return nomeTurma;
	}

	public void setNomeTurma(String nomeTurma) {
		this.nomeTurma = nomeTurma;
	}

	public int getAnoInicio() {
		return anoInicio;
	}

	public void setAnoInicio(int anoInicio) {
		this.anoInicio = anoInicio;
	}

	public int getAnoFim() {
		return anoFim;
	}

	public void setAnoFim(int anoFim) {
		this.anoFim = anoFim;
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
