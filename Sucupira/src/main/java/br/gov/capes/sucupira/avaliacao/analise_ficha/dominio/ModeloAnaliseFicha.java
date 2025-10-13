package br.gov.capes.sucupira.avaliacao.analise_ficha.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(schema="PPG_AVALIACAO",name="MODELO_ANALISE_FICHA")
public class ModeloAnaliseFicha implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="PPG_AVALIACAO.SQ_MODELO_ANALISE_FICHA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_MODELO_ANALISE_FICHA")
	private long id;
	
	@Column(name="NM_MODELO_ANALISE")
	private String nome;
	
	@Column(name="NR_TIPO_ANALISE")
	private long tipoAnaliseId;
	
	@Column(name="NR_MODELO_ANALISE")
	private long modeloAnaliseId;
	
	@Column(name="NR_MODELO_TIPO_ANALISE")
	private long modeloTipoAnaliseId;
	
	@Lob
	@Column(name="TX_MODELO_ANALISE", columnDefinition="CLOB")
	private String modelo;
	
	@Lob
	@Column(name="TX_PARAMETRIZACAO", columnDefinition="CLOB")
	private String parametrizacao;
	
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	/** Data e hora de ultima alteração do registro */
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração no registro */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	@Transient
	private String tipoAnaliseNome;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public long getTipoAnaliseId() {
		return tipoAnaliseId;
	}

	public void setTipoAnaliseId(long tipoAnaliseId) {
		this.tipoAnaliseId = tipoAnaliseId;
	}

	public long getModeloAnaliseId() {
		return modeloAnaliseId;
	}

	public void setModeloAnaliseId(long modeloAnaliseId) {
		this.modeloAnaliseId = modeloAnaliseId;
	}

	public long getModeloTipoAnaliseId() {
		return modeloTipoAnaliseId;
	}

	public void setModeloTipoAnaliseId(long modeloTipoAnaliseId) {
		this.modeloTipoAnaliseId = modeloTipoAnaliseId;
	}

	public String getModelo() {
		return modelo;
	}

	public void setModelo(String modelo) {
		this.modelo = modelo;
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

	public String getTipoAnaliseNome() {
		return tipoAnaliseNome;
	}

	public void setTipoAnaliseNome(String tipoAnaliseNome) {
		this.tipoAnaliseNome = tipoAnaliseNome;
	}

	public String getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(String parametrizacao) {
		this.parametrizacao = parametrizacao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ModeloAnaliseFicha other = (ModeloAnaliseFicha) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
}
