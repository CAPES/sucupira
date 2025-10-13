package br.gov.capes.sucupira.ppgcoleta.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável pelos dados da fila de Processamento
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorFilaProcessamento extends ProcessadorSucupira{

	/**
	 * Atualiza a situação da fila
	 * @param fila
	 * @param situacao
	 * @throws DAOException
	 */
	public void atualizarSituacao(FilaProcessamento fila, int situacao) throws DAOException {
		fila.setSituacao(situacao);
		update(fila);
	}
	
}
