package br.gov.capes.arq.util;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.xls.XlsReportBuilder;

/**
 * Utilitário de geração de XLS
 * @author Jusabe Samuel
 */
public class XlsUtil {

	/**
	 * Gera um arquivo XLS 
	 * @param linhas
	 * @return
	 * @throws IOException
	 */
	public static SucupiraTempFile gerarXLSFile(Collection<String[]> linhas) throws IOException {
		return gerarXLSFile(linhas, "sheet");
	}
	
	/**
	 * Gerar um arquivo xls com um sheetName passado
	 * @param linhas
	 * @param sheetName
	 * @return
	 * @throws IOException
	 */
	public static SucupiraTempFile gerarXLSFile(Collection<String[]> linhas, String sheetName) throws IOException {
		if(ValidatorUtil.isNotEmpty(linhas)){
			
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet sheet = builder.createSheet(sheetName);
			int rowNum = 0;
			for(String[] linha : linhas){
				Row row = sheet.createRow(rowNum++);
				for(int nrColumn = 0; nrColumn < linha.length; nrColumn++){
					Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
					cell.setCellValue(linha[nrColumn]);
				}
				
			}
			
			return builder.finish();
			
		}
		
		return null;
	}
	
	/**
	 * Gerar um arquivo xls com uma lista de  sheetName passado como parâmetro.
	 * @param linhas
	 * @param sheetName
	 * @return
	 * @throws IOException
	 */
	public static SucupiraTempFile gerarXLSFileMultiAbas(Map<String, Collection<String[]>> sheetsData) throws IOException {
		if(ValidatorUtil.isNotEmpty(sheetsData)){
			
			XlsReportBuilder builder = new XlsReportBuilder();
			
			for (Map.Entry<String, Collection<String[]>> entry : sheetsData.entrySet()) {
				String sheetName = entry.getKey();
	            Collection<String[]> linhas = entry.getValue();
	            
	            //String uniqueSheetName = getUniqueSheetName(builder,sheetName);
	            // Cria a aba (sheet) com o nome correspondente
	            Sheet sheet = builder.createSheet(sheetName);
	            int rowNum = 0;

	            // Popula as linhas da aba
	            for (String[] linha : linhas) {
	                Row row = sheet.createRow(rowNum++);
	                for (int nrColumn = 0; nrColumn < linha.length; nrColumn++) {
	                    Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
	                    cell.setCellValue(linha[nrColumn]);
	                }
	            }
	        }
			 // Finaliza e retorna o arquivo Excel
			return builder.finish();
			
		}
		
		return null;
	}
	
}
