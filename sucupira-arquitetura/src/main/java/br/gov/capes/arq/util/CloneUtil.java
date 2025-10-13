package br.gov.capes.arq.util;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collection;

import org.apache.commons.beanutils.BeanUtils;

import br.gov.capes.arq.dominio.ICloneable;

/**
 * Classe utilitária para auxiliar a clonagem de objetos
 * @author Jusabe Samuel
 */
public class CloneUtil {

	/**
	 * Clona o objeto passado como parametro.
	 * IMPORTANTE ressalvar que a profundidade desse clone é 1
	 * @see BeanUtils.cloneBean(Object obj)
	 * @param obj
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> T clone(T obj){
		
		if(obj == null){
			return null;
		}
		
		try {
			/**
			 * Favor nunca colocar o um instanceof ICloneable nesse método!!
			 * Nesses casos usar o {@link #cloneCloneable(ICloneable<T> obj)}. 
			 * Essa decisão é para que se evite deepCopy de objetos, proliferando uso de memória indevida.
			 * Aqui deve ser efetuado apenas shallow copies!
			 */
			if(obj instanceof Date){
				return (T)((Date)obj).clone();
			}
			return (T)BeanUtils.cloneBean(obj);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		
	}

	/**
	 * Clona uma lista de objetos
	 * @param lista
	 * @return
	 */
	public static <E> Collection<E> clone(Collection<E> lista){
		
		if(lista == null){
			return null;
		}
		
		try {
			/**
			 * Favor nunca colocar o um instanceof ICloneable nesse método!!
			 * Nesses casos usar o {@link #cloneCloneable(ICloneable<T> obj)}. 
			 * Essa decisão é para que se evite deepCopy de objetos, proliferando uso de memória indevida.
			 * Aqui deve ser efetuado apenas shallow copies!
			 */
			Collection<E> collection = new ArrayList<E>();
			for(E e : lista){
				collection.add(clone(e));
			}
			return collection;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		
	}
	
	/**
	 * Clona um objeto usando o método clone do {@link ICloneable}.
	 * Os objetos passados obrigatoriamente devem implementar a {@link ICloneable}.
	 * @param obj
	 * @return
	 */
	public static <T> T cloneCloneable(ICloneable<T> obj){
		if(obj == null){
			return null;
		}
		return obj.clone();
	}
	
	/**
	 * Clona uma lista de cloneables usando o método clone do {@link ICloneable}.
	 * Os objetos da lista passada obrigatoriamente devem implementar a {@link ICloneable}.
	 * @param cloneableList
	 * @return
	 */
	public static <E> Collection<E> cloneCloneable(Collection<? extends ICloneable<E>> cloneableList){
		if(cloneableList == null){
			return null;
		}
		Collection<E> collection = new ArrayList<E>();
		for(ICloneable<E> e : cloneableList){
			collection.add(cloneCloneable(e));
		}
		return collection;
	}
	
}
