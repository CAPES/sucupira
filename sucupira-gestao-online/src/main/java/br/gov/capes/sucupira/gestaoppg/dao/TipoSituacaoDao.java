package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * DAO responsável por realizar consultas referentes aos tipos de situação
 * 
 * @author Igor Linnik
 *
 */
@Named
public class TipoSituacaoDao extends GenericDao{	
	
	/**
	 * Busca o {@link TipoSituacao} pelo seu ID
	 * @param id
	 * @return
	 */
	public TipoSituacao findProjetadoById(long id) {
		String hql = " SELECT t.id, t.denominacao " +
					 " FROM TipoSituacao t " +
					 " WHERE t.id = :id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("id", id);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			TipoSituacao tipo = new TipoSituacao(parseLong(obj[0]));
			tipo.setDenominacao(parseString(obj[1]));
			return tipo;
		}
		
		return null;
	}
		
	/**
	 * Método responsável por consultar os {@link TipoSituacao} por um nome
	 * 
	 * @param consultaDenominacao
	 * @return
	 */
	public List<TipoSituacao> consultarPeloNome(String consultaDenominacao) {
		String hql = "SELECT t " +
				"FROM TipoSituacao t " +
				"WHERE UPPER(t.denominacao) LIKE :consultaDenominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("consultaDenominacao", "%"+consultaDenominacao.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<TipoSituacao> tipos = q.getResultList();
		
		return tipos;
	}
	
	
	public Integer getPesoByTipo(Long id) {
		String hql = "SELECT t.peso " +
				"FROM TipoSituacao t " +
				"WHERE t.id = :id ";		
		Query q = getEntityManager().createQuery(hql);		
		q.setParameter("id", id);		
		return (Integer) q.getSingleResult();
		
		
	}
	
	
	
}
