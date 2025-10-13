package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.dominio.ETipoExportacao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dao.RelatorioDadosEnviadosAgrupadosDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RelatorioDadosEnviadosDto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Managed bean responsável por controlar a interação com o caso de uso de Relatório de Dados Enviados por Instituição de Ensino
 * @author taekob
 *
 */

@Named
@ViewScoped
public class RelatorioDadosEnviadosAgrupadosMBean extends SucupiraMBean {

	private final int AGRUPAMENTO_IES = 1;
	private final int AGRUPAMENTO_AREA = 2; 
	
	private final static String TRANSACAO = "coletaOnline_relatorioFotosPorIES";
	
	private final static String FORM = "/coleta_online/envioColeta/relatorioEnvioIes/formRelatorioEnvioIes";
	
	private final static Logger LOGGER = LoggerFactory.getLogger(RelatorioDadosEnviadosAgrupadosMBean.class);
	
	private InstituicaoEnsino ies;
	
	private AreaAvaliacao areaAvaliacao;
	
	private CalendarioColetaDados calendario;
	
	private TipoSituacao situacaoPrograma;
	
	private Date dataInicialFuncionamento;
	
	private Date dataFinalFuncionamento;
	
	private boolean checkIes;
	
	private boolean checkArea;
	
	private boolean checkSituacao;
	
	private boolean checkPeriodo;
	
	private List<InstituicaoEnsino> listaIes;
	
	private List<AreaAvaliacao> listaArea;
	
	private Map<InstituicaoEnsino, Integer> qntEsperadosIes;
	
	private Map<InstituicaoEnsino, Integer> qntRealizadosIes;
	
	private Map<InstituicaoEnsino, Integer> qntRecebidosIes;
	
	private Map<InstituicaoEnsino, Integer> qntCanceladosIes;
	
	private Map<InstituicaoEnsino, Integer> qntPendentesIes;
	
	private Map<AreaAvaliacao, Integer> qntEsperadosArea;
	
	private Map<AreaAvaliacao, Integer> qntRealizadosArea;
	
	private Map<AreaAvaliacao, Integer> qntRecebidosArea;
	
	private Map<AreaAvaliacao, Integer> qntCanceladosArea;
	
	private Map<AreaAvaliacao, Integer> qntPendentesArea;
	
	private InstituicaoEnsino iesSelecionada;
	
	private AreaAvaliacao areaSelecionada;
	
	private long situacaoProgramaConsulta;
	
	private Date dataInicialFuncionamentoConsulta;
	
	private Date dataFinalFuncionamentoConsulta;
	
	private List<RelatorioDadosEnviadosDto> listaDados;
	
	private Map<Long, Map<Long,Integer>> mapaEnviosClientela;
	
	private List<ClientelaDetalhePeriodo> clientelaCalendario;
	
	private Map<Long,List<ProgramaInstituicaoEnsinoTelefone>> mapaProgramaTelefone;
	
	private ETipoExportacao opcaoExibicaoRelatorio;
	
	private XlsReportBuilder xlsBuilder;
	
	private SucupiraPdfReportIText pdfBuilder;
	
	private SucupiraTempFile arquivoTemp;
	
	private int agrupamento;
	
	@Inject
	private RelatorioDadosEnviadosAgrupadosDao dao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	public RelatorioDadosEnviadosAgrupadosMBean() {
		reset();
	}
	
	private void reset() {
		ies = new InstituicaoEnsino();
		iesSelecionada = new InstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		areaSelecionada = new AreaAvaliacao();
		calendario = new CalendarioColetaDados();
		situacaoPrograma = new TipoSituacao();
		dataInicialFuncionamento = null;
		dataFinalFuncionamento = null;
		situacaoProgramaConsulta = 0;
		dataInicialFuncionamentoConsulta = null;
		dataFinalFuncionamentoConsulta = null;
		listaDados = new ArrayList<RelatorioDadosEnviadosDto>();
		opcaoExibicaoRelatorio = ETipoExportacao.HTML;
		agrupamento = isExisteParametro("agrupador") ? getParameterInt("agrupador") : AGRUPAMENTO_IES;
	}
	
