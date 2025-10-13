package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Classe responsável pelas infomações de entidade avaliativa de Minter/Dinter
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="entidade_aval_minter_dinter", schema = "ppg_minter_dinter")
public class EntidadeAvaliativaMinterDinter extends EntidadeAvaliativa{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_minter_dinter.sq_entidade_ava_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_entidade_aval_minter_dinter")
	private long id;
	
	/** Representa uma proposta Minter/Dinter */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		proposta = new PropostaMinterDinter();
		setContextoAvaliacao(new ContextoAvaliacao());
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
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
		
		if(obj instanceof EntidadeAvaliativaMinterDinter){
			if(this.getId() != 0)
				return ((EntidadeAvaliativaMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}
	
}