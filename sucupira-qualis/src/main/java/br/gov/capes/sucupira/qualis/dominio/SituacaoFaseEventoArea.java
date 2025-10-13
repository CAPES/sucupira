package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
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
 * Representa o histórico das fases em que uma determinada área se encontra em um dado evento.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_fase_evento_area", schema="ppg_qualis")
public class SituacaoFaseEventoArea implements PersistDBLog, ICloneable<SituacaoFaseEventoArea>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_situacao_fase_evento_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_fase_evento_area")
	private long id;
	
	/** Representa o tipo da fase. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_sit_fase_evento_area")
	private TipoSituacaoFaseEventoArea tipo;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_fase_evento_area")
	private FaseEventoArea fase;
	
	/** Representa a descrição sobre a situação da fase. */
	@Lob
	@Column(name="tx_justificativa",columnDefinition = "clob")
	private String justificativa;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoSituacaoFaseEventoArea getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoFaseEventoArea tipo) {
		this.tipo = tipo;
	}

	public FaseEventoArea getFase() {
		return fase;
	}

	public void setFase(FaseEventoArea fase) {
		this.fase = fase;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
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
	public SituacaoFaseEventoArea clone(){
		SituacaoFaseEventoArea situacao = CloneUtil.clone(this);
		situacao.fase = CloneUtil.cloneCloneable(this.fase);
		situacao.tipo = CloneUtil.clone(this.tipo);
		return situacao;
	}
	
}