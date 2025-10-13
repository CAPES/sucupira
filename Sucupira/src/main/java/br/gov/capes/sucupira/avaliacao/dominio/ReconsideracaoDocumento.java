package br.gov.capes.sucupira.avaliacao.dominio;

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
 * Entidade que representa os dados de Reconsideração de Documento
 * 
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="RECONSIDERACAO_DOCUMENTO", schema="PPG_AVALIACAO")
public class ReconsideracaoDocumento implements PersistDBLog, EntidadeArquivo {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_RECONSIDERACAO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RECONSIDERACAO_DOCUMENTO")
	private long id;
	
	/** Representa o pedido de reconsideração de documento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_reconsideracao")
	private Reconsideracao reconsideracao;
	
	/** Identificador do documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa o arquivo para anexo */
	@Transient
	private Arquivo arquivo;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;

	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;

	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;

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
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		// TODO Auto-generated method stub
		
	}

}
