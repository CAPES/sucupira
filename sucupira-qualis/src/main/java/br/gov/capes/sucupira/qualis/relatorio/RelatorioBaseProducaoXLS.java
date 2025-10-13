package br.gov.capes.sucupira.qualis.relatorio;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFFont;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;

/**
 * 
 *
 * @author Igor Linnik
 *
 */
public class RelatorioBaseProducaoXLS {
	
	private static final long COMISSAO = 1;
	
	private static final long COORDENADOR = 2;
	
	private static final long DAV = 3;
	
	private static final long PUBLICO = 4;
	
	private static final String NOME_SHEET = "Producoes";
	
	private static final String XLS_PASSWORD = "testeSucupiraXls";
	
	private static final int TAMANHO_COLUNA_TITULO = 20000;
	
	private static final int COLUNA_NOME = 0;
	
	private static final int COLUNA_AUTORES = 1;
	
	private static final int COLUNA_DATA = 2;
	
	private static final int COLUNA_SUBTIPO = 3;
	
	private static final int COLUNA_ESTRATO = 4;
	
	private DadosRelatorioBaseProducao conteudo;
	
	private HSSFWorkbook workbook;
	
	private List<String> indices;
	
	private int countLinha;
	
	private long papel; 
	
	public RelatorioBaseProducaoXLS(DadosRelatorioBaseProducao conteudo){
		reset();
		this.conteudo = conteudo;
	}
	
	private void reset(){
		conteudo = new DadosRelatorioBaseProducao();
		workbook = new HSSFWorkbook();
		indices = new ArrayList<String>();
		countLinha = 0;
		papel = 0;
	}
	
