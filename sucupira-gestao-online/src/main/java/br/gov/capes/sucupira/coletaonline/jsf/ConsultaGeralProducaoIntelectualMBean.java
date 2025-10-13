package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar a consulta geral de Produções Intelectuais
 * 
 * @author Jusabe Samuel
 */
@Named
@ViewScoped
public class ConsultaGeralProducaoIntelectualMBean extends ProgramaIesMBean<Producao>{	
	
	public final static String LISTAGEM_CONSULTA_GERAL = "/coleta_online/producaoIntelectual/listaProducaoConsultaGeral";		
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.producaoIntelectual";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Responsável pelas consultas no que diz respeito as produções intelectuais */
	@Inject
	private ProducaoDao dao;
	
	/** Variáveis usadas nos filtros da consulta */
	private Producao producao;
	private String nomeAutor;
	private String numeroISSN;
	private int ano;
	private Date dataInicial, dataFinal;
	
	/** Check dos filtros da consulta */
	private boolean checkTitulo, checkPrograma, checkInstituicao, checkAutor;
	private boolean checkTipo, checkSubtipo, checkAno, checkPeriodo , checkISSN;
	
	/** Variáveis de retorno da consulta */
	private LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>> resultadoConsulta;
	private Map<Long, AutorProducao> mapaAutorPrincipal;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializa os objetos da consulta
	 */
	@PostConstruct
	private void init(){
		producao = new Producao();
		producao.setPrograma(new Programa());
		producao.setInstituicaoEnsino(new InstituicaoEnsino());
		nomeAutor = "";
		dataInicial = null;
		dataFinal = null;

		ano = CalendarUtil.getAnoAtual();
		
		checkAno = false;		
		checkAutor = false;		
		checkSubtipo = false;
		checkTipo = false;
		checkTitulo = false;
		checkPrograma = false;
		checkInstituicao = false;
		checkPeriodo = false;
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		programas = new ArrayList<SelectItem>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarConsultaGeralProducoes() throws DAOException{
		checkTransacao(TRANSACAO);		
		return redirect(LISTAGEM_CONSULTA_GERAL);
	}
	
	/**
	 * Responsável por validar os campos passados como filtro da consulta
	 * @return
	 */
	private boolean validateConsultar(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao) {
			ValidatorUtil.validateRequiredIdCampoBusca(producao.getInstituicaoEnsino().getId(), "Instituição de Ensino", lista);
		}
		
		if(checkPrograma) {
			ValidatorUtil.validateRequiredIdCampoBusca(producao.getPrograma().getId(), "Programa", lista);
		}		
		
		if(checkAno){
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano de Publicação", lista);
		}
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getNome(), "Título", lista);
		}
		
		if(checkAutor){
			ValidatorUtil.validateRequiredFiltroBusca(nomeAutor, "Autor", lista);
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getTipo(), "Tipo de Produção", lista);
		}
		
		if(checkSubtipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getSubtipo(), "Subtipo de Produção", lista);
		}

		if(checkPeriodo) {
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		if(checkISSN) {
			ValidatorUtil.validateRequiredFiltroBusca(numeroISSN, "Número ISSN", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta das produções intelectuais
	 * 
	 * @return
	 * @throws IOException 
	 * @throws DAOException 
	 */
	public String consultar() throws IOException{
		checkTransacao(TRANSACAO);
		
		if(!validateConsultar()){
			return null;
		}
		
		resultadoConsulta = dao.consultaGeralProducao(checkTitulo ? producao.getNome() : null, 
													checkPrograma ? producao.getPrograma().getId() : null, 
													checkInstituicao ? producao.getInstituicaoEnsino().getId() : null,
													checkAutor ? nomeAutor : null, 
													null, 
													null, 
													null, 
													checkTipo ? producao.getTipo().getId() : null, 
													checkSubtipo ? producao.getSubtipo().getId() : null,
													checkAno ? ano : null, 
													checkPeriodo ? dataInicial : null, 
													checkPeriodo ? dataFinal : null,
													checkISSN ? numeroISSN : null,
													getLimitacaoConsulta());
		
		if(resultadoConsulta.isEmpty()){
			
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		}else {
			
			mapaAutorPrincipal = getDao(AutorProducaoDao.class).findPrincipalByProducoes(getTodasProducoesMapa(resultadoConsulta));

			if(getTipoExibicaoRelatorio().equals(RELATORIOXLS)){
				gerarXLS();
			}else{
				if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
					addMensagemAviso(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
				}
			}
			
		}
		
		return null;
	}	
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private void gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Sigla da IES", "Nome da IES", "Codigo do Programa", "Nome do Programa ", "Título", "Autor Principal", "Tipo da Produção", "Ano da Publicação"});
		
		for(InstituicaoEnsino ies : resultadoConsulta.keySet()) {
			for(Programa programa : resultadoConsulta.get(ies).keySet()){
				for (Producao prod : resultadoConsulta.get(ies).get(programa)){
					linhas.add(new String[]{
							ies.getSgInstituicaoEnsino(),
							ies.getNmPessoa(),
							programa.getCodigo(),
							programa.getNome(),
							prod.getNome(),
							getNomeAutorPrincipal(prod.getId()),
							prod.getTipo().getNome(),
							CalendarUtil.getAno(prod.getDataProducao()).toString()
					});
				}
			}
		}
		
		SucupiraTempFile relatorio = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(relatorio, "xls", "relatorio_producao_intelectual");
	}
	
	/**
	 * Retorna o nome do autor principal de uma produção intelectual
	 * @param idProducao
	 * @return
	 */
	public String getNomeAutorPrincipal(long idProducao){
		if(mapaAutorPrincipal != null && mapaAutorPrincipal.containsKey(idProducao)){
			return mapaAutorPrincipal.get(idProducao).getNome();
		}
		return "";
	}
	
	/**
	 * Retorna todas as produções no resultado da consulta
	 * @param mapaResultadoConsulta
	 * @return
	 */
	private List<Producao> getTodasProducoesMapa(LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>> mapaResultadoConsulta) {
		List<Producao> lista = new ArrayList<Producao>();
		for(InstituicaoEnsino ies : mapaResultadoConsulta.keySet()) {
			for(Programa programa : mapaResultadoConsulta.get(ies).keySet()){
				lista.addAll(mapaResultadoConsulta.get(ies).get(programa));
			}
		}
		return lista;
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducaoConsulta() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findTiposProducoes(), "id", "nome");
	}
	
	/**
	 * Recupera todos os subtipos de produção intelectual de acordo com o tipo, utilizado na consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducaoConsulta() throws Exception{
		if(ValidatorUtil.isEmpty(producao.getTipo()))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findAllProjetado(), "id", "nome");
		else
			return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(producao.getTipo().getId()), "id", "nome");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkInstituicao = true;
		
		if(producao.getInstituicaoEnsino() != null && producao.getInstituicaoEnsino().getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(producao.getInstituicaoEnsino().getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckAutor() {
		return checkAutor;
	}

	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubtipo() {
		return checkSubtipo;
	}

	public void setCheckSubtipo(boolean checkSubtipo) {
		this.checkSubtipo = checkSubtipo;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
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
	
	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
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

	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public boolean isCheckISSN() {
		return checkISSN;
	}

	public void setCheckISSN(boolean checkISSN) {
		this.checkISSN = checkISSN;
	}

	public void setResultadoConsulta(
			LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<Producao>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public String getNumeroISSN() {
		return numeroISSN;
	}

	public void setNumeroISSN(String numeroISSN) {
		this.numeroISSN = numeroISSN;
	}

	
}
