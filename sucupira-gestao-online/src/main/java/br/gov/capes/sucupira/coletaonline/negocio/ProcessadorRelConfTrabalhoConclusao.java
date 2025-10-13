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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioTrabalhoConclusaoBancaConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioTrabalhoConclusaoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioTrabalhoConclusaoFinanciadorConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTrabalhoConclusaoConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfTrabalhoConclusao extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_TCC = "TCC";
	private static final String NOME_RELATORIO_TCC_BANCA = "TCC - Banca";
	private static final String NOME_RELATORIO_TCC_FINANCIADORES = "TCC - Financiadores";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_TCC,
			NOME_RELATORIO_TCC_BANCA,
			NOME_RELATORIO_TCC_FINANCIADORES
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioSimples(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_TCC);
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusao(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusao(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioTrabalhoConclusaoConferenciaDTO> registros = getDao(RelatorioTrabalhoConclusaoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new TrabalhoConclusaoSimplesConferenciaXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComBanca(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_TCC_BANCA);
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComBanca(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComBanca(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO> registros = getDao(RelatorioTrabalhoConclusaoBancaConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new TrabalhoConclusaoComBancaConferenciaXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComFinanciador(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_TCC_FINANCIADORES);
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComFinanciadores(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComFinanciadores(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> registros = getDao(RelatorioTrabalhoConclusaoFinanciadorConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new TrabalhoConclusaoComFinanciadorConferenciaXlsReportBuilder(registros));	
	}
	
	private class TrabalhoConclusaoSimplesConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioTrabalhoConclusaoConferenciaDTO>{

		List<RegistroRelatorioTrabalhoConclusaoConferenciaDTO> listaDTOs;
		
				
		public TrabalhoConclusaoSimplesConferenciaXlsReportBuilder(List<RegistroRelatorioTrabalhoConclusaoConferenciaDTO> listaDTOs) {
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
					"Identificador do Trabalho de Conclusão",
					"Nome do Trabalho de Conclusão",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Nome do Projeto",
					"Identificador da Pessoa do Autor",
					"Nome do Autor",
					"IES Sigla Autor",
					"IES Nome Autor",
					"Tipo de Trabalho de Conclusão",
					"Data da Defesa",
					"Orientador Principal participou da Banca?",
					"Identificador da Pessoa do Orientador",
					"Nome do Orientador",
					"País do Orientador",
					"Principal?",
					"Tipo de Orientador",
					"Categoria do Orientador",
					"Data início da orientação",
					"Data fim da orientação",
					"Quantidade de membros na Banca Examinadora",
					"Quantidade de financiadores",
					"Consistente");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioTrabalhoConclusaoConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdTrabalhoConclusao(),
					registro.getNomeTrabalhoConclusao(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getNomeProjeto(),
					registro.getIdPessoaAutor(),
					registro.getNomeAutor(),
					registro.getSiglaIesAutor(),
					registro.getNomeIesAutor(),
					registro.getTipoTrabalhoConclusao(),
					registro.getDataDefesa(),
					registro.getOrientadorParticipouBanca(),
					registro.getIdPessoaOrientador(),
					registro.getNomeOrientador(),
					registro.getPaisOrientador(),
					registro.getOrientadorPrincipal(),
					registro.getTipoOrientador(),
					registro.getCategoriaOrientadorDocente(),
					registro.getInicioOrientacao(),
					registro.getFimOrientacao(),
					registro.getQuantidadeMembrosBanca(),
					registro.getQuantidadeFinanciadores(),
					registro.getConsistente());
		}
		
	}
	
	private class TrabalhoConclusaoComBancaConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO>{

		List<RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO> listaDTOs;
		
				
		public TrabalhoConclusaoComBancaConferenciaXlsReportBuilder(List<RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO> listaDTOs) {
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
					"Identificador do Trabalho de Conclusão",
					"Nome do Trabalho de Conclusão",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Nome do Projeto",
					"Identificador da Pessoa do Autor",
					"Nome do Autor",
					"IES Sigla Autor",
					"IES Nome Autor",
					"Tipo de Trabalho de Conclusão",
					"Data da Defesa",
					"Orientador Principal participou da Banca?",
					"Identificador da Pessoa do Orientador",
					"Nome do Orientador",
					"País do Orientador",
					"Principal?",
					"Tipo de Orientador",
					"Categoria do Orientador",
					"Data início da orientação",
					"Data fim da orientação",
					"Identificador da Pessoa da Banca",
					"Nome da Pessoa da Banca",
					"Tipo de Documento da Pessoa da Banca",
					"Número do Documento da Pessoa da Banca",
					"País da Pessoa da Banca",
					"Tipo de Papel da Pessoa da Banca",
					"Categoria da Pessoa da Banca",
					"Sigla da IES da Pessoa da Banca",
					"Nome da IES da Pessoa da Banca",
					"Quantidade de financiadores",
					"Consistente?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdTrabalhoConclusao(),
					registro.getNomeTrabalhoConclusao(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getNomeProjeto(),
					registro.getIdPessoaAutor(),
					registro.getNomeAutor(),
					registro.getSiglaIesAutor(),
					registro.getNomeIesAutor(),
					registro.getTipoTrabalhoConclusao(),
					registro.getDataDefesa(),
					registro.getOrientadorParticipouBanca(),
					registro.getIdPessoaOrientador(),
					registro.getNomeOrientador(),
					registro.getPaisOrientador(),
					registro.getOrientadorPrincipal(),
					registro.getTipoOrientador(),
					registro.getCategoriaOrientadorDocente(),
					registro.getInicioOrientacao(),
					registro.getFimOrientacao(),
					ValidatorUtil.isEmpty(registro.getIdPessoaBanca()) ? "" : registro.getIdPessoaBanca(),
					registro.getNomePessoaBanca(),
					registro.getTipoIdentificadorPessoaBanca(),
					registro.getIdentificadorPessoaBanca(),
					registro.getPaisPessoaBanca(),
					registro.getPapelPessoaBanca(),
					registro.getCategoriaPessoaBanca(),
					registro.getSiglaIesPessoaBanca(),
					registro.getNomeIesPessoaBanca(),
					registro.getQuantidadeFinanciadores(),
					registro.getConsistente());
		}
		
	}
	
	private class TrabalhoConclusaoComFinanciadorConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO>{

		List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> listaDTOs;
		
				
		public TrabalhoConclusaoComFinanciadorConferenciaXlsReportBuilder(List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> listaDTOs) {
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
					"Identificador do Trabalho de Conclusão",
					"Nome do Trabalho de Conclusão",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Nome do Projeto",
					"Identificador da Pessoa do Autor",
					"Nome do Autor",
					"IES Sigla Autor",
					"IES Nome Autor",
					"Tipo de Trabalho de Conclusão",
					"Data da Defesa",
					"Orientador Principal participou da Banca?",
					"Identificador da Pessoa do Orientador",
					"Nome do Orientador",
					"País do Orientador",
					"Principal?",
					"Tipo de Orientador",
					"Categoria do Orientador",
					"Data início da orientação",
					"Data fim da orientação",
					"Quantidade de membros na Banca Examinadora",
					"Identificador da Pessoa da Banca",
					"Nome da Pessoa da Banca",
					"Tipo de Documento da Pessoa da Banca",
					"Número do Documento da Pessoa da Banca",
					"País da Pessoa da Banca",
					"Tipo de Papel da Pessoa da Banca",
					"Categoria da Pessoa da Banca",
					"Sigla da IES da Pessoa da Banca",
					"Nome da IES da Pessoa da Banca",
					"Tipo de Documento do Financiador",
					"Número do Documento do Financiador",
					"Nome do Financiador",
					"Nome do Programa de Fomento",
					"Quantidade de Meses",
					"Consistente?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdTrabalhoConclusao(),
					registro.getNomeTrabalhoConclusao(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getNomeProjeto(),
					registro.getIdPessoaAutor(),
					registro.getNomeAutor(),
					registro.getSiglaIesAutor(),
					registro.getNomeIesAutor(),
					registro.getTipoTrabalhoConclusao(),
					registro.getDataDefesa(),
					registro.getOrientadorParticipouBanca(),
					registro.getIdPessoaOrientador(),
					registro.getNomeOrientador(),
					registro.getPaisOrientador(),
					registro.getOrientadorPrincipal(),
					registro.getTipoOrientador(),
					registro.getCategoriaOrientadorDocente(),
					registro.getInicioOrientacao(),
					registro.getFimOrientacao(),
					registro.getQtdMembrosBanca(),
					registro.getIdentificadorPessoaBanca(),
					registro.getNomePessoaBanca(),
					registro.getTpDocPessoaBanca(),
					registro.getNrDocPessoaBanca(),
					registro.getPaisPessoaBanca(),
					registro.getTpPapelPessoaBanca(),
					registro.getCategoriaPessoaBanca(),
					registro.getSiglaIesPessoaBanca(),
					registro.getIesPessoaBanca(),
					registro.getTipoDocumentoFinanciador(),
					registro.getNumeroDocumentoFinanciador(),
					registro.getNomeFinanciador(),
					registro.getNomeProgramaFomento(),
					registro.getQuantidadeMesesFomento(),
					registro.getConsistente());
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_TCC.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusao(builder, planilha, ano, idPrograma, idIes);
		} else if (NOME_RELATORIO_TCC_BANCA.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComBanca(builder, planilha, ano, idPrograma, idIes);
		} else if (NOME_RELATORIO_TCC_FINANCIADORES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeTrabalhosDeConclusaoComFinanciadores(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}

}
