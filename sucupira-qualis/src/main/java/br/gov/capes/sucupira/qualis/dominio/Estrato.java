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
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;

/**
 * Representa os possíveis conceitos para a classificação de veículos/produções.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="estrato", schema="ppg_qualis")
public class Estrato implements EstratoAdapter, ICloneable<Estrato>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_estrato", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_estrato")
	private long id;
	
	/** Indica qual o subtipo de produção está associado o estrato. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipo;
	
	/** Indica a sigla do estrato. */
	@Column(name="sg_estrato")
	private String sigla;
	
	/** Indica a descrição do estrato. */
	@Column(name="ds_estrato")
	private String descricao;
	
	/** Indica o valor do estrato. */
	@Column(name="nr_estrato")
	private int valor;
	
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
		subtipo = new SubtipoProducao();
	}

	@Override
	public Estrato clone(){
		Estrato estrato = CloneUtil.clone(this);
		estrato.subtipo = CloneUtil.cloneCloneable(this.subtipo);
		return estrato;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SubtipoProducao getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(SubtipoProducaoAdapter subtipo) {
		this.subtipo = (SubtipoProducao) subtipo;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public int getValor() {
		return valor;
	}

	public void setValor(int valor) {
		this.valor = valor;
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
		
		if(obj instanceof Estrato){
			if(this.getId() != 0)
				return ((Estrato)obj).getId() == this.getId();
		}
		return false;
	}
	
}