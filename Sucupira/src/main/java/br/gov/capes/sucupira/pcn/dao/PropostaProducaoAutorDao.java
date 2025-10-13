package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducaoAutor;

public class PropostaProducaoAutorDao extends GenericDao {

	public Map<PropostaProducao, List<PropostaProducaoAutor>> findByPropostaProducao(List<PropostaProducao> listaPropostaProducao){
		String hql = "SELECT autor " +
					 "FROM PropostaProducaoAutor autor " +
					 "WHERE "+SQLUtil.gerarStringInPersistDB("autor.propostaProducao.id", listaPropostaProducao);
		
		List<PropostaProducaoAutor> lista = getEntityManager().createQuery(hql).getResultList();
		Map<PropostaProducao, List<PropostaProducaoAutor>> resultado = new HashMap<PropostaProducao, List<PropostaProducaoAutor>>();
		
		for (PropostaProducaoAutor autor : lista){
			if (!resultado.containsKey(autor.getPropostaProducao()))
				resultado.put(autor.getPropostaProducao(),new ArrayList<PropostaProducaoAutor>());
			
			resultado.get(autor.getPropostaProducao()).add(autor);
		}
		
		return resultado;
	}
	
}
