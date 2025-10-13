package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;

public class ReconsideracaoDocumentoDao extends GenericDao {

	public boolean existeDocumentoReconsideracao(Long idDocumento, Long idReconsideracao){
		
		String sql = " SELECT COUNT (*)" +
					 " FROM PPG_AVALIACAO.RECONSIDERACAO_DOCUMENTO " +
					 " WHERE ID_DOCUMENTO = :idDocumento " +
					 " AND ID_RECONSIDERACAO = :idReconsideracao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocumento", idDocumento);
		q.setParameter("idReconsideracao", idReconsideracao);
		
		return ((BigDecimal) q.getSingleResult()).longValue() > 0;
	}
}
