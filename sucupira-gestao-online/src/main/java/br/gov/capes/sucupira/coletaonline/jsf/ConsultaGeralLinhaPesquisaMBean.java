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
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar a consulta geral de discentes.
 * 
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class ConsultaGeralLinhaPesquisaMBean extends SucupiraMBean<LinhaPesquisa> {
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.linhaPesquisa";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralLinhaPesquisa/listaConsultaGeralLinhaPesquisa";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Filtros usados na consulta */
	private boolean checkInstituicao, checkPrograma, checkPeriodo, checkLinhaPesquisa, checkAreaAvaliacao;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Represeta a linha de pesquisa usada na consulta */
	private String linhaPesquisa;
	
	private AreaAvaliacao areaAvaliacao;
	
	/** HashMap com o resultado da consulta referente a linha de pesquisa  */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>> resultadoConsulta;
	
	/** Representa a lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Mapa de Instituições de Enisno e programas de pós-graduação */
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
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
		checkLinhaPesquisa = false;
		checkAreaAvaliacao = false;
		
		programas = new ArrayList<SelectItem>();
		
		linhaPesquisa = "";		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		dataInicial = null;
		dataFinal = null;
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>>();
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		areaAvaliacao = new AreaAvaliacao();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
		
		
	}
	
	/**
	 * Método responsável pela inicialização da consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String iniciarConsulta() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);		
		reset();		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela consulta referente a linha de pesquisa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, IOException {
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
				
		if(!validate())
			return null;
		
		long idProgConsulta = 0;		
		long idInstituicao = 0;
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
		String nmLinhaPesquisa = "";		
		String nmAreaAvaliacao = null;
		
		if(checkPrograma)
			idProgConsulta = programa.getId();	
		
		if(checkInstituicao)
			idInstituicao = instituicaoEnsino.getId();
		
		
		if(checkPeriodo) {
			dataInicialConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		
		if(checkLinhaPesquisa){
			nmLinhaPesquisa = linhaPesquisa;
		}
		
		if(checkAreaAvaliacao)
			nmAreaAvaliacao = areaAvaliacao.getNome().trim(); 
		
		resultadoConsulta = getDao(LinhaPesquisaDao.class).findGeralLinhaPesquisa(nmLinhaPesquisa, null, nmAreaAvaliacao, idProgConsulta,idInstituicao, dataInicialConsulta, dataFimConsulta, getLimitacaoConsulta());
		
		if(resultadoConsulta.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}		

		mapIdNomeIes = getDao(ConsultaGeralDiscenteDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		List<Long> idsIes = new ArrayList<Long>();
		
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
			idsIes.add(idIes);
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralDiscenteDao.class).preencherNomesPrograma(idsPrograma);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS(idsPrograma, idsIes);
		
		return LISTAGEM;
		
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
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
	 * Realiza a validação do campo de daods da Linha de Pesquisa
	 * 
	 * @return
	 */	
	private boolean validate() {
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
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial: ");
		}
		
		if(dataFinal != null && dataFinal.before(inicio)){
			checkData = false;
			dataFinal = null;
			lista.addErro( MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final: ");
		}
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkLinhaPesquisa)
			ValidatorUtil.validateRequiredFiltroBusca(linhaPesquisa, "Linha de Pesquisa", lista);		
		
		
		if(checkPeriodo && checkData){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS(List<Long> idsProgramas, List<Long> idsIes) throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		
		Map<Long, String> mapIdApenasSiglaIes = getDao(ConsultaGeralDiscenteDao.class).preencherApenasSiglasIes(idsIes);;
		Map<Long, String> mapIdApenasNomeIes = getDao(ConsultaGeralDiscenteDao.class).preencherApenasNomesIes(idsIes);
		
		Map<Long, String> mapIdApenasCodigoPrograma = getDao(ConsultaGeralDiscenteDao.class).preencherApenasCodigosPrograma(idsProgramas);
		Map<Long, String> mapIdApenasNomePrograma = getDao(ConsultaGeralDiscenteDao.class).preencherApenasNomesPrograma(idsProgramas);
		
		linhas.add(new String[]{"Sigla da IES", 
								"Nome da IES", 
								"Código do Programa", 
								"Nome do Programa", 
								"Nome Linhas de Pesquisa", 
								"Área de Concetração", 
								"Data de Inicio", 
								"Data de Fim"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<LinhaPesquisa>> mapaLinhaPesq : resultConsulta.getValue().entrySet()){
				for (LinhaPesquisa linhaPesq : mapaLinhaPesq.getValue()){
					linhas.add(new String[]{
							mapIdApenasSiglaIes.get(resultConsulta.getKey()),
							mapIdApenasNomeIes.get(resultConsulta.getKey()),
							mapIdApenasCodigoPrograma.get(mapaLinhaPesq.getKey()),
							mapIdApenasNomePrograma.get(mapaLinhaPesq.getKey()),
							
							linhaPesq.getNome(),
							linhaPesq.getAreaConcentracaoPrograma().getNome(),
							StringUtil.formataData(linhaPesq.getDhInicio(), "dd/MM/yyyy"),
							
							linhaPesq.getDhFim() != null ? StringUtil.formataData(linhaPesq.getDhFim(), "dd/MM/yyyy"):"-"
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	public List<SelectItem> autoCompleteAreaAvaliacao(String nome) {
		List<AreaAvaliacao> areas = getDao(AreaAvaliacaoDao.class).findAutoCompleteAreaAvaliacao(nome);
		List<SelectItem> itens = new ArrayList<>();
		
		for(AreaAvaliacao a : areas) {
			SelectItem item = new SelectItem();
			item.setValue(a.getId());
			item.setLabel(a.getNome());
			itens.add(item);
		}
		return itens;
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


	public boolean isCheckLinhaPesquisa() {
		return checkLinhaPesquisa;
	}


	public void setCheckLinhaPesquisa(boolean checkLinhaPesquisa) {
		this.checkLinhaPesquisa = checkLinhaPesquisa;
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


	public String getLinhaPesquisa() {
		return linhaPesquisa;
	}


	public void setLinhaPesquisa(String linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>> getResultadoConsulta() {
		return resultadoConsulta;
	}


	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>> resultadoConsulta) {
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

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}


}
