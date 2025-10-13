package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Classe Dao responsável em centralizar as consultas de propostas no que diz respeito as Linhas de Pesquisa
 * 
 * @author Thiago Adelino
 *
 */
public class PropostaLinhaPesquisaDao extends GenericDao{

	/**
	 * Método que retorna as Linhas de Pesquisa associadas com a proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<PropostaLinhaPesquisa> findLinhasPesquisaByProposta(long idProposta){
		
		String hql = "SELECT plp.id, " +
					 " plp.nome, "+
					 " plp.descricao, "+
					 " plp.propostaPrograma.id," +
					 " plp.dsUsuarioUltimaAlteracao, " +
					 " plp.dhUltimaAlteracao, " +
					 " area.id, " +
					 " area.nome, " +
					 " area.descricao, " +
					 " area.propostaPrograma.id, " +
					 " area.dsUsuarioUltimaAlteracao, " +
					 " area.dhUltimaAlteracao " +
					 " FROM PropostaLinhaPesquisa plp JOIN plp.areaConcentracao area "+
					 " WHERE plp.propostaPrograma.id = :idProposta";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		
		List<PropostaLinhaPesquisa> linhas = new ArrayList<PropostaLinhaPesquisa>();
		
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			PropostaLinhaPesquisa linha = new PropostaLinhaPesquisa();
			linha.setId((Long)obj[i++]);
			linha.setNome((String)obj[i++]);
			linha.setDescricao((String)obj[i++]);
			linha.setPropostaPrograma(new PropostaPrograma());
			linha.getPropostaPrograma().setId((Long)obj[i++]);
			linha.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			linha.setDhUltimaAlteracao((Date)obj[i++]);
			
			PropostaAreaConcentracao area = new PropostaAreaConcentracao();
			area.setId((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			area.setDescricao((String)obj[i++]);
			area.setPropostaPrograma(new PropostaPrograma());
			area.getPropostaPrograma().setId((Long)obj[i++]);
			area.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			area.setDhUltimaAlteracao((Date)obj[i++]);
			
			linha.setAreaConcentracao(area);
			linhas.add(linha);
		}
		
		if(linhas.isEmpty())
			return null;
		
		return linhas;
	}
	
}
