package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;

public class DocenteDisciplinaMinterDinterDao extends GenericDao {

	public List<DocenteDisciplinaMinterDinter> findByProjeto(long idProjeto){
		
		String sql = " SELECT docenteDisciplina.ID_DOCEN_DISCI_MINTER_DINTER, " +
					 "		  disciplinaMD.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disciplinaMD.NM_DISCIPLINA_MINTER_DINTER," +
					 "		  disciplinaMD.ID_DISCIPLINA, " +
					 "		  docenteMD.ID_DOCENTE_MINTER_DINTER," +
					 "		  docenteMD.ID_DOCENTE," +
					 "		  docenteMD.in_docente_ies_promotora, " +
					 "		  pessoa.NM_PESSOA as pessoa " +
					 " FROM PPG_MINTER_DINTER.DOCENTE_DISCIPL_MINTER_DINTER docenteDisciplina " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disciplinaMD ON docenteDisciplina.ID_DISCIPLINA_MINTER_DINTER = disciplinaMD.ID_DISCIPLINA_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD ON docenteDisciplina.ID_DOCENTE_MINTER_DINTER = docenteMD.ID_DOCENTE_MINTER_DINTER" +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
					 " WHERE disciplinaMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
					 "	AND docenteMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<DocenteDisciplinaMinterDinter> vinculos = new ArrayList<DocenteDisciplinaMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DocenteDisciplinaMinterDinter dd = new DocenteDisciplinaMinterDinter();
			dd.setId(((BigDecimal) obj[i++]).longValue());
			dd.setDisciplina(new DisciplinaMinterDinter());
			dd.getDisciplina().setId(((BigDecimal) obj[i++]).longValue());
			dd.getDisciplina().setNome((String) obj[i++]);
			dd.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			dd.setDocente(new DocenteMinterDinter());
			dd.getDocente().setId(((BigDecimal) obj[i++]).longValue());
			if (obj[i] != null)
				dd.getDocente().setIdDocente(((BigDecimal) obj[i++]).longValue());
			else
				i++;
			dd.getDocente().setDocenteIesPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			dd.getDocente().setPessoaFisica(new PessoaFisica());
			dd.getDocente().getPessoaFisica().setNmPessoa((String) obj[i++]);

			vinculos.add(dd);
			
		}
		
