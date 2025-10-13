package br.gov.capes.sucupira.lattes.dominio;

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
import br.gov.capes.sucupira.coletaonline.dominio.Producao;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="CURRICULO_LATTES_PRODUCAO", schema="PPG_INTEGRACAO_LATTES")
public class CurriculoProducaoLattes implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INTEGRACAO_LATTES.SQ_CURRICULO_LATTES_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CURRICULO_LATTES_PRODUCAO")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CURRICULO_LATTES")
	private CurriculoLattes curriculo;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PRODUCAO_LATTES")
	private ProducaoLattes producaoLattes;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PRODUCAO_INTELECTUAL")
	private Producao producao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public void inicializa(){
		curriculo = new CurriculoLattes();
		producaoLattes = new ProducaoLattes();
		producao = new Producao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public CurriculoLattes getCurriculo() {
		return curriculo;
	}

	public void setCurriculo(CurriculoLattes curriculo) {
		this.curriculo = curriculo;
	}

	public ProducaoLattes getProducaoLattes() {
		return producaoLattes;
	}

	public void setProducaoLattes(ProducaoLattes producaoLattes) {
		this.producaoLattes = producaoLattes;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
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