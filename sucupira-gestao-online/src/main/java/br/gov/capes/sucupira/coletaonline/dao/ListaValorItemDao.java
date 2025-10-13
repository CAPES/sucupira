package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;

/**
 * DAO responsável por realizar consultas referentes ao conteúdo de uma Lista de itens
 * 
 * @author Bernardo Souza
 *
 */
public class ListaValorItemDao extends GenericDao{
	
	/**
	 * Responsável por encontrar o conteúdo de uma {@link ListaValorItem} pelo 
	 * nome passado como parâmetro
	 * 
	 * @param nome
	 * @return
	 */
	public ListaValorItem findByNome(String nome){
		String hql = " SELECT lvi.id " +
					 " FROM ListaValorItem lvi " +
					 " WHERE lower(lvi.nome) = :nome " +
					 " AND lvi.tipoDado.id = "+ TipoDadoItemFormulario.COMBO;
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());		
		List<Long> lista = q.getResultList();
		for(Long id : lista){						
			ListaValorItem lvi = new ListaValorItem();
			lvi.setId(id);			
			return lvi;
		}		
		return null;
	}
	
	/**
	 * Responsável por encontrar uma lista de conteúdo de uma {@link ListaValorItem} 
	 * associado ao tipo
	 *
	 * @return
	 */
	public List<ListaValorItem> findAllByTipo(long idTipoDado, PaginacaoListagem paginacao){
		String hql = "SELECT lista ";
		
		String from = " FROM ListaValorItem lista " +
					  " JOIN lista.tipoDado td " +
					  " WHERE td.id = :idTipoDado " +
					  " ORDER BY lista.nome ";
		
		Query q = getEntityManager().createQuery(hql + from);
		q.setParameter("idTipoDado", idTipoDado);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT lista.id)" + from);
			count.setParameter("idTipoDado", idTipoDado);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<ListaValorItem> lista = q.getResultList();
		
		return lista;
	}

	/**
	 * Responsável por encontrar uma lista de conteúdo de uma {@link ListaValorItem} 
	 * associado ao tipo
	 *
	 * @return
	 */
	public List<ListaValorItem> findAtivoByTipo(long idTipoDado, PaginacaoListagem paginacao){
		String hql = "SELECT lista ";
		
		String from = " FROM ListaValorItem lista " +
					  " JOIN lista.tipoDado td " +
					  " WHERE td.id = :idTipoDado " +
					  "	AND lista.dataFim IS NULL " +
					  " ORDER BY lista.nome ";
		
		Query q = getEntityManager().createQuery(hql + from);
		q.setParameter("idTipoDado", idTipoDado);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT lista.id)" + from);
			count.setParameter("idTipoDado", idTipoDado);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<ListaValorItem> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Retorna uma lista de {@link ListaValorItem}
	 * 
	 * @param idListaValorItemForm
	 * @return
	 */
	public List<ListaValorItem> findByIdListaValorItemForm(long idListaValorItemForm){
		String hql = " SELECT lvi FROM ListaValorItem lvi " +
				" JOIN lvi.listaValoresItemFormulario lvif " +
				" WHERE lvif.id = :idListaValorItemForm ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idListaValorItemForm", idListaValorItemForm);
		
		@SuppressWarnings("unchecked")
		List<ListaValorItem> listas = q.getResultList();
		
		return listas;
	}
}
