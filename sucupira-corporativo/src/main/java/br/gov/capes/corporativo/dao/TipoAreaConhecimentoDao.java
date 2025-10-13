package br.gov.capes.corporativo.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;

/**
 * DAO responsável por realizar consultas referente ao tipo de área de conhecimento
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class TipoAreaConhecimentoDao extends GenericDao{	
	
	/**
	 * Método responsável por consultar o {@link ipoAreaConhecimento} pelo nome, 
	 * passando a mesma como parâmetro
	 * 
	 * @param consultaDenominacao
	 * @return
	 */
	public List<TipoAreaConhecimento> consultarPeloNome(String consultaDenominacao) {
		String hql = "SELECT t " +
				"FROM TipoAreaConhecimento t " +
				"WHERE UPPER(t.denominacao) LIKE :consultaDenominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("consultaDenominacao", "%"+consultaDenominacao.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<TipoAreaConhecimento> tipos = q.getResultList();
		
		return tipos;
	}
}
