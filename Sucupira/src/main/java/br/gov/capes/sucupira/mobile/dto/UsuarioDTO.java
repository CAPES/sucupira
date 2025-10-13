package br.gov.capes.sucupira.mobile.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;

/**
 * Entidade responsável pela manipulação de dados referente ao usuário no Sucupira
 * 
 * @author Thiago Adelino
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class UsuarioDTO {

	/** Identificador do usuário */
	private Long idUsuario;
	
	/** Representa o login do usuário no mobile */
    private String login;
    
    /** Indica o nome do usuário */
    private String nome;

    /** Representa o token */
	private String token;

	public Long getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Long id) {
		this.idUsuario = id;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	
}
