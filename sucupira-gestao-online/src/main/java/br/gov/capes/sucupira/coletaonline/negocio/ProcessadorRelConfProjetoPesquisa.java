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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProjetoPesquisaConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProjetoPesquisaFinanciadorConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProjetoPesquisaMembroConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProjetoPesquisaConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProjetoPesquisaMembroConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfProjetoPesquisa extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_PROJETOS = "Projetos";
	private static final String NOME_RELATORIO_PROJETOS_MEMBROS = "Projetos - Membros";
	private static final String NOME_RELATORIO_PROJETOS_FINANCIADORES = "Projetos - Financiadores";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_PROJETOS,
			NOME_RELATORIO_PROJETOS_MEMBROS,
			NOME_RELATORIO_PROJETOS_FINANCIADORES
		}; 

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioSimples(int ano, long idPrograma, long idIes, long idLinhaPesquisa) throws IOException, NegocioException, InterruptedException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PROJETOS);
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetos(builder, planilha, ano, idPrograma, idIes, idLinhaPesquisa);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProjetos(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idLinhaPesquisa) {
		List<RegistroRelatorioProjetoPesquisaConferenciaDTO> registros = getDao(RelatorioProjetoPesquisaConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes, idLinhaPesquisa);
		Collections.sort(registros);
		builder.addReport(planilha, new ProjetoPesquisaSimplesXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComMembros(int ano, long idPrograma, long idIes, long idLinhaPesquisa) throws IOException, NegocioException, InterruptedException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PROJETOS_MEMBROS);
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComMembros(builder, planilha, ano, idPrograma, idIes, idLinhaPesquisa);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComMembros(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idLinhaPesquisa) {
		List<RegistroRelatorioProjetoPesquisaMembroConferenciaDTO> registros = getDao(RelatorioProjetoPesquisaMembroConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idLinhaPesquisa, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new ProjetoPesquisaMembroXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComFinanciadores(int ano, long idPrograma, long idIes, long idLinhaPesquisa) throws IOException, InterruptedException, NegocioException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PROJETOS_FINANCIADORES);
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComFinanciadores(builder, planilha, ano, idPrograma, idIes, idLinhaPesquisa);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComFinanciadores(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idLinhaPesquisa) {
		List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> registros = getDao(RelatorioProjetoPesquisaFinanciadorConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idLinhaPesquisa, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new ProjetoPesquisaFinanciadoresXlsReportBuilder(registros));	
	}
	
	private class ProjetoPesquisaSimplesXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProjetoPesquisaConferenciaDTO>{

		List<RegistroRelatorioProjetoPesquisaConferenciaDTO> listaDTOs;
		
		
		public ProjetoPesquisaSimplesXlsReportBuilder(List<RegistroRelatorioProjetoPesquisaConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}
		
		@Override
		public void buildHeader() {

			addRow( "Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador do Projeto de Pesquisa",
					"Nome do Projeto de Pesquisa",
					"Data de Início",
					"Natureza do Projeto de Pesquisa",
					"Situação",
					"Data da Situação",
					"Data de Início da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Área de Concentração",
					"Quantidade de membros",
					"Quantidade de financiadores");
			
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {

			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProjetoPesquisaConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdProjeto(),
					registro.getNomeProjeto(),
					registro.getDataInicioProjeto(),
					registro.getNatureza(),
					registro.getSituacao(),
					registro.getDataSituacao(),
					registro.getDataInicioLinha(),
					registro.getLinhaPesquisa(),
					registro.getAreaConcentracao(),
					registro.getQuantidadeMembros(),
					registro.getQuantidadeFinanciadores());
			
		}
		
	}
	
	private class ProjetoPesquisaMembroXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProjetoPesquisaMembroConferenciaDTO>{

		List<RegistroRelatorioProjetoPesquisaMembroConferenciaDTO> listaDTOs;
		
		
		public ProjetoPesquisaMembroXlsReportBuilder(List<RegistroRelatorioProjetoPesquisaMembroConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}
		
		@Override
		public void buildHeader() {
			
			addRow( "Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador do Projeto de Pesquisa",
					"Nome do Projeto de Pesquisa",
					"Data de Início",
					"Natureza do Projeto de Pesquisa",
					"Situação",
					"Data da Situação",
					"Data de Início da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Área de Concentração",
					"Identificador da Pessoa do Membro",
					"Nome do Membro do Projeto",
					"Categoria do Membro do Projeto",
					"Membro Responsável",
					"Data Início do Membro",
					"Data Fim do Membro");
			
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProjetoPesquisaMembroConferenciaDTO registro) {

			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdProjeto(),
					registro.getNomeProjeto(),
					registro.getDataInicioProjeto(),
					registro.getNatureza(),
					registro.getSituacao(),
					registro.getDataSituacao(),
					registro.getDataInicioLinha(),
					registro.getLinhaPesquisa(),
					registro.getAreaConcentracao(),
					registro.getIdPessoaMembro(),
					registro.getNomeMembro(),
					registro.getCategoriaMembro(),
					registro.getMembroResposavel(),
					registro.getDataInicioMembro(),
					registro.getDataFimMembro());
			
		}
		
	}
	
	private class ProjetoPesquisaFinanciadoresXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO>{

		List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> listaDTOs;
		
		
		public ProjetoPesquisaFinanciadoresXlsReportBuilder(List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}
		
		@Override
		public void buildHeader() {
			
			addRow( "Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador do Projeto de Pesquisa",
					"Nome do Projeto de Pesquisa",
					"Data de Início",
					"Natureza do Projeto de Pesquisa",
					"Situação",
					"Data da Situação",
					"Data de Início da Linha de Pesquisa",
					"Linha de Pesquisa",
					"Área de Concentração",
					"Nome do Financiador",
					"Natureza do Financiador",
					"Tipo de Documento do Financiador",
					"Documento do Financiador",
					"Financiador Estrangeiro",
					"Data Início Financiador",
					"Data Fim Financiador");
			
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdProjeto(),
					registro.getNomeProjeto(),
					registro.getDataInicioProjeto(),
					registro.getNatureza(),
					registro.getSituacao(),
					registro.getDataSituacao(),
					registro.getDataInicioLinha(),
					registro.getLinhaPesquisa(),
					registro.getAreaConcentracao(),
					registro.getNomeFinanciador(),
					registro.getNaturezaFinanciador(),
					registro.getTipoDocumentoFinanciador(),
					registro.getNumeroDocumentoFinanciador(),
					registro.getFinanciadorEstrangeiro(),
					registro.getDataInicioFinanciador(),
					registro.getDataFimFinanciador());
			
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_PROJETOS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetos(builder, planilha, ano, idPrograma, idIes, null);
		} else if (NOME_RELATORIO_PROJETOS_MEMBROS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComMembros(builder, planilha, ano, idPrograma, idIes, null);
		} else if (NOME_RELATORIO_PROJETOS_FINANCIADORES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProjetosComFinanciadores(builder, planilha, ano, idPrograma, idIes, null);
		}  
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
