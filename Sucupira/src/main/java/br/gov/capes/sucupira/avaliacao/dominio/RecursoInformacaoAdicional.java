package br.gov.capes.sucupira.avaliacao.dominio;

import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

import javax.persistence.*;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Entity
@Table(schema="PPG_AVALIACAO", name="RECURSO_INFORMACAO_ADICIONAL")
@Inheritance(strategy= InheritanceType.JOINED)
@DiscriminatorColumn(name="ID_TP_AVALIACAO", discriminatorType = DiscriminatorType.INTEGER)
public class RecursoInformacaoAdicional implements PersistDBLog, EntidadeComArquivo<RecursoDocumentoAdicional> {

    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO_INFORMACAO_ADICIONAL", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_RECURSO_INFORMACAO_ADICIONAL",nullable=false)
    private long id;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ID_RECURSO")
    private Recurso recurso;

    @OneToMany(fetch=FetchType.LAZY, mappedBy="recursoInformacaoAdicional")
    private List<RecursoDocumentoAdicional> documentos;

    @Column(name="NR_VERSAO",nullable=false)
    private int versao;

    @Column(name="CD_PROCESSO_SEI",nullable=false,length=17)
    private String numeroProcessoSei;

    @Lob
    @Column(name="TX_PARECER_ADICIONAL", columnDefinition="clob",length=32000)
    private String parecerAdicional;

    @Column(name="DT_INCLUSAO")
    @Temporal(TemporalType.DATE)
    private Date dataInclusao;

    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    @Column(name="DH_ULTIMA_ALTERACAO")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dhUltimaAlteracao;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Recurso getRecurso() {
        return recurso;
    }

    public void setRecurso(Recurso recurso) {
        this.recurso = recurso;
    }

    public int getVersao() {
        return versao;
    }

    public void setVersao(int versao) {
        this.versao = versao;
    }

    public String getNumeroProcessoSei() {
        return numeroProcessoSei;
    }

    public void setNumeroProcessoSei(String numeroProcessoSei) {
        this.numeroProcessoSei = numeroProcessoSei;
    }

    public String getParecerAdicional() {
        return parecerAdicional;
    }

    public void setParecerAdicional(String parecerAdicional) {
        this.parecerAdicional = parecerAdicional;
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

    public List<RecursoDocumentoAdicional> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<RecursoDocumentoAdicional> documentos) {
        this.documentos = documentos;
    }

    @Override
    public String getDescritorArquivo() {
        return "documento_recurso_-_"+getRecurso().getNumero()+"_"+getRecurso().getAno()+"_-_";
    }

    @Override
    public List<RecursoDocumentoAdicional> getArquivos() {
        return null;
    }

    @Override
    public List<RecursoDocumentoAdicional> getArquivosRemovidos() {
        return null;
    }

    public Date getDataInclusao() {
        return dataInclusao;
    }

    public void setDataInclusao(Date dataInclusao) {
        this.dataInclusao = dataInclusao;
    }
}
