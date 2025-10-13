package br.gov.capes.sucupira.webservice.qualis.dominio;

import javax.xml.bind.annotation.XmlRegistry;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@XmlRegistry
public class ObjectFactory {
	
	public ObjectFactory() {
		
    }
	
	public ListaTargets createListaTargets() {
		return new ListaTargets();
	}
	
	public Target createTarget() {
		return new Target();
	}
	
}