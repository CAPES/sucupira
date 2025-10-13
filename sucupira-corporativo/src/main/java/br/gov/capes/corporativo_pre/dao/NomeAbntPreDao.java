package br.gov.capes.corporativo_pre.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;

/**
 * Responsável por realizar as consultas que diz respeito às abreviaturas
 * 
 * @author Thalisson Muriel
 *
 */
public class NomeAbntPreDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as abreviaturas das pessoas informadas como parâmetro
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, List<NomeAbntPre>> findAbreviaturasByPessoas(Collection<Long> idsPessoa){
		String sql = "SELECT n.id_nome_abreviado_abnt, n.id_pessoa_fisica, " +
					"n.nm_abreviado_abnt, n.in_principal " +
					"FROM corporativo_pre.nome_abnt n " +
					//"WHERE n.in_principal = 'S' AND " + 
					"WHERE 1=1 AND " +
					SQLUtil.gerarStringIn("n.id_pessoa_fisica", idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, List<NomeAbntPre>> mapa = new HashMap<Long, List<NomeAbntPre>>();
		
		for (int i = 0; i < lista.size(); i++) {
			NomeAbntPre abreviatura = new NomeAbntPre();
			abreviatura.setPessoaFisica(new PessoaFisicaPre());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			abreviatura.setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			abreviatura.setNmAbreviadoAbnt((String)obj[j++]);
			abreviatura.setInPrincipal((Character)obj[j++]);
			
			if(!mapa.containsKey(abreviatura.getPessoaFisica().getId()))
				mapa.put(abreviatura.getPessoaFisica().getId(), new ArrayList<NomeAbntPre>());
			
			mapa.get(abreviatura.getPessoaFisica().getId()).add(abreviatura);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar os nomes abreviados de acordo com a pessoa física
	 * 
	 * @param idPessoa
	 * @return
	 */
	public List<NomeAbntPre> findAllByPessoaFisica(long idPessoa){
		
		String hql = " SELECT n FROM NomeAbntPre n " +
					 " JOIN n.pessoaFisica pessoaFisica " +
					 " WHERE pessoaFisica.id = :idPessoaFisica " +
					 " ORDER BY n.nmAbreviadoAbnt ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoaFisica", idPessoa);

		@SuppressWarnings("unchecked")
		List<NomeAbntPre> resultado = q.getResultList();
		
		if(resultado == null)
			return new ArrayList<NomeAbntPre>();
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar as abreviaturas de acordo com o id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Map<String, Long> findAbreviaturasByPessoa(long idPessoa){
		String sql = "SELECT n.id_nome_abreviado_abnt, n.nm_abreviado_abnt " +
					"FROM corporativo_pre.nome_abnt n " +
					"WHERE n.id_pessoa_fisica = :idPessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<String, Long> mapa = new HashMap<String, Long>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			long idAbreviatura = ((BigDecimal)obj[j++]).longValue();
			String abreviatura = (String)obj[j++];
			
			mapa.put(abreviatura, idAbreviatura);
		}
		
		return mapa;
	}
	
}