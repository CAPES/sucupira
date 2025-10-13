package br.gov.capes.arq.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Classe utilitária para realizar manipulações com coleções.
 * 
 * @author Thalisson Muriel
 *
 */
public class CollectionUtil {
	
	/**
	 * Converte uma Coleção em um Set
	 */
	public static <T> Set<T> toSet(Collection<T> colecao) {
		HashSet<T> set = new HashSet<T>();
		set.addAll(colecao);
		return set;
	}
	
	/**
	 * Converte uma Coleção em um ArrayList
	 * 
	 * @param col
	 * @return
	 */
	public static <T> ArrayList<T> toList(Collection<T> col) {
		ArrayList<T> list = new ArrayList<T>();
		list.addAll(col);
		return list;
	}
	
	/**
	 * Converte um Set em um List
	 * 
	 * @param set
	 * @return
	 */
	public static <T> List<T> toList(Set<T> set) {
		List<T> list = new ArrayList<T>();
		list.addAll(set);
		return list;
	}
	
	/**
	 * Transforma um array de long primitivo em uma lista
	 * @param array
	 * @return
	 */
	public static List<Long> toList(long[] array){
		List<Long> lista = new ArrayList<Long>();
		for(long element : array){
			lista.add(element);
		}
		return lista;
	}
	
	/**
	 * Adiciona todos os valores passados na coleção informada
	 * @param collection
	 * @param values
	 */
	@SuppressWarnings("unchecked")
	public static <T> void addAll(Collection<T> collection, T... values) {
		for(T t : values){
			collection.add(t);
		}
	}
	
	/**
	 * Responsável por recuperar apenas os identificadores de uma lista
	 * 
	 * @param lista
	 * @return
	 */
	public static Collection<Long> getIds(List<? extends PersistDB> lista){
		Collection<Long> ids = new ArrayList<Long>();
		
		for (PersistDB p : lista)
			ids.add(p.getId());
		
		return ids;
	}
	
	/**
	 * Responsável por recuperar apenas os identificadores de uma coleção.
	 * 
	 * @param colecao
	 * @return
	 */
	public static Collection<Long> getIds(Collection<? extends PersistDB> colecao){
		Collection<Long> ids = new ArrayList<Long>();
		
		for (PersistDB p : colecao)
			ids.add(p.getId());
		
		return ids;
	}

	
	public static <T> List<T> getAllInOne(Collection<List<T>> colecoes){
		Set<T> list = new TreeSet<>();
		
		for (List<T> l : colecoes)
			list.addAll(l);
		
		return new ArrayList<T>(list);
	}
	
	/**
	 * Cria um Set com o elemento informado e o retorna;
	 */
	public static <T> Set<T> createSet(T item) {
		HashSet<T> set = new HashSet<T>();
		set.add(item);
		return set;
	}
	
}
