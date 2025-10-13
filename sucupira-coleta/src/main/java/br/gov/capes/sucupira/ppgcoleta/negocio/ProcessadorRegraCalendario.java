package br.gov.capes.sucupira.ppgcoleta.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraCalendario;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável pelos dados do Calendário
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorRegraCalendario extends ProcessadorSucupira {

	/**
	 * Responsável por salvar as regra de calendário no banco de dados
	 * 
	 * @param regra
	 * @throws DAOException
	 */
	public void cadastrar(RegraCalendario regra) throws DAOException {
		save(regra);
	}
	
	/**
	 * Método responsável por remover uma regra de calendário
	 * 
	 * @param regra
	 * @throws DAOException
	 */
	public void remover(RegraCalendario regra) throws DAOException {
		remove(regra);
	}
	
	/**
	 * Responsável por ativar ou desativar uma regra de calendário
	 * 
	 * @param regra
	 * @throws DAOException
	 */
	public void ativarDesativar(RegraCalendario regra) throws DAOException {
		update(regra);
	}

}
