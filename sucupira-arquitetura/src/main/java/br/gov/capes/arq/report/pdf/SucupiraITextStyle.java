package br.gov.capes.arq.report.pdf;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;

public class SucupiraITextStyle {

	/** Fontes utilizadas no relatório */
	public static final Font fonteTitulo;
	public static final Font fonteTituloSubRelatorio;
	public static final Font fonteTituloTopico;
	public static final Font fonteTituloTabela;
	public static final Font fonteSubTitulo;
	public static final Font fonteTexto;
	public static final Font fonteTextoNegrito;
	public static final Font fonteLabel;
	public static final Font fonteValue;
	public static final Font fonteValueItalico;
	public static final Font fonteIndiceTabela;
	public static final Font fonteValueTabela;
	public static final Font fonteLabelCabecalho;
	public static final Font fonteValueCabecalho;
	
	/** Cores padronizadas nos relatórios */
	public static final BaseColor corTituloSubRelatorio;
	public static final BaseColor corIndiceTabela;
	public static final BaseColor corTituloTabela;
	public static final BaseColor corTituloSecao;
	public static final BaseColor corTopicoSecao;
	
	public static final BaseColor[] coresIndiceTabelaAgrupada;
	public static final BaseColor[] coresValorTabelaAgrupada;
	
	static{
		fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA, 16, Font.BOLD);
		fonteTituloSubRelatorio = FontFactory.getFont(FontFactory.HELVETICA, 14, Font.BOLD,BaseColor.WHITE);
		fonteTituloTopico = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.BOLD);
		fonteTituloTabela = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.BOLD,BaseColor.WHITE);
		fonteSubTitulo = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD);
		fonteTexto = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL);
		fonteTextoNegrito = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD);
		fonteLabel = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD);
		fonteValue = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
		fonteValueItalico = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.ITALIC);
		fonteIndiceTabela = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.BOLD);
		fonteValueTabela = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL);

		fonteLabelCabecalho = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.BOLD);
		fonteValueCabecalho = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.NORMAL);
		
		corTituloSubRelatorio = new BaseColor(45, 70, 181);
		corIndiceTabela = new BaseColor(198, 217, 241);
		corTituloTabela = new BaseColor(84, 141, 212);
		corTituloSecao = new BaseColor(141, 179, 226);
		corTopicoSecao = new BaseColor(100, 179, 226);
		
		coresIndiceTabelaAgrupada = new BaseColor[]{new BaseColor(217,149,148),new BaseColor(194,214,155),new BaseColor(250,191,143)};
		coresValorTabelaAgrupada = new BaseColor[]{new BaseColor(242,219,219),new BaseColor(234, 241, 221),new BaseColor(253,233,217)};
	}
	
	public static PdfPCell getCelulaCabecalho(String label, String value, int colspan, int bordaDireita, int bordaEsqueda, int bordaCima, int bordaBaixo){
		
		Paragraph conteudo = new Paragraph();
		conteudo.add(new Phrase(label,SucupiraITextStyle.fonteLabelCabecalho));
		conteudo.add(new Phrase(value,SucupiraITextStyle.fonteValueCabecalho));
		
		PdfPCell celula = new PdfPCell(conteudo);
		celula.setColspan(colspan);
		celula.setBorder(0);
		celula.setBorderWidthRight(bordaDireita);
		celula.setBorderWidthLeft(bordaEsqueda);
		celula.setBorderWidthBottom(bordaBaixo);
		celula.setBorderWidthTop(bordaCima);
		celula.setHorizontalAlignment(Element.ALIGN_LEFT);
		
		return celula;
	}
	
	public static Phrase getTextoNegrito(String texto){
		return new Phrase(texto,fonteTextoNegrito);
	}
	
	public static Phrase getTexto(String texto){
		return new Phrase(texto,fonteTexto);
	}
}
