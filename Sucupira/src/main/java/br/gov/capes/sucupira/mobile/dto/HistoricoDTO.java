package br.gov.capes.sucupira.mobile.dto;

import java.util.Date;

/**
 * Entidade responsável pela manipulação de dados referente ao histórico no mobile do
 * Sucupira
 * 
 * @author Thiago Adelino
 *
 */
public class HistoricoDTO {

	/** Indica o usuário logado */
	private String usuario;
	
	/** Indica a data de cadastro */
	private Date dataCadastro;
	
	/** Identificador do Tipo da Situacao */
	private Long idTipoSituacao;
	
	/** Indica a situação */
	private String situacao;
	
	/** Indica a descrição de histórico */
	private String descricao;

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Long getIdTipoSituacao() {
		return idTipoSituacao;
	}

	public void setIdTipoSituacao(Long idTipoSituacao) {
		this.idTipoSituacao = idTipoSituacao;
	}
	
	
}
