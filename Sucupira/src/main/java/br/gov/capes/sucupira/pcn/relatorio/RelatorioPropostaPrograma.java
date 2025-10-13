package br.gov.capes.sucupira.pcn.relatorio;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.ComponenteCabecalhoRodape;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade responsável pela geração de relatório de proposta de programa de pós-graduação
 * 
 * @author Mário Melo
 *
 */
public class RelatorioPropostaPrograma  {
	
	private Document report;
	
	private PdfWriter writer;
	
	/** Indica o arquivo de relatório */
	private SucupiraTempFile arquivo;
	
	/**
	 * Construtor
	 * 
	 * @param arquivo
	 * @throws IOException 
	 * @throws MalformedURLException 
	 * @throws DocumentException 
	 */
	public RelatorioPropostaPrograma(ComponenteCabecalhoRodape cabecalhoRodape) throws MalformedURLException, IOException, DocumentException{

		arquivo = new SucupiraTempFile();
		
		report = new Document(PageSize.A4.rotate(), 30, 30, 30+cabecalhoRodape.getHeaderHeight() , 50);
		writer = PdfWriter.getInstance(report, new FileOutputStream(arquivo));
		writer.setPageEvent(cabecalhoRodape);
		
		begin();
		
	}

	/**
	 * Inicializa o relatório criando o cabeçalho, o rodapé e orientação
	 * 
	 * @param nmCabecalho
	 * @throws FileNotFoundException
	 * @throws IOException
	 */
	public void begin() throws FileNotFoundException, IOException{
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
	public <T extends AbstractComponentSucupiraReport> void addSubRelatorio(T obj) throws DAOException, FileNotFoundException, DocumentException{
		if(obj != null)
			obj.montaEstruturaComponenteRelatorio(report);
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
		
		report.add(Chunk.NEXTPAGE);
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
	
}
