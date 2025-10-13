package br.gov.capes.sucupira.gestaoppg.dto;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Date;

import br.gov.capes.arq.util.ValidatorUtil;

public class PortariaPerdaEficaciaDTO {
    private Long idPortaria;
    private String nrPortaria;
    private Date dtPublicacao;
    private String nmAssuntoNormativo;
    private String nmTipoAssuntoNormativo;
    private Long idInstituicaoEnsino;
    private String sgInstituicaoEnsino;
    private String nmPessoa;
    private Long idPrograma;
    private String nmPrograma;
    private String cdPorgramaPPG;
    private String nmProgramaModalidade;
    private String nmAreaAvaliacao;
    private Long nrSolicitacao;
    private Long anSolicitacao;
    private Long idCurso;
    private Long idNivelAcademico;
    private String nmNivelAcademico;

    public Long getIdPortaria() {
        return idPortaria;
    }

    public void setIdPortaria(Long idPortaria) {
        this.idPortaria = idPortaria;
    }

    public String getNrPortaria() {
        return nrPortaria;
    }

    public void setNrPortaria(String nrPortaria) {
        this.nrPortaria = nrPortaria;
    }

    public Date getDtPublicacao() {
        return dtPublicacao;
    }

    public void setDtPublicacao(Date dtPublicacao) {
        this.dtPublicacao = dtPublicacao;
    }

    public String getNmAssuntoNormativo() {
        return nmAssuntoNormativo;
    }

    public void setNmAssuntoNormativo(String nmAssuntoNormativo) {
        this.nmAssuntoNormativo = nmAssuntoNormativo;
    }

    public String getNmTipoAssuntoNormativo() {
        return nmTipoAssuntoNormativo;
    }

    public void setNmTipoAssuntoNormativo(String nmTipoAssuntoNormativo) {
        this.nmTipoAssuntoNormativo = nmTipoAssuntoNormativo;
    }

    public Long getIdInstituicaoEnsino() {
        return idInstituicaoEnsino;
    }

    public void setIdInstituicaoEnsino(Long idInstituicaoEnsino) {
        this.idInstituicaoEnsino = idInstituicaoEnsino;
    }

    public String getSgInstituicaoEnsino() {
        return sgInstituicaoEnsino;
    }

    public void setSgInstituicaoEnsino(String sgInstituicaoEnsino) {
        this.sgInstituicaoEnsino = sgInstituicaoEnsino;
    }

    public String getNmPessoa() {
        return nmPessoa;
    }

    public void setNmPessoa(String nmPessoa) {
        this.nmPessoa = nmPessoa;
    }

    public Long getIdPrograma() {
        return idPrograma;
    }

    public void setIdPrograma(Long idPrograma) {
        this.idPrograma = idPrograma;
    }

    public String getNmPrograma() {
        return nmPrograma;
    }

    public void setNmPrograma(String nmPrograma) {
        this.nmPrograma = nmPrograma;
    }

    public String getCdPorgramaPPG() {
        return cdPorgramaPPG;
    }

    public void setCdPorgramaPPG(String cdPorgramaPPG) {
        this.cdPorgramaPPG = cdPorgramaPPG;
    }

    public String getNmProgramaModalidade() {
        return nmProgramaModalidade;
    }

    public void setNmProgramaModalidade(String nmProgramaModalidade) {
        this.nmProgramaModalidade = nmProgramaModalidade;
    }

    public String getNmAreaAvaliacao() {
        return nmAreaAvaliacao;
    }

    public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
        this.nmAreaAvaliacao = nmAreaAvaliacao;
    }

    public Long getNrSolicitacao() {
        return nrSolicitacao;
    }

    public void setNrSolicitacao(Long nrSolicitacao) {
        this.nrSolicitacao = nrSolicitacao;
    }

    public Long getAnSolicitacao() {
        return anSolicitacao;
    }

    public void setAnSolicitacao(Long anSolicitacao) {
        this.anSolicitacao = anSolicitacao;
    }

    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(Long idCurso) {
        this.idCurso = idCurso;
    }

    public Long getIdNivelAcademico() {
        return idNivelAcademico;
    }

    public void setIdNivelAcademico(Long idNivelAcademico) {
        this.idNivelAcademico = idNivelAcademico;
    }

    public String getNmNivelAcademico() {
        return nmNivelAcademico;
    }

    public void setNmNivelAcademico(String nmNivelAcademico) {
        this.nmNivelAcademico = nmNivelAcademico;
    }

    public String getNumeroAno(){
        return nrSolicitacao + "/" + anSolicitacao;
    }

    /**
     * Retorna Sigla do Nome de uma Pessoa
     *
     * @return
     */
    public String getNomeSigla(){
        String nomeSigla = "";
        if(!isEmpty(getNmPessoa()))
            nomeSigla += getNmPessoa();
        if(!isEmpty(getSgInstituicaoEnsino()))
            nomeSigla += " ("+getSgInstituicaoEnsino()+")";
        return nomeSigla;
    }

    /**
     * Retorna a Descrição do programa de pós-graduação
     *
     * @return
     */
    public String getDescricao() {

        if(  ValidatorUtil.isEmpty(getNmPrograma()) && ValidatorUtil.isEmpty(getCdPorgramaPPG()) ) {
            return "";
        }
        if( ! ValidatorUtil.isEmpty(getNmPrograma()) && ! ValidatorUtil.isEmpty(getCdPorgramaPPG()) ) {
            return getNmPrograma() + " (" + getCdPorgramaPPG() + ")";
        }

        if( ! ValidatorUtil.isEmpty(getNmPrograma())  ) {
            return getNmPrograma();
        }

        if( ! ValidatorUtil.isEmpty(getCdPorgramaPPG())  ) {
            return getCdPorgramaPPG();
        }

        return "";

    }
}
