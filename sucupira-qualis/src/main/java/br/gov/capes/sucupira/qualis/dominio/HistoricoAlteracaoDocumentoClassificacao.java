package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa o histórico de alterações de documentos de classificações.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="historico_alteracao_documento", schema="ppg_qualis")
public class HistoricoAlteracaoDocumentoClassificacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_historico_alteracao_doc", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_historico_alteracao_doc")
	private long id;
	
	/** Representa uma classificação de veículo. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_fase_evento_area")
	private FaseEventoArea faseEventoArea;
	
	/** Representa o documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Representa o motivo da alteração do documento. */
	@Column(name="tx_motivo_alteracao")
	private String motivo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private boolean publicado;
	
	@Transient
	private String tituloDocumento;
	
	@Transient
	private boolean selecionado;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FaseEventoArea getFaseEventoArea() {
		return faseEventoArea;
	}

	public void setFaseEventoArea(FaseEventoArea faseEventoArea) {
		this.faseEventoArea = faseEventoArea;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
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

	public boolean isPublicado() {
		return publicado;
	}

	public void setPublicado(boolean publicado) {
		this.publicado = publicado;
	}
	
	public String getFoiPublicado() {
		return publicado ? "SIM" : "NÃO";
	}

	public String getTituloDocumento() {
		return tituloDocumento;
	}

	public void setTituloDocumento(String tituloDocumento) {
		this.tituloDocumento = tituloDocumento;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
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
		
		if(obj instanceof HistoricoAlteracaoDocumentoClassificacao){
			if(this.getId() != 0)
				return ((HistoricoAlteracaoDocumentoClassificacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}