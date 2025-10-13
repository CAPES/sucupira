package br.gov.capes.arq.dominio;

public interface IDto<T extends PersistDBLog> {

	public T dtoToDominio();
	
	public void dominioToDto(T entidade);
}
