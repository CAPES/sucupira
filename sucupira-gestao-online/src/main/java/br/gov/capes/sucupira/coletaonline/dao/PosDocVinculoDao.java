package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class PosDocVinculoDao extends GenericDao {
	
	/**
	 * Busca o último vinculo de um Pós-Doc
	 * @param posDoc
	 * @return
	 */
	public PosDocVinculo findVinculoAtual(long idPosDoc){
		
		String hql = " SELECT vinculo " +
					 " FROM PosDocVinculo vinculo " +
					 " WHERE vinculo.posDoc.id = :idPosDoc " +
					 " ORDER BY vinculo.dataFim DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPosDoc", idPosDoc);
		
		for (Object vinculo : q.getResultList())
			return (PosDocVinculo) vinculo;
		
		return null;		
	}
	
	/**
	 * Retorna todos os vínculos do Pós-Doc no programa
	 * @param posDoc
	 * @return
	 */
	public List<PosDocVinculo> findVinculos(long idPosDoc){
		
		String hql = " SELECT vinculo " +
					 " FROM PosDocVinculo vinculo " +
					 " WHERE vinculo.posDoc.id = :idPosDoc " +
					 " ORDER BY vinculo.dataFim DESC, vinculo.dataInicio DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPosDoc", idPosDoc);
		
		return q.getResultList();
	}
	
	public Map<Long, List<PosDocVinculo>> findVinculosByPosDoc(List<Long> idsPosDoc, int ano){
		
		String hql = " SELECT vinculo " +
				 " FROM PosDocVinculo vinculo " +
				 " JOIN vinculo.posDoc posDoc " +
				 " WHERE " + SQLUtil.gerarStringIn("posDoc.id", idsPosDoc);
				 
		
		if (ano > 0) {
			hql += 	" AND year(vinculo.dataInicio) <= :ano " +
					" AND (vinculo.dataFim is null OR year(vinculo.dataFim) >= :ano)";
		}
		
		hql +=	" ORDER BY vinculo.dataInicio ASC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if (ano > 0)
			q.setParameter("ano", ano);
    	
    	List<PosDocVinculo> vinculos = q.getResultList();
    	Map<Long, List<PosDocVinculo>> mapa = new HashMap<Long, List<PosDocVinculo>>();
        for (PosDocVinculo vinculo : vinculos){
        	
        	if (!mapa.containsKey(vinculo.getPosDoc().getId()))
        		mapa.put(vinculo.getPosDoc().getId(), new ArrayList<PosDocVinculo>());
        	
        	mapa.get(vinculo.getPosDoc().getId()).add(vinculo);
        }
        
		return mapa;
	}
	
    public List<Pair<Date, Date>> findDatasNoPrograma(long idPosDoc) {
        List<PosDocVinculo> vinculos = findVinculos(idPosDoc);

        List<Pair<Date, Date>> datas = new ArrayList<>();
        for (PosDocVinculo vinculo : vinculos)
            datas.add(new Pair<>(vinculo.getDataInicio(), vinculo.getDataFim()));
        
        return datas;
    }
    
    /**
     * Busca todos os vínculos de uma pessoa em um programa
     * @param idPessoa
     * @param idPrograma
     * @return
     */
    public List<Pair<Date, Date>> findByProgramaPessoa(long idPessoa, long idPrograma) {
    	
    	String hql = " SELECT vinculo " +
    				 " FROM PosDocVinculo vinculo " +
    				 " JOIN vinculo.posDoc posDoc " +
    				 " JOIN posDoc.relacionamentoPessoa rel " +
    				 " JOIN rel.subPapel papel " +
    				 " JOIN papel.pessoa pessoa " +
    				 " WHERE pessoa.id = :idPessoa " +
    				 " AND posDoc.programa.id = :idPrograma ";
    	
    	Query q = getEntityManager().createQuery(hql);
    	q.setParameter("idPessoa", idPessoa);
    	q.setParameter("idPrograma", idPrograma);
    	
    	List<PosDocVinculo> vinculos = q.getResultList();

        List<Pair<Date, Date>> datas = new ArrayList<>();
        for (PosDocVinculo vinculo : vinculos){
        	datas.add(new Pair<>(vinculo.getDataInicio(), vinculo.getDataFim()));
        }
        
        return datas;
    }

}
