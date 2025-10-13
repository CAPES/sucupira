package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * Responsável realizar as consultas que diz respeito aos tipos de produção
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoProducaoDao extends GenericDao{
	
	/**
	 * Verifica se já existe um tipo de produção com o mesmo nome.
	 * 
	 * @return
	 */
	public boolean existeTipoProducao(long idTipo, String nome){
		try {
			String hql = "SELECT COUNT(tipo.id) " +
					"FROM TipoProducao tipo " +
					"WHERE tipo.nome = :nome ";
			
			if(idTipo > 0)
				hql += "AND tipo.id != :idTipo";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("nome", nome.toUpperCase());
			
			if(idTipo > 0)
				q.setParameter("idTipo", idTipo);
			
			Long tipos = (Long)q.getSingleResult();
			
			if(tipos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar todos os {@link TipoProducao} ativos
	 * 
	 * @return
	 */
	public List<TipoProducao> findAtivos(){
		String hql = "SELECT tipo " +
				"FROM TipoProducao tipo " +
				"WHERE tipo.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<TipoProducao> tipos = q.getResultList();
		
		return tipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link TipoProducao} ativos
	 * 
	 * @return
	 */
	public List<TipoProducao> findAtivosProjetado(){
		String hql = "SELECT tipo.id, tipo.nome " +
				" FROM TipoProducao tipo " +
				" WHERE tipo.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);

		List<TipoProducao> tipos = new ArrayList<TipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			TipoProducao tipo = new TipoProducao();
			tipo.setId((Long)obj[i++]);
			tipo.setNome((String)obj[i++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link TipoProducao} ativos que estejam associados a 
	 * algum formulário
	 * 
	 * @return
	 */
	public List<TipoProducao> findAtivosFormulariosParaCadastroDeProdIntelectual(){
		String hql = "SELECT DISTINCT(tipo) " +
				"FROM FormularioProducao formulario " +
				"JOIN formulario.tipo tipo " +
				"WHERE formulario.dataFim IS NULL AND tipo.dataFim IS NULL AND tipo.id != " + TipoProducao.TRABALHO_CONCLUSAO +
				"ORDER BY tipo.nome";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<TipoProducao> tipos = q.getResultList();
		
		return tipos;
	}
	
	/**
	 * Recupera os {@link TipoProducao} que diz respeito apenas às produções intelectuais
	 * 
	 * @return
	 */
	public List<TipoProducao> findTiposProducoes(){
		String sql = "SELECT tipo.id_tp_producao, tipo.nm_tp_producao, " +
				"subTipo.id_tp_subtp_producao, subTipo.nm_tp_subtp_producao " +
				"FROM ppg_online.tp_producao tipo " +
				"JOIN ppg_online.tp_subtp_producao subTipo " +
				"	on tipo.id_tp_producao = subTipo.id_tp_producao " +
				"WHERE tipo.id_tp_producao != :tipoProducao " +
				"ORDER BY tipo.nm_tp_producao, subTipo.nm_tp_subtp_producao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoProducao", TipoProducao.TRABALHO_CONCLUSAO);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TipoProducao> tipos = new ArrayList<TipoProducao>();
		for(int i = 0; i < lista.size(); i++){
			TipoProducao tipo = new TipoProducao();
			tipo.setSubTipos(new ArrayList<SubtipoProducao>());
			
			SubtipoProducao subTipo = new SubtipoProducao();
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			tipo.setId(((BigDecimal)obj[j++]).longValue());
			tipo.setNome((String)obj[j++]);
			
			subTipo.setId(((BigDecimal)obj[j++]).longValue());
			subTipo.setNome((String)obj[j++]);
			
			if(!tipos.contains(tipo))
				tipos.add(tipo);
			
			tipos.get(tipos.indexOf(tipo)).getSubTipos().add(subTipo);
		}
		
		return tipos;
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção do qualis.
	 * 
	 * @return
	 */
	public List<TipoProducao> findTiposQualis(){
		String hql = "SELECT tipo.id, tipo.nome " +
				"FROM TipoProducao tipo " +
				"WHERE tipo.id IN (:artistico, :periodico) " +
				"ORDER BY tipo.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("artistico", TipoProducao.ARTISTICA);
		q.setParameter("periodico", TipoProducao.BIBLIOGRAFICA);

		List<TipoProducao> tipos = new ArrayList<TipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			TipoProducao tipo = new TipoProducao();
			tipo.setId((Long)obj[i++]);
			tipo.setNome((String)obj[i++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
}