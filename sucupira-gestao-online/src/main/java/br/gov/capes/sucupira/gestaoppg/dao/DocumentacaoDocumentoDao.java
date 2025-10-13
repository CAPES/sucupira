package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDocumento;

/**
 * Responsável por conter as consultas refenrentes a associação da documentação com o anexo
 * 
 * @author taeko
 *
 */
public class DocumentacaoDocumentoDao extends GenericDao {

	/**
	 * Recupera as associações do detalhe informado
	 * 
	 * @param idDocumentacao
	 * @return
	 */
	public List<DocumentacaoDocumento> findByDocumentacaoDetalhe(long idDocumentacao){
		
		String sql = "SELECT documento.ID_DOCUMENTACAO_DOCUMENTO," +
					 "		 documento.ID_DOCUMENTACAO_DETALHE, " +
					 "		 documento.ID_DOCUMENTO, " +
					 "		 documento.IN_DOCUMENTO_AVALIACAO," +
					 "		 tipo.ID_TIPO_DOCUMENTO," +
					 "		 tipo.NM_TIPO_DOCUMENTO " +
					 " FROM PPG_GESTAO.DOCUMENTACAO_DOCUMENTO documento " +
					 "	JOIN CORPORATIVO.TIPO_DOCUMENTO tipo ON tipo.ID_TIPO_DOCUMENTO = documento.ID_TIPO_DOCUMENTO " +
					 " WHERE documento.ID_DOCUMENTACAO_DETALHE = :detalhe";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("detalhe", idDocumentacao);
		
		List<Object[]> lista = q.getResultList();
		List<DocumentacaoDocumento> resultado = new ArrayList<DocumentacaoDocumento>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentacaoDocumento documento = new DocumentacaoDocumento();
			documento.setId(parseLong(obj[i++]));
			documento.setDetalhe(new DocumentacaoDetalhe());
			documento.getDetalhe().setId(parseLong(obj[i++]));
			documento.setIdDocumento(parseLong(obj[i++]));
			documento.setDocumentoAvaliacao(parseBoolean(obj[i++]));
			documento.setTipoDocumento(new TipoDocumento(parseLong(obj[i++])));
			documento.getTipoDocumento().setNome(parseString(obj[i++]));
			
			resultado.add(documento);
			
		}
		
		return resultado;
	}
	
}
