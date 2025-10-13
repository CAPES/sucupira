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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioDisciplinaConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDisciplinaConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfDisciplina extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_DISCIPLINAS = "Disciplinas";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_DISCIPLINAS
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_DISCIPLINAS);
			preencherPlanilhaDoRelatorioDeConferenciaDeDisciplinas(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeDisciplinas(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioDisciplinaConferenciaDTO> registros = getDao(RelatorioDisciplinaConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new DisciplinaConferenciaXlsReportBuilder(registros));	
	}
	
	private class DisciplinaConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioDisciplinaConferenciaDTO>{

		List<RegistroRelatorioDisciplinaConferenciaDTO> listaDTOs;
		
		public DisciplinaConferenciaXlsReportBuilder(List<RegistroRelatorioDisciplinaConferenciaDTO> listaDTOs) {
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
					"ID da Disciplina",
					"Nome da Disciplina",
					"Sigla da Disciplina",
					"Número da Disciplina",
					"Quantidade de créditos",
					"Data de início",
					"Data de fim",
					"Indicadora de disciplina obrigatória",
					"Código do Curso",
					"Nome do Curso",
					"Nível do Curso",
					"Carga Horária",
					"Área de Concentração");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioDisciplinaConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdDisciplina(),
					registro.getNomeDisciplina(),
					registro.getSiglaDisciplina(),
					registro.getNumeroDisciplina(),
					registro.getQuantidadeCreditos(),
					registro.getDataInicio(),
					registro.getDataFim(),
					registro.getObrigatoria(),
					registro.getCodigoCurso(),
					registro.getNomeCurso(),
					registro.getNivelCurso(),
					registro.getCargaHoraria(),
					registro.getAreaConcentracao());
					
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_DISCIPLINAS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeDisciplinas(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
