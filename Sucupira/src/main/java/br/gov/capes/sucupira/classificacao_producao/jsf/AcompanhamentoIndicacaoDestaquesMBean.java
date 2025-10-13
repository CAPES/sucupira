package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dao.AcompanhamentoIndicacaoDestaquesDao;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.TipoEventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.AcompanhamentoIndicacaoDestaquesDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorAcompanhamentoIndicacaoDestaques;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class AcompanhamentoIndicacaoDestaquesMBean extends SucupiraMBean<AcompanhamentoIndicacaoDestaquesDto> {

	private static final long serialVersionUID = 1L;

	private static final String LISTAGEM = "/classificacao_producao/acompanhar_indicacao_destaques/listagemAcompanhamentoIndicacaoDestaques.xhtml";
	private static final String LISTAGEM_PROGRAMAS = "/classificacao_producao/acompanhar_indicacao_destaques/listagemProgramasDestaques.xhtml";
	private static final String LISTAGEM_RELATORIO_DESTAQUES_PROGRAMAS = "/classificacao_producao/acompanhar_indicacao_destaques/consultarProgramasDestaquePeriodoAvaliacao.xhtml";
	private static final String RELATORIO = "/classificacao_producao/acompanhar_indicacao_destaques/gerarRelatorio.xhtml";
	private static final String TRANSACAO = "sucupira_acompanhamentoIndicacaoDestaques_consultar";

	@Inject
	private TipoEventoIndicacaoDestaqueDao tipoEventoDao;

	@Inject
	private EventoIndicacaoDestaqueDao eventoDao;

	@Inject
	private AcompanhamentoIndicacaoDestaquesDao acompanhamentoDao;

	@Inject
	private PeriodoAvaliacaoDao periodoDao;

	@Inject
	private ProgramaDao programaDao;

	@EJB
	private ProcessadorAcompanhamentoIndicacaoDestaques processador;

	private boolean checkTipoEvento;
	private boolean checkEvento;
	private boolean checkArea;
	private boolean checkInstituicao;
	private boolean checkPrograma;

	private long tipoEventoId;
	private long eventoId;
	private long idAreaAvaliacao;
	private long periodoAvaliacaoId;
	private Programa programa;
	private InstituicaoEnsino ies;
	private List<Long> areasId;

	private List<AcompanhamentoIndicacaoDestaquesDto> resultados;
	private List<AcompanhamentoIndicacaoDestaquesDto> programasDestaques;
	private List<PeriodoAvaliacao> periodos;
	private List<SelectItem> programas;
	private List<SelectItem> eventos;
	private List<EventoIndicacaoDestaque> eventosIndicacaoDestaque;
	private boolean isProgramaIndicacao;

	private long totalProgramasIndicacao;
	private long totalProgramasHabilitadosIndicacao;
	private long totalIndicacaoestaques;

	private String tipoExibicaoRelatorio;
	private Future<SucupiraTempFile> result;
	private SucupiraTempFile arquivo;
	private String msgErro;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	public String entrarListagem() {

		checkTransacao(TRANSACAO);
		reset();

		return redirect(LISTAGEM);
	}

	public String carregarFormularioDeConsulta() {

		checkTransacao(TRANSACAO);
		reset();

		return redirect(LISTAGEM_RELATORIO_DESTAQUES_PROGRAMAS);
	}

	private void reset() {

		eventos = new ArrayList<>();
		programas = new ArrayList<>();
		programa = new Programa();
		ies = new InstituicaoEnsino();
		resultados = new ArrayList<>();
		eventosIndicacaoDestaque = new ArrayList<EventoIndicacaoDestaque>();

		totalIndicacaoestaques = 0;
		totalProgramasHabilitadosIndicacao = 0;
		totalProgramasIndicacao = 0;

		checkTipoEvento = true;
		checkEvento = true;
		checkArea = false;
		checkInstituicao = false;
		checkPrograma = false;

		tipoEventoId = 0;
		eventoId = 0;
		areasId = new ArrayList<>();
		tipoExibicaoRelatorio = "html";
		periodoAvaliacaoId = 0;

		result = null;
		arquivo = null;
		msgErro = null;

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_PROGRAMAS);

		if(isCoordenadorArea())
			checkArea = true;
	}

	public List<SelectItem> getTiposEvento(){
		return toSelectItens(tipoEventoDao.findAllAtivo(), "id", "nome");		
	}

	public List<SelectItem> getAreas() {
		if(getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		else
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}

	public List<SelectItem> atualizarEventos(){
		if (ValidatorUtil.isNotEmpty(tipoEventoId))
			return eventos = toSelectItens(eventoDao.findByTipoEvento(tipoEventoId), "id", "nome");

		return eventos = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public void atualizarProgramasListagem(AjaxBehaviorEvent a) {		

		if(ies != null && ies.getId() > 0) {
			checkInstituicao = true;
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
		}
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public String atualizarValoresTipoRelatorio() {
		return LISTAGEM;
	}

	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programa = new Programa();
	}

	public String gerarRelatorio() throws NegocioException, IOException {

		if(validaConsulta()) {
			if(isCoordenadorArea()) {
				if(!validaAgenda(eventoId)) 
					return null;
			}

			if(tipoExibicaoRelatorio.equals("html")) {
				gerarHtml();

				return LISTAGEM;
			} else 
				return gerarXls();
		} else 
			return null;
	}

	private void gerarHtml() {

		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			resultados = acompanhamentoDao.findQuantitativosByEgresso(eventoId, checkArea ? areasId : new ArrayList<Long>(), checkInstituicao ? ies.getId() : 0, checkPrograma ? programa.getId() : 0);
		else
			resultados = acompanhamentoDao.findQuantitativosByProducao(eventoId, checkArea ? areasId : new ArrayList<Long>(), checkInstituicao ? ies.getId() : 0, checkPrograma ? programa.getId() : 0);

		if(resultados.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else {
			totalProgramasIndicacao = totalProgramasHabilitadosIndicacao = totalIndicacaoestaques = 0;
			for(AcompanhamentoIndicacaoDestaquesDto dto : resultados) {
				totalProgramasIndicacao += dto.getTotalProgramasComIndicacao();
				totalProgramasHabilitadosIndicacao += dto.getTotalProgramasHabilitadosParaIndicacao();
				totalIndicacaoestaques += dto.getTotalIndicados();
			}
		}
	}

	/**
	 * Responsável por realizar a chamada da consulta de listar de produções intelectuais, trabalhos de conclusão e egressos destacados nos eventos.
	 * Redmine https://redmine.capes.gov.br/issues/64621
	 * 12/09/24
	 * 
	 * */
	public String gerarXlsIndicacaoDestaques(boolean todosProgramas) throws NegocioException, IOException {

		List<Long> idProgramasList = new ArrayList<>();

		if (todosProgramas) {
			if (getUsuarioLogado().proReitor()) {
				List<Programa> programaList = new ArrayList<>();
				programaList = programaDao.findByIES(getUsuarioLogado().getIes().getId());
				for (Programa programa : programaList)
					idProgramasList.add(programa.getId());
			} else {
				for (ProgramaInstituicaoEnsinoAdapter programaIes : getUsuarioLogado().getProgramasIes())
					idProgramasList.add(programaIes.getPrograma().getId());
			}
		} else {
			idProgramasList.add(getUsuarioLogado().getPrograma().getId());
		}

		result = processador.gerarRelatorioIndicacaoDestaquesXlsPorPeriodoAvaliacao(idProgramasList, periodoAvaliacaoId);

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de dados a serem geradas.");

		return redirect(RELATORIO);
	}


	private String gerarXls() throws NegocioException, IOException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return redirect(RELATORIO);
		}

		if(isCoordenadorArea())
			for(AreaAvaliacao a : getUsuarioLogado().getCoordenadorArea().getAreas())
				areasId.add(a.getId());
		if(isExisteParametro("idAreaAvaliacao")) {
			idAreaAvaliacao = getParameterLong("idAreaAvaliacao");
			result = processador.gerarRelatorioAcompanhamentoIndicacaoDestaquesXls(eventoId, Arrays.asList(idAreaAvaliacao), 
					checkInstituicao ? ies.getId() : 0, checkPrograma ? programa.getId() : 0, tipoEventoId);
		} else {
			result = processador.gerarRelatorioAcompanhamentoIndicacaoDestaquesXls(eventoId, checkArea ? areasId : new ArrayList<Long>(),
					checkInstituicao ? ies.getId() : 0, checkPrograma ? programa.getId() : 0, tipoEventoId);			
		}

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de dados a serem geradas.");

		return redirect(RELATORIO);
	}

	public void gerarXlsProgramasComDestaques() {

		List<String[]> linhas = addLinhasRelatorioPrograma();
		List<AcompanhamentoIndicacaoDestaquesDto> dto;

		if (tipoEventoId != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
			dto = acompanhamentoDao
					.findProgramasComDestaquesProducaoByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
							checkPrograma ? programa.getId() : 0, null);
		} else 
			dto = acompanhamentoDao
			.findProgramasComDestaquesEgressoByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
					checkPrograma ? programa.getId() : 0, null);

		gerarXlsProgramas(linhas, dto);
	}

	public void gerarXlsProgramasHabilitadosParaIndicarDestaques() {

		List<String[]> linhas = addLinhasRelatorioPrograma();

		List<AcompanhamentoIndicacaoDestaquesDto> dto = acompanhamentoDao
				.findProgramasHabilitadosParaIndicarDestaquesByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
						checkPrograma ? programa.getId() : 0, null);

		gerarXlsProgramas(linhas, dto);
	}

	private List<String[]> addLinhasRelatorioPrograma() {
		List<String[]> linhas = new ArrayList<>();
		linhas.add(new String[]{"INSTITUIÇÃO DE ENSINO SUPERIOR", "CÓDIGO PPG", "PROGRAMA"});
		return linhas;
	}

	private void gerarXlsProgramas(List<String[]> linhas, List<AcompanhamentoIndicacaoDestaquesDto> dto) {

		for(AcompanhamentoIndicacaoDestaquesDto d : dto) {
			linhas.add(new String[] {
					d.getNomeIes() + "(" + d.getSiglaIes() + ")",
					d.getCodigoPPG(),
					d.getNomePPG()
			});
		}

		try {
			realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhas, "PPG"), "xlsx", "PPG");
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro na geração do relatório");
			e.printStackTrace();
		}
	}

	private boolean validaConsulta() {

		ListaMensagens lista = new ListaMensagens();

		if(checkTipoEvento) 
			ValidatorUtil.validateRequiredFiltroBusca(tipoEventoId, "Tipo do evento", lista);

		if(checkEvento) 
			ValidatorUtil.validateRequiredFiltroBusca(eventoId, "Evento de indicação de destaques", lista);

		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areasId, "Área de avaliação", lista);

		if(checkInstituicao) 
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);

		if(checkPrograma) 
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);

		if(tipoExibicaoRelatorio.isEmpty())
			ValidatorUtil.validateRequired(tipoExibicaoRelatorio, "Exportar relatório para", lista);

		addMensagens(lista);

		return lista.isEmpty();
	}

	private boolean validaAgenda(long eventoId) {

		List<AreaAvaliacao> areas = getUsuarioLogado().getCoordenadorArea().getAreas();
		ListaMensagens lista = new ListaMensagens();

		if(areas.size() == 1)
			if(!getDao(AgendaAvaliacaoDestaqueDao.class).existeAgenda(eventoId, areas.get(0).getId()))
				lista.addErro("O acompanhamento só pode ser feito após a data de início definida na agenda de avaliação de destaques do evento/área de avaliação.");
			else {
				for(AreaAvaliacao a  : areas) {
					if(!getDao(AgendaAvaliacaoDestaqueDao.class).existeAgendaAtivaByAreaEvento(eventoId, a.getId()))
						lista.addErro("O acompanhamento só pode ser feito após a data de início definida na agenda de avaliação de destaques do evento/área de avaliação ("
								+ a.getNome() + ")");
				}
			}

		addMensagens(lista);

		return lista.isEmpty();
	}

	public String listarProgramas(long idAreaAvaliacao, boolean isProgramaComIndicacao) throws Exception {

		this.isProgramaIndicacao = isProgramaComIndicacao;
		this.idAreaAvaliacao = idAreaAvaliacao;

		carregarDadosListagem();

		return redirect(LISTAGEM_PROGRAMAS);
	}

	public void carregarDadosListagem() throws Exception {

		if(isProgramaIndicacao) {
			if (tipoEventoId != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
				programasDestaques = acompanhamentoDao
						.findProgramasComDestaquesProducaoByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
								checkPrograma ? programa.getId() : 0, getPaginacao());
			} else 
				programasDestaques = acompanhamentoDao
				.findProgramasComDestaquesEgressoByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
						checkPrograma ? programa.getId() : 0, getPaginacao());

		} else
			programasDestaques = acompanhamentoDao
			.findProgramasHabilitadosParaIndicarDestaquesByEventoAreaAvaliacao(idAreaAvaliacao, eventoId, checkInstituicao ? ies.getId() : 0, 
					checkPrograma ? programa.getId() : 0, getPaginacao());

	}

	public boolean isRelatorioPronto() throws Exception {
		if(arquivo != null )
			return true;

		if(result != null && result.isDone()){
			try {
				arquivo =  result.get();
			} catch (InterruptedException | ExecutionException e) {
				if (e.getCause() != null && e.getCause() instanceof NegocioException)
					msgErro = e.getCause().getMessage();
				else
					throw new Exception(e);
				return true;
			}
			result = null;
			return true;
		}else{
			return false;
		}
	}

	public String realizarDownload() throws Exception{

		if (arquivo != null) {
			getCurrentResponse().setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

			OutputStream out = getCurrentResponse().getOutputStream();

			byte[] buf = new byte[8192];

			try(InputStream is = new FileInputStream(arquivo)) {

				int c = 0;

				while ((c = is.read(buf, 0, buf.length)) > 0) {
					out.write(buf, 0, c);
					out.flush();
				}
			}

			getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + "indicacao_destaques" + ".xls\""); 

			getFacesContext().responseComplete();

		} else {
			addMensagemErro(msgErro);
		}

		arquivo = null;
		result = null;

		return null;
	}

	public String gerarExcelUnicoDoPrograma(boolean todosProgramas) throws Exception {
		checkTransacao(TRANSACAO);

		//this.todosProgramas = todosProgramas;

		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		arquivo = null;
		//result = processadorExcelUnico.processarExcelUnicoDoPrograma(relatoriosComExcel, getProgramaIesAtual(), isModuloProReitor(), todosProgramas, ano);

		return null;//redirect(DOWNLOAD_RELATORIO_PROGRAMA);	
	}


	public String getAreaAvaliacao() {
		String area = resultados.get(0).getNomeAreaAvaliacao(); 
		return area.substring(0,1).toUpperCase().concat(area.substring(1).toLowerCase());
	}

	public String getTituloListagemProgramas() {
		if(isProgramaIndicacao)
			return "Programas que indicaram destaques para o evento";
		else return "Programas habilitados a indicar destaques para o evento";
	}

	public String getTipoEvento() {
		if(tipoEventoId == 0)
			return "";

		TipoEventoIndicacaoDestaque tipo = getGenericDao().findByPrimaryKey(TipoEventoIndicacaoDestaque.class, tipoEventoId);
		return tipo.getNome();
	}

	public String getNomeEvento() {
		if(eventoId == 0)
			return "";

		EventoIndicacaoDestaque evento = getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
		return evento.getNome();
	}

	public String getNomeArea() {
		if(idAreaAvaliacao == 0)
			return "";

		AreaAvaliacao area = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao);
		return area.getNome().substring(0,1).toUpperCase().concat(area.getNome().substring(1).toLowerCase());
	}

	public boolean isCoordenadorArea() {
		return getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea();
	}

	public List<SelectItem> getPeriodosAvaliacao(){
		if (ValidatorUtil.isEmpty(periodos)) {
			periodos = periodoDao.findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0);
		}
		return ComboBoxUtil.toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}

	public boolean isCheckTipoEvento() {
		return checkTipoEvento;
	}

	public void setCheckTipoEvento(boolean checkTipoEvento) {
		this.checkTipoEvento = checkTipoEvento;
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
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

	public long getTipoEventoId() {
		return tipoEventoId;
	}

	public void setTipoEventoId(long tipoEventoId) {
		this.tipoEventoId = tipoEventoId;
	}

	public long getEventoId() {
		return eventoId;
	}

	public void setEventoId(long eventoId) {
		this.eventoId = eventoId;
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

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<Long> getAreasId() {
		return areasId;
	}

	public void setAreasId(List<Long> areasId) {
		this.areasId = areasId;
	}

	public List<SelectItem> getEventos() {
		return eventos;
	}

	public void setEventos(List<SelectItem> eventos) {
		this.eventos = eventos;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> getResultados() {
		return resultados;
	}

	public void setResultados(List<AcompanhamentoIndicacaoDestaquesDto> resultados) {
		this.resultados = resultados;
	}

	public Future<SucupiraTempFile> getResult() {
		return result;
	}

	public void setResult(Future<SucupiraTempFile> result) {
		this.result = result;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public String getMsgErro() {
		return msgErro;
	}

	public void setMsgErro(String msgErro) {
		this.msgErro = msgErro;
	}

	public long getTotalProgramasIndicacao() {
		return totalProgramasIndicacao;
	}

	public void setTotalProgramasIndicacao(long totalProgramasIndicacao) {
		this.totalProgramasIndicacao = totalProgramasIndicacao;
	}

	public long getTotalProgramasHabilitadosIndicacao() {
		return totalProgramasHabilitadosIndicacao;
	}

	public void setTotalProgramasHabilitadosIndicacao(long totalProgramasHabilitadosIndicacao) {
		this.totalProgramasHabilitadosIndicacao = totalProgramasHabilitadosIndicacao;
	}

	public long getTotalIndicacaoestaques() {
		return totalIndicacaoestaques;
	}

	public void setTotalIndicacaoestaques(long totalIndicacaoestaques) {
		this.totalIndicacaoestaques = totalIndicacaoestaques;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> getProgramasDestaques() {
		return programasDestaques;
	}

	public void setProgramasDestaques(List<AcompanhamentoIndicacaoDestaquesDto> programasDestaques) {
		this.programasDestaques = programasDestaques;
	}

	public boolean isProgramaIndicacao() {
		return isProgramaIndicacao;
	}

	public void setProgramaIndicacao(boolean isProgramaIndicacao) {
		this.isProgramaIndicacao = isProgramaIndicacao;
	}

	public long getPeriodoAvaliacaoId() {
		return periodoAvaliacaoId;
	}

	public void setPeriodoAvaliacaoId(long periodoAvaliacaoId) {
		this.periodoAvaliacaoId = periodoAvaliacaoId;
	}



}
