package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Where;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Entidade que representa uma disciplina
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="disciplina", schema="ppg_online")
public class Disciplina implements PersistDBLog {

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_disciplina", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_disciplina")
	private long id;
	
	/** ProgramaIes Vinculado a disciplina */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicao;
	
	/** Programa associado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Número da disciplina */
	@Column(name="nr_disciplina")
	private String numero;
	
	/** Bibliografia da disciplina */
	@Lob
	@Column(name="tx_bibliografia")
	private String bibliografia;
	
	/** Ementa da Disciplina */
	@Lob
	@Column(name="tx_ementa")
	private String ementa;

	/** Nome da disciplina */
	@Column(name="nm_disciplina")
	private String nome;

	/**Quantidade de Créditos da Disciplina */
	@Column(name="qt_credito")
	private int creditos;
	
	/** Sigla da disciplina */
	@Column(name="sg_disciplina")
	private String sigla;

	/** Data de inclusão da disciplina */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dataInclusao;
	
	/** Data de exclusão da disciplina */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataExclusao;
	
	/** Indica obrigatoriedade da disciplina */
	@Column(name="in_obrigatoria")
	private boolean obrigatoria; 
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa uma lista de Disciplina associada ao curso */
	@OneToMany(mappedBy = "disciplina", fetch= FetchType.LAZY)
	@Where(clause="DH_FIM is null")
	private List<DisciplinaCurso> disciplinasCurso;
	
	/** Representa uma lista de turmas */
	@OneToMany(mappedBy = "disciplina", fetch= FetchType.LAZY)
	private List<Turma> turmas;

	/** Indica uma lista de Disciplinas vinculadas a área de concentração */
	@OneToMany(mappedBy = "disciplina", fetch= FetchType.LAZY)
	private List<DisciplinaAreaConcentracao> disciplinaAreaConcentracao;
	
	/** Indica se a disciplina será ofertada na ies promotora ou receptora */
	//@Column(name="in_local_promotora")
	@Transient
	private boolean localPromotora;	
	
	/** Representa uma coleção de Disciplinas removidas */
	@Transient
	private Collection<DisciplinaCurso> disciplinasCursoRemovidas;
	
	/** Representa uma coleção Disciplinas removidas ligadas a área de concentração */
	@Transient
	private Collection<DisciplinaAreaConcentracao> disciplinaAreaConcentracaoRemovidas;
	
	/** Transient que representa um mapa de Disciplinas vinculadas ao Curso */
	@Transient
	private Map<Long, DisciplinaCurso> mapaDisciplinasCurso = new HashMap<Long, DisciplinaCurso>();
	
	/** Verifica se possui referência */
	@Transient
	private boolean isPossuiReferencia;
	
	/** Indica se a dsiciplina está selecionada */
	@Transient
	private boolean selecionado;
	
	public Disciplina(long id){
		this.id = id;
	}
	
	public Disciplina(){
		disciplinasCursoRemovidas = new ArrayList<DisciplinaCurso>();
		disciplinaAreaConcentracao = new ArrayList<DisciplinaAreaConcentracao>();
		disciplinaAreaConcentracaoRemovidas = new ArrayList<DisciplinaAreaConcentracao>();
		disciplinasCurso = new ArrayList<DisciplinaCurso>();
		
	}

	public void init() {
		programa = new Programa();
		programaInstituicao = new ProgramaInstituicaoEnsino();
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

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}
	
	/**
	 * Recupera o código da Disciplina
	 * 
	 * @return
	 */
	public String getCodigo(){
		if(sigla != null && !sigla.isEmpty() &&
			numero != null && !numero.isEmpty())
			return sigla + numero;
		else
			return "";
	}
	
	/**
	 * Recupera a descrição da Disciplina
	 * 
	 * @return
	 */
	public String getDescricao(){
		return nome + (!getCodigo().isEmpty() ? " (" + getCodigo() + ")" : "");
	}

	public int getCreditos() {
		return creditos;
	}

	public void setCreditos(int creditos) {
		this.creditos = creditos;
	}

	public String getEmenta() {
		return ementa;
	}

	public void setEmenta(String ementa) {
		this.ementa = ementa;
	}

	public String getBibliografia() {
		return bibliografia;
	}

	public void setBibliografia(String bibliografia) {
		this.bibliografia = bibliografia;
	}

	public List<DisciplinaCurso> getDisciplinasCurso() {
		return disciplinasCurso;
	}

	public void setDisciplinasCurso(List<DisciplinaCurso> disciplinasCurso) {
		this.disciplinasCurso = disciplinasCurso;
	}
	
	public Collection<Curso> getCursos(){
		Set<Curso> cursos = new HashSet<Curso>();
		if(ValidatorUtil.isNotEmpty(disciplinasCurso)){
			for(DisciplinaCurso d : disciplinasCurso){
				cursos.add(d.getCurso());
			}
		}
		return cursos;
	}
	
	/**
	 * Retorna a descrição de todos os cursos da disciplina.
	 * 
	 * @return
	 */
	public String getDescricaoCursos(){
		String descricao = "";
		int i = 0;
		if(disciplinasCurso != null){
			for(DisciplinaCurso discCurso : disciplinasCurso){
				i++;
				discCurso.getCurso().setCreditos(creditos);
				descricao += discCurso.getCurso().getNome();
				descricao += " (" + discCurso.getCurso().getEquivalenciaCreditoCargaHoraria() * creditos;
				if(discCurso.getCurso().getEquivalenciaCreditoCargaHoraria() * creditos <= 1)
					descricao += " h)";
				else
					descricao += " hs)";
				if(i < disciplinasCurso.size())
					descricao += "<br/>";
			}
		}
		return descricao;
	}
	
	/**
	 * Recupera o nível dos cursos
	 * 
	 * @return
	 */
	public String getNivelCursos() {
		String nivel = "";
		int i = 0;
		if(disciplinasCurso != null) {
			for(DisciplinaCurso discCurso : disciplinasCurso) {
				i++;
				nivel += discCurso.getCurso().getGrauAcademico().getDenominacao();
				if(i < disciplinasCurso.size())
					nivel += "<br/>";
			}
		}
		return nivel;
	}
	
	/**
	 * Recupera o grau acadêmico dos cursos
	 * 
	 * @return
	 */
	public String getGrauAcademicoCursos() {
		String nivel = "";
		int i = 0;
		if(disciplinasCurso != null) {
			for(DisciplinaCurso discCurso : disciplinasCurso) {
				i++;
				nivel += discCurso.getCurso().getGrauAcademico().getDenominacao();
				if(i < disciplinasCurso.size())
					nivel += "<br/>";
			}
		}
		return nivel;
	}

	public Collection<DisciplinaCurso> getDisciplinasCursoRemovidas() {
		return disciplinasCursoRemovidas;
	}

	public void setDisciplinasCursoRemovidas(
			Collection<DisciplinaCurso> disciplinasCursoRemovidas) {
		this.disciplinasCursoRemovidas = disciplinasCursoRemovidas;
	}

	public List<DisciplinaAreaConcentracao> getDisciplinaAreaConcentracao() {
		return disciplinaAreaConcentracao;
	}

	public void setDisciplinaAreaConcentracao(
			List<DisciplinaAreaConcentracao> disciplinaAreaConcentracao) {
		this.disciplinaAreaConcentracao = disciplinaAreaConcentracao;
	}
	
	/**
	 * Retorna a descrição de todas as áreas de concentração da disciplina.
	 * 
	 * @return
	 */
	public String getDescricaoAreasConcentracao(){
		String descricao = "";
		int i = 0;
		if(disciplinaAreaConcentracao != null){
			for(DisciplinaAreaConcentracao a : disciplinaAreaConcentracao){
				i++;
				descricao += a.getAreaConcentracaoPrograma().getNome();
				if(i < disciplinaAreaConcentracao.size())
					descricao += "<br/>";
			}
		}
		return descricao;
	}

	public Collection<DisciplinaAreaConcentracao> getDisciplinaAreaConcentracaoRemovidas() {
		return disciplinaAreaConcentracaoRemovidas;
	}

	public void setDisciplinaAreaConcentracaoRemovidas(
			Collection<DisciplinaAreaConcentracao> disciplinaAreaConcentracaoRemovidas) {
		this.disciplinaAreaConcentracaoRemovidas = disciplinaAreaConcentracaoRemovidas;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicao() {
		return programaInstituicao;
	}

	public void setProgramaInstituicao(ProgramaInstituicaoEnsino programaInstituicao) {
		this.programaInstituicao = programaInstituicao;
	}
	
	public String getInstituicaoEnsino(){
		return programaInstituicao.getInstituicaoEnsino().getNomeSigla();
	}
	
	public Programa getPrograma(){
		return programa;
	}

	public Date getDataInclusao() {
		return dataInclusao;
	}

	public void setDataInclusao(Date dataInclusao) {
		this.dataInclusao = dataInclusao;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}
	
	public boolean isObrigatoria() {
		return obrigatoria;
	}

	public void setObrigatoria(boolean obrigatoria) {
		this.obrigatoria = obrigatoria;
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

	public void setPrograma(Programa programa) {
		this.programa = programa;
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
		
		if(obj instanceof Disciplina){
			if(this.getId() != 0)
				return ((Disciplina)obj).getId() == this.getId();
		}
		return false;
	}

	public Map<Long, DisciplinaCurso> getMapaDisciplinasCurso() {
		return mapaDisciplinasCurso;
	}

	public void setMapaDisciplinasCurso(
			Map<Long, DisciplinaCurso> mapaDisciplinasCurso) {
		this.mapaDisciplinasCurso = mapaDisciplinasCurso;
	}

	public boolean isPossuiReferencia() {
		return isPossuiReferencia;
	}

	public void setPossuiReferencia(boolean isPossuiReferencia) {
		this.isPossuiReferencia = isPossuiReferencia;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}
	

	public boolean isSelecionado() {
		return selecionado;
	}
	
	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public boolean isLocalPromotora() {
		return localPromotora;
	}

	public void setLocalPromotora(boolean localPromotora) {
		this.localPromotora = localPromotora;
	}
}