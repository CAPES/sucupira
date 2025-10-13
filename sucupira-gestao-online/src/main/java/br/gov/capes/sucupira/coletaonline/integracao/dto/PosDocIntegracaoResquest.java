package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class PosDocIntegracaoResquest {
    private String id;
    private String pessoaId;
    private String programaId;
    private String instituicaoEnsinoId;
    private String instituicaoEnsinoOrigemId;
    private String dataInicioVinculo;
    private String dataFimVinculo;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPessoaId() {
        return pessoaId;
    }

    public void setPessoaId(String pessoaId) {
        this.pessoaId = pessoaId;
    }

    public String getProgramaId() {
        return programaId;
    }

    public void setProgramaId(String programaId) {
        this.programaId = programaId;
    }

    public String getInstituicaoEnsinoId() {
        return instituicaoEnsinoId;
    }

    public void setInstituicaoEnsinoId(String instituicaoEnsinoId) {
        this.instituicaoEnsinoId = instituicaoEnsinoId;
    }

    public String getInstituicaoEnsinoOrigemId() {
        return instituicaoEnsinoOrigemId;
    }

    public void setInstituicaoEnsinoOrigemId(String instituicaoEnsinoOrigemId) {
        this.instituicaoEnsinoOrigemId = instituicaoEnsinoOrigemId;
    }

    public String getDataInicioVinculo() {
        return dataInicioVinculo;
    }

    public void setDataInicioVinculo(String dataInicio) {
        this.dataInicioVinculo = dataInicio;
    }

    public String getDataFimVinculo() {
        return dataFimVinculo;
    }

    public void setDataFimVinculo(String dataFim) {
        this.dataFimVinculo = dataFim;
    }
}
