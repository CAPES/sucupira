package br.gov.capes.sucupira.publico.dw.relatorio;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.CampoRelatorio;
import br.gov.capes.sucupira.publico.dw.dominio.DWDNivel;
import br.gov.capes.sucupira.publico.dw.dominio.DWDObjeto;
import br.gov.capes.sucupira.publico.dw.dominio.DWDPrograma;
import br.gov.capes.sucupira.publico.dw.dominio.EntidadeRelatorio;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorRelatorioQuantitativo extends ProcessadorSucupira {
	
	public void gerarRelatorioPrograma(List<DWDPrograma> listagem, Map<Object,Map<String, Object>> quantitativos, OutputStream stream) throws IOException, IllegalAccessException, InvocationTargetException, NoSuchMethodException{
		
		Workbook workbook = new XSSFWorkbook();
		
		if (ValidatorUtil.isNotEmpty(listagem)){
			Sheet sheet = workbook.createSheet(recuperarTituloRelatorio(listagem.iterator().next().getClass()));
			
			Font fontHeader = workbook.createFont();
			fontHeader.setBoldweight(Font.BOLDWEIGHT_BOLD);
			
			CellStyle styleHeader = workbook.createCellStyle();
			styleHeader.setAlignment(CellStyle.ALIGN_CENTER);
			styleHeader.setFont(fontHeader);
			
			int i = 0;
			Row header = sheet.createRow(i++);
			header.setRowStyle(styleHeader);
			
			int j = preencherDadosCabecalho(listagem.iterator().next().getClass(), header,0);
			
			header.createCell(j++).setCellValue("ME");
			header.createCell(j++).setCellValue("DO");
			header.createCell(j++).setCellValue("MP");
			header.createCell(j++).setCellValue("DP");

			
			for (DWDPrograma programa : listagem){
				j = 0;
				
				Row row = sheet.createRow(i++);
				
				j = preencherDadosConteudo(programa, row,j);
				
				Object qntMestrado = quantitativos.get(programa.getChave()).get(DWDNivel.MESTRADO.getCodigo());
				Object qntDoutorado = quantitativos.get(programa.getChave()).get(DWDNivel.DOUTORADO.getCodigo());
				Object qntMestradoP = quantitativos.get(programa.getChave()).get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo());
				Object qntDoutoradoP = quantitativos.get(programa.getChave()).get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo());

				
				row.createCell(j++).setCellValue(ValidatorUtil.isNotEmpty(qntMestrado) ? String.valueOf(qntMestrado) : "-");
				row.createCell(j++).setCellValue(ValidatorUtil.isNotEmpty(qntDoutorado) ? String.valueOf(qntDoutorado) : "-");
				row.createCell(j++).setCellValue(ValidatorUtil.isNotEmpty(qntMestradoP) ? String.valueOf(qntMestradoP) : "-");
				row.createCell(j++).setCellValue(ValidatorUtil.isNotEmpty(qntDoutoradoP) ? String.valueOf(qntDoutoradoP) : "-");

			}
			
		}
		
		workbook.write(stream);
	}
	
	public void gerarRelatorio(List<? extends DWDObjeto> listagem, Map<Object,Map<String, Object>> quantitativosPrograma,
			Map<Object,Map<String, Object>> quantitativosCurso, OutputStream stream) throws IOException, IllegalAccessException, InvocationTargetException, NoSuchMethodException{
		
		Workbook workbook = new XSSFWorkbook();
		
		if (ValidatorUtil.isNotEmpty(listagem)){
			Sheet sheet = workbook.createSheet(recuperarTituloRelatorio(listagem.iterator().next().getClass()));
			
			Font fontHeader = workbook.createFont();
			fontHeader.setBoldweight(Font.BOLDWEIGHT_BOLD);
			
			CellStyle styleHeader = workbook.createCellStyle();
			styleHeader.setAlignment(CellStyle.ALIGN_CENTER);
			styleHeader.setFont(fontHeader);
			
			int i = 0;
			Row preHeader = sheet.createRow(i++);
			preHeader.setRowStyle(styleHeader);
			Row header = sheet.createRow(i++);
			header.setRowStyle(styleHeader);
			
			int j = preencherDadosCabecalho(listagem.iterator().next().getClass(), header,0);
			
			int k = j;
			preHeader.createCell(k).setCellValue("Total de Programas de pós-graduação");
			header.createCell(j++).setCellValue("Total");
			header.createCell(j++).setCellValue("ME");
			header.createCell(j++).setCellValue("DO");
			header.createCell(j++).setCellValue("MP");
			header.createCell(j++).setCellValue("DP");
			header.createCell(j++).setCellValue("ME/DO");
			header.createCell(j++).setCellValue("MP/DP");
			sheet.addMergedRegion(new CellRangeAddress(0, 0, k, j-1));
			
			k = j;
			preHeader.createCell(k).setCellValue("Totais de Cursos de pós-graduação");
			header.createCell(j++).setCellValue("Total");
			header.createCell(j++).setCellValue("ME");
			header.createCell(j++).setCellValue("DO");
			header.createCell(j++).setCellValue("MP");
			header.createCell(j++).setCellValue("DP");
			sheet.addMergedRegion(new CellRangeAddress(0, 0, k, j-1));
			
			Map<String, Long> mapaTotalProgramas = new HashMap<>();
			Map<String, Long> mapaTotalCursos = new HashMap<>();
			
			for (DWDObjeto obj : listagem){
				j = 0;
				
				Row row = sheet.createRow(i++);
				
				j = preencherDadosConteudo(obj, row,j);
				
				long qntMes = 0;
				long qntDou = 0;
				long qntMesP = 0;
				long qntDouP = 0;
				long qntMesDou = 0;
				long qntMesPDouP = 0;
				
				Map<String, Object> mapaNivelQuantidade = quantitativosPrograma.get(obj.getChave());
				if(mapaNivelQuantidade != null){
					Object object = mapaNivelQuantidade.get(DWDNivel.MESTRADO.getCodigo()); 
					if(object != null){
						qntMes = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.DOUTORADO.getCodigo()); 
					if(object != null){
						qntDou = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo()); 
					if(object != null){
						qntMesP = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo()); 
					if(object != null){
						qntDouP = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.MESTRADO_DOUTORADO.getCodigo()); 
					if(object != null){
						qntMesDou = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo()); 
					if(object != null){
						qntMesPDouP = ((Long) object).longValue();
					}
				}
				
				updateMapaTotaisGerais(mapaTotalProgramas, qntMes, qntDou, qntMesP, qntDouP, qntMesDou, qntMesPDouP);
						
				row.createCell(j++).setCellValue(qntMes + qntDou + qntMesP + qntDouP + qntMesDou + qntMesPDouP);
				row.createCell(j++).setCellValue(qntMes);
				row.createCell(j++).setCellValue(qntDou);
				row.createCell(j++).setCellValue(qntMesP);
				row.createCell(j++).setCellValue(qntDouP);
				row.createCell(j++).setCellValue(qntMesDou);
				row.createCell(j++).setCellValue(qntMesPDouP);

				
				long qntMestrado = 0;
				long qntDoutorado = 0;
				long qntMestradoP = 0;
				long qntDoutoradoP = 0;
				
				mapaNivelQuantidade = quantitativosCurso.get(obj.getChave());
				if(mapaNivelQuantidade != null){
					Object object = mapaNivelQuantidade.get(DWDNivel.MESTRADO.getCodigo()); 
					if(object != null){
						qntMestrado = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.DOUTORADO.getCodigo()); 
					if(object != null){
						qntDoutorado = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo()); 
					if(object != null){
						qntMestradoP = ((Long) object).longValue();
					}
					object = mapaNivelQuantidade.get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo()); 
					if(object != null){
						qntDoutoradoP = ((Long) object).longValue();
					}
				}
				
				updateMapaTotaisGerais(mapaTotalCursos, qntMestrado, qntDoutorado, qntMestradoP, qntDoutoradoP, 0, 0);
				
				row.createCell(j++).setCellValue(qntMestrado + qntDoutorado + qntMestradoP + qntDoutoradoP);
				row.createCell(j++).setCellValue(qntMestrado);
				row.createCell(j++).setCellValue(qntDoutorado);
				row.createCell(j++).setCellValue(qntMestradoP);
				row.createCell(j++).setCellValue(qntDoutoradoP);
				
			}
			
			addTotaisGerais(mapaTotalProgramas, mapaTotalCursos, listagem.get(0), sheet, i);
			
		}
		
		workbook.write(stream);
		
	}
	
	private void addTotaisGerais(Map<String, Long> mapaTotalProgramas, Map<String, Long> mapaTotalCursos, DWDObjeto dwdObjeto, Sheet sheet, int indexLinha) {
		int coluna = 0;
		
		Row linha = sheet.createRow(indexLinha++);
		
		for (Field f : dwdObjeto.getClass().getDeclaredFields()) {
			if (f.isAnnotationPresent(CampoRelatorio.class)){
				linha.createCell(coluna++);
			}
		}
		
		linha.getCell(coluna-1).setCellValue("Totais");
		
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get("TG"));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.MESTRADO.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.DOUTORADO.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.MESTRADO_DOUTORADO.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalProgramas.get(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo()));

		
		linha.createCell(coluna++).setCellValue(mapaTotalCursos.get("TG"));
		linha.createCell(coluna++).setCellValue(mapaTotalCursos.get(DWDNivel.MESTRADO.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalCursos.get(DWDNivel.DOUTORADO.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalCursos.get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo()));
		linha.createCell(coluna++).setCellValue(mapaTotalCursos.get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo()));

		
	}

	private void updateMapaTotaisGerais(Map<String, Long> mapa, long qntMes, long qntDou, long qntMesP, long qntDouP, long qntMesDou, long qntMesPdouP){
		if(mapa.containsKey("TG")){
			mapa.put("TG", qntMes + qntDou + qntMesP + qntDouP + qntMesDou + qntMesPdouP + mapa.get("TG"));
		}else{
			mapa.put("TG", qntMes + qntDou + qntMesP + qntDouP + qntMesDou + qntMesPdouP);
		}
		if(mapa.containsKey(DWDNivel.MESTRADO.getCodigo())){
			mapa.put(DWDNivel.MESTRADO.getCodigo(), qntMes + mapa.get(DWDNivel.MESTRADO.getCodigo()));
		}else{
			mapa.put(DWDNivel.MESTRADO.getCodigo(), qntMes);
		}
		if(mapa.containsKey(DWDNivel.DOUTORADO.getCodigo())){
			mapa.put(DWDNivel.DOUTORADO.getCodigo(), qntDou + mapa.get(DWDNivel.DOUTORADO.getCodigo()));
		}else{
			mapa.put(DWDNivel.DOUTORADO.getCodigo(), qntDou);
		}
		if(mapa.containsKey(DWDNivel.MESTRADO_DOUTORADO.getCodigo())){
			mapa.put(DWDNivel.MESTRADO_DOUTORADO.getCodigo(), qntMesDou + mapa.get(DWDNivel.MESTRADO_DOUTORADO.getCodigo()));
		}else{
			mapa.put(DWDNivel.MESTRADO_DOUTORADO.getCodigo(), qntMesDou);
		}
		if(mapa.containsKey(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo())){
			mapa.put(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo(), qntMesP + mapa.get(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo()));
		}else{
			mapa.put(DWDNivel.MESTRADO_PROFISSIONAL.getCodigo(), qntMesP);
		}
		if(mapa.containsKey(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo())){
			mapa.put(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo(), qntDouP + mapa.get(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo()));
		}else{
			mapa.put(DWDNivel.DOUTORADO_PROFISSIONAL.getCodigo(), qntDouP);
		}
		if(mapa.containsKey(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo())){
			mapa.put(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo(), qntMesPdouP + mapa.get(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo()));
		}else{
			mapa.put(DWDNivel.MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL.getCodigo(), qntMesPdouP);
		}
	}
	
	private String recuperarTituloRelatorio(Class<? extends DWDObjeto> clazz){
		if (clazz.isAnnotationPresent(EntidadeRelatorio.class))
			return clazz.getAnnotation(EntidadeRelatorio.class).nome();
		
		return "Relatório";
	}
	
	/**
	 * Preenche uma linha do relatório com os dados referentes ao campo 'nome' 
	 * presente na anotação {@link CampoRelatorio} do atributo da classe
	 * 
	 * @param clazz
	 * @param linha
	 * @return posição da ultima celula adicionada na linha
	 */
	private int preencherDadosCabecalho(Class<? extends DWDObjeto> clazz, Row linha, int inicio){
		int j = 0;
		
		for (Field f : clazz.getDeclaredFields()) {
			if (f.isAnnotationPresent(CampoRelatorio.class)){
				linha.createCell(f.getAnnotation(CampoRelatorio.class).ordem()+inicio).setCellValue(f.getAnnotation(CampoRelatorio.class).nome());
				j++;
			}
		}
		return inicio+j;
	}
	
	private int preencherDadosConteudo(DWDObjeto obj, Row linha, int inicio) throws IllegalAccessException, InvocationTargetException, NoSuchMethodException{
		int j = 0;
		
		for (Field f : obj.getClass().getDeclaredFields()) {
			if (f.isAnnotationPresent(CampoRelatorio.class)){
				linha.createCell(f.getAnnotation(CampoRelatorio.class).ordem()+inicio).setCellValue(String.valueOf(ReflectionUtil.getProperty(obj, f.getName())));
				j++;
			}
		}
		return inicio+j;
	}
}
