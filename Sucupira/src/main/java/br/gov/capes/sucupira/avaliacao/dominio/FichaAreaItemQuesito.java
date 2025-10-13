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

/**
 * Representa a associação entre o item do quesito e a ficha da área de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_area_item_quesito", schema="ppg_avaliacao")
public class FichaAreaItemQuesito implements PersistDBLog, ICloneable<FichaAreaItemQuesito>, Comparable<FichaAreaItemQuesito> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_area_item_quesito", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_area_item_quesito")
	private long id;
	
	/** Representa o item de quesito responsável para a preenchimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_quesito_ficha")
	private ItemQuesitoFichaAvaliacao itemQuesito;
	
	/** Representa o quesito da ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_quesito_ficha_avaliacao")
	private QuesitoFichaAvaliacao quesito;
	
	/** Representa a ficha de área de quesito a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_quesito")
	private FichaAreaQuesito fichaAreaQuesito;
	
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
	
	/** Transient que indica se a ficha de área está selecionada */
	@Transient
	private boolean selecionado;
	
	/** Transient que representa o preenchimento de item de quesito */
	@Transient
	private FichaPreencItemQuesito preenchimentoItemQuesito;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		quesito = new QuesitoFichaAvaliacao();
		fichaAreaQuesito = new FichaAreaQuesito();
		preenchimentoItemQuesito = new FichaPreencItemQuesito();
	}

	public FichaAreaItemQuesito clone(){
		FichaAreaItemQuesito fichaItem = CloneUtil.clone(this);
		
		fichaItem.itemQuesito = CloneUtil.clone(this.itemQuesito);
		fichaItem.quesito = CloneUtil.cloneCloneable(this.quesito);
		fichaItem.fichaAreaQuesito = CloneUtil.cloneCloneable(this.fichaAreaQuesito);
		
		return fichaItem;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ItemQuesitoFichaAvaliacao getItemQuesito() {
		return itemQuesito;
	}

	public void setItemQuesito(ItemQuesitoFichaAvaliacao itemQuesito) {
		this.itemQuesito = itemQuesito;
	}

	public QuesitoFichaAvaliacao getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaAvaliacao quesito) {
		this.quesito = quesito;
	}

	public FichaAreaQuesito getFichaAreaQuesito() {
		return fichaAreaQuesito;
	}

	public void setFichaAreaQuesito(FichaAreaQuesito fichaAreaQuesito) {
		this.fichaAreaQuesito = fichaAreaQuesito;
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

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public FichaPreencItemQuesito getPreenchimentoItemQuesito() {
		return preenchimentoItemQuesito;
	}

	public void setPreenchimentoItemQuesito(
			FichaPreencItemQuesito preenchimentoItemQuesito) {
		this.preenchimentoItemQuesito = preenchimentoItemQuesito;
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
		
		if(obj instanceof FichaAreaItemQuesito){
			if(this.getId() != 0)
				return ((FichaAreaItemQuesito)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(FichaAreaItemQuesito o) {
		if (o.getItemQuesito().getOrdem() == this.getItemQuesito().getOrdem())
			return 0;
		else if (o.getItemQuesito().getOrdem() > this.getItemQuesito().getOrdem())
			return -1;
		else
			return 1;
	}

}