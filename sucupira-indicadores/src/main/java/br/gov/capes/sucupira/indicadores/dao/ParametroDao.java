package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dominio.ParametroInd;
import br.gov.capes.sucupira.indicadores.dominio.TipoParametro;

/** 
 * Dao responsável pelas consultas relacionadas aos parâmetros dos indicadores
 * 
 * @author Rafael Amorim
 *
 */

public class ParametroDao extends GenericDao {
	
	/**
	 * Consulta que busca os parâmetros pelos seus atributos
	 * @param nome
	 * @param url
	 * @return
	 */
	public List<ParametroInd> findGeral(String nome, String url){
		
		String sql = " SELECT p.ID_PARAMETRO_URL_INDICADOR, p.nm_parametro, p.nm_parametro_url, p.id_tipo_parametro " +
					 " FROM PPG_PAINEL_INDICADORES.PARAMETRO_URL_INDICADOR p " +
					 " WHERE p.in_ativo = 1";
		
		if (!ValidatorUtil.isEmpty(nome))
			sql += " AND UPPER(p.nm_parametro) LIKE :nome ";
					
		if (!ValidatorUtil.isEmpty(url))
			sql += " AND UPPER(p.nm_parametro_url) LIKE :url ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (!ValidatorUtil.isEmpty(nome))
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		if (!ValidatorUtil.isEmpty(url))
			q.setParameter("url", "%"+url.toUpperCase()+"%");
		
		List<Object[]> lista = q.getResultList();
		List<ParametroInd> parametros = new ArrayList<ParametroInd>();
		
		for (Object[] obj : lista){
			
			ParametroInd p = new ParametroInd();
			int i = 0;
			
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setNome((String) obj[i++]);
			p.setUrl((String) obj[i++]);
			p.setTipoParametro(new TipoParametro(((BigDecimal) obj[i++]).longValue()));
			
			parametros.add(p);
			
		}
		
		return parametros;
	}
	
	/**
	 * Verifica se o parâmetro está sendo usado
	 * @param id
	 * @return
	 */
	public boolean isParametroEmUso(Long id){
		
		String sql = " SELECT indPar.ID_PARAMETRO_URL_INDICADOR " +
					 " FROM PPG_PAINEL_INDICADORES.INDICADOR_PARAMETRO indPar " +
					 " JOIN PPG_PAINEL_INDICADORES.INDICADOR indicador ON indPar.ID_INDICADOR = indicador.ID_INDICADOR " +
					 " WHERE indicador.IN_ATIVO = :ativo and indPar.ID_PARAMETRO_URL_INDICADOR = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("id", id);
		
		return !q.getResultList().isEmpty();
	}
	
	public List<TipoParametro> findAllTipos(){
		
		String sql = " select ID_TIPO_PARAMETRO, NM_TIPO_PARAMETRO from PPG_PAINEL_INDICADORES.TIPO_PARAMETRO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<TipoParametro> tipos = new ArrayList<TipoParametro>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			TipoParametro tipo = new TipoParametro();
			
			tipo.setId(((BigDecimal) obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			
			tipos.add(tipo);
			
		}
		
		return tipos;
		
	}
	
	public boolean existeParametroByNomeNomeUrl(String nome, String url){
		
		String sql = " SELECT ID_PARAMETRO_URL_INDICADOR " +
					 " FROM PPG_PAINEL_INDICADORES.PARAMETRO_URL_INDICADOR " +
					 " WHERE in_ativo = :true " +
					 " AND (UPPER(nm_parametro) LIKE :nome " +
					 " OR UPPER(nm_parametro_url) LIKE :url) ";
					 
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("true", Boolean.TRUE);
		q.setParameter("nome", nome.toUpperCase());
		q.setParameter("url", url.toUpperCase());
		
		return !q.getResultList().isEmpty();
		
	}

	public boolean existeParametroByNomeNomeUrlId(Long id, String nome, String url){

		String sql = " SELECT ID_PARAMETRO_URL_INDICADOR " +
				" FROM PPG_PAINEL_INDICADORES.PARAMETRO_URL_INDICADOR " +
				" WHERE (UPPER(nm_parametro) LIKE :nome " +
				" OR UPPER(nm_parametro_url) LIKE :url) " +
				" AND ID_PARAMETRO_URL_INDICADOR <> :id ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("nome", nome.toUpperCase());
		q.setParameter("url", url.toUpperCase());
		q.setParameter("id", id);

		return !q.getResultList().isEmpty();

	}

}
