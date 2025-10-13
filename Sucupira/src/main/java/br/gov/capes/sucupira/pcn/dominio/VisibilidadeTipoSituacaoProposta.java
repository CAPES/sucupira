package br.gov.capes.sucupira.pcn.dominio;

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

@Entity
@Table (name="VISIBILIDADE_PROP_TP_SITUACAO", schema="PPG_PCN")
public class VisibilidadeTipoSituacaoProposta implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_visib_prop_tp_situacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_VISIB_PROP_TP_SITUACAO")
	private long id;
	
	/** Representa o calendário de evento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CALENDARIO_EVENTO")
	private CalendarioCursosNovos calendario;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROP_TP_SITUACAO")
	private TipoSituacaoProposta tipo;
	
	@Column(name="IN_VISIVEL")
	private boolean visivel;
	
	@Column(name="IN_DESCRICAO_VISIVEL")
	private boolean descricaoVisivel;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração  */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public CalendarioCursosNovos getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioCursosNovos calendario) {
		this.calendario = calendario;
	}

	public TipoSituacaoProposta getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoProposta tipo) {
		this.tipo = tipo;
	}

	public boolean isVisivel() {
		return visivel;
	}

	public void setVisivel(boolean visivel) {
		this.visivel = visivel;
	}

	public boolean isDescricaoVisivel() {
		return descricaoVisivel;
	}

	public void setDescricaoVisivel(boolean descricaoVisivel) {
		this.descricaoVisivel = descricaoVisivel;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof VisibilidadeTipoSituacaoProposta){
			if(this.getId() != 0)
				return ((VisibilidadeTipoSituacaoProposta)obj).getId() == this.getId();
		} else if (obj instanceof TipoSituacaoProposta){
			if(this.getTipo() != null)
				return ((TipoSituacaoProposta) obj).getId() == this.getTipo().getId();
		}
		return false;
	}
	
}
