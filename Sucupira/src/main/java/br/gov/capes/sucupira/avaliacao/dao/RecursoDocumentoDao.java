package br.gov.capes.sucupira.avaliacao.dao;

import static br.gov.capes.arq.util.ParserUtil.parseBoolean;
import static br.gov.capes.arq.util.ParserUtil.parseInteger;
import static br.gov.capes.arq.util.ParserUtil.parseLong;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumento;

/**
 * DAO responsável por concentrar as consultas sobre {@link RecursoDocumento}.
 * @author taekob
 *
 */
@Stateless
public class RecursoDocumentoDao {

	@Inject
	private EntityManager em;
	
	/**
	 * Responsável por retornar os {@link RecursoDocumento} anexados ao pedido de recurso passado como parametro.
	 * @param idRecurso - Identificador único do {@link Recurso}
	 * @return
	 */
	public List<RecursoDocumento> findByRecurso(long idRecurso){
		
		String sql = "SELECT recursoDoc.ID_RECURSO_DOCUMENTO," +
					 "		 recursoDoc.ID_DOCUMENTO," +
					 " 		 recursoDoc.TP_RECURSO_DOCUMENTO," +
					 "		 recursoDoc.IN_EXIBIR_PORTAL_PUBLICO " +
					 "FROM PPG_AVALIACAO.RECURSO_DOCUMENTO recursoDoc" +
					 "	JOIN PPG_AVALIACAO.RECURSO recurso ON recurso.ID_RECURSO = recursoDoc.ID_RECURSO " +
					 "WHERE recurso.ID_RECURSO = :idRecurso";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idRecurso", idRecurso);
		
		List<Object[]> lista = q.getResultList();
		List<RecursoDocumento> resultado = new ArrayList<RecursoDocumento>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RecursoDocumento recDoc = new RecursoDocumento();
			recDoc.setId(parseLong(obj[i++]));
			recDoc.setIdDocumento(parseLong(obj[i++]));
			recDoc.setTipoRecursoDocumento(parseInteger(obj[i++]));
			recDoc.setExibirPortalPublico(parseBoolean(obj[i++]));
			
			resultado.add(recDoc);
		}
		
		return resultado;
	}
}
