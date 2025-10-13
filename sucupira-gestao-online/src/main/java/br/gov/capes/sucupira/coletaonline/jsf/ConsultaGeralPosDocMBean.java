package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralPosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralTurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class ConsultaGeralPosDocMBean extends SucupiraMBean<PosDoc>{
	
	private final static String TRANSACAO = "coletaOnline_posDoc_gerenciar";
	
	private final static String RELATORIOXLS = "xls";
	
	/** Representa uma lista de programas */
	private List<SelectItem> programas;

	private boolean checkPeriodo;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkNome;
	
	// Variáveis usadas nos filtros da consulta
	private Date dataInicial, dataFinal;
    private String nome;
    private Programa programa;
    private InstituicaoEnsino ies;
    
    // Lista de Pós-Docs encontrados na consulta
    private List<PosDoc> listaPosDoc;
    
    /** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
	/** HashMap com o resultado das consultas referentes aos Pós-Doc */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> resultadoConsulta;
	
	@Inject
    private ConsultaGeralPosDocDao dao;
    
    @PostConstruct
    private void init() {
    	
    	checkIes = false;
    	checkPeriodo = false;
    	checkPrograma = false;
    	checkNome = false;
    	
    	dataInicial = null;
    	dataFinal = null;
    	nome = "";
    	programa = new Programa();
    	ies = new InstituicaoEnsino();
    	
    	exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
    	
    	listaPosDoc = new ArrayList<PosDoc>();
    	
    	setLimitacaoConsulta(new ControladorLimiteConsulta());
    }
    
    public void consultar() throws IOException, SQLException {
    	
    	checkTransacao(TRANSACAO);
    	
    	ListaMensagens lista = new ListaMensagens();
		
		if(!valitate())
			return;
		
		Long idInstConsulta = 0l;
		Long idProgConsulta = 0l;
		String nomeConsulta = "";
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
    	
		if(checkIes)
			idInstConsulta = ies.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkPeriodo) {
			dataInicialConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		if(checkNome){
			nomeConsulta = nome;
		}
		
		resultadoConsulta = dao.findPosDocConsultaGeral(idInstConsulta, idProgConsulta, dataInicialConsulta, dataFimConsulta, nomeConsulta, getLimitacaoConsulta());
    	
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
			gerarXLS();
    	
    }
    
    private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", lista);
		
		if(checkPeriodo){
			if (ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista)) {
				if (dataInicial != null)
					ValidatorUtil.validateCampoDate(dataInicial, "Início do Período", lista);
				if (dataFinal != null)
					ValidatorUtil.validateCampoDate(dataFinal, "Final do Período", lista);
			}
				
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}
    
    private void gerarXLS() throws IOException {
    	

    	List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Sigla IES", "Nome Programa", "Código Programa", "Nome"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<PosDoc>> mapaPosDoc : resultConsulta.getValue().entrySet()){
				for (PosDoc posDoc : mapaPosDoc.getValue()){
					linhas.add(new String[]{
							
							posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getNmPessoa(),
							posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino(),
							posDoc.getProgramaInstituicaoEnsino().getPrograma().getNome(),
							posDoc.getProgramaInstituicaoEnsino().getPrograma().getCodigo(),
							posDoc.getPessoa().getNmPessoa()
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
    	
    	return;
    }
    
    public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkIes = true;
		
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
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

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public List<PosDoc> getListaPosDoc() {
		return listaPosDoc;
	}

	public void setListaPosDoc(List<PosDoc> listaPosDoc) {
		this.listaPosDoc = listaPosDoc;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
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

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<PosDoc>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}
    
	
    
	
}
