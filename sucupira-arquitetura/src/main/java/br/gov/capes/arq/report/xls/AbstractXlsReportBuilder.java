package br.gov.capes.arq.report.xls;

import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Classe abstrata que serve de base para os builders de relatórios em XLS
 * @author Jusabe Samuel
 *
 */
public abstract class AbstractXlsReportBuilder<T> {

	/** A folha do excel a ser trabalhada */
	private Sheet sheet;

	/** Número de linhas */
	private int nrSheetLines;
	
	/** Parametros para a geração dos relatórios */
	private ParametrosRelatorio parametros;
	
	public abstract void buildHeader();
	
	public abstract void buildBody(ParametrosRelatorio parametros);
	
	public abstract void buildRow(T obj);
	
	/**
	 * Método sem implementação
	 * Caso seja preciso implementar, a subclass precisa fazer Override 
	 */
	public void buildFooter(){
		
	}
	
	public void resetContadorLinhas(){
		nrSheetLines = sheet.getLastRowNum();
	}
	
	public void selfBuild(){
		resetContadorLinhas();
		
		buildHeader();
		
		buildBody(parametros);
		
		buildFooter();
	}
	
	public void buildRows(List<T> rows) {
		if(isNotEmpty(rows)){
			for(T r : rows)
				buildRow(r);
		}
	}
	
	public void addRow(Object... values){
		if(isNotEmpty(values)){
			Row row = sheet.createRow(nrSheetLines++);
			for(int nrColumn = 0; nrColumn < values.length; nrColumn++)
				row.createCell(nrColumn).setCellValue(getValue(values[nrColumn]));
		}
	}
	
	/**
	 * Método similar ao addRow, com a diferença que salva como long os campos que forem long
	 * @param values
	 */
	public void addRowComLong(Object... values){
		if(isNotEmpty(values)){
			Row row = sheet.createRow(nrSheetLines++);
			for(int nrColumn = 0; nrColumn < values.length; nrColumn++) {
				if (values[nrColumn] instanceof Long)
					row.createCell(nrColumn).setCellValue((Long) values[nrColumn]);
				else
					row.createCell(nrColumn).setCellValue(getValue(values[nrColumn]));
			}
		}
	}
	
	public void addRow(List<Object> values){
		if(isNotEmpty(values)){
			Row row = sheet.createRow(nrSheetLines++);
			for(int nrColumn = 0; nrColumn < values.size(); nrColumn++) {
				Object obj = values.get(nrColumn);
				if (obj instanceof RichTextString) {
					row.createCell(nrColumn).setCellValue((RichTextString) obj);
				} else {					
					row.createCell(nrColumn).setCellValue(getValue(values.get(nrColumn)));
				}
			}
		}
	}
	
	public void addCustomHeader(CabecalhoTabela[] cabecalho){
		
		int maxAltura = 0;
		for(int i = 0 ; i < cabecalho.length ; i++){
			int altura = cabecalho[i].altura();
			if (altura > maxAltura)
				maxAltura = altura;
		}

		for (int i = maxAltura ; i > 0 ; i--)
			sheet.createRow(nrSheetLines++);
		
		construirCabecalho(cabecalho,nrSheetLines-maxAltura, 0, nrSheetLines);
	}
	
	private void construirCabecalho(CabecalhoTabela[] nos, int linhaInicial, int colunaInicial, int maxLinhas){
		
		Row row = sheet.getRow(linhaInicial);
		for (int i = 0 ; i < nos.length ; i++){
			row.createCell(colunaInicial).setCellValue(getValue(nos[i].getRaiz()));
			
			if(nos[i].getFilhos() != null){
				sheet.addMergedRegion(new CellRangeAddress(linhaInicial,linhaInicial,colunaInicial,colunaInicial+nos[i].largura()-1));
				construirCabecalho(nos[i].getFilhos(), linhaInicial+1, colunaInicial, maxLinhas);
			} else {
				sheet.addMergedRegion(new CellRangeAddress(linhaInicial,maxLinhas-1,colunaInicial,colunaInicial));
			}
			
			colunaInicial = colunaInicial+nos[i].largura();
		}
	}
	
	public String getValue(Object value){
		String retorno = "";
		
		if(value != null){
			if(value instanceof String){
				if(ValidatorUtil.isNotEmpty(value))
					retorno = value.toString();
			}else if(value instanceof Date){
				retorno = StringUtil.formataData(((Date)value));
			}else if(value instanceof Boolean){
				retorno = ((Boolean) value) ? "Sim" : "Não";
			}else
				retorno = value.toString();
		}
		
		return retorno;
	}
	
	public PaginacaoListagem criarPaginacao(){
		PaginacaoListagem paginacao = new PaginacaoListagem(1);
		paginacao.setQuantidadeRegistrosPagina(1000);
		return paginacao;
	}
	
	public static final boolean isEmpty(Object o){
		return ValidatorUtil.isEmpty(o);
	}
	
	public static final boolean isNotEmpty(Object o){
		return ValidatorUtil.isNotEmpty(o);
	}

	public Sheet getSheet() {
		return sheet;
	}

	public void setSheet(Sheet sheet) {
		this.sheet = sheet;
	}

	public ParametrosRelatorio getParametros() {
		return parametros;
	}

	public void setParametros(ParametrosRelatorio parametros) {
		this.parametros = parametros;
	}

}
