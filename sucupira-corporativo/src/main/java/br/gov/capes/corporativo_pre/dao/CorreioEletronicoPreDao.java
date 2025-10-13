package br.gov.capes.corporativo_pre.dao;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;

/**
 * Responsável por realizar as consultas que diz respeito aos emails da pessoa
 * 
 * @author Thalisson Muriel
 *
 */
public class CorreioEletronicoPreDao extends GenericDao{
	
	
	/**
	 * Responsável por recuperar um mapa com os emails das pessoas passadas como parâmetro
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Map<Long, CorreioEletronicoPre> findMapaCorreioEletronicoByPessoa(List<Long> idPessoa){
		String hql = " SELECT ce " +
				" FROM CorreioEletronicoPre ce " +
				" WHERE " + SQLUtil.gerarStringIn("ce.pessoa.id", idPessoa) +
				" AND ce.inPrincipalFinalidade = 'S'";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<CorreioEletronicoPre> resultado = q.getResultList();
		Map<Long, CorreioEletronicoPre> retorno = new HashMap<Long, CorreioEletronicoPre>();
		
		for(CorreioEletronicoPre c: resultado){
			retorno.put(c.getPessoa().getId(), c);
		}
		
		return retorno;
	}
	
	
	/**
	 * Responsável por recuperar o email de uma pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronicoPre findCorreioEletronicoByPessoa(long idPessoa){
		String hql = "SELECT ce " +
				"FROM CorreioEletronicoPre ce " +
				"WHERE ce.pessoa.id = :idPessoa " +
				"AND ce.inPrincipalFinalidade = 'S'";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<CorreioEletronicoPre> resultado = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultado))
			return resultado.get(0);
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o ID do correio eletrônico
	 * 
	 * @param idPessoa
	 * @param email
	 * @return
	 */
	public long findIdCorreioEletronico(long idPessoa, String email) {
		try {
			String sql = "SELECT email.id_correio_eletronico " +
					"FROM corporativo_pre.correio_eletronico email " +
					"WHERE email.id_pessoa = :idPessoa " +
					"AND email.ds_correio_eletronico = :email";
			
			Query q = getEntityManager().createNativeQuery(sql);   
			q.setParameter("idPessoa", idPessoa);
			q.setParameter("email", email);
			q.setMaxResults(1);
			Long idCorreioEletronico = ((BigDecimal)q.getSingleResult()).longValue();
			
			return idCorreioEletronico;
		} catch (NoResultException e) {
			return 0;
		}
	}

	/**
	 * Encontra outros emails principais de uma pessoa
	 * @param idPessoa
	 * @return
	 */
	public List<Long> findIdsOutrosEmailsPrincipaisByPessoa(long idPessoa, long idEmail){
		
		String sql = " SELECT ID_CORREIO_ELETRONICO " + 
					 " FROM CORPORATIVO_PRE.CORREIO_ELETRONICO " +
					 " WHERE ID_PESSOA = :idPessoa " +
					 " AND IN_PRINCIPAL_FINALIDADE = 'S' " + 
					 " AND ID_CORREIO_ELETRONICO != :idEmail ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idEmail", idEmail);
						
		return q.getResultList();
	}

}