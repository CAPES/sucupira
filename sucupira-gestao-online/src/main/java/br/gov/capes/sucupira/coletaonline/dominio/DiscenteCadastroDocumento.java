package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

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
@Table(name = "DISCENTE_CADASTRO_DOCUMENTO", schema = "PPG_ONLINE")
public class DiscenteCadastroDocumento implements PersistDBLog, EntidadeArquivo {
	
	private static final long serialVersionUID = -8577455793138564157L;

	public static final long TAMANHO_MAXIMO_ANEXO_MB = 10;
	
	@Id
	@Column(name="ID_DISCENTE_CADASTRO_DOCUMENTO")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DISCENTE_CADASTRO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	@Column(name="ID_DISCENTE")
	private long idDiscente;
	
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
		return idDocumento;
	}

	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO_ANEXO_MB;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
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

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

}
