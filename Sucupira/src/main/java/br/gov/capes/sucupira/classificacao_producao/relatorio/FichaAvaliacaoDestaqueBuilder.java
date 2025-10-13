package br.gov.capes.sucupira.classificacao_producao.relatorio;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;

public class FichaAvaliacaoDestaqueBuilder extends AbstractComponentSucupiraReport {

    public FichaDestaquePreenchida getConteudo() {
        return conteudo;
    }

    private FichaDestaquePreenchida conteudo;

    String tituloParecerLabel;

    public FichaAvaliacaoDestaqueBuilder(FichaDestaquePreenchida fichaAvaliacaoDestaque,String tituloParecer) {
        this.conteudo = fichaAvaliacaoDestaque;
        this.tituloParecerLabel = tituloParecer;
    }

    @Override
    public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
        setDocument(report);

        FichaDestaquePreenchida fichaAvaliacaoDestaque = getConteudo();



        if (fichaAvaliacaoDestaque.getQuesitos() != null) {
            int order =0;
            for (QuesitoFichaDestaquePreenchida q : fichaAvaliacaoDestaque.getQuesitos()) {
                order++;


                addTopico("Questito "+ order +" - "+q.getItens().get(0).getItemArea().getTitulo());
                String[] indices = new String[]{"Item", "Parecer"};
                List<Object[]> valores = new ArrayList<>();
                for (int i = 0; i < q.getItens().size(); i++) {
                    valores.add(new String[]{q.getItens().get(i).getItemArea().getTitulo()});
                    valores.add(new String[]{q.getItens().get(i).getParecerArea().getDescricao()});
                }
                addTabela(indices, valores, new int[]{70,30}, false);
                addQuebraLinha();
                if(q.getQuesitoArea() != null
                        && q.getQuesitoArea().isExibeParecer()) {
                addTextoLabelConteudo("Parecer para o quesito", q.getParecerArea().getDescricao());
                addTextoLabelConteudo("Justificativa/Observações",q.getJustificativa());
                }
                addQuebraLinha();
            }
        }
        addQuebraLinha();
        addTituloTopico(this.tituloParecerLabel);
        addTextoLabelConteudo("Parecer",fichaAvaliacaoDestaque.getParecer().getDescricao());
        addTextoLabelConteudo("Justificativa/Observações",fichaAvaliacaoDestaque.getJustificativa());

    }


    public void addTopico(String topico) throws DocumentException {
        PdfPCell titulo = new PdfPCell(new Phrase(topico, SucupiraITextStyle.fonteTextoNegrito));
        titulo.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
        titulo.setBorder(0);
        titulo.setBorderWidthTop(1);
        titulo.setBorderWidthLeft(1);
        titulo.setBorderWidthRight(1);
        titulo.setBorderWidthBottom(1);
        titulo.setBorderColor(SucupiraITextStyle.corIndiceTabela);

        titulo.setVerticalAlignment(Element.ALIGN_TOP);
        titulo.setHorizontalAlignment(Element.ALIGN_LEFT);
        titulo.setPaddingBottom(5);


        PdfPTable linha = new PdfPTable(1);
        linha.setWidthPercentage(100);
        linha.addCell(titulo);

        document.add(linha);
    }



}
