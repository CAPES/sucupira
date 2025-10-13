package br.gov.capes.sucupira.classificacao_producao.helper;

import java.io.IOException;
import java.util.Collection;

import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.xls.XlsReportBuilder;

@Named
public class RelatorioFichaAvalicaoDestaqueHelper {
	
	private XlsReportBuilder builder = new XlsReportBuilder();

	public void gerarXls(Collection<String[]> linhas, String sheetName) throws IOException {
				
		Sheet sheet = builder.createSheet(sheetName);
		int rowNum = 0;
		for(String[] linha : linhas) {
			Row row = sheet.createRow(rowNum++);
			for(int nrColumn = 0; nrColumn < linha.length; nrColumn++){
				Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
				cell.setCellValue(linha[nrColumn]);
			}
		}
	}
	
	public SucupiraTempFile finish() throws IOException {
		return builder.finish();
	}
}
