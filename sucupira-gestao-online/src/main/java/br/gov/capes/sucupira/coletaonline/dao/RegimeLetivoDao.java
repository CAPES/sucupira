/**
 * 
 */
package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * DAO responsável por realizar consultas referentes ao regime letivo
 * 
 * @author Daniel Cunha
 *
 */
@Named
public class RegimeLetivoDao extends GenericDao{
	
	/**
	 * Método que verifica se existe um regime com a denominação passada como parâmetro
	 * 
	 * @param denominacao
	 * @param id
	 * @return
	 */
	public boolean existeRegimebyNome(String denominacao, long id){
		String hql = "SELECT regime " +
				"FROM TipoRegimeLetivo regime " +
				"WHERE lower(regime.denominacao) = lower(:denominacao) " +
				"and regime.id <> :id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("denominacao", denominacao.toLowerCase());
		q.setParameter("id", id);
		
		@SuppressWarnings("unchecked")
		List<TipoRegimeLetivo> regimes = q.getResultList();
		
		return !regimes.isEmpty();
	}
	
	/**
	 * Método que retorna os {@link RegimeLetivo} com base no tipo de regime passado como parâmetro
	 * 
	 * @param idTipoRegime
	 * @return
	 */
	public List<RegimeLetivo> findRegimesByTipoRegime(long idTipoRegime){
		String hql = "SELECT regime " +
				"FROM RegimeLetivo regime " +
				"WHERE regime.tipoRegimeLetivo.id = :idTipoRegime ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idTipoRegime", idTipoRegime);
		
		@SuppressWarnings("unchecked")
		List<RegimeLetivo> regimes = q.getResultList();
		
		return regimes;
	}
	
	
}
