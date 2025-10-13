package br.gov.capes.corporativo.dao;

import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Dao responsável por realizar as consultas referentes ao Papel Pessoa
 * 
 * @author Mário Melo
 *
 */

public class PapelPessoaDao extends GenericDao{
	
	/**
	 * Retorna o {@link PapelPessoa} projetado baseado na pessoa e no tipo do papel
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	public PapelPessoa findByPapelPessoa(long idPapelPessoa) {
		
		String hql = 	" SELECT DISTINCT pp.id, tipoPapel.id, tipoPapel.descricao, " +
						" pessoa.id, pessoa.nmPessoa, ir.tipoIdentificadorRegistrado.id, ir.numeroIdentificadorRegistrado " +
						" FROM PapelPessoa pp, IdentificadorRegistrado ir " +
						" JOIN pp.pessoa pessoa " +
						" JOIN pp.tipoPapel tipoPapel " +
						" WHERE ir.pessoa.id = pessoa.id " +
						" AND pp.id = :idPapelPessoa " +
						" AND ir.tipoIdentificadorRegistrado.id IN " + SQLUtil.gerarStringIn(	TipoIdentificadorRegistrado.CNPJ, 
																								TipoIdentificadorRegistrado.CPF, 
																								TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																								TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPapelPessoa", idPapelPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 1;
			
			PapelPessoa pp = new PapelPessoa();
			pp.setPessoa(new PessoaFisica());
			pp.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			
			pp.setId(idPapelPessoa);
			pp.setTipoPapel(new TipoPapelPessoa((Long)obj[i++]));
			pp.getTipoPapel().setDescricao((String)obj[i++]);
			
			pp.getPessoa().setId((Long)obj[i++]);
			pp.getPessoa().setNmPessoa((String)obj[i++]);
			pp.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado((Long)obj[i++]));
			pp.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			return pp;
		}
		
		return null;
	}
	
	/**
	 * Retorna o {@link PapelPessoa} projetado baseado na pessoa e no tipo do papel
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	public PapelPessoa findProjetadoByPessoaTipoPapel(long idPessoa,long idTipoPapelPessoa) {
		
		String hql = 	" SELECT pp.id, tipoPapel.descricao, " +
						" pessoa.id, pessoa.nmPessoa " +
						" FROM PapelPessoa pp " +
						" JOIN pp.pessoa pessoa " +
						" join pp.tipoPapel tipoPapel " +
						" where pessoa.id = :idPessoa " +
						" and tipoPapel.id = :idTipoPapel ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoPapel", idTipoPapelPessoa);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			PapelPessoa pp = new PapelPessoa();
			
			pp.setId((Long)obj[0]);
			pp.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			pp.getTipoPapel().setDescricao((String)obj[1]);
			pp.setPessoa(new PessoaFisica(parseLong(obj[2])));
			pp.getPessoa().setNmPessoa(parseString(obj[3]));
			
			return pp;
		}
		
		return null;
	}
	
	/**
	 * Retorna o {@link PapelPessoa} baseado no tipo de papel e o id da pessoa
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public PapelPessoa findPapelPessoaByPessoaTipoPapel(long idPessoa,long idTipoPapelPessoa) throws DAOException{
		
		String hql = 	" SELECT pp " +
						" FROM PapelPessoa pp " +
						" JOIN pp.pessoa as pessoa " +
						" JOIN pp.tipoPapel as tipoPapel " +
						" WHERE pessoa.id = :idPessoa " +
						" AND tipoPapel.id = :idTipoPapel ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoPapel", idTipoPapelPessoa);
		
		
		List<PapelPessoa> papeis = q.getResultList();
		
		if(papeis.size() > 0){
			PapelPessoa pp = papeis.get(0);
			return pp;
		}
			
		
		return null;
	}
	
	/**
	 * Retorna o {@link PapelPessoa} segundo a descrição do identificador 
	 * registrado passado como parâmetro
	 * 
	 * @return
	 */
	public PapelPessoa findPapelPessoaByDsIdentificadorRegistrado(String dsIdentificadorRegistrado){
		String hql = " select pp " +
					 " from PapelPessoa pp, IdentificadorRegistrado ir " +
					 " join pp.pessoa p "+
					 " where ir.pessoa.id = p.id " +
					 " and ir.numeroIdentificadorRegistrado = '"+dsIdentificadorRegistrado+"' ";
		Query q  = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<PapelPessoa> result = q.getResultList();
		if(!ValidatorUtil.isEmpty(result)){
			PapelPessoa pp = result.get(0);
			return pp;
		}
		
		return null;
	}
	
