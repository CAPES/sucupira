package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

@IdClass(EventoIndicacaoSubtipoId.class)
@Entity
@Table(schema = "PPG_CLASSIFICACAO_PRODUCAO", name = "EVENTO_INDICACAO_SUBTP_PROD")
public class EventoIndicacaoSubtipo implements PersistDBLog {

	private static final long serialVersionUID = 9093223161877226476L;

	@Id
	@Column(name="ID_EVENTO_INDICACAO", nullable=false)
	private long eventoDestaqueId;
	
	@Id
	@Column(name="ID_TP_PRODUCAO", nullable=false)
	private long tipoProducaoId;
	
	@Id
	@Column(name="ID_TP_SUBTP_PRODUCAO", nullable=false)
	private long subtipoProducaoId;

	@ManyToOne
    @JoinColumn(name="ID_EVENTO_INDICACAO", referencedColumnName="ID_EVENTO_INDICACAO", insertable = false, updatable = false)
    private EventoIndicacaoDestaque evento;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TP_PRODUCAO", referencedColumnName="ID_TP_PRODUCAO", insertable = false, updatable = false)
	private TipoProducao tipoProducao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TP_SUBTP_PRODUCAO", referencedColumnName="ID_TP_SUBTP_PRODUCAO", insertable = false, updatable = false)
	private SubtipoProducao subtipoProducao;

	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

	@Override
	public long getId() {
		return subtipoProducaoId;
	}
	
	@Override
	public void setId(long id) {
	}
	
	public long getEventoDestaqueId() {
		return eventoDestaqueId;
	}

	public void setEventoDestaqueId(long eventoDestaqueId) {
		this.eventoDestaqueId = eventoDestaqueId;
	}

	public long getTipoProducaoId() {
		return tipoProducaoId;
	}

	public void setTipoProducaoId(long tipoProducaoId) {
		this.tipoProducaoId = tipoProducaoId;
	}

	public long getSubtipoProducaoId() {
		return subtipoProducaoId;
	}

	public void setSubtipoProducaoId(long subtipoProducaoId) {
		this.subtipoProducaoId = subtipoProducaoId;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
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

}
