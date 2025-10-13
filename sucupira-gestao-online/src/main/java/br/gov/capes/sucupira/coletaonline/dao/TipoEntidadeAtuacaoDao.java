package br.gov.capes.sucupira.coletaonline.dao;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;

/**
 * DAO responsável por realizar consultas no que diz respeito ao tipo de Entidade de atuação
 * 
 * @author Rafael Amorim
 *
 */
@Named
public class TipoEntidadeAtuacaoDao extends GenericDao {

	/** 
	 * Verifica se ja existe uma entidade com esse nome
	 * 
	 * @param nmTipoEntidade
	 * @return
	 */
	public boolean existeEntidadePorNome(String nmTipoEntidade){
		String hql = "SELECT COUNT(tipoEntidade.id) " +
					" FROM TipoEntidadeAtuacao tipoEntidade " +
					" WHERE lower(tipoEntidade.nmTipoEntidade) = :nmTipoEntidade";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nmTipoEntidade", nmTipoEntidade);
		
		Long result = (Long) q.getSingleResult();
		
		return (result > 0);
	}
	
	/**
	 * Verifica se o tipo de entidade de atuação está em uso por Atividade Atuação
	 *  
	 * @param idTipoChamado
	 * @return
	 */
	public boolean existeReferencia(Long idTipoEntidade){
		String hql = " SELECT COUNT(atividade.id) " +
					 " FROM AtividadeAtuacao atividade " +
					 " WHERE atividade.tipoEntidadeAtuacao.id = :idTipoEntidade ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idTipoEntidade", idTipoEntidade);
		
		Long result = (Long) q.getSingleResult();
		
		return (result > 0);
	}
	
}
