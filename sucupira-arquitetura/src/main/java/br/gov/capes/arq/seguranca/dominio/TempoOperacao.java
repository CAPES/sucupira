package br.gov.capes.arq.seguranca.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

@Entity
@Table(schema="ppg_auditoria",name="tempo_operacao")
public class TempoOperacao implements PersistDB {
	
	private static final long serialVersionUID = -5538931264027137095L;

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_auditoria.sq_tempo_operacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tempo_operacao")
	private long id;
	
	@Column(name="id_pessoa")
	private long idPessoa;
	
	@Column(name="dh_execucao")
	private Date dhExecucao;
	
	@Column(name="DS_URL_EXECUCAO")
	private String url;
	
	@Column(name="QT_TEMPO_EXECUCAO")
	private long tempoExecucao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public long getTempoExecucao() {
		return tempoExecucao;
	}

	public void setTempoExecucao(long tempoExecucao) {
		this.tempoExecucao = tempoExecucao;
	}

	public Date getDhExecucao() {
		return dhExecucao;
	}

	public void setDhExecucao(Date dhExecucao) {
		this.dhExecucao = dhExecucao;
	}
	
	

}
