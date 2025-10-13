package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Classe Dao que centraliza as consultas relativas a Proposta de Area de Concentracao
 * 
 * @author Thiago Adelino
 *
 */
public class PropostaAreaConcentracaoDao extends GenericDao{

	/**
	 * Método que retorna as Linhas de Pesquisa associadas com a proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaAreaConcentracao> findAreasByProposta(long idProposta){
		
		String hql = "SELECT area.id, " +
					 " area.nome, " +
					 " area.descricao, " +
					 " area.propostaPrograma.id, " +
					 " area.dsUsuarioUltimaAlteracao, " +
					 " area.dhUltimaAlteracao " +
					 " FROM PropostaAreaConcentracao area "+
					 " WHERE area.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		List<PropostaAreaConcentracao> areas = new ArrayList<PropostaAreaConcentracao>();
		
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			
			PropostaAreaConcentracao area = new PropostaAreaConcentracao();
			area.setId((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			area.setDescricao((String)obj[i++]);
			area.setPropostaPrograma(new PropostaPrograma());
			area.getPropostaPrograma().setId((Long)obj[i++]);
			area.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			area.setDhUltimaAlteracao((Date)obj[i++]);
			areas.add(area);
		}
		
		if(areas.isEmpty())
			return null;
		
		return areas;
	}
}
