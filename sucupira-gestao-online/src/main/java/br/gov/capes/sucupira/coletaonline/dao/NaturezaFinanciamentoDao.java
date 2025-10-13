package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaFinanciamento;

/**
 * Dao responsável pelas consultas a Natureza de Financiamento
 * 
 * @author Jusabe Samuel
 *
 */
public class NaturezaFinanciamentoDao extends GenericDao{

	/**
	 * Retorna todas as {@link NaturezaFinanciamento} ativas de forma projetadas
	 * 
	 * @return
	 */
	public List<NaturezaFinanciamento> findAllAtivosProjetado(){
		
		String hql = 	" SELECT n.id, n.denominacao " +
						" FROM NaturezaFinanciamento n " +
						" WHERE n.ativo IS TRUE ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<NaturezaFinanciamento> naturezas = new ArrayList<NaturezaFinanciamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			NaturezaFinanciamento n = new NaturezaFinanciamento();
			n.setId((Long)obj[0]);
			n.setDenominacao((String)obj[1]);
			
			naturezas.add(n);
		}
		
		return naturezas;
	}
}
