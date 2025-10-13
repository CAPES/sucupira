package br.gov.capes.sucupira.avaliacao.jsf;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import br.gov.capes.sucupira.avaliacao.dominio.TipoRecursoDocumento;

@FacesConverter(value="tipoRecursoDocumentoConverter")
public class TipoRecursoDocumentoConverter implements Converter {
	
	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value){
		if(value == null || value.equalsIgnoreCase("--SELECIONE--"))
			return null;
		
		return TipoRecursoDocumento.getTipoRecursoDocumento(value);
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value){
		if(value == null)
			return null;
 		return ((TipoRecursoDocumento)value).getNome();
	}
}
