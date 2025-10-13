package br.gov.capes.corporativo.dominio;

import java.io.Serializable;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Immutable;

import br.gov.capes.arq.dominio.PersistDB;

/**
 *  Entidade responsável por representar as modalidades de ensino possíveis 
 */
@Entity
@Table(name="modalidade_ensino", schema="corporativo")
@Immutable
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class ModalidadeEnsino implements Serializable, PersistDB { 
	
	private static final long serialVersionUID = -7228735359329444635L;

	public static final long MODALIDADE_EAD = 2;
	
	public static final long MODALIDADE_PRESENCIAL = 1;
	
	@Id
	@Column(name="id_modalidade_ensino")
	private long id;
	
	@Column(name="nm_modalidade_ensino")
	private String nome;
	
	public ModalidadeEnsino() {
		super();
	}

	public ModalidadeEnsino(long id) {
		super();
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public static String getDescricaoModalidade(long id) {
		if(id == MODALIDADE_EAD)
			return "Educação a Distância";
		
		if(id == MODALIDADE_PRESENCIAL)
			return "Educação Presencial";
		
		return "";
	}
			
}
