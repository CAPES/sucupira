package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoTecnica;

public class ProducaoTecnicaDao extends GenericDao {
	
public List<ProducaoTecnica> findByProducao(long idProducao) {
		
		
		String hql = 	" SELECT distinct producaoTecnica.id " +
						" FROM ProducaoTecnica producaoTecnica " +												
						" WHERE producao.id = :idProducao ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);		
		List<ProducaoTecnica> resultado = new ArrayList<ProducaoTecnica>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Long obj : lista){			
			ProducaoTecnica producaoTecnica = new ProducaoTecnica();			
			producaoTecnica.setId(obj);			
			resultado.add(producaoTecnica);
		}		
		return resultado;
	}


}
