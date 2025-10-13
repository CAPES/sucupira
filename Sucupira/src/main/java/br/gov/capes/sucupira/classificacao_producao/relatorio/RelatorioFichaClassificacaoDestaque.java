package br.gov.capes.sucupira.classificacao_producao.relatorio;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Date;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;

public class RelatorioFichaClassificacaoDestaque {
    private Document report;

    private PdfWriter writer;

    private SucupiraTempFile arquivo;


    public RelatorioFichaClassificacaoDestaque( ) {
        arquivo = new SucupiraTempFile();
    }

    public RelatorioFichaClassificacaoDestaque(String nome) {
        arquivo = new SucupiraTempFile(nome+"_",".pdf");
    }

    private void begin(String[] titulo, String usuarioRequisicao) throws IOException, DocumentException {
        CabecalhoRodapeFicha cabecalhoRodape = new CabecalhoRodapeFicha(titulo, usuarioRequisicao);
        report = new Document(PageSize.A4, 36, 36, 30+cabecalhoRodape.getTableHeight() , 70);
        writer = PdfWriter.getInstance(report, new FileOutputStream(arquivo));
        writer.setPageEvent(cabecalhoRodape);

        report.open();

    }

    private SucupiraTempFile finish() {
        report.close();
        writer.close();

        return arquivo;
    }


    public SucupiraTempFile gerar(FichaDestaquePreenchidaDto fichaDestaque, FichaDestaquePreenchida fichaAvaliacaoDestaque,
                                  String parecerLabel,
                                  String usuarioRequisicao, String[] titulo) throws Exception {
        begin(titulo,usuarioRequisicao);

        (new InfoFichaBuilder(fichaDestaque)).montaEstruturaComponenteRelatorio(report);
        (new FichaAvaliacaoDestaqueBuilder(fichaAvaliacaoDestaque,parecerLabel)).montaEstruturaComponenteRelatorio(report);

        return finish();
    }


    private class CabecalhoRodapeFicha extends PdfPageEventHelper {

        protected PdfPTable tableHeader;
        protected float tableHeightHeader;

        protected PdfPTable tableFooter;
        protected float tableHeightFooter;

        private String usuarioRequisicao;

        public CabecalhoRodapeFicha(String[] titulo,String usuarioRequisicao) throws BadElementException, MalformedURLException, IOException {
            this.usuarioRequisicao = usuarioRequisicao;
            montaTabelaCabecalho(titulo); }

        private void montaTabelaRodape(int numPagina) {
            tableFooter = new PdfPTable(2);
            tableFooter.setTotalWidth(PageSize.A4.getWidth()-72);
            tableFooter.setWidthPercentage(100);
            tableFooter.setLockedWidth(true);

            PdfPCell celulaData = new PdfPCell(new Phrase(CalendarUtil.format(new Date(), "dd/MM/yyyy HH:mm:ss"), SucupiraITextStyle.fonteValueTabela));
            celulaData.setBorder(0);
            celulaData.setBorderWidthTop(1);
            celulaData.setHorizontalAlignment(Element.ALIGN_LEFT);

            PdfPCell celulaNum = new PdfPCell(new Phrase(String.valueOf(numPagina),SucupiraITextStyle.fonteTextoNegrito));
            celulaNum.setBorder(0);
            celulaNum.setBorderWidthTop(1);
            celulaNum.setHorizontalAlignment(Element.ALIGN_RIGHT);

            PdfPCell celulaEmpty = new PdfPCell(new Phrase(usuarioRequisicao,SucupiraITextStyle.fonteValueTabela));
            celulaEmpty.setBorder(0);
            celulaEmpty.setColspan(2);
            celulaEmpty.setHorizontalAlignment(Element.ALIGN_CENTER);

            tableFooter.addCell(celulaData);
            tableFooter.addCell(celulaNum);
            tableFooter.addCell(celulaEmpty);

            tableHeightFooter = tableFooter.getTotalHeight();
        }

        private void montaTabelaCabecalho(String[] titulo) throws BadElementException, MalformedURLException, IOException {
            tableHeader = new PdfPTable(2);
            tableHeader.setTotalWidth(PageSize.A4.getWidth()-72);
            tableHeader.setWidthPercentage(100);
            tableHeader.setLockedWidth(true);

            Image logoSucupira = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-sucupira.png"));
            logoSucupira.scalePercent(35);

            PdfPCell celulaSucupira = new PdfPCell(logoSucupira);
            celulaSucupira.setBorder(0);
            celulaSucupira.setBorderWidthLeft(1);
//            celulaSucupira.setBorderWidthTop(1);
            celulaSucupira.setPadding(1);

            Image logoCapes = Image.getInstance(getClass().getClassLoader().getResource("/images/logo-capes.png"));
            logoCapes.scalePercent(40);

            PdfPCell celulaCapes = new PdfPCell(logoCapes);
            celulaCapes.setBorder(0);
            celulaCapes.setBorderWidthRight(1);
//            celulaCapes.setBorderWidthTop(1);
            celulaCapes.setHorizontalAlignment(Element.ALIGN_RIGHT);

            PdfPCell celulaTitulo = null;
            if (titulo.length>1) {
             celulaTitulo = new PdfPCell(new Phrase(titulo[1],SucupiraITextStyle.fonteTitulo));
            celulaTitulo.setColspan(2);
            celulaTitulo.setBorder(0);
            celulaTitulo.setBorderWidthBottom(1);
            celulaTitulo.setBorderWidthRight(1);
            celulaTitulo.setBorderWidthLeft(1);
            celulaTitulo.setHorizontalAlignment(Element.ALIGN_CENTER);
            celulaTitulo.setPaddingBottom(5);
            }

            PdfPCell celulaTituloFicha = new PdfPCell(new Phrase(titulo[0], SucupiraITextStyle.fonteTitulo));
                celulaTituloFicha.setColspan(2);
                celulaTituloFicha.setBorder(0);
                celulaTituloFicha.setBorderWidthTop(1);
                celulaTituloFicha.setBorderWidthRight(1);
                celulaTituloFicha.setBorderWidthLeft(1);
                celulaTituloFicha.setHorizontalAlignment(Element.ALIGN_CENTER);
                celulaTituloFicha.setPaddingBottom(5);

            tableHeader.addCell(celulaTituloFicha);
            tableHeader.addCell(celulaSucupira);
            tableHeader.addCell(celulaCapes);
            if (celulaTitulo != null) {
                tableHeader.addCell(celulaTitulo);
            }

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
