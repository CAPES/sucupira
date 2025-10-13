package br.gov.capes.sucupira.pcn.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;

/**
 * Responsável por realizar as consultas que diz respeito aos documentos vinculados às propostas
 * 
 * @author pedrohfm
 *
 */
public class PropostaDocumentoDao extends GenericDao{
	
	/**
	 * Verifica as condicoes da constraint PROP_DOCUMENTO.UK_PROP_DOCUMENTO
	 * 
	 * @param idDocumento
	 * @param idProposta
	 * @return
	 * @throws DAOException
	 */
	public boolean findUniquePropostaDocumento(long idDocumento, long idProposta) throws DAOException{
		try {
			String sql = "SELECT prop.id_prop_documento FROM ppg_pcn.prop_documento prop " + 
					"WHERE prop.id_documento = :codigoDoc AND prop.id_prop_programa = :codigoProp";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("codigoDoc", idDocumento);
			q.setParameter("codigoProp", idProposta);
			
			q.getSingleResult();
		} catch (NoResultException e) {
			return false;
		}
		return true;
	}
}
