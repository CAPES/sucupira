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

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(schema = "PPG_ONLINE", name = "VISUALIZACAO_MANUAL")
public class VisualizacaoManual implements PersistDBLog {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_VISUALIZACAO_MANUAL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_VISUALIZACAO_MANUAL")
	private long id;
	
	@Column(name = "ID_PESSOA")
	private long idPessoa;
	
	@Column(name = "ID_DOCUMENTO")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração.  */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;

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
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

}
