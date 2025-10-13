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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioDiscenteConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioDiscenteOrientadorConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDiscenteConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDiscenteOrientadorConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfDiscente extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_DISCENTES = "Discentes";
	private static final String NOME_RELATORIO_DISCENTES_COM_ORIENTADORES = "Discentes - Orientadores";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_DISCENTES,
			NOME_RELATORIO_DISCENTES_COM_ORIENTADORES
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioSemOrientadores(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_DISCENTES);
			preencherPlanilhaDoRelatorioDeConferenciaDeDiscentes(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeDiscentes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioDiscenteConferenciaDTO> registros = getDao(RelatorioDiscenteConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new DiscenteConferenciaSemOrientadoresXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComOrientadores(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_DISCENTES_COM_ORIENTADORES);
			preencherPlanilhaDoRelatorioDeConferenciaDeDiscentesComOrientadores(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeDiscentesComOrientadores(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> registros = getDao(RelatorioDiscenteOrientadorConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new DiscenteConferenciaComOrientadoresXlsReportBuilder(registros));	
	}
	
	private class DiscenteConferenciaSemOrientadoresXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioDiscenteConferenciaDTO>{

		List<RegistroRelatorioDiscenteConferenciaDTO> listaDTOs;
		
				
		public DiscenteConferenciaSemOrientadoresXlsReportBuilder(List<RegistroRelatorioDiscenteConferenciaDTO> listaDTOs) {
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
					"IES Sigla do Discente",
					"IES Nome do Discente",
					"Identificador do Discente",
					"Identificador da Pessoa",
					"Tipo de documento",
					"Número do documento",
					"Nome Discente",
					"Gênero",
					"Data de Nascimento",
					"Raça/Cor",
					"Portador de Deficiência",
					"País",
					"Nacionalidade",
					"E-mail",
					"ORCID",
					"Abreviatura",
					"Nível Discente",
					"Situação Discente",
					"Data Matrícula",
					"Data Situação");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioDiscenteConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					(registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim()),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getSiglaIesDiscente(),
					registro.getNomeIesDiscente(),
					registro.getIdDiscente(),
					registro.getIdPessoa(),
					registro.getTipoDocumento(),
					registro.getNumeroDocumento(),
					registro.getNomeDiscente(),
					registro.getGenero(),
					registro.getDataNascimento(),
					(registro.getRacaCor() == null ? "" : registro.getRacaCor().trim()),
					registro.getPortadorDeficiencia(),
					registro.getPais(),
					registro.getNacionalidade(),
					registro.getEmail(),
					registro.getOrcid(),
					registro.getAbreviatura(),
					registro.getNivel(),
					registro.getSituacao(),
					registro.getDataMatricula(),
					registro.getDataTitulacao());
		}
		
	}

	private class DiscenteConferenciaComOrientadoresXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioDiscenteOrientadorConferenciaDTO>{

		List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> listaDTOs;
		
				
		public DiscenteConferenciaComOrientadoresXlsReportBuilder(List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> listaDTOs) {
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
					"IES Sigla do Discente",
					"IES Nome do Discente",
					"Identificador do Discente",
					"Identificador da Pessoa",
					"Tipo de documento",
					"Número do documento",
					"Nome Discente",
					"Gênero",
					"Data de Nascimento",
					"Raça/Cor",
					"Portador de Deficiência",
					"País",
					"Nacionalidade",
					"E-mail",
					"ORCID",
					"Abreviatura",
					"Nível Discente",
					"Situação Discente",
					"Data Matrícula",
					"Data Situação",
					"Identificador do Orientador",
					"Nome do Orientador",
					"Tipo de Orientador",
					"Início da Orientação",
					"Fim da Orientação",
					"Orientador Principal?",
					"Categoria do Orientador");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioDiscenteOrientadorConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao() == null ? "" : registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getSiglaIesDiscente(),
					registro.getNomeIesDiscente(),
					registro.getIdDiscente(),
					registro.getIdPessoa(),
					registro.getTipoDocumento(),
					registro.getNumeroDocumento(),
					registro.getNomeDiscente(),
					registro.getGenero(),
					registro.getDataNascimento(),
					registro.getRacaCor() == null ? "" : registro.getRacaCor().trim(),
					registro.getPortadorDeficiencia(),
					registro.getPais(),
					registro.getNacionalidade(),
					registro.getEmail(),
					registro.getOrcid(),
					registro.getAbreviatura(),
					registro.getNivel(),
					registro.getSituacao(),
					registro.getDataMatricula(),
					registro.getDataTitulacao(),
					registro.getIdPessoaOrientador(),
					registro.getNomeOrientador(),
					registro.getTipoOrientador(),
					registro.getInicioOrientacao(),
					registro.getFimOrientacao(),
					registro.getOrientadorPrincipal(),
					registro.getCategoriaDocenteOrientador());
		}
		
	}
	
	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_DISCENTES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeDiscentes(builder, planilha, ano, idPrograma, idIes);
		} else if (NOME_RELATORIO_DISCENTES_COM_ORIENTADORES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeDiscentesComOrientadores(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

}
