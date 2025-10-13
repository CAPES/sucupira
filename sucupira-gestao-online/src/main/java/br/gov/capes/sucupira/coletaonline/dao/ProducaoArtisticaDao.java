package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoArtistica;

public class ProducaoArtisticaDao  extends GenericDao {
	
	
	
	public List<ProducaoArtistica> findByProducao(long idProducao) {
		
		
		String hql = 	" SELECT distinct prodArtistica.id " +
						" FROM ProducaoArtistica prodArtistica " +												
						" WHERE producao.id = :idProducao ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);		
		List<ProducaoArtistica> resultado = new ArrayList<ProducaoArtistica>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Long obj : lista){			
			ProducaoArtistica prodArtistica = new ProducaoArtistica();			
			prodArtistica.setId(obj);			
			resultado.add(prodArtistica);
		}		
		return resultado;
	}
		
	
	

}
