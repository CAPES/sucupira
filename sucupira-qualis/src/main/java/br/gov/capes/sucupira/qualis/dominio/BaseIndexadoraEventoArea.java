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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="BASE_INDEXADORA_EVENTO_AREA", schema="ppg_qualis")
public class BaseIndexadoraEventoArea implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_base_indexadora", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_BASE_INDEXADORA_EVENTO_AREA")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="ID_BASE_INDEXADORA")
	private BaseIndexadora baseIndexadora;
	
	/** Indica o evento de classificação no qual houve esta classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_fase_evento_area")
	private FaseEventoArea faseEvento;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public BaseIndexadora getBaseIndexadora() {
		return baseIndexadora;
	}

	public void setBaseIndexadora(BaseIndexadora baseIndexadora) {
		this.baseIndexadora = baseIndexadora;
	}

	public FaseEventoArea getFaseEvento() {
		return faseEvento;
	}

	public void setFaseEvento(FaseEventoArea faseEvento) {
		this.faseEvento = faseEvento;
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
