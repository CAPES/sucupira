package br.gov.capes.sucupira.coletaonline.dominio;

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
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

@Entity
@Table(name="discente_ies", schema="ppg_online")
public class DiscenteIes implements PersistDBLog {

	
	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DISCENTE_IES", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DISCENTE_IES")
	private long id;
	
	/** Representa o discente */
	@ManyToOne
	@JoinColumn(name="id_discente")
	private Discente discente;
	
	/** Representa o relacionamento pessoa */
	@ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica o programa de pós-graduação vinculado a instituição de ensino */
	@Fetch(FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	@Fetch(FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Identificador utilizado para representar o Discente */
	@Column(name="id_discente_legado")
	private Long idDiscenteLegado;
	
	@Temporal(TemporalType.DATE)
	@Column(name="dh_inicio")
	private Date dhInicio;
	
	@Temporal(TemporalType.DATE)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public DiscenteIes(){
		
	}
	
	
	public DiscenteIes(long id, Discente discente, RelacionamentoPessoa relacionamento,
			ProgramaInstituicaoEnsino programaInstituicaoEnsino, InstituicaoEnsino instituicaoEnsino,
			Long idDiscenteLegado, Date dhInicio, Date dhFim) {
		super();
		this.id = id;
		this.discente = discente;
		this.relacionamento = relacionamento;
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
		this.instituicaoEnsino = instituicaoEnsino;
		this.idDiscenteLegado = idDiscenteLegado;
		this.dhInicio = dhInicio;
		this.dhFim = dhFim;
	}



	public void inicializarDados(){
		discente = new Discente();
		relacionamento = new RelacionamentoPessoa();
		programaInstituicaoEnsino = new ProgramaInstituicaoEnsino();
		instituicaoEnsino = new InstituicaoEnsino();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Long getIdDiscenteLegado() {
		return idDiscenteLegado;
	}

	public void setIdDiscenteLegado(Long idDiscenteLegado) {
		this.idDiscenteLegado = idDiscenteLegado;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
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
