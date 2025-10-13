package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;

/**
 * Responsável por concentrar as consultas referentes a disciplina de projeto minter/dinter
 * @author taeko
 *
 */
public class DisciplinaMinterDinterDao extends GenericDao {

	/**
	 * Retorna as disciplinas associadas ao projeto minter/dinter.
	 * 
	 * @param idProjeto
	 * @param apenasObrigatorias - [Opcional] Se TRUE, traz apenas as disciplinas obrigatória. Se FALSE, traz todas.
	 * @return
	 */
	public List<DisciplinaMinterDinter> findByProjeto(long idProjeto, boolean apenasObrigatorias){
		
		String sql = " SELECT dmd.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  dmd.ID_DISCIPLINA, " +
					 "		  dmd.IN_LOCAL_PROMOTORA, " +
					 "		  dmd.IN_OBRIGATORIA, " +
					 "		  dmd.NM_DISCIPLINA_MINTER_DINTER, " +
					 "		  dmd.SG_DISCIPLINA_MINTER_DINTER," +
					 "		  dmd.NR_DISCIPLINA_MINTER_DINTER," +
					 "		  dmd.qt_credito, " +
					 "		  dmd.tx_ementa, " +
					 "		  dmd.tx_bibliografia " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER dmd " +
					 " WHERE dmd.ID_PROPOSTA_MINTER_DINTER = :idProjeto";

		if (apenasObrigatorias)
			sql += " AND dmd.in_obrigatoria = :obrigatoria ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		if (apenasObrigatorias)
			q.setParameter("obrigatoria", apenasObrigatorias);
			
		List<Object[]> lista = q.getResultList();
		List<DisciplinaMinterDinter> disciplinas = new ArrayList<DisciplinaMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaMinterDinter disciplina = new DisciplinaMinterDinter();
			disciplina.setId(((BigDecimal) obj[i++]).longValue());
			disciplina.setIdDisciplina(((BigDecimal) obj[i++]).longValue());
			disciplina.setLocalPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			disciplina.setObrigatoria(((BigDecimal) obj[i++]).longValue() > 0);
			disciplina.setNome((String) obj[i++]);
			disciplina.setSigla(parseString(obj[i++]));
			disciplina.setNumero(parseString(obj[i++]));
			disciplina.setCreditos(((BigDecimal) obj[i++]).intValue());
			disciplina.setEmenta(parseString(obj[i++]));
			disciplina.setBibliografia(parseString(obj[i++]));
			disciplina.setSelecionado(true);
			
			disciplinas.add(disciplina);
			
		}
		
		return disciplinas;
	}

	public DisciplinaMinterDinter findById(long idDisciplinaMD){
		
		String sql = " SELECT dmd.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  dmd.ID_DISCIPLINA, " +
					 "		  dmd.IN_LOCAL_PROMOTORA, " +
					 "		  dmd.IN_OBRIGATORIA, " +
					 "		  dmd.NM_DISCIPLINA_MINTER_DINTER, " +
					 "		  dmd.SG_DISCIPLINA_MINTER_DINTER," +
					 "		  dmd.NR_DISCIPLINA_MINTER_DINTER," +
					 "		  dmd.qt_credito, " +
					 "		  dmd.tx_ementa, " +
					 "		  dmd.tx_bibliografia " +
					 " FROM PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER dmd " +
					 " WHERE dmd.ID_DISCIPLINA_MINTER_DINTER = :idDisciplinaMD";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDisciplinaMD", idDisciplinaMD);
			
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista){
			
			int i = 0;
			DisciplinaMinterDinter disciplina = new DisciplinaMinterDinter();
			disciplina.setId(((BigDecimal) obj[i++]).longValue());
			disciplina.setIdDisciplina(((BigDecimal) obj[i++]).longValue());
			disciplina.setLocalPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			disciplina.setObrigatoria(((BigDecimal) obj[i++]).longValue() > 0);
			disciplina.setNome((String) obj[i++]);
			disciplina.setSigla(parseString(obj[i++]));
			disciplina.setNumero(parseString(obj[i++]));
			disciplina.setCreditos(((BigDecimal) obj[i++]).intValue());
			disciplina.setEmenta(parseString(obj[i++]));
			disciplina.setBibliografia(parseString(obj[i++]));
			disciplina.setSelecionado(true);
			
			return disciplina;
			
		}
		
		return null;
	}
	
}
