package br.gov.capes.sucupira.lattes.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * 
 * Responsável por reunir as consultas necessárias ao leitor de currículo do Lattes.
 * 
 * @author Igor Linnik
 *
 */
public class LeitorCurriculoLattesDao extends GenericDao{
	
	/**
	 * Recupera o {@link FormularioProducao} de acordo com o tipo e o subtipo
	 * 
	 * @param idTipo
	 * @param idSubtipo
	 * @return
	 */
	public FormularioProducao findByTipoSubTipo(long idTipo, long idSubtipo){
		try {
			String hql = "SELECT formulario " +
					"FROM FormularioProducao formulario " +
					"WHERE formulario.dataFim IS NULL AND " +
					"formulario.tipo.id = :idTipo AND " +
					"formulario.subtipo.id = :idSubtipo " +
					"ORDER BY formulario.nome";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idTipo", idTipo);
			q.setParameter("idSubtipo", idSubtipo);
			
			q.setMaxResults(1);
			
			FormularioProducao formulario = (FormularioProducao)q.getSingleResult();
			
			return formulario;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	
	/**
	 * Responsável por recuperar todos {@link ItemFormularioProducao}
	 * 
	 * @return
	 */
	public List<ItemFormularioProducao> findItens(long idFormulario){
		String hql = "SELECT distinct item " +
				"FROM ItemFormularioProducao item " +
				"WHERE item.formulario.id = :idFormulario " +
				"ORDER BY item.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFormulario", idFormulario);
		
		@SuppressWarnings("unchecked")
		List<ItemFormularioProducao> itens = q.getResultList();
		
		for(ItemFormularioProducao i : itens){
			if(i.getTipoDado().isAutocomplete())
				i.getListaValor().getListaValoresItemFormulario().iterator();
		}
		
		return itens;
	}
	
	
	/**
	 * Retorna um hashMap contendo os {@link SubtipoProducao} do lattes relacionada com o 
	 * subtipo Sucupira
	 * 
	 * @return
	 */
	public HashMap<String, SubtipoProducao> getHashSubtipoLattes(){
		String hql = 	" SELECT subTipo.id, subTipo.nome, subTipo.campoLattes " +
						" FROM SubtipoProducao subTipo " +
						" WHERE subTipo.inAtivo = :ativo " +
						" AND subTipo.campoLattes IS NOT NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ativo", true);

		HashMap<String, SubtipoProducao> map = new HashMap<String, SubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SubtipoProducao sub = new SubtipoProducao();
			sub.setId((Long)obj[i++]);
			sub.setNome((String)obj[i++]);
			sub.setCampoLattes((String)obj[i++]);
			
			map.put(sub.getCampoLattes(), sub);
		}
		
		return map;
	}
	
	
	/**
	 * Retorna um hashMap contendo os {@link TipoProducao} do lattes relacionada com o 
	 * {@link TipoProducao} Sucupira
	 * 
	 * @return
	 */
	public HashMap<String, TipoProducao> getHashTipoLattes(){
		String hql = 	" SELECT tipo.id, tipo.nome, tipo.campoLattes " +
						" FROM TipoProducao tipo " +
						" WHERE tipo.dataFim IS NULL " +
						" AND tipo.campoLattes IS NOT NULL ";
		
		Query q = getEntityManager().createQuery(hql);

		HashMap<String, TipoProducao> map = new HashMap<String, TipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TipoProducao tipo = new TipoProducao();
			tipo.setId((Long)obj[i++]);
			tipo.setNome((String)obj[i++]);
			tipo.setCampoLattes((String)obj[i++]);
			
			map.put(tipo.getCampoLattes(), tipo);
		}
		
		return map;
	}
	
	
	/**
	 * Recupera os {@link FormularioProducao} agrupando por tipo e subtipo
	 * 
	 * @return
	 */
	public Map<Pair<Long, Long>, FormularioProducao> findFormularios(){
		String hql = 	" SELECT DISTINCT formulario " +
						" FROM FormularioProducao formulario " +
						" JOIN formulario.itens item " +
						" WHERE formulario.dataFim IS NULL " +
						" ORDER BY formulario.nome";
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<Pair<Long, Long>, FormularioProducao> mapa = new HashMap<Pair<Long, Long>, FormularioProducao>();
		
		@SuppressWarnings("unchecked")
		List<FormularioProducao> lista = q.getResultList();
		
		for(FormularioProducao obj : lista)
			mapa.put(new Pair<Long, Long>(obj.getTipo().getId(), obj.getSubtipo().getId()), obj);
		
		return mapa;
	}
	

}
