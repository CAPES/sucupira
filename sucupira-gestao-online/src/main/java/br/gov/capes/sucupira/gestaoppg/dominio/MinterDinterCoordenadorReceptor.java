package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Entidade responsável por manter os dados do coordenador do projeto minter/dinter/turma fora de sede na instituição receptora.
 * 
 * @author taeko
 *
 */
@Entity
@Table(name="MINTER_DINTER_COORD_RECEP", schema="PPG_GESTAO")
public class MinterDinterCoordenadorReceptor implements PersistDBLog, ICloneable<MinterDinterCoordenadorReceptor> {

	/** Indica a chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_minter_dinter_coord_recep", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_minter_dinter_coord_recep")
	private long id;
	
	/** Identificador da associação entre o projeto minter/dinter/turma fora de sede e a institução de ensino receptora cuja pessoa é coordenador */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="id_minter_dinter_instituicao")
	private MinterDinterInstituicao minterDinterInstituicao;
	
	/** Identificador da pessoa coordenador do projeto */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica coordenador;
	
	/** Data de inicio do vínculo da pessoa como coordenador do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio")
	private Date inicio;
	
	/** Data de fim do vínculo da pessoa como coordenador do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim")
	private Date fim;
	
	/** Identificador do usuário que realizou a última alteração no registro */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data/hora em que foi realizada a última alteração no registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public MinterDinterCoordenadorReceptor() {
		this.minterDinterInstituicao = new MinterDinterInstituicao();
		this.coordenador = new PessoaFisica();
	}
	
	public MinterDinterCoordenadorReceptor(long id) {
		this.id = id;
	}
	
	public MinterDinterCoordenadorReceptor clone() {
		MinterDinterCoordenadorReceptor clone = new MinterDinterCoordenadorReceptor();
		clone.id = this.id;
		clone.minterDinterInstituicao = CloneUtil.clone(this.minterDinterInstituicao);
		clone.coordenador = CloneUtil.clone(this.coordenador);
		clone.inicio = CloneUtil.clone(this.inicio);
		clone.fim = CloneUtil.clone(this.fim);
		return clone;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public MinterDinterInstituicao getMinterDinterInstituicao() {
		return minterDinterInstituicao;
	}

	public void setMinterDinterInstituicao(MinterDinterInstituicao minterDinterInstituicao) {
		this.minterDinterInstituicao = minterDinterInstituicao;
	}

	public PessoaFisica getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(PessoaFisica coordenador) {
		this.coordenador = coordenador;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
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
		MinterDinterCoordenadorReceptor other = (MinterDinterCoordenadorReceptor) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
