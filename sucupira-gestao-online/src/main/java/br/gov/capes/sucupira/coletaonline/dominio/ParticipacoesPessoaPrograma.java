package br.gov.capes.sucupira.coletaonline.dominio;

import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

public class ParticipacoesPessoaPrograma extends PessoaCategoriaPrograma {

    private Long idPessoa;
    private Long idPrograma;
    private RelacionamentoPessoa relacionamentoPessoa;

    @Override
    public TipoPapelPessoa getCategoria() {
        return relacionamentoPessoa.getSubPapel().getTipoPapel();
    }

    @Override
    public void setCategoria(TipoPapelPessoa tipo) {
        getRelacionamentoPessoa().getSubPapel().setTipoPapel(tipo);
    }

    @Override
    public void setRelacionamento(RelacionamentoPessoa rel) {
        setRelacionamentoPessoa(rel);
    }

    public ParticipacoesPessoaPrograma(Long idPessoa, Long idPrograma, RelacionamentoPessoa relacionamentoPessoa) {
        this.idPessoa = idPessoa;
        this.idPrograma = idPrograma;
        this.relacionamentoPessoa = relacionamentoPessoa;
    }

    public Long getIdPessoa() {
        return idPessoa;
    }

    public void setIdPessoa(Long idPessoa) {
        this.idPessoa = idPessoa;
    }

    public Long getIdPrograma() {
        return idPrograma;
    }

    public void setIdPrograma(Long idPrograma) {
        this.idPrograma = idPrograma;
    }

    public RelacionamentoPessoa getRelacionamentoPessoa() {
        return relacionamentoPessoa;
    }

    public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
        this.relacionamentoPessoa = relacionamentoPessoa;
    }
}