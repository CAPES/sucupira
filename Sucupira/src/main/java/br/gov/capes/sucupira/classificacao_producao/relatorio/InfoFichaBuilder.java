package br.gov.capes.sucupira.classificacao_producao.relatorio;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;

public class InfoFichaBuilder extends AbstractComponentSucupiraReport {

    private FichaDestaquePreenchidaDto conteudo;

    InfoFichaBuilder(FichaDestaquePreenchidaDto conteudo){
        this.conteudo = conteudo;
    }


    @Override
    public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
        setDocument(report);

        gerarInfoFicha();
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    private void gerarInfoFicha() throws DocumentException{
        addTextoLabelConteudo("Nome/Título", conteudo.getNomeProducaoEgresso());
        addQuebraLinha();

        addTextoLabelConteudo("IES", conteudo.getSgIes());
        addQuebraLinha();

        addTextoLabelConteudo("Programa",conteudo.getNomePrograma());
        addQuebraLinha();

    }
}
