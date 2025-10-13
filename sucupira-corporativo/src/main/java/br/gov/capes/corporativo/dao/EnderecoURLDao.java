package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Classe que centraliza as consultas referentes ao Endereco URL
 * 
 * @author Mário Melo
 *
 */
public class EnderecoURLDao extends GenericDao{
	
	/**
	 * Método que retorna as {@link EnderecoURL} baseado no id da pessoa
	 *
	 * @param idPessoa
	 * @return
	 */
	
	public Collection<EnderecoURL> findEnderecosByPessoa(long idPessoa) {
		
		String hql = "FROM EnderecoURL WHERE pessoa.id = :idPessoa";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		return q.getResultList();
	}
	
	/**
	 * Método que retoma apenas um {@link EnderecoURL} pela pessoa, baseado no id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public EnderecoURL findEnderecoByPessoa(long idPessoa) {
		
		String hql = "FROM EnderecoURL WHERE pessoa.id = :idPessoa order by inPrincipalFinalidade desc";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		List<EnderecoURL> resultado = q.getResultList();
		
		if(resultado.isEmpty())
			return null;
		else
			return resultado.get(0);
	}
	
	/**
	 * Método que Retoma apenas um {@link EnderecoURL} principal pela pessoa,
	 * baseada no id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public EnderecoURL findEnderecoPrincipalByPessoa(long idPessoa) {
		return findEnderecoPrincipalByPessoa(idPessoa, 0);
	}
	
	/**
	 * Método que Retoma apenas um {@link EnderecoURL} principal pela pessoa,
	 * baseada no id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public EnderecoURL findEnderecoPrincipalByPessoa(long idPessoa, long idTipoFinalidade) {

		String hql =  " SELECT e " +
					  " FROM EnderecoURL e " +
					  " WHERE e.pessoa.id = :idPessoa " +
					  " AND e.inPrincipalFinalidade = 'S' ";
		
		if(idTipoFinalidade > 0)
			hql += " AND e.finalidadeEndereco.id = :idTipoFinalidade ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		if(idTipoFinalidade > 0)
			q.setParameter("idTipoFinalidade", idTipoFinalidade);

		@SuppressWarnings("unchecked")
		List<EnderecoURL> resultado = q.getResultList();

		if(!resultado.isEmpty())
			return resultado.get(0);
		
		return null;
	}
	
	/**
	 * Retorna uma lista com todos os {@link EnderecoURL} de uma pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public List<EnderecoURL> findAllEnderecosByPessoa(long idPessoa) {
	
		String hql = "FROM EnderecoURL WHERE pessoa.id = :idPessoa";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		return q.getResultList();
	}

	/**
	 * Retorna uma lista com todos os {@link EnderecoURL} dos tipos contato e principais de uma pessoa
	 * 
	 * @param idPessoa
	 * @param idTipoFinalidade  
	 * @return
	 */
	public List<EnderecoURL> findAllEnderecosURLTipoContatoEPrincipalByPessoa(long idPessoa, long idTipoFinalidade) {
	
		String hql = "FROM EnderecoURL WHERE pessoa.id = :idPessoa" +
		 			 " AND inPrincipalFinalidade = 'S' ";
		
		if(idTipoFinalidade > 0)
			hql += " AND finalidadeEndereco.id = :idTipoFinalidade ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		if(idTipoFinalidade > 0)
			q.setParameter("idTipoFinalidade", idTipoFinalidade);
		
		return q.getResultList();
	}
	
	/**
	 * Responsável por recuperar apenas a {@link EnderecoURL} principal das pessoas informadas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findAllPrincipalByPessoa(Collection<Long> idsPessoa, Long finalidade, Boolean principal){
		
		String sql = "SELECT url.id_pessoa, url.ds_url " +
				"FROM corporativo.endereco_url url " +
				"WHERE " + SQLUtil.gerarStringIn("url.id_pessoa", idsPessoa);
		
		if (ValidatorUtil.isNotEmpty(finalidade))
			sql += " AND url.ID_FINALIDADE_ENDERECO = :idFinalidade ";
		
		if (ValidatorUtil.isNotEmpty(principal)){
			if (principal)
				sql += " AND url.IN_PRINCIPAL_FINALIDADE = 'S' ";
			else 
				sql += " AND url.IN_PRINCIPAL_FINALIDADE = 'N' ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(finalidade))
			q.setParameter("idFinalidade", finalidade);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		for (int i = 0; i < lista.size(); i++) {
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idPessoa = ((BigDecimal)obj[j++]).longValue();
			String url = (String)obj[j++];
			
			if(!mapa.containsKey(idPessoa))
				mapa.put(idPessoa, url);
		}
		
		return mapa;
	}

	/**
	 * Retorna o {@link EnderecoURL} baseado na pessoa e na url
	 * 
	 * @param idPessoa
	 * @param url
	 * @return
	 */
	public EnderecoURL findByPessoaUrl(long idPessoa, String url, long idTipo){
		String hql = " SELECT e.id, e.dsUrl " +
					" FROM EnderecoURL e" +
					" WHERE e.pessoa.id = :idPessoa " +
					" AND UPPER(e.dsUrl) = :url " +
					" AND e.finalidadeEndereco.id = :idTipo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipo", idTipo);
		q.setParameter("url", url.trim().toUpperCase());
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			EnderecoURL e = new EnderecoURL();
			
			e.setId((Long)obj[i++]);
			e.setDsUrl((String)obj[i++]);
			
			return e;
		}
		
		return null;
	}

	/**
	 * Retorna o {@link EnderecoURL} do tipo Referencia Programa coma a descrição informada
	 * @param idPessoa
	 * @param dsUrl
	 * @return
	 */
	public EnderecoURL findReferenciaPrograma(long idPessoa, String dsUrl) {
		return findByPessoaUrl(idPessoa, dsUrl, TipoFinalidadeEndereco.REFERENCIA_PROGRAMA);
	}
}
