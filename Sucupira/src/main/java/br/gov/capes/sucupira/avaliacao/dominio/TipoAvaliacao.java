package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoAvaliacaoAdapter;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

/**
 * Entidade responsável pelo tipo de avaliação
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="tp_avaliacao", schema="ppg_avaliacao")
@Cacheable(true)
public class TipoAvaliacao implements TipoAvaliacaoAdapter {

	public static final long AVALIACAO_DE_PROGRAMAS = 1;
	
	public static final String AVALIACAO_DE_PROGRAMAS_STRING = "1";
	
	public static final long AVALIACAO_DE_CURSOS_NOVOS = 2;
	
	public static final String AVALIACAO_DE_CURSOS_NOVOS_STRING = "2";
	
	public static final long AVALIACAO_DE_MINTER_DINTER = 3;
	
	public static final long AVALIACAO_QUALIS = 4;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_TP_AVALIACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tp_avaliacao")
	private long id;
	
	/** Representa os dados de evento */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_evento")
	private Evento evento;
	
	/** Indica o nome do tipo avaliação */
	@Column(name="nm_tp_avaliacao")
	private String nmTipoAvaliacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public TipoAvaliacao(){
		
	}
	
	public TipoAvaliacao(long id){
		this.id = id;
	}
	
	public boolean isCursosNovos(){
		return id == AVALIACAO_DE_CURSOS_NOVOS;
	}

	public boolean isPrograma(){
		return id == AVALIACAO_DE_PROGRAMAS;
	}

	public boolean isMinterDinter(){
		return id == AVALIACAO_DE_MINTER_DINTER;
	}
	
	public boolean isQualis(){
		return id == AVALIACAO_QUALIS;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public String getNmTipoAvaliacao() {
		return nmTipoAvaliacao;
	}

	public void setNmTipoAvaliacao(String nmTipoAvaliacao) {
		this.nmTipoAvaliacao = nmTipoAvaliacao;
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
		final int PRIME = 31;
		int result = 1;
		result = PRIME * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		TipoAvaliacao other = (TipoAvaliacao) obj;
		if (id != other.id) {
			return false;
		}
		return true;
	}
	@Override
	public long isAvaliacaoDeCursosNovos() {
		return AVALIACAO_DE_CURSOS_NOVOS;
	}

	@Override
	public long isAvaliacaoDeProgramas() {
		return AVALIACAO_DE_PROGRAMAS;
	}

	@Override
	public long isAvaliacaoMinterDinter() {
		return AVALIACAO_DE_MINTER_DINTER;
	}

	@Override
	public long isAvaliacaoQualis() {
		return AVALIACAO_QUALIS;
	}
}