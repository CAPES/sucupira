package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma foto dos principais dados do discente
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_discente", schema="ppg_coleta")
public class AddDiscente implements PersistDBColeta{
	
	private static final long serialVersionUID = 7180702010053310815L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_discente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_DISCENTE")
	private long id;
	
	/** Identificador do Discente */
	@Column(name="ID_DISCENTE")
	private long idDiscente;
	
	/** Identificador do Discente Legado */
	@Column(name="ID_DISCENTE_LEGADO")
	private Long idDiscenteLegado;
	
	/** Identificador da Pessoa */
	@Column(name="ID_PESSOA")
	private long idPessoa;
	
	/** Representa os principias dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_FOTO_PROGRAMA_IES")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do tipo de documento */
	@Column(name="ID_TP_IDENTIFICADOR_DISCENTE")
	private long idTipoDocumento;
	
	/** Indica o tipo de Documento */
	@Column(name="NM_TP_IDENTIFICADOR_DISCENTE")
	private String tipoDocumento;
	
	/** Indica o número de documento */
	@Column(name="NR_DOCUMENTO_DISCENTE")
	private String numeroDocumento;
	
	/** Identificador dos Documentos (Passaporte) */ 
	@Column(name="ID_PAIS_IDENTIFICADOR")
	private long idPaisDocumento;
	
	/** Indica o documento associado ao país */
	@Column(name="NM_PAIS_IDENTIFICADOR")
	private String paisDocumento;
	
	/** Indica o nome do Discente */
	@Column(name="NM_DISCENTE")
	private String nome;
	
	/** Indica o nome abreviado de um Discente */
	@Column(name="NM_ABNT")
	private String abreviatura;
	
	/** Identificador da nacionalidade de um Discente */
	@Column(name="ID_PAIS_NACIONALIDADE_DISCENTE")
	private long idPaisNacionalidade;
	
	/** Indica a nacionalidade de um Discente */
	@Column(name="NM_PAIS_NACIONALIDADE_DISCENTE")
	private String paisNacionalidade;
	
	/**Indica o gênero do Discente */
	@Column(name="TP_SEXO_DISCENTE")
	private String sexo;
	
	/** Indica a Data de nascimento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_NASCIMENTO_DISCENTE")
	private Date dataNascimento;
	
	/** Indica o campo de email */
	@Column(name="DS_EMAIL_DISCENTE")
	private String email;
	
	/** Representa os principais dados de curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_CURSO")
	private AddCurso addCurso;
	
	/** Identificador da situação do Discente */
	@Column(name="ID_TP_DISCENTE_SITUACAO")
	private long idSituacao;
	
	/** Indica a situação do Discente */
	@Column(name="NM_SITUACAO_DISCENTE")
	private String situacao;
	
	/** Indica a data da situação */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_SITUACAO_DISCENTE")
	private Date dataSituacao;
	
	/** Identificador do grau acadêmico do Discente */
	@Column(name="ID_GRAU_ACADEMICO")
	private long idGrauAcademico;
	
	/** Indica o grau acadêmico de um Discente */
	@Column(name="NM_GRAU_ACADEMICO")
	private String nmGrauAcademico;
	
	/** Indica a data de matrícula do Discente */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_MATRICULA")
	private Date dataMatricula;
	
	/** Verifica autoriazação */
	@Column(name="IN_AUTORIZA_COMPL_FINANCEIRA")
	private boolean autorizaComplFinanceira;
	
	/** Representa os principais dados de proposta Minter/Dinter */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_minter_dinter")
	private AddMinterDinter addMinterDinter;
	
	/** Identificador da Raça/Cor do discente */
	@Column(name="id_raca_cor")
	private Long idRacaCor;
	
	/** Descrição da Raça/Cor do discente */
	@Column(name="nm_raca_cor")
	private String nmRacaCor;
	
	/** Identifica se o discente possui alguma necessidade especial */
	@Column(name="in_necessidade_especial")
	private Boolean necessidadeEspecial;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os orientadores associados ao Discente */
	@OneToMany(mappedBy = "addDiscente", fetch = FetchType.LAZY)
	private Collection<AddOrientacao> orientadores;	
	
	/** Representa os principais dados de bolsa de Discente */
	@OneToMany(mappedBy = "addDiscente", fetch= FetchType.LAZY)
	private Collection<AddBolsaDiscente> bolsas;
	
	/** Indica o número de ORCid */
	@Column(name="NR_ORCID_DISCENTE")
	private String numeroORCid;
	
	/** Transient que indica o Curso */
	@Transient
	private long idCurso;
	
	/** Transient que indica a Orientação */
	@Transient
	private AddOrientacao addOrientacao;
	
	/** Transient que indica o Minter/Dinter */
	@Transient
	private long idMinterDinter;
	
	@OneToMany(mappedBy = "addDiscente", fetch= FetchType.LAZY)
    private List<AddDiscenteAfastamento> addDiscenteAfastamentos;
		
	/**
	 * Construtor
	 */
	public AddDiscente(){
		
	}
	
