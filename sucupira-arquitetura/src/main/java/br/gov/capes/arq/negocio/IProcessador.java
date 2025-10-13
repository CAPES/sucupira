package br.gov.capes.arq.negocio;

import javax.ejb.Local;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.exceptions.NegocioException;

@Local
public interface IProcessador<T extends IDto> {

	public void cadastro(T entidade) throws NegocioException;
	
	public void altera(T entidade) throws NegocioException;
	
	public void remove(T entidade) throws NegocioException;
	
}
