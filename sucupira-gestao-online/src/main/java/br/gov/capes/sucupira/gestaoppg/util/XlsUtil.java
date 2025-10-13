package br.gov.capes.sucupira.gestaoppg.util;

import java.io.IOException;
import java.util.Collection;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Utilitário de geração de XLS
 * @author Jusabe Samuel
 */
public class XlsUtil {

    public static SucupiraTempFile gerarXLSFileSintetizado(Collection<String[]> listaProgramas, Collection<String[]> listaCursos) throws IOException {
        XlsReportBuilder builder = new XlsReportBuilder();

        Sheet programas = builder.createSheet("Programas");
        Sheet cursos = builder.createSheet("Cursos");
        if(ValidatorUtil.isNotEmpty(listaProgramas)) {
            int rowProgramaNum = 0;
            int qtdColunas=0;
            for (String[] linha : listaProgramas) {
            	qtdColunas = linha.length;
                Row row = programas.createRow(rowProgramaNum++);
                for (int nrColumn = 0; nrColumn < linha.length; nrColumn++) {
                    Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
                    cell.setCellValue(linha[nrColumn]);
                    if (rowProgramaNum==1) { 
	                    if (nrColumn==12) {
	                    	setComentario(cell, "Apresentação dos níveis de todos os cursos que fizeram ou fazem parte do PPG.");
	                    }else if(nrColumn==13) {
	                    	setComentario(cell, "Apresentação dos níveis dos cursos que compõem o PPG atualmente (situações: em projeto, em funcionamento e em desativação).");
	                    }
                    }
                }
            }
            for (int i=0;i<qtdColunas; i++) {
            	programas.setColumnWidth(i, 5400);
            }
        }
        
        if(ValidatorUtil.isNotEmpty(listaCursos)) {
            int rowCursoNum = 0;
            int qtdColunas=0;
            for(String[] linha : listaCursos){
            	qtdColunas = linha.length;
                Row row = cursos.createRow(rowCursoNum++);
                for(int nrColumn = 0; nrColumn < linha.length; nrColumn++){
                    Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
                    cell.setCellValue(linha[nrColumn]);
                    
                    if (rowCursoNum==1) {
	                    if (nrColumn==12) {
	                    	setComentario(cell, "Apresentação dos níveis de todos os cursos que fizeram ou fazem parte do PPG.");
	                    }else if(nrColumn==13) {
	                    	setComentario(cell, "Apresentação dos níveis dos cursos que compõem o PPG atualmente (situações: em projeto, em funcionamento e em desativação).");
	                    }
                    }
                }
            }

            for (int i=0;i<qtdColunas; i++) {
            	cursos.setColumnWidth(i, 5400);
            }
        }
        return builder.finish();
    }
    
    private static void setComentario(Cell cell, String txtComentario) {
        Drawing drawing = cell.getSheet().createDrawingPatriarch();
        CreationHelper factory = cell.getSheet().getWorkbook().getCreationHelper();
        ClientAnchor anchor = factory.createClientAnchor();
        anchor.setCol1(cell.getColumnIndex());
        anchor.setCol2(cell.getColumnIndex() + 3);
        anchor.setRow1(cell.getRowIndex());
        anchor.setRow2(cell.getRowIndex() + 3);
        anchor.setDx1(20000);
        anchor.setDx2(20000);
        anchor.setDy1(10000);
        anchor.setDy2(10000);
        
        Comment comment = drawing.createCellComment(anchor);
        RichTextString str = factory.createRichTextString(txtComentario);
        comment.setString(str);
        comment.setAuthor("Apache POI");
        cell.setCellComment(comment);
    }
}
