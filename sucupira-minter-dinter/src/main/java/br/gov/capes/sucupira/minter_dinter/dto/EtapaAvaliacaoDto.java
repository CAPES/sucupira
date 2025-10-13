package br.gov.capes.sucupira.minter_dinter.dto;

import java.util.Date;

public class EtapaAvaliacaoDto {

    private Long id;
    private Long idPeriodoAvaliacao;
    private Long idTipoAvaliacao;
    private Long idTipoEtapa;
    private Long idSubtipoEtapa;
    private String nmEtapaAvaliacao;
    private String descricao;
    private Date dataInicial;
    private Date dataFinal;
    private boolean notaAssociada;
    private String dsUsuarioUltimaAlteracao;
    private Date dhUltimaAlteracao;

    public EtapaAvaliacaoDto() {}

    public EtapaAvaliacaoDto(Long id, String nmEtapaAvaliacao) {
        this.id = id;
        this.nmEtapaAvaliacao = nmEtapaAvaliacao;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdPeriodoAvaliacao() {
        return idPeriodoAvaliacao;
    }

    public void setIdPeriodoAvaliacao(Long idPeriodoAvaliacao) {
        this.idPeriodoAvaliacao = idPeriodoAvaliacao;
    }

    public Long getIdTipoAvaliacao() {
        return idTipoAvaliacao;
    }

    public void setIdTipoAvaliacao(Long idTipoAvaliacao) {
        this.idTipoAvaliacao = idTipoAvaliacao;
    }

    public Long getIdTipoEtapa() {
        return idTipoEtapa;
    }

    public void setIdTipoEtapa(Long idTipoEtapa) {
        this.idTipoEtapa = idTipoEtapa;
    }

    public Long getIdSubtipoEtapa() {
        return idSubtipoEtapa;
    }

    public void setIdSubtipoEtapa(Long idSubtipoEtapa) {
        this.idSubtipoEtapa = idSubtipoEtapa;
    }

    public String getNmEtapaAvaliacao() {
        return nmEtapaAvaliacao;
    }

    public void setNmEtapaAvaliacao(String nmEtapaAvaliacao) {
        this.nmEtapaAvaliacao = nmEtapaAvaliacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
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

    public boolean isNotaAssociada() {
        return notaAssociada;
    }

    public void setNotaAssociada(boolean notaAssociada) {
        this.notaAssociada = notaAssociada;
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
