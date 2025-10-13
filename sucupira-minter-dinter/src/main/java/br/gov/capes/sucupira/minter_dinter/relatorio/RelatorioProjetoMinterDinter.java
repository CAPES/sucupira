package br.gov.capes.sucupira.minter_dinter.relatorio;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Entidade responsável pela geração de relatório de Projeto Minter/Dinter
 * 
 * @author Rafael Amorim
 *
 */
public class RelatorioProjetoMinterDinter {

	private Document report;
	
	private PdfWriter writer;
	
	/** Indica o arquivo de relatório */
	private SucupiraTempFile arquivo;
	
	public RelatorioProjetoMinterDinter(PropostaMinterDinter projeto) throws MalformedURLException, IOException, DocumentException {
		arquivo = new SucupiraTempFile();
		
		CabecalhoRodapePagina cabecalhoRodape = new CabecalhoRodapePagina(projeto);
		report = new Document(PageSize.A4.rotate(), 30, 30, 30+cabecalhoRodape.getTableHeight() , 50);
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
	
	private class CabecalhoRodapePagina extends PdfPageEventHelper {
		
		protected PdfPTable tableHeader;
        protected float tableHeightHeader;
        
        protected PdfPTable tableFooter;
        protected float tableHeightFooter;
        
        public CabecalhoRodapePagina(PropostaMinterDinter proposta) throws BadElementException, MalformedURLException, IOException {
        	
            montaTabelaCabecalho(proposta);
            
        }

		private void montaTabelaRodape(int numPagina) {
			tableFooter = new PdfPTable(3);
            tableFooter.setTotalWidth(PageSize.A4.rotate().getWidth()-60);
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

		private void montaTabelaCabecalho(PropostaMinterDinter proposta) throws BadElementException, MalformedURLException, IOException {
			tableHeader = new PdfPTable(2);
            tableHeader.setTotalWidth(PageSize.A4.rotate().getWidth()-60);
            tableHeader.setWidthPercentage(100);
            tableHeader.setLockedWidth(true);
            
            Image logoSucupira = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-sucupira.png"));
            logoSucupira.scalePercent(40);
            
            PdfPCell celulaSucupira = new PdfPCell(logoSucupira);
            celulaSucupira.setBorder(0);
            celulaSucupira.setBorderWidthLeft(1);
            celulaSucupira.setBorderWidthTop(1);
            celulaSucupira.setHorizontalAlignment(Element.ALIGN_LEFT);
            celulaSucupira.setVerticalAlignment(Element.ALIGN_MIDDLE);
            celulaSucupira.setPadding(10);
            celulaSucupira.setPaddingBottom(1);
            
            Image logoCapes = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-capes.png"));
            logoCapes.scalePercent(40);
            
            PdfPCell celulaCapes = new PdfPCell(logoCapes);
            celulaCapes.setBorder(0);
            celulaCapes.setBorderWidthRight(1);
            celulaCapes.setBorderWidthTop(1);
            celulaCapes.setHorizontalAlignment(Element.ALIGN_RIGHT);
            celulaCapes.setVerticalAlignment(Element.ALIGN_MIDDLE);
            celulaSucupira.setPadding(10);
            celulaSucupira.setPaddingBottom(1);
            
            PdfPCell celulaTitulo = new PdfPCell(new Phrase("Dados do Projeto Minter/Dinter",SucupiraITextStyle.fonteTituloSubRelatorio));
            celulaTitulo.setColspan(2);
            celulaTitulo.setBorder(0);
            celulaTitulo.setBorderWidthRight(1);
            celulaTitulo.setBorderWidthLeft(1);
            celulaTitulo.setHorizontalAlignment(Element.ALIGN_CENTER);
            celulaTitulo.setPaddingBottom(5);
            celulaTitulo.setBackgroundColor(SucupiraITextStyle.corTituloTabela);
            
            tableHeader.addCell(celulaSucupira);
            tableHeader.addCell(celulaCapes);
            tableHeader.addCell(celulaTitulo);
            
            String numAno = ValidatorUtil.isNotEmpty(proposta.getNumeroAno()) ? proposta.getNumeroAno() : "-";
    		String iesP = ValidatorUtil.isNotEmpty(proposta.getIesPromotora()) ? proposta.getIesPromotora().getNomeSigla() : "-";
    		String iesR = ValidatorUtil.isNotEmpty(proposta.getIesReceptora()) ? proposta.getIesReceptora().getNomeSigla() : "-";
    		String nmPrograma = ValidatorUtil.isNotEmpty(proposta.getPrograma()) ? proposta.getDescricaoPrograma() : "-";
    		String area = ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacao()) ? proposta.getAreaAvaliacao().getNome().trim() : "-";
    		String basica = ValidatorUtil.isNotEmpty(proposta.getPrograma().getAreaConhecimento()) ? proposta.getPrograma().getAreaConhecimento().getNome().trim() : "-";
    		String modal = ValidatorUtil.isNotEmpty(proposta.getPrograma().getModalidade()) ? proposta.getPrograma().getModalidade().getNome() : "-";
    		String sit = ValidatorUtil.isNotEmpty(proposta.getSituacao()) ? proposta.getSituacao().getTipo().getNome() : "-";
    		String dataSit = ValidatorUtil.isNotEmpty(proposta.getSituacao()) ? StringUtil.formataData(proposta.getSituacao().getDataCadastro()) : "-";
    		String coordPrograma = ValidatorUtil.isNotEmpty(proposta.getPrograma().getCoordenadorPrograma()) ? proposta.getPrograma().getCoordenadorPrograma().getNome() : "-";
    		String coordProjeto = ValidatorUtil.isNotEmpty(proposta.getCoordenadorPromotora()) ? proposta.getCoordenadorPromotora().getNome() : "-";
    		String tipoProjeto = proposta.getTipo().getDenominacao();
			 
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Número/Ano: ",numAno, 1, 0, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Tipo do Projeto: ",tipoProjeto, 1, 1, 0, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Nome do Programa: ",nmPrograma, 1, 0, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Modalidade: ",modal, 1, 1, 0, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Área de Avaliação: ",area, 1, 0, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Área Básica: ",basica, 1, 1, 0, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Instituição de Ensino Promotora: ",iesP, 2, 1, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Instituição de Ensino Receptora: ",iesR, 2, 1, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Coordenador do Programa: ",coordPrograma, 1, 0, 1, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Coordenador do Projeto: ",coordProjeto, 1, 1, 0, 0, 0));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Última Situação: ",sit, 1, 0, 1, 0, 1));
    		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Data Última Situação: ",dataSit, 1, 1, 0, 0, 1));
    			 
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
	
}
