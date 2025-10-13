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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Representa uma foto dos principais dados do financiador.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_programa_agencia_fomento", schema="ppg_coleta")
public class AddFinanciador implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PROGRAMA_AGENCIA_FOMENT", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_agencia_fomento")
	private long id;
	
	/** Identificador do financiador */
	@Column(name="id_agencia_fomento")
	private long idFinanciador;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do tipo de documento */
	@Column(name="id_tp_identificador_agencia")
	private long idTipoDocumento;
	
	/** Indica o tipo de documento */
	@Column(name="nm_tp_identificador_agencia")
	private String tipoDocumento;
	
	/** Indica o número de documento */
	@Column(name="nr_documento_agencia")
	private String numeroDocumento;
	
	/** Identificador do documento relacionado ao país */
	@Column(name="id_pais_identificador")
	private long idPaisDocumento;
	
	/** Indica o documento relacionado ao país (Passaporte) */
	@Column(name="nm_pais_identificador")
	private String paisDocumento;
	
	/** Indica o nome da agência */
	@Column(name="nm_agencia")
	private String nome;
	
	/** Indica o nome da agência */
	@Column(name="NM_FANTASIA_AGENCIA")
	private String nomeFantasia;
	
	/** Indica a data de nascimento do financiador */
	@Column(name="dt_nascimento")
	private Date dataNascimento;
	
	/** Identificador do tipo de agência */
	@Column(name="id_tipo_agencia")
	private long idTipoAgencia;
	
	/** Indica o tipo de agência */
	@Column(name="nm_tipo_agencia")
	private String tipoAgencia;	
	
	/** Identificador do país de origem do financiador */
	@Column(name="id_pais")
	private long idPaisFinanciador;
	
	/** Indica o nome do país de origem do financiador */
	@Column(name="nm_pais")
	private String paisFinanciador;
	
	/** Representa o status jurídico */
	@Column(name="ds_status_juridico")
	private String statusJuridico;
	
	/** Identificador da classe CNAE */
	@Column(name="id_classe_cnae")
	private long idClasseCnae;
	
	/** Indica a Clase CNAE */
	@Column(name="ds_classe_cnae")
	private String classeCnae;
	
	/** Identificador de uma sub classe CNAE */
	@Column(name="id_subclasse_cnae")
	private long idSubClasseCnae;
	
	/** Indica uma sub classe CNAE */
	@Column(name="ds_subclasse_cnae")
	private String subClasseCnae;
	
	/** Identificador do tipo de natureza jurídica */
	@Column(name="id_tipo_natureza_juridica")
	private long idTipoNaturezaJuridica;
	
	/** Indica o tipo de natureza jurídica */
	@Column(name="ds_tipo_natureza_juridica")
	private String tipoNaturezaJuridica;
	
	/** Identificador da natureza jurídica */
	@Column(name="id_natureza_juridica")
	private long idNaturezaJuridica;
	
	/** Indica a natureza jurídica */
	@Column(name="ds_natureza_juridica")
	private String naturezaJuridica;
	
	/** Indica o endereço eletrônico */
	@Column(name="ds_url")
	private String site;
	
	/** Indica o correio eletrônico */
	@Column(name="ds_correio_eletronico")
	private String email;
	
	/** Indica a situação */
	@Column(name="ds_situacao")
	private String situacao;
	
	/** Identificador do programa de fomento */
	@Column(name="id_programa_fomento")
	private long idProgramaFomento;
	
	/** Indica a sigla do nome do programa de fomento */
	@Column(name="sg_programa_fomento")
	private String siglaProgramaFomento;
	
	/** Indica o nome do programa de fomento */
	@Column(name="nm_programa_fomento")
	private String nomeProgramaFomento;
	
	/**Indica o gênero do Financiador Pessoa Física */
	@Column(name="TP_SEXO_FINANCIADOR")
	private String sexo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica o programa financiador */
	@Transient
	private long idProgramaFinanciador;
	
	/**
	 * Construtor
	 */
	public AddFinanciador(){
		
	}
	
	/**
	 * Retorna se o financiador em questão é pessoa jurídica
	 * @return
	 */
	public boolean isPessoaJuridica(){
		return idTipoDocumento == TipoIdentificadorRegistrado.CNPJ || idTipoDocumento == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL;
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
	
	public AddFinanciador(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdFinanciador() {
		return idFinanciador;
	}

	public void setIdFinanciador(long idFinanciador) {
		this.idFinanciador = idFinanciador;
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

	public long getIdTipoAgencia() {
		return idTipoAgencia;
	}

	public void setIdTipoAgencia(long idTipoAgencia) {
		this.idTipoAgencia = idTipoAgencia;
	}

	public String getTipoAgencia() {
		return tipoAgencia;
	}

	public void setTipoAgencia(String tipoAgencia) {
		this.tipoAgencia = tipoAgencia;
	}

	public long getIdProgramaFomento() {
		return idProgramaFomento;
	}

	public void setIdProgramaFomento(long idProgramaFomento) {
		this.idProgramaFomento = idProgramaFomento;
	}

	public String getSiglaProgramaFomento() {
		return siglaProgramaFomento;
	}

	public void setSiglaProgramaFomento(String siglaProgramaFomento) {
		this.siglaProgramaFomento = siglaProgramaFomento;
	}

	public String getNomeProgramaFomento() {
		return nomeProgramaFomento;
	}

	public void setNomeProgramaFomento(String nomeProgramaFomento) {
		this.nomeProgramaFomento = nomeProgramaFomento;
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

	public long getIdPaisFinanciador() {
		return idPaisFinanciador;
	}

	public void setIdPaisFinanciador(long idPaisFinanciador) {
		this.idPaisFinanciador = idPaisFinanciador;
	}

	public String getPaisFinanciador() {
		return paisFinanciador;
	}

	public void setPaisFinanciador(String paisFinanciador) {
		this.paisFinanciador = paisFinanciador;
	}

	public String getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public long getIdClasseCnae() {
		return idClasseCnae;
	}

	public void setIdClasseCnae(long idClasseCnae) {
		this.idClasseCnae = idClasseCnae;
	}

	public String getClasseCnae() {
		return classeCnae;
	}

	public void setClasseCnae(String classeCnae) {
		this.classeCnae = classeCnae;
	}

	public long getIdSubClasseCnae() {
		return idSubClasseCnae;
	}

	public void setIdSubClasseCnae(long idSubClasseCnae) {
		this.idSubClasseCnae = idSubClasseCnae;
	}

	public String getSubClasseCnae() {
		return subClasseCnae;
	}

	public void setSubClasseCnae(String subClasseCnae) {
		this.subClasseCnae = subClasseCnae;
	}

	public long getIdTipoNaturezaJuridica() {
		return idTipoNaturezaJuridica;
	}

	public void setIdTipoNaturezaJuridica(long idTipoNaturezaJuridica) {
		this.idTipoNaturezaJuridica = idTipoNaturezaJuridica;
	}

	public String getTipoNaturezaJuridica() {
		return tipoNaturezaJuridica;
	}

	public void setTipoNaturezaJuridica(String tipoNaturezaJuridica) {
		this.tipoNaturezaJuridica = tipoNaturezaJuridica;
	}

	public long getIdNaturezaJuridica() {
		return idNaturezaJuridica;
	}

	public void setIdNaturezaJuridica(long idNaturezaJuridica) {
		this.idNaturezaJuridica = idNaturezaJuridica;
	}

	public String getNaturezaJuridica() {
		return naturezaJuridica;
	}

	public void setNaturezaJuridica(String naturezaJuridica) {
		this.naturezaJuridica = naturezaJuridica;
	}

	public String getSite() {
		return site;
	}

	public void setSite(String site) {
		this.site = site;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Date getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(Date dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public long getIdProgramaFinanciador() {
		return idProgramaFinanciador;
	}

	public void setIdProgramaFinanciador(long idProgramaFinanciador) {
		this.idProgramaFinanciador = idProgramaFinanciador;
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public void setNomeFantasia(String nomeFantasia) {
		this.nomeFantasia = nomeFantasia;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

}
