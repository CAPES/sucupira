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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

@Entity
@Table(name="EVENTO_INDICACAO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class EventoIndicacaoDestaque implements PersistDBLog{

	private static final long serialVersionUID = 2830213028074188770L;
	
	public final static int MAX_EGRESSOS = 15;

	@Id
	@SequenceGenerator(name="seqEventoDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_EVENTO_INDICACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqEventoDestaque")
	@Column(name="ID_EVENTO_INDICACAO", nullable=false)
	private long id;

	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TP_PRODUCAO")
	private TipoProducao tipoProducao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PERIODO_AVALIACAO")
	private PeriodoAvaliacao periodoAvaliacao;

	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TIPO_EVENTO_INDICACAO",nullable=false)
	private TipoEventoIndicacaoDestaque tipoEvento;
	
	@Column(name="NM_EVENTO_INDICACAO",nullable=false)
	private String nome;
	
	@Column(name="DS_EVENTO_INDICACAO")
	private	String descricao;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_INDICACAO",nullable=false)
	private Date inicioIndicacao;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_INDICACAO",nullable=false)
	private Date fimIndicacao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

	@OneToMany(mappedBy="evento",fetch=FetchType.LAZY)
	private List<EventoIndicacaoAno> anos;
	
	@OneToMany(mappedBy="evento",fetch=FetchType.LAZY)
	private List<EventoIndicacaoSubtipo> subtipos;
	
	@Transient
	private String anosString;
	
	public EventoIndicacaoDestaque() {}
	
	public EventoIndicacaoDestaque(long id) {
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public TipoEventoIndicacaoDestaque getTipoEvento() {
		return tipoEvento;
	}

	public void setTipoEvento(TipoEventoIndicacaoDestaque tipoEvento) {
		this.tipoEvento = tipoEvento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getInicioIndicacao() {
		return inicioIndicacao;
	}

	public void setInicioIndicacao(Date inicioIndicacao) {
		this.inicioIndicacao = inicioIndicacao;
	}

	public Date getFimIndicacao() {
		return fimIndicacao;
	}

	public void setFimIndicacao(Date fimIndicacao) {
		this.fimIndicacao = fimIndicacao;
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

	public List<EventoIndicacaoAno> getAnos() {
		return anos;
	}

	public void setAnos(List<EventoIndicacaoAno> anos) {
		this.anos = anos;
	}

	public List<EventoIndicacaoSubtipo> getSubtipos() {
		return subtipos;
	}

	public void setSubtipos(List<EventoIndicacaoSubtipo> subtipos) {
		this.subtipos = subtipos;
	}

	public String getAnosString() {
		return anosString;
	}

	public void setAnosString(String anosString) {
		this.anosString = anosString;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EventoIndicacaoDestaque other = (EventoIndicacaoDestaque) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
