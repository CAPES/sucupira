package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;

@Entity
@Table(name="INDICACAO_DESTAQUE_EGRESSO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueEgresso implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqIndicacaoDestaqueEgresso", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_INDICACAO_DESTAQUE_EGRESSO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqIndicacaoDestaqueEgresso")
	@Column(name="ID_INDICACAO_DESTAQUE_EGRESSO", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_EVENTO_INDICACAO")
	private EventoIndicacaoDestaque eventoIndicacao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_ADD_DISCENTE")
	private AddDiscente addDiscente;
	
	@Column(name="DS_JUSTIFICATIVA")
	private String justificativa;
	
	@Transient
	private IndicacaoEgressoDocumento documento;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public EventoIndicacaoDestaque getEventoIndicacao() {
		return eventoIndicacao;
	}

	public void setEventoIndicacao(EventoIndicacaoDestaque eventoIndicacao) {
		this.eventoIndicacao = eventoIndicacao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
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

	public IndicacaoEgressoDocumento getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoEgressoDocumento documento) {
		this.documento = documento;
	}

	public IndicacaoDestaqueEgresso(long id) {
		super();
		this.id = id;
	}

	public IndicacaoDestaqueEgresso() {
		super();
	}
	
}
