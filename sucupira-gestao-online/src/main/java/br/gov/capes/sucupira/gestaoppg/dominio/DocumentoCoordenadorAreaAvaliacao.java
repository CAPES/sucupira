package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * Entidade Responsável por lidar com a exibição em lista de arquivos de area de avaliação
 */
@Entity
@Table(schema = "ppg_avaliacao", name = "DOCUMENTO_COORDENADOR_AREA_AVALIACAO")
public class DocumentoCoordenadorAreaAvaliacao implements PersistDBLog {

    /**
     * Identificador da entidade
     */
    @Id
    @Column(name = "ID_DOCUMENTO_COORD_AREA_AVALIACAO")
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_DOCUMENTO_COORDENADOR_AREA_AVALIACAO", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    private long id;

    /**
     * Identificador da area de avaliação na qual o documento pertence
     */
    @ManyToOne
    @Fetch(FetchMode.JOIN)
    @JoinColumn(name = "ID_AREA_AVALIACAO")
    private AreaAvaliacao areaAvaliacao;

    /**
     * Identificador do documento anexado na base DOC.DOCUMENTO
     */
    @Column(name = "ID_DOCUMENTO")
    private long idDocumento;

    /**
     * Nome do documento
     */
    @Transient
    private String nomeDocumento;

    /**
     * Ano de referencia do documento
     */
    @Column(name = "AN_DOCUMENTO")
    private Long anoDocumento;

    /**
     * Assunto do documento
     */
    @Column(name = "DS_ASSUNTO_DOCUMENTO")
    private String dsAssuntoDocumento;

    /**
     * Palavras chaves do documento
     */
    @Column(name = "DS_PALAVRA_CHAVE")
    private String dsPalavrachave;

    /**
     * Descrição do usuário responsável pela última alteração
     */
    @Column(name = "DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    /**
     * Data e hora da última alteração
     */
    @Column(name = "DH_ULTIMA_ALTERACAO")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dhUltimaAlteracao;

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public AreaAvaliacao getAreaAvaliacao() {
        return areaAvaliacao;
    }

    public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
        this.areaAvaliacao = areaAvaliacao;
    }

    public long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getNomeDocumento() {
        return nomeDocumento;
    }

    public void setNomeDocumento(String nomeDocumento) {
        this.nomeDocumento = nomeDocumento;
    }

    public Long getAnoDocumento() {
        return anoDocumento;
    }

    public void setAnoDocumento(Long anoDocumento) {
        this.anoDocumento = anoDocumento;
    }

    public String getDsAssuntoDocumento() {
        return dsAssuntoDocumento;
    }

    public void setDsAssuntoDocumento(String dsAssuntoDocumento) {
        this.dsAssuntoDocumento = dsAssuntoDocumento;
    }

    public String getDsPalavrachave() {
        return dsPalavrachave;
    }

    public void setDsPalavrachave(String dsPalavrachave) {
        this.dsPalavrachave = dsPalavrachave;
    }

    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
        this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
    }

    @Override
    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }
}
