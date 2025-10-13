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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioTurmaConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTurmaConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfTurma extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_TURMAS = "Turmas";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_TURMAS
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, NegocioException, InterruptedException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_TURMAS);
			preencherPlanilhaDoRelatorioDeConferenciaDeTurmas(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeTurmas(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioTurmaConferenciaDTO> registros = getDao(RelatorioTurmaConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new TurmaConferenciaXlsReportBuilder(registros));	
	}
	
	private class TurmaConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioTurmaConferenciaDTO>{

		List<RegistroRelatorioTurmaConferenciaDTO> listaDTOs;
		
		public TurmaConferenciaXlsReportBuilder(List<RegistroRelatorioTurmaConferenciaDTO> listaDTOs) {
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
					"Identificador da Turma",
					"Nome da Turma",
					"Período/Ano",
					"ID da Disciplina",
					"Nome da Disciplina",
					"Quantidade de créditos",
					"Carga horária total",
					"Código do curso",
					"Nome do curso",
					"Nível do curso",
					"ID pessoa do responsável",
					"Nome do responsável",
					"Categoria do responsável",
					"Indicador de responsável principal",
					"Carga horária do docente");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioTurmaConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdTurma(),
					registro.getNomeTurma(),
					registro.getPeriodoAno(),
					registro.getIdDisciplina(),
					registro.getNomeDisciplina(),
					registro.getQuantidadeCreditos(),
					registro.getCargaHorariaTotal(),
					registro.getCodigoCurso(),
					registro.getNomeCurso(),
					registro.getNivelCurso(),
					registro.getIdPessoaResponsavel(),
					registro.getNomePessoaResponsavel(),
					registro.getTipoResponsavel(),
					registro.getIndicadorResponsavel(),
					registro.getCargaHorariaDocente());
					
		}
		
	}

	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_TURMAS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeTurmas(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
