package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;
import java.util.Date;

public class CalendarioEventoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;

    private Date dataInicial;

    private Date dataFinal;

    private Date dataFinalHomologacao;

    private Integer anoBase;

    private Date horaHomologacao;

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Date getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(Date dataInicial) {
        this.dataInicial = dataInicial;
    }

    public Date getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(Date dataFinal) {
        this.dataFinal = dataFinal;
    }

    public Date getDataFinalHomologacao() {
        return dataFinalHomologacao;
    }

    public void setDataFinalHomologacao(Date dataFinalHomologacao) {
        this.dataFinalHomologacao = dataFinalHomologacao;
    }

    public Integer getAnoBase() {
        return anoBase;
    }

    public void setAnoBase(Integer anoBase) {
        this.anoBase = anoBase;
    }

    public Date getHoraHomologacao() {
        return horaHomologacao;
    }

    public void setHoraHomologacao(Date horaHomologacao) {
        this.horaHomologacao = horaHomologacao;
    }
}
