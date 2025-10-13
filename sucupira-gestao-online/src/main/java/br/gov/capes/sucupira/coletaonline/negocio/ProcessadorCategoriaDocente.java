package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * categoria do Docente
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorCategoriaDocente extends ProcessadorSucupira{

	/**
	 * Método responsável pelo cadastro de Docente
	 * 
	 * @param categoriaDocente
	 * @throws DAOException
	 */
	public void cadastrarCategoriaDocente(CategoriaDocente categoriaDocente) throws DAOException{
		save(categoriaDocente);
	}
	
	/**
	 * Método responsável pela alteração de categoria Docente
	 * 
	 * @param categoriaDocente
	 * @throws DAOException
	 */
	public void alterarCategoriaDocente(CategoriaDocente categoriaDocente) throws DAOException{
		update(categoriaDocente);
	}
}
