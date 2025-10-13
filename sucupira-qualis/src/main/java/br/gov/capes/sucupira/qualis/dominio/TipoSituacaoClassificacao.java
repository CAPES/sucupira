package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa o tipo da situação das classificações.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tipo_situacao_classificacao", schema="ppg_qualis")
public class TipoSituacaoClassificacao implements PersistDBLog{
	
	/** Indica que a situação está como cadastrada */
	public final static long PUBLICADA = 1;
	
	/** Indica que a situação está como homologada */
	public final static long NAO_DIVULGADA = 2;
	
	/** Indica que a situação está como recusada */
	public final static long EM_CLASSIFICACAO = 3;
	
	/** Indica que os pesos de ficha foram chancelados */
	public final static long HOMOLOGADA = 4;
	
	/** Indica que a situação está como estornada. */
	public final static long ESTORNADA = 5;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_tipo_situacao_classificacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_situacao_classificacao")
	private long id;
	
	/** Indica o nome do tipo da situação. */
	@Column(name="nm_tipo_situacao_classificacao")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public TipoSituacaoClassificacao(){
		
	}
	
	public TipoSituacaoClassificacao(long id){
		this.id = id;
	}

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
		
		if(obj instanceof TipoSituacaoClassificacao){
			if(this.getId() != 0)
				return ((TipoSituacaoClassificacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}