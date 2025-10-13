package br.gov.capes.sucupira.indicadores.dominio;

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


/**
 * Entidade que representa o tipo de glosa.
 * 
 * @author Alysson Lima
 *
 */
@Entity
@Table(schema = "ppg_painel_indicadores" , name = "tipo_glosa")
public class TipoGlosa {

	public final static long DUPLICIDADE = 1;
	public final static long RELEVANCIA = 2;
	public final static long ESTORNO = 3;
		
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_tipo_glosa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_glosa")
	private long id;
	
	/** Indica o nome do tipo de glosa. */
	@Column(name="nm_tipo_glosa")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public TipoGlosa(long id){
		this.id = id;
	}
	
	public TipoGlosa(){
		
	}
		
	public String getNomeTipo(){
		if (id == DUPLICIDADE)
			return "Duplicidade";
		else if(id == RELEVANCIA)
			return "Relevância";
		else if(id == ESTORNO)
			return "Estorno";
		else
			return "";
	}
	
	public boolean isDuplicidade(){
		return id == DUPLICIDADE;
	}
	
	public boolean isRelevancia(){
		return id == RELEVANCIA;
	}
	
	public boolean isEstorno(){
		return id == ESTORNO;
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
	
}
