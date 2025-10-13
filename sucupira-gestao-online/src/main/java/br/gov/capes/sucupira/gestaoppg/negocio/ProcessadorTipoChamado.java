package br.gov.capes.sucupira.gestaoppg.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.TipoChamadoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao Tipo de Chamado
 * 
 * @author Cristiano Gomes
 *
 */

@Stateless
public class ProcessadorTipoChamado extends ProcessadorSucupira{

	@Inject
	private TipoChamadoDao tipoChamadoDao;
	/**
	 * Método responsável por salvar o tipo de chamado
	 * 
	 * @param tipo
	 * @param object 
	 * @param nomeAntigo 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void salvar(TipoChamado tipo) throws DAOException, NegocioException{
		validarTipoChamado(tipo); 
		save(tipo);
	}
	
	public void validarTipoChamado(TipoChamado tipoChamado) throws NegocioException {
		
		if(tipoChamado == null)
			throw new NegocioException("Dados do cadastro de tipo chamado não preenchidos.");
		
		if(ValidatorUtil.isEmpty(tipoChamado.getNome()))
			throw new NegocioException("Dado obrigatório não preenchido.");
		
		if (tipoChamado.getDescricao().length() > 4000)
			throw new NegocioException("Descrição: Limite máximo de caracteres é 4000.");
		
		TipoChamado tipoChamadoBanco = tipoChamadoDao.findTipoChamado(tipoChamado.getNome());
		if (ValidatorUtil.isNotEmpty(tipoChamadoBanco)) {
			if (tipoChamadoBanco.getId() != tipoChamado.getId())
				throw new NegocioException("Tipo de chamado já existente no sistema");
		}
	}
	
	/**
	 * Método responsável pela alteração de tipo de chamado
	 * 
	 * @param tipo
	 * @param nomeAntigo 
	 * @param nomeAntigo 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alterar(TipoChamado tipo) throws DAOException, NegocioException{
		validarTipoChamado(tipo); 
		update(tipo);
	}
	
	/**
	 * Método responsável por remover o tipo de chamado
	 * 
	 * @param tipo
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	
	public void remover(TipoChamado tipo) throws DAOException, NegocioException{
		validateRemover(tipo);
		remove(tipo);
	}
	
	public void validateRemover(TipoChamado tipo) throws NegocioException {
		if(tipoChamadoDao.existeReferencia(tipo.getId()))
			throw new NegocioException("Tipo de chamado está relacionado à um chamado");
	}
}
