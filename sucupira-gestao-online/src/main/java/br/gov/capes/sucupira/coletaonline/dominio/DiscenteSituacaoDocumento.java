package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="DISCENTE_SITUACAO_DOCUMENTO", schema="PPG_ONLINE")
public class DiscenteSituacaoDocumento implements PersistDBLog, EntidadeArquivo{

	private static final long serialVersionUID = -928185131383822611L;

	public static final long TAMANHO_MAXIMO_ANEXO_MB = 10;

	public static final List<String> EXTENSAO_VALIDAS = Arrays.asList("doc", "docx", "odt", "pdf");
	
	/** Identificador da entidade.  */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_DISCENTE_SITUACAO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_DISCENTE_SITUACAO_DOCUMENTO")
	private long id;
	
	/** Indica o id do documento.  */
	@Column(name = "ID_DOCUMENTO")
	private long idDocumento;
	
	/** Indica o tipo do documento.  */
	@Column(name ="ID_TIPO_DOCUMENTO" )
	private long tipo;
	
	/** Indica o tipo do documento.  */
	@Column(name ="ID_TP_DISCENTE_SITUACAO" )
	private long situacao;
	
	/** Discente que teve situações removidas.  */
	@Column(name = "ID_DISCENTE")
	private long discente;
	
	/** Usuário que realizou a última alteração.  */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	@Transient
	private Arquivo arquivo;

	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	@Override
	public Arquivo getArquivo() {
		return this.arquivo;
	}

	@Override
	public void setArquivo(Arquivo a) {
		this.arquivo = a;
	}

	@Override
	public long getIdDocumento() {
		return this.idDocumento;
	}

	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO_ANEXO_MB;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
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
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DiscenteSituacaoDocumento other = (DiscenteSituacaoDocumento) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public long getTipo() {
		return tipo;
	}

	public void setTipo(long tipo) {
		this.tipo = tipo;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public long getDiscente() {
		return discente;
	}

	public void setDiscente(long discente) {
		this.discente = discente;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return this.dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return this.dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}
	
}
