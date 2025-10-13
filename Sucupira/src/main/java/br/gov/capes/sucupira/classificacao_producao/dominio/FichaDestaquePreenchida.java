package br.gov.capes.sucupira.classificacao_producao.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="FICHA_DESTAQUE_PREENCHIDA",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class FichaDestaquePreenchida implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqFichaDestaquePreenchida", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_FICHA_DESTAQUE_PREENCHIDA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqFichaDestaquePreenchida")
	@Column(name="ID_FICHA_DESTAQUE_PREENCHIDA", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_DESTAQUE_AREA")
	private FichaAvaliacaoDestaqueArea fichaArea;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INDICACAO_DESTAQUE_EGRESSO")
	private IndicacaoDestaqueEgresso indicacaoEgresso;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INDICACAO_DESTAQUE_PRODUCAO")
	private IndicacaoDestaqueProducao indicacaoProducao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_CONSULTOR_AGENDA_DESTAQUE")
	private ConsultorAgendaDestaque consultor;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TP_SIT_FIC_DEST_PREENCHIDA")
	private TipoSituacaoFichaDestaquePreenchida tipoSituacao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PARECER_FICHA_DESTAQUE_AREA")
	private ParecerFichaDestaqueArea parecer;
	
	@Column(name="TX_JUSTIFICATIVA")
	private String justificativa;
	
	@Column(name="TX_JUSTIFICATIVA_HOMOLOGACAO")
	private String justificativaHomologacao;

	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "fichaPreenchida")
	private List<QuesitoFichaDestaquePreenchida> quesitos;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoDestaqueArea getFichaArea() {
		return fichaArea;
	}

	public void setFichaArea(FichaAvaliacaoDestaqueArea fichaArea) {
		this.fichaArea = fichaArea;
	}

	public ConsultorAgendaDestaque getConsultor() {
		return consultor;
	}

	public void setConsultor(ConsultorAgendaDestaque consultor) {
		this.consultor = consultor;
	}

	public TipoSituacaoFichaDestaquePreenchida getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoFichaDestaquePreenchida tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public ParecerFichaDestaqueArea getParecer() {
		return parecer;
	}

	public void setParecer(ParecerFichaDestaqueArea parecer) {
		this.parecer = parecer;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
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

	public IndicacaoDestaqueEgresso getIndicacaoEgresso() {
		return indicacaoEgresso;
	}

	public void setIndicacaoEgresso(IndicacaoDestaqueEgresso indicacaoEgresso) {
		this.indicacaoEgresso = indicacaoEgresso;
	}

	public IndicacaoDestaqueProducao getIndicacaoProducao() {
		return indicacaoProducao;
	}

	public void setIndicacaoProducao(IndicacaoDestaqueProducao indicacaoProducao) {
		this.indicacaoProducao = indicacaoProducao;
	}

	public List<QuesitoFichaDestaquePreenchida> getQuesitos() {
		return quesitos;
	}

	public void setQuesitos(List<QuesitoFichaDestaquePreenchida> quesitos) {
		this.quesitos = quesitos;
	}

	public String getJustificativaHomologacao() {
		return justificativaHomologacao;
	}

	public void setJustificativaHomologacao(String justificativaHomologacao) {
		this.justificativaHomologacao = justificativaHomologacao;
	}
	
}
