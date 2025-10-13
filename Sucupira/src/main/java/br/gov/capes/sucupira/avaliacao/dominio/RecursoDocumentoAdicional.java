package br.gov.capes.sucupira.avaliacao.dominio;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.corporativo.dominio.TipoDocumento;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(schema="PPG_AVALIACAO",name="RECURSO_DOCUMENTO_ADICIONAL")
public class RecursoDocumentoAdicional implements EntidadeArquivo {

    public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;

    public static final List<String> EXTENSOES_COMPATIVEIS = new ArrayList<String>(){
        {
            add("doc");add("docx");add("odt");add("pdf");
        }
    };

    public static final long TIPO_DOCUMENTO = TipoDocumento.OFICIO_SOLICITACAO_REVISAO_NOTA;

    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO_DOCUMENTO_ADICIONAL", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_RECURSO_DOCUMENTO_ADICIONAL",nullable=false)
    private long id;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ID_RECURSO_INFORMACAO_ADICIONAL")
    private RecursoInformacaoAdicional recursoInformacaoAdicional;

    @Column(name="TP_RECURSO_DOCUMENTO")
    private int tipoRecursoDocumento;

    @Column(name="ID_DOCUMENTO")
    private long idDocumento;

    @Column(name="IN_EXIBIR_PORTAL_PUBLICO")
    private Boolean exibirPortalPublico;

    @Transient
    private Arquivo arquivo;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public Arquivo getArquivo() {
        return arquivo;
    }

    public void setArquivo(Arquivo arquivo) {
        this.arquivo = arquivo;
    }

    public Long getLimiteArquivo() {
        return TAMANHO_MAXIMO_ARQUIVO_BYTE;
    }

    public void setLimiteArquivo(Long limite) {
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (id ^ (id >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        RecursoDocumentoAdicional other = (RecursoDocumentoAdicional) obj;
        if (id != other.id)
            return false;
        return true;
    }

    public Boolean getExibirPortalPublico() {
        return exibirPortalPublico;
    }

    public void setExibirPortalPublico(Boolean exibirPortalPublico) {
        this.exibirPortalPublico = exibirPortalPublico;
    }

    public String getTituloTipoRecursoDocumento() {
        return TipoRecursoDocumento.getTipoRecursoDocumento(tipoRecursoDocumento).getNome();
    }

    public int getTipoRecursoDocumento() {
        return tipoRecursoDocumento;
    }

    public void setTipoRecursoDocumento(int tipoRecursoDocumento) {
        this.tipoRecursoDocumento = tipoRecursoDocumento;
    }

    public RecursoInformacaoAdicional getRecursoInformacaoAdicional() {
        return recursoInformacaoAdicional;
    }

    public void setRecursoInformacaoAdicional(RecursoInformacaoAdicional recursoInformacaoAdicional) {
        this.recursoInformacaoAdicional = recursoInformacaoAdicional;
    }
}
