package br.gov.capes.sucupira.qualis.service.dto;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ListaVeiculos{
	
	@XmlElementRef(required=true)
	private List<ProducaoDTO> producoesDto;
	
	public List<ProducaoDTO> getProducoesDto() {
		return producoesDto;
	}
	
	public void setProducoesDto(List<ProducaoDTO> producoesDto) {
		this.producoesDto = producoesDto;
	}
	
}