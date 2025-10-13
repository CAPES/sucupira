package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;

/**
 * Responsável por realizar as consultas que diz respeito aos metadados de complementos
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAvaliacaoPreencMetadadoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar os metadados de complementos da {@link FichaAvaliacao}
	 * 
	 * @param idPreenchimento
	 * @return
	 */
	public List<FichaAvaliacaoPreencMetadado> findByFichaPreenchimento(Long idPreenchimento){
		String hql = "SELECT fichaMetadado " +
				"FROM FichaAvaliacaoPreencMetadado fichaMetadado " +
				"WHERE fichaMetadado.preenchimentoFicha.id = :idPreenchimento " +
				"ORDER BY fichaMetadado.detalhe.nrOrdemApresentacao ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimento", idPreenchimento);
		
		@SuppressWarnings("unchecked")
		List<FichaAvaliacaoPreencMetadado> metadados = q.getResultList();
		
		return metadados;
	}
	
	public Map<FichaAvaliacaoPreenchida, List<FichaAvaliacaoPreencMetadado>> findByFichaPreenchimento(List<Long> idsPreenchimento){
		String hql = "SELECT fichaMetadado " +
				"FROM FichaAvaliacaoPreencMetadado fichaMetadado " +
				"WHERE " +SQLUtil.gerarStringIn("fichaMetadado.preenchimentoFicha.id", idsPreenchimento)+
				"ORDER BY fichaMetadado.detalhe.nrOrdemApresentacao ASC";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<FichaAvaliacaoPreencMetadado> metadados = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida, List<FichaAvaliacaoPreencMetadado>> resultado = new HashMap<FichaAvaliacaoPreenchida, List<FichaAvaliacaoPreencMetadado>>();
		for (FichaAvaliacaoPreencMetadado metadado : metadados){
			
			if (!resultado.containsKey(metadado.getPreenchimentoFicha())){
				resultado.put(metadado.getPreenchimentoFicha(), new ArrayList<FichaAvaliacaoPreencMetadado>());
			}
			
			if (!resultado.get(metadado.getPreenchimentoFicha()).contains(metadado)){
				resultado.get(metadado.getPreenchimentoFicha()).add(metadado);
			}
			
		}
		
		return resultado;
	}
}