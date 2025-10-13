package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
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
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaJuridica;

/**
 * Tabela que representa a associação entre um programa minter dinter com Instituições (Pessoa Juridica), que são as Instituições receptoras para o programa Minter Dinter.
 * 
 * @author Gabriel Rodrigues
 *
 */
@Entity
@Table(schema="PPG_GESTAO", name="MINTER_DINTER_INSTITUICAO")
public class MinterDinterInstituicao implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_MINTER_DINTER_INSTITUICAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator ="seqGenerator")
	@Column(name="ID_MINTER_DINTER_INSTITUICAO")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MINTER_DINTER")
	private ProgramaMinterDinter programaMinterDinter;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PESSOA_JURIDICA")
	private PessoaJuridica instituicao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@OneToMany(mappedBy = "minterDinterInstituicao", fetch=FetchType.LAZY)
    @OrderBy("inicio desc")
	private List<MinterDinterCoordenadorReceptor> coordenadoresReceptor;
	
	@Transient
	private String cdInstituicao;
	
	@Transient
	private String sgInstituicao;
	
	@Transient
	private MinterDinterCoordenadorReceptor coordenadorAtual;
	
	public MinterDinterInstituicao() {
		this.programaMinterDinter = new ProgramaMinterDinter();
		this.instituicao = new PessoaJuridica();
		this.coordenadoresReceptor = new ArrayList<MinterDinterCoordenadorReceptor>();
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
		MinterDinterInstituicao other = (MinterDinterInstituicao) obj;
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

	public ProgramaMinterDinter getProgramaMinterDinter() {
		return programaMinterDinter;
	}

	public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
		this.programaMinterDinter = programaMinterDinter;
	}

	public PessoaJuridica getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(PessoaJuridica instituicao) {
		this.instituicao = instituicao;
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

	public String getCdInstituicao() {
		return cdInstituicao;
	}

	public void setCdInstituicao(String cdInstituicao) {
		this.cdInstituicao = cdInstituicao;
	}

	public String getSgInstituicao() {
		return sgInstituicao;
	}

	public void setSgInstituicao(String sgInstituicao) {
		this.sgInstituicao = sgInstituicao;
	}

	public List<MinterDinterCoordenadorReceptor> getCoordenadoresReceptor() {
		return coordenadoresReceptor;
	}

	public void setCoordenadoresReceptor(List<MinterDinterCoordenadorReceptor> coordenadoresReceptor) {
		this.coordenadoresReceptor = coordenadoresReceptor;
	}

	public MinterDinterCoordenadorReceptor getCoordenadorAtual() {
		return coordenadorAtual;
	}

	public void setCoordenadorAtual(MinterDinterCoordenadorReceptor coordenadorAtual) {
		this.coordenadorAtual = coordenadorAtual;
	}
	
}