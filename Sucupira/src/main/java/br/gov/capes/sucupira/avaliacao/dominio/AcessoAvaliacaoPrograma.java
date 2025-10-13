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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade responsável por criar uma liberação de acesso dos programas avaliados a comissão.
 * A liberação é dada ao conjunto de consultores da clientela pelo período delimitado.
 * 
 * @author taeko
 *
 */
@Entity
@Table(schema="PPG_AVALIACAO",name="ACESSO_AVALIACAO_PROGRAMA")
public class AcessoAvaliacaoPrograma implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="PPG_AVALIACAO.SQ_ACESSO_AVALIACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ACESSO_AVALIACAO_PROGRAMA")
	private long id;
	
	/** Clientela cujo acesso esta sendo liberado */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_CONTEXTO_AVALIACAO")
	private ContextoAvaliacao clientela;
	
	/** Data de início da liberação */
	@Column(name="DT_INICIO")
	@Temporal(TemporalType.DATE)
	private Date inicio;
	
	/** Data de término da liberação */
	@Column(name="DT_FIM")
	@Temporal(TemporalType.DATE)
	private Date fim;
	
	/** Data e hora de ultima alteração do registro */
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração no registro */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public ContextoAvaliacao getClientela() {
		return clientela;
	}

	public void setClientela(ContextoAvaliacao clientela) {
		this.clientela = clientela;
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

}
