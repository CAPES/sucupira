package br.gov.capes.sucupira.qualis.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa os anos associados ao eventos de classificação do qualis.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ano_evento_classificacao",schema="ppg_qualis")
public class AnoEventoClassificacao implements PersistDBLog, Comparable<AnoEventoClassificacao>, ICloneable<AnoEventoClassificacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_ano_evento_classificacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ano_evento_classificacao")
	private long id;
	
	/** Representa o evento que será realizado a classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_classificacao")
	private EventoClassificacao evento;
	
	/** Ano do evento de classificação. */
	@Column(name="an_evento_classificacao")
	private int ano;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		evento = new EventoClassificacao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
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
		
		if(obj instanceof AnoEventoClassificacao)
			if(this.getAno() != 0)
				return ((AnoEventoClassificacao)obj).getAno() == this.getAno();
		
		return false;
	}
	
	@Override
	public int compareTo(AnoEventoClassificacao o) {
		return Integer.compare(ano, o.getAno());
	}
	
	@Override
	public AnoEventoClassificacao clone(){
		AnoEventoClassificacao anoEventoClassificacao = CloneUtil.clone(this);
		anoEventoClassificacao.evento = CloneUtil.cloneCloneable(this.evento);
		return anoEventoClassificacao;
	}
	
}