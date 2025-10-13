package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;

/**
 * DAO responsável por realizar consultas referentes a disciplina área de concentração
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class DisciplinaAreaConcentracaoDao extends GenericDao {

	/**
	 * Responsável por recuperar todas as áreas de concentração de uma disciplina
	 * 
	 * @param idDisciplina
	 * @return
	 */
	public List<DisciplinaAreaConcentracao> findByDisciplina(long idDisciplina){
		String hql = "SELECT a " +
				"FROM DisciplinaAreaConcentracao a " +
				"WHERE a.disciplina.id = :idDisciplina";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDisciplina", idDisciplina);
		
		@SuppressWarnings("unchecked")
		List<DisciplinaAreaConcentracao> areas = q.getResultList();
		
		return areas;
	}
	
	/**
	 * Retorna a entidade de forma projetada baseada na disciplina
	 * 
	 * @param idDisciplina
	 * @return
	 */
	public List<DisciplinaAreaConcentracao> findProjetadoByDisciplinaArea(long idDisciplina, long idArea){
		String hql = 	" SELECT DISTINCT da.id, " +
						" disciplina.id, disciplina.numero, disciplina.nome, disciplina.creditos, disciplina.sigla, " +
						" disciplina.dataInclusao, disciplina.dataExclusao, " +
						" area.id, area.nome, area.dataInclusao, area.dataExclusao " +
						" FROM DisciplinaAreaConcentracao da " +
						" JOIN da.disciplina disciplina " +
						" JOIN da.areaConcentracaoPrograma area " +
						" WHERE 1=1 ";
		
		if(idDisciplina > 0)
			hql += " AND da.disciplina.id = :idDisciplina ";
		if(idArea > 0)
			hql += " AND da.areaConcentracaoPrograma.id = :idArea ";
		
		hql += " ORDER BY disciplina.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		if(idDisciplina > 0)
			q.setParameter("idDisciplina", idDisciplina);
		if(idArea > 0)
			q.setParameter("idArea", idArea);
		
		List<DisciplinaAreaConcentracao> areas = new ArrayList<DisciplinaAreaConcentracao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DisciplinaAreaConcentracao dac = new DisciplinaAreaConcentracao();
			dac.setId((Long)obj[i++]);
			
			dac.setDisciplina(new Disciplina((Long)obj[i++]));
			dac.getDisciplina().setNumero((String)obj[i++]);
			dac.getDisciplina().setNome((String)obj[i++]);
			dac.getDisciplina().setCreditos((Integer)obj[i++]);
			dac.getDisciplina().setSigla((String)obj[i++]);
			dac.getDisciplina().setDataInclusao((Date)obj[i++]);
			dac.getDisciplina().setDataExclusao((Date)obj[i++]);
			
			dac.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma((Long)obj[i++]));
			dac.getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			dac.getAreaConcentracaoPrograma().setDataInclusao((Date)obj[i++]);
			dac.getAreaConcentracaoPrograma().setDataExclusao((Date)obj[i++]);
			
			areas.add(dac);
		}
		
		return areas;
	}

	/**
	 * Responsável por retornar uma lista de Área de Concentração baseado nas disciplinas
	 * 
	 * @param disciplinas
	 * @return
	 */
	public HashMap<Long, List<DisciplinaAreaConcentracao>> findByDisciplinas(List<Disciplina> disciplinas) {
		String hql = 	" SELECT disciplina.id, areaConcentracaoPrograma.nome " +
						" FROM DisciplinaAreaConcentracao da " +
						" JOIN da.disciplina disciplina " +
						" JOIN da.areaConcentracaoPrograma areaConcentracaoPrograma " +
						" WHERE " + SQLUtil.gerarStringInPersistDB("disciplina.id" , disciplinas) ;

		Query q = getEntityManager().createQuery(hql);
		
		HashMap<Long, List<DisciplinaAreaConcentracao>> map = new HashMap<Long, List<DisciplinaAreaConcentracao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idDisciplina = (Long)obj[i++];
			
			DisciplinaAreaConcentracao da = new DisciplinaAreaConcentracao();
			da.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			da.getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			
			if(!map.containsKey(idDisciplina))
				map.put(idDisciplina, new ArrayList<DisciplinaAreaConcentracao>());
			
			map.get(idDisciplina).add(da);
		}
		
		return map;
	}


/**
 * Responsável por retornar uma lista de Área de Concentração baseado nas disciplinas
 * 
 * @param disciplinas
 * @return
 */
public HashMap<Long, List<DisciplinaAreaConcentracao>> findByAreasDisciplinas(List<Disciplina> disciplinas) {
	String sql = " SELECT DISTINCT disciplina.ID_DISCIPLINA , "
			   + " disAreaConc.ID_AREA_CONCENTRACAO_PROGRAMA AS ID_AREA_CONCENTRACAO, "
			   + " areaConcDisc.NM_AREA_CONCENTRACAO_PROGRAMA AS NM_AREA_CONCENTRACAO,"
			   + " areaConcDisc.DH_INICIO "
			   + " FROM PPG_ONLINE.DISCIPLINA disciplina "
			   + " JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = disciplina.ID_PROGRAMA "
			   + " JOIN PPG_ONLINE.DISCIPLINA_AREA_CONCEN disAreaConc ON disAreaConc.ID_DISCIPLINA = disciplina.ID_DISCIPLINA "
			   + " AND disAreaConc.ID_PROGRAMA = disciplina.ID_PROGRAMA "
			   + " JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA areaConcDisc ON "
			   + " areaConcDisc.ID_AREA_CONCENTRACAO_PROGRAMA = disAreaConc.ID_AREA_CONCENTRACAO_PROGRAMA "
			   + " AND areaConcDisc.ID_PROGRAMA = disAreaConc.ID_PROGRAMA  " 
			   + " WHERE " + SQLUtil.gerarStringInPersistDB("disciplina.ID_DISCIPLINA" , disciplinas) ;

	
	Query q = getEntityManager().createNativeQuery(sql);
	
	HashMap<Long, List<DisciplinaAreaConcentracao>> map = new HashMap<Long, List<DisciplinaAreaConcentracao>>();
	
	@SuppressWarnings("unchecked")
	List<Object[]> lista = q.getResultList();
	for(Object[] obj : lista){
		int i = 0;
		
		long idDisciplina = ((BigDecimal) obj[i++]).longValue();
		
		DisciplinaAreaConcentracao da = new DisciplinaAreaConcentracao();
		da.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
		da.getAreaConcentracaoPrograma().setId(((BigDecimal) obj[i++]).longValue());
		da.getAreaConcentracaoPrograma().setNome((String)obj[i++]);
		da.getAreaConcentracaoPrograma().setDataInclusao(parseDate(obj[i++]));
	
		if(!map.containsKey(idDisciplina))
			map.put(idDisciplina, new ArrayList<DisciplinaAreaConcentracao>());
		
		map.get(idDisciplina).add(da);
	}
	
	return map;
}
}
