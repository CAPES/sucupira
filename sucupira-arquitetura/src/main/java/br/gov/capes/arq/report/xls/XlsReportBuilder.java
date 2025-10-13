package br.gov.capes.arq.report.xls;

import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;

/**
 * Responsável por criar e montar relatórios em XLS
 * 
 * @author Jusabe Samuel
 *
 */
public class XlsReportBuilder implements IXlsReportBuilder {

	/** Variável responsável por montar o relatório */
	private SXSSFWorkbook workbook;
	
	/** Número de linhas para o Stream fazer o flush para o disco */
	private static final int MAX_ROWS_PER_WINDOW = 1000;
	
	public XlsReportBuilder(){
		workbook = new SXSSFWorkbook(MAX_ROWS_PER_WINDOW);
		workbook.setCompressTempFiles(true);
	}

	@Override
	public <T extends AbstractXlsReportBuilder<?>> void addReport(String sheetName, T relatorio) {
		Sheet sheet = workbook.createSheet(sheetName);
		relatorio.setSheet(sheet);
		relatorio.selfBuild();
	}
	
	@Override
	public <T extends AbstractXlsReportBuilder<?>> void addReport(Sheet sheet, T relatorio) {
		relatorio.setSheet(sheet);
		relatorio.selfBuild();
	}
	
	@Override
	public <T extends AbstractXlsReportBuilder<?>> Sheet createSheet(String sheetName) {
		return workbook.createSheet(sheetName);
	}

	@Override
	public SucupiraTempFile finish() throws IOException {
		SucupiraTempFile arquivo = new SucupiraTempFile();
		
		FileOutputStream out = null;
		try{
			out = new FileOutputStream(arquivo);
			workbook.write(out);
		} finally{
			try {
				out.close();
				workbook.dispose();
				workbook.getXSSFWorkbook().getPackage().close();				
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return arquivo;
	}

}