		return vinculos;
	}
	
	public Map<Long,List<DocenteDisciplinaMinterDinter>> findByDocentesMinterDinter(List<Long> idDocentes){
		
		String sql = " SELECT docenteDisciplina.ID_DOCEN_DISCI_MINTER_DINTER, " +
					 "		  disciplinaMD.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disciplinaMD.NM_DISCIPLINA_MINTER_DINTER," +
					 "		  disciplinaMD.ID_DISCIPLINA, " +
					 "		  docenteMD.ID_DOCENTE_MINTER_DINTER," +
					 "		  docenteMD.ID_DOCENTE," +
					 "		  docenteMD.in_docente_ies_promotora, " +
					 "		  pessoa.NM_PESSOA as pessoa " +
					 " FROM PPG_MINTER_DINTER.DOCENTE_DISCIPL_MINTER_DINTER docenteDisciplina " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disciplinaMD ON docenteDisciplina.ID_DISCIPLINA_MINTER_DINTER = disciplinaMD.ID_DISCIPLINA_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD ON docenteDisciplina.ID_DOCENTE_MINTER_DINTER = docenteMD.ID_DOCENTE_MINTER_DINTER" +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
					 " WHERE disciplinaMD.ID_PROPOSTA_MINTER_DINTER = docenteMD.ID_PROPOSTA_MINTER_DINTER " +
					 "	AND "+SQLUtil.gerarStringIn("docenteMD.ID_DOCENTE_MINTER_DINTER", idDocentes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long,List<DocenteDisciplinaMinterDinter>> vinculos = new HashMap<Long,List<DocenteDisciplinaMinterDinter>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DocenteDisciplinaMinterDinter dd = new DocenteDisciplinaMinterDinter();
			dd.setId(((BigDecimal) obj[i++]).longValue());
			dd.setDisciplina(new DisciplinaMinterDinter());
			dd.getDisciplina().setId(((BigDecimal) obj[i++]).longValue());
			dd.getDisciplina().setNome((String) obj[i++]);
			dd.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			dd.setDocente(new DocenteMinterDinter());
			dd.getDocente().setId(((BigDecimal) obj[i++]).longValue());
			if ( obj[i] != null)
				dd.getDocente().setIdDocente(((BigDecimal) obj[i++]).longValue());
			else
				i++;
			dd.getDocente().setDocenteIesPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			dd.getDocente().setPessoaFisica(new PessoaFisica());
			dd.getDocente().getPessoaFisica().setNmPessoa((String) obj[i++]);

			if (!vinculos.containsKey(dd.getDocente().getId()))
				vinculos.put(dd.getDocente().getId(),new ArrayList<DocenteDisciplinaMinterDinter>());
			
			vinculos.get(dd.getDocente().getId()).add(dd);
			
		}
		
		return vinculos;
	}
	
	public Map<Long,List<DocenteDisciplinaMinterDinter>> findByDisciplinaMinterDinter(List<Long> idDisciplina){
		
		String sql = " SELECT docenteDisciplina.ID_DOCEN_DISCI_MINTER_DINTER, " +
					 "		  disciplinaMD.ID_DISCIPLINA_MINTER_DINTER, " +
					 "		  disciplinaMD.NM_DISCIPLINA_MINTER_DINTER," +
					 "		  disciplinaMD.ID_DISCIPLINA, " +
					 "		  docenteMD.ID_DOCENTE_MINTER_DINTER," +
					 "		  docenteMD.ID_DOCENTE," +
					 "		  docenteMD.in_docente_ies_promotora, " +
					 "		  pessoa.NM_PESSOA as pessoa " +
					 " FROM PPG_MINTER_DINTER.DOCENTE_DISCIPL_MINTER_DINTER docenteDisciplina " +
					 "	JOIN PPG_MINTER_DINTER.DISCIPLINA_MINTER_DINTER disciplinaMD ON docenteDisciplina.ID_DISCIPLINA_MINTER_DINTER = disciplinaMD.ID_DISCIPLINA_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.DOCENTE_MINTER_DINTER docenteMD ON docenteDisciplina.ID_DOCENTE_MINTER_DINTER = docenteMD.ID_DOCENTE_MINTER_DINTER" +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = docenteMD.ID_PESSOA_FISICA " +
					 " WHERE disciplinaMD.ID_PROPOSTA_MINTER_DINTER = docenteMD.ID_PROPOSTA_MINTER_DINTER " +
					 "	AND "+SQLUtil.gerarStringIn("disciplinaMD.ID_DISCIPLINA_MINTER_DINTER", idDisciplina);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long,List<DocenteDisciplinaMinterDinter>> vinculos = new HashMap<Long,List<DocenteDisciplinaMinterDinter>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			DocenteDisciplinaMinterDinter dd = new DocenteDisciplinaMinterDinter();
			dd.setId(((BigDecimal) obj[i++]).longValue());
			dd.setDisciplina(new DisciplinaMinterDinter());
			dd.getDisciplina().setId(((BigDecimal) obj[i++]).longValue());
			dd.getDisciplina().setNome((String) obj[i++]);
			dd.getDisciplina().setIdDisciplina(parseLong(obj[i++]));
			dd.setDocente(new DocenteMinterDinter());
			dd.getDocente().setId(((BigDecimal) obj[i++]).longValue());
			if (obj[i] != null)
				dd.getDocente().setIdDocente(((BigDecimal) obj[i++]).longValue());
			else
				i++;
			dd.getDocente().setDocenteIesPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			dd.getDocente().setPessoaFisica(new PessoaFisica());
			dd.getDocente().getPessoaFisica().setNmPessoa((String) obj[i++]);

			if (!vinculos.containsKey(dd.getDisciplina().getId()))
				vinculos.put(dd.getDisciplina().getId(),new ArrayList<DocenteDisciplinaMinterDinter>());
			
			vinculos.get(dd.getDisciplina().getId()).add(dd);
			
		}
		
		return vinculos;
	}
}
