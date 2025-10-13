package br.gov.capes.sucupira.mobile.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade responsável pelas consultas dos tokens
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(schema="ppg_mobile", name="token_autenticacao")
public class TokenAutenticacao implements PersistDB{
	
	public static final int VALIDADE_TOKEN_DIAS = 90;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_mobile.SQ_TOKEN_AUTENTICACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TOKEN_AUTENTICACAO")
	private long id;

	/** Indica o token */
	@Column(name="DS_TOKEN")
	private String token;
	
	/** Identificador do usuário */
	@Column(name="ID_USUARIO")
	private long idUsuario;
	
	/** Representa a data */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_CADASTRO")
	private Date data;
	
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}


	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public long getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(long idUsuario) {
		this.idUsuario = idUsuario;
	}
	

}
