package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * expectativa do tipo de atuação
 * 
 * @author Rafael Santos
 *
 */
@Stateless
public class ProcessadorTipoExpectativaAtuacao extends ProcessadorSucupira {

	/**
	 * Método responsável pelo cadastro de {@link TipoExpectativaAtuacao}
	 * 
	 * @param tipoExpectativaAtuacao
	 * @throws DAOException
	 */
	public void cadastrarTipoExpectativaAtuacao(TipoExpectativaAtuacao tipoExpectativaAtuacao) throws DAOException{
		save(tipoExpectativaAtuacao);
	}
	
	/**
	 * Método responsável pela alteração de {@link TipoExpectativaAtuacao}
	 * 
	 * @param tipoExpectativaAtuacao
	 * @throws DAOException
	 */
	public void alterarTipoExpectativaAtuacao(TipoExpectativaAtuacao tipoExpectativaAtuacao) throws DAOException{
		update(tipoExpectativaAtuacao);
	}
	
}

