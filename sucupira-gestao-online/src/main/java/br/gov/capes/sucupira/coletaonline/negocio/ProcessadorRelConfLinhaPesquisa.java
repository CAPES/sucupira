package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioLinhaPesquisaProducaoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioLinhaPesquisaProjetoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfLinhaPesquisa extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_PROJETOS = "Linhas de Pesquisa - Projetos";
	private static final String NOME_RELATORIO_PRODUCOES = "Linhas de Pesquisa - Produções";
	private static final String NOME_RELATORIO_TCCS = "Linhas de Pesquisa - TCC";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_PROJETOS,
			NOME_RELATORIO_PRODUCOES,
			NOME_RELATORIO_TCCS
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComProjetos(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PROJETOS);
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProjetos(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProjetos(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> registros = getDao(RelatorioLinhaPesquisaProjetoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new LinhaPesquisaProjetoConferenciaXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComProducoes(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PRODUCOES);
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProducoes(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProducoes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> registros = getDao(RelatorioLinhaPesquisaProducaoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new LinhaPesquisaComProducoesConferenciaXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComTCCs(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_TCCS);
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComTCCs(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComTCCs(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> registros = getDao(RelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new LinhaPesquisaComTrabalhosConclusaoConferenciaXlsReportBuilder(registros));	
	}
	
	private class LinhaPesquisaProjetoConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO>{

		List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> listaDTOs;
		
				
		public LinhaPesquisaProjetoConferenciaXlsReportBuilder(List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Identificador da Área de Concentração",
					"Área de Concentração",
					"Data de Início da Linha",
					"Data de Fim da Linha",
					"Identificador do Projeto",
					"Nome do Projeto de Pesquisa",
					"Data de Início do Projeto",
					"Natureza do Projeto de Pesquisa",
					"Situação",
					"Data da Situação",
					"Data de Início do Vínculo com a Linha");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdLinhaPesquisa(),
					registro.getNomeLinhaPesquisa(),
					registro.getIdAreaConcentracao(),
					registro.getNomeAreaConcentracao(),
					registro.getDataInicioLinha(),
					registro.getDataFimLinha(),
					registro.getIdProjetoPesquisa(),
					registro.getNomeProjeto(),
					registro.getDataInicioProjeto(),
					registro.getNaturezaProjeto(),
					registro.getSituacao(),
					registro.getDataSituacao(),
					registro.getDataInicioProjetoLinha());
		}
		
	}
	
	private class LinhaPesquisaComProducoesConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO>{

		List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> listaDTOs;
		
				
		public LinhaPesquisaComProducoesConferenciaXlsReportBuilder(List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Identificador da Área de Concentração",
					"Área de Concentração",
					"Data de Início da Linha",
					"Data de Fim da Linha",
					"Identificador da Produção",
					"Nome da Produção",
					"identificador do Tipo da Produção",
					"Tipo da Produção",
					"Identificador do Subtipo da Produção",
					"Subtipo da Produção");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdLinhaPesquisa(),
					registro.getNomeLinhaPesquisa(),
					registro.getIdAreaConcentracao(),
					registro.getNomeAreaConcentracao(),
					registro.getDataInicioLinha(),
					registro.getDataFimLinha(),
					registro.getIdProducao(),
					registro.getNomeProducao(),
					registro.getIdTipoProducao(),
					registro.getNomeTipoProducao(),
					registro.getIdSubtipoProducao(),
					registro.getNomeSubtipoProducao());
		}
		
	}
	
	private class LinhaPesquisaComTrabalhosConclusaoConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO>{

		List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> listaDTOs;
		
				
		public LinhaPesquisaComTrabalhosConclusaoConferenciaXlsReportBuilder(List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Identificador da Área de Concentração",
					"Área de Concentração",
					"Data de Início da Linha",
					"Data de Fim da Linha",
					"Identificador do Trabalho de Conclusão",
					"Título do Trabalho de Concllusão",
					"Identificador do Tipo de Trabalho",
					"Nome do Tipo de Trabalho",
					"Data de Defesa",
					"Nome do Discente Autor",
					"Grau Acadêmico do Autor na Titulação");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdLinhaPesquisa(),
					registro.getNomeLinhaPesquisa(),
					registro.getIdAreaConcentracao(),
					registro.getNomeAreaConcentracao(),
					registro.getDataInicioLinha(),
					registro.getDataFimLinha(),
					registro.getIdTrabalhoConclusao(),
					registro.getNomeTrabalhoConclusao(),
					registro.getIdTipoTrabalho(),
					registro.getNomeTipoTrabalho(),
					registro.getDataDefesa(),
					registro.getNomeDiscente(),
					registro.getNomeGrauAcademico());
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_PROJETOS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProjetos(builder, planilha, ano, idPrograma, idIes);
		} else if (NOME_RELATORIO_PRODUCOES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComProducoes(builder, planilha, ano, idPrograma, idIes);
		} else if (NOME_RELATORIO_TCCS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeLinhasDePesquisaComTCCs(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}

}
