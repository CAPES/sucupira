package br.gov.capes.arq.report.pdf;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.lang.ArrayUtils;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.ListItem;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPTableEvent;
import com.itextpdf.text.pdf.draw.DottedLineSeparator;
import com.itextpdf.text.pdf.draw.LineSeparator;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;


public abstract class AbstractComponentSucupiraReport implements IComponenteRelatorio {
	
	protected ParametrosRelatorio parametros;
	
	protected Document document;
	
	protected void newRelatorio(Document document) throws FileNotFoundException, DocumentException {
		this.document = document;
		this.document.open();
	}

	protected void newRelatorioPaisagem() throws FileNotFoundException, DocumentException {
		newRelatorio(PageSize.A4.rotate());
	}
	
	private void newRelatorio(Rectangle orientacao) throws FileNotFoundException, DocumentException {
		document = new Document(orientacao);
		document.open();
	}
	
	protected Document gerarRelatorio(){
		document.close();
		return document;
	}
	
	/**
	 * Método responsável pela adição de linha no relatório
	 * @throws DocumentException 
	 */
	protected void addLinha() throws DocumentException{
		document.add(new LineSeparator());
	}

	/**
	 * Método responsável pela adição de linha tracejada no relatório
	 * @throws DocumentException 
	 */
	protected void addLinhaTracejada() throws DocumentException{
		document.add(new DashedLineSeparator());
	}
	
	/**
	 * Método responsável por adicionaar quebra de linha
	 * @throws DocumentException 
	 */
	protected void addQuebraLinha() throws DocumentException{
		addQuebraLinha(1);
	}
	
	/**
	 * Método responsável por adicionar quebra de linha
	 * 
	 * @param numLinhas
	 * @throws DocumentException 
	 */
	protected void addQuebraLinha(Integer numLinhas) throws DocumentException{
		while(numLinhas > 0){
			document.add(new Paragraph("\n"));
			numLinhas--;
		}
	}
	
	/**
	 * Método responsável pela quebra de página
	 * @throws DocumentException 
	 */
	protected void addQuebraPagina() throws DocumentException{
		document.add(Chunk.NEXTPAGE);
	}
	
	/**
	 * Método responsável pela adição de título no relatório
	 * 
	 * @param titulo
	 * @throws DocumentException 
	 */
	protected void addTitulo(String titulo) throws DocumentException{
		
		PdfPCell cellTitulo = new PdfPCell(new Phrase(titulo, SucupiraITextStyle.fonteTitulo));
		cellTitulo.setBorder(0);
		cellTitulo.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cellTitulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		cellTitulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(5);
		linha.setSpacingBefore(5);
		linha.addCell(cellTitulo);
		
		document.add(linha);
	}
	
