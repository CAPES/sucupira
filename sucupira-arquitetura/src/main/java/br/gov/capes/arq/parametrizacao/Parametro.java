package br.gov.capes.arq.parametrizacao;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa os parâmetros mapeados pelo sistema
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="parametro_sistema",schema="parametro")
public class Parametro implements PersistDB{
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_PARAMETRO_SISTEMA")
	private long id;
	
	/** Código do parâmetro */
	@Column(name="NM_PARAMETRO_SISTEMA")
	private String codigo;
	
	/** Valor do parâmetro no sistema */
	@Column(name="DS_PARAMETRO_SISTEMA")
	private String valor;
	
	/** Data e hora da última atualização */
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date data;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String usuarioUltAlteracao;
	
	/** Versão */
	@Column(name="NR_VERSAO")
	private long versao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public String getUsuarioUltAlteracao() {
		return usuarioUltAlteracao;
	}

	public void setUsuarioUltAlteracao(String usuarioUltAlteracao) {
		this.usuarioUltAlteracao = usuarioUltAlteracao;
	}

	public long getVersao() {
		return versao;
	}

	public void setVersao(long versao) {
		this.versao = versao;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}
	
}
