package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.Objects;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

public class PosDocRelatorioDTO extends PessoaRelatorioDto {

    public long id;
    public String nomeIesOrigem;
    public String siglaIesOrigem;
    public String paisIesOrigem;
    public Date dataInicioPosDoc;
    public Date dataFimPosDoc;

    @Override
    public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
        setDocument(report);

        addTituloTopico("Pós-Doc: " + nome);
        addTextoLabelConteudo("Abreviatura", abreviatura);
        addTextoLabelConteudo("Nacionalidade", nacionalidade);
        addTextoLabelConteudo(	new String[]{"Data de Nascimento", "Sexo"},
                new Object[]{dataNascimento, getDsSexo()});

        addTextoLabelConteudo("E-mail", email);

        addTextoLabelConteudo(	new String[]{"Tipo de Documento", "Número do Documento"},
                new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});

        addTextoLabelConteudo("País do Documento", paisDocumento);
        
        addTextoLabelConteudo("ORCid", StringUtil.formatarORCid(numeroORCid));

        if (ValidatorUtil.isNotEmpty(paisIesOrigem)) {
            addTextoLabelConteudo("Instituição de Origem", getNomeSiglaIesOrigem());
            addTextoLabelConteudo("País da Instituição de Origem", paisIesOrigem);
        }

        addQuebraLinha();
        if (ValidatorUtil.isNotEmpty(nivelTitulacao)) {
            addSubTitulo("Titulação");
            addTextoLabelConteudo(new String[]{"Nível", "Ano da Titulação"},
                    new Object[]{nivelTitulacao, CalendarUtil.getAno(dataTitulacao)});
            addTextoLabelConteudo("Área de Conhecimento", areaConhecimentoTitulo);
            addTextoLabelConteudo("Instituição", nomeIesTitulo);
            addTextoLabelConteudo("País da Instituição", paisIesTitulo);
            addQuebraLinha();
        }

        addTextoLabelConteudo("Período", CalendarUtil.format(dataInicioPosDoc, "dd/MM/yyyy") + " a " + (ValidatorUtil.isNotEmpty(dataFimPosDoc) ? CalendarUtil.format(dataFimPosDoc, "dd/MM/yyyy") : " - "));
        addQuebraLinha();
    }

    public String getNomeSiglaIesOrigem(){
        if(nomeIesOrigem == null && siglaIesOrigem == null)
            return "";
        if(siglaIesOrigem != null)
            return nomeIesOrigem + " (" + siglaIesOrigem +")";
        else
            return nomeIesOrigem;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PosDocRelatorioDTO)) return false;
        PosDocRelatorioDTO that = (PosDocRelatorioDTO) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}