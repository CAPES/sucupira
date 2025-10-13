package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;
import java.util.Date;

public class PeriodoAvaliacaoCalendarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    private PeriodoAvaliacaoDTO periodoAvaliacao;

    private CalendarioEventoDTO calendarioEvento;

    private String dsUsuarioUltimaAlteracao;

    private Date dhUltimaAlteracao;

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public PeriodoAvaliacaoDTO getPeriodoAvaliacao() {
        return periodoAvaliacao;
    }

    public void setPeriodoAvaliacao(PeriodoAvaliacaoDTO periodoAvaliacao) {
        this.periodoAvaliacao = periodoAvaliacao;
    }

    public CalendarioEventoDTO getCalendarioEvento() {
        return calendarioEvento;
    }

    public void setCalendarioEvento(CalendarioEventoDTO calendarioEvento) {
        this.calendarioEvento = calendarioEvento;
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
