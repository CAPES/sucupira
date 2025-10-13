package br.gov.capes.sucupira.classificacao_producao.negocio;

import javax.ejb.Local;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.exceptions.NegocioException;

@Local
public interface IProcessadorIndicacaoOrdenacao<T extends IDto> {
	public void moveParaCima(T entidade) throws NegocioException;
	
	public void moveParaBaixo(T entidade) throws NegocioException;
	
	public void moveDePara(T entidade, Integer destino) throws NegocioException;
}
