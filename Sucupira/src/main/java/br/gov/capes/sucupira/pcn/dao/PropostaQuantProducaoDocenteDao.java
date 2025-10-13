package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Responsável realizar as consultas que diz respeito às produções complementares do docente
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaQuantProducaoDocenteDao extends GenericDao{
	
	/**
	 * Recupera todas as produções complementares de um docente
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public List<PropostaQuantProducaoDocente> findAllByDocente(long idPropostaDocente){
		String hql = "SELECT quantProducoes " +
				"FROM PropostaQuantProducaoDocente quantProducoes " +
				"WHERE quantProducoes.propostaDocente.id = :idPropostaDocente " +
				"ORDER BY quantProducoes.subtipo.tipo.nome, quantProducoes.subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPropostaDocente", idPropostaDocente);
		
		@SuppressWarnings("unchecked")
		List<PropostaQuantProducaoDocente> quantProducoes = q.getResultList();
		
		return quantProducoes;
	}

	/**
	 * Recupera todas as produções complementares de um docente e o coloca em um mapa
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public Map<Long, List<PropostaQuantProducaoDocente>> findMapaAllByDocente(List<Long> idsPropostaDocente){
		
		String hql = "SELECT quantProducoes.propostaDocente.id, quantProducoes.id,quantProducoes.qtdProducoes,quantProducoes.subtipo.id,quantProducoes.subtipo.nome,quantProducoes.subtipo.tipo.id,quantProducoes.subtipo.tipo.nome " +
				" FROM PropostaQuantProducaoDocente quantProducoes " +
				" WHERE " + SQLUtil.gerarStringIn("quantProducoes.propostaDocente.id", idsPropostaDocente) +
				" ORDER BY quantProducoes.subtipo.tipo.nome, quantProducoes.subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaQuantProducaoDocente>> mapa = new HashMap<Long, List<PropostaQuantProducaoDocente>>();
		
		for(Object[] obj: result){
			int i = 0;
			Long idPropostaDocente = (Long)obj[i++];
			PropostaQuantProducaoDocente prop = new PropostaQuantProducaoDocente();
			
			prop.setId((long) obj[i++]);
			prop.setQtdProducoes((long) obj[i++]);
			prop.setSubtipo(new SubtipoProducao());
			prop.getSubtipo().setId((long) obj[i++]);
			prop.getSubtipo().setNome((String) obj[i++]);
			prop.getSubtipo().getTipo().setId((long) obj[i++]);
			prop.getSubtipo().getTipo().setNome((String) obj[i++]);
			
			if(ValidatorUtil.isEmpty(mapa.get(idPropostaDocente))){
				List<PropostaQuantProducaoDocente> lista = new ArrayList<PropostaQuantProducaoDocente>();
				lista.add(prop);
				
				mapa.put(idPropostaDocente, lista);
			}else{
				List<PropostaQuantProducaoDocente> lista = mapa.get(idPropostaDocente);
				lista.add(prop);
				
				mapa.put(idPropostaDocente, lista);
			}
		}
		
		return mapa;
	}
	
	/**
	 * Recupera todas as produções complementares de um docente
	 * 
	 * @param idPropostaDocente
	 * @return
	 */
	public Map<PropostaDocente,List<PropostaQuantProducaoDocente>> findByPropostaPrograma(long idProposta){
		String hql = "SELECT quantProducoes " +
				"FROM PropostaQuantProducaoDocente quantProducoes " +
				"	JOIN quantProducoes.propostaDocente docente " +
				"WHERE docente.propostaPrograma.id = :idProposta ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaQuantProducaoDocente> quantProducoes = q.getResultList();
		Map<PropostaDocente,List<PropostaQuantProducaoDocente>> resultado = new HashMap<PropostaDocente,List<PropostaQuantProducaoDocente>>();
		
		for (PropostaQuantProducaoDocente quantProducao : quantProducoes){
			
			if (!resultado.containsKey(quantProducao.getPropostaDocente()))
				resultado.put(quantProducao.getPropostaDocente(), new ArrayList<PropostaQuantProducaoDocente>());
			
			resultado.get(quantProducao.getPropostaDocente()).add(quantProducao);
			
		}
		
		return resultado;
	}
	
}
