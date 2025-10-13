package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Classe Dao que centraliza as consultas relativas a Quantitativo Docente
 * 
 * @author Thiago Adelino
 *
 */
public class QuantitativoDocenteDao extends GenericDao{

	/**
	 * Consulta que retorna o registro de {@link QuantitativoDocente}
	 * 
	 * @param idDocente
	 * @param anoCalendario
	 * @return
	 */
	public QuantitativoDocente findQuantitativoByDocenteCalendario(long idDocente, int anoCalendario) {
		String sql = 	" SELECT distinct q.id_docente_quantitativo, q.an_docente_quantitativo, " +
						" docente.id_docente, docente.id_relacionamento, docente.id_programa_instituicao_ensino, " +
						" prog_ies.ID_INSTITUICAO_ENSINO, prog_ies.ID_PROGRAMA, " +
						" q.qt_carga_horaria_anual_grad, q.QT_COORIENTACAO_DOUTORADO, " +
						" q.qt_coorientacao_mestrado, q.QT_COORIENTACAO_MESTRADO_PROF, q.nr_disciplina, " +
						" q.qt_orientando_projeto_final, q.qt_orientando_iniciacao_cienti, q.qt_orientando_tutoria, " +
						" q.qt_orientando_outro, q.qt_orientando_mestrado, q.qt_orientando_doutorado, q.qt_orientado_mestrado_prof, " +
						" q.QT_ORIENTANDO_INIC_DOCENCIA " +
						" FROM ppg_online.docente_quantitativo q " +
						" JOIN ppg_online.docente docente " +
						"	ON q.id_docente = docente.id_docente " +
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies " +
						"	ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						" WHERE docente.id_docente = :idDocente " +
						" AND q.an_docente_quantitativo = :anoCalendario ";
		
		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idDocente", idDocente);
		query.setParameter("anoCalendario", anoCalendario);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocente q = new QuantitativoDocente();
			q.setDocente(new Docente());
			q.getDocente().setRelacionamentoPessoa(new RelacionamentoPessoa());
			q.getDocente().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			
			q.setId(((BigDecimal)obj[i++]).longValue());
			q.setAno(((BigDecimal)obj[i++]).intValue());
			q.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			q.getDocente().getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			q.getDocente().getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			q.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			q.getDocente().getProgramaInstituicaoEnsino().getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			
			q.setQtCargaHorariaAnualGrad(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setNrDisciplina(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoProjetoFinal(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoTutoria(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoOutro(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientacaoInicioDocencia(((BigDecimal)obj[i++]).intValue());
			
			return q;
		}
		
		return null;  
	}
	
	/**
	 * Recupera o {@link QuantitativoDocente} de acordo com o docente e ano.
	 * 
	 * @param idDocente
	 * @param anoCalendario
	 * @return
	 */
	public QuantitativoDocente findByDocenteCalendario(long idDocente, int anoCalendario) {
		String hql = "SELECT quantitativo " +
				"FROM QuantitativoDocente quantitativo " +
				"JOIN quantitativo.docente docente " +
				"WHERE docente.id = :idDocente " +
				"AND quantitativo.ano = :anoCalendario " +
				"AND quantitativo.ano >= :menorAnoLimite";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDocente", idDocente);
		q.setParameter("anoCalendario", anoCalendario);
		q.setParameter("menorAnoLimite", QuantitativoHelper.MENOR_ANO_LIMITE);
		
		@SuppressWarnings("unchecked")
		List<QuantitativoDocente> lista = q.getResultList();
		
		if(!lista.isEmpty())
			return lista.get(0);
		
		return null;
	}
	
	/**
	 * Retorna a lista de {@link QuantitativoDocente} baseado no calendario
	 * 
	 * @param idDocente
	 * @param anoCalendario
	 * @param ultimosAnos
	 * @return
	 */
	public List<QuantitativoDocente> findProjetadoByDocenteCalendario(long idDocente, Integer anoCalendario, Integer ultimosAnos){
		String sql = "SELECT q.id_docente_quantitativo, q.an_docente_quantitativo, " +
					"q.id_docente, q.qt_carga_horaria_anual_grad, q.QT_COORIENTACAO_DOUTORADO, " +
					"q.qt_coorientacao_mestrado, q.QT_COORIENTACAO_MESTRADO_PROF, q.nr_disciplina, " +
					"q.qt_orientando_projeto_final, q.qt_orientando_iniciacao_cienti, q.qt_orientando_tutoria, " +
					"q.qt_orientando_outro, q.qt_orientando_mestrado, q.qt_orientando_doutorado, " +
					"q.qt_orientado_mestrado_prof, q.QT_ORIENTANDO_INIC_DOCENCIA " +
					"FROM ppg_online.docente_quantitativo q " +
					"JOIN ppg_online.docente docente " +
					"	ON q.id_docente = docente.id_docente " +
					"WHERE docente.id_docente = :idDocente ";
		
		if(!ValidatorUtil.isEmpty(anoCalendario))
			sql += "AND q.an_docente_quantitativo = :anoCalendario ";
		
		sql += "ORDER BY q.an_docente_quantitativo DESC ";

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idDocente", idDocente);
		
		if(!ValidatorUtil.isEmpty(anoCalendario))
			query.setParameter("anoCalendario", anoCalendario);
		
		if(!ValidatorUtil.isEmpty(ultimosAnos))
			query.setMaxResults(ultimosAnos);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		
		List<QuantitativoDocente> quantitativos = new ArrayList<QuantitativoDocente>();
		for(Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocente q = new QuantitativoDocente();
			q.setDocente(new Docente());
			q.setId(((BigDecimal)obj[i++]).longValue());
			q.setAno(((BigDecimal)obj[i++]).intValue());
			q.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			q.setQtCargaHorariaAnualGrad(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setNrDisciplina(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoProjetoFinal(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoTutoria(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoOutro(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientacaoInicioDocencia(((BigDecimal)obj[i++]).intValue());
			
			quantitativos.add(q);
		}
		
		return quantitativos;
	}
	
	/**
	 * Recupera os {@link QuantitativoDocente} dos últimos anos sem levar em consideração 
	 * o ano passado como parâmetro
	 * 
	 * @param idDocente
	 * @param ano
	 * @param ultimosAnos
	 * @return
	 */
	public Map<Integer, QuantitativoDocente> findQuantitativosUltimosAnosByAno(long idDocente, Integer ano, int ultimosAnos){
		String sql = "SELECT q.id_docente_quantitativo, q.an_docente_quantitativo, " +
					"q.id_docente, q.qt_carga_horaria_anual_grad, q.QT_COORIENTACAO_DOUTORADO, " +
					"q.qt_coorientacao_mestrado, q.QT_COORIENTACAO_MESTRADO_PROF, q.nr_disciplina, " +
					"q.qt_orientando_projeto_final, q.qt_orientando_iniciacao_cienti, q.qt_orientando_tutoria, " +
					"q.qt_orientando_outro, q.qt_orientando_mestrado, q.qt_orientando_doutorado, " +
					"q.qt_orientado_mestrado_prof, q.QT_ORIENTANDO_INIC_DOCENCIA " +
					"FROM ppg_online.docente_quantitativo q " +
					"JOIN ppg_online.docente docente " +
					"	ON q.id_docente = docente.id_docente " +
					"WHERE docente.id_docente = :idDocente ";
		
		int menorAnoLimite = QuantitativoHelper.MENOR_ANO_LIMITE;
		
		if(ano != null && ultimosAnos > 0){
			sql += "AND q.an_docente_quantitativo IN (";
			
			while(ultimosAnos > 0){
				sql += ((ano - ultimosAnos >= menorAnoLimite) ? (ano - ultimosAnos) : menorAnoLimite);
				ultimosAnos--;
				
				if(ano - ultimosAnos >= menorAnoLimite && ultimosAnos != 0)
					sql += ",";
			}
			
			sql += ") ";
		}
		
		sql += "ORDER BY q.an_docente_quantitativo DESC ";

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idDocente", idDocente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		
		Map<Integer, QuantitativoDocente> mapaQuantitativos = new HashMap<Integer, QuantitativoDocente>();
		for(Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocente q = new QuantitativoDocente();
			q.setDocente(new Docente());
			q.setId(((BigDecimal)obj[i++]).longValue());
			q.setAno(((BigDecimal)obj[i++]).intValue());
			q.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			q.setQtCargaHorariaAnualGrad(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setNrDisciplina(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoProjetoFinal(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoTutoria(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoOutro(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientacaoInicioDocencia(((BigDecimal)obj[i++]).intValue());
			
			mapaQuantitativos.put(q.getAno(), q);
		}
		
		return mapaQuantitativos;
	}
	
	/**
	 * Recupera os {@link QuantitativoDocente} dos últimos anos sem levar em consideração 
	 * o ano passado como parâmetro
	 * 
	 * @param idDocente
	 * @param ano
	 * @param ultimosAnos
	 * @return
	 */
	public Map<Long,Map<Integer, QuantitativoDocente>> findQuantitativosUltimosAnosByAnoDocentes(List<Long> idsDocentes, Integer ano, int ultimosAnos){
		String sql = "SELECT docente.id_docente as idDocente, q.id_docente_quantitativo, q.an_docente_quantitativo, " +
					"q.id_docente, q.qt_carga_horaria_anual_grad, q.QT_COORIENTACAO_DOUTORADO, " +
					"q.qt_coorientacao_mestrado, q.QT_COORIENTACAO_MESTRADO_PROF, q.nr_disciplina, " +
					"q.qt_orientando_projeto_final, q.qt_orientando_iniciacao_cienti, q.qt_orientando_tutoria, " +
					"q.qt_orientando_outro, q.qt_orientando_mestrado, q.qt_orientando_doutorado, " +
					"q.qt_orientado_mestrado_prof, q.QT_ORIENTANDO_INIC_DOCENCIA " +
					"FROM ppg_online.docente_quantitativo q " +
					"JOIN ppg_online.docente docente " +
					"	ON q.id_docente = docente.id_docente " +
					"WHERE 1=1 "; 
		
		if (!isEmpty(idsDocentes))
			sql += " AND " + SQLUtil.gerarStringIn("docente.id_docente", idsDocentes);
		
		int menorAnoLimite = QuantitativoHelper.MENOR_ANO_LIMITE;
		
		if(ano != null && ultimosAnos > 0){
			sql += "AND q.an_docente_quantitativo IN (";
			
			while(ultimosAnos > 0){
				sql += ((ano - ultimosAnos >= menorAnoLimite) ? (ano - ultimosAnos) : menorAnoLimite);
				ultimosAnos--;
				
				if(ano - ultimosAnos >= menorAnoLimite && ultimosAnos != 0)
					sql += ",";
			}
			
			sql += ") ";
		}
		
		sql += " ORDER BY q.an_docente_quantitativo DESC ";

		Query query = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		
		Map<Long,Map<Integer, QuantitativoDocente>> mapaQuantitativos = new HashMap<Long, Map<Integer, QuantitativoDocente>>();
		for(Object[] obj : lista){
			int i = 0;
			
			long idDocente = ((BigDecimal) obj[i++]).longValue();
			QuantitativoDocente q = new QuantitativoDocente();
			q.setDocente(new Docente());
			q.setId(((BigDecimal)obj[i++]).longValue());
			q.setAno(((BigDecimal)obj[i++]).intValue());
			q.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			q.setQtCargaHorariaAnualGrad(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setNrDisciplina(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoProjetoFinal(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoTutoria(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoOutro(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientacaoInicioDocencia(((BigDecimal)obj[i++]).intValue());
			
			if (!mapaQuantitativos.containsKey(idDocente))
				mapaQuantitativos.put(idDocente, new HashMap<Integer, QuantitativoDocente>());
			
			mapaQuantitativos.get(idDocente).put(q.getAno(), q);
		}
		
		return mapaQuantitativos;
	}
	
	/**
	 * Responsável por recuperar o {@link QuantitativoDocente} de um determinado ano
	 * 
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public QuantitativoDocente findProjetadoByDocenteAno(long idDocente, int ano){
		String sql = 	" SELECT q.id_docente_quantitativo, q.an_docente_quantitativo, " +
						" q.id_docente, q.qt_carga_horaria_anual_grad, q.QT_COORIENTACAO_DOUTORADO, " +
						" q.qt_coorientacao_mestrado, q.QT_COORIENTACAO_MESTRADO_PROF, q.nr_disciplina, " +
						" q.qt_orientando_projeto_final, q.qt_orientando_iniciacao_cienti, q.qt_orientando_tutoria, " +
						" q.qt_orientando_outro, q.qt_orientando_mestrado, q.qt_orientando_doutorado, q.qt_orientado_mestrado_prof, " +
						" q.QT_ORIENTANDO_INIC_DOCENCIA " +
						" FROM ppg_online.docente_quantitativo q " +
						" JOIN ppg_online.docente docente " +
						"	ON q.id_docente = docente.id_docente " +
						" WHERE docente.id_docente = :idDocente " +
						" AND q.id_docente_quantitativo = :ano ";

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idDocente", idDocente);
		query.setParameter("ano", ano);
		query.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			QuantitativoDocente q = new QuantitativoDocente();
			q.setDocente(new Docente());
			q.setId(((BigDecimal)obj[i++]).longValue());
			q.setAno(((BigDecimal)obj[i++]).intValue());
			q.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			q.setQtCargaHorariaAnualGrad(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtCoorientacaoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setNrDisciplina(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoProjetoFinal(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoIniciacaoCientifica(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoTutoria(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoOutro(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestrado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoDoutorado(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientandoMestradoProf(((BigDecimal)obj[i++]).intValue());
			q.setQtOrientacaoInicioDocencia(((BigDecimal)obj[i++]).intValue());
			
			return q;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o {@link QuantitativoDocente} informados de acordo com o calendário
	 * 
	 * @param docentes
	 * @param ano
	 * @return
	 */
	public Map<Long, QuantitativoDocente> findOrientacoesByDocentesAno(Collection<Long> docentes, int ano){
		
		String sql =	" SELECT COUNT(DISTINCT discenteOrientado.id_discente), discenteOrientado.id_grau_academico, docente.id_docente, orientacaoDocente.in_principal " +
		                
						//Docente
						" from ppg_online.docente docente " +
						
						//Programa e Instituição de Ensino do Docente
						" join ppg_gestao.programa_instituicao_ensino progIesDocente on progIesDocente.ID_PROGRAMA_INSTITUICAO_ENSINO = docente.ID_PROGRAMA_INSTITUICAO_ENSINO " +
						" join ppg_gestao.PROGRAMA_PPG programaDocente on programaDocente.id_programa = progIesDocente.id_programa " +
						
						//Orientação, Discente
						" join ppg_online.orientacao orientacaoDocente on orientacaoDocente.id_rel_orientador = docente.id_relacionamento " +
						" join ppg_online.discente discenteOrientado on discenteOrientado.id_discente = orientacaoDocente.id_discente " +
						
						" where programaDocente.id_programa = discenteOrientado.id_programa " +
						" AND " + SQLUtil.gerarStringIn("docente.id_docente", docentes) +
						" AND ( " +
						"		(EXTRACT(YEAR FROM orientacaoDocente.dt_inicio_orientacao) <= :ano " +
						"		 AND (orientacaoDocente.dt_fim_orientacao IS NULL  " +
						"			  OR EXTRACT(YEAR FROM orientacaoDocente.dt_fim_orientacao) >= :ano " +
						"			 ) " +
						"		) " +
						"		OR EXTRACT(YEAR FROM orientacaoDocente.dt_inicio_orientacao) = :ano " +
						"		OR EXTRACT(YEAR FROM orientacaoDocente.dt_fim_orientacao) = :ano " +
						"	  ) " +
						
						" GROUP BY discenteOrientado.id_grau_academico, docente.id_docente, orientacaoDocente.in_principal " +
						" ORDER BY docente.id_docente, discenteOrientado.id_grau_academico, orientacaoDocente.in_principal ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		Map<Long, QuantitativoDocente> mapa = new HashMap<Long, QuantitativoDocente>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Integer qtdOrientacoes = ((BigDecimal)obj[j++]).intValue();
			GrauAcademico grau = new GrauAcademico(parseLong(obj[j++]));
			Long idDocente = ((BigDecimal)obj[j++]).longValue();
			boolean principal = ((BigDecimal)obj[j++]).intValue() == 1;
			
			QuantitativoDocente quantitativo = new QuantitativoDocente();
			if(!mapa.containsKey(idDocente))
				mapa.put(idDocente, quantitativo);
			else
				quantitativo = mapa.get(idDocente);
			
			if(grau.isMestradoProfissional()){
				if(principal)
					quantitativo.setQtOrientandoMestradoProf(qtdOrientacoes);
				else
					quantitativo.setQtCoorientacaoMestradoProf(qtdOrientacoes);
			}else if(grau.isMestradoAcademico()){
				if(principal)
					quantitativo.setQtOrientandoMestrado(qtdOrientacoes);
				else
					quantitativo.setQtCoorientacaoMestrado(qtdOrientacoes);
			}else if(grau.isDoutorado()){
				if(principal)
					quantitativo.setQtOrientandoDoutorado(qtdOrientacoes);
				else
					quantitativo.setQtCoorientacaoDoutorado(qtdOrientacoes);
			}else if(grau.isDoutoradoProfissional()){
				if(principal)
					quantitativo.setQtOrientandoDoutoradoProf(qtdOrientacoes);
				else
					quantitativo.setQtCoorientacaoDoutoradoProf(qtdOrientacoes);
			}
		}
		
		return mapa;
	}
	
}
