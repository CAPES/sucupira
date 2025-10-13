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
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar a consulta geral das Áreas de Concentração
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@SessionScoped
public class ConsultaGeralAreaConcentracaoMBean extends SucupiraMBean<AreaConcentracaoPrograma> {
	public final static String TRANSACAO = "coletaOnline.consultaGeral.areasConcentracao";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralAreaConcentracao/listaConsultaGeralAreaConcentracao";
	public final static String RELATORIOXLS = "xls";
	
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkArea;
	private boolean checkPeriodo;
	private boolean exibirTipoRelatorio;
	
	/** Representa as informações referentes a Instituição de Ensino */
	private InstituicaoEnsino ies;
	
	/** Representa as informações referentes ao programa de pós-graduação */
	private Programa programa;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Indica a área de concentração usada na consulta */
	private String areaConcentracao;
	
	/** Indica o período de início da consulta */
	private Date dataInicial;
	
	/** Indica o período de fim da consulta */
	private Date dataFinal;
	
	/** Representa um mapa com os nomes das Insituições de Ensino */
	private Map<Long, String> mapIdNomeIes;
	
	/** Representa um mapa com a denominação dos programas de pós-graduação */
	private Map<Long, String> mapIdNomePrograma;
	
	/** Representa um mapa com o resultado da consulta de áreas de concentração */
	private Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> resultadoConsulta;
	
	
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializa os dados da área de concentração
	 */
	private void reset(){
		checkIes = false;
		checkPrograma = false;
		checkArea = false;
		checkPeriodo = false;
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		programas = new ArrayList<SelectItem>();
		areaConcentracao = "";
		dataInicial = null;
		dataFinal = null;
		
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		resultadoConsulta = new LinkedHashMap<Long, Map<Long, List<AreaConcentracaoPrograma>>>();
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Redireciona para a página de consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsulta() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		return LISTAGEM;
	}

	/**
	 * Responsável por realizar a consulta das Áreas de Concentração
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, ConfiguracaoAmbienteException, IOException{
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		if(!validate())
			return null;
		
		Long idIes = null;
		if(checkIes)
			idIes = ies.getId();
		
		Long idPrograma = null;
		if(checkPrograma)
			idPrograma = programa.getId();
			
		String nomeAreaConcentracao = "";
		if(checkArea)
			nomeAreaConcentracao = areaConcentracao;
			
		Date dataInicio = null;
		Date dataFim = null;
		if(checkPeriodo){
			dataInicio = this.dataInicial;
			dataFim = this.dataFinal;
		}

		resultadoConsulta = getDao(ConsultaGeralAreaConcentracaoDao.class).findGeralAreaConcentracao(idIes, idPrograma, nomeAreaConcentracao, dataInicio, dataFim, getLimitacaoConsulta());
		
		if(resultadoConsulta.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		mapIdNomeIes = getDao(ConsultaGeralDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		
		for(Long idInstituicaoEnsino : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idInstituicaoEnsino).keySet());
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralDao.class).preencherNomesPrograma(idsPrograma);

		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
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
		
		linhas.add(new String[]{"Nome do Programa", "Código do Programa" , "Sigla da IES", " Nome da IES", "Área de Concentração", "Data de Início", "Data Fim"});
		
		for(Entry<Long, Map<Long, List<AreaConcentracaoPrograma>>> mapaIes: resultadoConsulta.entrySet()) {
			for(Entry<Long, List<AreaConcentracaoPrograma>> mapaProg : mapaIes.getValue().entrySet()){
				for (AreaConcentracaoPrograma areaConcentProg : mapaProg.getValue()){
					 dataExclusao = "-";
					 
					 if(areaConcentProg.getDataExclusao() !=null)  
						 dataExclusao = StringUtil.formataData(areaConcentProg.getDataExclusao());
					 
					 
					linhas.add(new String[]{
							areaConcentProg.getPrograma().getNome(),
							areaConcentProg.getPrograma().getCodigo().toString(),
							areaConcentProg.getInstituicaoEnsino().getNmPessoa(),
							areaConcentProg.getInstituicaoEnsino().getSgInstituicaoEnsino(),
							areaConcentProg.getNome(),
							StringUtil.formataData(areaConcentProg.getDataInclusao()),
							dataExclusao
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	/**
	 * Valida os campos de dados da área de concentração 
	 * 
	 * @return
	 */
	private boolean validate(){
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
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaConcentracao, "Área de Concentração", lista);
			
		if(checkPeriodo && checkData){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		checkIes = true;
		
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public List<SelectItem> getComboProgramas() throws Exception{
		return programas;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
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

	public String getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(String areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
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

	public Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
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
