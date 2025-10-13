package br.gov.capes.sucupira.pcn.relatorio.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;

public class ColegioAreaAvaliacaoDao extends GenericDao {

	public String findNomeColegioByAreaAvaliacao(long idAreaAvaliacao) {
		
		String sql = "SELECT colegio.NM_COLEGIO " +
						" FROM corporativo.colegio colegio " +
						" JOIN corporativo.colegio_area_avaliacao cArea ON cArea.ID_COLEGIO = colegio.ID_COLEGIO " +
						" WHERE cArea.ID_AREA_AVALIACAO = :idAreaAvaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		return (String) q.getSingleResult();
	}
}
