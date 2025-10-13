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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa as situações que a glosa pode ter.
 * 
 * @author Alysson Lima
 *
 */

@Entity
@Table(name="situacao_glosa", schema="ppg_painel_indicadores")
public class SituacaoGlosa implements PersistDBLog{

	
	public static final long GLOSA_ESTORNO_PENDENTE_HOMOLOGACAO = 1;
	
	public static final long HOMOLOGADO_COORDENADOR = 2;
	
	public static final long RECUSADO_COORDENADOR = 3;
	
	public static final long HOMOLOGADO_DAV = 4;
		
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_situacao_glosa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_glosa")
	private long id;
	
	/** Descrição da situação da glosa */
	@Column(name="ds_situacao_glosa")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public SituacaoGlosa(){		
	}
	
	public SituacaoGlosa(long id){
		this.id = id;
	}
	
	public boolean isGlosadoConsultor(){
		return this.id == GLOSA_ESTORNO_PENDENTE_HOMOLOGACAO;
	}
	
	public boolean isHomologadoCoordenador(){
		return this.id == HOMOLOGADO_COORDENADOR;
	}
	
	public boolean isHomologadoDAV(){
		return this.id == HOMOLOGADO_DAV;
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
