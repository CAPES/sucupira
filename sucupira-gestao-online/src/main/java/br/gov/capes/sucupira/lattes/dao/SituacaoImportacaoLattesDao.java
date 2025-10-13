package br.gov.capes.sucupira.lattes.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.lattes.dominio.SituacaoImportacaoLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class SituacaoImportacaoLattesDao extends GenericDao{
	
	/**
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 */
	public SituacaoImportacaoLattes findByProgramaIes(long idPrograma, long idIes) {
		try {
			String sql = "SELECT situacao.id_situacao_importacao_lattes, situacao.id_programa, " +
					"situacao.id_instituicao_ensino, situacao.id_tp_situacao " +
					"FROM ppg_integracao_lattes.situacao_importacao_lattes situacao " +
					"WHERE situacao.id_programa = :idPrograma " +
					"AND situacao.id_instituicao_ensino = :idIes";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idIes", idIes);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			SituacaoImportacaoLattes situacao = new SituacaoImportacaoLattes();
			situacao.inicializaDados();
			int i = 0;
			
			situacao.setId(parseLong(obj[i++]));
			situacao.getPrograma().setId(parseLong(obj[i++]));
			situacao.getIes().setId(parseLong(obj[i++]));
			situacao.setTipo(parseLong(obj[i++]));
			
			return situacao;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}