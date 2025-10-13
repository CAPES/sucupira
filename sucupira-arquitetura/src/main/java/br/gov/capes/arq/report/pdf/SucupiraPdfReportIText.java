package br.gov.capes.arq.report.pdf;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfGState;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.PdfTemplate;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Componente facilitador para geração de relatórios usando IText
 * 
 * @author Taeko
 *
 */
public class SucupiraPdfReportIText {

	private Document report;
	
	private PdfWriter writer;
	
	private SucupiraTempFile arquivo;
	
	/**
	 * Construtor da classe que inicia os relatórios
	 * 
	 * @param arquivo
	 * @param nmCabecalho
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws DocumentException 
	 */
	public SucupiraPdfReportIText(String nmCabecalho) throws IOException, DocumentException{
		arquivo = new SucupiraTempFile();
		
		CabecalhoRodapePagina cabecalhoRodape = new CabecalhoRodapePagina(nmCabecalho);
		report = new Document(PageSize.A4, 36, 36, 30+cabecalhoRodape.getTableHeight() , 50);
		writer = PdfWriter.getInstance(report, new FileOutputStream(arquivo));
		writer.setPageEvent(cabecalhoRodape);
		
		begin();
	}
	
	public SucupiraPdfReportIText() throws IOException, DocumentException{
		arquivo = new SucupiraTempFile();
		
		Document report = new Document(PageSize.A4);
		writer = PdfWriter.getInstance(report, new FileOutputStream(arquivo));
		
		begin();
	}
	
	/**
	 * Inicializa o relatório criando o cabeçalho, o rodapé e orientação
	 * 
	 * @param nmCabecalho
	 * @throws FileNotFoundException
	 * @throws IOException
	 */
	public void begin() throws IOException{
		report.open();
	}
	
	/**
	 * Responsável por adicionar um novo subrelatório que irá criar um relatório maior
	 * 
	 * @param lista
	 * @param titulo
	 * @throws DAOException
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public <T extends AbstractComponentSucupiraReport> void addSubRelatorio(List<T> lista, String titulo) throws DAOException, DocumentException, FileNotFoundException{
		addSubRelatorio(lista, titulo, null);
	}
	
	/**
	 * Responsável por adicionar um novo subrelatório que irá criar um relatório maior
	 * @param lista
	 * @param titulo
	 * @param dadosContexto
	 * @throws DAOException
	 * @throws DocumentException
	 * @throws FileNotFoundException
	 */
	public <T extends AbstractComponentSucupiraReport, C extends AbstractComponentSucupiraReport> void addSubRelatorio(List<T> lista, String titulo, C dadosContexto) throws DAOException, DocumentException, FileNotFoundException{
		addTituloSubRelatorio(titulo);
		if(dadosContexto != null){
			addSubRelatorio(dadosContexto);
		}
		addSubRelatorio(lista);
	}
	
	/**
	 * Responsável por adicionar um novo subrelatório que irá criar um relatório maior
	 * 
	 * @param lista
	 * @param titulo
	 * @throws DAOException
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public <T extends AbstractComponentSucupiraReport> void addSubRelatorio(List<T> lista) throws DAOException, DocumentException, FileNotFoundException{
		if(ValidatorUtil.isNotEmpty(lista)){
			for(T obj : lista)
				addSubRelatorio(obj);
		}else
			report.add(new Paragraph("Não há dados a serem exibidos.",SucupiraITextStyle.fonteValueItalico));
		
		report.add(Chunk.NEWLINE);
	}
	
	/**
	 * Responsável por adicionar um novo subrelatório que irá criar um relatório maior
	 * 
	 * @param lista
	 * @param titulo
	 * @throws DAOException
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public <T extends AbstractComponentSucupiraReport> void addSubRelatorio(T obj) throws DAOException, FileNotFoundException, DocumentException{
		if(obj != null)
			obj.montaEstruturaComponenteRelatorio(report);
	}
	
	/**
	 * Responsável por adicionar um novo subrelatório com titulo
	 * 
	 * @param lista
	 * @param titulo
	 * @throws DAOException
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public <T extends AbstractComponentSucupiraReport> void addSubRelatorio(String titulo, T obj) throws DAOException, FileNotFoundException, DocumentException{
		if(obj != null){
			addTituloSubRelatorio(titulo);
			obj.montaEstruturaComponenteRelatorio(report);
		}
	}
	
	/**
	 * Método responsável por finalizar o relatório
	 * 
	 * @throws DRException
	 * @throws IOException
	 * @throws DocumentException 
	 */
	public SucupiraTempFile finish() throws IOException, DocumentException {
		report.close();
		writer.close();
		
		return arquivo;
	}
	
