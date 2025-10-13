package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a natureza da atuação
 * 
 * @author igorlinnik
 *
 */
@Entity
@Table(name="natureza_atuacao", schema="ppg_online")
public class NaturezaAtuacao implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id	
	@Column(name="ID_NATUREZA_ATUACAO")
	private long id;
	
	/** Representa a denominação da atuação */
	@Column(name="NM_NATUREZA_ATUACAO")
	private String denominacao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public NaturezaAtuacao(){
		
	}
	
	public NaturezaAtuacao(long id){
		this.id = id;
	}

	@Override
	public long getId() {		
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
		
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

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}	
	
}
