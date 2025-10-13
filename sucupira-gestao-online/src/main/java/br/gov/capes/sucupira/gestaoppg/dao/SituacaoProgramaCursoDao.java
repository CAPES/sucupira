package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.Collection;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * DAO responsável por realizar consultas referentes a situação programa curso
 * 
 * @author Igor Linnik
 *
 */
@Named
public class SituacaoProgramaCursoDao extends GenericDao {	
	
	/**
	 * Método responsável por retornar o histórico da {@link SituacaoCurso}
	 * 
	 * @param idCurso
	 * @return
	 */
	public Collection<SituacaoCurso> buscarHistoricoSituacaoCurso(long idCurso) {		
		StringBuilder hql = new StringBuilder(	" select distinct sit " +
												" from  SituacaoCurso sit " +																						
												" inner join sit.curso c" +
												" where c.id = :idCurso " );		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idCurso", idCurso);		
		return q.getResultList();
	}
	
	/**
	 * Método responsável por retornar a quantidade de Situação do Programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public int getQtdSituacaoPrograma(long idPrograma) {
		
		StringBuilder hql = new StringBuilder(	" select count (sit.id) " +
												" from  SituacaoPrograma sit " +																						
												" inner join sit.programa prog " +
												" where prog.id = :idPrograma " );		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idPrograma", idPrograma);
		
		int total = (int) q.getSingleResult();
		
		return total;
	}
	
	/**
	 * Método responsável por retornar a {@link SituacaoPrograma}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public SituacaoPrograma findSituacaoAtualPrograma(long idPrograma){
		String hql = " SELECT situacao " +
					 " FROM Programa programa " +
					 " JOIN programa.situacaoPrograma situacao " +
					 " WHERE programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idPrograma", idPrograma);
		
		SituacaoPrograma situacaoPrograma = (SituacaoPrograma) q.getSingleResult();
		
		return situacaoPrograma;
	}
	
	public SituacaoPrograma findSituacaoProgramaByAno(long idPrograma, int ano) {
		String hql = " SELECT sit.ID_PROGRAMA_SITUACAO, " +
				" 		sit.ID_TP_SITUACAO_PROGRAMA, " +
				"       tp.nm_tipo_situacao, " +
				"       sit.dt_situacao_programa " +
				"    FROM PPG_GESTAO.PROGRAMA_SITUACAO  sit " +
				"    JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tp " +
				"    ON tp.ID_TP_SITUACAO_CURSO_PROGRAMA = sit.ID_TP_SITUACAO_PROGRAMA " + 
				"    WHERE sit.ID_PROGRAMA = :idPrograma " + 
				"    AND sit.dt_situacao_programa = ( " + 
				"    	select  max(dt_situacao_programa) as dt_situacao_programa " + 
				"       from PPG_GESTAO.PROGRAMA_SITUACAO  " + 
				"       where extract(year from dt_situacao_programa) <= :ano  " + 
				"       and ID_PROGRAMA = :idPrograma " + 
				"       group by id_programa) ";
		
		Query q = getEntityManager().createNativeQuery(hql);		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		List<Object[]> result = q.getResultList();
		SituacaoPrograma situacaoPrograma = null;
		
		for(Object[] obj : result) {
			int i =0;
			situacaoPrograma = new SituacaoPrograma();
			situacaoPrograma.setId(parseLong(obj[i++]));
			situacaoPrograma.setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			situacaoPrograma.getTipoSituacao().setDenominacao(parseString(obj[i++]));
			situacaoPrograma.setDataAlteracaoSituacao(parseDate(obj[i++]));
		}
		
		return situacaoPrograma;
	}

}
