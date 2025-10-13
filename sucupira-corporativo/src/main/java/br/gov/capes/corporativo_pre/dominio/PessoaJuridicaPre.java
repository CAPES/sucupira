package br.gov.capes.corporativo_pre.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;

/**
 * Entidade que representa uma pessoa Jurídica
 * 
 * @author Thalisson Muriel
 * 
 */
@Entity
@Table(name="pessoa_juridica", schema="corporativo_pre")
@PrimaryKeyJoinColumn(name="id_pessoa_juridica")
@DiscriminatorValue(value="J")
public class PessoaJuridicaPre extends PessoaPre{
	
	/** Nome da fantasia associada a pessoa jurídica */
	@Column(name="nm_fantasia_pessoa_juridica")
	private String nomeFantasia;
	
	/** Sigla de nome associado a pessoa jurídica */
	@Column(name="sg_pessoa_juridica",columnDefinition="char")
	private String sigla;
	
	/** Representa o status jurídico */
	@Column(name="cs_status_juridico",columnDefinition="char")
	private char statusJuridico;
	
	/** Indica a data de fechamento */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fechamento")
	private Date dataFechamento;
	
	/** Representa a classificação nacional de atividades econômicas */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_classe_cnae")
	private CNAEClasse cnaeClasse;
	
	/** Representa uma subclasse da CNAE */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_subclasse_cnae")
	private CNAESubClasse cnaeSubClasse;
	
	/** Indica a natureza Jurídica */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_natureza_juridica")
	private NaturezaJuridica naturezaJuridica;
	
	/** Usiário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Data e hora que realizou a última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date ultimaAlteracao;
	
	/** Indica o número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Indica a classificação da empresa associado a pessoa jurídica */
	@Column(name="cs_porte_empresa",columnDefinition="char")
	private String csPorteEmpresa;
	
	/** Representa o endereço eletrônico */
	@Transient
	private String site;
	
	/** Indica documento CNPJ */
	@Transient
	private String cnpj;
	
	/**
	 * Construtor
	 */
	public PessoaJuridicaPre(){
		cnaeClasse = new CNAEClasse();
		cnaeSubClasse = new CNAESubClasse();
		naturezaJuridica = new NaturezaJuridica();
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public void setNomeFantasia(String nomeFantasia) {
		this.nomeFantasia = nomeFantasia;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public char getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(char statusJuridico) {
		this.statusJuridico = statusJuridico;
	}
	
	public String getDescricaoStatusJuridico() {
		return TipoStatusJuridico.getDenominacaoById(statusJuridico);
	}

	public Date getDataFechamento() {
		return dataFechamento;
	}

	public void setDataFechamento(Date dataFechamento) {
		this.dataFechamento = dataFechamento;
	}

	public CNAEClasse getCnaeClasse() {
		return cnaeClasse;
	}

	public void setCnaeClasse(CNAEClasse cnaeClasse) {
		this.cnaeClasse = cnaeClasse;
	}

	public CNAESubClasse getCnaeSubClasse() {
		return cnaeSubClasse;
	}

	public void setCnaeSubClasse(CNAESubClasse cnaeSubClasse) {
		this.cnaeSubClasse = cnaeSubClasse;
	}

	public NaturezaJuridica getNaturezaJuridica() {
		return naturezaJuridica;
	}

	public void setNaturezaJuridica(NaturezaJuridica naturezaJuridica) {
		this.naturezaJuridica = naturezaJuridica;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Date getUltimaAlteracao() {
		return ultimaAlteracao;
	}

	public void setUltimaAlteracao(Date ultimaAlteracao) {
		this.ultimaAlteracao = ultimaAlteracao;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public String getSite() {
		return site;
	}

	public void setSite(String site) {
		this.site = site;
	}

	public String getCsPorteEmpresa() {
		return csPorteEmpresa;
	}

	public void setCsPorteEmpresa(String csPorteEmpresa) {
		this.csPorteEmpresa = csPorteEmpresa;
	}

	public String getCnpj() {
		return cnpj;
	}

	public void setCnpj(String cnpj) {
		this.cnpj = cnpj;
	}

}
