package br.gov.capes.corporativo.jsf;

import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.corporativo.dominio.RacaCor;


/**
 * Managed Bean responsável por centralizar todas as operações sobre país
 * 
 * @author Thiago Adelino
 *
 */
@Named
@RequestScoped
public class RacaCorMBean extends AbstractMBean{
	
	@Override
	protected String getLabelCombo() {
		return "nome";
	}
	
	public List<SelectItem> getAllCombo() throws Exception {
		return getAllCombo(RacaCor.class, "id", "nome");
	}
	
	public List<SelectItem> getAllComboRaca() throws DAOException{
		return toSelectItens(getGenericDao().findAll(RacaCor.class), "nome");
	}
	
	
}