	/**
	 * Ponto de acesso para o caso de uso
	 * @return
	 */
	public String inicia(){
		checkTransacao(TRANSACAO);
		controladorPaginacao.iniciarConversacao();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		return redirect(FORM)+"&agrupador=" + (isExisteParametro("agrupador") ? getParameterInt("agrupador") : AGRUPAMENTO_IES);
	}
	
	/**
	 * Realiza a consulta de dados utilizando os filtros selecionados
	 * @return
	 * @throws DAOException 
	 */
	public void consulta() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if (!valida())
			return;
		
		calendario = getDao(CalendarioColetaDadosDao.class).findById(calendario.getId());
		if(checkArea)
			areaAvaliacao = getDao(AreaAvaliacaoDao.class).findProjetadoById(areaAvaliacao.getId());
		
		long idIes = checkIes ? ies.getId() : 0;
		long idArea = checkArea ? areaAvaliacao.getId() : 0;
		situacaoProgramaConsulta = checkSituacao ? situacaoPrograma.getId() : 0;
		dataInicialFuncionamentoConsulta = checkPeriodo ? dataInicialFuncionamento : null;
		dataFinalFuncionamentoConsulta = checkPeriodo ? dataFinalFuncionamento : null;
		
		resetConsulta();
		
		if (opcaoExibicaoRelatorio.equals(ETipoExportacao.HTML))
			exibirHTML(idIes,idArea);
		else if (opcaoExibicaoRelatorio.equals(ETipoExportacao.XLS))
			exibirXLS(idIes,idArea);
		else if (opcaoExibicaoRelatorio.equals(ETipoExportacao.PDF))
			exibirPDF(idIes,idArea);
		