	private void addTituloSubRelatorio(String tituloSubRelatorio) throws DocumentException{

		PdfPCell titulo = new PdfPCell(new Phrase(tituloSubRelatorio, SucupiraITextStyle.fonteTituloSubRelatorio));
		titulo.setBackgroundColor(SucupiraITextStyle.corTituloSubRelatorio);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_TOP);
		titulo.setHorizontalAlignment(Element.ALIGN_CENTER);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(2);
		linha.setSpacingBefore(2);
		linha.addCell(titulo);
		
		report.add(linha);
	}
	
	private class CabecalhoRodapePagina extends PdfPageEventHelper {
		
		protected PdfPTable tableHeader;
        protected float tableHeightHeader;
        
        protected PdfPTable tableFooter;
        protected float tableHeightFooter;
        
        public CabecalhoRodapePagina(String titulo) throws BadElementException, MalformedURLException, IOException {
        	
            montaTabelaCabecalho(titulo);
            
        }

		private void montaTabelaRodape(int numPagina) {
			tableFooter = new PdfPTable(3);
            tableFooter.setTotalWidth(PageSize.A4.getWidth()-72);
            tableFooter.setWidthPercentage(100);
            tableFooter.setLockedWidth(true);
            
            PdfPCell celulaData = new PdfPCell(new Phrase(CalendarUtil.format(new Date(), "dd/MM/yyyy HH:mm:ss"),SucupiraITextStyle.fonteTexto));
            celulaData.setBorder(0);
            celulaData.setBorderWidthTop(1);
            celulaData.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            PdfPCell celulaNum = new PdfPCell(new Phrase(String.valueOf(numPagina),SucupiraITextStyle.fonteTextoNegrito));
	    	celulaNum.setBorder(0);
	    	celulaNum.setBorderWidthTop(1);
	    	celulaNum.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            PdfPCell celulaEmpty = new PdfPCell();
            celulaEmpty.setBorder(0);
            celulaEmpty.setBorderWidthTop(1);
            
            tableFooter.addCell(celulaEmpty);
            tableFooter.addCell(celulaData);
            tableFooter.addCell(celulaNum);
            
            tableHeightFooter = tableFooter.getTotalHeight();
		}

		private void montaTabelaCabecalho(String titulo) throws BadElementException, MalformedURLException, IOException {
			tableHeader = new PdfPTable(2);
            tableHeader.setTotalWidth(PageSize.A4.getWidth()-72);
            tableHeader.setWidthPercentage(100);
            tableHeader.setLockedWidth(true);
            
            Image logoSucupira = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-sucupira.png"));
            logoSucupira.scalePercent(60);
            
            PdfPCell celulaSucupira = new PdfPCell(logoSucupira);
            celulaSucupira.setBorder(0);
            celulaSucupira.setBorderWidthLeft(1);
            celulaSucupira.setBorderWidthTop(1);
            celulaSucupira.setPadding(1);
            
            Image logoCapes = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-capes.png"));
            logoCapes.scalePercent(60);
            
            PdfPCell celulaCapes = new PdfPCell(logoCapes);
            celulaCapes.setBorder(0);
            celulaCapes.setBorderWidthRight(1);
            celulaCapes.setBorderWidthTop(1);
            celulaCapes.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            PdfPCell celulaTitulo = new PdfPCell(new Phrase(titulo,SucupiraITextStyle.fonteTitulo));
            celulaTitulo.setColspan(2);
            celulaTitulo.setBorder(0);
            celulaTitulo.setBorderWidthBottom(1);
            celulaTitulo.setBorderWidthRight(1);
            celulaTitulo.setBorderWidthLeft(1);
            celulaTitulo.setHorizontalAlignment(Element.ALIGN_CENTER);
            celulaTitulo.setPaddingBottom(5);
            
            tableHeader.addCell(celulaSucupira);
            tableHeader.addCell(celulaCapes);
            tableHeader.addCell(celulaTitulo);
            
            tableHeightHeader = tableHeader.getTotalHeight();
		}
 
        public float getTableHeight() {
            return tableHeightHeader;
        }

		@Override
        public void onStartPage(PdfWriter writer, Document document) {
        	
        	tableHeader.writeSelectedRows(0, -1,
                    document.left(),
                    document.top() + ((document.topMargin() + tableHeightHeader) / 2),
                    writer.getDirectContent());
                    
        }
        
	    public void onEndPage(PdfWriter writer,Document document) {
	    	montaTabelaRodape(writer.getPageNumber());
	    	
	    	tableFooter.writeSelectedRows(0, -1,
                    document.left(),
                    document.bottom() - tableHeightFooter,
                    writer.getDirectContent());
	    }
	    
	}
	
	public static SucupiraTempFile adicionaMarcaDagua(SucupiraTempFile pdf, String marcaDagua, boolean isAdicionarTextoDivulgacao) throws NegocioException {
		
		boolean isExibirTextoDivulgacao = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.EXIBIR_TEXTO_DIVULGACAO_PDF);
		
		String textoDivulgacao = "Documento preliminar e parcial para  uso exclusivo do interessado, sendo vedada a divulgação, sob pena de responsabilização.";
		
		SucupiraTempFile saida = new SucupiraTempFile();
		
		try (   InputStream resource = new FileInputStream(pdf);
		            OutputStream result = new FileOutputStream(saida)  ){
	        PdfReader reader = new PdfReader(resource);
	        PdfStamper stamper = new PdfStamper(reader, result);
	        
	        PdfGState gs1 = new PdfGState();
	        gs1.setFillOpacity(0.5f);
	        
	        Phrase watermark = new Phrase(marcaDagua, new Font(FontFamily.HELVETICA, 24, Font.BOLD, BaseColor.GRAY));
	        Paragraph paragraph = new Paragraph(watermark);
	        paragraph.add(Chunk.NEWLINE);
	        
	        if(isAdicionarTextoDivulgacao && isExibirTextoDivulgacao) {
		        Chunk divulgacao = new Chunk(textoDivulgacao, new Font(FontFamily.HELVETICA, 18, Font.NORMAL, BaseColor.GRAY));
		        divulgacao.setUnderline(0.1f, -2f);
		        paragraph.add(divulgacao);
	        }
	        
	        paragraph.setAlignment(Element.ALIGN_CENTER);
	        
	        int numeroDePaginasDoRelatorio = reader.getNumberOfPages();
	        PdfContentByte over;
	        Rectangle pagesize;
	        float eixoX, eixoY, largura, altura;
	        for (int pagina = 1; pagina <= numeroDePaginasDoRelatorio; pagina++) {
	        	pagesize = reader.getPageSizeWithRotation(pagina);
	        	largura = (pagesize.getLeft() + pagesize.getRight());
	        	altura = (pagesize.getTop() + pagesize.getBottom());
	            eixoX = largura / 2;
	            eixoY = altura / 2;
	            
	            float text_H = 150f;
	            
	            over = stamper.getOverContent(pagina);
	            over.saveState();
	            over.setGState(gs1);

	            PdfTemplate textTemplate = over.createTemplate(largura,text_H);
	            
	            ColumnText ct = new ColumnText(textTemplate);
	            ct.addElement(paragraph);
	            ct.setSimpleColumn(0,0,largura,text_H);
	            ct.go();
	            
	            Image textImg = Image.getInstance(textTemplate);
	            float image_H = new Float(textImg.getScaledWidth()*Math.sin(45));
	            float image_W = new Float(textImg.getScaledWidth()*Math.cos(45));

	            float adj_image_W = new Float((text_H)*Math.cos(45)*1.5);
	            
	            float posicaoX = eixoX - ((image_W / 2)+adj_image_W);
	            float posicaoY = eixoY - (image_H / 2);
	            
	            textImg.setInterpolation(true);
	            textImg.scaleToFit(pagesize);
	            textImg.setAbsolutePosition(posicaoX, posicaoY);
	            textImg.setRotationDegrees(45f);
	            over.addImage(textImg);
	            
	            over.restoreState();
	        }
	        stamper.close();
	    } catch (Exception e) {
	    	e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao adicionar a marca d'água no arquivo.");
		}
		
		return saida;
	}
}
