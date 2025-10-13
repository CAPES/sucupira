package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * Representa o arquivo público do qualis de uma determinada área de avaliação e evento de classificação.
 *
 * @author Marconi costa
 *
 */
@Entity
@Table(name="arquivo_publico_qualis_evento", schema="ppg_classificacao_producao")
public class ArquivoPublicoQualisEventos implements PersistDBLog{

    /** Identificador da entidade */
    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_arquivo_publico_qualis", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="id_arquivo_publico_qualis")
    private long id;

    /** Indica o evento em que foi gerado esse arquivo. */
    @Fetch(FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_evento_classificacao")
    private EventoClassificacao evento;

    /** Indica a área de avaliação em que foi gerado esse arquivo. */
    @Fetch(FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_area_avaliacao")
    private AreaAvaliacao area;

    /** Representa o documento */
    @Column(name="id_documento")
    private long idDocumento;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="dh_cadastro")
    private Date dataCadastro;

    /** Usuário que realizou a última alteração */
    @Column(name="ds_usuario_ultima_alteracao")
    private String dsUsuarioUltimaAlteracao;

    /** Data e hora da última alteração */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="dh_ultima_alteracao")
    private Date dhUltimaAlteracao;

    /** Transient que representa um documento */
    @Transient
    private Arquivo documento;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public EventoClassificacao getEvento() {
        return evento;
    }

    public void setEvento(EventoClassificacao evento) {
        this.evento = evento;
    }

    public AreaAvaliacao getArea() {
        return area;
    }

    public void setArea(AreaAvaliacao area) {
        this.area = area;
    }

    public long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public Date getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(Date dataCadastro) {
        this.dataCadastro = dataCadastro;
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

    public Arquivo getDocumento() {
        return documento;
    }

    public void setDocumento(Arquivo documento) {
        this.documento = documento;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = (int) (prime * result + id);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == null)
            return false;

        if(obj instanceof ArquivoPublicoQualis){
            if(this.getId() != 0)
                return ((ArquivoPublicoQualis)obj).getId() == this.getId();
        }
        return false;
    }

}