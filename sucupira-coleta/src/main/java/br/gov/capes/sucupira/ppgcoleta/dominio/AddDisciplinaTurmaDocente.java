package br.gov.capes.sucupira.ppgcoleta.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma foto dos principais dados que associa a disciplina, turma e docente
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_disciplina_turma_docente", schema="ppg_coleta")
public class AddDisciplinaTurmaDocente implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_DISCIPLINA_TURMA_DOCENT", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_disciplina_turma_docent")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa_ies")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_DOCENTE")
	private AddDocente addDocente;
	
	/** Representa os principais dados de Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_DISCENTE")
	private AddDiscente addDiscente;
	
	/** Representa os principais dados de Participante externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_PARTICIPANTE_EXTERNO")
	private AddParticipanteExterno addParticipanteExterno;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_POS_DOC")
	private AddPosDoc addPosDoc;

    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_EGRESSO")
    private AddEgresso addEgresso;
	
	/** Representa os principais dados de uma Disciplina */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_disciplina")
	private AddDisciplina addDisciplina;
	
	/** Indica a quantidade de carga horária */
	@Column(name="qt_carga_horaria")
	private long qtdCargaHoraria;
	
	/** Identificador da Turma */
	@Column(name="id_turma")
	private Long idTurma;
	
	/** Identificador do Docente Turma */
	@Column(name="id_docente_turma")
	private Long idDocenteTurma;
	
	/** Indica o nome da Turma */
	@Column(name="tx_sub_titulo")
	private String nomeTurma;
	
	/** Identificador do tipo de regime letivo */
	@Column(name="id_tipo_regime_letivo")
	private long idTipoRegimeLetivo;
	
	/** Indica o código de regime letivo */
	@Column(name="cd_regime_letivo")
	private Integer codigoRegimeLetivo;
	
	/** Indica o ano base */
	@Column(name="ANO_TURMA")
	private long anoBaseCalendario;
	
	/** Indica se é responsável pela turma */
	@Column(name="in_responsavel_turma")
	private boolean responsavelTurma;
	
	/** Representa os principais dados de uma proposta Minter/Dinter */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_minter_dinter")
	private AddMinterDinter addMinterDinter;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica o Docente */
	@Transient
	private long idDocente;
	
	/** Transient que indica o Disccente */
	@Transient
	private long idDiscente;
	
	/** Transient que indica o Participante Externo */
	@Transient
	private long idParticipante;
	
	/** Transient que indica a Disciplina */
	@Transient
	private long idDisciplinaCurso;
	
	/** Transient que indica a proposta Minter/Dinter */
	@Transient
	private long idMinterDinter;

	@Transient
	private long idPosDoc;

    @Transient
    private long idEgresso;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProgramaIes getAddProgramaIes() {
		return addProgramaIes;
	}

	public void setAddProgramaIes(AddProgramaIes addProgramaIes) {
		this.addProgramaIes = addProgramaIes;
	}

	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
	}
	
	public Long getIdTurma() {
		return idTurma;
	}

	public void setIdTurma(Long idTurma) {
		this.idTurma = idTurma;
	}

	public Long getIdDocenteTurma() {
		return idDocenteTurma;
	}

	public void setIdDocenteTurma(Long idDocenteTurma) {
		this.idDocenteTurma = idDocenteTurma;
	}

	public long getIdTipoRegimeLetivo() {
		return idTipoRegimeLetivo;
	}

	public void setIdTipoRegimeLetivo(long idTipoRegimeLetivo) {
		this.idTipoRegimeLetivo = idTipoRegimeLetivo;
	}

	public Integer getCodigoRegimeLetivo() {
		return codigoRegimeLetivo;
	}

	public void setCodigoRegimeLetivo(Integer codigoRegimeLetivo) {
		this.codigoRegimeLetivo = codigoRegimeLetivo;
	}

	public long getAnoBaseCalendario() {
		return anoBaseCalendario;
	}

	public void setAnoBaseCalendario(long anoPeriodo) {
		this.anoBaseCalendario = anoPeriodo;
	}

	public String getNomeTurma() {
		return nomeTurma;
	}

	public void setNomeTurma(String nomeTurma) {
		this.nomeTurma = nomeTurma;
	}

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
	}

	public AddDisciplina getAddDisciplina() {
		return addDisciplina;
	}

	public void setAddDisciplina(AddDisciplina addDisciplina) {
		this.addDisciplina = addDisciplina;
	}

	public long getQtdCargaHoraria() {
		return qtdCargaHoraria;
	}

	public void setQtdCargaHoraria(long qtdCargaHoraria) {
		this.qtdCargaHoraria = qtdCargaHoraria;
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

	public String getPeriodoAno(){
		return codigoRegimeLetivo+"/"+anoBaseCalendario;
	}

	public boolean isResponsavelTurma() {
		return responsavelTurma;
	}

	public void setResponsavelTurma(boolean responsavelTurma) {
		this.responsavelTurma = responsavelTurma;
	}

	public AddMinterDinter getAddMinterDinter() {
		return addMinterDinter;
	}

	public void setAddMinterDinter(AddMinterDinter addMinterDinter) {
		this.addMinterDinter = addMinterDinter;
	}

	public long getIdMinterDinter() {
		return idMinterDinter;
	}

	public void setIdMinterDinter(long idMinterDinter) {
		this.idMinterDinter = idMinterDinter;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public long getIdParticipante() {
		return idParticipante;
	}

	public void setIdParticipante(long idParticipante) {
		this.idParticipante = idParticipante;
	}

	public long getIdPosDoc() {
		return idPosDoc;
	}

	public void setIdPosDoc(long idPosDoc) {
		this.idPosDoc = idPosDoc;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public AddParticipanteExterno getAddParticipanteExterno() {
		return addParticipanteExterno;
	}

	public void setAddParticipanteExterno(
			AddParticipanteExterno addParticipanteExterno) {
		this.addParticipanteExterno = addParticipanteExterno;
	}

	public AddPosDoc getAddPosDoc() {
		return addPosDoc;
	}

	public void setAddPosDoc(AddPosDoc addPosDoc) {
		this.addPosDoc = addPosDoc;
	}

	/**
	 * Retorna o nome do membro do projeto
	 * 
	 * @return
	 */
	public String getNome(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getNome();
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return addDiscente.getNome();
		else if(!ValidatorUtil.isEmpty(addParticipanteExterno))
			return addParticipanteExterno.getNome();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getNomePessoaPosDoc();
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return addEgresso.getNome();
		else
			return "";
	}

	/**
	 * Retorna a categoria do membro do projeto
	 * 
	 * @return
	 */
	public String getCategoria(){
		if(!ValidatorUtil.isEmpty(addDocente)) {
			if(ValidatorUtil.isEmpty(addDocente.getCategorias()))
				return "Docente";
			
			String categorias = "Docente - (";
			
			for(int i=0; i < addDocente.getCategorias().size(); i++) {
				if(i > 0 )
					categorias += ", ";
				
				categorias +=  addDocente.getCategorias().get(i).getDenominacao();
			}
			categorias += ")";
			
			return categorias;
		}
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return "Discente - " +addDiscente.getNmGrauAcademico();
		else if(!ValidatorUtil.isEmpty(addParticipanteExterno))
			return "Participante Externo";
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return "Pós-Doc";
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return "Egresso - " +addEgresso.getNmGrauAcademico();
		else
			return "";
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public long getIdDisciplinaCurso() {
		return idDisciplinaCurso;
	}

	public void setIdDisciplinaCurso(long idDisciplinaCurso) {
		this.idDisciplinaCurso = idDisciplinaCurso;
	}

    public AddEgresso getAddEgresso() {    return addEgresso;  }

    public void setAddEgresso(AddEgresso addEgresso) {     this.addEgresso = addEgresso;  }

    public long getIdEgresso() {   return idEgresso;  }

    public void setIdEgresso(long idEgresso) {     this.idEgresso = idEgresso;  }

}
