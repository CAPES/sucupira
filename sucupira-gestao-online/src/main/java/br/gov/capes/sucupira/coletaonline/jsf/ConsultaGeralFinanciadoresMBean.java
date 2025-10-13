package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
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
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar a consulta geral de trabalhos de conclusão
 * 
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class ConsultaGeralFinanciadoresMBean extends ProgramaIesMBean<ProgramaFinanciador> {
	
public final static String TRANSACAO = "coletaOnline.consultaGeral.financiador";
	
	public final static String LISTAGEM = "/coleta_online/manutencaoFinanciadoresPrograma/listaConsultaGeralFinanciadores";
	
	public final static String RELATORIOXLS = "xls";
	
	private static final Integer PESSOA_FISICA = 1;
	private static final Integer PESSOA_JURIDICA = 2;
	
	private boolean checkNome, checkPrograma, checkPeriodo, checkIes, checkTipoAgenciaFinanciadora, checkStatusJuridico;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o nome do Financiador */
	private String nomeFinanciador;
	
	/** Identificador do tipo da agência financiadora */
	private Long idTipoAgenciaFinanciadora;
	
	/** Representa o stautus jurídico do financiador */
	private  Character statusJuridico;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicio, dataFim;	
	
	/** HashMap com o resultado da consulta referente ao Financiador */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> resultadoConsulta;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;	
	
	/** Representa um mapa de Instituições de Ensino e programa de pós-graduação */
	private Map<Long, String> mapIdNomeIes, mapIdNomePrograma;
	
	/** Indica o filto usados na consulta do tipo financiador */
	private boolean filtroTpFinanciador;
	
	private Integer tpPessoa;
	
	/** Indica a seleção de pessoa física */
	private boolean pessoaFisicaSelecionada;
	
	/** Indica a seleção de pessoa jurídica */
	private boolean pessoaJuridicaSelecionada;
	
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {
		
		checkPrograma= false;		
		checkPeriodo= false;
		checkPeriodo = false;
		checkIes = false;
		checkNome = false;
		checkStatusJuridico = false;
		checkTipoAgenciaFinanciadora = false;
		
		nomeFinanciador = "";		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		dataInicio = null;
		dataFim = null;
		
		programas = new ArrayList<SelectItem>();
		
		filtroTpFinanciador = false;
		tpPessoa = 0;
		
		resultadoConsulta = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>>();
		mapIdNomeIes = new HashMap<Long, String>();
		mapIdNomePrograma = new HashMap<Long, String>();
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
		
		
	}
	
	/**
	 * Método responsável pela a inicialização da consulta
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
	 * Método no qual retorna todos os sub tipos de produção
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtipoProducao()
			throws ConfiguracaoAmbienteException, Exception {
		return toSelectItens(getDao(SubtipoProducaoDao.class)
				.findByTipoProducao(TipoProducao.TRABALHO_CONCLUSAO), "id",
				"nome");
	}
	
	/**
	 * Método responsável pela consulta referente aos financiadores
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */	
	public String consultar() throws DAOException, IOException {
		checkTransacao(TRANSACAO);
		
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
		
		if(dataInicio != null && dataInicio.before(inicio)){
			checkData = false;
			dataInicio = null;
			lista.addErro("Data Inicial: Data Inserida é Inválida");
		}
		
		if(dataFim != null && dataFim.before(inicio)){
			checkData = false;
			dataFim = null;
			lista.addErro("Data Final: Data Inserida é Inválida");
		}
		
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if (checkNome) {
			if (ValidatorUtil.isEmpty(nomeFinanciador)) {
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Financiador");
			}
		}
		
		if(checkTipoAgenciaFinanciadora) {
			ValidatorUtil.validateRequiredIdCampoBusca(idTipoAgenciaFinanciadora, "Tipo de Agência Financiadora", lista);
		}
		
		if(checkStatusJuridico) {
			ValidatorUtil.validateRequiredFiltroBusca(statusJuridico, "Status Jurídico", lista);			
		}
		
		if(checkPeriodo && checkData) {
			ValidatorUtil.validateRequiredFiltroBusca(dataInicio, "Data Início do Período", lista);
			ValidatorUtil.validateRequiredFiltroBusca(dataFim, "Data Fim do Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período", lista);			
		}
				
		if(!lista.isEmpty()) {
			addMensagens(lista);
			return null;
		}
		
		long idProgConsulta = 0;		
		Date dataInicialConsulta = null;
		Date dataFimConsulta = null;		
		String nomeFinanciadorConsulta = null;				
		Long idInstituicao = null;
		Long idTipoAgencia = null;
		Character statusJuridico = null;
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkTipoAgenciaFinanciadora) {
			idTipoAgencia = this.idTipoAgenciaFinanciadora;
		}
		
		if(checkStatusJuridico) {
			statusJuridico = this.statusJuridico;
		}
		
		
		if(checkPeriodo) {
			dataInicialConsulta = dataInicio;
			dataFimConsulta = dataFim;
		}
		
		
		if(checkNome){
			nomeFinanciadorConsulta = nomeFinanciador;
		}		
		
		
		if(checkIes){
			idInstituicao = instituicaoEnsino.getId();
		}		
		
		if(!filtroTpFinanciador){
			pessoaFisicaSelecionada = false;
			pessoaJuridicaSelecionada = false;
		}
		else{
			if(tpPessoa != PESSOA_FISICA && tpPessoa!= PESSOA_JURIDICA){
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Tipo de Financiador");
			}
			else{
				if(tpPessoa == PESSOA_FISICA){
					pessoaFisicaSelecionada = true;
					pessoaJuridicaSelecionada = false;
				}
				else{
					pessoaJuridicaSelecionada = true;
					pessoaFisicaSelecionada = false;
				}
			}
		}
		
		resultadoConsulta = getDao(ProgramaFinanciadorDao.class).findGeralFinanciadores2(idProgConsulta, idInstituicao, 
				nomeFinanciadorConsulta, dataInicialConsulta, dataFimConsulta, 
				idTipoAgencia, statusJuridico, getLimitacaoConsulta(),pessoaFisicaSelecionada, pessoaJuridicaSelecionada);
		
		if(resultadoConsulta.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
			lista.addWarning(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		}		

		mapIdNomeIes = getDao(ConsultaGeralDiscenteDao.class).preencherNomesIes(resultadoConsulta.keySet());
		
		List<Long> idsPrograma = new ArrayList<Long>();
		for(Long idIes : resultadoConsulta.keySet()){
			idsPrograma.addAll(resultadoConsulta.get(idIes).keySet());
		}
		
		mapIdNomePrograma = getDao(ConsultaGeralDiscenteDao.class).preencherNomesPrograma(idsPrograma);
		
		addMensagens(lista);
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return gerarXLS();
		
		return LISTAGEM;
		
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkIes = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Retorna os dados do tipo pessoa selecionado no Combo
	 * 
	 * @return
	 */
	public List<SelectItem> getComboTpPessoa(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
	
		itens.add(new SelectItem(0, "--SELECIONE--"));
		itens.add(new SelectItem(PESSOA_FISICA, "Pessoa Física"));
		itens.add(new SelectItem(PESSOA_JURIDICA, "Pessoa Jurídica"));
		
		return itens;
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		String nomePais = "";
		String tipoIndent = "";
		
		linhas.add(new String[]{"Nome da IES", "Sigla da IES", "Nome Programa", "Código do Programa", "Tipo de Documento do Financiador", "Número Documento", "Financiador", "Nacionalidade"});
		
		for(Entry<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> resultConsulta: resultadoConsulta.entrySet()) {
			for(Entry<Long, ArrayList<ProgramaFinanciador>> mapaProgFinan : resultConsulta.getValue().entrySet()){
				for (ProgramaFinanciador prog : mapaProgFinan.getValue()){
					nomePais = "-";
					tipoIndent = "-";
					
					if(prog.getFinanciador().getPapelPessoa().getPessoa().getPais().getNmPais() != null)
						nomePais = prog.getFinanciador().getPapelPessoa().getPessoa().getPais().getNmPais();
					
					tipoIndent = prog.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().
							getTipoIdentificadorRegistrado().getDescricao(prog.getFinanciador().
									getPapelPessoa().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
					
					if(tipoIndent.isEmpty())
						tipoIndent = "-";
					
					linhas.add(new String[]{
							prog.getPrograma().getNomeIes(),
							prog.getPrograma().getIesPrincipal().getSgInstituicaoEnsino(),
							prog.getPrograma().getNome(),
							prog.getPrograma().getCodigoSNPG(),
							tipoIndent,
							prog.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().
							 getNumeroIdentificadorRegistradoFormatado(),
							 prog.getFinanciador().getPapelPessoa().getPessoa().getDescricaoNomeDocumento(),
							nomePais
							
					});
				}
			}
			
		}
		
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	public Collection<SelectItem> getAllStatusJuridicoCombo() {		
		return TipoStatusJuridico.getAllStatusJuridicoCombo();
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
		return dataInicio;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicio = dataInicial;
	}

	public Date getDataFinal() {
		return dataFim;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFim = dataFinal;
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

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<ProgramaFinanciador>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

	public boolean isCheckTipoAgenciaFinanciadora() {
		return checkTipoAgenciaFinanciadora;
	}

	public void setCheckTipoAgenciaFinanciadora(boolean checkTipoAgenciaFinanciadora) {
		this.checkTipoAgenciaFinanciadora = checkTipoAgenciaFinanciadora;
	}

	public Long getIdTipoAgenciaFinanciadora() {
		return idTipoAgenciaFinanciadora;
	}

	public void setIdTipoAgenciaFinanciadora(Long idTipoAgenciaFinanciadora) {
		this.idTipoAgenciaFinanciadora = idTipoAgenciaFinanciadora;
	}

	public Character getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(Character statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public boolean isCheckStatusJuridico() {
		return checkStatusJuridico;
	}

	public void setCheckStatusJuridico(boolean checkStatusJuridico) {
		this.checkStatusJuridico = checkStatusJuridico;
	}

	public boolean isFiltroTpFinanciador() {
		return filtroTpFinanciador;
	}

	public void setFiltroTpFinanciador(boolean filtroTpFinanciador) {
		this.filtroTpFinanciador = filtroTpFinanciador;
	}

	public Integer getTpPessoa() {
		return tpPessoa;
	}

	public void setTpPessoa(Integer tpPessoa) {
		this.tpPessoa = tpPessoa;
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
