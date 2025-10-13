package br.gov.capes.sucupira.pcn.dominio;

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

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa um documento anexado à proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_documento", schema="ppg_pcn")
public class PropostaDocumento implements PersistDBLog,EntidadeArquivo{
	
	private static final long TAM_LIMITE_ARQUIVO = 5242880;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_documento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_documento")
	private long id;
	
	/** Representa uma proposta de programa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Representa o documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa um documento*/
	@Transient
	private Arquivo documento;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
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
	
	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaDocumento){
			if(this.getId() != 0)
				return ((PropostaDocumento)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public Arquivo getArquivo() {
		return documento;
	}

	@Override
	public void setArquivo(Arquivo a) {
		setDocumento(a);
	}

	@Override
	public Long getLimiteArquivo() {
		return TAM_LIMITE_ARQUIVO;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		// TODO Auto-generated method stub
		
	}

}
