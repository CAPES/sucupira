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

import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Entidade de uma proposta de entidade avaliativa 
 *
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="ENTIDADE_AVALIATIVA_PROPOSTA", schema = "PPG_AVALIACAO")
public class EntidadeAvaliativaProposta extends EntidadeAvaliativa {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_ENTIDADE_AVALIATIVA_PROPOS", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ENT_AVALIATIVA_PROPOSTA")
	private long id;
	
	/** Representa a proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROP_PROGRAMA")
	private PropostaPrograma propostaPrograma;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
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
		
		if(obj instanceof EntidadeAvaliativaProposta){
			if(this.getId() != 0)
				return ((EntidadeAvaliativaProposta)obj).getId() == this.getId();
		}
		return false;
	}

}
