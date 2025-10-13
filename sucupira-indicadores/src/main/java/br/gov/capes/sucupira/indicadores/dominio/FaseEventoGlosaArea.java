package br.gov.capes.sucupira.indicadores.dominio;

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
import br.gov.capes.corporativo.dominio.AreaAvaliacao;


@Entity
@Table(name="fase_evento_glosa_area", schema="ppg_painel_indicadores")
public class FaseEventoGlosaArea implements PersistDBLog{

	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_fase_evento_glosa_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_fase_evento_glosa_area")
	private long id;
	
	/** Representa a situação da fase. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_st_fase_evento_glosa_area")
	private SituacaoFaseEventoGlosaArea situacao;
	
	/** Representa a área de avaliação vinculada ao evento para a glosa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao area;
		
	/** Representa o evento que será realizado a glosa  */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_glosa")
	private EventoGlosa evento;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="fase")
	private List<SituacaoFaseEventoGlosaArea> historico;
	
	public void inicializaDados(){
		situacao = new SituacaoFaseEventoGlosaArea();
		area = new AreaAvaliacao();
		evento = new EventoGlosa();		
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SituacaoFaseEventoGlosaArea getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoFaseEventoGlosaArea situacao) {
		this.situacao = situacao;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public EventoGlosa getEvento() {
		return evento;
	}

	public void setEvento(EventoGlosa evento) {
		this.evento = evento;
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
	
}
