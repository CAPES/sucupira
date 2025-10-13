package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.cadastropessoas.modelo.Papel;
import br.gov.capes.cadastropessoas.modelo.TipoPapel;

/**
 * Entidade responsável em relacionar uma Pessoa associada ao Papel
 * 
 * @author Thiago Adelino
 * 
 */
@Entity
@Immutable
@Table(name="papel_pessoa", schema="corporativo")
public class PapelPessoa implements PersistDBLog, DominioServicoPessoa<Papel>, ICloneable<PapelPessoa>{
	
	/** Identificador da entidade */
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE,generator="SQ_PAPEL_PESSOA")
	@SequenceGenerator(name="SQ_PAPEL_PESSOA", sequenceName="corporativo.SQ_PAPEL_PESSOA",allocationSize=1)
	@Column(name="id_papel_pessoa")
	private long id;
	
	/** Pessoa Associada ao Papel */
	@ManyToOne
	@JoinColumn(name="id_pessoa",insertable=false,updatable=false)
	private Pessoa pessoa;
	
	/** Identificador do tipo do papel pessoa*/
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_papel")
	private TipoPapelPessoa tipoPapel;
	
	/** Usuário que rezlizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Associa a pessoa jurídica ao papel pessoa */
	@Transient
	private PessoaJuridica pessoaJuridica;
	
	@Transient
	private PessoaFisica pessoaFisica;
	
	/** 
	 * Construtor padrão
	 */
	public PapelPessoa(){
		
	}
	
	public PapelPessoa(long id){
		this.id = id;
	}

	@Override
	public PapelPessoa clone() {
		PapelPessoa papel = CloneUtil.clone(this);
		papel.pessoa = CloneUtil.cloneCloneable(this.pessoa);
		papel.tipoPapel = CloneUtil.cloneCloneable(this.tipoPapel);
		return papel;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoPapelPessoa getTipoPapel() {
		return tipoPapel;
	}

	public void setTipoPapel(TipoPapelPessoa tipoPapel) {
		this.tipoPapel = tipoPapel;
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

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public PessoaJuridica getPessoaJuridica() {
		return pessoaJuridica;
	}

	public void setPessoaJuridica(PessoaJuridica pessoaJuridica) {
		this.pessoaJuridica = pessoaJuridica;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PapelPessoa){
			if(this.getId() != 0)
				return ((PapelPessoa)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public void dtoToDominio(Papel dto) {
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		if(dto.getPessoa() != null){
			if(dto.getPessoa() instanceof br.gov.capes.cadastropessoas.modelo.PessoaFisica){
				this.setPessoa(new PessoaFisica());
				if(dto.getPessoa().getId() != null)
					this.getPessoa().setId(dto.getPessoa().getId());
			}else{
				this.setPessoa(new PessoaJuridica());
				if(dto.getPessoa().getId() != null)
					this.getPessoa().setId(dto.getPessoa().getId());
			}
		}
		
		if(dto.getDataUltimaAlteracao() != null){
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		}
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
		if(dto.getTipoPapel() != null){
			this.setTipoPapel(new TipoPapelPessoa());
			this.getTipoPapel().dtoToDominio(dto.getTipoPapel());
		}
		
	}

	@Override
	public void dominioToDto(Papel dto) {
		if(this.getId() > 0){
			dto.setId(this.getId());
		}
		if(this.getPessoa() != null){
			if(this.getPessoa() instanceof PessoaFisica){
				dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
				if(this.getPessoa().getId() != 0){
					dto.getPessoa().setId(this.getPessoa().getId());
				}
			}else{
				dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaJuridica());
				if(this.getPessoa().getId() != 0){
					dto.getPessoa().setId(this.getPessoa().getId());
				}
			}
		}
		
		if(this.getDhUltimaAlteracao() != null){
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		}
		dto.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		
		if(this.getTipoPapel() != null){
			dto.setTipoPapel(new TipoPapel());
			this.getTipoPapel().dominioToDto(dto.getTipoPapel());
		}
		
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}
	
}
