package br.gov.capes.sucupira.gestaoppg.dominio;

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

/**
 * Tabela responsável por representar os tipos de origem das solicitações provenientes do coordenador de programa ou pró-reitor.
 * Por exemplo, definir se a origem é proveniente da avaliação da quadrienal, se é uma decisão própria do programa, etc.
 * 
 * @author gabrielAR
 *
 */
@Entity
@Table(name="TIPO_ORIGEM_SOLICITACAO", schema="PPG_GESTAO")
public class TipoOrigemSolicitacao implements PersistDBLog {
	
	private static final long serialVersionUID = 1827759747503669706L;
	
	public static final long INDICACAO_AVALIACAO_QUADRIENAL = 1;
	public static final long SOLICITACAO_EVENTUAL = 2;
	public static final long INDICACAO_AREA_CAPES = 3;

	/* Identificador do tipo de origem da solicitação */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="PPG_INFORMACAO.SQ_MENSAGEM_TIPO_PAPEL", allocationSize = 1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
	@Column(name="ID_TIPO_ORIGEM_SOLICITACAO")
	private long id;
	
	/* Nome do tipo de origem de solicitação. */
	@Column(name="NM_TIPO_ORIGEM_SOLICITACAO")
	private String nome;

	/* Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Usuário responsável pela última alteração. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public TipoOrigemSolicitacao() {
	}

	public TipoOrigemSolicitacao(long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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
		TipoOrigemSolicitacao other = (TipoOrigemSolicitacao) obj;
		if (id != other.id)
			return false;
		return true;
	}

}