package br.gov.capes.corporativo.dao;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;

/**
 * Classe Dao que centraliza as consultas envolvendo a entidade Pessoa Física
 * 
 * @author Cristiano Gomes
 *
 */

public class PessoaFisicaDao extends GenericDao{

	/**
	 * Busca uma {@link PessoaFisica} através do número e tipo de documento informado
	 * 
	 * @param idTipoIdentificadorRegistrado
	 * @param numeroIdentificador
	 * @return
	 */
	public PessoaFisica findPessoaFisicaByIdentificador(long idTipoIdentificadorRegistrado, String numeroIdentificador) {
		StringBuilder hql = new StringBuilder();
		hql.append("SELECT pf " +
				" FROM IdentificadorRegistrado ir, PessoaFisica pf " +
				" JOIN ir.pessoa p " +
				" WHERE pf.id = p.id " +
				" AND ir.numeroIdentificadorRegistrado = '"+numeroIdentificador+"' " +
				" AND ir.tipoIdentificadorRegistrado.id = :idTipoIdentificadorRegistrado ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idTipoIdentificadorRegistrado", idTipoIdentificadorRegistrado);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<PessoaFisica> p = q.getResultList();
		
		for (PessoaFisica pessoaFisica : p) {
			for (CorreioEletronico email: pessoaFisica.getEmails()) {
				
			}
		}

		if(!ValidatorUtil.isEmpty(p))
			return p.get(0);
		else
			return null;
	}
	
	/**
	 * Retorna o email de uma {@link PessoaFisica}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronicoPre findCorreioEletronicoPessoaFisica(long idPessoa) {
		StringBuilder hql = new StringBuilder();
		hql.append(" SELECT email " +
				   " FROM CorreioEletronicoPre email " +
				   " WHERE email.inPrincipalFinalidade = 'S' " +
				   " AND email.pessoa.id = :idPessoa ");
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idPessoa", idPessoa);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<CorreioEletronicoPre> p = q.getResultList();

		if(!ValidatorUtil.isEmpty(p))
			return p.get(0);
		else
			return null;
	}
	
	/**
	 * Retorna um map com as {@link PessoaFisica} baseada nos ids
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public HashMap<Long, PessoaFisica> findPessoaFisicabyIds(Collection<Long> idsPessoa){
		String hql = " SELECT pf.id, pf " +
					 " FROM PessoaFisica pf " +
					 " WHERE " + SQLUtil.gerarStringIn("pf.id", idsPessoa);
		
		Query q = getEntityManager().createQuery(hql);
	
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		HashMap<Long, PessoaFisica> mapa = new HashMap<Long, PessoaFisica>();
		for(Object[] obj : lista){
			int i = 0;
			
			mapa.put((Long)obj[i++], (PessoaFisica)obj[i++]);
		}
		return mapa;
	}
	
	/**
	 * Retorna o email de uma {@link PessoaFisica}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronico findEmailPessoaFisica(long idPessoa) {
		StringBuilder hql = new StringBuilder();
		hql.append(" SELECT email " +
				   " FROM CorreioEletronico email " +
				   " WHERE email.inPrincipalFinalidade = 'S' " +
				   " AND email.pessoa.id = :idPessoa ");
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idPessoa", idPessoa);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<CorreioEletronico> p = q.getResultList();

		if(!ValidatorUtil.isEmpty(p))
			return p.get(0);
		else
			return null;
	}
	
	/**
	 * Retorna o id do perfil relacionado a pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Long findIdPerfilByIDPessoa(long idPessoa){
		try{
			StringBuilder hql = new StringBuilder();
			hql.append(" SELECT p.id FROM PerfilPessoaFisica p where p.pessoaFisica.id = :idPessoa");
			
			Query q = getEntityManager().createQuery(hql.toString());
			q.setParameter("idPessoa", idPessoa);
			q.setMaxResults(1);


			return (Long) q.getSingleResult();
		}catch(NoResultException e){
			return null;
		}
	}
	
}
