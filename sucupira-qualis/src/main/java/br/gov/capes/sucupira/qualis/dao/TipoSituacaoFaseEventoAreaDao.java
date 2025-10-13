package br.gov.capes.sucupira.qualis.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoSituacaoFaseEventoAreaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar os tipos de situações de eventos.
	 * 
	 * @param idsTipos
	 * @return
	 */
	public List<TipoSituacaoFaseEventoArea> findByIds(List<Long> idsTipos){
		String hql = " SELECT tipo " +
				"FROM TipoSituacaoFaseEventoArea tipo " +
				"WHERE " + SQLUtil.gerarStringIn("tipo.id", idsTipos) +
				"ORDER BY tipo.nome";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<TipoSituacaoFaseEventoArea> tipos = (List<TipoSituacaoFaseEventoArea>)q.getResultList();
		
		return tipos;
	}

}