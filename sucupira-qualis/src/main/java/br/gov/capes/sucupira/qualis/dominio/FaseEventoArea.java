package br.gov.capes.sucupira.qualis.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * Representa a fase do evento em que as produções de determinada área se encontram.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="fase_evento_area", schema="ppg_qualis")
public class FaseEventoArea implements PersistDBLog, Comparable<FaseEventoArea>, ICloneable<FaseEventoArea>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_fase_evento_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_fase_evento_area")
	private long id;
	
	/** Representa a área de avaliação vinculada ao evento para a classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao area;
	
	/** Representa o evento que será realizado a classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_classificacao")
	private EventoClassificacao evento;
	
	/** Representa a situação da fase. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_fase_evento_area")
	private SituacaoFaseEventoArea situacao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="fase")
	private List<SituacaoFaseEventoArea> historico;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		area = new AreaAvaliacao();
		evento = new EventoClassificacao();
		situacao = new SituacaoFaseEventoArea();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public SituacaoFaseEventoArea getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoFaseEventoArea situacao) {
		this.situacao = situacao;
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
	
	public List<SituacaoFaseEventoArea> getHistorico() {
		return historico;
	}

	public void setHistorico(List<SituacaoFaseEventoArea> historico) {
		this.historico = historico;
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
		
		if(obj instanceof FaseEventoArea){
			if(this.getId() != 0)
				return ((FaseEventoArea)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public int compareTo(FaseEventoArea fase) {
		if(area.getNome().equalsIgnoreCase(fase.getArea().getNome()) && evento.getNome().equalsIgnoreCase(fase.getEvento().getNome()))
			return 0;
		else
			return 1;
	}
	
	@Override
	public FaseEventoArea clone(){
		FaseEventoArea fase = CloneUtil.clone(this);
		fase.evento = CloneUtil.cloneCloneable(this.evento);
		fase.area = CloneUtil.clone(this.area);
		fase.situacao = CloneUtil.cloneCloneable(this.situacao);
		return fase;
	}
	
}