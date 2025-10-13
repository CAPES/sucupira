package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * DAO responsável por realizar consultas referentes às áreas de concentração do programa
 * 
 * @author Igor Linnik
 *
 */
@Named
public class AreaConcentracaoProgramaDao extends GenericDao {

	/**
	 * Método responsável por recuperar uma área de concentração
	 * @param idAreaConcentracao
	 * @return
	 */
	public AreaConcentracaoPrograma findAreaConcentracao(long idAreaConcentracao){
		List<AreaConcentracaoPrograma> areas = findGeral(idAreaConcentracao, false, null, 0, false, null, 0, false);
		if(!areas.isEmpty()){
			return areas.get(0);
		}
		return null;	
	}
	
	/**
	 * Busca as {@link AreaConcentracaoPrograma} com base do nome exato
	 * @param nomeArea
	 * @param idPrograma
	 * @return
	 */
	public AreaConcentracaoPrograma findByNomeExato(String nomeArea, long idPrograma){
		List<AreaConcentracaoPrograma> areas = findGeral(0, true, nomeArea, idPrograma, false, null, 0, false);
		if(!areas.isEmpty()){
			return areas.get(0);
		}
		return null; 
	}
	
	/**
	 * Busca as {@link AreaConcentracaoPrograma} com base no {@link Programa}
	 * @param idPrograma
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findByPrograma(long idPrograma){
		return findGeral(idPrograma, 0);
	}
	
	/**
	 * Busca as {@link AreaConcentracaoPrograma} excluidas com base no {@link Programa}
	 * @param idPrograma
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findExcluidasByPrograma(long idPrograma){
		return findGeral(0, false, null, idPrograma, false, null, 0, true);
	}
	
	public List<AreaConcentracaoPrograma> findByProgramaCriadoAteDataAno(long idPrograma, Date data, int ano){
		return findGeral(0, false, null, idPrograma, true, data, ano, false);
	}
	
	/**
	 * Busca as {@link AreaConcentracaoPrograma} com base nos filtros informados
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findGeral(long idPrograma, int ano) {
		return findGeral(0, false, null, idPrograma, false, null, ano, false);
	}
	
	/**
	 * Busca as {@link AreaConcentracaoPrograma} com base nos filtros informados
	 * @param idAreaConcentracao
	 * @param considerarNomeAreaExato
	 * @param nomeArea
	 * @param idPrograma
	 * @param ano
	 * @param somenteExcluidos
	 * @return
	 */
	public List<AreaConcentracaoPrograma> findGeral(long idAreaConcentracao, boolean considerarNomeAreaExato, String nomeArea, long idPrograma, boolean somenteAreasCriadasAteDataAno, Date data, int ano, boolean somenteExcluidos) {
		
		String sql = 	" SELECT area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
						" area.dh_inicio, area.dh_fim, " +
						" area.id_programa " +
						
						" FROM ppg_online.area_concentracao_programa area " +
						
						" WHERE 1=1 ";
		
		if(idAreaConcentracao > 0){
			sql += " AND area.id_area_concentracao_programa = :idAreaConc ";
		}
				
		if(idPrograma > 0){
			sql += " AND area.id_programa = :idPrograma ";
		}
		
		if(isNotEmpty(nomeArea)){
			if(considerarNomeAreaExato){
				sql += " AND UPPER(area.nm_area_concentracao_programa) = UPPER(:nomeArea)";
			}else{
				sql += " AND UPPER(area.nm_area_concentracao_programa) LIKE UPPER(:nomeArea)";
			}
		}
		
		if(somenteExcluidos){
			sql += " AND area.dh_fim IS NOT NULL ";
		}
		
		if(isNotEmpty(data)){
			if(somenteAreasCriadasAteDataAno){
				sql += " AND area.dh_inicio <= :data ";
			}else{
				sql += 	" AND area.dh_inicio <= :data " +
						" AND ( " +
						"	area.dh_fim IS NULL " +
						"	OR area.dh_fim >= :data " +
						" ) ";
			}
		}
		
		if(ano > 0){
			if(somenteAreasCriadasAteDataAno){
				sql += 	" AND EXTRACT(YEAR FROM area.dh_inicio) <= :ano ";
			}else{
				sql += 	" AND EXTRACT(YEAR FROM area.dh_inicio) <= :ano " +
						" AND ( " +
						" 	area.dh_fim IS NULL" +
						"	OR EXTRACT(YEAR FROM area.dh_fim) >= :ano " +
						" ) ";
			}
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idAreaConcentracao > 0){
			q.setParameter("idAreaConc", idAreaConcentracao);
		}
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(isNotEmpty(nomeArea)){
			if(considerarNomeAreaExato){
				q.setParameter("nomeArea", nomeArea);
			}else{
				q.setParameter("nomeArea", "%"+nomeArea+"%");
			}
		}
		if(isNotEmpty(data)){
			q.setParameter("data", data);
		}
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		List<AreaConcentracaoPrograma> areas = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			area.setDataInclusao(parseDate(obj[i++]));
			area.setDataExclusao(parseDate(obj[i++]));
			area.setPrograma(new Programa(parseLong(obj[i++])));
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera o nome da área de concentração em {@link ProjetoPesquisa}
	 * 
	 * @param idNovoProjeto
	 * @return
	 */
	public String findNomeByProjeto(Long idNovoProjeto){
		String hql = " SELECT linha.areaConcentracaoPrograma.nome " +
					 " FROM ProjetoPesquisa projeto " +
					 " JOIN projeto.linhaPesquisa linha " +
					 " WHERE projeto.dataFim IS NULL " +
					 " AND projeto.id = :idNovoProjeto ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idNovoProjeto", idNovoProjeto);
		
		@SuppressWarnings("unchecked")
		List<String> result =  q.getResultList();
		if(!result.isEmpty())
			return (String) result.get(0);
		
		return "-";
	}
	
