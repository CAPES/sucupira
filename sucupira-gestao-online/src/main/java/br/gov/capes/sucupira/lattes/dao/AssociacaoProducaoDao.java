package br.gov.capes.sucupira.lattes.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoProducao;

/**
 * Consultas utilizadas nos casos de uso de associação de produção e autor na importação do Lattes
 * 
 * @author Rafael Amorim
 *
 */
public class AssociacaoProducaoDao extends GenericDao{
	
	/**
	 * Recupera as associações de produções ativas da produção selecionad
	 * @param ano
	 * @param idTipo
	 * @param idSubtipo
	 * @param nome
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<AssociacaoProducao> findAssociacaoProducao(Integer ano, long idPrograma, long idTipo, long idSubtipo, String nome, boolean soAtivo){
		String hql = " SELECT a " +
				"FROM AssociacaoProducao a " +
				"JOIN a.historicoAtual h " +
				"WHERE a.ano = :ano " +
				"AND a.producao.programa.id = :idPrograma " + 
				"AND a.tipoProducaoLattes.id = :idTipo " +
				"AND a.subTipoProducaoLattes.id = :idSubTipo " +
				"AND UPPER(a.tituloProducaoLattes) = :nome ";
		
		if(soAtivo)
			hql += " AND h.ativo = :ativo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idTipo", idTipo);
		q.setParameter("idSubTipo", idSubtipo);
		q.setParameter("nome", nome.toUpperCase().trim());
		
		if(soAtivo)
			q.setParameter("ativo", Boolean.TRUE);
				
		return q.getResultList();
	}
	
	/**
	 * Recupera as associações de produções ativas que possuem os mesmos nomes de uma determinada lista.
	 * 
	 * @param nomeProducao
	 * @param idPrograma
	 * @param soAtivo
	 * @param noPrograma
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<AssociacaoProducao> findAssociacaoProducaoByNome(String nomeProducao, Long idPrograma, boolean soAtivo, boolean noPrograma){
		String hql = "SELECT a " +
				"FROM AssociacaoProducao a " +
				"JOIN a.historicoAtual h " +
				"JOIN a.producao p " +
				"WHERE UPPER(a.tituloProducaoLattes) = :nomeProducao ";
		
		if(soAtivo)
			hql += "AND h.ativo = :ativo ";
		
		if(noPrograma)
			hql += "AND p.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nomeProducao", nomeProducao.toUpperCase().trim());
		
		if(soAtivo)
			q.setParameter("ativo", Boolean.TRUE);
		
		if(noPrograma)
			q.setParameter("idPrograma", idPrograma);
				
		return q.getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public List<AssociacaoProducao> findByProducao(Long idProducao){
		String hql = "SELECT a " +
				"FROM AssociacaoProducao a " +
				"WHERE a.producao.id = :idProducao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
				
		return q.getResultList();
	}
	
}