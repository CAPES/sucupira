package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;
import java.util.Date;

public class TipoAvaliacaoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    private String nmTipoAvaliacao;

    private String dsUsuarioUltimaAlteracao;

    private Date dhUltimaAlteracao;

    private EventoDTO evento;

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNmTipoAvaliacao() {
        return nmTipoAvaliacao;
    }

    public void setNmTipoAvaliacao(String nmTipoAvaliacao) {
        this.nmTipoAvaliacao = nmTipoAvaliacao;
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

    public EventoDTO getEvento() {
        return evento;
    }

    public void setEvento(EventoDTO evento) {
        this.evento = evento;
    }
}
