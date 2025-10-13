package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;
import java.util.Date;

public class SubtipoEtapaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    private String nmSubtipoEtapa;

    private String dsUsuarioUltimaAlteracao;

    private Date dhUltimaAlteracao;

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNmSubtipoEtapa() {
        return nmSubtipoEtapa;
    }

    public void setNmSubtipoEtapa(String nmSubtipoEtapa) {
        this.nmSubtipoEtapa = nmSubtipoEtapa;
    }

    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
        this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
    }

    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }
}
