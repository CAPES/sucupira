package br.gov.capes.arq.componente.jsf;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.util.ValidatorUtil;

public class ControladorOrdemItensListagem<T> implements Serializable{

	private Map<Integer,T> mapaItens;
	
	public ControladorOrdemItensListagem() {
		this.mapaItens = new HashMap<Integer,T>();
	}
	
	public Integer adicionaItem(T obj){
		if (ValidatorUtil.isEmpty(mapaItens))
			mapaItens = new HashMap<Integer,T>();
		
		Integer index = proximoIndice();
		mapaItens.put(index, obj);
		
		return index;
	}
	
	public boolean removeItem(Integer index){
		
		if (mapaItens.containsKey(index)){
			T obj = mapaItens.get(index);
			
			mapaItens.remove(index);
			boolean contemItemRemovido = mapaItens.containsKey(obj);
			
			if (!contemItemRemovido)
				reordenaItensParaCima(index+1);
			
			if (mapaItens.get(mapaItens.size()) == null)
				mapaItens.remove(mapaItens.size());
			
			return contemItemRemovido;
		}
		
		return false;
	}
	
	public void reseta(){
		mapaItens = new HashMap<Integer,T>(); 
	}
	
	public Integer proximoIndice() {
		if (ValidatorUtil.isEmpty(mapaItens))
			return 1;
		
		return mapaItens.size()+1;
	}
	
	private void reordenaItensParaCima(Integer index){
		if (moveParaCima(index))
			reordenaItensParaCima(index+1);
	}
	
	public Set<OrdemItemListagem<T>> getItens(){
		Set<OrdemItemListagem<T>> itens = new TreeSet<>();
		if (ValidatorUtil.isNotEmpty(mapaItens)){
			for (Entry<Integer,T> par : mapaItens.entrySet())
				itens.add(new OrdemItemListagem<T>(par.getKey(), par.getValue()));
		}
		
		return itens;
	}
	
	public T getObjeto(Integer index){
		if (mapaItens.containsKey(index)){
			return mapaItens.get(index);
		}
		
		return null;
	}
	
	public void substituiItem(Integer index, T obj){
		if (index > 0 && mapaItens.containsKey(index)){
			mapaItens.put(index, obj);
		}
	}
	
	public boolean moveParaCima(Integer index){
		
		if (index > 1 && mapaItens.containsKey(index)){
			T obj = mapaItens.get(index);
			T obj_cima = mapaItens.get(index-1);
			
			mapaItens.put(index, obj_cima);
			mapaItens.put(index-1, obj);
			
			return true;
		}
		
		return false;
	}
	
	public boolean moveParaBaixo(Integer index){
		
		if (index < mapaItens.size() && mapaItens.containsKey(index)){
			T obj = mapaItens.get(index);
			T obj_baixo = mapaItens.get(index+1);
			
			mapaItens.put(index, obj_baixo);
			mapaItens.put(index+1, obj);
			
			return true;
		}
		
		return false;
	}
	
	public boolean isPossivelMoverParaCima(Integer index){
		return index > 1;
	}
	
	public boolean isPossivelMoverParaBaixo(Integer index){
		return ValidatorUtil.isNotEmpty(mapaItens) ? index < mapaItens.size() : false;
	}
	
}
