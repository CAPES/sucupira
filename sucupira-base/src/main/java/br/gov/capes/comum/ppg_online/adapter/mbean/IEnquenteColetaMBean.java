package br.gov.capes.comum.ppg_online.adapter.mbean;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;

public interface IEnquenteColetaMBean {
	
	public boolean exibirEnqueteCoordenador() throws DAOException;
	
	public String iniciarEnquete() throws ConfiguracaoAmbienteException, DAOException, NegocioException;

}
