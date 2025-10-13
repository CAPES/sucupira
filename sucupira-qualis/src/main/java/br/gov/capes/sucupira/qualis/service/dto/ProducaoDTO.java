package br.gov.capes.sucupira.qualis.service.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ProducaoDTO {
	
	@XmlElement(required=true)
	private Long id;
	
	@XmlElement(required=true)
	private String nome;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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
		
		if(obj instanceof ProducaoDTO){
			if(this.getId() != 0)
				return ((ProducaoDTO)obj).getId().equals(this.getId());
		}
		
		return false;
	}
	
}