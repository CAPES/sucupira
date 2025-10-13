package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao tipo de situação
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorTipoSituacao extends ProcessadorSucupira{
	
	/**
	 * Método responsável por salvar o tipo de situação
	 * 
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void salvarTipoSituacao(TipoSituacao tipoSituacao) throws DAOException{
		tipoSituacao.setDataInicio(new Date());
		save(tipoSituacao);
	}
	
	/**
	 * Método responsável por alterar o tipo de situação
	 * 
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void alterarTipoSituacao(TipoSituacao tipoSituacao) throws DAOException{
		update(tipoSituacao);
	}

	/**
	 * Método responsável por remover o tipo de situação
	 * 
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void removerTipoSituacao(TipoSituacao tipoSituacao) throws DAOException {
		// TODO Auto-generated method stub
		remove(tipoSituacao);
	}
}
