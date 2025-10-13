package br.gov.capes.sucupira.indicadores.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

@Entity
@Table(name="evento_glosa",schema="ppg_painel_indicadores")
public class EventoGlosa implements PersistDBLog {
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_evento_glosa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_evento_glosa")
	private long id;
	
	/** Indica o nome do evento. */
	@Column(name="nm_evento_glosa")
	private String nome;
	
	/** Indica descrição do evento. */
	@Column(name="ds_evento_glosa")
	private String descricao;
	
	/** Indica o evento. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento")
	private Evento evento;
				
	/** Representa a data de início do evento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dt_inicio_evento_glosa")
	private Date dataInicial;
	
	/** Representa a data de fim do evento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim_evento_glosa")
	private Date dataFinal;
			
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@OneToMany(mappedBy = "evento")
	private List<FaseEventoGlosaArea> fasesEventoArea;
	
	@OneToMany(mappedBy = "evento")
	private List<AnoEventoGlosa> anosEvento;
			
	public EventoGlosa() {
		
	}
	
	public EventoGlosa(long id) {
		this.id = id;
	}

	
	public List<AreaAvaliacao> getAreas(){
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		if(ValidatorUtil.isNotEmpty(fasesEventoArea))
			for(FaseEventoGlosaArea fase : fasesEventoArea)
				areas.add(fase.getArea());
		
		return areas;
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

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
	
	public String getPeriodo(){
		return CalendarUtil.format(getDataInicial(), "dd/MM/yyyy") + " a " + CalendarUtil.format(getDataFinal(), "dd/MM/yyyy");
	}

	public List<FaseEventoGlosaArea> getFasesEventoArea() {
		return fasesEventoArea;
	}

	public void setFasesEventoArea(List<FaseEventoGlosaArea> fasesEventoArea) {
		this.fasesEventoArea = fasesEventoArea;
	}

	public List<AnoEventoGlosa> getAnosEvento() {
		return anosEvento;
	}

	public void setAnosEvento(List<AnoEventoGlosa> anosEvento) {
		this.anosEvento = anosEvento;
	}
		
}
