package br.gov.capes.arq.arquivos.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Responsável pelo o tipo dp arquivo
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="extensao", schema="doc")
public class Extensao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_extensao")
	private long id;
	
	/** Sigla da extensão */
	@Column(name="sg_extensao")
	private String sigla;
	
	@ManyToOne
	@JoinColumn(name="id_tipo_mime")
	private TipoMime tipoMime;
	
	/** Data e hora da última alteração*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public TipoMime getTipoMime() {
		return tipoMime;
	}

	public void setTipoMime(TipoMime tipoMime) {
		this.tipoMime = tipoMime;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

}