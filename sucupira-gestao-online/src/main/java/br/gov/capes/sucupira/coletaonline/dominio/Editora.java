package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.Transient;

import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Type;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Municipio;

/**
 * Representa uma editora, ou seja, uma empresa ou instituição 
 * que coordena o processo de editoração e de publicação de obras literárias.
 * 
 * @author thiagoadelino
 *
 */
@Entity
@Table(name="editora", schema="ppg_online")
public class Editora implements PersistDBLog{

	/**
	 * Chave primária da tabela de editora
	 */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_EDITORA", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_editora")
	private long id;
	
	/**
	 * Representa a Sigla da editora
	 */
	@Column(name="sg_editora")
	private String siglaEditora;

	/**
	 * Representa o nome da editora.
	 */
	@Column(name="nm_editora")
	private String nomeEditora;

	/**
	 * Coluna que representa a referência ao município de localização da editora.
	 */
	@ManyToOne
	@JoinColumn(name="id_municipio")
	private Municipio municipio;

	/**
	 * Representa o Tipo de Editora, podendo assumir os valores (pública ou privada)
	 * - U: Pública
	 * - P: Privada
	 */
	@Type(type ="br.gov.capes.arq.util.EnumType",parameters = 
		@Parameter(name = "enumClass", value = "br.gov.capes.sucupira.coletaonline.dominio.ETipoEditora"))
	@Column(name="tp_editora")
	private ETipoEditora tipoEditora;
	
	/**
	 * Representa a natureza da editora, podendo assumir os valores (universitária ou particular)
	 * - U: Universitário
	 * - P: Particular
	 */
	@Type(type ="br.gov.capes.arq.util.EnumType",parameters = 
		@Parameter(name = "enumClass", value = "br.gov.capes.sucupira.coletaonline.dominio.ETipoNaturezaEditora"))
	@Column(name="tp_natureza")
	private ETipoNaturezaEditora tipoNatureza;
	
	/**
	 * 
	 */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="editora")
	private List<TelefoneEditora> telefones;
	
	@Transient
	private List<TelefoneEditora> telefonesRemovidos;
	
	/**
	 * Representa o correio eletrônico (E-mail), para contato da editora.
	 */
	@Column(name="ds_correio_eletronico")
	private String dsCorreioEletronico;
	
	/**
	 * Representa a URL de acesso a editora.
	 */
	@Column(name="ds_url")
	private String dsUrl;
	
	/**
	 * Informação do usuário que realizou a última alteração.
	 */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Informação da data e hora da última alteração.
	 */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNomeEditora() {
		return nomeEditora;
	}

	public void setNomeEditora(String nomeEditora) {
		this.nomeEditora = nomeEditora;
	}

	public String getSiglaEditora() {
		return siglaEditora;
	}

	public void setSiglaEditora(String siglaEditora) {
		this.siglaEditora = siglaEditora;
	}

	public Municipio getMunicipio() {
		return municipio;
	}

	public void setMunicipio(Municipio municipio) {
		this.municipio = municipio;
	}

	public ETipoEditora getTipoEditora() {
		return tipoEditora;
	}

	public void setTipoEditora(ETipoEditora tipoEditora) {
		this.tipoEditora = tipoEditora;
	}

	public ETipoNaturezaEditora getTipoNatureza() {
		return tipoNatureza;
	}

	public void setTipoNatureza(ETipoNaturezaEditora tipoNatureza) {
		this.tipoNatureza = tipoNatureza;
	}

	public String getDsCorreioEletronico() {
		return dsCorreioEletronico;
	}

	public void setDsCorreioEletronico(String dsCorreioEletronico) {
		this.dsCorreioEletronico = dsCorreioEletronico;
	}

	public String getDsUrl() {
		return dsUrl;
	}

	public void setDsUrl(String dsUrl) {
		this.dsUrl = dsUrl;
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

	public List<TelefoneEditora> getTelefones() {
		return telefones;
	}

	public void setTelefones(List<TelefoneEditora> telefones) {
		this.telefones = telefones;
	}

	public List<TelefoneEditora> getTelefonesRemovidos() {
		return telefonesRemovidos;
	}

	public void setTelefonesRemovidos(List<TelefoneEditora> telefonesRemovidos) {
		this.telefonesRemovidos = telefonesRemovidos;
	}
	
	
}
