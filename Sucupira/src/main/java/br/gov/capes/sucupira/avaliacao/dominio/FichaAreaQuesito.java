package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa a Ficha da Área de Quesito
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_area_quesito", schema="ppg_avaliacao")
public class FichaAreaQuesito implements PersistDBLog, ICloneable<FichaAreaQuesito>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_area_quesito", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_area_quesito")
	private long id;
	
	/** Representa o quesito para preechimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_quesito_ficha_avaliacao")
	private QuesitoFichaAvaliacao quesito;
	
	/** Representa a ficha de área a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_avaliacao")
	private FichaAreaAvaliacao fichaArea;
	
	/** Representa a ficha de avaliação a ser preenchida */ 
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao")
	private FichaAvaliacao ficha;
	
	/** Representa o peso atribuído a ficha */
	@Column(name="vl_peso")
	private double peso;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os itens de quesito da ficha */
	@OneToMany(mappedBy = "fichaAreaQuesito")
	private List<FichaAreaItemQuesito> itens;
	
	/** Transient que representa os itens removidos da ficha */
	@Transient
	private List<FichaAreaItemQuesito> itensRemovidos;
	
	/** Transient que representa o preenchimento de quesitos */
	@Transient
	private FichaPreenchidaQuesito preenchimentoQuesito;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		quesito = new QuesitoFichaAvaliacao();
		fichaArea = new FichaAreaAvaliacao();
		ficha = new FichaAvaliacao();
		itens = new ArrayList<FichaAreaItemQuesito>();
		preenchimentoQuesito = new FichaPreenchidaQuesito();
	}

	public FichaAreaQuesito clone(){
		FichaAreaQuesito fichaQuesito = CloneUtil.clone(this);
		
		fichaQuesito.ficha = CloneUtil.cloneCloneable(this.ficha);
		fichaQuesito.fichaArea = CloneUtil.cloneCloneable(this.fichaArea);
		fichaQuesito.quesito = CloneUtil.cloneCloneable(this.quesito);
		fichaQuesito.itens = null;
		
		return fichaQuesito;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public QuesitoFichaAvaliacao getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaAvaliacao quesito) {
		this.quesito = quesito;
	}

	public FichaAreaAvaliacao getFichaArea() {
		return fichaArea;
	}

	public void setFichaArea(FichaAreaAvaliacao fichaArea) {
		this.fichaArea = fichaArea;
	}

	public FichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public double getPeso() {
		return peso;
	}

	public void setPeso(double peso) {
		this.peso = peso;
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

	public List<FichaAreaItemQuesito> getItens() {
		return itens;
	}

	public void setItens(List<FichaAreaItemQuesito> itens) {
		this.itens = itens;
	}

	public List<FichaAreaItemQuesito> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(List<FichaAreaItemQuesito> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
	}
	
	public FichaPreenchidaQuesito getPreenchimentoQuesito() {
		return preenchimentoQuesito;
	}

	public void setPreenchimentoQuesito(
			FichaPreenchidaQuesito preenchimentoQuesito) {
		this.preenchimentoQuesito = preenchimentoQuesito;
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
		
		if(obj instanceof FichaAreaQuesito){
			if(this.getId() != 0)
				return ((FichaAreaQuesito)obj).getId() == this.getId();
		}
		return false;
	}

}