package br.gov.capes.sucupira.qualis.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

/**
 * Representa os eventos criados para classificação das produções intelectuais.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="evento_classificacao",schema="ppg_qualis")
public class EventoClassificacao implements PersistDBLog, ICloneable<EventoClassificacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_evento_classificacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_evento_classificacao")
	private long id;
	
	/** Indica qual o evento esse evento de classificação está associado. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento")
	private Evento evento;
	
	/** Indica qual o  tipo de produção do evento de classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao")
	private TipoProducao tipoProducao;
	
	/** Indica o nome do evento de classifição. */
	@Column(name="nm_evento_classificacao")
	private String nome;
	
	/** Ano inicial do evento de classificação. */
	@Column(name="dt_inicio_evento_classificacao")
	@Temporal(TemporalType.DATE)
	private Date dataInicial;
	
	/** Ano final do evento de classificação. */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_evento_classificacao")
	private Date dataFinal;
	
	/** Indica o ano de referência de avaliação do qualis. */
	@Column(name="an_referencia")
	private Integer anoReferencia;
	
	/** Indica a descrição do evento de classificação. */
	@Column(name="ds_evento_classificacao")
	private String descricao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@OneToMany(mappedBy = "evento")
	private List<FaseEventoArea> fasesEventoArea;
	
	@OneToMany(mappedBy = "evento")
	private List<AnoEventoClassificacao> anosEvento;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		evento = new Evento();
		tipoProducao = new TipoProducao();
	}
	
	public List<AreaAvaliacao> getAreas(){
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		if(ValidatorUtil.isNotEmpty(fasesEventoArea))
			for(FaseEventoArea fase : fasesEventoArea)
				areas.add(fase.getArea());
		
		return areas;
	}
	
	public String getDescricaoAreas(){
		String descricaoAreas = new String();
		
		if(ValidatorUtil.isNotEmpty(fasesEventoArea)){
			int qtdFases = 1;
			for(FaseEventoArea fase : fasesEventoArea){
				descricaoAreas += fase.getArea().getNome();
				
				if(qtdFases++ < fasesEventoArea.size())
					descricaoAreas += "<br/>";
			}
		}
		
		return descricaoAreas;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Integer getAnoReferencia() {
		return anoReferencia;
	}

	public void setAnoReferencia(Integer anoReferencia) {
		this.anoReferencia = anoReferencia;
	}

	public String getDescricaoAnos(){
		Integer anoInicio = CalendarUtil.getAno(dataInicial);
		Integer anoFim = CalendarUtil.getAno(dataFinal);
		
		if(anoInicio.equals(anoFim))
			return anoInicio.toString();
		else
			return anoInicio + "-" + anoFim;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
	public boolean isEventoFechado(){
		return CalendarUtil.isAnteriorDataAtual(dataFinal);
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
	
	public List<FaseEventoArea> getFasesEventoArea() {
		return fasesEventoArea;
	}

	public void setFasesEventoArea(List<FaseEventoArea> fasesEventoArea) {
		this.fasesEventoArea = fasesEventoArea;
	}

	public List<AnoEventoClassificacao> getAnosEvento() {
		return anosEvento;
	}

	public void setAnosEvento(List<AnoEventoClassificacao> anosEvento) {
		this.anosEvento = anosEvento;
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
		
		if(obj instanceof EventoClassificacao){
			if(this.getId() != 0)
				return ((EventoClassificacao)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public EventoClassificacao clone(){
		EventoClassificacao evento = CloneUtil.clone(this);
		evento.evento = CloneUtil.clone(this.evento);
		evento.tipoProducao = CloneUtil.clone(this.tipoProducao);
		evento.fasesEventoArea = (List<FaseEventoArea>) CloneUtil.cloneCloneable(this.fasesEventoArea);
		evento.anosEvento = (List<AnoEventoClassificacao>) CloneUtil.cloneCloneable(this.anosEvento);
		return evento;
	}
	
}