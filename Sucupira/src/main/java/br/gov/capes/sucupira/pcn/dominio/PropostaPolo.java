package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * Representa um polo vinculado à proposta
 * 
 */
@Entity
@Table(name = "prop_polo", schema = "ppg_pcn")
public class PropostaPolo implements PersistDBLog, ICloneable<PropostaPolo> {

	private static final long serialVersionUID = 2429000834262582457L;

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_polo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "id_prop_polo")
	private long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_proposta_programa")
	private PropostaPrograma propostaPrograma;

	@Column(name = "id_polo_sisuab")
	private long idPoloSisuab;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_municipio")
	private Municipio municipio;

	@Column(name = "nm_bairro")
	private String bairro;

	@Column(name = "ds_tipo_polo")
	private String descricaoTipoPolo;

	@Column(name = "nm_polo")
	private String nomePolo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_mantenedor_polo")
	private Pessoa mantenedor;
	
	@Column(name = "nm_mantenedor_polo")
	private String nomeMantenedor;
	
	@Column(name = "nr_telefone_mantenedor")
	private String telefoneMantenedor;
	
	@Column(name = "ds_correio_eletr_mantenedor")
	private String emailMantenedor;

	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name = "DS_LATITUDE")
	private String latitude;
	
	@Column(name = "DS_LONGITUDE")
	private String longitude;
	
	@Column(name = "DS_LOGRADOURO")
	private String logradouro;
	
	@Column(name = "DS_COMPLEMENTO")
	private String complementoEndereco;
	
	@Column(name = "DS_NUMERO_ENDERECO")
	private String numeroEndereco;
	
	@Column(name = "NR_CEP")
	private String cepEndereco;
	
	@Column(name = "NM_RESPONSAVEL_POLO")
	private String nomeResponsavelPolo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdPoloSisuab() {
		return idPoloSisuab;
	}

	public void setIdPoloSisuab(long idPoloReferenciado) {
		this.idPoloSisuab = idPoloReferenciado;
	}

	public Municipio getMunicipio() {
		return municipio;
	}

	public void setMunicipio(Municipio municipio) {
		this.municipio = municipio;
	}

	public String getBairro() {
		return bairro;
	}

	public void setBairro(String bairro) {
		this.bairro = bairro;
	}

	public String getDescricaoTipoPolo() {
		return descricaoTipoPolo;
	}

	public void setDescricaoTipoPolo(String dsTipoPolo) {
		this.descricaoTipoPolo = dsTipoPolo;
	}

	public String getNomePolo() {
		return nomePolo;
	}

	public void setNomePolo(String nomePolo) {
		this.nomePolo = nomePolo;
	}

	public Pessoa getMantenedor() {
		return mantenedor;
	}

	public void setMantenedor(Pessoa mantenedora) {
		this.mantenedor = mantenedora;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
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

	public String getNomeMantenedor() {
		return nomeMantenedor;
	}

	public void setNomeMantenedor(String nomeMantenedora) {
		this.nomeMantenedor = nomeMantenedora;
	}

	public String getTelefoneMantenedor() {
		return telefoneMantenedor;
	}

	public void setTelefoneMantenedor(String telefoneMantenedora) {
		this.telefoneMantenedor = telefoneMantenedora;
	}

	public String getEmailMantenedor() {
		return emailMantenedor;
	}

	public void setEmailMantenedor(String emailMantenedora) {
		this.emailMantenedor = emailMantenedora;
	}
	
	public PropostaPolo clone(){
		PropostaPolo propPolo = CloneUtil.clone(this);
		propPolo.mantenedor = CloneUtil.clone(this.mantenedor);
		propPolo.municipio = CloneUtil.clone(this.municipio);
		return propPolo;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getLogradouro() {
		return logradouro;
	}

	public void setLogradouro(String logradouro) {
		this.logradouro = logradouro;
	}

	public String getComplementoEndereco() {
		return complementoEndereco;
	}

	public void setComplementoEndereco(String complementoEndeco) {
		this.complementoEndereco = complementoEndeco;
	}

	public String getCepEndereco() {
		return cepEndereco;
	}

	public void setCepEndereco(String cepEndeco) {
		this.cepEndereco = cepEndeco;
	}

	public String getNomeResponsavelPolo() {
		return nomeResponsavelPolo;
	}

	public void setNomeResponsavelPolo(String nomeResponsavelPolo) {
		this.nomeResponsavelPolo = nomeResponsavelPolo;
	}

	public String getNumeroEndereco() {
		return numeroEndereco;
	}

	public void setNumeroEndereco(String numeroEndereco) {
		this.numeroEndereco = numeroEndereco;
	}

	public String getEnderecoCompleto() {
		if (getIdPoloSisuab() == 0) {
			return getLogradouro() + ", " + getNumeroEndereco() + " - " + getComplementoEndereco() + " - " + getCepEndereco();
		} else {
			return "";			
		}
	}

}
