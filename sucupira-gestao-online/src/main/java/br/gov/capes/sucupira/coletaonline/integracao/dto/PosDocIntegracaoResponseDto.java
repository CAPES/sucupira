package br.gov.capes.sucupira.coletaonline.integracao.dto;

import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;

import java.text.SimpleDateFormat;


public class PosDocIntegracaoResponseDto {

    // Dados do Pós-Doc
    private String id;
    private String pessoaId;
    private String programaId;
    private String instituicaoEnsinoId;
    private String instituicaoEnsinoOrigemId;
    private String vinculoPosdocId;


    public PosDocIntegracaoResponseDto() {
    }

    /**
     * Construtor que converte uma entidade PosDoc e o vínculo específico
     * que foi processado para o DTO de resposta.
     *
     * @param posDoc            A entidade PosDoc persistida.
     * @param vinculoProcessado O vínculo que foi criado ou alterado nesta requisição.
     */
    public PosDocIntegracaoResponseDto(PosDoc posDoc, PosDocVinculo vinculoProcessado) {
        this.id = String.valueOf(posDoc.getId());

        if(posDoc.getPessoa() != null) {
            this.pessoaId = String.valueOf(posDoc.getPessoa().getId());
        }

        if (posDoc.getPrograma() != null) {
            this.programaId = String.valueOf(posDoc.getPrograma().getId());
        }

        if (posDoc.getProgramaInstituicaoEnsino() != null && posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino() != null) {
            this.instituicaoEnsinoId = String.valueOf(posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
        }

        if (posDoc.getInstituicaoEnsinoOrigem() != null) {
            this.instituicaoEnsinoOrigemId = String.valueOf(posDoc.getInstituicaoEnsinoOrigem().getId());
        }

        if (vinculoProcessado != null) {
            this.vinculoPosdocId = String.valueOf(vinculoProcessado.getId());
        }
    }

    // Getters e Setters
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

    public String getVinculoPosdocId() {
        return vinculoPosdocId;
    }

    public void setVinculoPosdocId(String vinculoPosdocId) {
        this.vinculoPosdocId = vinculoPosdocId;
    }

}
