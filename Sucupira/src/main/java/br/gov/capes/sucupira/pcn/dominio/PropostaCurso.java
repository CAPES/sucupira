package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * Representa uma proposta de curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_curso", schema="ppg_pcn")
public class PropostaCurso implements PersistDBLog, ICloneable<PropostaCurso>{
	
	public static final long SITUACAO_EM_FUNCIONAMENTO = 2;
	public static final long SITUACAO_PROJETO = 1;	
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_curso")
	private long id;
	
	/** Representa a proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Representa o tipo de regime letivo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_regime_letivo")
	private TipoRegimeLetivo tipoRegime;
	
	/** Indica outro tipo de regime letivo */
	@Column(name="cd_outro_tipo_regime")
	private long outroTipoRegime;
	
	/** Indica o nome do curso */
	@Column(name="nm_prop_curso")
	private String nomeCurso;
	
	/** Indica a situação atual do curso */
	@Column(name="st_situacao_atual")
	private Long situacao;
	
	/** Indica a data de início de funcionamento do curso */
	@Column(name="dt_inicio_funcionamento")
	private Date inicioFuncionamento;
	
	/** Indica o tipo do histórico referente ao curso */
	@Column(name="tp_acao")
	private int tipoHistorico;
	
	/** Indica o objetivo */
	@Lob
	@Column(name="ds_objetivo",columnDefinition = "clob")
	private String objetivo;
	
	/** Indica a quantidade de créditos referente a um curso */
	@Column(name="qt_credito_disciplina")
	private long creditoDisciplina;
	
	/** Indica a quantidade de crétidos referente a conclusão de curso */
	@Column(name="qt_credito_conclusao")
	private long creditoConclusao;
	
	/** Indica a quantidade de créditos referente a outros tipos de atividade */
	@Column(name="qt_credito_outra_atividade")
	private long creditoOutraAtividade;
	
	/** Indica a quantidae de vagas de seleção */
	@Column(name="qt_vaga_selecao")
	private long vagasSelecao;
	
	/** Indica as ofertas referentes a cursos */
	@Lob
	@Column(name="ds_oferta_curso",columnDefinition = "clob")
	private String ofertaCurso;
	
