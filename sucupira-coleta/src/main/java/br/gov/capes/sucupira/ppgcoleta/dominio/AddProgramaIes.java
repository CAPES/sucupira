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

/**
 * Representa uma foto dos principais dados de programaIes
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_foto_programa_ies", schema="ppg_coleta")
public class AddProgramaIes implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_FOTO_PROGRAMA_IES", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_foto_programa_ies")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do Programa de Instituição de Ensino */
	@Column(name="id_programa_ies")
	private long idProgramaIes;
	
	/** Identificador do Programa */
	@Column(name="id_programa")
	private long idPrograma;
	
	/** Identificador da Instituição de Ensino */
	@Column(name="id_ies")
	private long idIes;
	
	/** Indica o nome da Instituição de Ensino */
	@Column(name="nm_ies")
	private String nomeIes;
	
	/** Indica o código da Instituição de Ensino */
	@Column(name="cd_ies")
	private String codigoIes;
	
	/** Indica a sigla da Instituição de Ensino */
	@Column(name="sg_ies")
	private String siglaIes;
	
	/** Indica o email do programa da Instituição de Ensino */
	@Column(name="ds_email_programa_ies")
	private String emailProgramaIes;
	
	/** Indica o código de área de telefone do programa de Instituição de Ensino */
	@Column(name="nr_ddd_telefone_programa_ies")
	private String dddTelefoneProgramaIes;
	
	/** Indica o telefone do programa da Instituição de Enisno */
	@Column(name="nr_telefone_programa_ies")
	private String telefoneProgramaIes;
	
	/** Indica o de área do Fax do programa de Instituição de Ensino */
	@Column(name="nr_ddd_fax_programa_ies")
	private String dddFaxProgramaIes;
	
	/** Indica o Fax do programa da Instituição de Ensino */
	@Column(name="nr_fax_programa_ies")
	private String faxProgramaIes;
	
	/** Indica o endereço eletrônico do programa da Instituição de Ensino */
	@Column(name="ds_url_programa_ies")
	private String urlProgramaIes;
	
	/** Indica o ramal do programa da Instituição de Ensino */
	@Column(name="nr_ramal_programa_ies")
	private String ramalProgramaIes;
	
	/** Indica o logradouro do programa de Instituição de Ensino */
	@Column(name="ds_logradouro_programa_ies")
	private String logradouroProgramaIes;
	
	/** Indica o número de endereço do programa da Insituição de Ensino */
	@Column(name="nr_endereco_programa_ies")
	private String numeroEnderecoProgramaIes;
	
	/** Indica o bairro do programa da Instituição de Ensino */
	@Column(name="ds_bairro_programa_ies")
	private String bairroProgramaIes;
	
	/** Indica o complemento do endereço do programa de Instituição de Ensino */
	@Column(name="ds_complemento_programa_ies")
	private String complementoProgramaIes;
	
	/** Indica a união federativa (Estado) do programa da Instituição de Ensino */
	@Column(name="sg_uf_programa_ies")
	private String ufProgramaIes;
	
	/** Indica o CEP do programa da Instituição de Ensino */
	@Column(name="nr_cep_programa_ies")
	private String cepProgramaIes;
	
	/** Indica o municípo do programa da Instituição de Ensino */
	@Column(name="nm_municipio_programa_ies")
	private String municipioProgramaIes;
	
	/** Indica o código IBGE do programa da Instituição de Ensino */
	@Column(name="cd_ibge_programa_ies")
	private String codigoIbgeProgramaIes;
	
	/** Indica se o programa da Instituição de Ensino é principal */
	@Column(name="in_principal_programa_ies")
	private boolean programaIesPrincipal;
	
	/** Identificador do coordenador */
	@Column(name="id_pessoa_coordenador")
	private Long idPessoaCoordenador;
	
	/** Indica o tipo de identificador de coordenador */
	@Column(name="id_tp_identificador_coord")
	private Long tipoIdentificadorCoordenador;
	
	/** Indica o nome do tipo de identificador do coordenador */
	@Column(name="NM_TP_IDENTIFICADOR_COORD")
	private String nomeTipoIdentificadorCoordenador;
	
	/** Indica o número de documento do coordenador */
	@Column(name="nr_documento_coordenador")
	private String numeroDocumentoCoordenador;
	
	/** Indica o nome do coordenador */
	@Column(name="nm_coordenador")
	private String nomeCoordenador;
	
	/** Identificador da região */
	@Column(name="id_regiao")
	private Long idRegiao;
	
	/** Nome da região */
	@Column(name="nm_regiao")
	private String nomeRegiao;
	
	/** Identificador da UF */
	@Column(name="id_uf")
	private Long idUf;
	
	/** Nome da UF */
	@Column(name="nm_uf")
	private String nomeUf;
	
	/** Identificador do tipo de Dirigente */
	@Column(name="id_tipo_dirigente")
	private Long idTipoDirigente;
	
	/** Indica o nome do tipo de Dirigente */
	@Column(name="nm_tipo_dirigente")
	private String nomeTipoDirigente;
	
	/** Identificador de dirigente */
	@Column(name="id_pessoa_dirigente")
	private Long idPessoaDirigente;
	
	/** Indica o nome do Dirigente */
	@Column(name="nm_dirigente")
	private String nomeDirigente;
	
	/** Identificador do tipo de documento dirigente */
	@Column(name="id_tp_identificador_dirigente")
	private Long idTipoDocumentoDirigente;
	
	/** Indica o tipo do documento relacionado ao Dirigente */
	@Column(name="nm_tp_identificador_dirigente")
	private String tipoDocumentoDirigente;
	
	/** Indica o número de documento do Dirigente */
	@Column(name="nr_documento_dirigente")
	private String numeroDocumentoDirigente;
	
	/** Indica o email do Dirigente */
	@Column(name="ds_email_dirigente")
	private String emailDirigente;
	
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio_vigencia")
	private Date dataInicioVigencia;
	
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_vigencia")
	private Date dataFimVigencia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public AddProgramaIes(){
		
	}
	
	public AddProgramaIes(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdProgramaIes() {
		return idProgramaIes;
	}

	public void setIdProgramaIes(long idProgramaIes) {
		this.idProgramaIes = idProgramaIes;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}
	
	public String getNomeSiglaIes(){
		return nomeIes + " ("+siglaIes+")";
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getCodigoIes() {
		return codigoIes;
	}

	public void setCodigoIes(String codigoIes) {
		this.codigoIes = codigoIes;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getEmailProgramaIes() {
		return emailProgramaIes;
	}

	public void setEmailProgramaIes(String emailProgramaIes) {
		this.emailProgramaIes = emailProgramaIes;
	}

	public String getTelefoneProgramaIes() {
		return telefoneProgramaIes;
	}

	public void setTelefoneProgramaIes(String telefoneProgramaIes) {
		this.telefoneProgramaIes = telefoneProgramaIes;
	}

	public String getFaxProgramaIes() {
		return faxProgramaIes;
	}

	public void setFaxProgramaIes(String faxProgramaIes) {
		this.faxProgramaIes = faxProgramaIes;
	}

	public String getUrlProgramaIes() {
		return urlProgramaIes;
	}

	public void setUrlProgramaIes(String urlProgramaIes) {
		this.urlProgramaIes = urlProgramaIes;
	}

	public String getRamalProgramaIes() {
		return ramalProgramaIes;
	}

	public void setRamalProgramaIes(String ramalProgramaIes) {
		this.ramalProgramaIes = ramalProgramaIes;
	}

	public String getLogradouroProgramaIes() {
		return logradouroProgramaIes;
	}

	public void setLogradouroProgramaIes(String logradouroProgramaIes) {
		this.logradouroProgramaIes = logradouroProgramaIes;
	}

	public String getBairroProgramaIes() {
		return bairroProgramaIes;
	}

	public void setBairroProgramaIes(String bairroProgramaIes) {
		this.bairroProgramaIes = bairroProgramaIes;
	}

	public String getUfProgramaIes() {
		return ufProgramaIes;
	}

	public void setUfProgramaIes(String ufProgramaIes) {
		this.ufProgramaIes = ufProgramaIes;
	}

	public String getCepProgramaIes() {
		return cepProgramaIes;
	}

	public void setCepProgramaIes(String cepProgramaIes) {
		this.cepProgramaIes = cepProgramaIes;
	}

	public String getMunicipioProgramaIes() {
		return municipioProgramaIes;
	}

	public void setMunicipioProgramaIes(String municipioProgramaIes) {
		this.municipioProgramaIes = municipioProgramaIes;
	}

	public String getCodigoIbgeProgramaIes() {
		return codigoIbgeProgramaIes;
	}

	public void setCodigoIbgeProgramaIes(String codigoIbgeProgramaIes) {
		this.codigoIbgeProgramaIes = codigoIbgeProgramaIes;
	}

	public boolean getProgramaIesPrincipal() {
		return programaIesPrincipal;
	}

	public void setProgramaIesPrincipal(boolean programaIesPrincipal) {
		this.programaIesPrincipal = programaIesPrincipal;
	}

	public Long getIdPessoaCoordenador() {
		return idPessoaCoordenador;
	}

	public void setIdPessoaCoordenador(Long idPessoaCoordenador) {
		this.idPessoaCoordenador = idPessoaCoordenador;
	}

	public Long getTipoIdentificadorCoordenador() {
		return tipoIdentificadorCoordenador;
	}

	public void setTipoIdentificadorCoordenador(Long tipoIdentificadorCoordenador) {
		this.tipoIdentificadorCoordenador = tipoIdentificadorCoordenador;
	}

	public String getNomeTipoIdentificadorCoordenador() {
		return nomeTipoIdentificadorCoordenador;
	}

	public void setNomeTipoIdentificadorCoordenador(
			String nomeTipoIdentificadorCoordenador) {
		this.nomeTipoIdentificadorCoordenador = nomeTipoIdentificadorCoordenador;
	}

	public String getNumeroDocumentoCoordenador() {
		return numeroDocumentoCoordenador;
	}

	public void setNumeroDocumentoCoordenador(String numeroDocumentoCoordenador) {
		this.numeroDocumentoCoordenador = numeroDocumentoCoordenador;
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}
	
	public String getDddTelefoneProgramaIes() {
		return dddTelefoneProgramaIes;
	}

	public void setDddTelefoneProgramaIes(String dddTelefoneProgramaIes) {
		this.dddTelefoneProgramaIes = dddTelefoneProgramaIes;
	}

	public String getDddFaxProgramaIes() {
		return dddFaxProgramaIes;
	}

	public void setDddFaxProgramaIes(String dddFaxProgramaIes) {
		this.dddFaxProgramaIes = dddFaxProgramaIes;
	}

	public String getComplementoProgramaIes() {
		return complementoProgramaIes;
	}

	public void setComplementoProgramaIes(String complementoProgramaIes) {
		this.complementoProgramaIes = complementoProgramaIes;
	}

	public String getNumeroEnderecoProgramaIes() {
		return numeroEnderecoProgramaIes;
	}

	public void setNumeroEnderecoProgramaIes(String numeroEnderecoProgramaIes) {
		this.numeroEnderecoProgramaIes = numeroEnderecoProgramaIes;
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

	public long getIdRegiao() {
		return idRegiao;
	}

	public void setIdRegiao(long idRegiao) {
		this.idRegiao = idRegiao;
	}

	public String getNomeRegiao() {
		return nomeRegiao;
	}

	public void setNomeRegiao(String nomeRegiao) {
		this.nomeRegiao = nomeRegiao;
	}

	public long getIdUf() {
		return idUf;
	}

	public void setIdUf(long idUf) {
		this.idUf = idUf;
	}

	public String getNomeUf() {
		return nomeUf;
	}

	public void setNomeUf(String nomeUf) {
		this.nomeUf = nomeUf;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public Long getIdTipoDirigente() {
		return idTipoDirigente;
	}

	public void setIdTipoDirigente(Long idTipoDirigente) {
		this.idTipoDirigente = idTipoDirigente;
	}

	public String getNomeTipoDirigente() {
		return nomeTipoDirigente;
	}

	public void setNomeTipoDirigente(String nomeTipoDirigente) {
		this.nomeTipoDirigente = nomeTipoDirigente;
	}

	public Long getIdPessoaDirigente() {
		return idPessoaDirigente;
	}

	public void setIdPessoaDirigente(Long idPessoaDirigente) {
		this.idPessoaDirigente = idPessoaDirigente;
	}

	public String getNomeDirigente() {
		return nomeDirigente;
	}

	public void setNomeDirigente(String nomeDirigente) {
		this.nomeDirigente = nomeDirigente;
	}

	public Long getIdTipoDocumentoDirigente() {
		return idTipoDocumentoDirigente;
	}

	public void setIdTipoDocumentoDirigente(Long idTipoDocumentoDirigente) {
		this.idTipoDocumentoDirigente = idTipoDocumentoDirigente;
	}

	public String getTipoDocumentoDirigente() {
		return tipoDocumentoDirigente;
	}

	public void setTipoDocumentoDirigente(String tipoDocumentoDirigente) {
		this.tipoDocumentoDirigente = tipoDocumentoDirigente;
	}

	public String getNumeroDocumentoDirigente() {
		return numeroDocumentoDirigente;
	}

	public void setNumeroDocumentoDirigente(String numeroDocumentoDirigente) {
		this.numeroDocumentoDirigente = numeroDocumentoDirigente;
	}

	public String getEmailDirigente() {
		return emailDirigente;
	}

	public void setEmailDirigente(String emailDirigente) {
		this.emailDirigente = emailDirigente;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null){
			return false;
		}
		if(obj instanceof AddProgramaIes){
			if(this.getId() != 0){
				return ((AddProgramaIes)obj).getId() == this.getId();
			}
		}
		return false;
	}

	public Date getDataInicioVigencia() {
		return dataInicioVigencia;
	}

	public void setDataInicioVigencia(Date dataInicioVigencia) {
		this.dataInicioVigencia = dataInicioVigencia;
	}

	public Date getDataFimVigencia() {
		return dataFimVigencia;
	}

	public void setDataFimVigencia(Date dataFimVigencia) {
		this.dataFimVigencia = dataFimVigencia;
	}
	
}
