package br.gov.capes.sucupira.gestaoppg.habilitacaodocumentacaoproposta.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;

public class HabilitaDocumentacaoPropostaDao extends GenericDao {

	private static final long serialVersionUID = 3746150220700727328L;

	public boolean isColetaProgramaHomolgada(long idPrograma){
		String sql = " SELECT * "  +
				     "   FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA fotoPrograma " +
				     "   WHERE fotoPrograma.TP_SITUACAO = 3 " +
				     "   AND fotoPrograma.ID_PROGRAMA = :idPrograma";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);

		return ValidatorUtil.isNotEmpty(q.getResultList()) ? true : false;
	}

}
