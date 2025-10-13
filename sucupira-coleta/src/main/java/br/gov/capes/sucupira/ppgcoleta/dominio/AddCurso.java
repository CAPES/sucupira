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

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados do curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_curso", schema="ppg_coleta")
public class AddCurso implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_curso")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador de curso */
	@Column(name="id_curso")
	private long idCurso;
	
	/** Indica os créditos de uma Disciplina */
	@Column(name = "nr_credito_disciplina")
	private long creditoDisciplina;
	
	/** Indica a quantidade de créditos em um trabalho de conclusão */
	@Column(name = "nr_credito_trabalho_concl")
	private long creditoTrabalhoConclusao;
	
	/** Indica o número de créditos em outras áreas */
	@Column(name = "nr_credito_outros")
	private long creditoOutros;
	
	/** Indica o número de créditos de carga horária */
	@Column(name = "nr_credito_carga_horaria")
	private long creditoCargaHoraria;
	
	/** Indica o código de um curso */
	@Column(name = "cd_curso")
	private String codigo;
	
	/** Indica o nome de um curso */
	@Column(name = "nm_curso")
	private String nome;
	
	/** Indica o nome da modalidade */
	@Column(name="nm_modalidade")
	private String nomeModalidade;
	
	/** Identificador da modalidade */
	@Column(name="id_modalidade")
	private long idModalidade;
	
	/** Indica a data prevista de funcionamento do curso */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_funcionamento_prevista")
	private Date dataPrevistaFuncionamento;
	
	/** Indica a situação de curso */
	@Column(name = "ds_situacao_curso")
	private String situacaoCurso;
	
	/** Indica a data da situação atual do curso */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_situacao_curso")
	private Date dataSituacaoCurso;
	
	/** Indica a data de desativação de curso */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_desativacao_curso")
	private Date dataDesativacao;
	
	/** Indica a data de recomendação de curso */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_RECOMENDACAO_CURSO")
	private Date dataRecomendacao;
	
	/** Identificador do grau acadêmico do curso */
	@Column(name="ID_GRAU_ACADEMICO")
	private long idGrauAcademico;
	
	/** Indica o grau acadêmico do curso */
	@Column(name="NM_GRAU_ACADEMICO")
	private String nmGrauAcademico;
	
	/** Indica o tipo de curso */
	@Column(name = "tp_curso",columnDefinition="char")
	private String tipoCurso;
	
	/** Conceito do curso */
	@Column(name = "cs_conceito")
	private String csConceito;
	
	/** Indica a origem do conceito do curso */
	@Column(name = "ds_origem_conceito")
	private String origemConceito;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@OneToMany(mappedBy = "addPrograma", fetch= FetchType.LAZY)
	private List<AddContexto> addContextos;
	
	/**
	 * Construtor
	 */
	public AddCurso(){
		
	}
	
	public AddCurso(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getCreditoDisciplina() {
		return creditoDisciplina;
	}

	public void setCreditoDisciplina(long creditoDisciplina) {
		this.creditoDisciplina = creditoDisciplina;
	}

	public long getCreditoTrabalhoConclusao() {
		return creditoTrabalhoConclusao;
	}

	public void setCreditoTrabalhoConclusao(long creditoTrabalhoConclusao) {
		this.creditoTrabalhoConclusao = creditoTrabalhoConclusao;
	}

	public long getCreditoOutros() {
		return creditoOutros;
	}

	public void setCreditoOutros(long creditoOutros) {
		this.creditoOutros = creditoOutros;
	}

	public long getCreditoCargaHoraria() {
		return creditoCargaHoraria;
	}

	public void setCreditoCargaHoraria(long creditoCargaHoraria) {
		this.creditoCargaHoraria = creditoCargaHoraria;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Date getDataPrevistaFuncionamento() {
		return dataPrevistaFuncionamento;
	}

	public void setDataPrevistaFuncionamento(Date dataPrevistaFuncionamento) {
		this.dataPrevistaFuncionamento = dataPrevistaFuncionamento;
	}

	public String getSituacaoCurso() {
		return situacaoCurso;
	}

	public void setSituacaoCurso(String situacaoCurso) {
		this.situacaoCurso = situacaoCurso;
	}

	public Date getDataSituacaoCurso() {
		return dataSituacaoCurso;
	}

	public void setDataSituacaoCurso(Date dataSituacaoCurso) {
		this.dataSituacaoCurso = dataSituacaoCurso;
	}

	public Date getDataDesativacao() {
		return dataDesativacao;
	}

	public void setDataDesativacao(Date dataDesativacao) {
		this.dataDesativacao = dataDesativacao;
	}

	public String getTipoCurso() {
		return tipoCurso;
	}

	public void setTipoCurso(String tipoCurso) {
		this.tipoCurso = tipoCurso;
	}

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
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
		return nome + " - " + nmGrauAcademico;
	}

	public String getNomeModalidade() {
		return nomeModalidade;
	}

	public void setNomeModalidade(String nomeModalidade) {
		this.nomeModalidade = nomeModalidade;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public Date getDataRecomendacao() {
		return dataRecomendacao;
	}

	public void setDataRecomendacao(Date dataRecomendacao) {
		this.dataRecomendacao = dataRecomendacao;
	}

	public String getCsConceito() {
		return csConceito;
	}

	public void setCsConceito(String csConceito) {
		this.csConceito = csConceito;
	}

	public String getOrigemConceito() {
		return origemConceito;
	}

	public void setOrigemConceito(String origemConceito) {
		this.origemConceito = origemConceito;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof AddCurso){
			if(this.getId() != 0)
				return ((AddCurso)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

	public String getNmGrauAcademico() {
		return nmGrauAcademico;
	}

	public void setNmGrauAcademico(String nmGrauAcademico) {
		this.nmGrauAcademico = nmGrauAcademico;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public List<AddContexto> getAddContextos() {
		return addContextos;
	}

	public void setAddContextos(List<AddContexto> addContextos) {
		this.addContextos = addContextos;
	}

}
