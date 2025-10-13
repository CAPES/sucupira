package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(schema="PPG_GESTAO",name="REGIMENTO_INTERNO_PROGRAMA")
public class RegimentoInternoPrograma implements PersistDBLog, EntidadeArquivo {

    public static final long LIMITE_TAMANHO_ARQUIVO = 5242880;


    /** Identificador da entidade */
    @Id
    @Column(name = "ID_REGIMENTO_INTERNO_PROGRAMA")
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_REGIMENTO_INTERNO_PROGRAMA", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    private long id;

    /**
     * Identificador do programa ao qual o Regimento pertence;
     */
    @Column(name="ID_PROGRAMA")
    private Long idPrograma;

    /**
     * Nome do arquivo do Regimento;
     * */
    @Column(name="NM_ARQUIVO")
    private String nmArquivo;

    /**
     * Data de cadastramento do Regimento;
     */
    @Column(name="DT_CADASTRO")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dtCAdastro;

    /**
     * Responsável pelo cadastramento do Regimento
     */
    @Column(name="DS_RESPONSAVEL_CADASTRO")
    private String dsResponsavelCadastro;

    /** Indica se é o documento refere-se ao regimento do programa de pós-graduação quanto ao
     * atendimento da portaria 133/2023*/
    @Column(name="IN_ACUMULO_BOLSA")
    boolean inAcumuloBolsa;

    /** Identificador do documento anexado na base DOC.DOCUMENTO */
    @Column(name="ID_DOCUMENTO")
    private long idDocumento;

    /**
     * Descrição do usuário responsável pela última alteração;
     */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    /**
     * Data e hora da última alteração;
     */
    @Column(name="DH_ULTIMA_ALTERACAO")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dhUltimaAlteracao;

    @Column(name="DT_VIGENCIA")
    private Date dtVigencia;

    /** Arquivo anexado */
    @Transient
    private Arquivo arquivo;

    public Date getDtVigencia() {
        return dtVigencia;
    }

    public void setDtVigencia(Date dtVigencia) {
        this.dtVigencia = dtVigencia;
    }

    @Override
    public Arquivo getArquivo() {

        return this.arquivo;
    }

    @Override
    public void setArquivo(Arquivo a) {
        this.arquivo = a;
    }

    @Override
    public long getIdDocumento() {
        return idDocumento;
    }

    @Override
    public Long getLimiteArquivo() {
        return (LIMITE_TAMANHO_ARQUIVO)/(1024^2);
    }

    @Override
    public void setLimiteArquivo(Long limite) {

    }


    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return this.dsUsuarioUltimaAlteracao;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {

        this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;

    }

    @Override
    public Date getDhUltimaAlteracao() {
        return this.dhUltimaAlteracao;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }

    public Long getIdPrograma() {
        return idPrograma;
    }

    public void setIdPrograma(Long idPrograma) {
        this.idPrograma = idPrograma;
    }

    public String getNmArquivo() {
        return nmArquivo;
    }

    public void setNmArquivo(String nmArquivo) {
        this.nmArquivo = nmArquivo;
    }

    public Date getDtCAdastro() {
        return dtCAdastro;
    }

    public void setDtCAdastro(Date dtCAdastro) {
        this.dtCAdastro = dtCAdastro;
    }

    public String getDsResponsavelCadastro() {
        return dsResponsavelCadastro;
    }

    public void setDsResponsavelCadastro(String dsResponsavelCadastro) {
        this.dsResponsavelCadastro = dsResponsavelCadastro;
    }

    public boolean isInAcumuloBolsa() {
        return inAcumuloBolsa;
    }

    public void setInAcumuloBolsa(boolean inAcumuloBolsa) {
        this.inAcumuloBolsa = inAcumuloBolsa;
    }

    public void setIdDocumento(long idDocumento) {
        this.idDocumento = idDocumento;
    }


    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
