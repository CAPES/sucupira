package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

@Entity
@Table(name="add_egresso", schema="PPG_COLETA")
public class AddEgresso implements PersistDBColeta {

    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_COLETA.SQ_ADD_EGRESSO", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_ADD_EGRESSO")
    private long id;

    /** Representa os principais dados do programa */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_FOTO_PROGRAMA_IES")
    private AddProgramaIes addProgramaIes;

    /** Representa os principais dados de programa */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_FOTO_PROGRAMA")
    private AddPrograma addPrograma;



    @Column(name="ID_EGRESSO")
    private long idEgresso;

    @Column(name="AN_EGRESSO")
    private long ano;


    /** Usuário que realizou a última alteração */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    /** Data e hora da última alteração */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="DH_ULTIMA_ALTERACAO")
    private Date dhUltimaAlteracao;

    /////////////////////////////////////
    /////////////////////////////////////

    /** Indica o nome do egresso */
    @Column(name="NM_PESSOA")
    private String nome;

    /** Identificador do Discente */
    @Column(name="ID_DISCENTE")
    private long idDiscente;

    /** Identificador da Pessoa */
    @Column(name="ID_PESSOA")
    private long idPessoa;

    /** Identificador do tipo de documento */
    @Column(name="ID_TP_IDENTIFICADOR")
    private long idTipoDocumento;

    /** Indica o tipo de Documento */
    @Column(name="NM_TP_IDENTIFICADOR")
    private String tipoDocumento;

    /** Indica o número de documento */
    @Column(name="NR_DOCUMENTO")
    private String numeroDocumento;

    /** Identificador dos Documentos (Passaporte) */
    @Column(name="ID_PAIS_IDENTIFICADOR")
    private long idPaisDocumento;

    /** Indica o documento associado ao país */
    @Column(name="NM_PAIS_IDENTIFICADOR")
    private String paisDocumento;

    /** Indica o nome abreviado */
    @Column(name="NM_ABNT")
    private String abreviatura;

    /** Identificador da nacionalidade */
    @Column(name="ID_PAIS_NACIONALIDADE")
    private long idPaisNacionalidade;

    /** Indica a nacionalidade */
    @Column(name="NM_PAIS_NACIONALIDADE")
    private String paisNacionalidade;

    /**Indica o gênero */
    @Column(name="TP_SEXO")
    private String sexo;

    /** Indica a Data de nascimento */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_NASCIMENTO")
    private Date dataNascimento;

    /** Indica o campo de email */
    @Column(name="DS_EMAIL")
    private String email;

    /** Identificador do grau acadêmico */
    @Column(name="ID_GRAU_ACADEMICO")
    private long idGrauAcademico;

    /** Indica o grau acadêmico */
    @Column(name="NM_GRAU_ACADEMICO")
    private String nmGrauAcademico;


    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public AddProgramaIes getAddProgramaIes() {
        return addProgramaIes;
    }

    public void setAddProgramaIes(AddProgramaIes addProgramaIes) {
        this.addProgramaIes = addProgramaIes;
    }

    public AddPrograma getAddPrograma() {
        return addPrograma;
    }

    public void setAddPrograma(AddPrograma addPrograma) {
        this.addPrograma = addPrograma;
    }

    public long getIdEgresso() {
        return idEgresso;
    }

    public void setIdEgresso(long idEgresso) {
        this.idEgresso = idEgresso;
    }

    public long getAno() {    return ano;   }

    public void setAno(long ano) {  this.ano = ano;   }

    public String getDescricaoSexo() {
        if( ValidatorUtil.isEmpty(sexo) ) {
            return "";
        } else {
            return sexo.equalsIgnoreCase("M") ? "Masculino": "Feminino";
        }
    }



    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {   this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;  }

    @Override
    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }

    public String getNmGrauAcademico() {    return nmGrauAcademico;  }

    public void setNmGrauAcademico(String nmGrauAcademico) {    this.nmGrauAcademico = nmGrauAcademico;  }

    public String getNome() {     return nome;   }

    public void setNome(String nome) {      this.nome = nome;   }

    public long getIdDiscente() {      return idDiscente;   }

    public void setIdDiscente(long idDiscente) {      this.idDiscente = idDiscente;   }

    public long getIdPessoa() {     return idPessoa;   }

    public void setIdPessoa(long idPessoa) {     this.idPessoa = idPessoa;  }

    public long getIdTipoDocumento() {      return idTipoDocumento;  }

    public void setIdTipoDocumento(long idTipoDocumento) {      this.idTipoDocumento = idTipoDocumento;   }

    public String getTipoDocumento() {      return tipoDocumento;   }

    public void setTipoDocumento(String tipoDocumento) {     this.tipoDocumento = tipoDocumento;   }

    public String getNumeroDocumento() {      return numeroDocumento;   }

    public void setNumeroDocumento(String numeroDocumento) {      this.numeroDocumento = numeroDocumento;   }

    public long getIdPaisDocumento() {     return idPaisDocumento;   }

    public void setIdPaisDocumento(long idPaisDocumento) {     this.idPaisDocumento = idPaisDocumento;  }

    public String getPaisDocumento() {    return paisDocumento;  }

    public void setPaisDocumento(String paisDocumento) {     this.paisDocumento = paisDocumento;   }

    public String getAbreviatura() {      return abreviatura;   }

    public void setAbreviatura(String abreviatura) {       this.abreviatura = abreviatura;   }

    public long getIdPaisNacionalidade() {      return idPaisNacionalidade;   }

    public void setIdPaisNacionalidade(long idPaisNacionalidade) {     this.idPaisNacionalidade = idPaisNacionalidade;   }

    public String getPaisNacionalidade() {     return paisNacionalidade;   }

    public void setPaisNacionalidade(String paisNacionalidade) {     this.paisNacionalidade = paisNacionalidade;   }

    public String getSexo() {       return sexo;   }

    public void setSexo(String sexo) {      this.sexo = sexo;   }

    public Date getDataNascimento() {      return dataNascimento;   }

    public void setDataNascimento(Date dataNascimento) {     this.dataNascimento = dataNascimento;   }

    public String getEmail() {    return email;  }

    public void setEmail(String email) {     this.email = email;   }

    public long getIdGrauAcademico() {     return idGrauAcademico;   }

    public void setIdGrauAcademico(long idGrauAcademico) {     this.idGrauAcademico = idGrauAcademico;   }


}