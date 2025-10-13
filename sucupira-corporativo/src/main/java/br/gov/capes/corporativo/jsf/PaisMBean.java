package br.gov.capes.corporativo.jsf;

import java.util.Collection;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dominio.Pais;

/**
 * Managed Bean responsável por centralizar todas as operações sobre país
 * 
 * @author Mário Melo
 *
 */
@Named
@RequestScoped
public class PaisMBean extends AbstractMBean{
	
	@Override
	protected String getLabelCombo() {
		return "nmPais";
	}
	
	public List<SelectItem> getAllCombo() {
		return getAllCombo(Pais.class, "id", "nmPais");
	}
	
	/**
	 * Responsável por selecionar todos os países para serem populados no combo
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboPais() throws Exception {
		return toSelectItens(getDao(PaisDao.class).findByIds(false, new long[] {Pais.PAIS_BRASIL}), "id", "nmPais");
	}
	
}