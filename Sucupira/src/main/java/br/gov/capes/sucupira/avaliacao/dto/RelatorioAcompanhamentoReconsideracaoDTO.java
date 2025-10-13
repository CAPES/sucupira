package br.gov.capes.sucupira.avaliacao.dto;

import com.google.gson.Gson;

public class RelatorioAcompanhamentoReconsideracaoDTO {
    /*
        CD_PROGRAMA_PPG
        NM_PROGRAMA
        PROF
        ID_IES
        CD_IES
        SIGLA_IES
        NM_IES
        ID_AREA_AVALIACAO
        NM_AREA_AVALIACAO
        CD_COLEGIO
        NM_COLEGIO
        MODALIDADE_PPG
        FORMA_ASSOCIATIVA
        SITUACAO_FICHA
        NOTA_DA_COMISSAO_AVALIACAO,
        NOTA_CTC_AVALIACAO,
        NOTA_DA_COMISSAO_RECONSIDERACAO,
        NOTA_CTC_RECONSIDERACAO,
        TX_JUSTIFICATIVA_CTC
        NM_CONSULTOR_FINAL

     */


    private String cdPrograma;
    private String nmPrograma;
    private String prof;
    private Long idIes;
    private String cdIes;
    private String siglaIes;
    private String nmIes;
    private Long idAreaAvaliacao;
    private String nmAreaAvaliacao;
    private String cdColegio;
    private String nmColegio;
    private String modalidadePPG;
    private String formaAssociativa;
    private String situacaoFicha;
    private Long notaDaComissaoAvaliacao;
    private Long notaCTCAvaliacao;
    private Long notaComissaoReconsideracao;
    private Long notaCTCReconsideracao;
    private String parecer1;
    private Long nota1;
    private String aprovado1;
    private String nmConsultor1;
    private String parecer2;
    private Long nota2;
    private String aprovado2;
    private String nmConsultor2;
    private String parecerFinal;
    private Long notaFinal;
    private String aprovadoFinal;
    private String nmConsultorFinal;
    private String txJustificativaCTC;

    public String getCdPrograma() {
        return cdPrograma;
    }

    public void setCdPrograma(String cdPrograma) {
        this.cdPrograma = cdPrograma;
    }

    public String getNmPrograma() {
        return nmPrograma;
    }

    public void setNmPrograma(String nmPrograma) {
        this.nmPrograma = nmPrograma;
    }

    public String getProf() {
        return prof;
    }

    public void setProf(String prof) {
        this.prof = prof;
    }

    public Long getIdIes() {
        return idIes;
    }

    public void setIdIes(Long idIes) {
        this.idIes = idIes;
    }

    public String getCdIes() {
        return cdIes;
    }

    public void setCdIes(String cdIes) {
        this.cdIes = cdIes;
    }

    public String getSiglaIes() {
        return siglaIes;
    }

    public void setSiglaIes(String siglaIes) {
        this.siglaIes = siglaIes;
    }

    public String getNmIes() {
        return nmIes;
    }

    public void setNmIes(String nmIes) {
        this.nmIes = nmIes;
    }

    public Long getIdAreaAvaliacao() {
        return idAreaAvaliacao;
    }

    public void setIdAreaAvaliacao(Long idAreaAvaliacao) {
        this.idAreaAvaliacao = idAreaAvaliacao;
    }

    public String getNmAreaAvaliacao() {
        return nmAreaAvaliacao;
    }

