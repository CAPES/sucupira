package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * DAO responsável por realizar consultas dos conteúdos existentes na proposta do programa
 * 
 * @author Jusabe Samuel
 *
 */
public class ConteudoMetadadoDao extends GenericDao {

	/**
	 * Retorna os {@link ConteudoMetadado} ativos baseado no programa e nos {@link DetalheMetadadoPrograma}
	 * 
	 * @param detalhes
	 * @param idPrograma
	 * @return
	 */
	public List<ConteudoMetadado> findAllAtivosByDetalhesProgProjetado(List<DetalheMetadadoPrograma>  detalhes, long idPrograma){
		List<ConteudoMetadado> conteudos = new ArrayList<ConteudoMetadado>();
		
		HashMap<Long,List<ConteudoMetadado>> map = findByDetalhesProgramaMap(detalhes, idPrograma);
		if(!map.isEmpty())
			for(List<ConteudoMetadado> c : map.values())
				conteudos.addAll(c);
		
		return conteudos;
	}
	
	public HashMap<Long, List<ConteudoMetadado>> findByDetalhesProgramaMap(List<DetalheMetadadoPrograma>  detalhes, long idPrograma){
		String hql = 	" SELECT DISTINCT c.id, c.programa.id, c.vlConteudoMetadado, c.detalheMetadado.id, c.dhInicio " +
						" FROM ConteudoMetadado c " +
						" WHERE c.dhFim IS NULL " +
						" AND " + SQLUtil.gerarStringInPersistDB("c.detalheMetadado.id", detalhes);
		
		if(idPrograma > 0)
			hql += " AND c.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		HashMap<Long, List<ConteudoMetadado>> map = new HashMap<Long, List<ConteudoMetadado>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ConteudoMetadado c = new ConteudoMetadado();
			c.setDetalheMetadado(new DetalheMetadadoPrograma());
			c.setPrograma(new Programa());
			
			c.setId((Long)obj[i++]);
			c.getPrograma().setId((Long)obj[i++]);
			c.setVlConteudoMetadado((String)obj[i++]);
			c.getDetalheMetadado().setId((Long)obj[i++]);
			c.setDhInicio((Date)obj[i++]);
			
			if(!map.containsKey(c.getDetalheMetadado().getId()))
				map.put(c.getDetalheMetadado().getId(), new ArrayList<ConteudoMetadado>());
			
			map.get(c.getDetalheMetadado().getId()).add(c);
		}
		
		return map;
	}




    public Long findQuantidadeRespostasPreenchidas(List<DetalheMetadadoPrograma>  detalhes, long idPrograma){
        String hql = 	" SELECT count ( DISTINCT c.id)  " +
                " FROM ConteudoMetadado c " +
                " WHERE c.dhFim IS NULL " +
                " and c.vlConteudoMetadado is not null  and   LENGTH(trim(c.vlConteudoMetadado)) > 0  " +
                " AND " + SQLUtil.gerarStringInPersistDB("c.detalheMetadado.id", detalhes);

        if(idPrograma > 0)
            hql += " AND c.programa.id = :idPrograma ";

        Query q = getEntityManager().createQuery(hql);
        if(idPrograma > 0)
            q.setParameter("idPrograma", idPrograma);

        Long quant =  (Long)q.getSingleResult();
        return quant;
    }



	public Map<FormularioMetadadoPrograma, List<ConteudoMetadado>> findByFormularioPrograma(List<Long> formularios, long idPrograma){
		String hql = 	" SELECT c.detalheMetadado.metadadoPrograma.formulario.id, c.detalheMetadado.metadadoPrograma.formulario.anoBase, c " +
						" FROM ConteudoMetadado c " +
						" WHERE c.dhFim IS NULL " +
						" AND " + SQLUtil.gerarStringIn("c.detalheMetadado.metadadoPrograma.formulario.id", formularios)+
						" AND c.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<FormularioMetadadoPrograma, List<ConteudoMetadado>> map = new HashMap<FormularioMetadadoPrograma, List<ConteudoMetadado>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			FormularioMetadadoPrograma formulario = new FormularioMetadadoPrograma();
			formulario.setId(parseLong(obj[i++]));
			formulario.setAnoBase(parseInteger(obj[i++]));
			
			if(!map.containsKey(formulario))
				map.put(formulario, new ArrayList<ConteudoMetadado>());
			
			map.get(formulario).add((ConteudoMetadado) obj[i++]);
		}
		
		return map;
	}
	
}
