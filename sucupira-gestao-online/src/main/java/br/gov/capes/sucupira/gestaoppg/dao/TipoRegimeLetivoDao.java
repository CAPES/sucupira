package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * DAO responsável por realizar consultas referentes ao tipo de regime letivo
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class TipoRegimeLetivoDao extends GenericDao {
	
	/**
	 * Método responsável por retornar todos os {@link TipoRegimeLetivo} ativos
	 * 
	 * @return
	 */
	public List<TipoRegimeLetivo> findAllAtivos(){
		String hql = 	" SELECT tipoRegime.id, tipoRegime.denominacao " +
						" FROM TipoRegimeLetivo tipoRegime " +	
						" WHERE tipoRegime.dataFim IS NULL " +
						" ORDER BY tipoRegime.denominacao";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<TipoRegimeLetivo> tipos = new ArrayList<TipoRegimeLetivo>();
				
		@SuppressWarnings("unchecked")
		List<Object[]> tiposRegimes = q.getResultList();
		for(Object obj[] : tiposRegimes){
			TipoRegimeLetivo tipo = new TipoRegimeLetivo();
			
			int i = 0;
			
			tipo.setId((long) obj[i++]);
			tipo.setDenominacao((String) obj[i++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
	/**
	 * Responsável por retornar os {@link TipoRegimeLetivo} pelo semestre
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<TipoRegimeLetivo> findAnualSemestral(){
		try {
			String hql = "SELECT tipoRegime " +
					"FROM TipoRegimeLetivo tipoRegime " +
					"WHERE tipoRegime.id IN (4,5)";
			
			Query q = getEntityManager().createQuery(hql);
			
			@SuppressWarnings("unchecked")
			List<TipoRegimeLetivo> tiposRegime = q.getResultList();
			
			return tiposRegime;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}