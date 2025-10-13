package br.gov.capes.sucupira.pcn.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Representa quais os tipos de situações de triagem existem
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tp_situacao_triagem", schema="ppg_pcn")
public class TipoSituacaoTriagem implements PersistDB{
	
	/** Constante que indica que a triagem não foi preenchida */
	public static final long NAO_PREENCHIDA = 1;
	
	/** Constante que indica que a triagem está em uso por outro consultor */
	public static final long EM_USO = 2;
	
	/** Constante que indica que a triagem pode ser preenchida */
	public static final long DISPONIVEL = 3;
	
	/** Constante que indica que a triagem foi realizada */
	public static final long TRIAGEM_REALIZADA = 4;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tp_situacao_triagem")
	private long id;
	
	/** Representa a descrição sober a situação da triagem */
	@Column(name="ds_tp_situacao_triagem")
	private String descricao;
	
	/**
	 * Construtor
	 */
	public TipoSituacaoTriagem(){
		
	}
	
	public TipoSituacaoTriagem(long id){
		this.id = id;
	}
	
	/**
	 * Indica que a ficha não foi preenchida
	 * 
	 * @return
	 */
	public boolean isNaoPreenchida(){
		return id == NAO_PREENCHIDA;
	}
	
	/**
	 * Indica que está em uso.
	 * 
	 * @return
	 */
	public boolean isEmUso(){
		return id == EM_USO;
	}
	
	/**
	 * Indica que está disponível.
	 * 
	 * @return
	 */
	public boolean isDisponivel(){
		return id == DISPONIVEL;
	}
	
	/**
	 * Indica que está finalizado.
	 * 
	 * @return
	 */
	public boolean isTriagemRealizada(){
		return id == TRIAGEM_REALIZADA;
	}

	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
	
}