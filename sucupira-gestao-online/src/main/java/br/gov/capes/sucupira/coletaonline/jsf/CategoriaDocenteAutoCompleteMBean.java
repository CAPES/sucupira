package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar o auto complete da categoria Docente
 * 
 * @author Thiago Adelino
 * 
 */
@Named
@SessionScoped
public class CategoriaDocenteAutoCompleteMBean extends SucupiraMBean<CategoriaDocente> {

	/** Responsável por realizar as operações de consulta referente a categoria Docente */
	@Inject
	private CategoriaDocenteDao dao; 
	
	/**
	 * Método autocomplete
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String nome) throws Exception {
		//Busca por nome.
		return toSelectItens(dao.findAutoCompleteCategoriaDocente(nome), "id", "denominacao");
	}
}
