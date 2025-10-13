package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;

/**
 * Dao usado pela verificação e envio do coleta
 * operando sobre a entidade {@link AreaConcentracaoPrograma}
 * @author Jusabe Samuel
 */
public class AreaConcentracaoProgramaColetaDao extends GenericDao {

	/**
	 * Recupera as {@link AreaConcentracaoPrograma}
	 * 
	 * @see ValidacaoEnvioColetaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public HashSet<AreaConcentracaoPrograma> findAreasConcentracaoByPrograma(long idPrograma, int ano, boolean trazerAssociadasProducao){
		String sql = " SELECT DISTINCT area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
					 " area.DH_INICIO, area.DH_FIM " +
					 
					 " FROM ppg_online.area_concentracao_programa area " +
					 " WHERE area.id_programa = :idPrograma " +
					 " AND EXTRACT(YEAR FROM area.DH_INICIO) <= :ano " +
					 " AND ( " +
					 "	( " +
					 "		area.DH_FIM IS NULL " +
					 "		OR EXTRACT(YEAR FROM area.DH_FIM) >= :ano " +
					 " 	) ";
		
		if(trazerAssociadasProducao){
			sql += 	" OR ( " +
					"	EXISTS ( " +
					"		SELECT 1 " +
					"		FROM ppg_online.producao producao " +
					"		WHERE producao.id_area_concentracao_programa = area.id_area_concentracao_programa " +
					"		AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
					"	) " +
					" ) ";
		}
		
		sql += " ) ";
		
		sql += " ORDER BY area.nm_area_concentracao_programa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		HashSet<AreaConcentracaoPrograma> areas = new HashSet<AreaConcentracaoPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int j = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			area.setId(((BigDecimal)obj[j++]).longValue());
			area.setNome((String)obj[j++]);
			area.setDataInclusao((Date) obj[j++]);
			area.setDataExclusao((Date) obj[j++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
}
