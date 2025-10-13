package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.util.Objects;

public class MinterDinterInstituicaoRelatorioDTO {
    
    public long id;
    public String nmInstituicaoReceptora;
    public String cdInstituicaoReceptora;
    public String sgInstituicaoReceptora;
    public String nmPessoaCoordRecep;
    public String nmTpIdentCoordRecep;
    public String dsIdentCoordRecep;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MinterDinterInstituicaoRelatorioDTO)) return false;
        MinterDinterInstituicaoRelatorioDTO that = (MinterDinterInstituicaoRelatorioDTO) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}