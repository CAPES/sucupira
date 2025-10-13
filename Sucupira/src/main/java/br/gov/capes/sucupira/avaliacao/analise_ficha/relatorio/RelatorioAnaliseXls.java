package br.gov.capes.sucupira.avaliacao.analise_ficha.relatorio;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.apache.poi.ss.usermodel.FontUnderline;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ProcessamentoTexto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseDto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.helper.AnaliseFichaHelper;
import br.gov.capes.sucupira.avaliacao.analise_ficha.helper.AnaliseFichaRetorno;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;

public class RelatorioAnaliseXls {
	
	private static final Logger LOG = LoggerFactory.getLogger(RelatorioAnaliseXls.class);
	
	private int count = 1;
	
	private List<ResultadoAnaliseDto> dados;
	
	private List<ModeloAnaliseFicha> modelos;
	
	private ObjectMapper mapper = new ObjectMapper();
	
	private XSSFWorkbook workbook;
	
	private XSSFSheet sheet;
	
	private XSSFFont highlightStyle;
	
	public RelatorioAnaliseXls(List<ResultadoAnaliseDto> dados, List<ModeloAnaliseFicha> modelos) {
		this.dados = dados;
		this.modelos = modelos;
		
		this.workbook = new XSSFWorkbook();
		//this.sheet = workbook.createSheet("Análise das fichas de avaliação");
		this.highlightStyle = workbook.createFont();
		this.highlightStyle.setBold(true);
		this.highlightStyle.setUnderline(FontUnderline.SINGLE);
		this.highlightStyle.setColor(new XSSFColor(new Color(255, 0, 0)));
	}

