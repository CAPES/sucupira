package br.gov.capes.sucupira.minter_dinter.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;

@Entity
@Table(schema="PPG_MINTER_DINTER", name="SOL_MINTER_DINTER_INSTITUICAO")
public class SolicitacaoMinterDinterInstituicao implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_MINTER_DINTER.SQ_SOL_MINTER_DINTER_INST", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_MINTER_DINTER_INST")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_SOL_PROGRAMA_MINTER_DINTER")
	private SolicitacaoProgramaMinterDinter solicitacaoMinterDinter;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PESSOA_JURIDICA")
	private PessoaJuridica instituicao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PESSOA_FISICA_RECEPTORA")
	private PessoaFisicaPre coordenadorReceptora;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Column(name="IN_IES_RESPONSAVEL")
	private Boolean iesResponsavel;
	
	public SolicitacaoMinterDinterInstituicao() {
		this.solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		this.instituicao = new PessoaJuridica();
		this.coordenadorReceptora = new PessoaFisicaPre();
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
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
		SolicitacaoMinterDinterInstituicao other = (SolicitacaoMinterDinterInstituicao) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoProgramaMinterDinter getSolicitacaoMinterDinter() {
		return solicitacaoMinterDinter;
	}

	public void setSolicitacaoMinterDinter(SolicitacaoProgramaMinterDinter solicitacaoMinterDinter) {
		this.solicitacaoMinterDinter = solicitacaoMinterDinter;
	}

	public PessoaJuridica getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(PessoaJuridica instituicao) {
		this.instituicao = instituicao;
	}

	public PessoaFisicaPre getCoordenadorReceptora() {
		return coordenadorReceptora;
	}

	public void setCoordenadorReceptora(PessoaFisicaPre coordenadorReceptora) {
		this.coordenadorReceptora = coordenadorReceptora;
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

	public Boolean getIesResponsavel() {
		return iesResponsavel;
	}

	public void setIesResponsavel(Boolean iesResponsavel) {
		this.iesResponsavel = iesResponsavel;
	}
}