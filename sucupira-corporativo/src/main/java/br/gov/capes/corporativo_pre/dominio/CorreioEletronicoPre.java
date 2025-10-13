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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Entidade que reúne as informações referentes a correio eletronico de uma Pessoa
 * 
 * @author Cristiano Gomes
 *
 */
@Entity
@Table(name="correio_eletronico", schema="corporativo_pre")
public class CorreioEletronicoPre implements PersistDBLog{
	
	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.SQ_CORREIO_ELETRONICO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_correio_eletronico")
	private long id;

	/** Pessoa associada ao registro de correio eletrônico */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Descrição do Endereço eletrônico */
	@Column(name="ds_correio_eletronico")
	private String dsCorreioEletronico;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Representa a finalidade do endereço */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco finalidadeEndereco;
	
	/** Representado por um char 'S' ou 'N' */
	@Column(name="in_principal_finalidade")
	private Character inPrincipalFinalidade;
	
	/** Indica se é o email principal */
	@Transient
	private boolean emailPrincipal;
	
	/**
	 * Construtor
	 */
	public CorreioEletronicoPre() {
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param dsCorreioEletronico
	 */
	public CorreioEletronicoPre(String dsCorreioEletronico) {
		this.dsCorreioEletronico = dsCorreioEletronico;
	}
	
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

	public String getDsCorreioEletronico() {
		return dsCorreioEletronico;
	}

	public void setDsCorreioEletronico(String dsCorreioEletronico) {
		this.dsCorreioEletronico = dsCorreioEletronico;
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

	public Character getInPrincipalFinalidade() {
		return inPrincipalFinalidade;
	}
	
	/**
	 * Responsável por retornar a finalidade do email principal
	 * 
	 * @param inPrincipalFinalidade
	 */
	public void setInPrincipalFinalidade(Character inPrincipalFinalidade) {
		this.inPrincipalFinalidade = inPrincipalFinalidade;		
		if(this.inPrincipalFinalidade != null && this.inPrincipalFinalidade == 'S') {
			emailPrincipal =  true;
		} else {
			emailPrincipal =  false;
		}		
	}

	public TipoFinalidadeEndereco getFinalidadeEndereco() {
		return finalidadeEndereco;
	}

	public void setFinalidadeEndereco(TipoFinalidadeEndereco finalidadeEndereco) {
		this.finalidadeEndereco = finalidadeEndereco;
	}
	
	public boolean isEmailPrincipal() {
		if( ! ValidatorUtil.isEmpty(inPrincipalFinalidade)) {
			return inPrincipalFinalidade.equals('S');
		}
		return emailPrincipal;
	}
	
	/**
	 * Verifica se é o email principal
	 * 
	 * @param emailPrincipal
	 */

	public void setEmailPrincipal(boolean emailPrincipal) {
		if( emailPrincipal) {
			inPrincipalFinalidade = 'S';
		} else {
			inPrincipalFinalidade = 'N';
		}		
		this.emailPrincipal = emailPrincipal;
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
		
		if(obj instanceof CorreioEletronicoPre){
			if(this.getId() != 0)
				return ((CorreioEletronicoPre)obj).getId() == this.getId();
		}
		return false;
	}
}
