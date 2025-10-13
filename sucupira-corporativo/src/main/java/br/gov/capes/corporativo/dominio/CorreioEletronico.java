package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.Email;
import br.gov.capes.cadastropessoas.modelo.FinalidadeEndereco;

/**
 * Entidade que reúne as informações referentes a correio eletrônico de uma Pessoa
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="correio_eletronico", schema="corporativo")
@Immutable
public class CorreioEletronico implements PersistDBLog, DominioServicoPessoa<Email>{
	
	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_CORREIO_ELETRONICO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_correio_eletronico")
	private long id;

	/** Pessoa associada ao registro de correio eletronico */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private Pessoa pessoa;
	
	/** Descrição do Endereço eletronico */
	@Column(name="ds_correio_eletronico")
	private String dsCorreioEletronico;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora que foi realizada a última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Representa a finalidade do endereço */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco finalidadeEndereco;
	
	/** Representado por um char 'S' ou 'N' */
	@Column(name="in_principal_finalidade")
	private Character inPrincipalFinalidade;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column (name="dt_desativacao")
	private Date dtdesativacao;
	
	/** Transient indicando se o email é o principal */
	@Transient
	private boolean emailPrincipal;
	
	@Transient
	private Character tpPessoa;
	
	/**
	 * Construtor
	 */
	public CorreioEletronico() {
		
	}
	
	public CorreioEletronico(String dsCorreioEletronico) {
		this.dsCorreioEletronico = dsCorreioEletronico;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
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
	 * Método responsável por recuperar a finalidade do email passado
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
	
	/**
	 * Verifica se o email passado é o principal
	 * 
	 * @return
	 */
	public boolean isEmailPrincipal() {
		if( ! ValidatorUtil.isEmpty(inPrincipalFinalidade)) {
			emailPrincipal = inPrincipalFinalidade.equals('S');
			return inPrincipalFinalidade.equals('S');
		}
		return emailPrincipal;
	}

	public void setEmailPrincipal(boolean emailPrincipal) {
		inPrincipalFinalidade = emailPrincipal ? 'S' : 'N';
		this.emailPrincipal = emailPrincipal;
	}
	

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime
				* result
				+ ((dsCorreioEletronico == null) ? 0 : dsCorreioEletronico
						.hashCode());
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		
		CorreioEletronico other = (CorreioEletronico) obj;
		if(id == 0){
			if (dsCorreioEletronico == null) {
				if (other.dsCorreioEletronico != null)
					return false;
			} else if (!dsCorreioEletronico.trim().toUpperCase().equals(other.dsCorreioEletronico.trim().toUpperCase()))
				return false;
			
			return true;
		}else{
			if (id != other.id)
				return false;
		}
		
		return true;
	}

	@Override
	public void dtoToDominio(Email dto) {
		if(dto == null)
			return;
		
		this.setDsCorreioEletronico(dto.getEmail());
		if(dto.getDataUltimaAlteracao() != null){
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		}
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		this.setEmailPrincipal(dto.getFinalidadePrincipal());
		
		if(dto.getFinalidadeEndereco() != null){
			this.setFinalidadeEndereco(new TipoFinalidadeEndereco());
			this.getFinalidadeEndereco().dtoToDominio(dto.getFinalidadeEndereco());
		}
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		
	}

	@Override
	public void dominioToDto(Email dto) {
		dto.setEmail(this.getDsCorreioEletronico());
		if(this.getDhUltimaAlteracao() != null){
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		}
		dto.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		dto.setFinalidadePrincipal(this.isEmailPrincipal());
		if(this.getId() > 0){
			dto.setId(this.getId());
		}
		//Passando finalidade
		if(this.getFinalidadeEndereco() != null){
			FinalidadeEndereco finaldiadeDTO = new FinalidadeEndereco();
			this.getFinalidadeEndereco().dominioToDto(finaldiadeDTO);
			dto.setFinalidadeEndereco(finaldiadeDTO);
		}
		if(this.getPessoa() != null){
			if(this.getPessoa() instanceof PessoaFisica)
				dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
			if(this.getPessoa() instanceof PessoaJuridica)
				dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaJuridica());
			
			dto.getPessoa().setId(this.getPessoa().getId());
		}
		
	}

	public Character getTpPessoa() {
		return tpPessoa;
	}

	public void setTpPessoa(Character tpPessoa) {
		this.tpPessoa = tpPessoa;
	}

	public Date getDtdesativacao() {
		return dtdesativacao;
	}

	public void setDtdesativacao(Date dtdesativacao) {
		this.dtdesativacao = dtdesativacao;
	}

	
	
}
