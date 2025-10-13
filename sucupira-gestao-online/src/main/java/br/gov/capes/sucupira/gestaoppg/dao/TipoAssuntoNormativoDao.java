package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;

/**
 * DAO responsável por realizar consultas referentes ao {@link TipoAssuntoNormativo} 
 * @author Jusabe Samuel
 */
public class TipoAssuntoNormativoDao extends GenericDao {

	/**
	 * Método responsável por consultar o {@link TipoAssuntoNormativo}
	 * @param nome
	 * @param somenteAtivos
	 * @return
	 */
	public List<TipoAssuntoNormativo> findGeral(String nome, boolean somenteAtivos) {
		
		String hql = " SELECT assunto.id, assunto.nome, assunto.descricao, assunto.inAtivo " +
					 " FROM TipoAssuntoNormativo assunto " +
					 " WHERE 1=1 ";

		if(isNotEmpty(nome)){
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("assunto.nome", ":nome");
		}
		if(somenteAtivos){
			hql += " AND assunto.inAtivo = :inAtivo "; 
		}
		
		hql += " ORDER BY assunto.nome ";
			
		Query q = getEntityManager().createQuery(hql);
		
		if(isNotEmpty(nome)){
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		}
		if(somenteAtivos){
			q.setParameter("inAtivo", Boolean.TRUE);
		}
		
		List<TipoAssuntoNormativo> tipos = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			tipos.add(
					new TipoAssuntoNormativo(parseLong(obj[0]), parseString(obj[1]), parseString(obj[2]), parseBoolean(obj[3]))
			);
		}
		
		return tipos;
	}
	
}
