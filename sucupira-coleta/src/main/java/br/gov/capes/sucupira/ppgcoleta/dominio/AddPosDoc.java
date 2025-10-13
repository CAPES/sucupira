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
@Table(name="ADD_POS_DOC", schema="PPG_COLETA")
public class AddPosDoc implements PersistDBColeta {

	private static final long serialVersionUID = -2781432500938043385L;

	@Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_COLETA.SQ_ADD_POS_DOC", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_ADD_POS_DOC")
    private long id;

    /** Representa os principais dados do programa */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_FOTO_PROGRAMA_IES")
    private AddProgramaIes addProgramaIes;

    /** Representa os principais dados de programa */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_FOTO_PROGRAMA")
    private AddPrograma addPrograma;

    @Column(name="ID_POS_DOC")
    private long idPosDoc;

    /** Identificador da pessoa */
    @Column(name="ID_PESSOA_POS_DOC")
    private long idPessoaPosDoc;

    /** Indica o nome do pós-doc */
    @Column(name="NM_PESSOA_POS_DOC")
    private String nomePessoaPosDoc;

    /** Indica a Abreviatura de nome */
    @Column(name="NM_ABNT")
    private String abreviatura;

    /** Indica o gênero do pós-doc */
    @Column(name="TP_SEXO")
    private String sexo;

    /** Indica a data de nascimento do pós-doc */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_NASCIMENTO")
    private Date dataNascimento;

    /** Indica o email do pós-doc */
    @Column(name="DS_EMAIL")
    private String email;

    /** Identificador da nacionalidade */
    @Column(name="ID_PAIS_NACIONALIDADE")
    private long idPaisNacionalidade;

    /** Indica a nacionalidade do pós-doc */
    @Column(name="NM_PAIS_NACIONALIDADE")
    private String nomePaisNacionalidade;

    /** Identificador do tipo de documento */
    @Column(name="ID_TP_IDENTIFICADOR")
    private long idTipoDocumento;

    /** Indica o tipo de documento */
    @Column(name="NM_TP_IDENTIFICADOR")
    private String tipoDocumento;

    /** Indica o número do documento */
    @Column(name="NR_DOCUMENTO")
    private String numeroDocumento;

    /** Identificador do País documento*/
    @Column(name="ID_PAIS_IDENTIFICADOR")
    private long idPaisIdentificador;

    /** Indica o país referente ao documento */
    @Column(name="NM_PAIS_IDENTIFICADOR")
    private String nomePaisIdentificador;

    /** Indica a data de início da titulação */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_INICIO_TITULACAO")
    private Date dataInicioTitulacao;

    /** Indica a data de fim da titulação */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_FIM_TITULACAO")
    private Date dataFimTitulacao;

    /** Identificador da área de formação */
    @Column(name="ID_AREA_CONHECIMENTO_FORMACAO")
    private long idAreaFormacao;

    /** Indica o código de área de formação do pós-doc */
    @Column(name="CD_AREA_CONHECIMENTO_FORMACAO")
    private String codigoAreaFormacao;

    /** Indica o nome da área de formação do pós-doc */
    @Column(name="NM_AREA_CONHECIMENTO_FORMACAO")
    private String nomeAreaFormacao;

    /** Identificador da Instituição de Ensino da titulação */
    @Column(name="ID_IES_TITULACAO")
    private long idIesTitulacao;

    /** Indica a sigla de nome da Instituição de Ensino de titulação */
    @Column(name="SG_IES_TITULACAO")
    private String siglaIesTitulacao;

    /** Indica o nome da Instituição de Ensino de titulação do pós-doc */
    @Column(name="NM_IES_TITULACAO")
    private String nomeIesTitulacao;

    /** Identificador do País de titulação */
    @Column(name="ID_PAIS_IES_TITULACAO")
    private long idPaisIesTitulacao;

    /** Indica o nome do País em que o pós-doc se titulou */
    @Column(name="NM_PAIS_IES_TITULACAO")
    private String paisIesTitulacao;

    /** Identificador do grau acadêmico da titulação do pós-doc */
    @Column(name="ID_GRAU_ACADEMICO")
    private Long idGrauAcademico;

    /** Indica o grau acadêmico da titulação do pós-doc */
    @Column(name="NM_GRAU_ACADEMICO")
    private String nmGrauAcademico;

    /** Identificador da Instituição de Ensino de origem */
    @Column(name="ID_IES_ORIGEM")
    private long idIesOrigem;

    /** Indica a sigla de nome Instituição de Ensino de origem do pós-doc */
    @Column(name="SG_IES_ORIGEM")
    private String siglaIesOrigem;

    /** Indica o nome da Instituição de Ensino de origem do pós-doc */
    @Column(name="NM_IES_ORIGEM")
    private String nomeIesOrigem;

    /** Identificador do País da Instituição de Ensino de origem */
    @Column(name="ID_PAIS_IES_ORIGEM")
    private long idPaisIesOrigem;

    /** Indica o país da Instituição de Ensino de origem do pós-doc */
    @Column(name="NM_PAIS_IES_ORIGEM")
    private String paisIesOrigem;

    /** Indica a data de início da titulação */
    @Temporal(TemporalType.DATE)
    @Column(name="DH_INICIO_POS_DOC")
    private Date dataInicioPosDoc;

    /** Indica a data de início da titulação */
    @Temporal(TemporalType.DATE)
    @Column(name="DH_FIM_POS_DOC")
    private Date dataFimPosDoc;

    /** Usuário que realizou a última alteração */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;

    /** Data e hora da última alteração */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="DH_ULTIMA_ALTERACAO")
    private Date dhUltimaAlteracao;
    
    /** Indica o número de ORCid */
	@Column(name="NR_ORCID_POS_DOC")
	private String numeroORCid;

    public AddPosDoc() {
        addPrograma = new AddPrograma();
        addProgramaIes = new AddProgramaIes();
    }

    public AddPosDoc(long id){
        this.id = id;
    }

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

    public long getIdPosDoc() {
        return idPosDoc;
    }

    public void setIdPosDoc(long idPosDoc) {
        this.idPosDoc = idPosDoc;
    }

    public long getIdPessoaPosDoc() {
        return idPessoaPosDoc;
    }

    public void setIdPessoaPosDoc(long idPessoaPosDoc) {
        this.idPessoaPosDoc = idPessoaPosDoc;
    }

    public String getNomePessoaPosDoc() {
        return nomePessoaPosDoc;
    }

    public void setNomePessoaPosDoc(String nomePessoaPosDoc) {
        this.nomePessoaPosDoc = nomePessoaPosDoc;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Date getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(Date dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getIdPaisNacionalidade() {
        return idPaisNacionalidade;
    }

    public void setIdPaisNacionalidade(long idPaisNacionalidade) {
        this.idPaisNacionalidade = idPaisNacionalidade;
    }

    public String getNomePaisNacionalidade() {
        return nomePaisNacionalidade;
    }

    public void setNomePaisNacionalidade(String nomePaisNacionalidade) {
        this.nomePaisNacionalidade = nomePaisNacionalidade;
    }

    public long getIdTipoDocumento() {
        return idTipoDocumento;
    }

    public void setIdTipoDocumento(long idTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public long getIdPaisIdentificador() {
        return idPaisIdentificador;
    }

    public void setIdPaisIdentificador(long idPaisIdentificador) {
        this.idPaisIdentificador = idPaisIdentificador;
    }

    public String getNomePaisIdentificador() {
        return nomePaisIdentificador;
    }

    public void setNomePaisIdentificador(String nomePaisIdentificador) {
        this.nomePaisIdentificador = nomePaisIdentificador;
    }

    public Date getDataInicioTitulacao() {
        return dataInicioTitulacao;
    }

    public void setDataInicioTitulacao(Date dataInicioTitulacao) {
        this.dataInicioTitulacao = dataInicioTitulacao;
    }

    public Date getDataFimTitulacao() {
        return dataFimTitulacao;
    }

    public void setDataFimTitulacao(Date dataFimTitulacao) {
        this.dataFimTitulacao = dataFimTitulacao;
    }

    public long getIdAreaFormacao() {
        return idAreaFormacao;
    }

    public void setIdAreaFormacao(long idAreaFormacao) {
        this.idAreaFormacao = idAreaFormacao;
    }

    public String getCodigoAreaFormacao() {
        return codigoAreaFormacao;
    }

    public void setCodigoAreaFormacao(String codigoAreaFormacao) {
        this.codigoAreaFormacao = codigoAreaFormacao;
    }

    public String getNomeAreaFormacao() {
        return nomeAreaFormacao;
    }

    public void setNomeAreaFormacao(String nomeAreaFormacao) {
        this.nomeAreaFormacao = nomeAreaFormacao;
    }

    public long getIdIesTitulacao() {
        return idIesTitulacao;
    }

    public void setIdIesTitulacao(long idIesTitulacao) {
        this.idIesTitulacao = idIesTitulacao;
    }

    public String getSiglaIesTitulacao() {
        return siglaIesTitulacao;
    }

    public void setSiglaIesTitulacao(String siglaIesTitulacao) {
        this.siglaIesTitulacao = siglaIesTitulacao;
    }

    public String getNomeIesTitulacao() {
        return nomeIesTitulacao;
    }

    public void setNomeIesTitulacao(String nomeIesTitulacao) {
        this.nomeIesTitulacao = nomeIesTitulacao;
    }

    public long getIdPaisIesTitulacao() {
        return idPaisIesTitulacao;
    }

    public void setIdPaisIesTitulacao(long idPaisIesTitulacao) {
        this.idPaisIesTitulacao = idPaisIesTitulacao;
    }

    public String getPaisIesTitulacao() {
        return paisIesTitulacao;
    }

    public void setPaisIesTitulacao(String paisIesTitulacao) {
        this.paisIesTitulacao = paisIesTitulacao;
    }

    public Long getIdGrauAcademico() {
        return idGrauAcademico;
    }

    public void setIdGrauAcademico(Long idGrauAcademico) {
        this.idGrauAcademico = idGrauAcademico;
    }

    public String getNmGrauAcademico() {
        return nmGrauAcademico;
    }

    public void setNmGrauAcademico(String nmGrauAcademico) {
        this.nmGrauAcademico = nmGrauAcademico;
    }

    public long getIdIesOrigem() {
        return idIesOrigem;
    }

    public void setIdIesOrigem(long idIesOrigem) {
        this.idIesOrigem = idIesOrigem;
    }

    public String getSiglaIesOrigem() {
        return siglaIesOrigem;
    }

    public void setSiglaIesOrigem(String siglaIesOrigem) {
        this.siglaIesOrigem = siglaIesOrigem;
    }

    public String getNomeIesOrigem() {
        return nomeIesOrigem;
    }

    public void setNomeIesOrigem(String nomeIesOrigem) {
        this.nomeIesOrigem = nomeIesOrigem;
    }

    public long getIdPaisIesOrigem() {
        return idPaisIesOrigem;
    }

    public void setIdPaisIesOrigem(long idPaisIesOrigem) {
        this.idPaisIesOrigem = idPaisIesOrigem;
    }

    public String getPaisIesOrigem() {
        return paisIesOrigem;
    }

    public void setPaisIesOrigem(String paisIesOrigem) {
        this.paisIesOrigem = paisIesOrigem;
    }

    public Date getDataInicioPosDoc() {
        return dataInicioPosDoc;
    }

    public void setDataInicioPosDoc(Date dataInicioPosDoc) {
        this.dataInicioPosDoc = dataInicioPosDoc;
    }

    public Date getDataFimPosDoc() {
        return dataFimPosDoc;
    }

    public void setDataFimPosDoc(Date dataFimPosDoc) {
        this.dataFimPosDoc = dataFimPosDoc;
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

    public String getDescricaoSexo(){
        if(ValidatorUtil.isEmpty(sexo))
            return " ";
        else if(sexo.trim().equalsIgnoreCase("M"))
            return "Masculino";
        else if(sexo.trim().equalsIgnoreCase("F"))
            return "Feminino";
        return " ";
    }

	public String getNumeroORCid() {
		return numeroORCid;
	}

	public void setNumeroORCid(String numeroORCid) {
		this.numeroORCid = numeroORCid;
	}

}