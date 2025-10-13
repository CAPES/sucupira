package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;

/**
 * Responsável por concentrar as consultas referentes aos vinculos disciplina-área de concetração nos projetos Minter/Dinter
 * @author taeko
 *
 */
public class DisciplinaAreaMinterDinterDao extends GenericDao {

	/**
	 * Recupera as {@link DisciplinaAreaMinterDinter} do projeto minter/dinter
	 * 
	 * @param idProjeto
	 * @return
	 */
	public List<DisciplinaAreaMinterDinter> findByProjetoMinterDinter(long idProjeto){
		
		String sql = " SELECT  disciplinaArea.ID_DISCIPLINA_AREA_CONCENT_MD, " +
					 "		   area.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		   area.NM_AREA_CONCENTRACAO, " +
					 "		   area.ID_AREA_CONCENTRACAO_PROGRAMA, " +
					 "		   disciplinaMinterDinter.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		   disciplinaMinterDinter.NM_DISCIPLINA_MINTER_DINTER," +
					 "		   disciplinaMinterDinter.IN_OBRIGATORIA " +  
					 " FROM  PPG_MINTER_DINTER.DISCIPLINA_AREA_MINTER_DINTER disciplinaArea " +
					 " 	JOIN PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER area ON disciplinaArea.ID_AREA_CONCENT_MINTER_DINTER = area.ID_AREA_CONCENT_MINTER_DINTER " +
					 " 	JOIN PPG_MINTER_DINTER.disciplina_minter_dinter disciplinaMinterDinter ON disciplinaMinterDinter.ID_DISCIPLINA_MINTER_DINTER = disciplinaArea.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE disciplinaMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DisciplinaAreaMinterDinter> vinculos = new ArrayList<DisciplinaAreaMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
			da.setId(parseLong(obj[i++]));
			da.setAreaConcentracao(new AreaConcentracaoMinterDinter(parseLong(obj[i++])));
			da.getAreaConcentracao().setNome((String) obj[i++]);
			da.getAreaConcentracao().setIdAreaConcentracao(parseLong(obj[i++]));
			da.setDisciplina(new DisciplinaMinterDinter(parseLong(obj[i++])));
			da.getDisciplina().setNome(parseString(obj[i++]));
			da.getDisciplina().setObrigatoria(parseBoolean(obj[i++]));
			
			vinculos.add(da);
		}
		
		return vinculos;
		
	}
	
	/**
	 * Recupera os vinculos da disciplina passada como parametro.
	 * 
	 * @param idDisciplina
	 * @return
	 */
	public List<DisciplinaAreaMinterDinter> findByDisciplina(Long idDisciplina){
		
		String sql = " SELECT discArea.ID_DISCIPLINA_AREA_CONCENT_MD, " +
					 "		  area.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		  area.NM_AREA_CONCENTRACAO, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_AREA_MINTER_DINTER discArea " +
					 "	JOIN PPG_MINTER_DINTER.AREA_CONCENTRACAO_MINTER_DINTER area ON area.ID_AREA_CONCENT_MINTER_DINTER = discArea.ID_AREA_CONCENT_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discArea.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE disc.ID_DISCIPLINA_MINTER_DINTER = idDisciplina ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<DisciplinaAreaMinterDinter> vinculos = new ArrayList<DisciplinaAreaMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
			da.setId(((BigDecimal)obj[i++]).longValue());
			da.setAreaConcentracao(new AreaConcentracaoMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getAreaConcentracao().setNome(parseString(obj[i++]));
			da.setDisciplina(new DisciplinaMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			
			vinculos.add(da);
		}
		
		return vinculos;
	}
	
	/**
	 * Recupera os vinculos 
	 * 
	 * @param idDisciplinas
	 * @return
	 */
	public Map<Long,List<DisciplinaAreaMinterDinter>> findByDisciplinas(List<Long> idDisciplinas){
		
		String sql = " SELECT discArea.ID_DISCIPLINA_AREA_CONCENT_MD, " +
					 "		  area.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		  area.NM_AREA_CONCENTRACAO, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_AREA_MINTER_DINTER discArea " +
					 "	JOIN PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER area ON area.ID_AREA_CONCENT_MINTER_DINTER = discArea.ID_AREA_CONCENT_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discArea.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE "+SQLUtil.gerarStringIn("disc.ID_DISCIPLINA_MINTER_DINTER", idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long,List<DisciplinaAreaMinterDinter>> vinculos = new HashMap<Long,List<DisciplinaAreaMinterDinter>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
			da.setId(((BigDecimal)obj[i++]).longValue());
			da.setAreaConcentracao(new AreaConcentracaoMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getAreaConcentracao().setNome(parseString(obj[i++]));
			da.setDisciplina(new DisciplinaMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			
			if (!vinculos.containsKey(da.getDisciplina().getId()))
				vinculos.put(da.getDisciplina().getId(), new ArrayList<DisciplinaAreaMinterDinter>());
			
			if (!vinculos.get(da.getDisciplina().getId()).contains(da))
				vinculos.get(da.getDisciplina().getId()).add(da);
			
		}
		
		return vinculos;
	}
	
	public List<DisciplinaAreaMinterDinter> findByProjetoDisciplinas(Long idProjeto, List<Long> idDisciplinas){
		
		String sql = " SELECT discArea.ID_DISCIPLINA_AREA_CONCENT_MD, " +
					 "		  area.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		  area.NM_AREA_CONCENTRACAO, " +
					 "		  disc.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disc.ID_DISCIPLINA " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_AREA_MINTER_DINTER discArea " +
					 "	JOIN PPG_MINTER_DINTER.AREA_CONCENTRACAO_MINTER_DINTER area ON area.ID_AREA_CONCENT_MINTER_DINTER = discArea.ID_AREA_CONCENT_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disc ON disc.ID_DISCIPLINA_MINTER_DINTER = discArea.ID_DISCIPLINA_MINTER_DINTER " +
					 " WHERE 1 = 1 " ;
		
		if (ValidatorUtil.isNotEmpty(idProjeto))
			sql += " AND area.ID_PROPOSTA_MINTER_DINTER = :idProposta AND disc.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		if (ValidatorUtil.isNotEmpty(idDisciplinas))
			sql += " AND "+SQLUtil.gerarStringIn("disc.ID_DISCIPLINA_MINTER_DINTER", idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(idProjeto))
			q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DisciplinaAreaMinterDinter> vinculos = new ArrayList<DisciplinaAreaMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
			da.setId(((BigDecimal)obj[i++]).longValue());
			da.setAreaConcentracao(new AreaConcentracaoMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getAreaConcentracao().setNome(parseString(obj[i++]));
			da.setDisciplina(new DisciplinaMinterDinter(((BigDecimal) obj[i++]).longValue()));
			da.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			
			if (!vinculos.contains(da))
				vinculos.add(da);
			
		}
		
		return vinculos;
	}
	
}
