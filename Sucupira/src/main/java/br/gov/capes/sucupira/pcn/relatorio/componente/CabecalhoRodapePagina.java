package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.report.pdf.ComponenteCabecalhoRodape;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class CabecalhoRodapePagina extends ComponenteCabecalhoRodape{
    
    public CabecalhoRodapePagina(PropostaPrograma proposta, List<GrauAcademico> niveis) throws BadElementException, MalformedURLException, IOException {
    	
        montaTabelaCabecalho(proposta,niveis);
        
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
	}

	private void montaTabelaCabecalho(PropostaPrograma proposta, List<GrauAcademico> niveis) throws BadElementException, MalformedURLException, IOException {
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
        
        PdfPCell celulaTitulo = new PdfPCell(new Phrase("Dados da Proposta de Programa/Curso Novo",SucupiraITextStyle.fonteTituloSubRelatorio));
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
		String ies = ValidatorUtil.isNotEmpty(proposta.getIntituicaoEnsino().getInstituicao()) ? proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla() : "-";
		String nmPrograma = ValidatorUtil.isNotEmpty(proposta.getDescricaoPrograma()) ? proposta.getDescricaoPrograma() : "-";
		String nmModalidadeEnsinio = ValidatorUtil.isNotEmpty(proposta.getModalidadeEnsino()) ? proposta.getModalidadeEnsino().getNome() : "-";
		String area = ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacao()) ? proposta.getAreaAvaliacao().getNome().trim() : "-";
		String basica = ValidatorUtil.isNotEmpty(proposta.getAreaConhecimento()) ? proposta.getAreaConhecimento().getNome().trim() : "-";
		String modal = ValidatorUtil.isNotEmpty(proposta.getModalidade()) ? proposta.getModalidade().getNome() : "-";
		String sit = ValidatorUtil.isNotEmpty(proposta.getSituacao()) ? proposta.getSituacao().getTipo().getNome() : "-";
		String dataSit = ValidatorUtil.isNotEmpty(proposta.getSituacao()) ? StringUtil.formataData(proposta.getSituacao().getDataCadastro()) : "-";
		String propostaVinculada = ValidatorUtil.isNotEmpty(proposta.getPrograma().getId()) ? "SIM (" + proposta.getPrograma().getCodigo() + ")" : "NÃO";
		String associacao = "NÃO";
		String calendario = ValidatorUtil.isNotEmpty(proposta.getCalendario().getDenominacao()) ? proposta.getCalendario().getDenominacao() : "-";
		String colegio = ValidatorUtil.isNotEmpty(proposta.getColegio()) ? proposta.getColegio() : "-";
				
		if(ValidatorUtil.isNotEmpty(proposta.getInstituicoes()))
			 associacao = proposta.getInstituicoes().size() > 1 ? "SIM" : "NÃO";
        
		 String grau = "-";
		for (GrauAcademico g : niveis){
			if (!grau.equals("-"))
				grau = grau+"/"+g.getDenominacao();
			else
				grau = g.getDenominacao();
		}

		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Número/Ano: ",numAno, 2, 1, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Instituição de Ensino: ",ies, 2, 1, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Modalidade de Ensino: ",nmModalidadeEnsinio, 1, 0, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Proposta de curso vinculada à PPg existente?: ", propostaVinculada, 1, 1, 0, 0, 0)); 
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Nome do Programa: ",nmPrograma, 1, 0, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Proposta em Associação?: ",associacao, 1, 1, 0, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Área de Avaliação: ",area, 1, 0, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Área Básica: ",basica, 1, 1, 0, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Colégio: ", colegio, 1, 0, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Calendário de submissão: ", calendario, 1, 1, 0, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Modalidade: ",modal, 1, 0, 1, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Nível(eis): ",grau, 1, 1, 0, 0, 0));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Última Situação: ",sit, 1, 0, 1, 0, 1));
		tableHeader.addCell(SucupiraITextStyle.getCelulaCabecalho("Data Última Situação: ",dataSit, 1, 1, 0, 0, 1));
			 
	}


	@Override
    public void onStartPage(PdfWriter writer, Document document) {
    	
    	tableHeader.writeSelectedRows(0, -1,
                document.left(),
                document.top() + ((document.topMargin() + getHeaderHeight()) / 2),
                writer.getDirectContent());
                
    }
    
    public void onEndPage(PdfWriter writer,Document document) {
    	montaTabelaRodape(writer.getPageNumber());
    	
    	tableFooter.writeSelectedRows(0, -1,
                document.left(),
                document.bottom() - getFooterHeight(),
                writer.getDirectContent());
    }

	@Override
	public float getHeaderHeight() {
		if (tableHeader != null)
			return tableHeader.getTotalHeight();
		
		return 0;
	}

	@Override
	public float getFooterHeight() {
		if (tableHeader != null)
			return tableFooter.getTotalHeight();
		
		return 0;
	}
    
}
