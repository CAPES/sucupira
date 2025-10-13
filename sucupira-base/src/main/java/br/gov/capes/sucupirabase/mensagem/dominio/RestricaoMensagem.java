package br.gov.capes.sucupirabase.mensagem.dominio;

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

/**
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name = "RESTRICAO_MENSAGEM", schema = "PPG_INFORMACAO")
public class RestricaoMensagem implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INFORMACAO.SQ_RESTRICAO_MENSAGEM", allocationSize = 1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
	@Column(name = "ID_RESTRICAO_MENSAGEM")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name = "ID_MENSAGEM_TIPO_PAPEL")
	private MensagemTipoPapel mensagemTipoPapel;
	
	@Column(name = "ID_PROGRAMA_COORDENADOR")
	private Long idProgramaCoordenador;
	
	@Column(name = "ID_IES_PRO_REITOR")
	private Long idIesProReitor;
	
	@Column(name = "ID_AREA_AVALIACAO_COORDENADOR")
	private Long idAreaCordenador;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Usuário responsável pela última alteração. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public MensagemTipoPapel getMensagemTipoPapel() {
		return mensagemTipoPapel;
	}

	public void setMensagemTipoPapel(MensagemTipoPapel mensagemTipoPapel) {
		this.mensagemTipoPapel = mensagemTipoPapel;
	}

	public Long getIdProgramaCoordenador() {
		return idProgramaCoordenador;
	}

	public void setIdProgramaCoordenador(Long idProgramaCoordenador) {
		this.idProgramaCoordenador = idProgramaCoordenador;
	}

	public Long getIdIesProReitor() {
		return idIesProReitor;
	}

	public void setIdIesProReitor(Long idIesProReitor) {
		this.idIesProReitor = idIesProReitor;
	}

	public Long getIdAreaCordenador() {
		return idAreaCordenador;
	}

	public void setIdAreaCordenador(Long idAreaCordenador) {
		this.idAreaCordenador = idAreaCordenador;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
	

}
