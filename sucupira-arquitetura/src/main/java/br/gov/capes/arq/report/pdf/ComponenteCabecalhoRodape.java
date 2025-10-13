package br.gov.capes.arq.report.pdf;

import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;

public abstract class ComponenteCabecalhoRodape extends PdfPageEventHelper{

	protected PdfPTable tableHeader;
    protected PdfPTable tableFooter;
	
    public abstract float getHeaderHeight();
    public abstract float getFooterHeight();
}
