package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.TipoBolsa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve o tipo da bolsa
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorTipoBolsa extends ProcessadorSucupira{

	/**
	 * Método responsável por salvar o {@link TipoBolsa} informado
	 * 
	 * @param tipoBolsa
	 * @throws DAOException
	 */
	public void salvarTipoBolsa(TipoBolsa tipoBolsa) throws DAOException{
		save(tipoBolsa);
	}

	/**
	 * Método responsável pela alteração de {@link TipoBolsa}
	 * 
	 * @param tipoBolsa
	 * @throws DAOException
	 */
	public void alterarTipoBolsa(TipoBolsa tipoBolsa) throws DAOException{
		update(tipoBolsa);
	}
}
