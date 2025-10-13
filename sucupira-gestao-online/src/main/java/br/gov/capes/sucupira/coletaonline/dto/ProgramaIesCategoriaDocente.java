package br.gov.capes.sucupira.coletaonline.dto;

public class ProgramaIesCategoriaDocente {

    Long idPrograma;
    String siglaIes;
    String nomeIes;
    String categoriaDocente;

    public Long getIdPrograma() {
        return idPrograma;
    }

    public void setIdPrograma(Long idPrograma) {
        this.idPrograma = idPrograma;
    }

    public String getSiglaIes() {
        return siglaIes;
    }

    public void setSiglaIes(String siglaIes) {
        this.siglaIes = siglaIes;
    }

    public String getNomeIes() {
        return nomeIes;
    }

    public void setNomeIes(String nomeIes) {
        this.nomeIes = nomeIes;
    }

    public String getCategoriaDocente() {
        return categoriaDocente;
    }

    public void setCategoriaDocente(String categoriaDocente) {
        this.categoriaDocente = categoriaDocente;
    }
}
