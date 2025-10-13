package br.gov.capes.corporativo.jsf;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import javax.inject.Inject;

import br.gov.capes.corporativo.dao.RacaCorDao;
import br.gov.capes.corporativo.dominio.RacaCor;

/**
 * 
 * @author thiagoad
 *
 */
@FacesConverter(value="racaConverter")
public class RacaCorConverter implements Converter{

	@Inject
	private RacaCorDao dao;
	
	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value){
		if(value == null || value.equalsIgnoreCase("--SELECIONE--") )
			return null;
		
		return dao.findByNome(value);
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value){
		if(value == null)
			return null;
 		return ((RacaCor)value).getNome();
	}

}