		return;
		
	}

	private void resetConsulta() {
		iesSelecionada = new InstituicaoEnsino();
		listaIes = new ArrayList<InstituicaoEnsino>();
		qntEsperadosIes = new HashMap<InstituicaoEnsino, Integer>();
		qntRealizadosIes = new HashMap<InstituicaoEnsino, Integer>();
		qntRecebidosIes = new HashMap<InstituicaoEnsino, Integer>();
		qntCanceladosIes = new HashMap<InstituicaoEnsino, Integer>();
		qntPendentesIes = new HashMap<InstituicaoEnsino, Integer>();
		
		areaSelecionada = new AreaAvaliacao();
		listaArea = new ArrayList<AreaAvaliacao>();
		qntEsperadosArea = new HashMap<AreaAvaliacao, Integer>();
		qntRealizadosArea = new HashMap<AreaAvaliacao, Integer>();
		qntRecebidosArea = new HashMap<AreaAvaliacao, Integer>();
		qntCanceladosArea = new HashMap<AreaAvaliacao, Integer>();
		qntPendentesArea = new HashMap<AreaAvaliacao, Integer>();
	}
	
	private long getIesFiltrosSelecao(){
		return ValidatorUtil.isNotEmpty(iesSelecionada) ? iesSelecionada.getId() : (checkIes ? ies.getId() : 0); 
	}
	
	private long getAreaFiltrosSelecao(){
		return ValidatorUtil.isNotEmpty(areaSelecionada) ? areaSelecionada.getId() : (checkArea ? areaAvaliacao.getId() : 0); 
	}
	
	public String getTituloIesPopup(){
		return ValidatorUtil.isNotEmpty(iesSelecionada) ? iesSelecionada.getNmPessoa() : (checkIes ? ies.getNmPessoa() : " - ");
	}

	public String getTituloAreaPopup(){
		return ValidatorUtil.isNotEmpty(areaSelecionada) ? areaSelecionada.getNome() : (checkArea ? areaAvaliacao.getNome() : " - ");
	}
	private void exibirXLS(long idIes, long idArea){
		
		if (agrupamento == AGRUPAMENTO_IES) {
			List<InstituicaoEnsino> lista = dao.findInstituicaoEnsinoVinculadaPrograma(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			if (lista.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return;
			}
			arquivoTemp = new SucupiraTempFile();
			
			xlsBuilder = new XlsReportBuilder();
			ReportXLS report = new ReportXLS(lista);
			report.setParametros(new ParametrosRelatorio(calendario.getId(), new long[]{idIes}, new long[]{}, new long[]{idArea},new long[]{}, 0));
			xlsBuilder.addReport(calendario.getDenominacao(), report);
			try {
				arquivoTemp = xlsBuilder.finish();
			} catch (IOException e) {
				addMensagemErro("Ocorreu um erro ao tentar gerar o relatório XLS. Por favor, tente novamente.");
				LOGGER.error("Geração de relatório em XLS", e);
			}
		} else if (agrupamento == AGRUPAMENTO_AREA){
			AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findProjetadoById(idArea);
			List<AreaAvaliacao> lista = new ArrayList<AreaAvaliacao>();
			if (ValidatorUtil.isNotEmpty(area)){
				lista.add(area);
			} else {
				lista = getDao(AreaAvaliacaoDao.class).findAllAtivos();
			}
			arquivoTemp = new SucupiraTempFile();
			
			xlsBuilder = new XlsReportBuilder();
			ReportAreaAvaliacaoXLS report = new ReportAreaAvaliacaoXLS(lista);
			report.setParametros(new ParametrosRelatorio(calendario.getId(), new long[]{idIes}, new long[]{}, new long[]{idArea}, new long[]{}, 0));
			xlsBuilder.addReport(calendario.getDenominacao(), report);
			try {
				arquivoTemp = xlsBuilder.finish();
			} catch (IOException e) {
				addMensagemErro("Ocorreu um erro ao tentar gerar o relatório XLS. Por favor, tente novamente.");
				LOGGER.error("Geração de relatório em XLS", e);
			}
		}
		
	}
	
	private void exibirPDF(long idIes, long idArea){
		
		if (agrupamento == AGRUPAMENTO_IES){
			List<InstituicaoEnsino> lista = dao.findInstituicaoEnsinoVinculadaPrograma(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			if (lista.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return;
			}
			
			try {
				arquivoTemp = new SucupiraTempFile();
				
				pdfBuilder = new SucupiraPdfReportIText("Relatório de Dados Enviados por Instituição de Ensino");
				ReportPDF report = new ReportPDF(lista);
				report.setParametros(new ParametrosRelatorio(calendario.getId(), new long[]{idIes}, new long[]{}, new long[]{idArea}, new long[]{}, 0));
				pdfBuilder.addSubRelatorio(calendario.getDenominacao(), report);
				arquivoTemp = pdfBuilder.finish();
				
			} catch (DocumentException | IOException e) {
				addMensagemErro("Ocorreu um erro ao tentar gerar o relatório PDF. Por favor, tente novamente.");
				LOGGER.error("Geração de relatório em PDF", e);
			} catch (DAOException e) {
				LOGGER.error("Montagem do relatório em PDF", e);
			}
		} else if (agrupamento == AGRUPAMENTO_AREA) {
			
			AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findProjetadoById(idArea);
			List<AreaAvaliacao> lista = new ArrayList<AreaAvaliacao>();
			if (ValidatorUtil.isNotEmpty(area)){
				lista.add(area);
			} else {
				lista = getDao(AreaAvaliacaoDao.class).findAllAtivos();
			}
			
			try {
				arquivoTemp = new SucupiraTempFile();
				
				pdfBuilder = new SucupiraPdfReportIText("Relatório de Dados Enviados por Instituição de Ensino");
				ReportAreaAvaliacaoPDF report = new ReportAreaAvaliacaoPDF(lista);
				report.setParametros(new ParametrosRelatorio(calendario.getId(), new long[]{idIes}, new long[]{}, new long[]{idArea}, new long[]{}, 0));
				pdfBuilder.addSubRelatorio(calendario.getDenominacao(), report);
				arquivoTemp = pdfBuilder.finish();
				
			} catch (DocumentException | IOException e) {
				addMensagemErro("Ocorreu um erro ao tentar gerar o relatório PDF. Por favor, tente novamente.");
				LOGGER.error("Geração de relatório em PDF", e);
			} catch (DAOException e) {
				LOGGER.error("Montagem do relatório em PDF", e);
			}
			
		}
	}
	
	private void exibirHTML(long idIes, long idArea){
		
		if (agrupamento == AGRUPAMENTO_IES) {
			listaIes = dao.findInstituicaoEnsinoVinculadaPrograma(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			if (listaIes.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return;
			}
			
			qntEsperadosIes = dao.qntProgramasEsperadosIes(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntRealizadosIes = dao.qntEnviosRealizadosIes(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntRecebidosIes = dao.qntEnviosRecebidosIes(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntCanceladosIes = dao.qntEnviosCanceladosIes(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntPendentesIes = dao.qntEnviosPendentesIes(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
		} else if (agrupamento == AGRUPAMENTO_AREA){
			AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findProjetadoById(idArea);

			if (ValidatorUtil.isNotEmpty(area)){
				listaArea.add(area);
			} else {
				listaArea = getDao(AreaAvaliacaoDao.class).findAllAtivos();
			}
			
			qntEsperadosArea = dao.qntProgramasEsperadosArea(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntRealizadosArea = dao.qntEnviosRealizadosArea(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntRecebidosArea = dao.qntEnviosRecebidosArea(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntCanceladosArea = dao.qntEnviosCanceladosArea(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			qntPendentesArea = dao.qntEnviosPendentesArea(calendario.getId(),idIes,idArea,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
		}
	}
	
	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws IOException 
	 * @throws Exception
	 */
	public void realizarDownloadXLS() throws IOException{
		getCurrentResponse().setContentType("application/vnd.ms-excel");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio.xls");
		
		OutputStream out = getCurrentResponse().getOutputStream();
		InputStream is = new FileInputStream(arquivoTemp);
		byte[] buf = new byte[819200];
		int c = 0;
		while ((c = is.read(buf, 0, buf.length)) > 0) {
			out.write(buf, 0, c);
			out.flush();
		}
		is.close();

		getFacesContext().responseComplete();
	}
	
	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws IOException 
	 * @throws Exception
	 */
	public void realizarDownloadPDF() throws IOException{
		getCurrentResponse().setContentType("application/pdf");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio.pdf"); 
		
		OutputStream out = getCurrentResponse().getOutputStream();
		InputStream is = new FileInputStream(arquivoTemp);
		byte[] buf = new byte[819200];
		int c = 0;
		while ((c = is.read(buf, 0, buf.length)) > 0) {
			out.write(buf, 0, c);
			out.flush();
		}
		is.close();

		getFacesContext().responseComplete();
	}
	
	
	public boolean isRelatorioXLS(){
		return opcaoExibicaoRelatorio.equals(ETipoExportacao.XLS);
	}
	
	public boolean isRelatorioPDF(){
		return opcaoExibicaoRelatorio.equals(ETipoExportacao.PDF);
	}
	
	private boolean valida(){
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(calendario, "Calendário", erros);
		
		if (checkIes)
			ValidatorUtil.validateRequired(ies, "Instituição de Ensino", erros);
		
		if (checkArea)
			ValidatorUtil.validateRequired(areaAvaliacao, "Área de Avaliação", erros);
		
		if (checkSituacao)
			ValidatorUtil.validateRequired(situacaoPrograma, "Situação do Programa", erros);
		
		if (checkPeriodo){
			if (ValidatorUtil.validaDatasNoPeriodoInformado(dataInicialFuncionamento, dataFinalFuncionamento, "Período do Inicio de Funcionamento", erros)){
				ValidatorUtil.validaOrdemTemporalDatas(dataInicialFuncionamento, dataFinalFuncionamento, true, "Período do Inicio de Funcionamento", erros);
			}
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Inicia a exibição do popup de envios esperados para agrupamento por instituição de ensino
	 * @param ies
	 */
	public void iniciaEsperados(InstituicaoEnsino ies){
		iesSelecionada = ies;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaEsperados();
	}
	
	/**
	 * Inicia a exibição do popup de envios esperados para agrupamento por área de avaliação
	 * @param area
	 */
	public void iniciaEsperadosArea(AreaAvaliacao area){
		areaSelecionada = area;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaEsperados();
	}
	
	/**
	 * Carrega os dados da exibição de programas com envio esperado
	 */
	public void carregaEsperados(){
		listaDados = dao.findProgramasEsperados(calendario.getId(), getIesFiltrosSelecao(), getAreaFiltrosSelecao(), 
				situacaoProgramaConsulta,dataInicialFuncionamentoConsulta, dataFinalFuncionamentoConsulta,controladorPaginacao.getPaginacao());
		mapaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findByProgramas(SucupiraUtil.getIdsObjetos(listaDados, "idPrograma"));
	}
	
	/**
	 * Inicia a exibição do popup de envios realizados para agrupamento por instituição de ensino
	 * @param ies
	 */
	public void iniciaEnviados(InstituicaoEnsino ies){
		iesSelecionada = ies;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		mapaEnviosClientela = dao.qntEnviosRealizadosPorClientela(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
		clientelaCalendario = getDao(ClientelaDetalhePeriodoDao.class).findByCalendario(calendario.getId());
		carregaEnviados();
	}
	
	/**
	 * Inicia a exibição do popup de envios realizados para agrupamento por área de avaliação
	 * @param area
	 */
	public void iniciaEnviadosArea(AreaAvaliacao area){
		areaSelecionada = area;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		mapaEnviosClientela = dao.qntEnviosRealizadosPorClientela(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
		clientelaCalendario = getDao(ClientelaDetalhePeriodoDao.class).findByCalendario(calendario.getId());
		carregaEnviados();
	}
	
	public int getQntEnviosProgramaPorClientela(long idPrograma, long idClientela){
		if (mapaEnviosClientela.containsKey(idPrograma) && mapaEnviosClientela.get(idPrograma).containsKey(idClientela))
			return mapaEnviosClientela.get(idPrograma).get(idClientela);
		
		return 0;
	}
	
	public String getTelefonePrograma(long idPrograma){
		if (mapaProgramaTelefone.containsKey(idPrograma)){
			return mapaProgramaTelefone.get(idPrograma).iterator().next().getTelefone().getDescricao();
		}
		
		return "-";
	}
	
	/**
	 * Carrega os dados da exibição de programas com envio realizado
	 */
	public void carregaEnviados(){
		listaDados = dao.findEnviosRealizados(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta, controladorPaginacao.getPaginacao());
		mapaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findByProgramas(SucupiraUtil.getIdsObjetos(listaDados, "idPrograma"));
	}
	
	/**
	 * Inicia a exibição do popup de envios recebidos para agrupamento por instituição de ensino
	 * @param ies
	 */
	public void iniciaRecebidos(InstituicaoEnsino ies){
		iesSelecionada = ies;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaRecebidos();
	}
	
	/**
	 * Inicia a exibição do popup de envios recebidos para agrupamento por área de avaliação
	 * @param area
	 */
	public void iniciaRecebidosArea(AreaAvaliacao area){
		areaSelecionada = area;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaRecebidos();
	}
	
	/**
	 * Carrega os dados da exibição de programas com envio recebido
	 */
	public void carregaRecebidos(){
		listaDados = dao.findEnviosRecebidos(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta, controladorPaginacao.getPaginacao());
		mapaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findByProgramas(SucupiraUtil.getIdsObjetos(listaDados, "idPrograma"));
	}
	
	/**
	 * Inicia a exibição do popup de envios cancelados para agrupamento por instituição de ensino
	 * @param ies
	 */
	public void iniciaCancelados(InstituicaoEnsino ies){
		iesSelecionada = ies;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaCancelados();
	}
	
	/**
	 * Inicia a exibição do popup de envios cancelados para agrupamento por área de avaliação
	 * @param area
	 */
	public void iniciaCanceladosArea(AreaAvaliacao area){
		areaSelecionada = area;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaCancelados();
	}
	
	/**
	 * Carrega os dados da exibição de programas com envio cancelado
	 */
	public void carregaCancelados(){
		listaDados = dao.findEnviosCancelados(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta, controladorPaginacao.getPaginacao());
		mapaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findByProgramas(SucupiraUtil.getIdsObjetos(listaDados, "idPrograma"));
	}
	
	/**
	 * Inicia a exibição do popup de envios pendentes para agrupamento por instituição de ensino
	 * @param ies
	 */
	public void iniciaPendentes(InstituicaoEnsino ies){
		iesSelecionada = ies;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaPendentes();
	}
	
	/**
	 * Inicia a exibição do popup de envios pendentes para agrupamento por área de avaliação
	 * @param area
	 */
	public void iniciaPendentesArea(AreaAvaliacao area){
		areaSelecionada = area;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregaPendentes();
	}
	
	/**
	 * Carrega os dados da exibição de programas com envio pendente
	 */
	public void carregaPendentes(){
		listaDados = dao.findEnviosPendentes(calendario.getId(),  getIesFiltrosSelecao(), getAreaFiltrosSelecao(),situacaoProgramaConsulta,
				dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta, controladorPaginacao.getPaginacao());
		mapaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findByProgramas(SucupiraUtil.getIdsObjetos(listaDados, "idPrograma"));
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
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

	public CalendarioColetaDados getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioColetaDados calendario) {
		this.calendario = calendario;
	}

	public List<InstituicaoEnsino> getListaIes() {
		return listaIes;
	}

	public void setListaIes(List<InstituicaoEnsino> listaIes) {
		this.listaIes = listaIes;
	}

	public Map<InstituicaoEnsino, Integer> getQntEsperadosIes() {
		return qntEsperadosIes;
	}

	public Map<InstituicaoEnsino, Integer> getQntRealizadosIes() {
		return qntRealizadosIes;
	}

	public Map<InstituicaoEnsino, Integer> getQntRecebidosIes() {
		return qntRecebidosIes;
	}

	public Map<InstituicaoEnsino, Integer> getQntCanceladosIes() {
		return qntCanceladosIes;
	}

	public Map<InstituicaoEnsino, Integer> getQntPendentesIes() {
		return qntPendentesIes;
	}

	public Map<AreaAvaliacao, Integer> getQntEsperadosArea() {
		return qntEsperadosArea;
	}

	public Map<AreaAvaliacao, Integer> getQntRealizadosArea() {
		return qntRealizadosArea;
	}

	public Map<AreaAvaliacao, Integer> getQntRecebidosArea() {
		return qntRecebidosArea;
	}

	public Map<AreaAvaliacao, Integer> getQntCanceladosArea() {
		return qntCanceladosArea;
	}

	public Map<AreaAvaliacao, Integer> getQntPendentesArea() {
		return qntPendentesArea;
	}

	public InstituicaoEnsino getIesSelecionada() {
		return iesSelecionada;
	}

	public AreaAvaliacao getAreaSelecionada() {
		return areaSelecionada;
	}

	public List<RelatorioDadosEnviadosDto> getListaDados() {
		return listaDados;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public ETipoExportacao getOpcaoExibicaoRelatorio() {
		return opcaoExibicaoRelatorio;
	}

	public void setOpcaoExibicaoRelatorio(ETipoExportacao opcaoExibicaoRelatorio) {
		this.opcaoExibicaoRelatorio = opcaoExibicaoRelatorio;
	}

	public SucupiraTempFile getArquivoTemp() {
		return arquivoTemp;
	}

	public int getAgrupamento() {
		return agrupamento;
	}

	public void setAgrupamento(int agrupamento) {
		this.agrupamento = agrupamento;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public List<AreaAvaliacao> getListaArea() {
		return listaArea;
	}

	public void setListaArea(List<AreaAvaliacao> listaArea) {
		this.listaArea = listaArea;
	}

	public List<ClientelaDetalhePeriodo> getClientelaCalendario() {
		return clientelaCalendario;
	}

	public void setClientelaCalendario(List<ClientelaDetalhePeriodo> clientelaCalendario) {
		this.clientelaCalendario = clientelaCalendario;
	}

	public TipoSituacao getSituacaoPrograma() {
		return situacaoPrograma;
	}

	public void setSituacaoPrograma(TipoSituacao situacaoPrograma) {
		this.situacaoPrograma = situacaoPrograma;
	}

	public Date getDataInicialFuncionamento() {
		return dataInicialFuncionamento;
	}

	public void setDataInicialFuncionamento(Date dataInicialFuncionamento) {
		this.dataInicialFuncionamento = dataInicialFuncionamento;
	}

	public Date getDataFinalFuncionamento() {
		return dataFinalFuncionamento;
	}

	public void setDataFinalFuncionamento(Date dataFinalFuncionamento) {
		this.dataFinalFuncionamento = dataFinalFuncionamento;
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

	private class ReportXLS extends AbstractXlsReportBuilder{

		private List<InstituicaoEnsino> listaIes;
		
		public ReportXLS(List<InstituicaoEnsino> listaIes) {
			this.listaIes = listaIes;
		}
		
		@Override
		public void buildHeader() {
			addRow("Instituição de Ensino","Correio Eletronico","Telefone","Esperado","Enviado","Recebido","Cancelado","Pendente");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			long calendario = parametros.idCalendario;
			long ies = parametros.idsIes[0];
			long area = parametros.idsAreaAvaliacao[0];
			
			Map<InstituicaoEnsino, Integer> qntEsperados = dao.qntProgramasEsperadosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntRealizados = dao.qntEnviosRealizadosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntRecebidos = dao.qntEnviosRecebidosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntCancelados = dao.qntEnviosCanceladosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntPendentes = dao.qntEnviosPendentesIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			
			for (InstituicaoEnsino instituicao : this.listaIes){
				addRow(instituicao.getNomeSigla(),
						instituicao.getCorreioEletronico().getDsCorreioEletronico(),
						instituicao.getTelefone().getDescricao(),
					   qntEsperados.containsKey(instituicao) ? qntEsperados.get(instituicao) : "0",
					   qntRealizados.containsKey(instituicao) ? qntRealizados.get(instituicao) : "0",
					   qntRecebidos.containsKey(instituicao) ? qntRecebidos.get(instituicao) : "0",
					   qntCancelados.containsKey(instituicao) ? qntCancelados.get(instituicao) : "0",
					   qntPendentes.containsKey(instituicao) ? qntPendentes.get(instituicao) : "0");
			}
		}
		
		@Override
		public void buildRow(Object obj) {

		}
		
	}
	
	private class ReportAreaAvaliacaoXLS extends AbstractXlsReportBuilder{

		private List<AreaAvaliacao> listaArea;
		
		public ReportAreaAvaliacaoXLS(List<AreaAvaliacao> listaArea) {
			this.listaArea = listaArea;
		}
		
		@Override
		public void buildHeader() {
			addRow("Área de Avaliação","Esperado","Enviado","Recebido","Cancelado","Pendente");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			long calendario = parametros.idCalendario;
			long ies = parametros.idsIes[0];
			long area = parametros.idsAreaAvaliacao[0];
			
			Map<AreaAvaliacao, Integer> qntEsperados = dao.qntProgramasEsperadosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntRealizados = dao.qntEnviosRealizadosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntRecebidos = dao.qntEnviosRecebidosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntCancelados = dao.qntEnviosCanceladosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntPendentes = dao.qntEnviosPendentesArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			
			for (AreaAvaliacao areaA : this.listaArea){
				addRow(areaA.getNome(),
					   qntEsperados.containsKey(areaA) ? qntEsperados.get(areaA) : "0",
					   qntRealizados.containsKey(areaA) ? qntRealizados.get(areaA) : "0",
					   qntRecebidos.containsKey(areaA) ? qntRecebidos.get(areaA) : "0",
					   qntCancelados.containsKey(areaA) ? qntCancelados.get(areaA) : "0",
					   qntPendentes.containsKey(areaA) ? qntPendentes.get(areaA) : "0");
			}
		}
		
		@Override
		public void buildRow(Object obj) {

		}
		
	}
	
	private class ReportPDF extends AbstractComponentSucupiraReport{

		private List<InstituicaoEnsino> listaIes;
		
		public ReportPDF(List<InstituicaoEnsino> listaIes) {
			this.listaIes = listaIes;
		}
		
		@Override
		public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
			setDocument(report);
			
			long calendario = parametros.idCalendario;
			long ies = parametros.idsIes[0];
			long area = parametros.idsAreaAvaliacao[0];
			
			Map<InstituicaoEnsino, Integer> qntEsperados = dao.qntProgramasEsperadosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntRealizados = dao.qntEnviosRealizadosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntRecebidos = dao.qntEnviosRecebidosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntCancelados = dao.qntEnviosCanceladosIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<InstituicaoEnsino, Integer> qntPendentes = dao.qntEnviosPendentesIes(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			
			List<Object[]> conteudo = new ArrayList<Object[]>();
			for (InstituicaoEnsino instituicao : this.listaIes){
				conteudo.add(new Object[]{instituicao.getNomeSigla(),
					   instituicao.getCorreioEletronico().getDsCorreioEletronico(),
					   instituicao.getTelefone().getDescricao(),
					   qntEsperados.containsKey(instituicao) ? qntEsperados.get(instituicao) : "0",
					   qntRealizados.containsKey(instituicao) ? qntRealizados.get(instituicao) : "0",
					   qntRecebidos.containsKey(instituicao) ? qntRecebidos.get(instituicao) : "0",
					   qntCancelados.containsKey(instituicao) ? qntCancelados.get(instituicao) : "0",
					   qntPendentes.containsKey(instituicao) ? qntPendentes.get(instituicao) : "0"});
			}
			
			addTabela(new String[]{"Instituição de Ensino","Correio Eletronico","Telefone","Esperado","Enviado","Recebido","Cancelado","Pendente"}, 
					conteudo, 
					new int[]{40,15,10,7,7,7,7,7}, 
					new boolean[]{true,true,true,false,false,false,false,false});
		}
		
	}
	
	private class ReportAreaAvaliacaoPDF extends AbstractComponentSucupiraReport{

		private List<AreaAvaliacao> lista;
		
		public ReportAreaAvaliacaoPDF(List<AreaAvaliacao> lista) {
			this.lista = lista;
		}
		
		@Override
		public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
			setDocument(report);
			
			long calendario = parametros.idCalendario;
			long ies = parametros.idsIes[0];
			long area = parametros.idsAreaAvaliacao[0];
			
			Map<AreaAvaliacao, Integer> qntEsperados = dao.qntProgramasEsperadosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntRealizados = dao.qntEnviosRealizadosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntRecebidos = dao.qntEnviosRecebidosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntCancelados = dao.qntEnviosCanceladosArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			Map<AreaAvaliacao, Integer> qntPendentes = dao.qntEnviosPendentesArea(calendario,ies,area,situacaoProgramaConsulta,
					dataInicialFuncionamentoConsulta,dataFinalFuncionamentoConsulta);
			
			List<Object[]> conteudo = new ArrayList<Object[]>();
			for (AreaAvaliacao areaA : this.lista){
				conteudo.add(new Object[]{areaA.getNome(),
					   qntEsperados.containsKey(areaA) ? qntEsperados.get(areaA) : "0",
					   qntRealizados.containsKey(areaA) ? qntRealizados.get(areaA) : "0",
					   qntRecebidos.containsKey(areaA) ? qntRecebidos.get(areaA) : "0",
					   qntCancelados.containsKey(areaA) ? qntCancelados.get(areaA) : "0",
					   qntPendentes.containsKey(areaA) ? qntPendentes.get(areaA) : "0"});
			}
			
			addTabela(new String[]{"Área de Avaliação","Esperado","Enviado","Recebido","Cancelado","Pendente"}, 
					conteudo, 
					new int[]{50,10,10,10,10,10}, 
					new boolean[]{true,false,false,false,false,false});
		}
		
	}
}
