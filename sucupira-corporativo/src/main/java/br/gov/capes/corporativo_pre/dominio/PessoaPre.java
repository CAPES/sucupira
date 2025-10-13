package br.gov.capes.corporativo_pre.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Entidade que representa uma pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="pessoa",schema="corporativo_pre")
@Immutable
@Inheritance(strategy=InheritanceType.JOINED)
@DiscriminatorColumn(name="tp_pessoa",discriminatorType = DiscriminatorType.STRING)
public class PessoaPre implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_pessoa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_pessoa")
	private long id;
	
	/** Representa o nome da pessoa */ 
	@Column(name="nm_pessoa")
	private String nome;
	
	/** Tipo da entidade pessoa */
	@Column(name="tp_pessoa",columnDefinition="char")
	private char tipo;
	
	/** Indica o país associado a pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	/** País expedidor relacionado a pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais_expedidor")
	private Pais paisExpedidor;
	
	@Column(name="id_pessoa_sybase")
	private Long idPessoaSybase;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o documento associado a pessoa */
	@ManyToOne
	@JoinColumn(name="id_tipo_identificador")
	private TipoIdentificadorRegistrado tipoIdentificador;
	
	/** Representa o documento da pessoa */
	@Column(name="ds_identificador_registrado")
	private String dsIdentificadorRegistrado;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Representa o endereço eletrônico */
	@Transient
	private EnderecoUrlPre enderecoUrl;
	
	/** Transient que representa o documento */
	@Transient
	private IdentificadorRegistradoPre identificador;
	
	/** Transient que indica o endereço eletrônico */
	@Transient
	private String site;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados() {
		pais = new Pais();
		enderecoUrl = new EnderecoUrlPre();
		identificador = new IdentificadorRegistradoPre();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	/**
	 * Recupera o número de CPF associado a pessoa
	 * 
	 * @return
	 */
	public String getNomeCpf(){
		String descricao = nome;
		
		if(identificador != null)
			descricao += " (" +identificador.getNumero() + ")";
		
		return descricao;
	}

	public char getTipo() {
		return tipo;
	}

	public void setTipo(char tipo) {
		this.tipo = tipo;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}
	
	public boolean isEstrangeiro(){
		return !pais.isPaisBrasil();
	}

	public Long getIdPessoaSybase() {
		return idPessoaSybase;
	}

	public void setIdPessoaSybase(Long idPessoaSybase) {
		this.idPessoaSybase = idPessoaSybase;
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

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public EnderecoUrlPre getEnderecoUrl() {
		return enderecoUrl;
	}

	public void setEnderecoUrl(EnderecoUrlPre enderecoUrl) {
		this.enderecoUrl = enderecoUrl;
	}

	public IdentificadorRegistradoPre getIdentificador() {
		return identificador;
	}

	public void setIdentificador(IdentificadorRegistradoPre identificador) {
		this.identificador = identificador;
	}

	public String getSite() {
		return site;
	}

	public void setSite(String site) {
		this.site = site;
	}
	
	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}
	

	public TipoIdentificadorRegistrado getTipoIdentificador() {
		return tipoIdentificador;
	}

	public void setTipoIdentificador(TipoIdentificadorRegistrado tipoIdentificador) {
		this.tipoIdentificador = tipoIdentificador;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PessoaPre){
			if(this.getId() != 0)
				return ((PessoaPre)obj).getId() == this.getId();
		}
		return false;
	}

	public Pais getPaisExpedidor() {
		return paisExpedidor;
	}

	public void setPaisExpedidor(Pais paisExpedidor) {
		this.paisExpedidor = paisExpedidor;
	}
	
}
