package br.gov.capes.webqualislegado.dao;

import java.util.List;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Entidade responsável por centralizar as consultas referentes ao tipo de produção Qualis
 * 
 * @author Thiago Adelino
 *
 */
public class TipoProducaoQualisDao extends GenericDao{

	/**
	 * Método que retorna todos os registros de {@link TipoProducaoQualis}
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<TipoProducaoQualis> findTiposProducaoQualis(){
		return getEntityManager().createQuery("SELECT tpq FROM TipoProducaoQualis tpq WHERE tpq.id > 0 ").getResultList();
	}
	
}