package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaAreaConhecimento;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ProgramaAreaConhecimentoDao extends GenericDao{
	
	/**
	 * Retorna um {@link ProgramaAreaConhecimento} ativo baseada no programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	
	public ProgramaAreaConhecimento findProgAreaConhecAtivoByPrograma(long idPrograma){
		String hql = 	" SELECT pac.id, pac.dataInicio, pac.dataFim, " +
						" programa.id, programa.nome, " +
						" area.id, area.nome " +
						" FROM ProgramaAreaConhecimento pac " +
						" JOIN pac.programa programa " +
						" JOIN pac.areaConhecimento area " +
						" WHERE programa.id = :idPrograma " +
						" AND pac.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaAreaConhecimento pac = new ProgramaAreaConhecimento();
			pac.setPrograma(new Programa());
			pac.setAreaConhecimento(new AreaConhecimento());
			
			pac.setId((Long)obj[i++]);
			pac.setDataInicio((Date)obj[i++]);
			pac.setDataFim((Date)obj[i++]);
			
			pac.getPrograma().setId((Long)obj[i++]);
			pac.getPrograma().setNome((String)obj[i++]);
			
			pac.getAreaConhecimento().setId((Long)obj[i++]);
			pac.getAreaConhecimento().setNome((String)obj[i++]);
			
			return pac;
		}
		
		return null;
	}
	
	/**
	 * Retorna um {@link ProgramaAreaConhecimento} baseado no programa de 
	 * Área de Conhecimento
	 * 
	 * @param idPrograma
	 * @param idAreaConhecimento
	 * @return
	 */
	public ProgramaAreaConhecimento findProgAreaConhecByProgramaArea(long idPrograma, long idAreaConhecimento){
		String hql = 	" SELECT pac.id, pac.dataInicio, pac.dataFim, " +
						" programa.id, programa.nome, " +
						" area.id, area.nome " +
						" FROM ProgramaAreaConhecimento pac " +
						" JOIN pac.programa programa " +
						" JOIN pac.areaConhecimento area " +
						" WHERE programa.id = :idPrograma " +
						" AND area.id = :idAreaConhecimento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaAreaConhecimento pac = new ProgramaAreaConhecimento();
			pac.setPrograma(new Programa());
			pac.setAreaConhecimento(new AreaConhecimento());
			
			pac.setId((Long)obj[i++]);
			pac.setDataInicio((Date)obj[i++]);
			pac.setDataFim((Date)obj[i++]);
			
			pac.getPrograma().setId((Long)obj[i++]);
			pac.getPrograma().setNome((String)obj[i++]);
			
			pac.getAreaConhecimento().setId((Long)obj[i++]);
			pac.getAreaConhecimento().setNome((String)obj[i++]);
			
			return pac;
		}
		
		return null;
	}
	
}