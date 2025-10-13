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

import br.gov.capes.cadastropessoas.modelo.FinalidadeEndereco;

/**
 * Entidade que representa o Endereço URL
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="endereco_url", schema="corporativo")
@Immutable
public class EnderecoURL implements DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.EnderecoURL>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_ENDERECO_URL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ENDERECO_URL")
	private long id;
	
	/** Representa Pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PESSOA")
	private Pessoa pessoa;
	
	/** URL (Endereço eletrônico) */
	@Column(name="ds_url")
	private String dsUrl;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Long nrVersao;
	
	/** Principal finalidade */
	@Column(name="in_principal_finalidade",columnDefinition="char")
	private String inPrincipalFinalidade;
	
	/** Tipo de finalidade do endereço */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco finalidadeEndereco;
	
	/** Transient verificando se o email é principal */
	@Transient
	private boolean enderecoPrincipal;
	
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

	public String getInPrincipalFinalidade() {
		return inPrincipalFinalidade;
	}

	public void setInPrincipalFinalidade(String inPrincipalFinalidade) {
		this.inPrincipalFinalidade = inPrincipalFinalidade;
	}

	public TipoFinalidadeEndereco getFinalidadeEndereco() {
		return finalidadeEndereco;
	}

	public void setFinalidadeEndereco(TipoFinalidadeEndereco finalidadeEndereco) {
		this.finalidadeEndereco = finalidadeEndereco;
	}

	public Long getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Long nrVersao) {
		this.nrVersao = nrVersao;
	}

	public boolean isEnderecoPrincipal() {
		return enderecoPrincipal;
	}

	public void setEnderecoPrincipal(boolean enderecoPrincipal) {
		this.enderecoPrincipal = enderecoPrincipal;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((dsUrl == null) ? 0 : dsUrl.hashCode());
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
		EnderecoURL other = (EnderecoURL) obj;
		if(id != 0 && other.id != 0){
			if(id == other.id)
				return true;
		}
		if (dsUrl == null) {
			if (other.dsUrl != null)
				return false;
		} else if (!dsUrl.equals(other.dsUrl))
			return false;
		
		return true;
	}

	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.EnderecoURL dto) {
		this.setId(dto.getId());
		if(dto.getDataUltimaAlteracao() != null)
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		
		if(dto.getFinalidadeEndereco() != null){
			this.setFinalidadeEndereco(new TipoFinalidadeEndereco());
			this.getFinalidadeEndereco().dtoToDominio(dto.getFinalidadeEndereco());
		}
		
		this.setDsUrl(dto.getUrl());
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
		String principal = "S";
		
		if(dto.getFinalidadePrincipal() != null)
			principal = (dto.getFinalidadePrincipal() ? "S" : "N");
		
		this.setInPrincipalFinalidade(principal);
		
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.EnderecoURL enderecoDTO) {
		if(this.getId() > 0)
			enderecoDTO.setId(this.getId());
		if(this.getDhUltimaAlteracao() != null)
			enderecoDTO.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		
		if(this.getFinalidadeEndereco() != null){
			enderecoDTO.setFinalidadeEndereco(new FinalidadeEndereco());
			this.getFinalidadeEndereco().dominioToDto(enderecoDTO.getFinalidadeEndereco());
		}
		
		if(this.getPessoa() != null){
			if(this.getPessoa() instanceof PessoaFisica)
				enderecoDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
			if(this.getPessoa() instanceof PessoaJuridica)
				enderecoDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaJuridica());
			
			enderecoDTO.getPessoa().setId(this.getPessoa().getId());
		}
			
		
		enderecoDTO.setUrl(this.getDsUrl());
		enderecoDTO.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		boolean principal = true;
		
		if(this.getInPrincipalFinalidade() != null)
			principal = this.getInPrincipalFinalidade().equalsIgnoreCase("S");
		
		enderecoDTO.setFinalidadePrincipal(principal);
		
	}
	
}
