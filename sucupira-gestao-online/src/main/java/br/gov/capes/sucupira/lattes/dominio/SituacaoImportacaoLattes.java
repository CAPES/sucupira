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
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Indica a situação da importação do lattes de acordo com o programa e instituição de ensino.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_importacao_lattes", schema="ppg_integracao_lattes")
public class SituacaoImportacaoLattes implements PersistDBLog{
	
	public final static int EM_PROCESSAMENTO = 1;
	public final static int PROCESSAMENTO_CONCLUIDO = 2;
	public final static int ERRO_PROCESSAMENTO = 3;
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_integracao_lattes.sq_situacao_importacao_lattes", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_importacao_lattes")
	private long id;
	
	/** Indica a instituição de ensino da importação lattes. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino ies;
	
	/** Indica o programa da importação lattes. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Indica o tipo da situação. */
	@Column(name="id_tp_situacao")
	private long tipo;
	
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
		programa = new Programa();
		ies = new InstituicaoEnsino();
	}
	
	public boolean isEmProcessamento(){
		return tipo == EM_PROCESSAMENTO;
	}
	
	public boolean isErroProcessamento(){
		return tipo == ERRO_PROCESSAMENTO;
	}
	
	public boolean isProcessamentoConcluido(){
		return tipo == PROCESSAMENTO_CONCLUIDO;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public long getTipo() {
		return tipo;
	}

	public void setTipo(long tipo) {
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
	
}