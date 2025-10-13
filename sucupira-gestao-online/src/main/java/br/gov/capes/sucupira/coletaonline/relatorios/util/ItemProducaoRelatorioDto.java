package br.gov.capes.sucupira.coletaonline.relatorios.util;

/**
 * Dados necessários para geração de um relatório contendo itens de produção intelectual
 * 
 * @author Jusabe Samuel
 *
 */
public class ItemProducaoRelatorioDto {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da produção */
	public String nome;
	
	/** Indica o valor do item */
	public String valor;
	
	/** Indica o número na ordem do item */
	public long numeroOrdem;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ItemProducaoRelatorioDto){
			if(this.id != 0)
				return ((ItemProducaoRelatorioDto)obj).id == this.id;
		}
		return false;
	}
}
