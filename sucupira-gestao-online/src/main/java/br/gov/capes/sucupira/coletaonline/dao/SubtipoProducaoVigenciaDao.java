package br.gov.capes.sucupira.coletaonline.dao;

import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducaoVigencia;

/**
 * Classe Dao que centraliza as consultas referentes ao Sub Tipo de Vigência
 * 
 * @author Anelisa Diógenes
 *
 */

public class SubtipoProducaoVigenciaDao extends GenericDao{
	
	/**
	 * Recupera os sub tipos de produção em vigência pelo sub tipo de produção
	 * 
	 * @param idSubtipoProducao
	 * @return
	 */
	public SubtipoProducaoVigencia findBySubtipoProducao (long idSubtipoProducao){
		String hql = " SELECT sbTpProdVigencia " +
				" FROM SubtipoProducaoVigencia sbTpProdVigencia " +
				" WHERE sbTpProdVigencia.dataFim IS NULL AND" +
				" sbTpProdVigencia.subtipoProducao.id = :idSubtipoProducao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		List result = q.getResultList();
		if(!result.isEmpty())
			return (SubtipoProducaoVigencia) result.get(0);
			 
		return null;
	}
	
	/**
	 * Verifica se quando é a data de início da vigência do sub tipo de produção
	 * 
	 * @param idSubtipoProd
	 * @param dataInicio
	 * @return
	 */
	public boolean existeDataInicio(long idSubtipoProd, Date dataInicio){
		dataInicio = CalendarUtil.descartarHoras(dataInicio);
		String hql = " SELECT sbTpProdVigencia.dataInicio " +
				" FROM SubtipoProducaoVigencia sbTpProdVigencia " +
				" WHERE sbTpProdVigencia.dataFim IS NOT NULL AND " +
				" sbTpProdVigencia.subtipoProducao.id = :idSubtipoProd ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSubtipoProd", idSubtipoProd);
		
		@SuppressWarnings("unchecked")
		List<Date> listaDatasInicio = q.getResultList();
		
		for (Date data : listaDatasInicio){
			if(data.equals(dataInicio)){
				return true;
			}
		}
		return false;
	}
}
