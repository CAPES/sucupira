package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dominio.CategoriaIndicador;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoIndicador;

/**
 * Responsável realizar as consultas que diz respeito aos indicadores.
 *
 * @author Thalisson Muriel
 *
 */
public class IndicadorDao extends GenericDao{
	
	/**
	 * Verifica se já existe um indicador cadastrado.
	 * 
	 * @param idIndicador
	 * @param nome
	 * @param idCategoria
	 * @return
	 */
	public boolean existeIndicador(long idIndicador, String nome, long idCategoria){
		try {
			String hql = "SELECT COUNT(i.id) " +
					"FROM Indicador i " +
					"WHERE UPPER(i.nome) = :nome " +
					"AND i.categoria.id = :idCategoria " +
					"AND i.ativo = :true ";
			
			if(idIndicador > 0)
				hql += "AND i.id != :idIndicador ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("nome", nome.toUpperCase());
			q.setParameter("idCategoria", idCategoria);
			q.setParameter("true", Boolean.TRUE);
			
			if(idIndicador > 0)
				q.setParameter("idIndicador", idIndicador);
			
			Long indicadores = (Long)q.getSingleResult();
			
			return indicadores > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por realizar uma consulta geral de indicadores.
	 * 
	 * @param nome
	 * @param idCategoria
	 * @return
	 */
	public List<Indicador> findGeral(String nome, Long idCategoria, long idTipo, List<Long> idsTiposSituacao){
		boolean whereNome = (nome != null && !nome.isEmpty());
		boolean whereCategoria = (idCategoria != null && idCategoria > 0);
		boolean whereTipo = ValidatorUtil.isNotEmpty(idTipo);		
				
		String sql = 
				" SELECT ind.ID_INDICADOR, ind.NM_INDICADOR, categoria.ID_CATEGORIA_INDICADOR, " +
				" categoria.NM_CATEGORIA_INDICADOR, tipo.ID_TIPO_SITUACAO_INDICADOR, tipo.NM_TIPO_SITUACAO " +
				" FROM PPG_PAINEL_INDICADORES.INDICADOR ind " +
				" INNER JOIN ( " +
				" 		SELECT  situacao.ID_INDICADOR as idIndicador, MAX(situacao.DH_CADASTRO) as dhSituacao " +
				" 		FROM PPG_PAINEL_INDICADORES.SITUACAO_INDICADOR situacao " +
				" 		GROUP BY situacao.ID_INDICADOR) " +
				"	ultimaSituacao ON ( ultimaSituacao.idIndicador = ind.ID_INDICADOR) " +
				" JOIN PPG_PAINEL_INDICADORES.SITUACAO_INDICADOR sit ON (ultimaSituacao.dhSituacao = sit.DH_CADASTRO) " +
				" INNER JOIN PPG_PAINEL_INDICADORES.TIPO_SITUACAO_INDICADOR tipo ON tipo.ID_TIPO_SITUACAO_INDICADOR = sit.ID_TIPO_SITUACAO_INDICADOR " +
				" INNER JOIN PPG_PAINEL_INDICADORES.CATEGORIA_INDICADOR categoria ON categoria.ID_CATEGORIA_INDICADOR = ind.ID_CATEGORIA_INDICADOR " +				
				" WHERE ind.in_ativo = 1 ";
					
		if(whereNome)
			sql += " AND UPPER(ind.nm_indicador) LIKE :nome ";
		
		if(whereCategoria)
			sql += " AND ind.id_categoria_indicador = :idCategoria ";
		
		if(whereTipo)			
			sql += " AND tipo.ID_TIPO_SITUACAO_INDICADOR = :idTipo ";
			
		if(idsTiposSituacao.size() > 0)
			sql += " AND " + SQLUtil.gerarStringIn("tipo.ID_TIPO_SITUACAO_INDICADOR", idsTiposSituacao);
					
		
		sql += " ORDER BY ind.nm_indicador, categoria.nm_categoria_indicador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereNome)
			q.setParameter("nome", "%"+nome.toUpperCase().trim()+"%");
		
		if(whereCategoria)
			q.setParameter("idCategoria", idCategoria);
				
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		List<Indicador> indicadores = new ArrayList<Indicador>();		
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj: lista){
			int i = 0;
			Indicador ind = new Indicador();
			CategoriaIndicador categoria = new CategoriaIndicador();
					
			ind.setId(((BigDecimal) obj[i++]).longValue());
			ind.setNome((String) obj[i++]);
			
			categoria.setId(((BigDecimal) obj[i++]).longValue());
			categoria.setNome((String) obj[i++]);			
			
			TipoSituacaoIndicador tipo = new TipoSituacaoIndicador(((BigDecimal) obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			
			ind.setCategoria(categoria);
			ind.setSituacaoAtual(new SituacaoIndicador());
			ind.getSituacaoAtual().setTipo(tipo);
			
			indicadores.add(ind);			
		}
		
		return indicadores;
	}
		
	
}