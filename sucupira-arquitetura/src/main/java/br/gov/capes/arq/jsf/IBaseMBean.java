package br.gov.capes.arq.jsf;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.exceptions.NegocioException;

public interface IBaseMBean<T extends IDto> {

	public void init() throws NegocioException;
	
}
