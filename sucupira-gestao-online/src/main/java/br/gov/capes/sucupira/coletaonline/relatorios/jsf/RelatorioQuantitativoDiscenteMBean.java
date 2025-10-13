package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RelatorioQuantitativoDiscente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
/**
 * MBean responsável por cuidar do relatório de Quantitativos do Discente na área pública
 * 
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class RelatorioQuantitativoDiscenteMBean extends SucupiraMBean{
	
	/** Página com os filtros e o relatório */
	public final static String FORM = "/coleta_online/relatorios/relatorioQuantitativoDiscente/formRelatorioQuantitativoDiscente";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioQuantitativoDiscente/relatorioQuantitativoDiscente";
	
	/** Transação para o caso de uso */
	public final static String TRANSACAO =  "coletaOnLine_relatorio_quantitativoDiscente";
	
	/** Representa a Intituição de Ensino */
	private InstituicaoEnsino ies;
	
	/** Representa o progrmaa de pós-graduação */
	private Programa programa;
	
	/** Representa o nível de ensino */
	private GrauAcademico grauAcademico;
	
	/** Representa a situação de ensino */
	private DiscenteSituacao situacao;
	
	/** Representa o ano atual */
	private int ano;
	
	
	/** Variáveis passadas para o DAO fazer a consulta */
	private long idProgramaConsulta, idIesConsulta, idGrauAcademicoConsulta, idSituacaoConsulta;
	
	/** Filtros de auxílio na consulta */
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkNivelEnsino;
	private boolean checkDiscenteSituacao;
	
	/** Lista de programas associado a IES selecionada para a realização das consultas */
	protected List<SelectItem> programas;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	private Map<InstituicaoEnsino,TreeMap<Programa,TreeMap<GrauAcademico,TreeMap<DiscenteSituacao,Long>>>> mapa;

	/** Representa um mapa de Insituições de Ensino */
	private Map<InstituicaoEnsino,Long> totalPorIes;
	
	/** Representa um lista de relatórios no formato xls */
	private List<RelatorioQuantitativoDiscente> relatorioXls;
	
	private Long total;
	
	private boolean checkSituacaoPrograma;
	
	private long idSituacaoPrograma, idSitProg;

	
	/**
	 * Método responsável por redirecionar para página da consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarConsulta() throws Exception {	
		checkTransacao(TRANSACAO);
		reset();
		
		return redirect( FORM );
	}

	/**
	 * Inicializa os objetos
	 */
	public void reset() {
		ies = new InstituicaoEnsino();
		programa = new Programa();
	    situacao = new DiscenteSituacao();
	    grauAcademico = new GrauAcademico();
		ano = CalendarUtil.getAnoAtual();
		programas = new ArrayList<SelectItem>();
		
		checkIes = false;
		checkPrograma = false;
		checkNivelEnsino = false;
		checkDiscenteSituacao = false;
		
		tipoExibicaoRelatorio= "html";
	
	}


	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(AjaxBehaviorEvent e) {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano de Referência", lista);
		
		if(checkIes) 
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);

		if(checkPrograma) 
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);

		if(checkNivelEnsino) 
			ValidatorUtil.validateRequiredFiltroBusca(grauAcademico, "Nível do Discente", lista);

		if(checkDiscenteSituacao) 
			ValidatorUtil.validateRequiredFiltroBusca(situacao.getId(), "Situação do Discente", lista);
		
		if(checkSituacaoPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacaoPrograma, "Situação do Programa" , lista);
		
		/*if(!checkIes && !checkPrograma)
			lista.addErro("Favor informar uma Instituição de Ensino ou um Programa para a consulta.");*/
		
		if(e != null)
			addMensagensAjax(lista, e.getComponent().getClientId());
		else
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o relatório em HTML
	 * @param e
	 * @throws DAOException
	 */
	public void gerarRelatorio(AjaxBehaviorEvent e) throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(validate(e)){
			consultar();
			
			if(ValidatorUtil.isEmpty(mapa))
				addMensagemErroAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS, e.getComponent().getClientId());
		}
	}
	
	/**
	 * Responsável por gerar o relatório em XLS
	 * @return
	 * @throws DAOException 
	 * @throws IOException
	 * @throws ParseException
	 */
	public String gerarRelatorioXls() throws DAOException, IOException  {
		checkTransacao(TRANSACAO);
		
		if(validate(null)){
			consultar();
			
			if(ValidatorUtil.isEmpty(mapa))
				addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			else
				gerarXLS();
		}
		
		return null;
	}


	/**
	 * Método responsável pela consulta que irá ser usado no relatótio
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception
	 */
	public void consultar() throws DAOException {
		
		initProcessarConsulta();
		
		ProgramaDao dao = getDao(ProgramaDao.class);
		
		idIesConsulta = 0;
		idProgramaConsulta = 0;
		idGrauAcademicoConsulta = 0;
		idSituacaoConsulta = 0;
		idSitProg = 0;
		
		if(checkIes)	
			idIesConsulta = ies.getId();
		
		if(checkPrograma){
			idProgramaConsulta = programa.getId();
			setPrograma(dao.findNomePrograma(programa.getId()));
		}
			
		if(checkNivelEnsino){
			idGrauAcademicoConsulta = grauAcademico.getId();
			setGrauAcademico(getDao(GrauAcademicoDao.class).findByPrimaryKey(grauAcademico));
		}
			
		if(checkDiscenteSituacao){
			situacao = dao.findByPrimaryKey(DiscenteSituacao.class,situacao.getId());
			idSituacaoConsulta = situacao.getId();
		}
		
		if(checkSituacaoPrograma) {
			idSitProg  =   getIdSituacaoPrograma() ;
		}
		
		
		List<Object[]> resultado = getDao(DiscenteDao.class).getTotaisDiscentes(idProgramaConsulta, idIesConsulta, idGrauAcademicoConsulta, idSituacaoConsulta, ano, idSitProg);
		if(!ValidatorUtil.isEmpty(resultado)){
			processarConsulta(resultado);
		}
	}	

	/**
	 * Método responsável por iniciar o processamento da consulta
	 */
	private void initProcessarConsulta(){
		
		mapa = new TreeMap<InstituicaoEnsino,TreeMap<Programa,TreeMap<GrauAcademico,TreeMap<DiscenteSituacao,Long>>>>();
		relatorioXls = new LinkedList<>();
		totalPorIes = new HashMap<InstituicaoEnsino,Long>();
		total = new Long(0);
	}
	
	private TreeMap<DiscenteSituacao,Long> criarMapaSituacaoDiscenteTotal(List<DiscenteSituacao> allDiscenteSituacao){
		
		TreeMap<DiscenteSituacao,Long> quantidadePorSituacao = new TreeMap<>();
		
		for(DiscenteSituacao ds : allDiscenteSituacao){
			quantidadePorSituacao.put(ds,new Long(0));
		}
		
		return quantidadePorSituacao;
	}
	
	/**
	 * Método responsável por fazer o processamento da consulta
	 * 
	 * @param resultado
	 * @param allDiscenteSituacao
	 * @throws DAOException
	 */
	private void processarConsulta(List<Object[]> resultado) throws DAOException {
		
		initProcessarConsulta();
		
		@SuppressWarnings("unchecked")
		List<DiscenteSituacao> allDiscenteSituacao = getAll(DiscenteSituacao.class);
		
		for(Object[] obj : resultado){
			
			int i = 0;
			
			BigDecimal idIES = (BigDecimal) obj[i++];
			String siglaIES  = (String) obj[i++];
			String nomeIES  = (String) obj[i++];
			
			InstituicaoEnsino instituicaoEnsino = new InstituicaoEnsino(idIES.longValue());
			instituicaoEnsino.setSgInstituicaoEnsino(siglaIES);
			instituicaoEnsino.setNmPessoa(nomeIES);
			
			BigDecimal idPrograma = (BigDecimal) obj[i++];
			String nomePrograma = (String) obj[i++];
			String codigoPrograma = (String) obj[i++];
			
			Programa programa = new Programa(idPrograma.longValue());
			programa.setNome(nomePrograma);
			programa.setCodigo(codigoPrograma);
			
			BigDecimal idArea = (BigDecimal) obj[i++];
			String nomeArea  = (String) obj[i++];
			String codigo = (String) obj[i++];
			
			AreaConhecimento areaConhecimento = new AreaConhecimento();
			areaConhecimento.setId(idArea.longValue());
			areaConhecimento.setNome(nomeArea);
			areaConhecimento.setCodigo(codigo);
			
			BigDecimal idGrauAcacemicoResultado = (BigDecimal) obj[i++];
			
			GrauAcademico grauAcademico = new GrauAcademico();
			grauAcademico.setId(idGrauAcacemicoResultado.longValue());
			grauAcademico.setNome((String)obj[i++]);
			
			DiscenteSituacao discenteSituacao = new DiscenteSituacao();
			
			BigDecimal idDiscenteSituacao = (BigDecimal) obj[i++];
			String situacao  = (String) obj[i++];
			
			discenteSituacao.setId(idDiscenteSituacao.longValue());
			discenteSituacao.setDenominacao(situacao);
			
			BigDecimal total = (BigDecimal) obj[i++];
			
			String situacaoPPG  = (String) obj[i++];
			
			programa.setSituacaoPPG(situacaoPPG);
			
			Map<DiscenteSituacao, Long> criarMapaSituacaoDiscenteTotal = criarMapaSituacaoDiscenteTotal(allDiscenteSituacao);
			RelatorioQuantitativoDiscente relatorioQuantitativoDiscente = new RelatorioQuantitativoDiscente(ano, instituicaoEnsino, programa, areaConhecimento, grauAcademico, criarMapaSituacaoDiscenteTotal);
			
			relatorioQuantitativoDiscente.atualizaQuantidade(discenteSituacao, new Long(total.longValue()));
			
			
			if(!relatorioXls.contains(relatorioQuantitativoDiscente))
				relatorioXls.add(relatorioQuantitativoDiscente);
			else {
				int indexOf = relatorioXls.indexOf(relatorioQuantitativoDiscente);
				relatorioXls.get(indexOf).atualizaQuantidade(discenteSituacao, new Long(total.longValue()));
			}
			
			preenchermapa(instituicaoEnsino,programa,grauAcademico,discenteSituacao,total,allDiscenteSituacao);
		}
	}


	/**
	 * Método responsável por preencher um mapa com as Instituições de Ensino atuais
	 * 
	 * @param instituicaoEnsino
	 * @param programa
	 * @param grauAcademico
	 * @param discenteSituacao
	 * @param total
	 * @param allDiscenteSituacao
	 */
	private void preenchermapa(InstituicaoEnsino instituicaoEnsino,Programa programa,
			GrauAcademico grauAcademico,	DiscenteSituacao discenteSituacao, BigDecimal total , List<DiscenteSituacao> allDiscenteSituacao ) {

			TreeMap<DiscenteSituacao, Long> mapaSituacaoDiscenteTotal = criarMapaSituacaoDiscenteTotal(allDiscenteSituacao);
			
			if(!mapa.containsKey(instituicaoEnsino)){
				mapa.put(instituicaoEnsino,new TreeMap<Programa, TreeMap<GrauAcademico, TreeMap<DiscenteSituacao, Long>>>());
				mapa.get(instituicaoEnsino).put(programa,new TreeMap<GrauAcademico, TreeMap<DiscenteSituacao, Long>>());
				mapa.get(instituicaoEnsino).get(programa).put(grauAcademico, mapaSituacaoDiscenteTotal);
				mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).put(discenteSituacao, total.longValue());
				
				totalPorIes.put(instituicaoEnsino,total.longValue());
				
				this.total += total.longValue();
				
				return;
			}
			if(!mapa.get(instituicaoEnsino).containsKey(programa)){
				mapa.get(instituicaoEnsino).put(programa,new TreeMap<GrauAcademico, TreeMap<DiscenteSituacao,Long>>());
				mapa.get(instituicaoEnsino).get(programa).put(grauAcademico,mapaSituacaoDiscenteTotal);
				mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).put(discenteSituacao, total.longValue());
				
				Long totalAtualIES = totalPorIes.get(instituicaoEnsino);
				totalPorIes.put(instituicaoEnsino,totalAtualIES + total.longValue());
				
				this.total += total.longValue();
				
				return;
			}
			
			if(!mapa.get(instituicaoEnsino).get(programa).containsKey(grauAcademico)){
				mapa.get(instituicaoEnsino).get(programa).put(grauAcademico,mapaSituacaoDiscenteTotal);
				mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).put(discenteSituacao, total.longValue());
				
				Long totalAtualIES = totalPorIes.get(instituicaoEnsino);
				totalPorIes.put(instituicaoEnsino,totalAtualIES + total.longValue());
				
				this.total += total.longValue();
				
				return;
			}
			
			if(!mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).containsKey(discenteSituacao)){
				mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).put(discenteSituacao, total.longValue());
				
				Long totalAtualIES = totalPorIes.get(instituicaoEnsino);
				totalPorIes.put(instituicaoEnsino,totalAtualIES + total.longValue());
				
				this.total += total.longValue();
				
				return;
			}
			
			Long totalAtual = mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).get(discenteSituacao);
			mapa.get(instituicaoEnsino).get(programa).get(grauAcademico).put(discenteSituacao, totalAtual + total.longValue());
			
			Long totalAtualIES = totalPorIes.get(instituicaoEnsino);
			totalPorIes.put(instituicaoEnsino,totalAtualIES + total.longValue());
			
			this.total += total.longValue();
	}


	/**
	 * Gera o relatório em xls
	 * 
	 * @param resultado
	 * @param allDiscenteSituacao
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws Exception
	 */
	private String gerarXLS() throws DAOException, IOException {
		
		@SuppressWarnings("unchecked")
		List<DiscenteSituacao> allDiscenteSituacao = getAll(DiscenteSituacao.class);
		
		// monta cabeçalho
		List<String[]> linhas = new ArrayList<String[]>();
		
		List<String> cabecalho = new ArrayList<String>();
		cabecalho.add("Ano ");
		cabecalho.add("Instituicao de Ensino ");
		cabecalho.add("Sigla da IES ");
		cabecalho.add("Código do Programa ");
		cabecalho.add("Nome do Programa ");
		cabecalho.add("Situação do Programa ");
		cabecalho.add("Área de Avaliação ");
		cabecalho.add("Nível do Discente ");
		for(DiscenteSituacao ds : allDiscenteSituacao){
			cabecalho.add(ds.getDenominacao());
		}
		
		linhas.add(cabecalho.toArray(new String[cabecalho.size()]));
		
		Collections.sort(relatorioXls);
		
		for(RelatorioQuantitativoDiscente r : relatorioXls){
			
			List<String> linha = new ArrayList<String>();
			
			linha.add(String.valueOf(ano));
			linha.add(r.getIes().getNmPessoa());
			linha.add(r.getIes().getSgInstituicaoEnsino());
			linha.add(r.getPrograma().getCodigo());
			linha.add(r.getPrograma().getNome());
			linha.add(r.getPrograma().getSituacaoPPG());
			linha.add(r.getArea().getCodigoNome());
			linha.add(r.getGrauAcademico().getDenominacao());
			
			Map<DiscenteSituacao, Long> quantidadePorSituacao = r.getQuantidadePorSituacao();
			for(DiscenteSituacao ds :quantidadePorSituacao.keySet()){
				linha.add(quantidadePorSituacao.get(ds).toString());
			}
			linhas.add(linha.toArray(new String[linha.size()]));
		}
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	public String visualizar() throws Exception {
		checkTransacao(TRANSACAO);
		return null;
	}
	
	/**
	 * Redireciona para a página do relatorio
	 * @return
	 */
	public String irPaginaRelatorio(){
		return redirect(RELATORIO);
	}
	
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		executarConsultaProgramas();
	}
	
	protected void executarConsultaProgramas() throws Exception{
		checkIes = true;
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public boolean isTipoExibicaoHtml(){
		return tipoExibicaoRelatorio.equals("html");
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

	public boolean isCheckNivelEnsino() {
		return checkNivelEnsino;
	}

	public void setCheckNivelEnsino(boolean checkNivelEnsino) {
		this.checkNivelEnsino = checkNivelEnsino;
	}

	public boolean isCheckDiscenteSituacao() {
		return checkDiscenteSituacao;
	}

	public void setCheckDiscenteSituacao(boolean checkDiscenteSituacao) {
		this.checkDiscenteSituacao = checkDiscenteSituacao;
	}
	
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public DiscenteSituacao getSituacao() {
		return situacao;
	}

	public void setSituacao(DiscenteSituacao situacao) {
		this.situacao = situacao;
	}

	public int getAno() {
		return ano;
	}


	public void setAno(int ano) {
		this.ano = ano;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public Map<InstituicaoEnsino, TreeMap<Programa, TreeMap<GrauAcademico, TreeMap<DiscenteSituacao, Long>>>> getMapa() {
		return mapa;
	}

	public void setMapa(Map<InstituicaoEnsino, TreeMap<Programa, TreeMap<GrauAcademico, TreeMap<DiscenteSituacao, Long>>>> mapa) {
		this.mapa = mapa;
	}

	public Map<InstituicaoEnsino, Long> getTotalPorIes() {
		return totalPorIes;
	}

	public void setTotalPorIes(Map<InstituicaoEnsino, Long> totalPorIes) {
		this.totalPorIes = totalPorIes;
	}

	public Long getTotal() {
		return total;
	}

	public void setTotal(Long total) {
		this.total = total;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}


	public boolean isCheckSituacaoPrograma() {
		return checkSituacaoPrograma;
	}

	public void setCheckSituacaoPrograma(boolean checkSituacaoPrograma) {
		this.checkSituacaoPrograma = checkSituacaoPrograma;
	}

	public long getIdSituacaoPrograma() {
		return idSituacaoPrograma;
	}

	public void setIdSituacaoPrograma(long idSituacaoPrograma) {
		this.idSituacaoPrograma = idSituacaoPrograma;
	}
}
