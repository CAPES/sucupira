package br.gov.capes.sucupira.publico.jsf;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;

/**
 * Responsável pela alteração dos idiomas da aplicação
 */
@Named
@SessionScoped
public class IdiomaMBean implements Serializable {

	private static final long serialVersionUID = -1631440830188037301L;

	private static Map<String, Object> countries;
	
	static {
		countries = new LinkedHashMap<String, Object>();
		countries.put("Português", new Locale("pt", "BR"));
		countries.put("English", Locale.ENGLISH);
	}
	
	public boolean getHabilitaInternacionalizacao() {
		boolean habilita = Boolean.valueOf(ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITA_INTERNACIONALIZACAO));
		if (!habilita) {
			FacesContext.getCurrentInstance().getViewRoot().setLocale(new Locale("pt", "BR"));
		}
		return habilita;
	}

	public Map<String, Object> getCountriesInMap() {
		return countries;
	}

	public String getLocaleCode() {
		return FacesContext.getCurrentInstance().getViewRoot().getLocale().toString();
	}

	public void alterarIdioma(String linguagem) {
		for (Map.Entry<String, Object> entry : countries.entrySet()) { 
			if (entry.getValue().toString().equals(linguagem)) {
				FacesContext.getCurrentInstance().getViewRoot().setLocale((Locale) entry.getValue());
			}
		}
	}
	
	public String getStyle(String linguagem) {
		if (!linguagem.equals(FacesContext.getCurrentInstance().getViewRoot().getLocale().toString())) {
			return "opacity: 0.5";
		}
		return "";
	}
	
	public boolean isPortugues() {
		return FacesContext.getCurrentInstance().getViewRoot().getLocale().toString().equals("pt_BR");
	}
	
	public boolean isIngles() {
		return FacesContext.getCurrentInstance().getViewRoot().getLocale().toString().equals("en");
	}

}
