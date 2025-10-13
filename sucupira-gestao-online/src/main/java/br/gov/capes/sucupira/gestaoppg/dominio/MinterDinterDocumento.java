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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade responsável por manter os documentos anexado a projeto minter/dinter/turma fora de sede.
 * 
 * @author taeko
 *
 */
@Entity
@Table(name="MINTER_DINTER_DOCUMENTO", schema="PPG_GESTAO")
public class MinterDinterDocumento implements PersistDBLog, EntidadeArquivo {

	/** Indica a chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_minter_dinter_documento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_minter_dinter_documento")
	private long id;
	
	/** Identificador do projeto minter/dinter/turma fora de sede */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="id_minter_dinter")
	private ProgramaMinterDinter minterDinter;

	/** Identificador do arquivo vindo do serviço de documentos */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Identificador do usuário que realizou a última alteração no registro */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data/hora em que foi realizada a última alteração no registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	@Transient
	private Arquivo arquivo;
	
	public MinterDinterDocumento() {
		this.minterDinter = new ProgramaMinterDinter();
	}
	
	public MinterDinterDocumento(long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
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
		MinterDinterDocumento other = (MinterDinterDocumento) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public Arquivo getArquivo() {
		return arquivo;
	}

	@Override
	public void setArquivo(Arquivo a) {
		this.arquivo = a;
	}

	@Override
	public Long getLimiteArquivo() {
		return null;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
	}

}
