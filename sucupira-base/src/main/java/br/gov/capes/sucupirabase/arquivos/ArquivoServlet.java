package br.gov.capes.sucupirabase.arquivos;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.inject.Inject;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.commons.io.IOUtils;
import org.apache.poi.hslf.model.Slide;
import org.apache.poi.hslf.usermodel.SlideShow;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.converter.WordToHtmlConverter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.converter.pdf.PdfConverter;
import org.apache.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import com.github.junrar.Archive;
import com.github.junrar.exception.RarException;
import com.github.junrar.rarfile.FileHeader;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.ValidatorUtil;

@WebServlet(urlPatterns = "/arquivo/*")
public class ArquivoServlet extends HttpServlet {

	private static final long serialVersionUID = 3320412388560115014L;

	@Inject
	private ServicoDocumento servicoDocumento;

	@Override
	public void doGet(HttpServletRequest req, HttpServletResponse resp) {

		String pathInfo = req.getPathInfo();
		String[] pathParts = pathInfo.split("/");
		String idArquivo = pathParts[1];

		String paramExt = req.getParameter("ext");

		String nomeArquivo = null;
		boolean isRetry = false;

		if (pathParts.length > 2) {
			nomeArquivo = pathParts[2];
		}

		if (pathParts.length > 3) {
			nomeArquivo += pathParts[3].equalsIgnoreCase("true") ? "" : "/" + pathParts[3];
		}

		if (paramExt != null) {
			nomeArquivo += "." + paramExt;
		}

		/**
		 * Responsável por identificar se essa requisição trata de uma segunda tentativa
		 * de leitura de arquivo zip
		 */
		if (pathParts.length > 3) {
			try {
				isRetry = Boolean.valueOf(pathParts[(pathParts.length) - 1]);
			} catch (Exception e) {
			}
		}

		try {

			String formato = getExtensaoArquivo(new Long(idArquivo));

			InputStream is = servicoDocumento.recuperarArquivo(new Long(idArquivo));
			OutputStream os = resp.getOutputStream();

			if (formato.equalsIgnoreCase(".doc")) {
				docToPdf(is, os);
			}

			if (formato.equalsIgnoreCase(".docx"))
				doGetDocx(is, os);

			if (formato.equalsIgnoreCase(".png") || formato.equalsIgnoreCase(".gif")
					|| formato.equalsIgnoreCase(".jpeg") || formato.equalsIgnoreCase(".jpg"))
				getImage(is, os);

			if (formato.equalsIgnoreCase(".xls") || formato.equalsIgnoreCase(".xlsx")
					|| formato.equalsIgnoreCase(".csv"))
				getXlsToPdf(is, os);

			if (formato.equals(".html")) {
				HtmlConverter.convertToPdf(is, os);
			}

			if (formato.equalsIgnoreCase(".ppt") || formato.equalsIgnoreCase(".pptx")) {
				getPptPpptx(formato, is, os);
			}

			if (formato.equalsIgnoreCase(".zip")) {
				if (isRetry)
					is = getZipFile(nomeArquivo, is, os, true);
				else
					is = getZipFile(nomeArquivo, is, os, false);
			}

			if (formato.equalsIgnoreCase(".rar")) {

				is = getRarToPdf(nomeArquivo, is, os);
			}

			IOUtils.copy(is, os);

			is.close();
			os.close();

		} catch (IOException | ServicoDocumentosException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	private InputStream getRarToPdf(String nomeArquivo, InputStream is, OutputStream os)
			throws RarException, IOException, TransformerException, ParserConfigurationException, DocumentException,
			BadElementException, MalformedURLException {

		Archive archive = new Archive(is);
		FileHeader header = archive.nextFileHeader();

		while (header != null) {
			if (header.getFileNameString().equalsIgnoreCase(nomeArquivo)) {

				archive.extractFile(header, os);

				if (header.getFileNameString().endsWith(".pdf") || header.getFileNameString().endsWith(".PDF")) {
					os.close();
					break;
				} else {

					is = archive.getInputStream(header);

					if (header.getFileNameString().endsWith(".doc") || header.getFileNameString().endsWith(".DOC")) {
						docToPdf(is, os);
						break;
					}

					if (header.getFileNameString().endsWith(".docx") || header.getFileNameString().endsWith(".DOCX")) {
						doGetDocx(is, os);
						break;
					}

					if (header.getFileNameString().endsWith(".png") || header.getFileNameString().endsWith(".gif")
							|| header.getFileNameString().endsWith(".jpeg")
							|| header.getFileNameString().endsWith(".jpg")
							|| header.getFileNameString().endsWith(".PNG")
							|| header.getFileNameString().endsWith(".GIF")
							|| header.getFileNameString().endsWith(".JPEG")
							|| header.getFileNameString().endsWith(".JPG")) {
						getImage(is, os);
						break;
					}

					if (header.getFileNameString().endsWith(".html") || header.getFileNameString().endsWith(".HTML")) {
						HtmlConverter.convertToPdf(is, os);
						break;
					}

					if (header.getFileNameString().endsWith(".xls") || header.getFileNameString().endsWith(".xlsx")
							|| header.getFileNameString().endsWith(".csv")
							|| header.getFileNameString().endsWith(".XLS")
							|| header.getFileNameString().endsWith(".XLSX")
							|| header.getFileNameString().endsWith(".CSV")) {
						getXlsToPdf(is, os);
						break;
					}

				}
			}
			header = archive.nextFileHeader();
		}
		return is;
	}

	private InputStream getZipFile(String nomeArquivo, InputStream is, final OutputStream os, boolean isRetry)
			throws IOException, TransformerException, ParserConfigurationException, DocumentException,
			BadElementException, MalformedURLException {

		ZipInputStream zipIn = null;
		ZipEntry entry = null;

		if (isRetry) {
			Charset CP866 = Charset.forName("CP866");
			zipIn = new ZipInputStream(is, CP866);
			entry = zipIn.getNextEntry();
		} else {
			zipIn = new ZipInputStream(is);
			entry = zipIn.getNextEntry();
		}

		byte[] buffer = new byte[4096 * 10];

		while (entry != null) {

			if (entry.getName().equalsIgnoreCase(nomeArquivo)) {

				ByteArrayOutputStream output = new ByteArrayOutputStream();
				int len;

				while ((len = zipIn.read(buffer)) > 0) {
					os.write(buffer, 0, len);
					output.write(buffer, 0, len);
				}

				if (entry.getName().endsWith(".pdf") || entry.getName().endsWith(".PDF")) {
					os.close();
					break;
				} else {

					is = new ByteArrayInputStream(output.toByteArray());

					if (entry.getName().endsWith(".doc") || entry.getName().endsWith(".DOC"))
						docToPdf(is, os);

					if (entry.getName().endsWith(".docx") || entry.getName().endsWith(".DOCX"))
						doGetDocx(is, os);

					if (entry.getName().endsWith(".png") || entry.getName().endsWith(".gif")
							|| entry.getName().endsWith(".jpeg") || entry.getName().endsWith(".jpg")
							|| entry.getName().endsWith(".PNG") || entry.getName().endsWith(".GIF")
							|| entry.getName().endsWith(".JPEG") || entry.getName().endsWith(".JPG"))
						getImage(is, os);

					if (entry.getName().endsWith(".html") || entry.getName().endsWith(".HTML"))
						HtmlConverter.convertToPdf(is, os);

					if (entry.getName().endsWith(".xls") || entry.getName().endsWith(".xlsx")
							|| entry.getName().endsWith(".csv") || entry.getName().endsWith(".XLS")
							|| entry.getName().endsWith(".XLSX") || entry.getName().endsWith(".CSV"))
						getXlsToPdf(is, os);

				}
			}
			entry = zipIn.getNextEntry();
		}
		return is;
	}

	private void docToPdf(InputStream is, OutputStream os)
			throws TransformerException, IOException, ParserConfigurationException {
		String html = docToHtml(is);
		HtmlConverter.convertToPdf(html, os);
	}

	private void getPptPpptx(String formato, InputStream is, OutputStream os)
			throws DocumentException, IOException, BadElementException {

		double zoom = 2;
		Dimension pgsize = null;
		Image slideImage = null;
		BufferedImage img = null;

		AffineTransform at = new AffineTransform();
		at.setToScale(zoom, zoom);

		Document doc = new Document();
		PdfWriter pdfWriter = PdfWriter.getInstance(doc, os);
		PdfPTable table = new PdfPTable(1);

		pdfWriter.open();
		doc.open();

		if (formato.equalsIgnoreCase(".ppt")) {
			SlideShow ppt = new SlideShow(is);
			Slide slide[] = ppt.getSlides();

			pgsize = ppt.getPageSize();
			doc.setPageSize(new Rectangle((float) pgsize.getWidth(), (float) pgsize.getHeight()));

			for (int i = 0; i < slide.length; i++) {
				img = new BufferedImage((int) Math.ceil(pgsize.width * zoom), (int) Math.ceil(pgsize.height * zoom),
						BufferedImage.TYPE_INT_RGB);

				Graphics2D graphics = img.createGraphics();
				graphics.setTransform(at);
				graphics.setPaint(Color.white);
				graphics.fill(new Rectangle2D.Float(0, 0, pgsize.width, pgsize.height));

				slide[i].draw(graphics);

				graphics.getPaint();
				slideImage = Image.getInstance(img, null);
				table.addCell(new PdfPCell(slideImage, true));
			}
		}
		if (formato.equalsIgnoreCase(".pptx")) {

			XMLSlideShow ppt = new XMLSlideShow(is);
			XSLFSlide slide[] = ppt.getSlides();

			pgsize = ppt.getPageSize();
			doc.setPageSize(new Rectangle((float) pgsize.getWidth(), (float) pgsize.getHeight()));

			for (int i = 0; i < slide.length; i++) {
				img = new BufferedImage((int) Math.ceil(pgsize.width * zoom), (int) Math.ceil(pgsize.height * zoom),
						BufferedImage.TYPE_INT_RGB);

				Graphics2D graphics = (Graphics2D) img.getGraphics();
				graphics.setTransform(at);
				graphics.setPaint(Color.white);
				graphics.fill(new Rectangle2D.Float(0, 0, pgsize.width, pgsize.height));

				slide[i].draw(graphics);
				graphics.getPaint();
				slideImage = Image.getInstance(img, null);
				table.addCell(new PdfPCell(slideImage, true));
			}

		}

		doc.add(table);
		doc.close();
		pdfWriter.close();
	}

	private String getNomeArquivo(Long id) throws ServicoDocumentosException {
		Map<String, Object> info = servicoDocumento.infoArquivo(id);

		if (ValidatorUtil.isEmpty(info) || !info.containsKey("nome"))
			return null;

		return (String) info.get("nome");
	}

	private void getImage(InputStream is, OutputStream os)
			throws IOException, DocumentException, BadElementException, MalformedURLException {

		byte[] imageBytes = IOUtils.toByteArray(is);
		Document document = new Document();
		PdfWriter.getInstance(document, os);
		document.open();
		Image img = Image.getInstance(imageBytes);
		img.setAlignment(Element.ALIGN_CENTER);
		img.scaleToFit(300f, 300f);
		document.add(img);
		document.close();
	}

	private String getExtensaoArquivo(Long id) throws ServicoDocumentosException {
		Map<String, Object> info = servicoDocumento.infoArquivo(id);

		if (ValidatorUtil.isEmpty(info) || !info.containsKey("nome"))
			return null;

		String nome = (String) info.get("nome");
		if(nome.lastIndexOf('.') >= 0) {
			
			return nome.substring(nome.lastIndexOf('.'));
		} else 
			return (String) "." + info.get("extensao");
		
	}

	private String docToHtml(InputStream input) throws TransformerException, IOException, ParserConfigurationException {

		HWPFDocument wordDocument = new HWPFDocument(input);
		org.w3c.dom.Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
		WordToHtmlConverter converter = new WordToHtmlConverter(doc);
		converter.processDocument(wordDocument);

		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try {
			DOMSource domSource = new DOMSource(converter.getDocument());
			StreamResult streamResult = new StreamResult(output);
			Transformer serializer = TransformerFactory.newInstance().newTransformer();
			// TODO 有乱码
			serializer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
			serializer.setOutputProperty(OutputKeys.INDENT, "yes");
			serializer.setOutputProperty(OutputKeys.METHOD, "html");
			serializer.transform(domSource, streamResult);
		} finally {
			input.close();
			output.close();
		}

		return new String(output.toByteArray());

	}

	private void doGetDocx(InputStream is, OutputStream os) throws IOException {

		XWPFDocument document = new XWPFDocument(is);
		PdfOptions options = PdfOptions.create();
		PdfConverter.getInstance().convert(document, os, options);

	}

	private void getXlsToPdf(InputStream is, OutputStream os) throws IOException, DocumentException {
		XSSFWorkbook wb = new XSSFWorkbook(is);
		XSSFSheet ws = wb.getSheetAt(0);
		Iterator<Row> iterator = ws.iterator();
		Document pdf = new Document(PageSize.A4.rotate(), 10f, 10f, 10f, 0f);
		PdfWriter.getInstance(pdf, os);
		pdf.open();
		PdfPTable tabela = new PdfPTable(ws.getRow(0).getLastCellNum());
		PdfPCell linha;
		Font fonte = new Font(FontFamily.TIMES_ROMAN, 5, Font.NORMAL);
		tabela.setHorizontalAlignment(Element.ALIGN_CENTER);
		tabela.getDefaultCell().setBorderWidth(0.0f);
		tabela.getDefaultCell().setPadding(0.0f);
		while (iterator.hasNext()) {
			Row row = iterator.next();
			Iterator<Cell> i = row.cellIterator();
			while (i.hasNext()) {
				Cell cell = i.next();
				switch (cell.getCellType()) {
				case Cell.CELL_TYPE_STRING:
					linha = new PdfPCell(new Phrase(cell.getStringCellValue(), fonte));
					linha.setHorizontalAlignment(1);
					tabela.getDefaultCell().setBorderWidth(0.0f);
					tabela.getDefaultCell().setPadding(0.0f);
					tabela.addCell(linha);
					break;
				}
			}

		}
		pdf.add(tabela);
		pdf.close();
	}

}