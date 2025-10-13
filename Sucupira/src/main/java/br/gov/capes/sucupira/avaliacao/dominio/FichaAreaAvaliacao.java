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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * Representa a ficha de área de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_area_avaliacao", schema="ppg_avaliacao")
public class FichaAreaAvaliacao implements PersistDBLog, ICloneable<FichaAreaAvaliacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_area_avaliacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_area_avaliacao")
	private long id;
	
	/** Representa a ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao")
	private FichaAvaliacao ficha;
	
	/** Representa a área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao area;
	
	/** Representa a situação de ficha da área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_sit_ficha_area_avaliacao")
	private SituacaoFichaAreaAvaliacao situacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica se a ficha de avaliação é consistente */
	@Transient
	private boolean consistente;
	
	/** Transient que indica se a ficha de avaliação está selecionada */
	@Transient
	private boolean selecionada;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		ficha = new FichaAvaliacao();
		area = new AreaAvaliacao();
		situacao = new SituacaoFichaAreaAvaliacao();
		consistente = false;
		selecionada = false;
	}

	public FichaAreaAvaliacao clone(){
		FichaAreaAvaliacao fichaArea = CloneUtil.clone(this);
		
		fichaArea.area = CloneUtil.clone(this.area);
		fichaArea.ficha = CloneUtil.cloneCloneable(this.ficha);
		fichaArea.situacao = CloneUtil.clone(this.situacao);
		
		return fichaArea;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public SituacaoFichaAreaAvaliacao getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoFichaAreaAvaliacao situacao) {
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
	
	public boolean isConsistente() {
		return consistente;
	}

	public void setConsistente(boolean consistente) {
		this.consistente = consistente;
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
		
		if(obj instanceof FichaAreaAvaliacao){
			if(this.getId() != 0)
				return ((FichaAreaAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
	}

}