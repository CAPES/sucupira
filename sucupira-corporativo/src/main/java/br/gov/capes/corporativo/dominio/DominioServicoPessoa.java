package br.gov.capes.corporativo.dominio;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Interface utilzada para mapear os domínios compartilhados entre o serviço e o sucupira.
 * 
 * @author Mário Melo
 *
 */
public interface DominioServicoPessoa<T> extends PersistDBLog{
	
	/**
	 * Indica a realização da transformação do DTO para a classe de domínio
	 * 
	 * @param dto
	 * @return
	 */
	public void dtoToDominio(T dto);
	
	/**
	 * Indica a realização da transformação da classe de domínio para o DTO
	 * 
	 * @param dto
	 * @return
	 */
	public void dominioToDto(T dto);
}
