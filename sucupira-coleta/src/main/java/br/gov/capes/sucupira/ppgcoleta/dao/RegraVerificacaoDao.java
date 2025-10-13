package br.gov.capes.sucupira.ppgcoleta.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.BaseException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ErrorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;

/**
 * DAO que acessa os dados referentes a Regra de Verificação.
 * 
 * @author Jusabe Samuel
 *
 */
public class RegraVerificacaoDao extends GenericDao{

	/**
	 * Retorna todas as {@link RegraVerificacao} baseado no tipo e na situação
	 * 
	 * @param ativo
	 * @param tipoRegra
	 * @return
	 */
	public List<RegraVerificacao> findBySituacaoTipo(Boolean ativo, Character tipoRegra) {
		String hql = " SELECT regra " +
					 " FROM RegraVerificacao regra " +
					 " WHERE (1=1) ";
		
		if(ativo != null)
			 hql += " AND regra.inAtivo = :ativo ";
		
		if(tipoRegra != null)
			hql+= " AND regra.tipoRegra = :tipoRegra ";
		
		Query q = getEntityManager().createQuery(hql);
		if(ativo != null)
			q.setParameter("ativo", ativo);
		if(tipoRegra != null)
			q.setParameter("tipoRegra", tipoRegra);
		
		@SuppressWarnings("unchecked")
		List<RegraVerificacao> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Retorna todas as {@link RegraVerificacao} baseado no nome, tipo e na situação
	 * 
	 * @param nome
	 * @param ativo
	 * @param tipoRegra
	 * @param paginacao
	 * @return
	 */
	public List<RegraVerificacao> findByNomeSituacaoTipo(String nome, Boolean ativo, Character tipoRegra, PaginacaoListagem paginacao) {
		String select = " SELECT regra " ;
		String hql = " FROM RegraVerificacao regra " +
					 " WHERE (1=1) ";
		
		if(nome != null && !nome.equals(""))
			 hql += " AND UPPER(regra.nome) LIKE :nome ";
		
		if(ativo != null)
			 hql += " AND regra.inAtivo = :ativo ";
		
		if(tipoRegra != null)
			hql+= " AND regra.tipoRegra = :tipoRegra ";
		
		Query q = getEntityManager().createQuery(select+hql);
		if(nome != null && !nome.equals(""))
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		if(ativo != null)
			q.setParameter("ativo", ativo);
		if(tipoRegra != null)
			q.setParameter("tipoRegra", tipoRegra);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT regra.id)  " + hql);
			
			if(nome != null && !nome.equals(""))
				count.setParameter("nome", "%"+nome.toUpperCase()+"%");
			if(ativo != null)
				count.setParameter("ativo", ativo);
			if(tipoRegra != null)
				count.setParameter("tipoRegra", tipoRegra);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<RegraVerificacao> lista = q.getResultList();
		
		return lista;
	}

	/**
	 * Retorna a {@link RegraVerificacao} baseada no nome
	 * 
	 * @param nome
	 * @return
	 */
	public RegraVerificacao findByNome(String nome) {
		String hql = " SELECT regra.id " +
				 " FROM RegraVerificacao regra " +
				 " WHERE LOWER(regra.nome) = :nome ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		
		List<Long> lista = q.getResultList();
		for(Long id : lista){						
			RegraVerificacao r = new RegraVerificacao();
			r.setId(id);			
			return r;
		}		
		return null;
	}

	/**
	 * Executa a operação da {@link RegraVerificacao} e retorna o resultado do console
	 * 
	 * @param txOperacao
	 * @return
	 */
	@SuppressWarnings({ "finally", "unchecked" })
	public HashMap<Integer, String> executeOperacao(String txOperacao) {
		String erro = null;
		List<Object[]> lista = null;
		HashMap<Integer, String> retorno = new HashMap<Integer, String>();
		
		try {
			Query q = getEntityManager().createNativeQuery(txOperacao);
			
			lista = q.getResultList();
		} catch (Exception e) {
			
			erro = ErrorUtil.traceException(e, null,null);
		}finally{
			
			if(erro == null){
				retorno.put(RegraVerificacao.SUCESSO, "Consulta válida.");
				if((lista == null || lista.isEmpty()))
					retorno.put(RegraVerificacao.LISTA_VAZIA, "Operação: Consulta sem resultado.");
			}else{
				retorno.put(RegraVerificacao.ERRO, erro);
			}
			return retorno;
		}
	}
	
	/**
	 * Executa as operações no relatório de verificação das informações
	 * 
	 * @param txOperacao
	 * @param parametros
	 * @return
	 */
	public Boolean executeOperacaoRelatorio(String txOperacao, Map<String, String> parametroValor) throws BaseException{
		/** Seta os valores na consulta */
		if(parametroValor != null){
			for(Entry<String, String> e : parametroValor.entrySet()){
				txOperacao = txOperacao.replace(e.getKey(), e.getValue());
			}
		}
		
		try{
			Query q = getEntityManager().createNativeQuery(txOperacao);
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();

			return lista.isEmpty();
		}catch(Exception e){
			throw new BaseException(e);
		}
		
	}
	
}
