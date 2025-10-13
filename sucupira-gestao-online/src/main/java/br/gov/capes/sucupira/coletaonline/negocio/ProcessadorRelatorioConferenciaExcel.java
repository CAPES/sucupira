package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

public abstract class ProcessadorRelatorioConferenciaExcel extends ProcessadorSucupira {

	/**
	 * Retorna os nomes dos relatórios em excel disponibilizados pela classe.
	 * A quantidade de nomes definirá a quantidade de processos a serem executados.
	 * 
	 * @return Nomes dos relatórios
	 */
	public abstract List<String> getNomesDosRelatoriosEmExcel();
	
	/**
	 * Preenche uma planilha passada como parâmetro. O nome da planilha será
	 * utilizado para identificar o relatório a ser preenchido.
	 * 
	 * @param builder
	 * @param planilha
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @return registros
	 */
	public abstract Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma);
	
}