	public SucupiraTempFile gerarDav() throws Exception {
		papel = DAV;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaProducoes();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarComissao() throws Exception {
		papel = COMISSAO;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaProducoes();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarCoordenador() throws Exception {
		papel = COORDENADOR;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaProducoes();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarPortalPublico() throws Exception {
		papel = PUBLICO;
		
		createRelatorio();
		
		createTabelaProducoes();
		
		return geraArquivoRelatorio();
	}
	
	private void createRelatorio(){
		workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet(NOME_SHEET);
		sheet.protectSheet(XLS_PASSWORD);
	}
	
	private Row createLinha(){
		return workbook.getSheet(NOME_SHEET).createRow(countLinha++);
	}
	
	private void createCabecalho(){
		Row row1 = createLinha();
		row1.createCell(0).setCellValue("Dados da Indicação de Classificação de Produções");
		row1.getCell(0).setCellStyle(getCellStyleFontBold((short)300));
		row1.getCell(0).getSheet().autoSizeColumn(0);
		
		if(isPortalPublico()){
			Row row2 = createLinha();
			row2.createCell(0).setCellValue("Área de avaliação:");
			row2.getCell(0).setCellStyle(getCellStyleFontBold(null));
			row2.createCell(1).setCellValue(getConteudo().getArea().getNome());
			row2.getCell(0).getSheet().autoSizeColumn(0);
			row2.getCell(1).getSheet().autoSizeColumn(1);
			
			Row row3 = createLinha();
			row3.createCell(0).setCellValue("Coordenador de área:");
			row3.getCell(0).setCellStyle(getCellStyleFontBold(null));
			row3.createCell(1).setCellValue(getConteudo().getArea().getCoordenador().getNmPessoa());
			row3.getCell(0).getSheet().autoSizeColumn(0);
			row3.getCell(1).getSheet().autoSizeColumn(1);
		}
		
		createLinha();
	}
	
	private void createTabelaProducoes(){
		Row headerIndices = createLinha();
		
		Map<String,Integer> mapaIndice = new HashMap<String,Integer>();		

		int headerNum = 0;
		for(String i : getIndicesTabela()){
			headerIndices.createCell(headerNum).setCellValue(i);			  
	        headerIndices.getCell(headerNum).setCellStyle(getCellStyleFontBold(null));
	        
	        if(headerNum == 0 || headerNum == 1)
				workbook.getSheet(NOME_SHEET).setColumnWidth(headerNum, TAMANHO_COLUNA_TITULO);
			else if(headerNum > 2)
				workbook.getSheet(NOME_SHEET).autoSizeColumn(headerNum);
	        
			mapaIndice.put(i, headerNum);
			headerNum++;
		}
		
		CellStyle unlocked = getCellStyleUnlocked();
		CellStyle invisible = getCellStyleInvisible();
		
		for(AddProducao p : getConteudo().getProducoes()) {
			Row row = createLinha();			
			row.createCell(COLUNA_NOME).setCellValue(p.getNome());
			
			row.createCell(100).setCellValue(p.getId());
			row.getCell(100).setCellStyle(invisible);
			
			String autores = new String();
			if(ValidatorUtil.isNotEmpty(p.getAutores())){				
				int i = 1;
				for(AddAutorProducao a: p.getAutores()){
					autores += a.getNome();
					if(i!= p.getAutores().size()){
						autores += ", ";
					}
					i++;
				}
				
				row.createCell(COLUNA_AUTORES).setCellValue(autores);
			}else {			
				row.createCell(COLUNA_AUTORES).setCellValue("");
			}
			
			if(ValidatorUtil.isNotEmpty(p.getDataProducao()))
				row.createCell(COLUNA_DATA).setCellValue(CalendarUtil.getAno(p.getDataProducao()));
			else 
				row.createCell(COLUNA_DATA).setCellValue("");
			
			if(ValidatorUtil.isNotEmpty(p.getSubtipoProducao()))
				row.createCell(COLUNA_SUBTIPO).setCellValue(p.getSubtipoProducao());
			else 
				row.createCell(COLUNA_SUBTIPO).setCellValue("");
			
			Estrato estrato = getEstrato(p);
			
			if(ValidatorUtil.isEmpty(estrato))
				row.createCell(COLUNA_ESTRATO).setCellValue("");
			else
				row.createCell(COLUNA_ESTRATO).setCellValue(estrato.getSigla());
			
			row.getCell(COLUNA_ESTRATO).setCellStyle(unlocked);
		}
	}
	
	private Estrato getEstrato(AddProducao p){
		Estrato estrato = null;
		
		if(isCoordenador() || isPortalPublico()){
			if(ValidatorUtil.isEmpty(((ClassificacaoProducao) p.getTransientsQualis().get("classificacao")).getEstrato()))
				estrato = new Estrato();
			else
				estrato = ((ClassificacaoProducao) p.getTransientsQualis().get("classificacao")).getEstrato();
		}
		else if(isComissao()){
			if(p.getTransientsQualis().get("sugestao") == null || ((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato() == null)
				estrato = new Estrato();
			else
				estrato = ((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato();
		}
		else if(isDav()){
			if(p.getTransientsQualis().get("ultimaClassificacao") == null || ((ClassificacaoProducao)p.getTransientsQualis().get("ultimaClassificacao")).getEstrato() == null)
				estrato = new Estrato();
			else
				estrato = ((ClassificacaoProducao)p.getTransientsQualis().get("ultimaClassificacao")).getEstrato();
		}
		
		return estrato;
	}
	
	private String[] getIndicesTabela(){
		List<String> indices = new ArrayList<String>();		
		
		indices.add("Produção");
		indices.add("Autor");
		indices.add("Ano");
		indices.add("Subtipo");
		indices.add("Estrato");
		
		indices.addAll(this.indices);
		
		return Arrays.copyOf(indices.toArray(), indices.size(), String[].class);
	}
	
	private SucupiraTempFile geraArquivoRelatorio(){
		SucupiraTempFile arquivo = new SucupiraTempFile(getNomeArquivo(conteudo.getArea(), conteudo.getEvento()),".xls");
		try(FileOutputStream out = new FileOutputStream(arquivo)){
			workbook.write(out);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return arquivo;
	}
	
	public void gerarTodasClassificacoesPortalPublico(List<ClassificacaoProducao> classificacoes) throws Exception {
		createRelatorio();
		
		Row headerIndices = createLinha();
		
		Map<String,Integer> mapaIndice = new HashMap<String,Integer>();
		
		List<String> indices = new ArrayList<String>();		
		indices.add("Produção");
		indices.add("Área de Avaliação");
		indices.add("Estrato");

		int headerNum = 0;
		for(String i :indices){
			workbook.getSheet(NOME_SHEET).autoSizeColumn(headerNum);
			headerIndices.createCell(headerNum).setCellValue(i);
			
			mapaIndice.put(i, headerNum);
			headerNum++;
		}
		
		CellStyle unlocked = getCellStyleUnlocked();
		
		for(ClassificacaoProducao c : classificacoes) {
			Row row = createLinha();			
			row.createCell(1).setCellValue(c.getProducao().getNome());
			row.createCell(2).setCellValue(c.getFaseEvento().getArea().getNome());
			
			if(ValidatorUtil.isEmpty(c.getEstrato()))
				row.createCell(3).setCellValue("");
			else
				row.createCell(3).setCellValue(c.getEstrato().getSigla());
			
			row.getCell(3).setCellStyle(unlocked);
		}
		
		geraArquivoRelatorio();
	}
	
	private CellStyle getCellStyleFontBold(Short tamanhoFonte) {
		CellStyle style = workbook.createCellStyle();
        HSSFFont font = workbook.createFont();
        
        if(tamanhoFonte != null)
        	font.setFontHeight(tamanhoFonte);
        
        font.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        style.setFont(font);
        
        return style;
	}
	
	private CellStyle getCellStyleInvisible(){
		HSSFFont fonteBranca = workbook.createFont();
		fonteBranca.setColor(IndexedColors.WHITE.getIndex());
		CellStyle hidden = workbook.createCellStyle();
		hidden.setHidden(true);
		hidden.setFont(fonteBranca);
		return hidden;
	}
	
	private CellStyle getCellStyleUnlocked(){
		CellStyle block = workbook.createCellStyle();
		block.setLocked(false);
		return block;
	}

	private DadosRelatorioBaseProducao getConteudo() {
		return conteudo;
	}

	public void setConteudo(DadosRelatorioBaseProducao conteudo) {
		this.conteudo = conteudo;
	}
	
	private boolean isCoordenador(){
		return papel == COORDENADOR;
	}
	
	private boolean isComissao(){
		return papel == COMISSAO;
	}
	
	private boolean isDav(){
		return papel == DAV;
	}
	
	private boolean isPortalPublico(){
		return papel == PUBLICO;
	}
	
	private String getNomeArquivo(AreaAvaliacao area, EventoClassificacao evento) {
		String nome = new String();
		
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			nome = "classificação" + getDescricaoPapel() + area.getNome().toLowerCase().trim();
			
			nome = StringUtil.replace(nome, " ", "_");
			
			if(nome.contains("_/_"))
				nome = StringUtil.replace(nome, "_/_", "_");
			else if(nome.contains("/"))
				nome = StringUtil.replace(nome, "/", "_");
			
			nome = StringUtil.replace(nome, ":", "_");
			nome = StringUtil.remove(nome, ",");
			
			evento = BeanUtil.getBean(GenericDao.class).findByPrimaryKey(evento);
			
			nome = nome + "_" + evento.getDescricaoAnos() + "_";
			
			nome = StringUtil.normaliza(nome);
		}
		
		return nome;
	}
	
	private String getDescricaoPapel(){
		if(papel == COMISSAO)
			return "_consultor_";
		else if(papel == COORDENADOR)
			return "_coordenador_";
		else
			return "_";
	}
	
}