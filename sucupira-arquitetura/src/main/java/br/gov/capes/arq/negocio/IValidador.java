package br.gov.capes.arq.negocio;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.exceptions.NegocioException;

public interface IValidador<T extends IDto> {

	public void validaCadastro(T entidade) throws NegocioException;
	
	public void validaAlteracao(T entidade) throws NegocioException;
	
	public void validaRemocao(T entidade) throws NegocioException;
}
