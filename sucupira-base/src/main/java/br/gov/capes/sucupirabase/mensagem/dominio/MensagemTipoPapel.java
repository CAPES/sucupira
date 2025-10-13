package br.gov.capes.sucupirabase.mensagem.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Especialização de {@link Mensagem} responsável por fazer a associação de uma mensagem com o tipo papel pessoa que visualizará a mesma.
 * 
 * @author gabrielAR
 *
 */
@Entity
@Table(name="MENSAGEM_TIPO_PAPEL", schema="PPG_INFORMACAO")
public class MensagemTipoPapel implements PersistDBLog {

	private static final long serialVersionUID = 5427114771338223098L;

	/* Identificador da entidade responsável por diferenciar as associações de uma mensagem a um tipo papel pessoa. */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="PPG_INFORMACAO.SQ_MENSAGEM_TIPO_PAPEL", allocationSize = 1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
	@Column(name="ID_MENSAGEM_TIPO_PAPEL")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_MENSAGEM")
	private Mensagem mensagem;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TP_PAPEL_PESSOA")
	private TipoPapelPessoa tipoPapel;
	
	/* Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Usuário responsável pela última alteração. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="mensagemTipoPapel")
	private List<RestricaoMensagem> restricoes;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Mensagem getMensagem() {
		return mensagem;
	}

	public void setMensagem(Mensagem mensagem) {
		this.mensagem = mensagem;
	}

	public TipoPapelPessoa getTipoPapel() {
		return tipoPapel;
	}

	public void setTipoPapel(TipoPapelPessoa tipoPapel) {
		this.tipoPapel = tipoPapel;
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
	
	public List<RestricaoMensagem> getRestricoes() {
		return restricoes;
	}

	public void setRestricoes(List<RestricaoMensagem> restricoes) {
		this.restricoes = restricoes;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		MensagemTipoPapel other = (MensagemTipoPapel) obj;
		if (id != other.id)
			return false;
		return true;
	}
}