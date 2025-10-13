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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 *
 */
@Entity
@Table(name="sol_cadastro_alteracao", schema="ppg_gestao")
public class SolicitacaoCadastroAlteracao implements PersistDBLog {

    /** Identificador da entidade */
    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_sol_cadastro_alteracao", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="id_sol_cadastro_alteracao")
    private long id;

    /** Representa a solicitação do coordenador */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_solicitacao")
    private SolicitacaoCoordenador solicitacao;

    @Column(name="DS_CONTEUDO_ORIGEM")
    private String conteudoOrigem;

    @Column(name="DS_CONTEUDO_DESTINO")
    private String conteudoDestino;

    @Column(name="CD_TIPO_ENTIDADE")
    private Long codigoTipoEntidade;

    @Column(name="CD_ENTIDADE_ID")
    private Long idEntidade;

    @Column(name="CD_CAMPO")
    private Long codigoCampo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="DH_EXECUCAO")
    private Date dataExecucao;

    /** Data e Hora da ultima alteração feita na entidade */
    @Column(name="dh_ultima_alteracao")
    private Date dhUltimaAlteracao;

    /** Usuário que fez ultima alteração na entidade */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    @Column(name="IN_APROVADO")
    private Boolean aprovado;

    @Transient
    private Programa programa;
    @Transient
    private Curso curso;
    @Transient
    private String simNaoSelecione;

    public String getDescricaoEntidade() {
        if( ! ValidatorUtil.isEmpty(codigoTipoEntidade)) {
            if( codigoTipoEntidade == TipoEntidadeSolicitacao.PROGRAMA ) {
                return "Programa";
            } else if(codigoTipoEntidade == TipoEntidadeSolicitacao.CURSO) {
                if(ValidatorUtil.isNotEmpty(curso) && ValidatorUtil.isNotEmpty(curso.getNome())
                        && ValidatorUtil.isNotEmpty(curso.getGrauAcademico()) && ValidatorUtil.isNotEmpty(curso.getGrauAcademico().getDenominacao())) {
                    return curso.getDescricao();
                }
                return "Curso";
            }
        }
        return "";
    }

    public String getDescricaoAprovado() {
        return aprovado != null && aprovado ? "SIM" : "NÃO";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public SolicitacaoCoordenador getSolicitacao() {
        return solicitacao;
    }

    public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
        this.solicitacao = solicitacao;
    }

    public String getConteudoOrigem() {
        return conteudoOrigem;
    }

    public void setConteudoOrigem(String conteudoOrigem) {
        this.conteudoOrigem = conteudoOrigem;
    }

    public String getConteudoDestino() {
        return conteudoDestino;
    }

    public void setConteudoDestino(String conteudoDestino) {
        this.conteudoDestino = conteudoDestino;
    }

    public Long getCodigoTipoEntidade() {
        return codigoTipoEntidade;
    }

    public void setCodigoTipoEntidade(Long codigoTipoEntidade) {
        this.codigoTipoEntidade = codigoTipoEntidade;
    }

    public Long getIdEntidade() {
        return idEntidade;
    }

    public void setIdEntidade(Long idEntidade) {
        this.idEntidade = idEntidade;
    }

    public Long getCodigoCampo() {
        return codigoCampo;
    }

    public void setCodigoCampo(Long codigoCampo) {
        this.codigoCampo = codigoCampo;
    }

    public Date getDataExecucao() {
        return dataExecucao;
    }

    public void setDataExecucao(Date dataExecucao) {
        this.dataExecucao = dataExecucao;
    }

    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }

    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {    this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;  }

    public Programa getPrograma() {    return programa; }

    public void setPrograma(Programa programa) {    this.programa = programa;  }

    public Curso getCurso() {      return curso;  }

    public void setCurso(Curso curso) {    this.curso = curso;  }

    public Boolean getAprovado() {   return aprovado;   }

    public void setAprovado(Boolean aprovado) {   this.aprovado = aprovado;  }

    public String getSimNaoSelecione() {
        return simNaoSelecione;
    }

    public void setSimNaoSelecione(String simNaoSelecione) {
        this.simNaoSelecione = simNaoSelecione;
        if(this.simNaoSelecione.equalsIgnoreCase("SIM")) {
            this.aprovado = true;
        }
        if(this.simNaoSelecione.equalsIgnoreCase("NÃO") || this.simNaoSelecione.equalsIgnoreCase("--SELECIONE--")) {
            this.aprovado = false;
        }
    }

}
