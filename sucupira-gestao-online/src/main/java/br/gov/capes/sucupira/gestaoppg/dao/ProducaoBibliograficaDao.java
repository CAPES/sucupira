package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoBibliografica;

public class ProducaoBibliograficaDao extends GenericDao {
	

	public List<ProducaoBibliografica> findByProducao(long idProducao) {
		
		
		String hql = 	" SELECT distinct prodBibliografica.id " +
						" FROM ProducaoBibliografica prodBibliografica " +												
						" WHERE producao.id = :idProducao ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);		
		List<ProducaoBibliografica> resultado = new ArrayList<ProducaoBibliografica>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Long obj : lista){			
			ProducaoBibliografica prodBiblio = new ProducaoBibliografica();			
			prodBiblio.setId(obj);			
			resultado.add(prodBiblio);
		}		
		return resultado;
	}
		

}
