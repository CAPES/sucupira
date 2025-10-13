package br.gov.capes.arq.report.xls;

import java.io.IOException;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;

/**
 * Interface que declara os métodos necessários para o builder de relatórios em XLS
 * @author jusabe
 *
 */
public interface IXlsReportBuilder {

	/**
	 * Addiciona um relatório ao builder
	 * Desenhado para acoplar e criar um relatório com vários subrelatórios
	 * @param sheetName
	 * @param relatorio
	 */
	public <T extends AbstractXlsReportBuilder<?>> void addReport(String sheetName, T relatorio);
	
	/**
	 * Cria uma nova folha no relatório e retorna a mesma
	 * @param sheetName
	 * @return
	 */
	public <T extends AbstractXlsReportBuilder<?>> Sheet createSheet(String sheetName);
	
	/**
	 * Finaliza o relatório e retorna o arquivo gerado
	 * @return
	 * @throws IOException 
	 */
	public SucupiraTempFile finish() throws IOException;

	/**
	 * Cria um relatório a partir de uma planilha passada como parametro
	 * @param sheet
	 * @param relatorio
	 */
	public <T extends AbstractXlsReportBuilder<?>> void addReport(Sheet sheet, T relatorio);
	
}
