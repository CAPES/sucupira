package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;

public class AssociacaoCursoDao extends GenericDao {

	public Map<PropostaCurso,List<AssociacaoCurso>> findByPropostaPrograma(long idProposta){
		
		String hql = "SELECT associacao " +
					 "FROM AssociacaoCurso associacao " +
					 "	JOIN associacao.propostaCurso propCurso " +
					 "WHERE propCurso.propostaPrograma.id = :idProposta ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idProposta", idProposta);
		
		List<AssociacaoCurso> lista = q.getResultList();
		Map<PropostaCurso,List<AssociacaoCurso>> resultado = new HashMap<PropostaCurso,List<AssociacaoCurso>>();
		for (AssociacaoCurso associacao : lista){
			if (!resultado.containsKey(associacao.getPropostaCurso()))
				resultado.put(associacao.getPropostaCurso(), new ArrayList<AssociacaoCurso>());
			
			resultado.get(associacao.getPropostaCurso()).add(associacao);
		}
		
		return resultado;
	}
	
}
