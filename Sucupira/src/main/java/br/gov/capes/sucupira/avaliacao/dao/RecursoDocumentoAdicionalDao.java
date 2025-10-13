package br.gov.capes.sucupira.avaliacao.dao;

import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumentoAdicional;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInformacaoAdicional;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.util.ArrayList;
import java.util.List;

import static br.gov.capes.arq.util.ParserUtil.*;

/**
 * DAO responsável por concentrar as consultas sobre {@link RecursoDocumentoAdicional}.
 * @author taekob
 *
 */
@Stateless
public class RecursoDocumentoAdicionalDao {

	@Inject
	private EntityManager em;
	
	/**
	 * Responsável por retornar os {@link RecursoDocumentoAdicional} anexados ao pedido de recurso passado como parametro.
	 * @param idRecursoInformacaoAdicional - Identificador único do {@link RecursoInformacaoAdicional}
	 * @return
	 */
	public List<RecursoDocumentoAdicional> findByInformacaoAdicional(long idRecursoInformacaoAdicional){
		
		String sql = "SELECT recursoDoc.ID_RECURSO_DOCUMENTO_ADICIONAL, " +
					 "		 recursoDoc.ID_DOCUMENTO, " +
					 " 		 recursoDoc.TP_RECURSO_DOCUMENTO," +
					 "		 recursoDoc.IN_EXIBIR_PORTAL_PUBLICO " +
					 "FROM PPG_AVALIACAO.RECURSO_DOCUMENTO_ADICIONAL recursoDoc" +
					 "	JOIN PPG_AVALIACAO.RECURSO_INFORMACAO_ADICIONAL recurso ON recurso.ID_RECURSO_INFORMACAO_ADICIONAL = recursoDoc.ID_RECURSO_INFORMACAO_ADICIONAL " +
					 "WHERE recurso.ID_RECURSO_INFORMACAO_ADICIONAL = :idInformacaoAdicional";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idInformacaoAdicional", idRecursoInformacaoAdicional);
		
		List<Object[]> lista = q.getResultList();
		List<RecursoDocumentoAdicional> resultado = new ArrayList<RecursoDocumentoAdicional>();
		
		for (Object[] obj : lista){
			int i = 0;

			RecursoDocumentoAdicional recDoc = new RecursoDocumentoAdicional();
			recDoc.setId(parseLong(obj[i++]));
			recDoc.setIdDocumento(parseLong(obj[i++]));
			recDoc.setTipoRecursoDocumento(parseInteger(obj[i++]));
			recDoc.setExibirPortalPublico(parseBoolean(obj[i++]));
			
			resultado.add(recDoc);
		}
		
		return resultado;
	}
}
