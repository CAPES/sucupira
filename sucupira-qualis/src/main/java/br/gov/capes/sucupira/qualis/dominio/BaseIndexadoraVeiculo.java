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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa a associação entre as bases indexadoras e os veículos de publicação.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="base_indexadora_veiculo", schema="ppg_qualis")
public class BaseIndexadoraVeiculo implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_base_indexadora_veiculo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_base_indexadora_veiculo")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_base_indexadora")
	private BaseIndexadora base;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
	@Column(name="vl_base_indexadora_ano")
	private String valorBaseAno;
	
	@Column(name="an_base_classificacao")
	private int ano;
	
	@Column(name="in_utilizado")
	private boolean utilizado;
	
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
		base = new BaseIndexadora();
		veiculo = new VeiculoPublicacao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public BaseIndexadora getBase() {
		return base;
	}

	public void setBase(BaseIndexadora base) {
		this.base = base;
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}

	public String getValorBaseAno() {
		return valorBaseAno;
	}

	public void setValorBaseAno(String valorBaseAno) {
		this.valorBaseAno = valorBaseAno;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isUtilizado() {
		return utilizado;
	}

	public void setUtilizado(boolean utilizado) {
		this.utilizado = utilizado;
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