package br.gov.capes.corporativo_pre.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Entidade que representa o telefone relacionado à pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="telefone", schema="corporativo_pre")
public class TelefonePre implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_telefone", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_telefone")
	private long id;
	
	/** Associção da pessoa ao telefone */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Indica o tipo de finalidade do endereço */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipo;
	
	/** Indica o tipo físico */
	@Column(name="cs_tipo_fisico",columnDefinition="char")
	private char csTipoFisico;
	
	/** Indica o código de área internacional */
	@Column(name="cd_pais",columnDefinition="char")
	private String cdPais;
	
	/** Indica prefixo (sendo Nacional) */
	@Column(name="cd_prefixo_nacional",columnDefinition="char")
	private Character cdPrefixoNacional;
	
	/** Indica o código de área */
	@Column(name="cd_area",columnDefinition="char")
	private String cdArea;
	
	/** Indica o número do telefone */
	@Column(name="nr_telefone")
	private String nrTelefone;
	
	/** Indica ramal */
	@Column(name="ds_ramal",columnDefinition="char")
	private String dsRamal;
	
	/** Indica o número da versão*/
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Principal finalidade */
	@Column(name="in_principal_finalidade",columnDefinition="char")
	private char inPrincipalFinalidade;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaPre getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaPre pessoa) {
		this.pessoa = pessoa;
	}

	public TipoFinalidadeEndereco getTipo() {
		return tipo;
	}

	public void setTipo(TipoFinalidadeEndereco tipo) {
		this.tipo = tipo;
	}

	public char getCsTipoFisico() {
		return csTipoFisico;
	}

	public void setCsTipoFisico(char csTipoFisico) {
		this.csTipoFisico = csTipoFisico;
	}

	public String getCdPais() {
		return cdPais;
	}

	public void setCdPais(String cdPais) {
		this.cdPais = cdPais;
	}

	public Character getCdPrefixoNacional() {
		return cdPrefixoNacional;
	}

	public void setCdPrefixoNacional(Character cdPrefixoNacional) {
		this.cdPrefixoNacional = cdPrefixoNacional;
	}

	public String getCdArea() {
		return cdArea;
	}

	public void setCdArea(String cdArea) {
		this.cdArea = cdArea;
	}

	public String getNrTelefone() {
		return nrTelefone;
	}

	public void setNrTelefone(String nrTelefone) {
		this.nrTelefone = nrTelefone;
	}
	
	/**
	 * Descrição do telefone
	 * 
	 * @return
	 */
	public String getDescricao(){
		if(cdArea == null && nrTelefone == null)
			return "";
		return "(" + cdArea.trim() + ")" + nrTelefone;
	}

	public String getDsRamal() {
		return dsRamal;
	}

	public void setDsRamal(String dsRamal) {
		this.dsRamal = dsRamal;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public char getInPrincipalFinalidade() {
		return inPrincipalFinalidade;
	}

	public void setInPrincipalFinalidade(char inPrincipalFinalidade) {
		this.inPrincipalFinalidade = inPrincipalFinalidade;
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
		
		if(obj instanceof TelefonePre){
			if(this.getId() != 0)
				return ((TelefonePre)obj).getId() == this.getId();
		}
		return false;
	}

}