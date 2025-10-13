package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;

/**
 * DAO responsável por realizar consultas referentes as listas de valores do item do formulário
 * 
 * @author Igor Linnik
 *
 */
public class ListaValorItemFormularioDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todas as {@link ListaValorItemFormulario}
	 * 
	 * @param idTipoDado
	 * @return
	 */
	public List<ListaValorItemFormulario> findByTipoProducao(long idTipoDado){
		String hql = " SELECT lista " +
				" FROM ListaValorItemFormulario lista " +
				" JOIN lista.listaValorItem listaValorItem " +
				" WHERE listaValorItem.tipoDado.id = :idTipoDado";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoDado", idTipoDado);
		
		@SuppressWarnings("unchecked")
		List<ListaValorItemFormulario> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Responsável por encontrar as classes nulas
	 * 
	 * @return
	 */
	public List<ListaValorItemFormulario> findAllClassNull(){
		String hql = "SELECT lista " +
				"FROM ListaValorItemFormulario lista " +
				"WHERE lista.classe IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<ListaValorItemFormulario> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Responsável por recuperar todas as {@link ListaValorItemFormulario} pelo nome
	 * 
	 * @param nome
	 * @return
	 */
	public ListaValorItemFormulario findByNome(String nome){
		String hql = "SELECT lista " +
				" FROM ListaValorItemFormulario lista " +
				" WHERE lower(lista.nome) = :nome " +
				" AND lista.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<ListaValorItemFormulario> lista = q.getResultList();
		
		if(lista.isEmpty())
			return new ListaValorItemFormulario();
		
		return lista.get(0);
	}
	
	/**
	 * Responsável por recuperar todas as {@link ListaValorItemFormulario} ativos 
	 * associada à lista do valor do item
	 * 
	 * @param idListaValorItem
	 * @return
	 */
	public List<ListaValorItemFormulario> findAtivosByListaValorItem(long idListaValorItem){
		String hql = "SELECT lvif " +
				" FROM ListaValorItemFormulario lvif " +
				" JOIN lvif.listaValorItem lita_valor_item " +
				" WHERE lita_valor_item.id = :idListaValorItem " +
				" AND lvif.dataFim IS NULL" +
				" ORDER BY lvif.nrOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idListaValorItem", idListaValorItem);
		
		@SuppressWarnings("unchecked")
		List<ListaValorItemFormulario> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Responsável por recuperar todas as {@link ListaValorItemFormulario} ativos.
	 * 
	 * @return
	 */
	public Map<Long, List<ListaValorItemFormulario>> findAllAtivos(){
		String hql = "SELECT lvif " +
				"FROM ListaValorItemFormulario lvif " +
				"JOIN lvif.listaValorItem lita_valor_item " +
				"WHERE lvif.dataFim IS NULL";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<ListaValorItemFormulario> lista = q.getResultList();
		
		Map<Long, List<ListaValorItemFormulario>> mapa = new HashMap<Long, List<ListaValorItemFormulario>>();
		
		for(ListaValorItemFormulario lvif : lista){
			
			if(!mapa.containsKey(lvif.getListaValorItem().getId()))
				mapa.put(lvif.getListaValorItem().getId(), new ArrayList<ListaValorItemFormulario>());
			
			mapa.get(lvif.getListaValorItem().getId()).add(lvif);
		}
		
		return mapa;
	}
	
}