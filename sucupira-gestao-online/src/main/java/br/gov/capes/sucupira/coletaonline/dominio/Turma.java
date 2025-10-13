package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * Entidade que representa uma turma
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="turma", schema="ppg_online")
public class Turma implements PersistDBLog {

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_turma", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_turma")
	private long id;
	
	/** Indica o ano da turma */
	@Column(name="an_turma")
	private int ano;
	
	/** Regime Letivo da turma */
	@Fetch(FetchMode.JOIN) 
	@ManyToOne
	@JoinColumns({  
	    @JoinColumn(name="id_tipo_regime_letivo", referencedColumnName="id_tipo_regime_letivo"),  
	    @JoinColumn(name="cd_regime_letivo", referencedColumnName="cd_regime_letivo")  
	})  
	private RegimeLetivo regimeLetivo;
	
	/** Programa Minter/Dinter associado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_minter_dinter")
	private ProgramaMinterDinter minterDinter;
	
	/** Disciplina associada a turma */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_disciplina")
	private Disciplina disciplina;
	
	/** Nome da Turma */
	@Column(name="tx_sub_titulo")
	private String nome;
	
	/** Data de cadastro da turma */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_INICIO")
	private Date dataCadastro;
	
	/** Data de exclusão da turma */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_FIM")
	private Date dataExclusao;
	
	/** Programa Instituição Ensino associado a turma */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** Programa associado a turma */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Docentes da turma */
	@OneToMany(mappedBy = "turma", fetch= FetchType.LAZY)
	private List<DocenteTurma> docentesTurma;
	
	/** DisciplinaCurso da turma */
	@OneToMany(mappedBy = "turma", fetch= FetchType.LAZY)
	private List<TurmaDisciplinaCurso> turmaDisciplinaCurso;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Atributo transient que manipula o tipo de regime letivo */
	@Transient
	private TipoRegimeLetivo tipoRegimeLetivo;
	
	/** Atributo transient que é utilizada para manipular os docentes a serem removidas. */
	@Transient
	private Collection<DocenteTurma> docentesTurmaRemovidos;
	
	/** Atributo transient, nova disciplina. */
	@Transient
	private Disciplina disciplinaNova;
	
	/** Transient que representa uma lista de cursos */
	@Transient
	private List<Curso> cursos;
	
	@Transient
	private DocenteTurma docenteResponsavel;
	
	/**
	 * Construtor
	 */
	public Turma(){
		disciplina = new Disciplina();
		docentesTurma = new ArrayList<DocenteTurma>();
		minterDinter = new ProgramaMinterDinter();
		
		disciplinaNova = new Disciplina();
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

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public String getPeriodoAno(){
		return regimeLetivo != null ? (regimeLetivo.getCodigoRegimeLetivo() + "/" + ano) : "-";
	}

	public Disciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(Disciplina disciplina) {
		this.disciplina = disciplina;
	}
	
	public List<DocenteTurma> getDocentesTurma() {
		return docentesTurma;
	}
	
	public List<RelacionamentoPessoa> getDocentesRel() {
		List<RelacionamentoPessoa> lista = new ArrayList<RelacionamentoPessoa>();
		
		if(!ValidatorUtil.isEmpty(docentesTurma))
			for(DocenteTurma dt : docentesTurma)
				lista.add(dt.getRelacionamento());
		
		return lista;
	}
	
	/**
	 * Recupera a carga horária dos docentes na Turma
	 * 
	 * @return
	 */
	public long getCargaHorariaDocentes() {
		
		long cargaHoraria = 0;
		
		if(!ValidatorUtil.isEmpty(docentesTurma)){
			
			for(DocenteTurma dt : docentesTurma)
				cargaHoraria += dt.getCargaHoraria();
			
		}
		
		return cargaHoraria;
		
	}
	
	/**
	 * Retorna o nome de todos os docentes da turma
	 * 
	 * @return
	 */
	public String getDescricaoDocentesTurma(){
		String nomeDocentes = "";
		if(docentesTurma != null && !docentesTurma.isEmpty()){
			int qtdDocentes = 0;
			for(DocenteTurma dt : docentesTurma){
				if(dt.isInResponsavel())
					nomeDocentes += (dt.getRelacionamento().getPessoa().getNmPessoa() + " - " + dt.getDescricaoCategoria() + "<b> (Responsável)</b>");
				else
					nomeDocentes += dt.getRelacionamento().getPessoa().getNmPessoa();
					
				if(qtdDocentes < docentesTurma.size())
					nomeDocentes += "<br/>";
				
			}
		}
		
		return nomeDocentes;
	}

	/**
	 * Retorna o nome de todos os docentes da turma
	 * 
	 * @return
	 */
	public String getDescricaoDocenteTurmaResponsavel(){
		String nomeDocente = "";
		if(docenteResponsavel != null){
			if(docenteResponsavel.isInResponsavel())
				nomeDocente += (docenteResponsavel.getRelacionamento().getPessoa().getNmPessoa() + " - " + docenteResponsavel.getDescricaoCategoria() + "<b> (Responsável)</b>");
		}
		
		return nomeDocente;
	}
	
	public void setDocentesTurma(List<DocenteTurma> docentesTurma) {
		this.docentesTurma = docentesTurma;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public TipoRegimeLetivo getTipoRegimeLetivo() {
		return tipoRegimeLetivo;
	}

	public void setTipoRegimeLetivo(TipoRegimeLetivo tipoRegimeLetivo) {
		this.tipoRegimeLetivo = tipoRegimeLetivo;
	}

	public Collection<DocenteTurma> getDocentesTurmaRemovidos() {
		return docentesTurmaRemovidos;
	}

	public void setDocentesTurmaRemovidos(
			Collection<DocenteTurma> docentesTurmaRemovidos) {
		this.docentesTurmaRemovidos = docentesTurmaRemovidos;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}

	public Disciplina getDisciplinaNova() {
		return disciplinaNova;
	}

	public void setDisciplinaNova(Disciplina disciplinaNova) {
		this.disciplinaNova = disciplinaNova;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	/**
	 * Retorna a descrição sobre a turma
	 * 
	 * @return
	 */
	public String getDescricao(){
		String descricao;
		if(ValidatorUtil.isEmpty(nome))
			descricao = "Turma: <SEM NOME>";
		else{
			descricao = nome.toUpperCase();
		}
		if(!ValidatorUtil.isEmpty(regimeLetivo))
			descricao += "(" + getPeriodoAno() + ")";
		if(!ValidatorUtil.isEmpty(getDisciplina()))
			descricao += " - " + getDisciplina().getDescricao();
		return descricao;
	}
	
	public String getDescricaoCursos(){
		String descricao = "";
		
		if(turmaDisciplinaCurso != null){
			for(TurmaDisciplinaCurso tdc : turmaDisciplinaCurso){
				if(!descricao.equals(""))
					descricao += "<br/>"; 
				
				descricao += tdc.getCurso().getDescricao();
			}
		}
		
		return descricao;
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
		
		if(obj instanceof Turma){
			if(this.getId() != 0)
				return ((Turma)obj).getId() == this.getId();
		}
		return false;
	}

	public int compareTo(Turma t) {
		return this.getDisciplina().getDescricao().compareTo(t.getDisciplina().getDescricao());
	}
	
	public RegimeLetivo getRegimeLetivo() {
		return regimeLetivo;
	}

	public void setRegimeLetivo(RegimeLetivo regimeLetivo) {
		this.regimeLetivo = regimeLetivo;
	}

	public List<TurmaDisciplinaCurso> getTurmaDisciplinaCurso() {
		return turmaDisciplinaCurso;
	}

	public void setTurmaDisciplinaCurso(
			List<TurmaDisciplinaCurso> turmaDisciplinaCurso) {
		this.turmaDisciplinaCurso = turmaDisciplinaCurso;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public DocenteTurma getDocenteResponsavel() {
		return docenteResponsavel;
	}

	public void setDocenteResponsavel(DocenteTurma docenteResponsavel) {
		this.docenteResponsavel = docenteResponsavel;
	}

	public String getDescricaoGrauTurma() {
		if (ValidatorUtil.isNotEmpty(turmaDisciplinaCurso)) {
			String retorno = "";
			for (TurmaDisciplinaCurso tdc : turmaDisciplinaCurso) {
				if (ValidatorUtil.isNotEmpty(tdc.getDisciplinaCurso()) 
						&& ValidatorUtil.isNotEmpty(tdc.getDisciplinaCurso().getCurso())
						&& ValidatorUtil.isNotEmpty(tdc.getDisciplinaCurso().getCurso().getGrauAcademico())) {
					
					if (retorno.isEmpty())
						retorno = tdc.getDisciplinaCurso().getCurso().getGrauAcademico().getDenominacao();
					else
						retorno += "/"+tdc.getDisciplinaCurso().getCurso().getGrauAcademico().getDenominacao();
				}
			}
			return retorno;
		}
		return "";
	}
	
}
