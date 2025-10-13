package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocumentoMetadado;

public class DocumentoMetadadoDao extends GenericDao {
	
	private static final long serialVersionUID = 1L;

	public List<DocumentoMetadado> getDocumentosById(long idPrograma, Long idPeriodo) {
		
		String sql = " SELECT dm.ID_DOCUMENTO_METADADO, dm.id_documento, doc.nm_arquivo, doc.QT_TAMANHO_ARQUIVO " +
					 " FROM ppg_online.documento_metadado dm " +
					 " JOIN DOC.DOCUMENTO doc ON doc.ID_DOCUMENTO = dm.ID_DOCUMENTO " +
				 	 " WHERE dm.id_programa = :idPrograma"+
					 " AND dm.id_periodo_avaliacao " + (idPeriodo != null ? " = :idPeriodo " : " IS NULL ") +
					 " ORDER BY doc.nm_arquivo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		if(idPeriodo != null)
			q.setParameter("idPeriodo", idPeriodo);
		
		List<DocumentoMetadado> docs = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			DocumentoMetadado doc = new DocumentoMetadado();
			doc.setId(parseLong(obj[i++]));
			long idDoc = parseLong(obj[i++]);
			doc.setIdDocumento(idDoc);
			doc.setArquivo(new Arquivo(idDoc));
			doc.getArquivo().setNome(parseString(obj[i++]));
			doc.getArquivo().setTamanho(parseLong(obj[i++]));
			docs.add(doc);
		}
		
		return docs;
	}

}
