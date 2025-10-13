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

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa um documento anexado a uma classificação de veículo.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="documento_classificacao", schema="ppg_qualis")
public class DocumentoClassificacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_documento_classificacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_documento_classificacao")
	private long id;
	
	/** Representa uma classificação de veículo. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_fase_evento_area")
	private FaseEventoArea faseEventoArea;
	
	/** Representa o documento */
	@Column(name="id_documento")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa um documento */
	@Transient
	private Arquivo documento;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		faseEventoArea = new FaseEventoArea();
		faseEventoArea.inicializaDados();
	}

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

	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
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
		
		if(obj instanceof DocumentoClassificacao){
			if(this.getId() != 0)
				return ((DocumentoClassificacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}