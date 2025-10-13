package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados de uma disciplina
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_disciplina", schema="ppg_coleta")
public class AddDisciplina implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_disciplina", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_disciplina")
	private long id;
	
	/** Representa os principais dados do programa  */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa_ies")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados do curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_curso")
	private AddCurso addCurso;
	
	/** Identificador da Disciplina */
	@Column(name="id_disciplina")
	private long idDisciplina;
	
	/** Indica a Bibliografia */
	@Column(name="tx_bibliografia",columnDefinition="clob not null")
	private String bibliografia;
	
	/** Indica a Ementa */
	@Column(name="tx_ementa",columnDefinition="clob not null")
	private String ementa;
	
	/** Indica o nome da Disciplina */
	@Column(name="nm_disciplina")
	private String nomeDisciplina;
	
	/** Indica a sigla de nome da Disciplina */
	@Column(name="sg_disciplina")
	private String siglaDisciplina;
	
	/** Indica o número da Disciplina */
	@Column(name="nr_disciplina")
	private String numeroDisciplina;
	
	/** Indica a quantidade de Créditos referente a disciplina */
	@Column(name="qt_credito")
	private long qtdCreditos;
	
	/** Data de inclusão da disciplina */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dataInicio;
	
	/** Data de exclusão da disciplina */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Indica obrigatoriedade da disciplina */
	@Column(name="in_obrigatoria")
	private boolean obrigatoria; 
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os principais dados de associação entre financiador e projeto */
	@OneToMany(mappedBy = "addDisciplina", fetch= FetchType.LAZY)
	private List<AddDisciplinaContexto> addDisciplinasContextos;
	
	@Transient
	private long idCurso;
	
	/** Transient que indica o identificador entre a disciplina e o curso Curso */
	@Transient
	private long idDisciplinaCurso;
	
	public AddDisciplina(){
		
	}
	
	public AddDisciplina(long id){
		this.id = id;
	}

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

	public AddCurso getAddCurso() {
		return addCurso;
	}

	public void setAddCurso(AddCurso addCurso) {
		this.addCurso = addCurso;
	}

	public long getIdDisciplina() {
		return idDisciplina;
	}

	public void setIdDisciplina(long idDisciplina) {
		this.idDisciplina = idDisciplina;
	}

	public String getBibliografia() {
		return bibliografia;
	}

	public void setBibliografia(String bibliografia) {
		this.bibliografia = bibliografia;
	}

	public String getEmenta() {
		return ementa;
	}

	public void setEmenta(String ementa) {
		this.ementa = ementa;
	}

	public String getNomeDisciplina() {
		return nomeDisciplina;
	}

	public void setNomeDisciplina(String nomeDisciplina) {
		this.nomeDisciplina = nomeDisciplina;
	}

	public String getSiglaDisciplina() {
		return siglaDisciplina;
	}

	public void setSiglaDisciplina(String siglaDisciplina) {
		this.siglaDisciplina = siglaDisciplina;
	}

	public String getNumeroDisciplina() {
		return numeroDisciplina;
	}

	public void setNumeroDisciplina(String numeroDisciplina) {
		this.numeroDisciplina = numeroDisciplina;
	}

	public long getQtdCreditos() {
		return qtdCreditos;
	}

	public void setQtdCreditos(long qtdCreditos) {
		this.qtdCreditos = qtdCreditos;
	}

	public boolean isObrigatoria() {
		return obrigatoria;
	}

	public void setObrigatoria(boolean obrigatoria) {
		this.obrigatoria = obrigatoria;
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

	public String getDescricao(){
		return nomeDisciplina + " (" + siglaDisciplina + numeroDisciplina + ")";
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public List<AddDisciplinaContexto> getAddDisciplinasContextos() {
		return addDisciplinasContextos;
	}

	public void setAddDisciplinasContextos(
			List<AddDisciplinaContexto> addDisciplinasContextos) {
		this.addDisciplinasContextos = addDisciplinasContextos;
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

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
	}

}
