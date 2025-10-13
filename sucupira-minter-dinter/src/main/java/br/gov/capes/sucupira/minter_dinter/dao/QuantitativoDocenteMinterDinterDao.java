package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;

public class QuantitativoDocenteMinterDinterDao extends GenericDao {

	public List<QuantitativoDocenteMinterDinter> findByDocenteMinterDinter(Long idDocenteMinterDinter) {
		String sql = " SELECT qntDocente.ID_QUANT_DOCENTE_MINTER_DINTER," +
					 "		 qntDocente.ID_DOCENTE_MINTER_DINTER," +
					 "		 qntDocente.AN_BASE," +
					 "		 qntDocente.QT_MESTRADO_ACADEMICO," +
					 "		 qntDocente.QT_MESTRADO_PROFISSIONAL," +
					 "		 qntDocente.QT_DOUTORADO," +
					 "		 qntDocente.QT_TUTORIA," +
					 "		 qntDocente.QT_MONOGRAFIA_GRADUACAO," +
					 "		 qntDocente.QT_INICIACAO_CIENTIFICA" +
					 " FROM PPG_MINTER_DINTER.QUANT_DOCENTE_MINTER_DINTER qntDocente " +
					 " WHERE qntDocente.ID_DOCENTE_MINTER_DINTER = :idDocente " +
					 " ORDER BY qntDocente.AN_BASE DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocente", idDocenteMinterDinter);
		
		List<Object[]> lista = q.getResultList();
		List<QuantitativoDocenteMinterDinter> resultado = new ArrayList<QuantitativoDocenteMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocenteMinterDinter qnt = new QuantitativoDocenteMinterDinter();
			qnt.setId(parseLong(obj[i++]));
			qnt.setDocente(new DocenteMinterDinter());
			qnt.getDocente().setId(parseLong(obj[i++]));
			qnt.setAnoBase(parseInteger(obj[i++]));
			qnt.setQtMestradoAcademico(parseInteger(obj[i++]));
			qnt.setQtMestradoProfissional(parseInteger(obj[i++]));
			qnt.setQtDoutorado(parseInteger(obj[i++]));
			qnt.setQtTutoria(parseInteger(obj[i++]));
			qnt.setQtMonografiaGraduacao(parseInteger(obj[i++]));
			qnt.setQtIniciacaoCientifica(parseInteger(obj[i++]));

			resultado.add(qnt);
		}
		
		return resultado;
	}

	public Map<Long, List<QuantitativoDocenteMinterDinter>> findByDocentesMinterDinter(List<Long> idsDocentes) {
		String sql = " SELECT qntDocente.ID_QUANT_DOCENTE_MINTER_DINTER," +
					 "		 qntDocente.ID_DOCENTE_MINTER_DINTER," +
					 "		 qntDocente.AN_BASE," +
					 "		 qntDocente.QT_MESTRADO_ACADEMICO," +
					 "		 qntDocente.QT_MESTRADO_PROFISSIONAL," +
					 "		 qntDocente.QT_DOUTORADO," +
					 "		 qntDocente.QT_TUTORIA," +
					 "		 qntDocente.QT_MONOGRAFIA_GRADUACAO," +
					 "		 qntDocente.QT_INICIACAO_CIENTIFICA" +
					 " FROM PPG_MINTER_DINTER.QUANT_DOCENTE_MINTER_DINTER qntDocente " +
					 " WHERE " +SQLUtil.gerarStringIn("qntDocente.ID_DOCENTE_MINTER_DINTER", idsDocentes)+
					 " ORDER BY qntDocente.AN_BASE DESC";
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, List<QuantitativoDocenteMinterDinter>> resultado = new HashMap<Long, List<QuantitativoDocenteMinterDinter>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocenteMinterDinter qnt = new QuantitativoDocenteMinterDinter();
			qnt.setId(parseLong(obj[i++]));
			qnt.setDocente(new DocenteMinterDinter());
			qnt.getDocente().setId(parseLong(obj[i++]));
			qnt.setAnoBase(parseInteger(obj[i++]));
			qnt.setQtMestradoAcademico(parseInteger(obj[i++]));
			qnt.setQtMestradoProfissional(parseInteger(obj[i++]));
			qnt.setQtDoutorado(parseInteger(obj[i++]));
			qnt.setQtTutoria(parseInteger(obj[i++]));
			qnt.setQtMonografiaGraduacao(parseInteger(obj[i++]));
			qnt.setQtIniciacaoCientifica(parseInteger(obj[i++]));
	
			if (!resultado.containsKey(qnt.getDocente().getId()))
				resultado.put(qnt.getDocente().getId(), new ArrayList<QuantitativoDocenteMinterDinter>());
			
			resultado.get(qnt.getDocente().getId()).add(qnt);
		}
		
		return resultado;
	}
	
}
