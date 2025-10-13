package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.io.Serializable;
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
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar a consulta geral de discentes.
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class ConsultaGeralDiscenteMBean extends SucupiraMBean<Discente> implements Serializable {
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.discente";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralDiscente/listaConsultaGeralDiscente";
	
	public final static String VIEW = "/coleta_online/consultaGeralDiscente/viewDiscente";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Representa uma lista programas e de categorias de Discentes */
	private List<SelectItem> programas, categorias;
	
	/** HashMap com os resultados das consultas referentes ao Discente */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>> resultadoConsulta;
	
	/** Representa um mapa as Instituições de Ensino e os programas de pós-graduação */
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPrograma, checkNivel, checkSituacao, checkPeriodo, checkDiscente, checkCpf;
	
	/** Representa as informações referentes a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa as informação referentes ao programa de pós-graduação */
	private Programa programa;
	
	/** Representa o nível de ensino e a situação atual do Discente */
	private long nivel, situacao;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Representa o nome do Discente */
	private String nomeDiscente;
	
	/** Representa o cpf do Discente */
	private String cpfDiscente;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
			
	@Inject
	ConsultaGeralDiscenteDao dao;

	/**
	 * Inicializa os objetos
	 * 
	 * @throws Exception
	 */
	private void reset() throws Exception {
		checkInstituicao= false;
		checkPrograma= false;
		checkNivel= false;
		checkSituacao = false;
		checkPeriodo= false;
		checkDiscente= false;
		checkCpf = false;
		
		nomeDiscente = "";
		cpfDiscente = "";
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		
		programas = new ArrayList<SelectItem>();
		categorias = new ArrayList<SelectItem>();
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>>();
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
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
		
		categorias = toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por realizar as consultas em relação ao Discente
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
		
		long idInstConsulta = 0;
		long idProgConsulta = 0;
		long idNivelConsulta = 0;
		long idSituacaoConsulta = 0;
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;
		
		if(checkInstituicao)
			idInstConsulta = instituicaoEnsino.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkNivel)
			idNivelConsulta = nivel;
		
		if(checkSituacao)
			idSituacaoConsulta = situacao;
		
		if(checkPeriodo) {
			dataInicialConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		String nmDiscente = "";
		if(checkDiscente){
			nmDiscente = nomeDiscente;
		}
		
		String cpf = "";
		if(checkCpf){
			cpf = cpfDiscente;
		}
		
		resultadoConsulta = dao.findDiscentesConsultaGeral(idInstConsulta, idProgConsulta, idNivelConsulta, idSituacaoConsulta, dataInicialConsulta, dataFimConsulta, getLimitacaoConsulta(), nmDiscente, cpf);
		
		if(resultadoConsulta.isEmpty()) {
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			addMensagens(lista);
			return null;
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}
		
		mapIdNomeIes = getDao(ConsultaGeralDiscenteDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralDiscenteDao.class).preencherNomesPrograma(idsPrograma);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
	}
	
	/**
	 * Realiza a validação dos campos de dados do Discente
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
		
		if(checkDiscente)
			ValidatorUtil.validateRequiredFiltroBusca(getNomeDiscente(), "Discente", lista);
		
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(nivel, "Nível", lista);
		
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
		
		if(checkCpf)
			ValidatorUtil.validateRequiredFiltroBusca(cpfDiscente, "CPF", lista);
				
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
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome do Programa", "Código do Programa" , "Nome da IES", "Sigla IES", "Discente", "Nível de Ensino", "Situação Atual"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<Discente>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<Discente>> mapaDiscente : resultConsulta.getValue().entrySet()){
				for (Discente dicent : mapaDiscente.getValue()){
					linhas.add(new String[]{
							dicent.getPrograma().getNome(),
							dicent.getPrograma().getCodigoSNPG(),
							dicent.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNmPessoa(),
							dicent.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getSgInstituicaoEnsino(),
							dicent.getNome(),
							dicent.getGrauAcademico().getDenominacao(),
							dicent.getSituacao().getDenominacao()
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	/**
	 * Responsável por recuperar todas as situações do Discente
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllSituacaoDiscente() throws Exception{
		return toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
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

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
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

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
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

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>> resultadoConsulta) {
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

	public boolean isCheckDiscente() {
		return checkDiscente;
	}

	public void setCheckDiscente(boolean checkDiscente) {
		this.checkDiscente = checkDiscente;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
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

	public boolean isCheckCpf() {
		return checkCpf;
	}

	public void setCheckCpf(boolean checkCpf) {
		this.checkCpf = checkCpf;
	}

	public String getCpfDiscente() {
		return cpfDiscente;
	}

	public void setCpfDiscente(String cpfDiscente) {
		this.cpfDiscente = cpfDiscente;
	}
	
}
