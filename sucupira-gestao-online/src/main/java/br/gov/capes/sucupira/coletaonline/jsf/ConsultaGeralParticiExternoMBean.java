package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralParticiExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar a consulta geral do participanete externo
 * 
 * @author Jusabe Samuel
 */
@Named
@ViewScoped
public class ConsultaGeralParticiExternoMBean extends SucupiraMBean<ParticipanteProgramaIes> {
	
	private static final String TRANSACAO = "coletaOnline.consultaGeral.participanteExterno";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralParticiExterno/listaConsultaGeralParticiExterno";
	
	public final static String RELATORIOXLS = "xls";
	
	/** Representa uma Instituição de Ensino*/
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa um programa de pós-graduação */
	private Programa programa;
	
	/** Indica a bolsa de produtividade */
	private String bolsaProdutividade;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Filtros usado na busca */
	private boolean checkInstituicao, checkPeriodo, checkPrograma, checkParticipante, checkBolsaProdutividade;
	
	/** Indica o nome do Participante externo */
	private String nomeParticipante;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** HashMap com o resultado da consulta referente ao participante externo */
	private LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>> resultadoConsulta;
	
	/** Representa uma lista de tipo de participações de participante externo */
	private List<TipoParticipacao> tiposParticipacaoSelecionado;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializador dos objetos
	 */
	@PostConstruct
	private void reset(){
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		
		checkInstituicao= false;
		checkPeriodo= false;
		checkPrograma= false;
		checkBolsaProdutividade = false;

		bolsaProdutividade = "";
		tiposParticipacaoSelecionado = getDao(TipoParticipacaoDao.class).findAllAtivos();
		
		programas = new ArrayList<SelectItem>();
		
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
	public String irParaConsultar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		reset();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método responsável pela consulta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, IOException{
		checkTransacao(TRANSACAO);
		
		if(!valitate()){
			return null;
		}
		
		resultadoConsulta = getDao(ConsultaGeralParticiExternoDao.class).consultaGeral(checkInstituicao ? instituicaoEnsino.getId() : null, 
																						checkPrograma ? programa.getId() : null, 
																						getTiposPartipacoesMarcados(tiposParticipacaoSelecionado), 
																						checkPeriodo ? dataInicial : null,
																						checkPeriodo ? dataFinal : null, 
																						checkParticipante ? nomeParticipante : null, 
																						checkBolsaProdutividade ? bolsaProdutividade : null,
																						getLimitacaoConsulta());
		
		if(resultadoConsulta.isEmpty()) {
			
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		} else{
			
			preencherDadosComplementares();
			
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
	 * Preenche os tipos de participação dos participantes
	 */
	private void preencherDadosComplementares() {
		
		Collection<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();
		Collection<Long> idsPessoa = new ArrayList<Long>();
		for(InstituicaoEnsino ies : resultadoConsulta.keySet()) {
			for(Programa programa : resultadoConsulta.get(ies).keySet()){
				for(ParticipanteProgramaIes participante : resultadoConsulta.get(ies).get(programa)){
					participantes.add(participante);
					idsPessoa.add(participante.getPessoa().getId());
				}
			}
		}
		
		Map<Long, List<TipoParticipacaoParticipanteExterno>> mapaTiposParticipacao = getDao(TipoParticipacaoParticipanteExternoDao.class).findTiposParticipacaoByParticipantes(participantes, null);
		Map<Long, IdentificadorRegistrado> mapaIdentificadores = getDao(IdentificadorRegistradoDao.class)
				.findIdentificadorByPessoaTipoDocumento(idsPessoa, TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES);
		Map<Long, TituloPessoaFisica> mapaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(idsPessoa, null);
		
		for(ParticipanteProgramaIes participante : participantes){
			participante.setTiposParticipacao(mapaTiposParticipacao.get(participante.getId()));
			participante.getPessoa().setIdentificadorRegistrado(mapaIdentificadores.get(participante.getPessoa().getId()));
			participante.getPessoaFisica().setTituloPessoaFisica(mapaTitulo.get(participante.getPessoa().getId()));
		}
		
	}
	
	/**
	 * Retorna os tipos de participação marcados
	 * @param listaTipos
	 * @return
	 */
	private List<TipoParticipacao> getTiposPartipacoesMarcados(List<TipoParticipacao> listaTipos) {
		List<TipoParticipacao> tiposMarcados= new ArrayList<TipoParticipacao>();
		for(TipoParticipacao t: listaTipos) {
			if(t.isMarcado()){
				tiposMarcados.add(t);
			}
		}
		return tiposMarcados;
	}

	/**
	 * Método responsável pela validação dos campo dos dados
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
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA , "Data Final: ");
		}
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkBolsaProdutividade)
			ValidatorUtil.validateRequiredFiltroBusca(bolsaProdutividade, "Bolsa de Produtividade e Pesquisa", lista);
		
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
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private void gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{
					"Sigla da IES", "Nome IES", 
					"Código do Programa", "Nome Programa", 
					"Tipo Documento", "Documento", "Nome Participante Externo",
					"Bolsa de Produtividade e Pesquisa", "Titulação", "IES da Titulação",
					"Tipos de Participação"
		});
		
		for(InstituicaoEnsino ies : resultadoConsulta.keySet()) {
			for(Programa programa : resultadoConsulta.get(ies).keySet()){
				for (ParticipanteProgramaIes participante : resultadoConsulta.get(ies).get(programa)){
					linhas.add(new String[]{
							ies.getSgInstituicaoEnsino(),
							ies.getNmPessoa(),
							programa.getCodigo(),
							programa.getNome(),
							participante.getPessoa().getIdentificadorRegistrado().getDescricaoTipoIdentificador(),
							participante.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
							participante.getPessoa().getNmPessoa(),
							participante.getSicaBolsa().getCategoria(),
							getGrauTitulacao(participante.getPessoaFisica().getTituloPessoaFisica()),
							getIesTitulacao(participante.getPessoaFisica().getTituloPessoaFisica()),
							participante.getDescricaoTipoParticipacao()
					});
				}
			}
		}
		
		SucupiraTempFile relatorio = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(relatorio, "xls", "relatorio_participante_externo");
	}
	
	/**
	 * Retorna o nome da IES da titulação passada
	 * @param tituloPessoaFisica
	 * @return
	 */
	private String getIesTitulacao(TituloPessoaFisica tituloPessoaFisica) {
		if(tituloPessoaFisica != null && tituloPessoaFisica.getInstituicaoEnsino() != null){
			return tituloPessoaFisica.getInstituicaoEnsino().getNmPessoa();
		}
		return "";
	}

	/**
	 * Retorna o grau da titulação passada
	 * @param tituloPessoaFisica
	 * @return
	 */
	private String getGrauTitulacao(TituloPessoaFisica tituloPessoaFisica) {
		if(tituloPessoaFisica != null){
			return tituloPessoaFisica.getGrauAcademico().getDenominacao();
		}
		return "";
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

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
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

	public List<TipoParticipacao> getTiposParticipacaoSelecionado() {
		List<TipoParticipacao> lista = getDao(TipoParticipacaoDao.class).findProjetadoAllAtivos();
		for (TipoParticipacao item : lista) {
			if (item.getId() == TipoParticipacao.POS_DOC)
				lista.remove(item);
		}
		return lista;
	}

	public void setTiposParticipacaoSelecionado(
			List<TipoParticipacao> tiposParticipacaoSelecionado) {
		this.tiposParticipacaoSelecionado = tiposParticipacaoSelecionado;
	}

	public boolean isCheckParticipante() {
		return checkParticipante;
	}

	public void setCheckParticipante(boolean checkParticipante) {
		this.checkParticipante = checkParticipante;
	}

	public String getNomeParticipante() {
		return nomeParticipante;
	}

	public void setNomeParticipante(String nomeParticipante) {
		this.nomeParticipante = nomeParticipante;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	public boolean isCheckBolsaProdutividade() {
		return checkBolsaProdutividade;
	}

	public void setCheckBolsaProdutividade(boolean checkBolsaProdutividade) {
		this.checkBolsaProdutividade = checkBolsaProdutividade;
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

	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

}
