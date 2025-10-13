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
 * Representa o histórico de situações das classificações de veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_classificacao_veiculo", schema="ppg_qualis")
public class SituacaoClassificacaoVeiculo implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_situacao_classificacao_veic", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_classificacao_veic")
	private long id;
	
	/** Indica a classificação do veículo associada. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_classificacao_veiculo")
	private ClassificacaoVeiculo classificacao;
	
	/** Indica o tipo da situação da classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_situacao_classificacao")
	private TipoSituacaoClassificacao tipo;
	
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
		classificacao = new ClassificacaoVeiculo();
		tipo = new TipoSituacaoClassificacao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ClassificacaoVeiculo getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(ClassificacaoVeiculo classificacao) {
		this.classificacao = classificacao;
	}

	public TipoSituacaoClassificacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoClassificacao tipo) {
		this.tipo = tipo;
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
		
		if(obj instanceof SituacaoClassificacaoVeiculo){
			if(this.getId() != 0)
				return ((SituacaoClassificacaoVeiculo)obj).getId() == this.getId();
		}
		return false;
	}
	
}