	protected void addTituloSubRelatorio(String tituloSubRelatorio) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(tituloSubRelatorio, SucupiraITextStyle.fonteTituloSubRelatorio));
		titulo.setBackgroundColor(SucupiraITextStyle.corTituloSubRelatorio);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_TOP);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	protected void addTituloSecao(String tituloSessao) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(tituloSessao, SucupiraITextStyle.fonteTituloTabela));
		titulo.setBackgroundColor(SucupiraITextStyle.corTituloTabela);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_TOP);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(2);
		linha.setSpacingBefore(2);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	protected void addSubTopicoSecao(String subtopicoSessao) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(subtopicoSessao, SucupiraITextStyle.fonteSubTitulo));
		titulo.setBackgroundColor(SucupiraITextStyle.corTopicoSecao);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_TOP);
		titulo.setHorizontalAlignment(Element.ALIGN_LEFT);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	protected void addTopicoSecao(String topicoSessao) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(topicoSessao, SucupiraITextStyle.fonteLabel));
		titulo.setBackgroundColor(SucupiraITextStyle.corTituloSecao);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_TOP);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(2);
		linha.setSpacingBefore(2);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de título tópico no relatório
	 * 
	 * @param titulo
	 * @throws DocumentException 
	 */
	protected void addTituloTopico(String tituloTopico) throws DocumentException{
		
		PdfPCell titulo = new PdfPCell(new Phrase(tituloTopico, SucupiraITextStyle.fonteTituloTopico));
		titulo.setBackgroundColor(BaseColor.LIGHT_GRAY);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_MIDDLE);
		titulo.setHorizontalAlignment(Element.ALIGN_LEFT);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(2);
		linha.setSpacingBefore(2);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de sub título
	 * 
	 * @param subtitulo
	 * @throws DocumentException 
	 */
	protected void addSubTitulo(String subtitulo) throws DocumentException{
		addSubTitulo(subtitulo, 0);
	}
	
	/**
	 * Método responsável pela adição de sub título
	 * 
	 * @param subtitulo
	 * @param recuo
	 * @throws DocumentException 
	 */
	protected void addSubTitulo(String subtitulo, Integer recuo) throws DocumentException{
		
		PdfPCell titulo = new PdfPCell(new Phrase(subtitulo, SucupiraITextStyle.fonteSubTitulo));
		titulo.setBorder(0);
		titulo.setBorderWidthBottom(1);
		titulo.setVerticalAlignment(Element.ALIGN_BASELINE);
		titulo.setHorizontalAlignment(Element.ALIGN_LEFT);
		titulo.setPaddingLeft(recuo);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(1);
		linha.setSpacingBefore(1);
		linha.addCell(titulo);

		document.add(linha);
	}
	
	protected void addSubTituloTopico(String texto) throws DocumentException{
		addSubTituloTopico(texto,0);
	}
	
	protected void addSubTituloTopico(String texto, int recuo) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(texto, SucupiraITextStyle.fonteTextoNegrito));
		titulo.setBackgroundColor(BaseColor.LIGHT_GRAY);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		titulo.setVerticalAlignment(Element.ALIGN_MIDDLE);
		titulo.setBorder(0);
		titulo.setBorderWidthBottom(1);
		titulo.setPaddingLeft(recuo);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(1);
		linha.setSpacingBefore(1);
		linha.addCell(titulo);
		
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de texto no relatório
	 * 
	 * @param valor
	 * @param tamColuna
	 * @param recuo
	 * @throws DocumentException 
	 */
	protected void addTexto(String valor, Integer recuo) throws DocumentException{
		
		Phrase frase = new Phrase(getValue(valor),SucupiraITextStyle.fonteTexto);
		
		Paragraph linha = new Paragraph(frase);
		linha.setAlignment(Element.ALIGN_JUSTIFIED);
		linha.setIndentationLeft(recuo);
		linha.setSpacingAfter(5);
		linha.setSpacingBefore(5);
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de texto no relatório
	 * 
	 * @param valor
	 * @param tamColuna
	 * @param recuo
	 * @throws DocumentException 
	 */
	protected void addTextoItalico(String valor) throws DocumentException{
		
		Phrase frase = new Phrase(getValue(valor),SucupiraITextStyle.fonteValueItalico);
		
		Paragraph linha = new Paragraph(frase);
		linha.setAlignment(Element.ALIGN_JUSTIFIED);
		linha.setSpacingAfter(5);
		linha.setSpacingBefore(5);
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de texto em formato de listagem no relatório
	 * 
	 * @param valor
	 * @param tamColuna
	 * @param recuo
	 * @throws DocumentException 
	 */
	protected void addListaTexto(Object[] valores) throws DocumentException{
		
		Paragraph linha = new Paragraph();
		linha.setAlignment(Element.ALIGN_JUSTIFIED);
		linha.setIndentationLeft(5);
		linha.setSpacingAfter(5);
		linha.setSpacingBefore(5);
		
		for (Object valor : valores){
			ListItem item = new ListItem(new Phrase(getValue(valor),SucupiraITextStyle.fonteTexto));
			linha.add(item);
		}
		
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de texto no relatório
	 * 
	 * @param valor
	 * @throws DocumentException 
	 */
	protected void addTexto(String valor) throws DocumentException{
		addTexto(valor, 0);
	}
	
	protected void addTextosNegrito(String[] valores, int[] tamColunas) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(valores.length);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		for(int i = 0; i < valores.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(getValue(valores[i]),SucupiraITextStyle.fonteTextoNegrito));
			celula.setBorder(0);
			tabela.addCell(celula);
		}

		document.add(tabela);
	}
	
	protected void addTextos(String[] valores, int[] tamColunas) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(valores.length);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		for(int i = 0; i < valores.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(getValue(valores[i]),SucupiraITextStyle.fonteTexto));
			celula.setBorder(0);
			tabela.addCell(celula);
		}

		document.add(tabela);
	}
	
	/**
	 * Método responsável pela adição de texto em negrito e com recuo de acordo com o 
	 * tamanho da coluna
	 * 
	 * @param valor
	 * @param tamColuna
	 * @param recuo
	 * @throws DocumentException 
	 */
	protected void addTextoNegrito(String valor, int recuo) throws DocumentException{
		
		Phrase frase = new Phrase(getValue(valor),SucupiraITextStyle.fonteTextoNegrito);
		
		Paragraph linha = new Paragraph(frase);
		linha.setAlignment(Element.ALIGN_LEFT);
		linha.setIndentationLeft(recuo);
		document.add(linha);
	}
	
	/**
	 * Método responsável pela adição de texto em negrito
	 * 
	 * @param valor
	 * @throws DocumentException 
	 */
	protected void addTextoNegrito(String valor) throws DocumentException{
		addTextoNegrito(valor, 0);
	}
	
	protected void addTextoLabelConteudo(String[] labels, Object[] valores, int[] tamanhosColuna) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(valores.length);
		tabela.setSpacingBefore(5);
		
		if (tamanhosColuna.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamanhosColuna), document.getPageSize());
		else
			tabela.setWidthPercentage(100.5f);
		
		for(int i = 0; i < labels.length; i++){
			
			Phrase label = new Phrase(labels[i]+": ", SucupiraITextStyle.fonteLabel);
			Phrase value = new Phrase(getValue(valores[i]), SucupiraITextStyle.fonteValue);
			
			Paragraph linha = new Paragraph();
			linha.add(label);
			linha.add(value);
			
			PdfPCell celula = new PdfPCell();
			celula.setBorder(0);
			celula.setHorizontalAlignment(Element.ALIGN_LEFT);
			celula.setVerticalAlignment(Element.ALIGN_CENTER);
			celula.setPhrase(linha);
			tabela.addCell(celula);
		}
		
		document.add(tabela);
	}
	
	protected void addTextoLabelConteudo(String label, Object valor) throws DocumentException{
		addTextoLabelConteudo(label, valor, 0);
	}
	
	protected void addTextoLabelConteudo(String label, Object valor, Integer recuo) throws DocumentException{
		
		Paragraph linha = new Paragraph();
		linha.setAlignment(Element.ALIGN_JUSTIFIED);
		linha.setIndentationLeft(recuo);
		linha.setSpacingAfter(0);
		linha.setSpacingBefore(0);

		Phrase campo = new Phrase(label+": ", SucupiraITextStyle.fonteLabel);
		Phrase value = new Phrase(getValue(valor), SucupiraITextStyle.fonteValue);
		
		linha.add(campo);
		linha.add(value);
		
		document.add(linha);
	}
	
	protected void addTextoLabelConteudo(String[] labels, Object[] valores) throws DocumentException{
		addTextoLabelConteudo(labels, valores, new int[]{});
	}
	
	protected void addLegenda(String[] conteudo, int numColunas) throws DocumentException{
		PdfPTable tabela = new PdfPTable(numColunas);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		tabela.setWidthPercentage(100);
		
		for (String legenda : conteudo){
			PdfPCell celula = new PdfPCell(new Phrase(getValue(legenda), SucupiraITextStyle.fonteLabelCabecalho));
			celula.setBorder(0);
			tabela.addCell(celula);
		}
		
		addLinha();
		document.add(tabela);
	}
	
	protected void addTabela(CabecalhoTabela[] indices , List<Object[]> conteudos, int[] tamColuna) throws DocumentException{
		
		if(ValidatorUtil.isEmpty(conteudos))
			return;
		
		PdfPTable tabela = new PdfPTable(conteudos.iterator().next().length);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		if(tamColuna.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColuna), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		int maxAltura = 0;
		for(int i = 0 ; i < indices.length ; i++){
			int altura = indices[i].altura();
			if (altura > maxAltura)
				maxAltura = altura;
		}

		tabela.setHeaderRows(maxAltura);
		construirCabecalho(indices,tabela, 0, maxAltura);
		
		for (Object[] obj : conteudos) {
			for (int i = 0; i < obj.length; i++){
				
				PdfPCell celula = new PdfPCell(new Phrase(getValue(obj[i]),SucupiraITextStyle.fonteValueTabela));
				celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
				celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				celula.setBorderColor(BaseColor.LIGHT_GRAY);
				tabela.addCell(celula);
			}
		}
		
		AlternaCorFundoTabela evento = new AlternaCorFundoTabela();
		tabela.setTableEvent(evento);
		document.add(tabela);

	}
	
	private void construirCabecalho(CabecalhoTabela[] nos, PdfPTable tabela, int interacao, int maxAltura){
		
		CabecalhoTabela[] proximosNos = new CabecalhoTabela[]{};
		
		for (int i = 0 ; i < nos.length ; i++){
			PdfPCell tituloCelula = new PdfPCell(new Phrase(nos[i].getRaiz(),SucupiraITextStyle.fonteIndiceTabela));
			tituloCelula.setBackgroundColor(nos[i].getCor());
			tituloCelula.setVerticalAlignment(Element.ALIGN_MIDDLE);
			tituloCelula.setHorizontalAlignment(Element.ALIGN_CENTER);
			tituloCelula.setBorderColor(BaseColor.WHITE);
			tituloCelula.setColspan(nos[i].largura());
			
			if(nos[i].getFilhos() == null)
				tituloCelula.setRowspan(maxAltura-interacao);
			else
				proximosNos = (CabecalhoTabela[]) ArrayUtils.addAll(proximosNos, nos[i].getFilhos());
			
			tabela.addCell(tituloCelula);
		}
		
		if(proximosNos.length > 0)
			construirCabecalho(proximosNos,tabela, interacao+1, maxAltura);
		
	}
	
	/**
	 * Método responsável pela adição de tabela no relatório
	 * 
	 * @param tituloTabela
	 * @param indices
	 * @param conteudos
	 * @throws DocumentException 
	 */
	protected void addTabelaAgrupada(LinkedHashMap<String, String[]> indices, List<Object[]> conteudos) throws DocumentException{
		
		if(ValidatorUtil.isEmpty(conteudos))
			return;
		
		PdfPTable tabela = new PdfPTable(conteudos.iterator().next().length);
		tabela.setHeaderRows(2);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		tabela.setWidthPercentage(100);
		
		int indexCores = 0;
		for(Entry<String, String[]> pares : indices.entrySet()){
			
			if (indexCores >= SucupiraITextStyle.coresIndiceTabelaAgrupada.length)
				indexCores = 0;
			
			PdfPCell tituloCelula = new PdfPCell(new Phrase(pares.getKey(),SucupiraITextStyle.fonteIndiceTabela));
			tituloCelula.setBackgroundColor(SucupiraITextStyle.coresIndiceTabelaAgrupada[indexCores]);
			tituloCelula.setVerticalAlignment(Element.ALIGN_MIDDLE);
			tituloCelula.setHorizontalAlignment(Element.ALIGN_CENTER);
			tituloCelula.setBorderColor(BaseColor.WHITE);
			tituloCelula.setColspan(pares.getValue().length);
			tabela.addCell(tituloCelula);
			
			indexCores++;
		}
		
		indexCores = 0;
		for(Entry<String, String[]> pares : indices.entrySet()){
			
			if (indexCores >= SucupiraITextStyle.coresIndiceTabelaAgrupada.length)
				indexCores = 0;

			for (int i = 0; i < pares.getValue().length; i++){
				PdfPCell celula = new PdfPCell(new Phrase(pares.getValue()[i],SucupiraITextStyle.fonteIndiceTabela));
				celula.setBackgroundColor(SucupiraITextStyle.coresIndiceTabelaAgrupada[indexCores]);
				celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
				celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				celula.setBorderColor(BaseColor.WHITE);
				tabela.addCell(celula);
			}
			
			indexCores++;
		}

		for (Object[] obj : conteudos) {
			Iterator<String[]> itens = indices.values().iterator();
			int numItens = itens.next().length;
			indexCores = 0;
			for (int i = 0; i < obj.length; i++){
				
				if (i > numItens-1){
					numItens += itens.next().length;
					indexCores++;
					if (indexCores >= SucupiraITextStyle.coresValorTabelaAgrupada.length)
						indexCores = 0;
				}
				
				PdfPCell celula = new PdfPCell(new Phrase(getValue(obj[i]),SucupiraITextStyle.fonteValueTabela));
				celula.setBackgroundColor(SucupiraITextStyle.coresValorTabelaAgrupada[indexCores]);
				celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
				celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				celula.setBorderColor(BaseColor.LIGHT_GRAY);
				tabela.addCell(celula);
			}
		}
		
		document.add(tabela);
	}
	
	/**
	 * Método responsável pela adição de tabela no relatório
	 * 
	 * @param tituloTabela
	 * @param indices
	 * @param conteudos
	 * @throws DocumentException 
	 */
	protected void addTabela(String[] indices, List<Object[]> conteudos, int[] tamColunas, boolean valorAlinhadoEsquerda) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(indices.length);
		tabela.setHeaderRows(1);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		for(int i = 0; i < indices.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(indices[i],SucupiraITextStyle.fonteIndiceTabela));
			celula.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
			celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
			celula.setHorizontalAlignment(Element.ALIGN_CENTER);
			celula.setBorderColor(BaseColor.WHITE);
			tabela.addCell(celula);
		}

		for (Object[] obj : conteudos) {
			for (int i = 0; i < obj.length; i++){
				PdfPCell celula = new PdfPCell(new Phrase(getValue(obj[i]),SucupiraITextStyle.fonteValueTabela));
				celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
				if (!valorAlinhadoEsquerda)
					celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				else
					celula.setHorizontalAlignment(Element.ALIGN_LEFT);
				celula.setBorderColor(BaseColor.LIGHT_GRAY);
				tabela.addCell(celula);
			}
		}
		
		document.add(tabela);
	}
	
	protected void addTabela(String[] indices, List<Object[]> conteudos) throws DocumentException{
		addTabela(indices, conteudos, new int[]{}, false);
	}
	
	protected void addTabela(String[] indices, List<Object[]> conteudos, boolean valorAlinhamentoEsquerda) throws DocumentException{
		addTabela(indices, conteudos, new int[]{}, valorAlinhamentoEsquerda);
	}
	
	protected void addTabela(String[] indices, List<Object[]> conteudos, int[] tamColunas) throws DocumentException{
		addTabela(indices, conteudos, tamColunas, false);
	}
	
	/**
	 * Método responsável pela adição de tabela no relatório
	 * 
	 * @param tituloTabela
	 * @param indices
	 * @param conteudos
	 * @throws DocumentException 
	 */
	protected void addTabela(String[] indices, List<Object[]> conteudos, int[] tamColunas, boolean[] alinhadoEsquerda) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(indices.length);
		tabela.setHeaderRows(1);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		if (alinhadoEsquerda == null || alinhadoEsquerda.length < indices.length)
			alinhadoEsquerda = new boolean[indices.length];
		
		for(int i = 0; i < indices.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(indices[i],SucupiraITextStyle.fonteIndiceTabela));
			celula.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
			celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
			celula.setHorizontalAlignment(Element.ALIGN_CENTER);
			celula.setBorderColor(BaseColor.WHITE);
			tabela.addCell(celula);
		}

		for (Object[] obj : conteudos) {
			for (int i = 0; i < obj.length; i++){
				PdfPCell celula = new PdfPCell(new Phrase(getValue(obj[i]),SucupiraITextStyle.fonteValueTabela));
				celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
				if (!alinhadoEsquerda[i])
					celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				else
					celula.setHorizontalAlignment(Element.ALIGN_LEFT);
				celula.setBorderColor(BaseColor.LIGHT_GRAY);
				tabela.addCell(celula);
			}
		}
		
		document.add(tabela);
	}
	
	private float[] calcularTamanhoColuna(int[] tamColunasPercentual) {
		float[] tamColPercente = new float[tamColunasPercentual.length];
		
		int numColunasPadrao = 0;
		float somatorio = 0;
		for (int i = 0 ; i < tamColunasPercentual.length ; i++){
			if (tamColunasPercentual[i] != 0){
				tamColPercente[i] = ((document.getPageSize().getWidth()) * tamColunasPercentual[i]) / 100;
				somatorio += tamColPercente[i];
			} else {
				tamColPercente[i] = 0;
				numColunasPadrao++;
			}
		}
		
		float valorPadrao = Math.abs((document.getPageSize().getWidth()) - somatorio)/numColunasPadrao;
		
		for (int i = 0 ; i < tamColPercente.length ; i++){
			if (tamColPercente[i]==0)
				tamColPercente[i] = valorPadrao;
		}
		
		return tamColPercente;
	}
	
	/**
	 * Método responsável pela adição de tabela no relatório
	 * 
	 * @param tituloTabela
	 * @param indices
	 * @param conteudos
	 * @throws DocumentException 
	 */
	protected void addTabela(String tituloTabela, String[] indices, List<Object[]> conteudos) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(indices.length);
		tabela.setHeaderRows(2);
		tabela.setWidthPercentage(100);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		PdfPCell titulo = new PdfPCell(new Phrase(tituloTabela,SucupiraITextStyle.fonteTituloTabela));
		titulo.setColspan(indices.length);
		titulo.setVerticalAlignment(Element.ALIGN_CENTER);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		titulo.setBackgroundColor(SucupiraITextStyle.corTituloTabela);
		titulo.setPaddingBottom(5);
		titulo.setBorder(0);
		tabela.addCell(titulo);
		
		if (conteudos.isEmpty()){
			PdfPCell celula = new PdfPCell(new Phrase("Não há dados a serem exibidos.",SucupiraITextStyle.fonteValueTabela));
			celula.setVerticalAlignment(Element.ALIGN_CENTER);
			celula.setHorizontalAlignment(Element.ALIGN_LEFT);
			celula.setBorderColor(BaseColor.LIGHT_GRAY);
			celula.setColspan(indices.length);
			tabela.setHeaderRows(1);
			tabela.addCell(celula);
		} else {
		
			for(int i = 0; i < indices.length; i++){
				PdfPCell celula = new PdfPCell(new Phrase(indices[i],SucupiraITextStyle.fonteIndiceTabela));
				celula.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
				celula.setVerticalAlignment(Element.ALIGN_CENTER);
				celula.setHorizontalAlignment(Element.ALIGN_CENTER);
				celula.setBorderColor(BaseColor.WHITE);
				tabela.addCell(celula);
			}
	
			for (Object[] obj : conteudos) {
				for (int i = 0; i < obj.length; i++){
					PdfPCell celula = new PdfPCell(new Phrase(getValue(obj[i]),SucupiraITextStyle.fonteValueTabela));
					celula.setVerticalAlignment(Element.ALIGN_CENTER);
					celula.setHorizontalAlignment(Element.ALIGN_CENTER);
					celula.setBorderColor(BaseColor.LIGHT_GRAY);
					tabela.addCell(celula);
				}
			}
		}
		document.add(tabela);
	}

	protected void addTabela(String tituloTabela, int[] x, List<Pair<Object, Object>> pares) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(x.length);
		tabela.setWidthPercentage(100);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		if (ValidatorUtil.isNotEmpty(tituloTabela)){
			PdfPCell titulo = new PdfPCell(new Phrase(tituloTabela,SucupiraITextStyle.fonteTituloTabela));
			titulo.setColspan(pares.size());
			titulo.setVerticalAlignment(Element.ALIGN_CENTER);
			titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
			titulo.setBackgroundColor(SucupiraITextStyle.corTituloTabela);
			titulo.setPaddingBottom(5);
			titulo.setBorder(0);
			tabela.setHeaderRows(1);
			tabela.addCell(titulo);
		}
		
		List<Pair<Object, Object>> newPares = pares;

		for(int qt : x){
			PdfPTable linha = new PdfPTable(1);
			for(int i=0; i<qt; i++){
				Pair<Object, Object> pair = newPares.remove(0);
				
				PdfPCell celulaIndice = new PdfPCell(new Phrase(getValue(pair.getFirst()),SucupiraITextStyle.fonteIndiceTabela));
				celulaIndice.setVerticalAlignment(Element.ALIGN_MIDDLE);
				celulaIndice.setHorizontalAlignment(Element.ALIGN_CENTER);
				celulaIndice.setBorder(0);
				
				PdfPCell celulaValor = new PdfPCell(new Phrase(getValue(pair.getSecond()),SucupiraITextStyle.fonteValueTabela));
				celulaValor.setVerticalAlignment(Element.ALIGN_CENTER);
				celulaValor.setHorizontalAlignment(Element.ALIGN_CENTER);
				celulaValor.setBorder(0);
				
				linha.addCell(celulaIndice);
				linha.addCell(celulaValor);
			}
			
			PdfPCell celula = new PdfPCell(linha);
			celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
			celula.setHorizontalAlignment(Element.ALIGN_CENTER);
			celula.setBorderColor(BaseColor.LIGHT_GRAY);
			tabela.addCell(celula);
		}
			
		document.add(tabela);
	}
	
	protected void addTextosTabular(String[] indices, String[][] valores, int[] tamColunas, Boolean linhaAlternadas) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(indices.length);
		tabela.setHeaderRows(1);
		tabela.setFooterRows(0);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		for(int i = 0; i < indices.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(indices[i],SucupiraITextStyle.fonteTextoNegrito));
			celula.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
			celula.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
			celula.setBorder(0);
			tabela.addCell(celula);
		}
		
		float max = 0;
		int indice = -1;
		for (int i = 0; i < tamColunas.length; i++){
			if (tamColunas[i] > max){
				max = tamColunas[i];
				indice = i;
			}
		}
		
		for(int i = 0; i < valores.length; i++){
			for (int j = 0; j < valores[i].length; j++){
				PdfPCell celula = new PdfPCell(new Phrase(valores[i][j],SucupiraITextStyle.fonteValueTabela));
				if (indice == j)
					celula.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
				else
					celula.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				celula.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
				celula.setBorder(0);
				tabela.addCell(celula);
			}
		}
		
		if (linhaAlternadas) {
			AlternaCorFundoTabela evento = new AlternaCorFundoTabela();
			tabela.setTableEvent(evento);
		}
		document.add(tabela);
	}
	
	protected void addTextosTabular(String[] indices, Phrase[][] valores, int[] tamColunas, Boolean linhaAlternadas) throws DocumentException{
		
		PdfPTable tabela = new PdfPTable(indices.length);
		tabela.setHeaderRows(1);
		tabela.setFooterRows(0);
		
		if (tamColunas.length > 0)
			tabela.setWidthPercentage(calcularTamanhoColuna(tamColunas), document.getPageSize());
		else
			tabela.setWidthPercentage(100);
		
		for(int i = 0; i < indices.length; i++){
			PdfPCell celula = new PdfPCell(new Phrase(indices[i],SucupiraITextStyle.fonteTextoNegrito));
			celula.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
			celula.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
			celula.setBorder(0);
			tabela.addCell(celula);
		}
		
		float max = 0;
		int indice = -1;
		for (int i = 0; i < tamColunas.length; i++){
			if (tamColunas[i] > max){
				max = tamColunas[i];
				indice = i;
			}
		}
		
		for(int i = 0; i < valores.length; i++){
			for (int j = 0; j < valores[i].length; j++){
				PdfPCell celula = new PdfPCell(valores[i][j]);
				if (indice == j)
					celula.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
				else
					celula.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
				celula.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
				celula.setBorder(0);
				tabela.addCell(celula);
			}
		}
		
		if (linhaAlternadas) {
			AlternaCorFundoTabela evento = new AlternaCorFundoTabela();
			tabela.setTableEvent(evento);
		}
		document.add(tabela);
	}
	
	private class AlternaCorFundoTabela implements PdfPTableEvent {

		@Override
		public void tableLayout(PdfPTable table, float[][] widths, float[] heights,
				int headerRows, int rowStart, PdfContentByte[] canvases) {
			
			int columns;
			Rectangle rect;
			int footer = widths.length - table.getFooterRows();
			int header = table.getHeaderRows() - table.getFooterRows() + 1;
			
			for (int row = header; row < footer; row += 2){
				columns = widths[row].length - 1;
				rect = new Rectangle(widths[row][0], heights[row], widths[row][columns], heights[row+1]);
				rect.setBackgroundColor(new BaseColor(230, 230, 230));
				rect.setBorder(Rectangle.NO_BORDER);
				canvases[PdfPTable.BASECANVAS].rectangle(rect);
			}
		}
		
	}
	
	private class DashedLineSeparator extends DottedLineSeparator {
        protected float dash = 5;
        protected float phase = 2.5f;
 
        public void draw(PdfContentByte canvas, float llx, float lly, float urx, float ury, float y) {
            canvas.saveState();
            canvas.setLineWidth(lineWidth);
            canvas.setLineDash(dash, gap, phase);
            drawLine(canvas, llx, urx, y);
            canvas.restoreState();
        }
    }
	
	public String getValue(Object valor){
		
		if(valor == null)
			return "";
		if(valor instanceof Date)
			return StringUtil.formataData(((Date)valor));
		if(valor instanceof Boolean)
			return ((Boolean) valor) ? "Sim" : "Não";
		
		return valor.toString();
	}
	
	public Document getDocument() {
		return document;
	}

	public void setDocument(Document document) {
		this.document = document;
	}

	public ParametrosRelatorio getParametros() {
		return parametros;
	}

	public void setParametros(ParametrosRelatorio parametros) {
		this.parametros = parametros;
	}
	
}
