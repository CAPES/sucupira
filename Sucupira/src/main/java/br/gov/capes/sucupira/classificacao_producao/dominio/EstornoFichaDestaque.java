package br.gov.capes.sucupira.classificacao_producao.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name = "ESTORNO_FICHA_DESTAQUE", schema = "PPG_CLASSIFICACAO_PRODUCAO")
public class EstornoFichaDestaque implements PersistDBLog {


    public static final String SOLICITADA = "S";
    public static final String SOLICITADA_DESC = "Solicitada";

    public static final String ESTORNADA = "E";
    public static final String ESTORNADA_DESC = "Estornada";

    public static final String RECUSADA = "R";
    public static final String RECUSADA_DESC = "Recusada";


    @Id
    @SequenceGenerator(name = "seqEstornoFichaDestaque", sequenceName = "PPG_CLASSIFICACAO_PRODUCAO.SQ_ESTORNO_FICHA_DESTAQUE", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqEstornoFichaDestaque")
    @Column(name = "ID_ESTORNO_FICHA_DESTAQUE", nullable = false)
    private long id;

    @ManyToOne
    @Fetch(FetchMode.JOIN)
    @JoinColumn(name = "ID_FICHA_DESTAQUE_PREENCHIDA")
    private FichaDestaquePreenchida fichaDestaquePreenchida;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DH_SOLICITACAO_ESTORNO", nullable = false)
    private Date dhSolicitacaoEstorno;

    @Column(name = "DS_USUARIO_SOLICITANTE", nullable = false)
    private String dsUsuarioSolicitante;

    @Column(name = "ST_ESTORNO_FICHA", nullable = false)
    private String situacaoEstornoFicha;

    @Column(name = "TX_JUSTIFICATIVA_ESTORNO")
    private String justificativaEstorno;

    @Column(name = "TX_MOTIVO_SOLICITACAO", nullable = false)
    private String motivoSolicitacao;

    @Column(name = "DS_USUARIO_ULTIMA_ALTERACAO", nullable = false)
    private String dsUsuarioUltimaAlteracao;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DH_ULTIMA_ALTERACAO", nullable = false)
    private Date dhUltimaAlteracao;


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public FichaDestaquePreenchida getFichaDestaquePreenchida() {
        return fichaDestaquePreenchida;
    }

    public void setFichaDestaquePreenchida(FichaDestaquePreenchida fichaDestaquePreenchida) {
        this.fichaDestaquePreenchida = fichaDestaquePreenchida;
    }

    public Date getDhSolicitacaoEstorno() {
        return dhSolicitacaoEstorno;
    }

    public void setDhSolicitacaoEstorno(Date dhSolicitacaoEstorno) {
        this.dhSolicitacaoEstorno = dhSolicitacaoEstorno;
    }

    public String getDsUsuarioSolicitante() {
        return dsUsuarioSolicitante;
    }

    public void setDsUsuarioSolicitante(String dsUsuarioSolicitante) {
        this.dsUsuarioSolicitante = dsUsuarioSolicitante;
    }

    public String getSituacaoEstornoFicha() {
        return situacaoEstornoFicha;
    }

    public void setSituacaoEstornoFicha(String situacaoEstornoFicha) {
        this.situacaoEstornoFicha = situacaoEstornoFicha;
    }

    public boolean isEstornada() {
        return situacaoEstornoFicha != null && situacaoEstornoFicha.equals(ESTORNADA);
    }

    public boolean isSolicitada() {
        return situacaoEstornoFicha != null && situacaoEstornoFicha.equals(SOLICITADA);
    }

    public boolean isRecusada() {
        return situacaoEstornoFicha != null && situacaoEstornoFicha.equals(RECUSADA);
    }


    public String getMotivoSolicitacao() {
        return motivoSolicitacao;
    }

    public void setMotivoSolicitacao(String motivoSolicitacao) {
        this.motivoSolicitacao = motivoSolicitacao;
    }

    public String getJustificativaEstorno() {
        return justificativaEstorno;
    }

    public void setJustificativaEstorno(String justificativaEstorno) {
        this.justificativaEstorno = justificativaEstorno;
    }
}
