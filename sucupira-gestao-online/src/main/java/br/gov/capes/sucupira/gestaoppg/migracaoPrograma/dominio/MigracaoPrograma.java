package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Type;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Entity
@Table(schema="PPG_GESTAO",name="MIGRACAO_PROGRAMA")
public class MigracaoPrograma implements PersistDBLog{

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_MIGRACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_MIGRACAO_PROGRAMA",nullable=false)
	private long id;
	
	@ManyToOne  @Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO_ORIGEM", nullable=false)
	private InstituicaoEnsino iesOrigem;
	
	@ManyToOne  @Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PROGRAMA_ORIGEM", nullable=false)
	private Programa programaOrigem;
	
	@ManyToOne  @Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_CURSO_ORIGEM", nullable=true)
	private Curso cursoOrigem;
	
	@ManyToOne  @Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO_DESTINO", nullable=false)
	private InstituicaoEnsino iesDestino;
	
	@ManyToOne @Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PROGRAMA_DESTINO", nullable=false)
	private Programa programaDestino;
	
	@Column(name="DT_REFERENCIA",nullable=false)
	@Temporal(TemporalType.DATE)
	private Date dataReferencia;
	
	@Column(name="DH_MIGRACAO",nullable=false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataMigracao;
	
	@Column(name="TP_MIGRACAO",nullable=false)
	@Type(type="br.gov.capes.arq.util.EnumType",parameters=@Parameter(name="enumClass",value="br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma"))
	private TipoMigracaoPrograma tipo;
	
	@Lob
	@Column(name="TX_DETALHE_MIGRACAO",nullable=false)
	private String detalheMigracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private List<AreaConcentracaoPrograma> areasConcentracao;
	
	@Transient
	private List<LinhaPesquisa> linhasPesquisa;
	
	@Transient
	private List<ProgramaFinanciador> financiadores;
	
	@Transient
	private List<FormularioMetadadoPrograma> formularios;
	
	@Transient
	private List<ProjetoPesquisa> projetosPesquisa;
	
	@Transient
	private List<Disciplina> disciplinas;
	
	@Transient
	private List<Turma> turmas;
	
	@Transient
	private List<Docente> docentes;
	
	@Transient
	private List<Discente> discentes;
	
	@Transient
	private List<Producao> producoes;
	
	@Transient
	private List<ProducaoRelevante> producoesRelevantes;
	
	@Transient
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	@Transient
	private List<ParticipanteProgramaIes> participantes;
	
	@Transient
	private Map<GrauAcademico, Curso> conceitos;
	
	@Transient
	private String codigo;
	
	@Transient
	private DadosMigradosRemovidosDestino dadosMigradosRemovidosDestino;
	
	public MigracaoPrograma() {
	}

	public void iniciaDadosGerais(){
		this.iesOrigem = new InstituicaoEnsino();
		this.programaOrigem = new Programa();
		this.cursoOrigem = new Curso();
		
		this.iesDestino = new InstituicaoEnsino();
		this.programaDestino = new Programa();
		this.dataReferencia = null;
	}
	
	public void iniciaListagem(){
		this.areasConcentracao = new ArrayList<>();
		this.linhasPesquisa = new ArrayList<>();
		this.financiadores = new ArrayList<>();
		this.formularios = new ArrayList<>();
		this.projetosPesquisa = new ArrayList<>();
		this.disciplinas = new ArrayList<>();
		this.turmas = new ArrayList<>();
		this.docentes = new ArrayList<>();
		this.discentes = new ArrayList<>();
		this.participantes = new ArrayList<>();
		this.producoes = new ArrayList<>();
		this.producoesRelevantes = new ArrayList<>();
		this.trabalhosConclusao = new ArrayList<>();
		this.conceitos = new HashMap<>();
	}
	
	public MigracaoPrograma(long id) {
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public InstituicaoEnsino getIesOrigem() {
		return iesOrigem;
	}

	public void setIesOrigem(InstituicaoEnsino iesOrigem) {
		this.iesOrigem = iesOrigem;
	}

	public Programa getProgramaOrigem() {
		return programaOrigem;
	}

	public void setProgramaOrigem(Programa programaOrigem) {
		this.programaOrigem = programaOrigem;
	}

	public Curso getCursoOrigem() {
		return cursoOrigem;
	}

	public void setCursoOrigem(Curso cursoOrigem) {
		this.cursoOrigem = cursoOrigem;
	}

	public InstituicaoEnsino getIesDestino() {
		return iesDestino;
	}

	public void setIesDestino(InstituicaoEnsino iesDestino) {
		this.iesDestino = iesDestino;
	}

	public Programa getProgramaDestino() {
		return programaDestino;
	}

	public void setProgramaDestino(Programa programaDestino) {
		this.programaDestino = programaDestino;
	}

	public Date getDataReferencia() {
		return dataReferencia;
	}

	public void setDataReferencia(Date dataReferencia) {
		this.dataReferencia = dataReferencia;
	}

	public Date getDataMigracao() {
		return dataMigracao;
	}

	public void setDataMigracao(Date dataMigracao) {
		this.dataMigracao = dataMigracao;
	}

	public TipoMigracaoPrograma getTipo() {
		return tipo;
	}

	public void setTipo(TipoMigracaoPrograma tipo) {
		this.tipo = tipo;
	}

	public String getDetalheMigracao() {
		return detalheMigracao;
	}

	public void setDetalheMigracao(String detalheMigracao) {
		this.detalheMigracao = detalheMigracao;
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

	public List<AreaConcentracaoPrograma> getAreasConcentracao() {
		return areasConcentracao;
	}

	public void setAreasConcentracao(List<AreaConcentracaoPrograma> areasConcentracao) {
		this.areasConcentracao = areasConcentracao;
	}

	public List<LinhaPesquisa> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(List<LinhaPesquisa> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public List<ProgramaFinanciador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<ProgramaFinanciador> financiadores) {
		this.financiadores = financiadores;
	}

	public List<FormularioMetadadoPrograma> getFormularios() {
		return formularios;
	}

	public void setFormularios(List<FormularioMetadadoPrograma> formularios) {
		this.formularios = formularios;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public List<Disciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<Disciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public List<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<Discente> discentes) {
		this.discentes = discentes;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<ProducaoRelevante> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(List<ProducaoRelevante> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public List<ParticipanteProgramaIes> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(List<ParticipanteProgramaIes> participantes) {
		this.participantes = participantes;
	}

	public Map<GrauAcademico, Curso> getConceitos() {
		return conceitos;
	}

	public void setConceitos(Map<GrauAcademico, Curso> conceitos) {
		this.conceitos = conceitos;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public DadosMigradosRemovidosDestino getDadosMigradosRemovidosDestino() {
		return dadosMigradosRemovidosDestino;
	}

	public void setDadosMigradosRemovidosDestino(DadosMigradosRemovidosDestino dadosMigradosRemovidosDestino) {
		this.dadosMigradosRemovidosDestino = dadosMigradosRemovidosDestino;
	}
		
}
