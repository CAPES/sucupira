package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar o auto complete das áreas de avaliação
 * 
 * @author Mário Melo
 *
 */
@Named("areaAvaliacaoAutoComplete")
@SessionScoped
public class AreaAvaliacaoAutoComplete extends SucupiraMBean<AreaAvaliacao> {
	
	/**
	 * Método autocomplete da Area Avaliação
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String nome) throws Exception {
		//Busca por nome
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAutoCompleteAreaAvaliacao(nome), "id", "nome") ;
	}
	
}
