package br.gov.capes.corporativo.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.RacaCor;

/**
 * Dao que centraliza as consultas de Raça/Cor
 * @author thiagoad
 *
 */
public class RacaCorDao extends GenericDao{

	public RacaCor findByNome(String nome) {
		
		String sql = "SELECT ID_RACA_COR, NM_COR FROM CORPORATIVO.RACA_COR WHERE UPPER(TRIM(NM_COR)) = :nome ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("nome", nome.trim().toUpperCase());
		
		q.setMaxResults(1);
		
		try {
			RacaCor raca = new RacaCor();
			Object[] result = (Object[]) q.getSingleResult();
			
			raca.setId(parseLong(result[0]));
			raca.setNome(parseString(result[1]));
			
			return raca;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
}