	/**
	 * Retorna o área de concentração do programa
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @return
	 */
	public int findTotalAreaConcentracaoPrograma(long idPrograma, long anoReferencia) {
		
		String sql = 	" SELECT count (  distinct area.id_area_concentracao_programa ) " +
						" FROM ppg_online.area_concentracao_programa area " +
						" INNER JOIN ppg_gestao.programa_ppg prog ON prog.id_programa = area.id_programa " +
						" WHERE (  	" +
									" EXTRACT(YEAR FROM area.DH_INICIO) <= :anoReferencia " +
									" AND (EXTRACT(YEAR FROM area.DH_FIM) >= :anoReferencia  " +
									" OR EXTRACT(YEAR FROM area.DH_FIM) IS NULL) " +
									" ) " +
						" AND prog.id_programa = :idPrograma " ;
								 
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);		
		q.setParameter("anoReferencia", anoReferencia);
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}
	
	/**
	 * Verifica se a area de concentração do programa possui alguma dependência
	 * com linha de pesquisa, disciplina, trabalho de conclusão ou produção intelectual
	 * 
	 * @param idAreaConcPrograma
	 * @return
	 */
	public boolean possuiDependencias(long idAreaConcPrograma){
		String sql = " SELECT COUNT(id_area) " +
					 " FROM ( " +
					 "		  SELECT DISTINCT area.id_area_concentracao_programa AS id_area, " +
					 "                        linha.id_linha_pesquisa            AS id_linha, " +
					 "                        producao.id_producao_intelectual   AS id_producao," +
					 "						  area_curso.id_curso as id_curso," +
					 " 						  disciplina_area.id_disciplina_area_concen AS id_disciplina, " +
					 "						  area_md.ID_AREA_CONCENT_MINTER_DINTER as id_area_md 	" +
					 "        FROM   ppg_online.area_concentracao_programa area " +
					 "		  LEFT JOIN ppg_online.linha_pesquisa linha " +
					 "        	ON (linha.id_area_concentracao_programa = area.id_area_concentracao_programa ) " +
					 "        LEFT JOIN ppg_online.producao producao " +
					 "        	ON (producao.id_area_concentracao_programa = area.id_area_concentracao_programa ) " +
					 "		  LEFT JOIN ppg_online.area_concentracao_prog_curso area_curso " +
					 "			ON (area_curso.id_area_concentracao_programa = area.id_area_concentracao_programa ) " +
					 "		  LEFT JOIN ppg_online.disciplina_area_concen disciplina_area " +
					 "			ON (disciplina_area.id_area_concentracao_programa = area.id_area_concentracao_programa ) " +
					 "		  LEFT JOIN PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER area_md " +
					 "			ON (area_md.ID_AREA_CONCENTRACAO_PROGRAMA = area.ID_AREA_CONCENTRACAO_PROGRAMA) " +
					 "        WHERE area.id_area_concentracao_programa = :idAreaConcPrograma " +
					 " ) " +
					 " WHERE  id_linha IS NOT NULL " +
					 " OR id_producao IS NOT NULL " +
					 " OR id_curso IS NOT NULL " +
					 " OR id_disciplina IS NOT NULL" +
					 " OR id_area_md IS NOT NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaConcPrograma", idAreaConcPrograma);

		long count = ((BigDecimal) q.getSingleResult()).longValue();
		
		return count > 0;
	}
	
	/**
	 * Responsável por recuperar as áreas de concentração associadas a um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, List<AreaConcentracaoPrograma>> findByCursos(Collection<Curso> cursos){
		String hql = 	" SELECT acpc.curso.id, acpc.areaConcentracaoPrograma.id  " +
						" FROM AreaConcentracaoProgramaCurso acpc " +
						" JOIN acpc.areaConcentracaoPrograma areaConcentracaoPrograma " +
						" WHERE acpc.dataExclusao IS NULL " +
						" AND " + SQLUtil.gerarStringInPersistDB("acpc.curso.id", cursos);
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<Long, List<AreaConcentracaoPrograma>> mapa = new HashMap<Long, List<AreaConcentracaoPrograma>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			long idCurso = (Long)obj[0];
			long idArea = (Long)obj[1];
			
			if(!mapa.containsKey(idCurso))
				mapa.put(idCurso, new ArrayList<AreaConcentracaoPrograma>());
			
			mapa.get(idCurso).add(new AreaConcentracaoPrograma(idArea));
		}
		
		return mapa;
	}
	
	public List<AreaConcentracaoPrograma> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		
		String sql = " SELECT area.ID_AREA_CONCENTRACAO_PROGRAMA, " +
					 "		  area.NM_AREA_CONCENTRACAO_PROGRAMA," +
					 "		  area.DH_INICIO," +
					 "		  area.DH_FIM " +
					 " FROM PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area " +
					 " WHERE area.ID_PROGRAMA = :idPrograma "+
					 " AND ((TRUNC(area.DH_INICIO) <= :data AND (area.DH_FIM IS NULL OR TRUNC(area.DH_FIM) >= :data) )" +
					 "	OR TRUNC(area.DH_INICIO) > :data)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("data", data);
		
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AreaConcentracaoPrograma> areas = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			area.setDataInclusao(parseDate(obj[i++]));
			area.setDataExclusao(parseDate(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
	}

}