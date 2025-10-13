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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa o item presente de um quesito em uma ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="item_quesito_ficha", schema="ppg_avaliacao")
public class ItemQuesitoFichaAvaliacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_item_quesito_ficha", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_item_quesito_ficha")
	private long id;
	
	/** Representa o quesito de ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_quesito_ficha_avaliacao")
	private QuesitoFichaAvaliacao quesito;
	
	/** Nome do item do quesito em uma ficha de avaliação */
	@Column(name="nm_item_quesito_ficha")
	private String nome;
	
	/** Ordem do item do quesito em uma ficha de avaliação */
	@Column(name="nr_ordem")
	private long ordem;
	
	/** Indica se um item é ponderável */
	@Column(name="in_ponderavel")
	private boolean ponderavel;
	
	/** Peso mínimo do item */
	@Column(name="vl_peso_minimo")
	private double pesoMinimo;
	
	/** Peso máximo do item */
	@Column(name="vl_peso_maximo")
	private double pesoMaximo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	
	/**
	 * Verifica se o peso passado está compreendido entre os pesos mínimo e máximo
	 * 
	 * @param peso
	 * @return
	 */
	public boolean isPesoAceito(double peso){
		return (peso >= this.pesoMinimo && peso <= this.pesoMaximo);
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

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public boolean isPonderavel() {
		return ponderavel;
	}

	public void setPonderavel(boolean ponderavel) {
		this.ponderavel = ponderavel;
	}

	public double getPesoMinimo() {
		return pesoMinimo;
	}

	public void setPesoMinimo(double pesoMinimo) {
		this.pesoMinimo = pesoMinimo;
	}

	public double getPesoMaximo() {
		return pesoMaximo;
	}

	public void setPesoMaximo(double pesoMaximo) {
		this.pesoMaximo = pesoMaximo;
	}
	
	/**
	 * Retorna a descrição sobre o peso passado
	 * 
	 * @return
	 */
	public String getDescricaoPesos(){
		if(ponderavel)
			return pesoMinimo + " - " + pesoMaximo;
		else
			return "-";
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
		
		if(obj instanceof ItemQuesitoFichaAvaliacao){
			if(this.getId() != 0)
				return ((ItemQuesitoFichaAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}