	public AddDiscente(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public AddProgramaIes getAddProgramaIes() {
		return addProgramaIes;
	}

	public void setAddProgramaIes(AddProgramaIes addProgramaIes) {
		this.addProgramaIes = addProgramaIes;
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

	public long getIdPaisDocumento() {
		return idPaisDocumento;
	}

	public void setIdPaisDocumento(long idPaisDocumento) {
		this.idPaisDocumento = idPaisDocumento;
	}

	public String getPaisDocumento() {
		return paisDocumento;
	}

	public void setPaisDocumento(String paisDocumento) {
		this.paisDocumento = paisDocumento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public long getIdPaisNacionalidade() {
		return idPaisNacionalidade;
	}

	public void setIdPaisNacionalidade(long idPaisNacionalidade) {
		this.idPaisNacionalidade = idPaisNacionalidade;
	}

	public String getPaisNacionalidade() {
		return paisNacionalidade;
	}

	public void setPaisNacionalidade(String paisNacionalidade) {
		this.paisNacionalidade = paisNacionalidade;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}
	
	/**
	 * Descrição do gênero do Discente
	 * 
	 * @return
	 */
	public String getDescricaoSexo(){
		if(ValidatorUtil.isEmpty(sexo))
			return " ";
		else if(sexo.trim().equalsIgnoreCase("M"))
			return "Masculino";
		else if(sexo.trim().equalsIgnoreCase("F"))
			return "Feminino";
		return " ";
	}

	/**
	 * Retorna a denominacao do grau academico
	 * @return
	 */
	public String getDenominacao(){
		if(isBacharelado())
			return "Graduação";
		return nmGrauAcademico;
	}
	
	private boolean isBacharelado() {
		if (nmGrauAcademico.equals("Bacharelado"))
			return true;
		return false;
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

	public AddCurso getAddCurso() {
		return addCurso;
	}

	public void setAddCurso(AddCurso addCurso) {
		this.addCurso = addCurso;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public String getSituacao() {
		return situacao;
	}
	
	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public Date getDataMatricula() {
		return dataMatricula;
	}

	public void setDataMatricula(Date dataMatricula) {
		this.dataMatricula = dataMatricula;
	}

	public AddMinterDinter getAddMinterDinter() {
		return addMinterDinter;
	}

	public void setAddMinterDinter(AddMinterDinter addMinterDinter) {
		this.addMinterDinter = addMinterDinter;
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

	public Collection<AddOrientacao> getOrientadores() {
		return orientadores;
	}

	public void setOrientadores(Collection<AddOrientacao> orientadores) {
		this.orientadores = orientadores;
	}

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
	}

	public AddOrientacao getAddOrientacao() {
		return addOrientacao;
	}

	public void setAddOrientacao(AddOrientacao addOrientacao) {
		this.addOrientacao = addOrientacao;
	}

	public long getIdMinterDinter() {
		return idMinterDinter;
	}

	public void setIdMinterDinter(long idMinterDinter) {
		this.idMinterDinter = idMinterDinter;
	}

	public Long getIdDiscenteLegado() {
		return idDiscenteLegado;
	}

	public void setIdDiscenteLegado(Long idDiscenteLegado) {
		this.idDiscenteLegado = idDiscenteLegado;
	}

	public boolean isAutorizaComplFinanceira() {
		return autorizaComplFinanceira;
	}

	public void setAutorizaComplFinanceira(boolean autorizaComplFinanceira) {
		this.autorizaComplFinanceira = autorizaComplFinanceira;
	}

	public Collection<AddBolsaDiscente> getBolsas() {
		return bolsas;
	}

	public void setBolsas(Collection<AddBolsaDiscente> bolsas) {
		this.bolsas = bolsas;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

	public String getNmGrauAcademico() {
		return nmGrauAcademico;
	}

	public void setNmGrauAcademico(String nmGrauAcademico) {
		this.nmGrauAcademico = nmGrauAcademico;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public Long getIdRacaCor() {
		return idRacaCor;
	}

	public void setIdRacaCor(Long idRacaCor) {
		this.idRacaCor = idRacaCor;
	}

	public String getNmRacaCor() {
		return nmRacaCor;
	}

	public void setNmRacaCor(String nmRacaCor) {
		this.nmRacaCor = nmRacaCor;
	}

	public Boolean getNecessidadeEspecial() {
		return necessidadeEspecial;
	}

	public void setNecessidadeEspecial(Boolean necessidadeEspecial) {
		this.necessidadeEspecial = necessidadeEspecial;
	}

	public String getNumeroORCid() {
		return numeroORCid;
	}

	public void setNumeroORCid(String numeroORCid) {
		this.numeroORCid = numeroORCid;
	}

	public List<AddDiscenteAfastamento> getAddDiscenteAfastamentos() {
		return addDiscenteAfastamentos;
	}

	public void setAddDiscenteAfastamentos(List<AddDiscenteAfastamento> addDiscenteAfastamentos) {
		this.addDiscenteAfastamentos = addDiscenteAfastamentos;
	}

	

}
