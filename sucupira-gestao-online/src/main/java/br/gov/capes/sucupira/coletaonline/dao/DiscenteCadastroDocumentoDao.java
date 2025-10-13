package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteCadastroDocumento;

/**
 * Responsável realizar as consultas que diz respeito ao Cadastro de documentos dos Discentes
 * 
 * @author Rafael Freitas Carneiro
 *
 */
public class DiscenteCadastroDocumentoDao extends GenericDao{
	
	private static final long serialVersionUID = 1L;

	/**
	 * Retorna a {@link DiscenteCadastroDocumento} baseada no idDiscente e no idTipoDocumento
	 * 
	 * @param idDiscente
	 * @Param idTipoDocumento
	 * @return
	 */
	public List<DiscenteCadastroDocumento> findAllByIdDiscenteAndIdTipoDocumento(long idDiscente, long idTipoDocumento){
		
		String hql = " SELECT DCD.ID_DISCENTE_CADASTRO_DOCUMENTO, "
				    + "       DCD.ID_DISCENTE, "
				    + "       DCD.ID_DOCUMENTO, "
				    + "       D.NM_ARQUIVO "
					+ " FROM PPG_ONLINE.DISCENTE_CADASTRO_DOCUMENTO DCD "
					+ " JOIN DOC.DOCUMENTO D ON DCD.ID_DOCUMENTO = D.ID_DOCUMENTO "
					+ " WHERE DCD.ID_DISCENTE = :idDiscente "
					+ "   AND D.ID_TIPO_DOCUMENTO = :idTipoDocumento";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("idTipoDocumento", idTipoDocumento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<DiscenteCadastroDocumento> listaDocumentos = new ArrayList<>();
		for(Object[] obj : lista){
			
			DiscenteCadastroDocumento d = new DiscenteCadastroDocumento();
			d.setId(((BigDecimal)obj[0]).longValue());
			d.setIdDiscente(((BigDecimal)obj[1]).longValue());
			d.setIdDocumento(((BigDecimal)obj[2]).longValue());
			Arquivo arquivo = new Arquivo(((BigDecimal)obj[2]).longValue());
			arquivo.setNome((String)obj[3]);
			d.setArquivo(arquivo);
			listaDocumentos.add(d);
		}
		return listaDocumentos;
	}	
	
	/**
	 * Retorna a {@link List<DiscenteCadastroDocumento>} baseada no idDiscente e no idTipoDocumento
	 * 
	 * @param idDiscente
	 * @Param idTipoDocumento
	 * @return
	 */
	public DiscenteCadastroDocumento findAllByIdDocumento(long idDocumento){
		
		String hql = " SELECT DCD.ID_DISCENTE_CADASTRO_DOCUMENTO, "
				    + "       DCD.ID_DISCENTE, "
				    + "       DCD.ID_DOCUMENTO "
					+ " FROM PPG_ONLINE.DISCENTE_CADASTRO_DOCUMENTO DCD "
					+ " WHERE DCD.ID_DOCUMENTO = :idDocumento ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idDocumento", idDocumento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){			
			DiscenteCadastroDocumento d = new DiscenteCadastroDocumento();
			d.setId(((BigDecimal)obj[0]).longValue());
			d.setIdDiscente(((BigDecimal)obj[1]).longValue());
			d.setIdDocumento(((BigDecimal)obj[2]).longValue());
			return d;
		}
		return null;
	}
}
