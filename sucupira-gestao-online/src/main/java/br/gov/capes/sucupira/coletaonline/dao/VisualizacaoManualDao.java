package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;

public class VisualizacaoManualDao extends GenericDao {
	
	public Long findQtdDocumentosVisualizados(long idPessoa, List<Long> idsArquivos){
		
		String hql = "SELECT COUNT(ID_DOCUMENTO) " +
				" FROM VisualizacaoManual " + 
				" WHERE "+ SQLUtil.gerarStringIn("ID_DOCUMENTO", idsArquivos) +
				" AND ID_PESSOA = :idPessoa ";
		
		TypedQuery<Long> q = getEntityManager().createQuery(hql,  Long.class);
		q.setParameter("idPessoa", idPessoa);
		
		return q.getSingleResult();
	}

	public boolean isArquivoVisualizado(long idPessoa, long idArquivo) {
		
		String hql = "SELECT COUNT(ID_DOCUMENTO) " +
				" FROM VisualizacaoManual " + 
				" WHERE ID_DOCUMENTO = :idArquivo" +
				" AND ID_PESSOA = :idPessoa ";
		
		TypedQuery<Long> q = getEntityManager().createQuery(hql,  Long.class);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idArquivo", idArquivo);
		
		long resultado = q.getSingleResult(); 
		
		if(resultado == 0) 
			return false;
		
		return true;
	}

}