	/** Indica a quantidade de equivalência referente a cursos */
	@Column(name="qt_equivalencia")
	private long qtdEquivalencia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa o grau acadêmico da proposta de curso */
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="id_grau_academico")
	private GrauAcademico grauAcademico;
	
	/** Representa o tipo de histórico de curso */
	@Transient
	private TipoHistoricoCurso tipo;
	
	/** Representa as associações entre cursos */
	@Transient
	private List<AssociacaoCurso> associacoesCurso;
	
	/** Representa as associações de cursos removidas*/
	@Transient
	private List<AssociacaoCurso> associacoesCursoRemovidas;
	
	/** Representa as propostas de área de concentração associadas a cursos */
	@OneToMany(mappedBy = "propostaCurso")
	private List<PropostaAreaConcCurso> areasCurso;
	
	/** Representa as propostas de área de concentração associadas a cursos removidas */
	@Transient
	private List<PropostaAreaConcCurso> areasCursoRemovidas;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		propostaPrograma = new PropostaPrograma();
		tipoRegime = new TipoRegimeLetivo();
		tipo = new TipoHistoricoCurso(tipoHistorico);
		associacoesCurso = new ArrayList<AssociacaoCurso>();
		associacoesCursoRemovidas = new ArrayList<AssociacaoCurso>();
		areasCurso = new ArrayList<PropostaAreaConcCurso>();
		areasCursoRemovidas = new ArrayList<PropostaAreaConcCurso>();
		grauAcademico = new GrauAcademico();
	}

	public PropostaCurso clone() {
		PropostaCurso propostaCurso = CloneUtil.clone(this);
		
		propostaCurso.propostaPrograma = CloneUtil.cloneCloneable(this.propostaPrograma);
		propostaCurso.tipoRegime = CloneUtil.clone(this.tipoRegime);
		propostaCurso.grauAcademico = CloneUtil.clone(this.grauAcademico);
		
		return propostaCurso;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public TipoRegimeLetivo getTipoRegime() {
		return tipoRegime;
	}

	public void setTipoRegime(TipoRegimeLetivo tipoRegime) {
		this.tipoRegime = tipoRegime;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}
	
	public String getDescricao(){
		return nomeCurso != null ? nomeCurso : "" + "(" + getGrauAcademico().getDenominacao() + ")";
	}
	
	public String getDescricaoCurso(){
		return nomeCurso + " (" + getGrauAcademico().getDenominacao() + ")";
	}

	public Long getSituacao() {
		return situacao;
	}

	public void setSituacao(Long situacao) {
		this.situacao = situacao;
	}

	public Date getInicioFuncionamento() {
		return inicioFuncionamento;
	}

	public void setInicioFuncionamento(Date inicioFuncionamento) {
		this.inicioFuncionamento = inicioFuncionamento;
	}

	public int getTipoHistorico() {
		return tipoHistorico;
	}

	public void setTipoHistorico(int tipoHistorico) {
		this.tipoHistorico = tipoHistorico;
		tipo = new TipoHistoricoCurso(tipoHistorico);
	}
	
	public String getDescricaoTipoHistorico(){
		tipo = new TipoHistoricoCurso(tipoHistorico);
		return tipo.getDescricao();
	}

	public String getObjetivo() {
		return objetivo;
	}

	public void setObjetivo(String objetivo) {
		this.objetivo = objetivo;
	}

	public long getCreditoDisciplina() {
		return creditoDisciplina;
	}

	public void setCreditoDisciplina(long creditoDisciplina) {
		this.creditoDisciplina = creditoDisciplina;
	}

	public long getCreditoConclusao() {
		return creditoConclusao;
	}

	public void setCreditoConclusao(long creditoConclusao) {
		this.creditoConclusao = creditoConclusao;
	}

	public long getCreditoOutraAtividade() {
		return creditoOutraAtividade;
	}

	public void setCreditoOutraAtividade(long creditoOutraAtividade) {
		this.creditoOutraAtividade = creditoOutraAtividade;
	}

	public long getVagasSelecao() {
		return vagasSelecao;
	}

	public void setVagasSelecao(long vagasSelecao) {
		this.vagasSelecao = vagasSelecao;
	}

	public String getOfertaCurso() {
		return ofertaCurso;
	}

	public void setOfertaCurso(String ofertaCurso) {
		this.ofertaCurso = ofertaCurso;
	}

	public long getQtdEquivalencia() {
		return qtdEquivalencia;
	}

	public void setQtdEquivalencia(long qtdEquivalencia) {
		this.qtdEquivalencia = qtdEquivalencia;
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

	public TipoHistoricoCurso getTipo() {
		return tipo;
	}

	public void setTipo(TipoHistoricoCurso tipo) {
		this.tipo = tipo;
	}

	public List<AssociacaoCurso> getAssociacoesCurso() {
		return associacoesCurso;
	}

	public void setAssociacoesCurso(List<AssociacaoCurso> associacoesCurso) {
		this.associacoesCurso = associacoesCurso;
	}

	public List<PropostaAreaConcCurso> getAreasCurso() {
		return areasCurso;
	}

	public void setAreasCurso(List<PropostaAreaConcCurso> areasCurso) {
		this.areasCurso = areasCurso;
	}
	
	public List<PropostaAreaConcentracao> getAreas() {
		List<PropostaAreaConcentracao> areas = new ArrayList<PropostaAreaConcentracao>();
		for(PropostaAreaConcCurso areaCurso : areasCurso)
			areas.add(areaCurso.getPropostaArea());
		return areas;
	}
	
	public List<PropostaAreaConcCurso> getAreasCursoRemovidas() {
		return areasCursoRemovidas;
	}

	public void setAreasCursoRemovidas(List<PropostaAreaConcCurso> areasCursoRemovidas) {
		this.areasCursoRemovidas = areasCursoRemovidas;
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
		
		if(obj instanceof PropostaCurso){
			if(this.getId() != 0)
				return ((PropostaCurso)obj).getId() == this.getId();
		}
		return false;
	}
	public boolean isEmFuncionamento(){
		if(situacao == null)
			return false;
		return situacao == SITUACAO_EM_FUNCIONAMENTO;
	}
	
	public String getDenominacaoSituacao(){
		if(situacao == null)
			return "";
		if(situacao == SITUACAO_EM_FUNCIONAMENTO)
			return "Em Funcionamento";
		else{
			return "Projeto";
		}
	}

	public long getOutroTipoRegime() {
		return outroTipoRegime;
	}

	public void setOutroTipoRegime(long outroTipoRegime) {
		this.outroTipoRegime = outroTipoRegime;
	}

	public List<AssociacaoCurso> getAssociacoesCursoRemovidas() {
		return associacoesCursoRemovidas;
	}

	public void setAssociacoesCursoRemovidas(
			List<AssociacaoCurso> associacoesCursoRemovidas) {
		this.associacoesCursoRemovidas = associacoesCursoRemovidas;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}
	
}