	public SucupiraTempFile getArquivo() throws IOException {
		
		for (final ModeloAnaliseFicha modelo : modelos) {		
			XSSFSheet sheet = workbook.createSheet(modelo.getNome().replace('/', '_'));
			buildHeader(sheet);
			for (ResultadoAnaliseDto dado : dados) {
				if (dado.getResultadosAnalise().containsKey(modelo.getId())) {
					XSSFRow row = sheet.createRow(sheet.getLastRowNum()+1);
					int cellIndex = 0;
					
					row.createCell(cellIndex++).setCellValue(sheet.getLastRowNum());
					row.createCell(cellIndex++).setCellValue("");
					
					String ies = "";
					if (ValidatorUtil.isNotEmpty(dado.getFicha().getInstituicaoEnsino())) {
						if (dado.getFicha().isAvaliacaoCursosNovos()) {	
							ies = ((FichaAvaliacaoProposta) dado.getFicha()).getProposta().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino();
						} else if (dado.getFicha().isAvaliacaoPrograma()) {
							ies = ((FichaAvaliacaoPrograma) dado.getFicha()).getPrograma().getIesPrincipal().getSgInstituicaoEnsino();
						} else if (dado.getFicha().isAvaliacaoMinterDinter()) {
							ies = ((FichaAvaliacaoMinterDinter) dado.getFicha()).getProposta().getIesPromotora().getSgInstituicaoEnsino();
						}
					}
					row.createCell(cellIndex++).setCellValue(ies);
					row.createCell(cellIndex++).setCellValue(dado.getFicha().getNomePrograma());
					
					String codigo = "";
					if (ValidatorUtil.isNotEmpty(dado.getFicha().getPrograma())) {
						codigo = dado.getFicha().getPrograma().getCodigo();
					}
					row.createCell(cellIndex++).setCellValue(codigo);
					row.createCell(cellIndex++).setCellValue(dado.getFicha().getModalidade());
					row.createCell(cellIndex++).setCellValue(dado.getNiveis());
					row.createCell(cellIndex++).setCellValue(dado.getFicha().getAreaAvaliacao());
					
					if (dado.getFicha().isAvaliacaoCursosNovos()) {				
						row.createCell(cellIndex++).setCellValue(((FichaAvaliacaoProposta) dado.getFicha()).getProposta().getAreaConhecimento().getNome());
					} else {
						row.createCell(cellIndex++).setCellValue(dado.getFicha().getPrograma().getAreaConhecimento().getNome());
					}
					
					final Set<String> quesitosItems = new TreeSet<String>();
					final List<int[]> highlights = new ArrayList<int[]>();
					final StringBuilder sb = new StringBuilder();
					try {					
						GrupoTextoProcessado grupo = mapper.readValue(dado.getResultadosAnalise().get(modelo.getId()), GrupoTextoProcessado.class);
						AnaliseFichaHelper.aplicaAnaliseFicha(dado.getFicha(), grupo.getProcessado(), new AnaliseFichaRetorno() {
							
							@Override
							public String processaTextoRetorno(AbstractFichaAvaliacao ficha, String campo, String conteudo,
									List<ProcessamentoTexto> processados) {
								String item = getNomeCampo(campo);

								sb.append("--------\n");
								sb.append(item);
								sb.append("\n");
								sb.append("--------\n");
								
								boolean isAppended = false;
								String sentence = "";
								for (ProcessamentoTexto processado : processados) {
									if (AnaliseFichaHelper.isExisteInconsistenciaFicha(ficha, conteudo, campo, processado)) {
									
										if (processado.isOcultado()) {
											continue;
										}
										
										quesitosItems.add(item);
										
										int[] sentencePosition = AnaliseFichaHelper.findSentence(conteudo,processado.getInicio());
										if (sentencePosition != null) {
											String newSentence = conteudo.substring(sentencePosition[0], sentencePosition[1]);
											newSentence = StringUtil.removeQuebraLinha(newSentence);
											int matchIndex = sb.indexOf(sentence);
											
											if (sentence.equals("[...]"+newSentence+"[...]")) {
												if (highlights.size() > 0) {
													int[] point = highlights.get(highlights.size()-1);
													matchIndex = point[1];
												}
											} else {
												matchIndex = sb.length();
												sentence = "[...]"+newSentence+"[...]";
												sb.append("\n");
												sb.append(sentence);
											}
											
											int startIndex = sb.indexOf(conteudo.substring(processado.getInicio(), processado.getFim()), matchIndex);
											if (startIndex > -1) {
												int[] newPoints = new int[] {startIndex, startIndex+(processado.getFim()-processado.getInicio())};
												highlights.add(newPoints);
											}
											isAppended = true;
										}
									}
								}
								
								if (isAppended)
									sb.append("\n");
								
								return conteudo;
							}
						});
						
					} catch (Exception e) {
						e.printStackTrace();
					}
					
					row.createCell(cellIndex++).setCellValue(StringUtil.geraStringComSeparador(quesitosItems, "\n"));
					XSSFCell cell = row.createCell(cellIndex++);
					cell.setCellValue(sb.toString());
					
					RichTextString rts= new XSSFRichTextString(sb.toString());
					Iterator<int[]> it = highlights.iterator();
					while (it.hasNext()) {
						int[] points = it.next();
						rts.applyFont(points[0], points[1], highlightStyle);
					}
					cell.setCellValue(rts);
					
					row.createCell(cellIndex++).setCellValue("");
					row.createCell(cellIndex++).setCellValue("");
					row.createCell(cellIndex++).setCellValue("");
					row.createCell(cellIndex++).setCellValue("");
					row.createCell(cellIndex++).setCellValue("");
				}
			}
		}

		SucupiraTempFile arquivo = new SucupiraTempFile();
		
		FileOutputStream out = null;
		try{
			out = new FileOutputStream(arquivo);
			workbook.write(out);
		} finally{
			try {
				if(out != null) {
				out.close();
				}
				workbook.getPackage().close();				
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return arquivo;
	}
	
	private void buildHeader(Sheet sheet) {
		List<String> header = new ArrayList<String>();
		header.add("Nº");
		header.add("Legenda");
		header.add("Sigla da Ies");
		header.add("Nome do PPG");
		header.add("Código do PPG");
		header.add("Modalidade");
		header.add("Nível");
		header.add("Área de avaliação");
		header.add("Área Básica");
		header.add("Quesito/Item");
		header.add("Trechos do texto");
		header.add("Observações");
		header.add("Correção/Dúvida");
		header.add("Observação");
		header.add("Correções efetuadas");
		header.add("Leitor");
		
		sheet.createRow(0);
		for (int indexCell = 0; indexCell < header.size(); indexCell++) {
			String cell = header.get(indexCell);
			sheet.getRow(sheet.getLastRowNum()).createCell(indexCell).setCellValue(cell);
		}
	}
	
	private void buildHeader() {
		List<String> header = new ArrayList<String>();
		header.add("Nº");
		header.add("Legenda");
		header.add("Sigla da Ies");
		header.add("Nome do PPG");
		header.add("Código do PPG");
		header.add("Modalidade");
		header.add("Nível");
		header.add("Área de avaliação");
		header.add("Área Básica");
		header.add("Quesito/Item");
		
		for (ModeloAnaliseFicha modelo : modelos) {
			header.add(modelo.getNome());
		}
		
		header.add("Observações/Trechos do texto");
		header.add("Correção/Dúvida");
		header.add("Observação");
		header.add("Correções efetuadas");
		header.add("Leitor");
		
		sheet.createRow(0);
		for (int indexCell = 0; indexCell < header.size(); indexCell++) {
			String cell = header.get(indexCell);
			sheet.getRow(sheet.getLastRowNum()).createCell(indexCell).setCellValue(cell);
		}
	}

	private void buildBody() {

		for (ResultadoAnaliseDto dado : dados) {
			List<RichTextString> cells = buildRow(dado);
			sheet.createRow(sheet.getLastRowNum()+1);
			for (int indexCell = 0; indexCell < cells.size(); indexCell++) {
				RichTextString cell = cells.get(indexCell);
				sheet.getRow(sheet.getLastRowNum()).createCell(indexCell).setCellValue(cell);
			}
		}
	}

	private List<RichTextString> buildRow(ResultadoAnaliseDto obj) {
		List<RichTextString> row = new ArrayList<RichTextString>();
		
		row.add(new XSSFRichTextString(String.valueOf(count++)));
		row.add(new XSSFRichTextString());
		
		RichTextString ies = new XSSFRichTextString("");
		if (ValidatorUtil.isNotEmpty(obj.getFicha().getInstituicaoEnsino())) {
			if (obj.getFicha().isAvaliacaoCursosNovos()) {	
				ies = new XSSFRichTextString(((FichaAvaliacaoProposta) obj.getFicha()).getProposta().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino());
			} else if (obj.getFicha().isAvaliacaoPrograma()) {
				ies = new XSSFRichTextString(((FichaAvaliacaoPrograma) obj.getFicha()).getPrograma().getIesPrincipal().getSgInstituicaoEnsino());
			} else if (obj.getFicha().isAvaliacaoMinterDinter()) {
				ies = new XSSFRichTextString(((FichaAvaliacaoMinterDinter) obj.getFicha()).getProposta().getIesPromotora().getSgInstituicaoEnsino());
			}
		}
		
		row.add(ies);
		row.add(new XSSFRichTextString(obj.getFicha().getNomePrograma()));
		
		RichTextString codigo = new XSSFRichTextString();
		if (ValidatorUtil.isNotEmpty(obj.getFicha().getPrograma())) {
			codigo = new XSSFRichTextString(obj.getFicha().getPrograma().getCodigo());
		}
		
		row.add(codigo);
		row.add(new XSSFRichTextString(obj.getFicha().getModalidade()));
		row.add(new XSSFRichTextString(obj.getNiveis()));
		row.add(new XSSFRichTextString(obj.getFicha().getAreaAvaliacao()));
		
		if (obj.getFicha().isAvaliacaoCursosNovos()) {				
			row.add(new XSSFRichTextString(((FichaAvaliacaoProposta) obj.getFicha()).getProposta().getAreaConhecimento().getNome()));
		} else {
			row.add(new XSSFRichTextString(obj.getFicha().getPrograma().getAreaConhecimento().getNome()));
		}
		
		final Set<String> quesitosItems = new TreeSet<String>();
		final Map<Long, String> textos = new HashMap<>();
		final Map<Long, List<Integer[]>> highlights = new HashMap<>();
		for (final ModeloAnaliseFicha modelo : modelos) {
			if (obj.getResultadosAnalise().containsKey(modelo.getId())) {
				
				final StringBuilder sb = new StringBuilder();
				highlights.put(modelo.getId(), new ArrayList<Integer[]>());
				try {					
					GrupoTextoProcessado grupo = mapper.readValue(obj.getResultadosAnalise().get(modelo.getId()), GrupoTextoProcessado.class);
					AnaliseFichaHelper.aplicaAnaliseFicha(obj.getFicha(), grupo.getProcessado(), new AnaliseFichaRetorno() {
						
						@Override
						public String processaTextoRetorno(AbstractFichaAvaliacao ficha, String campo, String conteudo,
								List<ProcessamentoTexto> processados) {
							String item = getNomeCampo(campo);

							sb.append("--------\n");
							sb.append(item);
							sb.append("\n");
							sb.append("--------\n");
							
							boolean isAppended = false;
							for (ProcessamentoTexto processado : processados) {
								if (AnaliseFichaHelper.isExisteInconsistenciaFicha(ficha, conteudo, campo, processado)) {
								
									if (processado.isOcultado()) {
										continue;
									}
									
									quesitosItems.add(item);
									
									int[] coordenates = AnaliseFichaHelper.findSentence(conteudo,processado.getInicio());
									if (coordenates != null) {
										String sentence = conteudo.substring(processado.getInicio(),processado.getFim());
										int matchIndex = sentence.indexOf(conteudo.substring(processado.getInicio(), processado.getFim()));
										if (matchIndex != -1) {	
											int startIndex = sb.length()+matchIndex;
											int endIndex = startIndex+(processado.getFim() - processado.getInicio());
											Integer[] point = new Integer[] {startIndex,endIndex};
											highlights.get(modelo.getId()).add(point);
										}
										
										sb.append(sentence);
										isAppended = true;
									}
								}
							}
							
							if (isAppended)
								sb.append("\n");
							
							return conteudo;
						}
					});
					
				} catch (Exception e) {
					e.printStackTrace();
				}
				textos.put(modelo.getId(), sb.toString());
			}
		}
		
		row.add(new XSSFRichTextString(StringUtil.geraStringComSeparador(quesitosItems, "\n")));
		
		for (ModeloAnaliseFicha modelo : modelos) {
			RichTextString rts= new XSSFRichTextString();
			if (textos.containsKey(modelo.getId()) 
					&& !textos.get(modelo.getId()).isEmpty()) {
				
				String conteudo = textos.get(modelo.getId());
				List<Integer[]> highs = highlights.get(modelo.getId());
				
				rts= new XSSFRichTextString(conteudo);
				Iterator<Integer[]> it = highs.iterator();
				if (it.hasNext()) {
					Integer[] points = it.next();
					rts.applyFont(points[0], points[1], highlightStyle);
				}
				/*
				for (Integer[] points : highs) {
					rts.applyFont(points[0], points[1], boldFont);
				}
				*/
			}
			row.add(rts);
		}
		
		row.add(new XSSFRichTextString());
		row.add(new XSSFRichTextString());
		row.add(new XSSFRichTextString());
		row.add(new XSSFRichTextString());
		row.add(new XSSFRichTextString());
		
		return row;
	}
	
	private String getNomeCampo(String campo) {

		if ("conceitoNota".equals(campo)) {
			return "Justificativa da comissão";
		}
		
		if ("justificativaCtc".equals(campo)) {
			return "Justificativa do CTC (avaliação)";
		}
		
		if ("qualidadeDados".equals(campo)) {
			return "Apreciação da comissão sobre Qualidade dos dados";
		}
		
		if ("reconsideracao.justificativa".equals(campo)) {
			return "Justificativa da reconsideração";
		}
		
		if ("reconsideracao.justificativaCtc".equals(campo)) {
			return "Justificativa do CTC (reconsideração)";
		}
		
		if ("reconsideracao.qualidadeDados".equals(campo)) {
			return "Apreciação da reconsideração sobre Qualidade dos dados";
		}
		
		if (campo.startsWith("preenchimentoQuesitos.")) {
			int index = "preenchimentoQuesitos.".length();
			int ordem = Integer.valueOf(campo.substring(index, index+1))+1;
			String base = "Quesito "+ordem+" - Apreciação da ";
			if (campo.endsWith("Reconsideracao")) {
				return base+"reconsideração";
			}
			return base+"comissão";
		}
		
		if (campo.startsWith("preenchimentoQuesitosExcelencia.")) {
			int index = "preenchimentoQuesitosExcelencia.".length();
			int ordem = Integer.valueOf(campo.substring(index, index+1))+1;
			String base = "Quesito excelência "+ordem+" - Apreciação da ";
			if (campo.endsWith("Reconsideracao")) {
				return base+"reconsideração";
			}
			return base+"comissão";
		}
		
		if (campo.startsWith("preenchimentoQualidade.")) {
			int index = "preenchimentoQualidade.".length();
			int ordem = Integer.valueOf(campo.substring(index, index+1))+1;
			String base = "Quesito de qualidade dos dados "+ordem+" - Apreciação da ";
			if (campo.endsWith("Reconsideracao")) {
				return base+"reconsideração";
			}
			return base+"comissão";
		}
		
		if (campo.startsWith("conteudoMetadados.")) {
			int index = "conteudoMetadados.".length();
			int ordem = Integer.valueOf(campo.substring(index, index+1))+1;
			return "Complemento - pergunta "+ordem;
		}
		
		return campo;
		
	}
	
}
