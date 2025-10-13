package br.gov.capes.sucupira.qualis.relatorio;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class RelatorioBaseVeiculoXLS {
	
	private static final long COMISSAO = 1;
	
	private static final long COORDENADOR = 2;
	
	private static final long DAV = 3;
	
	private static final long PUBLICO = 4;
	
	private static final int COLUNA_ID_VEICULO = 0;
	
	private static final int COLUNA_ISSN = 1;
	
	private static final int COLUNA_ISSN_L = 2;
	
	private static final int COLUNA_VEICULO = 3;
	
	private static final int COLUNA_ESTRATO = 4;
	
	private static final int COLUNA_PERIODICO = 5;
	
	private static final long TODOS_VEICULOS_POR_AREA = 5;
	
	private static final String NOME_SHEET = "Veiculos";
	
	private static final String XLS_PASSWORD = "testeSucupiraXls";
	
	private static final int TAMANHO_COLUNA_ISSN = 3000;
	
	private static final int TAMANHO_COLUNA_TITULO = 13000;
	
	private DadosRelatorioBaseVeiculo conteudo;
	
	private HSSFWorkbook workbook;
	
	private XSSFWorkbook workbookXlsx;
	
	private List<String> indices;
	
	private int countLinha;
	
	private long papel; 
	
	public RelatorioBaseVeiculoXLS(DadosRelatorioBaseVeiculo conteudo){
		reset();
		this.conteudo = conteudo;
	}
	
	private void reset(){
		conteudo = new DadosRelatorioBaseVeiculo();
		workbook = new HSSFWorkbook();
		indices = new ArrayList<String>();
		countLinha = 0;
		papel = 0;
	}
	
	public SucupiraTempFile gerarDav() throws Exception {
		papel = DAV;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaVeiculos();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarComissao() throws Exception {
		papel = COMISSAO;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaVeiculos();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarCoordenador() throws Exception {
		papel = COORDENADOR;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaVeiculos();
		
		return geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarPortalPublico() throws Exception {
		papel = PUBLICO;
		
		createRelatorio();
		
		createCabecalho();
		
		createTabelaVeiculos();
		
		return geraArquivoRelatorio();
	}
	
	private void createRelatorio(){
		workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet(NOME_SHEET);
//		sheet.protectSheet(XLS_PASSWORD);
		sheet.autoSizeColumn(0);
		sheet.autoSizeColumn(1);
	}
	
	private Row createLinha(){
		return workbook.getSheet(NOME_SHEET).createRow(countLinha++);
	}
	
	private Row createLinhaXlsx(){
		return workbookXlsx.getSheet(NOME_SHEET).createRow(countLinha++);
	}
	
	private void createCabecalho(){
		Row row1 = createLinha();
		row1.createCell(0).setCellValue("Dados da Classificação de Veículos de Publicação");
		row1.getCell(0).setCellStyle(getCellStyleFontBold((short)300));
		row1.getCell(0).getSheet().autoSizeColumn(0,true);
		
		if(isPortalPublico()){
			Row row2 = createLinha();
			row2.createCell(0).setCellValue("Área de avaliação:");
			row2.getCell(0).setCellStyle(getCellStyleFontBold(null));
			row2.getCell(0).getSheet().autoSizeColumn(0,true);
			row2.createCell(1).setCellValue(getConteudo().getArea().getNome());
			row2.getCell(1).getSheet().autoSizeColumn(1);
			
			Row row3 = createLinha();
			row3.createCell(0).setCellValue("Coordenador de área:");
			row3.getCell(0).setCellStyle(getCellStyleFontBold(null));
			row3.getCell(0).getSheet().autoSizeColumn(0,true);
			row3.createCell(1).setCellValue(getConteudo().getArea().getCoordenador().getNmPessoa());
			row3.getCell(1).getSheet().autoSizeColumn(1);
			
			Row row4 = createLinha();
			row4.createCell(0).setCellValue("Tipo de Produção:");
			row4.getCell(0).setCellStyle(getCellStyleFontBold(null));
			row4.getCell(0).getSheet().autoSizeColumn(0);
			row4.createCell(2).setCellValue(getConteudo().getSubtipoProducao().getNome());
			row4.getCell(2).getSheet().autoSizeColumn(1);
		}
		
		createLinha();
	}
	
	private void createTabelaVeiculos(){
		Row headerIndices = createLinha();
		
		Map<String,Integer> mapaIndice = new HashMap<String,Integer>();
		
		if(!isPortalPublico())
			getIndicesVeiculos();

		int headerNum = 0;
		for(String i : getIndicesTabela()){
			headerIndices.createCell(headerNum).setCellValue(i);
			headerIndices.getCell(headerNum).setCellStyle(getCellStyleFontBold(null));
			
			if(headerNum > COLUNA_VEICULO)
				workbook.getSheet(NOME_SHEET).autoSizeColumn(headerNum);
			else if(headerNum == COLUNA_ISSN || headerNum == COLUNA_ISSN_L || headerNum == COLUNA_ID_VEICULO)
				workbook.getSheet(NOME_SHEET).setColumnWidth(headerNum, TAMANHO_COLUNA_ISSN);
			else if(headerNum == COLUNA_VEICULO)
				workbook.getSheet(NOME_SHEET).setColumnWidth(headerNum, TAMANHO_COLUNA_TITULO);
			
			mapaIndice.put(i, headerNum);
			headerNum++;
		}
		
		CellStyle unlocked = getCellStyleUnlocked();
		CellStyle center = getCellStyleCenterFontBold();
//		CellStyle invisible = getCellStyleInvisible();
		
		for(VeiculoPublicacao v : getConteudo().getVeiculos()) {
			Row row = createLinha();
			
			row.createCell(COLUNA_ID_VEICULO).setCellValue(v.getId());
//			row.getCell(COLUNA_ID_VEICULO).setCellStyle(invisible);
			
			if(ValidatorUtil.isNotEmpty(v.getIdentificador()))
				row.createCell(COLUNA_ISSN).setCellValue(v.getIdentificador().getCodigo());
			else
				row.createCell(COLUNA_ISSN).setCellValue("");
			
			if(ValidatorUtil.isNotEmpty(v.getIdentificadorL()))
				row.createCell(COLUNA_ISSN_L).setCellValue(v.getIdentificadorL().getCodigo());
			else
				row.createCell(COLUNA_ISSN_L).setCellValue("");
				
			row.createCell(COLUNA_VEICULO).setCellValue(v.getTitulo());
			
			Estrato estrato = getEstrato(v);
			
			if(ValidatorUtil.isEmpty(estrato))
				row.createCell(COLUNA_ESTRATO).setCellValue("");
			else
				row.createCell(COLUNA_ESTRATO).setCellValue(estrato.getSigla());
			
			if(isComissao()){
				if(v.getSugestao().getClassificacao().isPeriodico())
					row.createCell(COLUNA_PERIODICO).setCellValue("SIM");
				else
					row.createCell(COLUNA_PERIODICO).setCellValue("NÃO");
			}else if(isCoordenador()){
				if(v.getClassificacao().isPeriodico())
					row.createCell(COLUNA_PERIODICO).setCellValue("SIM");
				else
					row.createCell(COLUNA_PERIODICO).setCellValue("NÃO");
			}
			
			row.getCell(COLUNA_ESTRATO).setCellStyle(unlocked);
			
			if(isComissao() || isCoordenador())
				row.getCell(COLUNA_PERIODICO).setCellStyle(unlocked);
				
			if(ValidatorUtil.isNotEmpty(getConteudo().getVeiculosBase()) && !isPortalPublico()){
				if(getConteudo().getVeiculosBase().containsKey(v)){
					for(BaseIndexadora b : getConteudo().getVeiculosBase().get(v)){
						if(mapaIndice.containsKey(b.getNome())){
							if(mapaIndice.containsKey(b.getNome())){
								int j = mapaIndice.get(b.getNome());
								
								String valorCelula = " X ";
								if(b.getId() == BaseIndexadora.JCR
									|| b.getId() == BaseIndexadora.SCImago
									|| b.getId() == BaseIndexadora.CITES_PER_DOC 
									|| b.getId() == BaseIndexadora.INDICE_H 
									|| b.getId() == BaseIndexadora.JCR_5_YEAR) {
									valorCelula = !ValidatorUtil.isEmpty(b.getValor()) ? b.getValor() : " - ";
								}
								
								row.createCell(j).setCellValue(valorCelula);
								row.getCell(j).setCellStyle(center);
							}
						}
					}
				}
			}
		}
	}
	
	private Estrato getEstrato(VeiculoPublicacao v){
		Estrato estrato = null;
		
		if(isCoordenador() || isPortalPublico()){
			if(ValidatorUtil.isEmpty(v.getClassificacao().getEstrato()))
				estrato = new Estrato();
			else
				estrato = v.getClassificacao().getEstrato();
		}
		else if(isComissao()){
			if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()))
				estrato = new Estrato();
			else
				estrato = v.getSugestao().getEstrato();
		}
		else if(isDav() || isTodosVeiculosPorArea()){
			if(ValidatorUtil.isEmpty(v.getUltimaClassificacao().getEstrato()))
				estrato = new Estrato();
			else
				estrato = v.getUltimaClassificacao().getEstrato();
		}
		
		return estrato;
	}
	
	private void getIndicesVeiculos(){
		if( ! ValidatorUtil.isEmpty(getConteudo().getVeiculosBase())) {
			for(VeiculoPublicacao v : getConteudo().getVeiculos()){
				List<BaseIndexadora> bases = getConteudo().getVeiculosBase().get(v);
				
				if(ValidatorUtil.isNotEmpty(bases)){
					for(BaseIndexadora b : bases){
						if(!indices.contains(b.getNome()))
							indices.add(b.getNome());
					}
				}
			}
		}
		
		Collections.sort(indices);
	}
	
	private String[] getIndicesTabela(){
		List<String> indices = new ArrayList<String>();
		
		indices.add(COLUNA_ID_VEICULO, "ID_VEICULO");
		indices.add(COLUNA_ISSN, "ISSN");
		indices.add(COLUNA_ISSN_L, "ISSN-L");
		indices.add(COLUNA_VEICULO, "Veículo");
		indices.add(COLUNA_ESTRATO, "Estrato");
		
		if(isTodosVeiculosPorArea())
			indices.add("Área de Avaliação");
		else
			indices.add(COLUNA_PERIODICO, "Periódico?");	
		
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
	
	public void gerarTodasClassificacoesPortalPublico(List<ClassificacaoVeiculo> classificacoes) throws Exception {
		createRelatorio();
		
		Row headerIndices = createLinha();
		
		Map<String,Integer> mapaIndice = new HashMap<String,Integer>();
		
		List<String> indices = new ArrayList<String>();
		indices.add("ISSN");
		indices.add("Veículo");
		indices.add("Área de Avaliação");
		indices.add("Estrato");

		int headerNum = 0;
		for(String i :indices){
			workbook.getSheet(NOME_SHEET).autoSizeColumn(headerNum);
			headerIndices.createCell(headerNum).setCellValue(i);
			headerIndices.getCell(headerNum).setCellStyle(getCellStyleFontBold(null));
			
			mapaIndice.put(i, headerNum);
			headerNum++;
		}
		
		CellStyle unlocked = getCellStyleUnlocked();
		
		for(ClassificacaoVeiculo c : classificacoes) {
			Row row = createLinha();
			row.createCell(0).setCellValue(c.getVeiculo().getIdentificador().getCodigo());
			row.createCell(1).setCellValue(c.getVeiculo().getTitulo());
			row.createCell(2).setCellValue(c.getFaseEvento().getArea().getNome());
			
			if(ValidatorUtil.isEmpty(c.getEstrato()))
				row.createCell(COLUNA_ESTRATO).setCellValue("");
			else
				row.createCell(COLUNA_ESTRATO).setCellValue(c.getEstrato().getSigla());
			
			row.getCell(COLUNA_ESTRATO).setCellStyle(unlocked);
		}
		
		geraArquivoRelatorio();
	}
	
	public SucupiraTempFile gerarTodosVeiculosPorArea() throws Exception {
		papel = TODOS_VEICULOS_POR_AREA;
		
		workbookXlsx = new XSSFWorkbook();
		XSSFSheet sheet = workbookXlsx.createSheet(NOME_SHEET);
		sheet.autoSizeColumn(0);
		sheet.autoSizeColumn(1);
		
		Row headerIndices = createLinhaXlsx();
		
		Map<String,Integer> mapaIndice = new HashMap<String,Integer>();
		
		getIndicesVeiculos();

		int headerNum = 0;
		for(String i : getIndicesTabela()){headerIndices.createCell(headerNum).setCellValue(i);
			headerIndices.getCell(headerNum).setCellStyle(getCellStyleFontBoldXlsx(null));
			
			mapaIndice.put(i, headerNum);
			headerNum++;
		}
		
		CellStyle center = getCellStyleCenterFontBoldXlsx();
		
		int i = getConteudo().getVeiculos().size();
		for(VeiculoPublicacao v : getConteudo().getVeiculos()) {
			System.out.println(i--);
			
			Row row = createLinhaXlsx();
			row.createCell(COLUNA_ISSN).setCellValue(v.getIdentificador().getCodigo());
			row.createCell(1).setCellValue(v.getTitulo());
			row.createCell(2).setCellValue(v.getArea().getNome());
			
			Estrato estrato = getEstrato(v);
			
			if(ValidatorUtil.isEmpty(estrato))
				row.createCell(COLUNA_ESTRATO).setCellValue("");
			else
				row.createCell(COLUNA_ESTRATO).setCellValue(estrato.getSigla());
				
			if(ValidatorUtil.isNotEmpty(getConteudo().getVeiculosBase()) && !isPortalPublico()){
				if(getConteudo().getVeiculosBase().containsKey(v)){
					for(BaseIndexadora b : getConteudo().getVeiculosBase().get(v)){
						if(mapaIndice.containsKey(b.getNome())){
							if(b.getNome().equals("JCR")){
								row.createCell(4).setCellValue(" X ");
								row.createCell(5).setCellValue(!ValidatorUtil.isEmpty(b.getValor()) ? b.getValor() : " - ");
							}
							else if(b.getNome().equals("SCImago"))
								row.createCell(6).setCellValue(!ValidatorUtil.isEmpty(b.getValor()) ? b.getValor() : " - ");
							else if(mapaIndice.containsKey(b.getNome())){
								int j = mapaIndice.get(b.getNome());
								row.createCell(j).setCellValue(" X ");
								row.getCell(j).setCellStyle(center);
							}
						}
					}
				}
			}
		}
		
		SucupiraTempFile tempFile = new SucupiraTempFile("TODOS_VEICULOS_POR_AREA", "xlsx");
		try(FileOutputStream out = new FileOutputStream(tempFile)) {
			workbookXlsx.write(out);
		}
		
		System.out.println("Geração do Relatório Concluída.");
		
		return tempFile;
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
	
	private CellStyle getCellStyleFontBoldXlsx(Short tamanhoFonte) {
		CellStyle style = workbookXlsx.createCellStyle();
        XSSFFont font = workbookXlsx.createFont();
        
        if(tamanhoFonte != null)
        	font.setFontHeight(tamanhoFonte);
        
        font.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        style.setFont(font);
        
        return style;
	}
	
	private CellStyle getCellStyleUnlocked(){
		CellStyle block = workbook.createCellStyle();
		block.setLocked(false);
		block.setAlignment(CellStyle.ALIGN_CENTER);
		return block;
	}
	
	private CellStyle getCellStyleCenterFontBold(){
		CellStyle style = workbook.createCellStyle();

		style.setAlignment(CellStyle.ALIGN_CENTER);

		HSSFFont font = workbook.createFont();
		font.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);

		style.setFont(font);
	        
		return style;
	}
	
	private CellStyle getCellStyleCenterFontBoldXlsx(){
		CellStyle style = workbookXlsx.createCellStyle();

		style.setAlignment(CellStyle.ALIGN_CENTER);

		XSSFFont font = workbookXlsx.createFont();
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

	private DadosRelatorioBaseVeiculo getConteudo() {
		return conteudo;
	}

	public void setConteudo(DadosRelatorioBaseVeiculo conteudo) {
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
	
	private boolean isTodosVeiculosPorArea(){
		return papel == TODOS_VEICULOS_POR_AREA;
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