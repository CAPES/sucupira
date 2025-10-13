package br.gov.capes.sucupira.indicadores.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * Historico de glosa das produções
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="historico_glosa_producao", schema="ppg_painel_indicadores")
public class HistoricoGlosaProducao implements PersistDBLog {

	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_historico_glosa_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_historico_glosa_producao")
	private long id;
	
	/** Indica o calendário de glosa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_glosa")
	private EventoGlosa eventoGlosa;
	
	/** Indica o tipo de glosa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_glosa")
	private TipoGlosa tipoGlosa;
		
	/** Indica a situação da glosa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_glosa")
	private SituacaoGlosa situacaoGlosa;
	
	/** Indica a produção do coleta. */
	@Column(name="id_add_producao_intelectual")
	private long idAddProducao;
	
	/** Indica se a produção foi adicionada à lista de produções glosadas ou se foi removida. */
	@Column(name="in_adicionou")
	private boolean adicionou;
	
	/** Indica o usuário que realizou a glosa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_usuario_glossa")
	private Pessoa responsavelGlosa;
	
	/** Indica o programa da produção. */
	@Column(name="id_programa")
	private long idPrograma;
	
	/** Indica o número da versão do histórico. */
	@Column(name="nr_versao")
	private long nrVersao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public EventoGlosa getEventoGlosa() {
		return eventoGlosa;
	}

	public void setEventoGlosa(EventoGlosa eventoGlosa) {
		this.eventoGlosa = eventoGlosa;
	}

	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public boolean isAdicionou() {
		return adicionou;
	}

	public void setAdicionou(boolean adicionou) {
		this.adicionou = adicionou;
	}

	public Pessoa getResponsavelGlosa() {
		return responsavelGlosa;
	}

	public void setResponsavelGlosa(Pessoa responsavelGlosa) {
		this.responsavelGlosa = responsavelGlosa;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public long getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(long nrVersao) {
		this.nrVersao = nrVersao;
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
	
	public TipoGlosa getTipoGlosa() {
		return tipoGlosa;
	}

	public void setTipoGlosa(TipoGlosa tipoGlosa) {
		this.tipoGlosa = tipoGlosa;
	}
	
	public SituacaoGlosa getSituacaoGlosa() {
		return situacaoGlosa;
	}

	public void setSituacaoGlosa(SituacaoGlosa situacaoGlosa) {
		this.situacaoGlosa = situacaoGlosa;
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
		
		if(obj instanceof HistoricoGlosaProducao){
			if(this.getId() != 0)
				return ((HistoricoGlosaProducao)obj).getId() == this.getId();
		}
		
		return false;
	}
	
}