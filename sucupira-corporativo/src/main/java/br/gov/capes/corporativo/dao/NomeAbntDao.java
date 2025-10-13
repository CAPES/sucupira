package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Dao responsável por realizar as consultas referentes ao Nome na forma Abnt
 *  
 * @author Mário Melo
 *
 */

public class NomeAbntDao extends GenericDao{
	
	/**
	 * Método que retorna apenas um registro de {@link NomeAbnt} 
	 * com base na pessoa passada como parâmetro
	 * 
	 * @param idPessoaFisica
	 * @return
	 */
	public NomeAbnt findNomeAbntByPessoaFisica(long idPessoaFisica){
		
		List<NomeAbnt> resultado = new ArrayList<NomeAbnt>();
		
		String hql = " SELECT n FROM NomeAbnt n " +
					 " WHERE n.pessoaFisica.id = :idPessoaFisica " +
					 " AND n.inPrincipal = 'S' ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPessoaFisica", idPessoaFisica);
		resultado = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultado))
			return resultado.get(0);
		
		return null;
	}
	
	/**
	 * Método que retorna apenas um registro de {@link NomeAbnt} de forma projetada
	 * com base na pessoa física
	 * 
	 * @param idPessoaFisica
	 * @param inPrincipal
	 * @return
	 */
	public NomeAbnt findProjetadoByPessoaFisica(long idPessoaFisica, boolean inPrincipal){
		
		String sql = 	" SELECT nome_abnt.id_nome_abreviado_abnt, nome_abnt.nm_abreviado_abnt, nome_abnt.in_principal " +
						" FROM corporativo.nome_abnt nome_abnt " +
						" WHERE nome_abnt.id_pessoa_fisica = :idPessoaFisica " +
						" AND nome_abnt.in_principal = :inPrincipal ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoaFisica", idPessoaFisica);
		q.setParameter("inPrincipal", inPrincipal ? 'S' : 'N');
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			NomeAbnt n = new NomeAbnt();
			
			n.setId(((BigDecimal)obj[i++]).longValue());
			n.setNmAbreviadoAbnt((String)obj[i++]);
			n.setInPrincipal((Character)obj[i++]);
			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
			
			return n;
		}
		
		return null;
	}
	
	/**
	 * Método que retorna o {@link NomeAbnt} das pessoas físicas
	 * 
	 * @param idPessoaFisica
	 * @return
	 */
	public List<NomeAbnt> findAllByPessoaFisica(long idPessoaFisica){
		
		String hql = " SELECT n FROM NomeAbnt n " +
					 " JOIN n.pessoaFisica pessoaFisica " +
					 " WHERE pessoaFisica.id = :idPessoaFisica " +
					 " ORDER BY n.nmAbreviadoAbnt ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoaFisica", idPessoaFisica);

		@SuppressWarnings("unchecked")
		List<NomeAbnt> resultado = q.getResultList();
		
		if(resultado == null)
			return new ArrayList<NomeAbnt>();
		
		return resultado;
	}
	
	/**
	 * Retorna todas as {@link NomeAbnt} de forma projetada baseado na pessoa física
	 * 
	 * @param idPessoaFisica
	 * @return
	 */
	public List<NomeAbnt> findProjetadoByPessoaFisica(long idPessoaFisica){
		
		String hql = 	" SELECT n.id, n.nmAbreviadoAbnt, " +
						" n.inPrincipal " +
						" FROM NomeAbnt n " +
						" WHERE n.pessoaFisica.id = :idPessoaFisica " +
						" ORDER BY n.nmAbreviadoAbnt ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoaFisica", idPessoaFisica);

		List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			NomeAbnt a = new NomeAbnt();
			a.setPessoaFisica(new PessoaFisica());
			
			a.setId((Long)obj[i++]);
			a.setNmAbreviadoAbnt((String)obj[i++]);
			a.setInPrincipal((Character)obj[i++]);
			a.getPessoaFisica().setId(idPessoaFisica);
			
			a.setNomeAbntPrincipal(a.getInPrincipal().equals('S'));
			
			abreviaturas.add(a);
		}
		return abreviaturas;
	}
	
	/**
	 * Responsável por retornar um map de {@link NomeAbnt}
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, List<NomeAbnt>> findAbreviaturasByPessoas(Collection<Long> idsPessoa){
		String sql = "SELECT n.id_nome_abreviado_abnt, n.id_pessoa_fisica, " +
					"n.nm_abreviado_abnt, n.in_principal " +
					"FROM corporativo.nome_abnt n " +
					"WHERE n.in_principal = 'S' AND " + 
					SQLUtil.gerarStringIn("n.id_pessoa_fisica", idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, List<NomeAbnt>> mapa = new HashMap<Long, List<NomeAbnt>>();
		
		for (int i = 0; i < lista.size(); i++) {
			NomeAbnt abreviatura = new NomeAbnt();
			abreviatura.setPessoaFisica(new PessoaFisica());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			abreviatura.setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.setNmAbreviadoAbnt((String)obj[j++]);
			abreviatura.setInPrincipal((Character)obj[j++]);
			
			if(!mapa.containsKey(abreviatura.getPessoaFisica().getId()))
				mapa.put(abreviatura.getPessoaFisica().getId(), new ArrayList<NomeAbnt>());
			
			mapa.get(abreviatura.getPessoaFisica().getId()).add(abreviatura);
		}
		
		return mapa;
	}
	
}
