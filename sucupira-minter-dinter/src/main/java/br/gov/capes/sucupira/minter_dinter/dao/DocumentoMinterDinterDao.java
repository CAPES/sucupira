package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;

public class DocumentoMinterDinterDao extends GenericDao {

	public Map<Long, DocumentoMinterDinter> findMapaAnexosByProjeto(long idProjeto){
		
		String sql = " SELECT docMinterDinter.ID_DOCUMENTO_MINTER_DINTER," +
					 "		  documento.ID_TIPO_DOCUMENTO, " +
					 "		  documento.ID_DOCUMENTO" +
					 " FROM PPG_MINTER_DINTER.DOCUMENTO_MINTER_DINTER docMinterDinter " +
					 " JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = docMinterDinter.ID_DOCUMENTO " +
					 " WHERE docMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, DocumentoMinterDinter> mapa = new HashMap<Long, DocumentoMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentoMinterDinter doc = new DocumentoMinterDinter();
			doc.setId(parseLong(obj[i++]));
			doc.setTipoDocumento(new TipoDocumento(parseLong(obj[i++])));
			doc.setIdDocumento(parseLong(obj[i++]));
			
			mapa.put(doc.getTipoDocumento().getId(), doc);
		}
		return mapa;
	}
	
	public List<DocumentoMinterDinter> findAnexosByProjeto(long idProjeto){
		
		String sql = " SELECT docMinterDinter.ID_DOCUMENTO_MINTER_DINTER," +
					 "		  documento.ID_TIPO_DOCUMENTO, " +
					 "		  documento.ID_DOCUMENTO" +
					 " FROM PPG_MINTER_DINTER.DOCUMENTO_MINTER_DINTER docMinterDinter " +
					 " JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = docMinterDinter.ID_DOCUMENTO " +
					 " WHERE docMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DocumentoMinterDinter> anexos = new ArrayList<DocumentoMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentoMinterDinter doc = new DocumentoMinterDinter();
			doc.setId(parseLong(obj[i++]));
			doc.setTipoDocumento(new TipoDocumento(parseLong(obj[i++])));
			doc.setIdDocumento(parseLong(obj[i++]));
			
			anexos.add(doc);
		}
		return anexos;
	}
	
	public DocumentoMinterDinter findAnexoByProjetoTipo(long idProjeto, long idTipoDocumento){
		
		String sql = " SELECT docMinterDinter.ID_DOCUMENTO_MINTER_DINTER," +
					 "		  documento.ID_TIPO_DOCUMENTO, " +
					 "		  documento.ID_DOCUMENTO" +
					 " FROM PPG_MINTER_DINTER.DOCUMENTO_MINTER_DINTER docMinterDinter " +
					 " JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = docMinterDinter.ID_DOCUMENTO " +
					 " WHERE docMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
					 " AND documento.id_tipo_documento = :idTipoDocumento ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumento", idTipoDocumento);
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentoMinterDinter doc = new DocumentoMinterDinter();
			doc.setId(parseLong(obj[i++]));
			doc.setTipoDocumento(new TipoDocumento(parseLong(obj[i++])));
			doc.setIdDocumento(parseLong(obj[i++]));
			
			return doc;
		}
		
		return null;
	}
	
}
