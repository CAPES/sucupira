package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class PeriodoAvaliacaoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    private TipoAvaliacaoDTO tipoAvaliacao;

    private String nmPeriodoAvaliacao;

    private List<PeriodoAvaliacaoCalendarioDTO> periodosAvaliacaoCalendario;

    private Date dtCadastro;

    private String dsUsuarioUltimaAlteracao;

    private Date dhUltimaAlteracao;

    private List<CalendarioEventoDTO> calendarioEventos;

    private List<CalendarioEventoDTO> calendarioEventosRemovidos;

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public TipoAvaliacaoDTO getTipoAvaliacao() {
        return tipoAvaliacao;
    }

    public void setTipoAvaliacao(TipoAvaliacaoDTO tipoAvaliacao) {
        this.tipoAvaliacao = tipoAvaliacao;
    }

    public String getNmPeriodoAvaliacao() {
        return nmPeriodoAvaliacao;
    }

    public void setNmPeriodoAvaliacao(String nmPeriodoAvaliacao) {
        this.nmPeriodoAvaliacao = nmPeriodoAvaliacao;
    }

    public List<PeriodoAvaliacaoCalendarioDTO> getPeriodosAvaliacaoCalendario() {
        return periodosAvaliacaoCalendario;
    }

    public void setPeriodosAvaliacaoCalendario(List<PeriodoAvaliacaoCalendarioDTO> periodosAvaliacaoCalendario) {
        this.periodosAvaliacaoCalendario = periodosAvaliacaoCalendario;
    }

    public Date getDtCadastro() {
        return dtCadastro;
    }

    public void setDtCadastro(Date dtCadastro) {
        this.dtCadastro = dtCadastro;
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

    public List<CalendarioEventoDTO> getCalendarioEventos() {
        return calendarioEventos;
    }

    public void setCalendarioEventos(List<CalendarioEventoDTO> calendarioEventos) {
        this.calendarioEventos = calendarioEventos;
    }

    public List<CalendarioEventoDTO> getCalendarioEventosRemovidos() {
        return calendarioEventosRemovidos;
    }

    public void setCalendarioEventosRemovidos(List<CalendarioEventoDTO> calendarioEventosRemovidos) {
        this.calendarioEventosRemovidos = calendarioEventosRemovidos;
    }
}
