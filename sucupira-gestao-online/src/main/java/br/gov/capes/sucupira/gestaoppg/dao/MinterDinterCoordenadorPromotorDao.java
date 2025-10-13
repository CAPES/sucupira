package br.gov.capes.sucupira.gestaoppg.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;

public class MinterDinterCoordenadorPromotorDao extends GenericDao {

	public MinterDinterCoordenadorPromotor findAtualByMinterDinter(long idMinterDinter) {
		String hql = " SELECT coord.ID_MINTER_DINTER_COORD_PROMO, coord.ID_PESSOA_FISICA " + 
					 " FROM PPG_GESTAO.MINTER_DINTER_COORD_PROMO coord " + 
					 " WHERE coord.ID_MINTER_DINTER = :id " + 
					 "	AND coord.DT_FIM IS NULL";
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("id", idMinterDinter);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			MinterDinterCoordenadorPromotor coord = new MinterDinterCoordenadorPromotor(parseLong(obj[0]));
			coord.setCoordenador(new PessoaFisica(parseLong(obj[1])));
			
			return coord;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}