	/**
	 * Método que retorna o {@link PapelPessoa} segundo a descrição do 
	 * identificador registrado passado como parâmetro
	 * 
	 * @return
	 */
	public PapelPessoa findPapelPessoaByDsIdentificadorRegistradoTipo(String dsIdentificadorRegistrado, long idTipo){
		String hql = " select pp " +
					 " from PapelPessoa pp, IdentificadorRegistrado ir " +
					 " join pp.pessoa p "+
					 " where ir.pessoa.id = p.id " +
					 " and ir.numeroIdentificadorRegistrado = '"+dsIdentificadorRegistrado+"' AND pp.tipoPapel.id = :idTipo";
		Query q  = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<PapelPessoa> result = q.getResultList();
		if(!ValidatorUtil.isEmpty(result)){
			PapelPessoa pp = result.get(0);
			return pp;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar a descrição do {@link PapelPessoa} de acordo com o 
	 * seu identificador registrado
	 * 
	 * @param numeroIdentificador
	 * @return
	 */
	public String findDescricaoPapelPessoaByDsIdentificadorRegistrado(String numeroIdentificador){
		String hql = "SELECT pp.tipoPapel.descricao " +
					 "FROM PapelPessoa pp, IdentificadorRegistrado ir " +
					 "JOIN pp.pessoa p "+
					 "WHERE ir.pessoa.id = p.id " +
					 "AND ir.numeroIdentificadorRegistrado = :numeroIdentificador ";
		
		Query q  = getEntityManager().createQuery(hql);
		q.setParameter("numeroIdentificador", numeroIdentificador);
		q.setMaxResults(1);
		
		String papel = (String)q.getSingleResult();
		
		return papel;
	}
	
	/**
	 * Responsável por recuperar a descrição do {@link PapelPessoa} de acordo com o ID do papel
	 * 
	 * @param idPapelPessoa
	 * @return
	 */
	public String findDescricaoPapelPessoaByIdPapelPessoa(long idPapelPessoa){
		try {
			String hql = "SELECT pp.tipoPapel.descricao " +
					"FROM PapelPessoa pp " +
					"WHERE pp.id = :idPapelPessoa";

			Query q  = getEntityManager().createQuery(hql);
			q.setParameter("idPapelPessoa", idPapelPessoa);

			String papel = (String)q.getSingleResult();

			return papel;
		} catch (NoResultException e) {
			return "";
		}
	}
	
	/**
	 * Responsável por recuperar o ID do {@link PapelPessoa} de acordo com o seu identificador 
	 * registrado
	 * 
	 * @param numeroIdentificador
	 * @return
	 */
	public long findIdPapelPessoaByDsIdentificadorRegistrado(String numeroIdentificador, List<Long> idsTipoPapel){
		String hql = "SELECT pp.id " +
					 "FROM PapelPessoa pp, IdentificadorRegistrado ir " +
					 "JOIN pp.pessoa p "+
					 "WHERE ir.pessoa.id = p.id " +
					 "AND ir.numeroIdentificadorRegistrado = :numeroIdentificador ";
		
		if(idsTipoPapel != null && !idsTipoPapel.isEmpty())
			hql += " AND " + SQLUtil.gerarStringIn("pp.tipoPapel.id", idsTipoPapel);
		
		Query q  = getEntityManager().createQuery(hql);
		q.setParameter("numeroIdentificador", numeroIdentificador);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		if(!lista.isEmpty())
			return lista.get(0);
		
		return 0;
	}
}
