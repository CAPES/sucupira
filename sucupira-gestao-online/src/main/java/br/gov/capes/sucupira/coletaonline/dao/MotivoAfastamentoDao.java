package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;

/**
 * DAO responsável por realizar consultas referentes ao motivo do afastamento
 * 
 * @author Jusabe Samuel
 *
 */
public class MotivoAfastamentoDao extends GenericDao {
	
	/**
	 * Retorna todos os {@link MotivoAfastamento} ativos de forma projetada
	 * Ordenado pela denominação
	 * @return
	 */
	public List<MotivoAfastamento> findAllAtivosProjetado(){
		String hql = 	" SELECT motivo.id, motivo.denominacao " +
						" FROM MotivoAfastamento motivo " +
						" WHERE motivo.dataFim IS NULL " +
						" ORDER BY motivo.denominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<MotivoAfastamento> motivos = new ArrayList<MotivoAfastamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			MotivoAfastamento ma = new MotivoAfastamento();
			
			ma.setId((Long)obj[0]);
			ma.setDenominacao((String)obj[1]);
			
			motivos.add(ma);
		}
		
		return motivos;
	}
	
}
