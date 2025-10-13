/**
 * 
 */
package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;

/**
 * DAO responsável por realizar consultas referentes ao tipo de agência de financiamento
 * 
 * @author Daniel Cunha
 *
 */

@Named
public class TipoAgenciaFomentoDao extends GenericDao{

	/**
	 * Método que retorna todos os registros de {@link TipoAgenciaFomento} ativos
	 * 
	 * @return
	 */
	public List<TipoAgenciaFomento> findAllAtivos(){
		Query q = getEntityManager().createQuery("from TipoAgenciaFomento where ativo is true order by nomeTipoAgenciaFomento ");
		return q.getResultList();
	}
	
	/**
	 * Método que retorna todos os registros de {@link TipoAgenciaFomento} de financiamento 
	 * ativos e que são estrangeiros
	 * 
	 * @return
	 */
	public List<TipoAgenciaFomento> findAllEstrangeirosAtivos(){
		Query q = getEntityManager().createQuery("from TipoAgenciaFomento where ativo is true and estrangeiro is true order by nomeTipoAgenciaFomento ");
		return q.getResultList();
	}
	
	/**
	 * Método que retorna todos os registros de {@link TipoAgenciaFomento} de financiamento 
	 * ativos e que não são estrangeiros
	 * 
	 * @return
	 */
	public List<TipoAgenciaFomento> findAllNacionaisAtivos(){
		Query q = getEntityManager().createQuery("from TipoAgenciaFomento where ativo is true and estrangeiro is false order by nomeTipoAgenciaFomento ");
		return q.getResultList();
	}
	
	/**
	 * Usando uma consulta projetada, retorna todos os {@link TipoAgenciaFomento} ativos
	 * 
	 * @return
	 */
	public List<TipoAgenciaFomento> findAllAtivosProjetado(){
		
		String sql = 	" select ID_TIPO_AGENCIA_FOMENTO, NM_TIPO_AGENCIA_FOMENTO " +
						" from ppg_gestao.TIPO_AGENCIA_FOMENTO " +
						" where IN_ATIVO = :ativo " +
						" order by NM_TIPO_AGENCIA_FOMENTO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		List<TipoAgenciaFomento> tipos = new ArrayList<TipoAgenciaFomento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TipoAgenciaFomento  tipo = new TipoAgenciaFomento();
			tipo.setId(((BigDecimal)obj[i++]).longValue());
			tipo.setNomeTipoAgenciaFomento((String)obj[i++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
}
