package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Objects;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

public class EgressoRelatorioDTO extends PessoaRelatorioDto {

    public long id;
    public int ano;

    @Override
    public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
        setDocument(report);

        addTituloTopico("Egresso: " + nome);
        addTextoLabelConteudo("Abreviatura", abreviatura);
        addTextoLabelConteudo("Nacionalidade", nacionalidade);
        addTextoLabelConteudo(	new String[]{"Data de Nascimento", "Sexo"},
                new Object[]{dataNascimento, getDsSexo()});

        addTextoLabelConteudo("E-mail", email);

        addTextoLabelConteudo(	new String[]{"Tipo de Documento", "Número do Documento"},
                new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});

        addTextoLabelConteudo("País do Documento", paisDocumento);
        addQuebraLinha();
        addTextoLabelConteudo("Ano do Egresso", ano);
        addTextoLabelConteudo("Nível", nivelTitulacao);
        addQuebraLinha();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EgressoRelatorioDTO)) return false;
        EgressoRelatorioDTO that = (EgressoRelatorioDTO) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}