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

@Entity
@Table(name="tipo_sit_fase_even_glosa_ar", schema="ppg_painel_indicadores")
public class TipoSituacaoFaseEventoGlosaArea implements PersistDBLog{

	public static final long ABERTO = 1;
	
	public static final long LIBERADO_COORDENADOR = 2;
	
	public static final long LIBERADO_CONSULTOR = 3;
	
	public static final long GLOSADO = 4;
	
	public static final long HOMOLOGADO = 5;
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_situacao_fase_even_glosa_ar", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_sit_fase_even_glosa_ar")
	private long id;
	
	@Column(name="nm_tipo_sit_fase_even_glosa_ar")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public TipoSituacaoFaseEventoGlosaArea() {
		super();		
	}
	
	public TipoSituacaoFaseEventoGlosaArea(long id) {
		super();
		this.id = id;
	}
	
	public boolean isAberto(){
		return id == ABERTO;
	}
	
	public boolean isLiberadoCoordenador(){
		return id == LIBERADO_COORDENADOR;
	}
	
	public boolean isLiberadoConsultor(){
		return id == LIBERADO_CONSULTOR;
	}
	
	public boolean isGlosado(){
		return id == GLOSADO;
	}
	
	public boolean isHomologado(){
		return id == HOMOLOGADO;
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
