package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

public class ProgramaMinterDinterRelatorioDTO extends AbstractComponentSucupiraReport {
    
    public long id;
    public long tipoPrograma;
    public String codigoProposta;
    public Date inicio;
    public Date fim;
    public long numeroVagasPrevisto;
    public Date inicioPrevisto;
    public Date fimPrevisto;
    public String nomeMunicipioExecucao;
    public String nmUfExecucao;
    public String sgUfExecucao;
    public String nmPessoaCoordPromo;
    public String nmTpIdentCoordPromo;
    public String dsIdentCoordPromo;
    public String planoAcademico;
    public String infraestrutura;
    public String cronograma;
    public String observacoes;

    public TipoMinterDinter tipo;

    public List<MinterDinterInstituicaoRelatorioDTO> instituicoesReceptoras;

    @Override
    public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
        setDocument(report);

        addTituloTopico("Projeto de Cooperação entre Instituições: " + getDescricao());
        addTextoLabelConteudo("Período", CalendarUtil.format(inicio, "dd/MM/yyyy") + " a " + (ValidatorUtil.isNotEmpty(fim) ? CalendarUtil.format(fim, "dd/MM/yyyy") : " - "));
        addTextoLabelConteudo("UF", nmUfExecucao != null ? nmUfExecucao : "-" );
        addTextoLabelConteudo("Município de Execução", nomeMunicipioExecucao != null ? nomeMunicipioExecucao : "-");
        addTextoLabelConteudo("Coordenador da Instituição Promotora", nmPessoaCoordPromo != null ? nmPessoaCoordPromo : "-");
        addTextoLabelConteudo("Tipo do Identificador do Coordenador", nmTpIdentCoordPromo != null ? nmTpIdentCoordPromo : "-");
        addTextoLabelConteudo("Identificador do Coordenador", dsIdentCoordPromo != null ? nmTpIdentCoordPromo : "-" );

        addQuebraLinha();

        addSubTitulo("Detalhamento");
        addTextoLabelConteudo("Plano Acadêmico", planoAcademico != null ? planoAcademico: "-" );
        addTextoLabelConteudo("Infraestrutura", infraestrutura != null ? infraestrutura: "-"  );
        addTextoLabelConteudo("Cronograma", cronograma  != null ? cronograma: "-" );
        addTextoLabelConteudo("Observações", ValidatorUtil.isNotEmpty(observacoes) ? observacoes : "-");

        addQuebraLinha();

        addTextoLabelConteudo("Data de Fim Prevista do Projeto", (ValidatorUtil.isNotEmpty(fimPrevisto) ? CalendarUtil.format(fimPrevisto, "dd/MM/yyyy") : " - "));

        addQuebraLinha();


        if( ! ValidatorUtil.isEmpty(instituicoesReceptoras)) {
            addSubTitulo("Instituição(ões) Receptora(s)");
            for (MinterDinterInstituicaoRelatorioDTO minterDinterInstituicaoRelatorioDTO : instituicoesReceptoras) {
                addTextoLabelConteudo("Instituição", minterDinterInstituicaoRelatorioDTO.nmInstituicaoReceptora);
                if (ValidatorUtil.isNotEmpty(minterDinterInstituicaoRelatorioDTO.cdInstituicaoReceptora) && ValidatorUtil.isNotEmpty(minterDinterInstituicaoRelatorioDTO.sgInstituicaoReceptora)) {
                    addTextoLabelConteudo("Código da Instituição", minterDinterInstituicaoRelatorioDTO.cdInstituicaoReceptora);
                    addTextoLabelConteudo("Sigla da Instituição", minterDinterInstituicaoRelatorioDTO.sgInstituicaoReceptora);
                }
                addTextoLabelConteudo("Coordenador da Instituição", minterDinterInstituicaoRelatorioDTO.nmPessoaCoordRecep != null ? minterDinterInstituicaoRelatorioDTO.nmPessoaCoordRecep : "-" );
                addTextoLabelConteudo("Tipo do Identificador do Coordenador", minterDinterInstituicaoRelatorioDTO.nmTpIdentCoordRecep != null ? minterDinterInstituicaoRelatorioDTO.nmTpIdentCoordRecep : "-" );
                addTextoLabelConteudo("Identificador do Coordenador", minterDinterInstituicaoRelatorioDTO.dsIdentCoordRecep  != null ? minterDinterInstituicaoRelatorioDTO.dsIdentCoordRecep : "-" );

                addQuebraLinha();
            }
        }

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProgramaMinterDinterRelatorioDTO)) return false;
        ProgramaMinterDinterRelatorioDTO that = (ProgramaMinterDinterRelatorioDTO) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public String getDescricao(){
        tipo = new TipoMinterDinter(tipoPrograma);
        return "(" + tipo.getDescricao() + ") " + codigoProposta;
    }

}