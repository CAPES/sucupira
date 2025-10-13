package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Collection;
import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma foto dos principais dados do participante externo
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_participante_externo", schema="ppg_coleta")
public class AddParticipanteExterno implements PersistDBColeta{
	
	private static final long serialVersionUID = 859326835930403272L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_participante_externo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_participante_externo")
	private long id;
	
	/** Representa os principais dados do programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa_ies")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do tipo de documento */
	@Column(name="id_tp_identificador")
	private long idTipoDocumento;
	
	/** Indica o tipo de documento */
	@Column(name="NM_TP_IDENTIFICADOR")
	private String tipoDocumento;
	
	/** Indica o número do documento */
	@Column(name="nr_documento")
	private String numeroDocumento;
	
	/** Identificador do País documento*/
	@Column(name="id_pais_identificador")
	private long idPaisDocumento;
	
	/** Indica o país referente ao documento */
	@Column(name="nm_pais_identificador")
	private String paisDocumento;
	
	/** Indica o nome do participante externo */
	@Column(name="nm_participante_externo")
	private String nome;
	
	/** Indica a Abreviatura de nome */
	@Column(name="nm_abnt")
	private String abreviatura;
	
	/** Indica o gênero do participante externo */
	@Column(name="tp_sexo")
	private String sexo;
	
	/** Indica a data de nascimento do participante externo */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_nascimento")
	private Date dataNascimento;
	
	/** Indica o email de participante de externo */
	@Column(name="ds_email")
	private String email;
	
	/** Identificador da nacionalidade */
	@Column(name="id_pais_nacionalidade")
	private long idNacionalidade;
	
	/** Indica a nacionalidade do participante externo */
	@Column(name="nm_pais_nacionalidade")
	private String nacionalidade;
	
	/** Identificador do grau acadêmico da titulação do participante */
	@Column(name="ID_GRAU_ACADEMICO")
	private Long idGrauAcademico;
	
	/** Indica o grau acadêmico da titulação do participante */
	@Column(name="NM_GRAU_ACADEMICO")
	private String nmGrauAcademico;
	
	/** Indica a data de início da titulação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio_titulacao")
	private Date dataInicioTitulacao;
	
	/** Indica a data de fim da titulação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_titulacao")
	private Date dataFimTitulacao;
	
	/** Identificador da área de formação */
	@Column(name="id_area_conhecimento_formacao")
	private long idAreaFormacao;
	
	/** Indica o código de área de formação do participante externo */
	@Column(name="cd_area_conhecimento_formacao")
	private String codigoAreaFormacao;
	
	/** Indica o nome da área de formação do participante externo */
	@Column(name="nm_area_conhecimento_formacao")
	private String nomeAreaFormacao;
	
	/** Identificador do País de titulação */
	@Column(name="id_pais_ies_titulacao")
	private long idPaisIesTitulacao;
	
	/** Indica o nome do País em que o participante externo se titulou */
	@Column(name="nm_pais_ies_titulacao")
	private String paisIesTitulacao;
	
	/** Identificador da Instituição de Ensino da titulação */
	@Column(name="id_ies_titulacao")
	private long idIesTitulacao;
	
	/** Indica a sigla de nome da Instituição de Ensino de titulação */
	@Column(name="sg_ies_titulacao")
	private String siglaIesTitulacao;
	
	/** Indica o nome da Instituição de Ensino de titulação do partici´pante externo */
	@Column(name="nm_ies_titulacao")
	private String nomeIesTitulacao;
	
	/** Identificador da Instituição de Ensino de origem */
	@Column(name="id_ies_origem")
	private long idIesOrigem;
	
	/** Indica a sigla de nome Instituição de Ensino de origem do participante externo */
	@Column(name="sg_ies_origem")
	private String siglaIesOrigem;
	
	/** Indica o nome da Instituição de Ensino de origem do participante externo */
	@Column(name="nm_ies_origem")
	private String nomeIesOrigem;
	
	/** Identificador do País da Instituição de Ensino de origem */
	@Column(name="id_pais_ies_origem")
	private long idPaisIesOrigem;
	
	/** Indica o país da Instituição de Ensino de origem do participante externo */
	@Column(name="nm_pais_ies_origem")
	private String paisIesOrigem;
	
	/** Indica a bolsa de produtividade do participante */
	@Column(name="CATEGORIA_BOLSA_PRODUTIVIDADE")
	private String categoriaBolsaProdutividade;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os principais dados do tipo de participação */
	@OneToMany(mappedBy = "addParticipante", fetch= FetchType.LAZY)
	private Collection<AddTipoParticipacao> tiposParticipacao;
	
	/** Identificador do participante externo associado ao programa da Instituição de Ensino */
	@Column(name="id_participante_ppg_ies",nullable=false)
	private Long idParticipanteProgramaIes;
	
	/** Identificador da pessoa */
	@Column(name="id_pessoa")
	private long idPessoa;
	
	/** Indica o número de ORCid */
	@Column(name="NR_ORCID_PARTICIPANTE_EXTERNO")
	private String numeroORCid;
	
	/**
	 * Constexo
	 */
	public AddParticipanteExterno(){
		
	}
	
	public AddParticipanteExterno(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}
	
	/**
	 * Descrição do sexo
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

	public long getIdNacionalidade() {
		return idNacionalidade;
	}

	public void setIdNacionalidade(long idNacionalidade) {
		this.idNacionalidade = idNacionalidade;
	}

	public String getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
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

	public Collection<AddTipoParticipacao> getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(
			Collection<AddTipoParticipacao> tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
	}

	public Long getIdParticipanteProgramaIes() {
		return idParticipanteProgramaIes;
	}

	public void setIdParticipanteProgramaIes(Long idParticipanteProgramaIes) {
		this.idParticipanteProgramaIes = idParticipanteProgramaIes;
	}

	public String getCategoriaBolsaProdutividade() {
		return categoriaBolsaProdutividade;
	}

	public void setCategoriaBolsaProdutividade(String categoriaBolsaProdutividade) {
		this.categoriaBolsaProdutividade = categoriaBolsaProdutividade;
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

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public String getNumeroORCid() {
		return numeroORCid;
	}

	public void setNumeroORCid(String numeroORCid) {
		this.numeroORCid = numeroORCid;
	}

}
