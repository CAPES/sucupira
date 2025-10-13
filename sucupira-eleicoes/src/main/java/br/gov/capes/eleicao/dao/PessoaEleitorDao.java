package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dominio.Eleitor;

/**
 * Responsável por realizar as consultas que diz respeito aos eleitores.
 * 
 * @author Thalisson Muriel
 *
 */
public class PessoaEleitorDao extends GenericDao{
	
	/**
	 * Responsável por recuperar um eleitor de acordo com o evento e a pessoa.
	 * 
	 * @param idEleitor
	 * @return
	 */
	public Eleitor findByEventoPessoa(long idEvento, long idPessoa){
		try {
			String hql = "SELECT eleitor " +
					"FROM Eleitor eleitor " +
					"WHERE eleitor.eventoIndicacao.id = :idEvento " +
					"AND eleitor.pessoa.id = :idPessoa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("idPessoa", idPessoa);
			
			Eleitor eleitor = (Eleitor) q.getSingleResult();
			
			return eleitor;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public List<Eleitor>findAllByEvento(long idEvento, PaginacaoListagem paginacao){
		
		String select = " SELECT eleitor.id_pessoa_eleitor, eleitor.ID_PESSOA_FISICA, pessoa.NM_PESSOA, pessoa.DS_IDENTIFICADOR_REGISTRADO ";
		String sql = " FROM PPG_ELEICAO.pessoa_eleitor eleitor " +
					 " JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = eleitor.ID_PESSOA_FISICA " +
					 " WHERE eleitor.ID_EVENTO_INDICACAO = :idEvento " + 
					 " AND eleitor.IN_ATIVO = :ativo " +
					 " ORDER BY pessoa.NM_PESSOA ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("ativo", Boolean.TRUE);
				
		if (paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count( distinct eleitor.ID_PESSOA_FISICA)  " + sql);	
			count.setParameter("idEvento", idEvento);
			count.setParameter("ativo", Boolean.TRUE);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Eleitor> eleitores = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			Eleitor e = new Eleitor();
			int i = 0;
			
			e.setId(parseLong(obj[i++]));
			e.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			e.getPessoa().setNmPessoa(parseString(obj[i++]));
			e.getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			
			eleitores.add(e);
			
		}
		
		return eleitores;
	}
	
}