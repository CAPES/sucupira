package br.gov.capes.sae.dominio;

import java.io.Serializable;


/**
 * Entidade que representa um Evento do SAE, esquema presente apenas na base do postgres
 * 
 * @author Taeko Elias
 *
 */
public class EventoSAE implements Serializable{
	
	/** Identificador do evento SAE */
	private Long id;
	
	/** Nome do evento SAE */
	private String nmEvento;

	/** Área relacionada com o evento*/
	private Long idArea;
	
	private String nomeArea;
	
	/**
	 * Construtor
	 */
	public EventoSAE(){
		
	}
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNmEvento() {
		return nmEvento;
	}

	public void setNmEvento(String nmEvento) {
		this.nmEvento = nmEvento;
	}

	public Long getIdArea() {
		return idArea;
	}

	public void setIdArea(Long idArea) {
		this.idArea = idArea;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public void setNomeArea(String nomeArea) {
		this.nomeArea = nomeArea;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof EventoSAE){
			if(this.getId() != 0)
				return ((EventoSAE)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return nmEvento;
	}
	
}