    public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
        this.nmAreaAvaliacao = nmAreaAvaliacao;
    }

    public String getCdColegio() {
        return cdColegio;
    }

    public void setCdColegio(String cdColegio) {
        this.cdColegio = cdColegio;
    }

    public String getNmColegio() {
        return nmColegio;
    }

    public void setNmColegio(String nmColegio) {
        this.nmColegio = nmColegio;
    }

    public String getModalidadePPG() {
        return modalidadePPG;
    }

    public void setModalidadePPG(String modalidadePPG) {
        this.modalidadePPG = modalidadePPG;
    }

    public String getFormaAssociativa() {
        return formaAssociativa;
    }

    public void setFormaAssociativa(String formaAssociativa) {
        this.formaAssociativa = formaAssociativa;
    }

    public String getSituacaoFicha() {
        return situacaoFicha;
    }

    public void setSituacaoFicha(String situacaoFicha) {
        this.situacaoFicha = situacaoFicha;
    }

    public String getParecer1() {
        return parecer1;
    }

    public void setParecer1(String parecer1) {
        this.parecer1 = parecer1;
    }

    public Long getNota1() {
        return nota1;
    }

    public void setNota1(Long nota1) {
        this.nota1 = nota1;
    }

    public String getAprovado1() {
        return aprovado1;
    }

    public void setAprovado1(String aprovado1) {
        this.aprovado1 = aprovado1;
    }

    public String getNmConsultor1() {
        return nmConsultor1;
    }

    public void setNmConsultor1(String nmConsultor1) {
        this.nmConsultor1 = nmConsultor1;
    }

    public String getParecer2() {
        return parecer2;
    }

    public void setParecer2(String parecer2) {
        this.parecer2 = parecer2;
    }

    public Long getNota2() {
        return nota2;
    }

    public void setNota2(Long nota2) {
        this.nota2 = nota2;
    }

    public String getAprovado2() {
        return aprovado2;
    }

    public void setAprovado2(String aprovado2) {
        this.aprovado2 = aprovado2;
    }

    public String getNmConsultor2() {
        return nmConsultor2;
    }

    public void setNmConsultor2(String nmConsultor2) {
        this.nmConsultor2 = nmConsultor2;
    }

    public String getParecerFinal() {
        return parecerFinal;
    }

    public void setParecerFinal(String parecerFinal) {
        this.parecerFinal = parecerFinal;
    }

    public Long getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(Long notaFinal) {
        this.notaFinal = notaFinal;
    }

    public String getAprovadoFinal() {
        return aprovadoFinal;
    }

    public void setAprovadoFinal(String aprovadoFinal) {
        this.aprovadoFinal = aprovadoFinal;
    }

    public String getNmConsultorFinal() {
        return nmConsultorFinal;
    }

    public void setNmConsultorFinal(String nmConsultorFinal) {
        this.nmConsultorFinal = nmConsultorFinal;
    }


    public static void main(String[] args) {
        String strCampo = "[{\"ordem\":1,\"texto\":\"TESTE.\",\"aprovacaoMestrado\":true,\"notaMestrado\":5,\"aprovacaoDoutorado\":false,\"notaDoutorado\":0,\"pessoa\":21423,\"parecerFinal\":false},{\"ordem\":2,\"texto\":\"TESTE.\",\"aprovacaoMestrado\":true,\"notaMestrado\":5,\"aprovacaoDoutorado\":false,\"notaDoutorado\":0,\"pessoa\":21423,\"parecerFinal\":false},{\"ordem\":0,\"texto\":\"TESTE.\",\"aprovacaoMestrado\":true,\"notaMestrado\":5,\"aprovacaoDoutorado\":false,\"notaDoutorado\":0,\"pessoa\":21423,\"parecerFinal\":true}]";
        Gson gson = new Gson();

        System.out.println(gson.toJson(strCampo));


    }

    public String getTxJustificativaCTC() {
        return txJustificativaCTC;
    }

    public void setTxJustificativaCTC(String txJustificativaCTC) {
        this.txJustificativaCTC = txJustificativaCTC;
    }


    public Long getNotaDaComissaoAvaliacao() {
        return notaDaComissaoAvaliacao;
    }

    public void setNotaDaComissaoAvaliacao(Long notaDaComissaoAvaliacao) {
        this.notaDaComissaoAvaliacao = notaDaComissaoAvaliacao;
    }

    public Long getNotaCTCAvaliacao() {
        return notaCTCAvaliacao;
    }

    public void setNotaCTCAvaliacao(Long notaCTCAvaliacao) {
        this.notaCTCAvaliacao = notaCTCAvaliacao;
    }

    public Long getNotaComissaoReconsideracao() {
        return notaComissaoReconsideracao;
    }

    public void setNotaComissaoReconsideracao(Long notaComissaoReconsideracao) {
        this.notaComissaoReconsideracao = notaComissaoReconsideracao;
    }

    public Long getNotaCTCReconsideracao() {
        return notaCTCReconsideracao;
    }

    public void setNotaCTCReconsideracao(Long notaCTCReconsideracao) {
        this.notaCTCReconsideracao = notaCTCReconsideracao;
    }


}
