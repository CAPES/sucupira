package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Responsável realizar as consultas que diz respeito às disciplinas
 * 
 * @author Thalisson Muriel
 *
 */
public class DisciplinaDao extends GenericDao{
	
	/**
	 * Retorna a {@link Disciplina} baseada na turma
	 * 
	 * @param idTurma
	 * @return
	 */
	public Disciplina findByTurma(long idTurma){
		
		String hql = " SELECT disciplina.id, disciplina.nome "
					+ " FROM Turma turma "
					+ " JOIN turma.disciplina disciplina "
					+ " WHERE turma.id = :idTurma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTurma", idTurma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			Disciplina d = new Disciplina((Long)obj[0]);
			d.setNome((String)obj[1]);
			
			return d;
		}
		return null;
	}
	
	
	/**
	 * Verifica se existe alguma turma associada a {@link Disciplina}
	 * 
	 * @param idDisciplina
	 * @return
	 */
	public boolean existeTurmaAssociada(long idDisciplina){
		try {
			String hql = 	" SELECT COUNT(DISTINCT turma.id) " +
							" FROM Turma turma " +
							" WHERE turma.disciplina.id = :idDisciplina ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idDisciplina", idDisciplina);
			
			Long turmas = (Long)q.getSingleResult();
			
			return turmas.longValue() > 0;
			
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Recupera as {@link Disciplina} de acordo com seu código(sigla/número) ou nome
	 * 
	 * @param codigoNome
	 * @return
	 */
	public List<Disciplina> findCodigoNome(String codigoNome, Long idProgramaIes){
		String hql = "SELECT disciplina " +
				"FROM Disciplina disciplina " +
				"WHERE " +
				"(UPPER(disciplina.nome) LIKE '%" + codigoNome.toUpperCase() +
				"%' OR CONCAT(disciplina.sigla, disciplina.numero) LIKE '%" + codigoNome.toUpperCase() + "%')";
		
		if(idProgramaIes != null && idProgramaIes > 0)
			hql += " AND disciplina.programaInstituicao.id = :idProgramaIes ";
		
		hql += "ORDER BY disciplina.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idProgramaIes != null && idProgramaIes > 0)
			q.setParameter("idProgramaIes", idProgramaIes);
		
		@SuppressWarnings("unchecked")
		List<Disciplina> disciplinas = q.getResultList();
		
		return disciplinas;
	}
	
	/**
	 * Procura a {@link Disciplina} baseado na sigla, número e programa
	 * 
	 * @param sigla
	 * @param numero
	 * @param idPrograma
	 * @return
	 */
	public Disciplina findBySiglaNumeroPrograma(String sigla, String numero, long idPrograma){
		String sql = 	" SELECT disciplina.id_disciplina, disciplina.nm_disciplina, " +
						" disciplina.sg_disciplina, disciplina.nr_disciplina " +
						" FROM PPG_ONLINE.disciplina disciplina " +
						" WHERE disciplina.id_programa = :idPrograma " +
						" AND UPPER(disciplina.sg_disciplina) = :sigla " +
						" AND UPPER(disciplina.nr_disciplina) = :numero ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("sigla", sigla.toUpperCase());
		q.setParameter("numero", numero.toUpperCase());
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Disciplina d = new Disciplina();
			d.setId(((BigDecimal)obj[i++]).longValue());
			d.setNome((String) obj[i++]);
			d.setSigla((String) obj[i++]);
			d.setNumero((String)obj[i++]);
			
			return d;
		}
		
		return null;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das {@link Disciplina}
	 * @param idPrograma
	 * @param idIes
	 * @param nomeDisciplina
	 * @param idGrauAcademico
	 * @param inicio
	 * @param fim
	 * @param paginacao
	 * @return
	 */
	public List<Disciplina> findGeral(Long idPrograma, Long idIes, String nomeDisciplina, Long idGrauAcademico, Date inicio, Date fim, PaginacaoListagem paginacao, boolean disciplinasAtivas){
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean whereDisciplina = (nomeDisciplina != null && !nomeDisciplina.isEmpty() ? true : false);
		boolean whereGrauAcademico = (idGrauAcademico != null && idGrauAcademico > 0 ? true : false);
		boolean wherePeriodo = ( !ValidatorUtil.isEmpty(inicio) && !ValidatorUtil.isEmpty(fim));
		
		String select = " SELECT distinct d.id, d.nome, d.creditos, d.dataInclusao, d.dataExclusao ";
		
		String hql = " FROM Disciplina d  " +
					 " JOIN d.disciplinasCurso disciplinaCurso " +
					 " JOIN disciplinaCurso.curso cur " +
					 " JOIN d.programaInstituicao progIes " +
					 " JOIN progIes.programa prog " +
					 " JOIN progIes.instituicaoEnsino ies " +
					 " WHERE (1=1) ";
		String ordem = " ORDER BY regexp_substr(d.nome, '[A-Z].*$'), d.creditos, d.dataInclusao, d.dataExclusao ";
		
		if(wherePrograma)
			hql += " AND prog.id = :idPrograma ";
		
		if(whereDisciplina)
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("d.nome", ":nomeDisciplina") + " ";
		
		if(whereGrauAcademico)
			hql +=" AND cur.grauAcademico.id = :idGrauAcademico ";
		
		if(whereIes)
			hql +=" AND ies.id = :idIes ";
		
		if(wherePeriodo){
			hql += " AND (d.dataInclusao BETWEEN :inicio AND :fim) ";
			hql += " AND (d.dataExclusao BETWEEN :inicio AND :fim) ";
		} else if(!ValidatorUtil.isEmpty(inicio))
			hql += " AND d.dataInclusao >= :inicio ";
		else if(!ValidatorUtil.isEmpty(fim))
			hql += " AND d.dataExclusao <= :fim ";
				
		if(disciplinasAtivas){
			hql += "AND (d.dataExclusao IS NULL OR d.dataExclusao >= SYSDATE) ";
		}		
		Query q = getEntityManager().createQuery(select + hql + ordem) ;
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereDisciplina)
			q.setParameter("nomeDisciplina", "%"+nomeDisciplina.toUpperCase()+"%");
		
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePeriodo){
			q.setParameter("inicio", inicio);
			q.setParameter("fim", fim);
		} else if(!ValidatorUtil.isEmpty(inicio))
			q.setParameter("inicio", inicio);
		else if(!ValidatorUtil.isEmpty(fim))
			q.setParameter("fim", fim);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(distinct d.id)  " + hql);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereDisciplina)
				count.setParameter("nomeDisciplina", "%"+nomeDisciplina.toUpperCase()+"%");
			
			if(whereGrauAcademico)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePeriodo){
				count.setParameter("inicio", inicio);
				count.setParameter("fim", fim);
			} else if(!ValidatorUtil.isEmpty(inicio))
				count.setParameter("inicio", inicio);
			else if(!ValidatorUtil.isEmpty(fim))
				count.setParameter("fim", fim);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Disciplina> disciplinas = new ArrayList<Disciplina>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			
			int j = 0;
			
			Disciplina disciplina = new Disciplina();
			
			disciplina.setId((Long) obj[j++]);
			disciplina.setNome((String) obj[j++]);
			disciplina.setCreditos((int) obj[j++]);
			disciplina.setDataInclusao((Date) obj[j++]);
			disciplina.setDataExclusao((Date) obj[j++]);
			
			disciplinas.add(disciplina);
		}
		
		if(!ValidatorUtil.isEmpty(disciplinas))
			return preencherColecoesDisciplina(disciplinas);
		
		return disciplinas;
	}
	
	/**
	 * Método responsável por preencher as coleções de {@link Disciplina}
	 * 
	 * @param disciplinas
	 * @return
	 */
	public List<Disciplina> preencherColecoesDisciplina(List<Disciplina> disciplinas){
		String select = " SELECT distinct d.id, cur.id, cur.nome, " +
						" grauAcademico.id,  grauAcademico.nome, " +
						" disciplinaCurso.id, " +
						" cur.equivalenciaCreditoCargaHoraria  ";
		
		String hql = " FROM DisciplinaCurso disciplinaCurso  " +
					 " JOIN disciplinaCurso.disciplina d " +
					 " JOIN disciplinaCurso.curso cur " +
					 " JOIN d.programaInstituicao progIes " +
					 " JOIN progIes.programa prog " +
					 " JOIN cur.grauAcademico grauAcademico " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("d.id", disciplinas);
		
		Query q = getEntityManager().createQuery(select + hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista) {
			
			int j = 0;
			
			long idDisciplina = (Long) obj[j++];
			
			/** Pegando o index do elemento */
			int index = -1;
			for(Disciplina d : disciplinas){
				index++;
				if(d.getId() == idDisciplina){
					break;
				}
			}
			
			long idCurso = (Long) obj[j++];
			String nmCurso = (String) obj[j++];
			long idGrauAcademico = (Long) obj[j++];
			String nmGrauAcademico = (String) obj[j++];
			long idDisciplinaCurso = (Long) obj[j++];
			long eqCargaHoraria = (Long) obj[j++];;
			
			DisciplinaCurso discCurso = new DisciplinaCurso();
			discCurso.setId(idDisciplinaCurso);
			discCurso.getCurso().setId(idCurso);
			discCurso.getCurso().setNome(nmCurso);
			discCurso.getCurso().getGrauAcademico().setId(idGrauAcademico);
			discCurso.getCurso().getGrauAcademico().setNome(nmGrauAcademico);
			discCurso.getCurso().setEquivalenciaCreditoCargaHoraria(eqCargaHoraria);
			
			if(disciplinas.get(index).getDisciplinasCurso() == null)
				disciplinas.get(index).setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
			
			if(!disciplinas.get(index).getDisciplinasCurso().contains(discCurso))
				disciplinas.get(index).getDisciplinasCurso().add(discCurso);
			
		}
		
		return  disciplinas;
	}
	
	/**
	 * Responsável por recuperar todas as {@link Disciplina} de um programa de uma instituição.
	 * 
	 * @param idProgramaIes
	 * @return
	 */
	public List<Disciplina> findAllByProgramaIes(long idProgIes, long idProg, Integer ano){
		
		boolean whereProgIes = idProgIes > 0;
		boolean whereProg = idProg > 0;
		boolean whereAno = !ValidatorUtil.isEmpty(ano);
		
		String hql = 	" SELECT d.id, d.numero, d.bibliografia, d.ementa, d.nome, d.creditos, d.sigla, d.dataInclusao, d.dataExclusao " +
						" FROM Disciplina d " +
						" JOIN d.programaInstituicao programaInstituicao " +
						" JOIN programaInstituicao.programa programa " +
						" WHERE 1 = 1 ";
		
		if(whereProgIes) {
			hql += " AND programaInstituicao.id = :idProgIes ";
		}
		
		if(whereProg) {
			hql += " AND programa.id = :idProg ";
		}
		
		if(whereAno){
			hql += " AND EXTRACT(YEAR FROM d.dataInclusao ) <= :ano ";
			hql += " AND (EXTRACT(YEAR FROM d.dataExclusao ) >= :ano " +
					" OR d.dataExclusao IS NULL) ";
		}
		
		hql += " ORDER BY d.nome asc ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idProgIes > 0)
			q.setParameter("idProgIes", idProgIes);
		
		if(idProg > 0)
			q.setParameter("idProg", idProg);

		if(whereAno)
			q.setParameter("ano", ano);
		
		List<Disciplina> disciplinas =  new ArrayList<Disciplina>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Disciplina d = new Disciplina();
			d.setId((Long)obj[i++]);
			d.setNumero((String)obj[i++]);
			d.setBibliografia((String)obj[i++]);
			d.setEmenta((String)obj[i++]);
			d.setNome((String)obj[i++]);
			d.setCreditos((Integer)obj[i++]);
			d.setSigla((String)obj[i++]);
			d.setDataInclusao((Date)obj[i++]);
			d.setDataExclusao((Date)obj[i++]);
			
			disciplinas.add(d);
		}
		return disciplinas;
	}
	
	/**
	 * Retorna as {@link Disciplina} baseado no programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Disciplina> findDisciplinaByProgramaIes(Long idProgramaIes, Long idPrograma, Long idIes, Long idDisciplina, Long idCurso, Integer anoBase){
		
		Boolean whereProgIes = idProgramaIes != null && idProgramaIes > 0;
		Boolean whereProg = idPrograma != null && idPrograma > 0;
		Boolean whereIes = idIes != null && idIes > 0;
		Boolean whereDisciplina = idDisciplina != null && idDisciplina > 0;
		boolean whereCurso = idCurso != null && idCurso > 0;
		boolean whereAno = anoBase != null;
		
		
		String hql = 	" SELECT distinct disciplina.id, "	+
						" disciplina.nome, disciplina.sigla, disciplina.numero, disciplina.dataInclusao " +
						" FROM DisciplinaCurso dc " +
						" INNER JOIN dc.disciplina disciplina " +
						" INNER JOIN dc.curso curso " +
						" INNER JOIN dc.programaInstituicao pies " +
						" INNER JOIN pies.instituicaoEnsino ies " +
						" INNER JOIN pies.programa prog " +
						" WHERE 1 = 1 ";
		
		
		if(whereProgIes) {
			hql+= " AND pies.id = :idProgramaIes ";
		}
		
		if(whereIes) {
			hql+= " AND ies.id = :idIes ";
		}
		
		if(whereProg) {
			hql+= " AND prog.id = :idPrograma ";
		}
		
		if(whereDisciplina) {
			hql+= " AND disciplina.id = :idDisciplina ";
		}
		
		if(whereCurso) {
			hql += " AND curso.id = :idCurso ";
		}
		
		if(whereAno){
			hql += " AND EXTRACT(YEAR FROM disciplina.dataInclusao) <= :anoBase ";
			hql += " AND ((EXTRACT(YEAR FROM disciplina.dataExclusao)) >= :anoBase OR disciplina.dataExclusao IS NULL)";			
		}
		
		hql += " ORDER BY disciplina.nome  ";
		
		Query q = getEntityManager().createQuery(hql);
		
		
		if(whereProgIes) {
			q.setParameter("idProgramaIes", idProgramaIes);
		}
		
		if(whereIes) {
			q.setParameter("idIes", idIes);
		}
		
		if(whereProg) {
			q.setParameter("idPrograma", idPrograma);
		}
		
		if(whereDisciplina) {
			q.setParameter("idDisciplina", idDisciplina);
		}
		
		if(whereCurso) {
			q.setParameter("idCurso", idCurso);
		}
		
		if(whereAno)
			q.setParameter("anoBase", anoBase);
		
		List<Disciplina> disciplinas = new ArrayList<Disciplina>();
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList(); 

		for (Object[] obj : resultados) {
			int i = 0;					
			
			Disciplina d = new Disciplina();
			d.setId((Long)(obj[i++]));			
			d.setNome((String)obj[i++]);
			d.setSigla((String)obj[i++]);
			d.setNumero((String)obj[i++]);
			d.setDataInclusao((Date)obj[i++]);
			
			disciplinas.add(d);
		}
		
		
		return disciplinas;
	}
	
	/**
	 * Retorna o número total de {@link Disciplina} passando o id do do programa e da Instituição
	 * de Ensino e o ano de Referência
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @return
	 */
	
	public int findTotalDisciplinas(long idPrograma, long idIes, int anoReferencia) {
		
		String sql = 	" SELECT count (distinct  disc.id_disciplina) " + 
						
						" FROM ppg_online.disciplina disc   " +
						" INNER JOIN ppg_gestao.programa_instituicao_ensino progIes 	ON (progIes.ID_PROGRAMA_INSTITUICAO_ENSINO =  disc.id_programa_instituicao_ensino) " +  
						" INNER JOIN ppg_gestao.programa_ppg prog 	ON (progIes.id_programa = prog.id_programa)   " +
						" INNER JOIN corporativo.instituicao_ensino ies 	ON (ies.id_instituicao_ensino = progIes.id_instituicao_ensino) " +  
						" INNER JOIN corporativo.pessoa pesIes 	ON (ies.id_instituicao_ensino = pesIes.id_pessoa)   " +
						" INNER JOIN ppg_online.disciplina_curso discCur 	ON (discCur.id_disciplina = disc.id_disciplina) " + 
						
						" WHERE EXTRACT(YEAR FROM prog.DT_CADASTRO) <= :anoReferencia " +
						" AND EXTRACT(YEAR FROM disc.dh_inicio) <= :anoReferencia " +
						" AND ( " +
						"	EXTRACT(YEAR FROM disc.dh_fim ) >= :anoReferencia " +
						"	OR disc.dh_fim IS NULL" +
						" ) ";
		
		if (idPrograma > 0)
			sql += " AND prog.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("anoReferencia", anoReferencia);
		
		if (idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}

	/**
	 * Método responsável pela consulta de Disciplinas no banco no portal público
	 * @param idPrograma
	 * @param nomeDisc
	 * @param idGrauAcademico
	 * @param dataInicio
	 * @param dataFim
	 * @param paginacaoListagem
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<HashMap<String, Object>> consultaPUBLICO(long idPrograma,String nomeDisc, long idGrauAcademico, Date dataInicio, Date dataFim, PaginacaoListagem paginacaoListagem) throws IOException, SQLException {
		boolean wherePeriodo = (!ValidatorUtil.isEmpty(dataInicio) && !ValidatorUtil.isEmpty(dataFim));

		String select = " SELECT DISTINCT disciplina.id_disciplina, disciplina.nm_disciplina, disciplina.sg_disciplina, disciplina.nr_disciplina, " +
				"disciplina.qt_credito, disciplina.dh_inicio, disciplina.dh_fim ";
					
		String sql =	" FROM ppg_online.disciplina disciplina " +
						" WHERE disciplina.id_programa = :idPrograma ";
		
		if(idGrauAcademico > 0){
			sql += 	" AND disciplina.id_disciplina IN (	" +
					"		SELECT discCurso.id_disciplina FROM ppg_online.disciplina_curso discCurso " +
					"		JOIN curso.curso_ppg curso ON curso.id_curso = discCurso.id_curso " +
					"		WHERE curso.id_grau_academico = :idGrauAcademico " +
					"		AND discCurso.id_programa = :idPrograma" +
					" ) ";
		}
		
		if(nomeDisc != null && !nomeDisc.equals("")){
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("disciplina.nm_disciplina", "'%' || :nomeDisc || '%'") + " ";
		}
		
		if(wherePeriodo){
			sql += " AND (disciplina.dh_inicio BETWEEN :dataInicio AND :dataFim) ";
			sql += " AND (disciplina.dh_fim BETWEEN :dataInicio AND :dataFim) ";			
		} else if(!ValidatorUtil.isEmpty(dataInicio))
			sql += " AND (disciplina.dh_inicio >= :dataInicio) ";
		else if(!ValidatorUtil.isEmpty(dataFim))
			sql += " AND (disciplina.dh_fim <= :dataFim) ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		
		
		if(idGrauAcademico > 0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(nomeDisc != null && !nomeDisc.equals(""))
			q.setParameter("nomeDisc", nomeDisc);
		
		if(wherePeriodo){
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		} else if(!ValidatorUtil.isEmpty(dataInicio))
			q.setParameter("dataInicio", dataInicio);
		else if(!ValidatorUtil.isEmpty(dataFim))
			q.setParameter("dataFim", dataFim);
		
		if(paginacaoListagem != null){
			Query count = getEntityManager().createNativeQuery(" SELECT Count( distinct disciplina.id_disciplina) " + sql);
			count.setParameter("idPrograma", idPrograma);
			
			
			if(idGrauAcademico > 0)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(nomeDisc != null && !nomeDisc.equals(""))
				count.setParameter("nomeDisc", nomeDisc);
			
			if(wherePeriodo){
				count.setParameter("dataInicio", dataInicio);
				count.setParameter("dataFim", dataFim);
			} else if(!ValidatorUtil.isEmpty(dataInicio))
				count.setParameter("dataInicio", dataInicio);
			else if(!ValidatorUtil.isEmpty(dataFim))
				count.setParameter("dataFim", dataFim);
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}
		
		List<HashMap<String, Object>> disciplinas = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			HashMap<String, Object> disciplina = new HashMap<>();
			disciplina.put("id", ((BigDecimal)obj[i++]).longValue());
			disciplina.put("nome", ((String)(obj[i++])));
			disciplina.put("sigla", ((String)(obj[i++])));
			disciplina.put("numero", ((String)(obj[i++])));
			disciplina.put("creditos",((BigDecimal)obj[i++]).intValue());
			disciplina.put("dataInclusao", (Date)obj[i++]);
			disciplina.put("dataExclusao", (Date)obj[i++]);
			
			disciplinas.add(disciplina);
		}
	
		return disciplinas;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Disciplinas
	 * 
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public long findQuantitativoDisciplina (long idPrograma){
		
		String select = "SELECT COUNT(DISTINCT disciplina.id_disciplina) ";
		
		String sql =	" FROM ppg_online.disciplina disciplina " +
				" WHERE disciplina.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Método responsável pela visualção de informações referente a Disciplina no portal público
	 * 
	 * @param idDisciplina
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public HashMap<String, Object> vizualizarPUBLICO(long idDisciplina) throws IOException, SQLException{
		HashMap<String, Object> disciplina = new HashMap<>();
		
		String select = " SELECT disciplina.id_disciplina, disciplina.nm_disciplina, disciplina.sg_disciplina, " +
						" disciplina.nr_disciplina, disciplina.qt_credito, disciplina.dh_inicio, disciplina.dh_fim, disciplina.in_obrigatoria, " +
						" disciplina.tx_ementa, disciplina.tx_bibliografia, programa.nm_programa, programa.CD_PROGRAMA_PPG, pessoaIes.nm_pessoa, " +
						" curso.id_curso, curso.nm_curso, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" curso.QT_CREDITO_CARGA_HORARIA ";
		
		String sql =	" FROM ppg_online.disciplina disciplina " +
						
						//Programa e Instituicao de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino programa_ies " +
						"	ON disciplina.id_programa_instituicao_ensino = programa_ies.id_programa_instituicao_ensino" +
						" JOIN CORPORATIVO.instituicao_ensino ies " +
						"	ON ies.id_instituicao_ensino = programa_ies.id_instituicao_ensino " +
						" JOIN CORPORATIVO.pessoa pessoaIes " +
						"	ON pessoaies.id_pessoa = ies.id_instituicao_ensino " +
						" JOIN ppg_gestao.programa_ppg programa " +
						"	ON programa_ies.id_programa = programa.id_programa " +
						
						" JOIN ppg_online.disciplina_curso disciplina_curso ON disciplina.id_disciplina = disciplina_curso.id_disciplina" +
						" JOIN curso.curso_ppg curso ON disciplina_curso.id_curso = curso.id_curso " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
			 			
			 			" WHERE disciplina.id_disciplina = :idDisciplina ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idDisciplina", idDisciplina);
		
		List<HashMap<String, Object>> cursos = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		int creditos = 0;
		for(Object[] obj : lista){
			int i = 0;
			
			if(!disciplina.containsKey("id")){
				disciplina.put("id", ((BigDecimal)obj[i++]).longValue());
				disciplina.put("nome", ((String)(obj[i++])));
				disciplina.put("sigla", ((String)(obj[i++])));
				disciplina.put("numero", ((String)(obj[i++])));
				creditos = ((BigDecimal)obj[i++]).intValue();
				disciplina.put("creditos", creditos);
				disciplina.put("dataInclusao", (Date)obj[i++]);
				disciplina.put("dataExclusao", (Date)obj[i++]);
				disciplina.put("obrigatoria",  ((BigDecimal)obj[i++]).longValue() == 1 ? Boolean.TRUE : Boolean.FALSE);
				disciplina.put("ementa", parseString(obj[i++]));
				disciplina.put("bibliografia", parseString(obj[i++]));
				disciplina.put("nomePrograma", ((String)(obj[i++])));
				disciplina.put("cdPrograma", ((String)(obj[i++])));
				disciplina.put("ies", ((String)(obj[i++])));
			}else{
				i += 13;
			}
			HashMap<String, Object> curso = new HashMap<>(); 
			
			curso.put("idCurso", ((BigDecimal)obj[i++]).intValue());
			curso.put("nomeCurso", ((String)(obj[i++])));
			
			GrauAcademico grau = new GrauAcademico(parseLong(obj[i++]));
			grau.setNome(parseString(obj[i++]));
			curso.put("nmGrauAcademicoCurso", grau.getDenominacao());
			
			curso.put("cargaHoraria", creditos*((BigDecimal)obj[i++]).intValue());
			cursos.add(curso);
			
		}
		disciplina.put("cursos", cursos);
		
		
		//Buscar areas de concentração
		String selectAras = "SELECT distinct(area.id_area_concentracao_programa), area.nm_area_concentracao_programa ";
		
		String sqlAreas = " FROM ppg_online.disciplina disciplina " +
				" JOIN ppg_online.disciplina_area_concen disc_area " +
				"	ON disciplina.id_disciplina = disc_area.id_disciplina " +
				" JOIN ppg_online.area_concentracao_programa area" +
				"	ON disc_area.id_area_concentracao_programa = area.id_area_concentracao_programa " +
				
	 			
	 			" WHERE disciplina.id_disciplina = :idDisciplina ";
		
		q = getEntityManager().createNativeQuery(selectAras + sqlAreas);
		q.setParameter("idDisciplina", idDisciplina);
		
		List<HashMap<String, Object>> areas = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> listaAreas = q.getResultList();
		for(Object[] obj : listaAreas){
			int i = 0;
			HashMap<String, Object> area = new HashMap<>();
			area.put("id", ((BigDecimal)obj[i++]).longValue());
			area.put("nome", (String)(obj[i++]));
			areas.add(area);
			
		}
		disciplina.put("areas", areas);
		return disciplina;
	}

	public List<Disciplina> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		String projecaoBase = "SELECT disciplina.ID_DISCIPLINA ";
		String sqlBase = " FROM PPG_ONLINE.DISCIPLINA disciplina ";
		String whereBase = " WHERE disciplina.ID_PROGRAMA = :idPrograma " + 
						   " 	AND ( " + 
						   " 			(TRUNC(disciplina.DH_INICIO) <= :data AND (disciplina.DH_FIM IS NULL OR TRUNC(disciplina.DH_FIM) >= :data)) " + 
						   " 			OR TRUNC(disciplina.DH_INICIO) > :data " + 
						   " 		) ";
		
		String orderBase = " ORDER BY disciplina.SG_DISCIPLINA, disciplina.NR_DISCIPLINA ";
		
		String projecao =" SELECT disciplina.ID_DISCIPLINA, " + 
						 " 		  disciplina.SG_DISCIPLINA, " + 
						 " 		  disciplina.NR_DISCIPLINA, " + 
						 " 		  disciplina.NM_DISCIPLINA, " + 
						 " 		  disciplina.QT_CREDITO, " + 
						 " 		  disciplina.IN_OBRIGATORIA, " + 
						 " 		  disciplina.DH_INICIO, " + 
						 " 		  disciplina.DH_FIM, " + 
						 " 		  disciplinaCurso.ID_DISCIPLINA_CURSO, " + 
						 " 		  curso.ID_CURSO, " + 
						 " 		  curso.NM_CURSO, " + 
						 " 		  curso.CD_CURSO_PPG, " + 
						 " 		  grau.ID_GRAU_ACADEMICO, " + 
						 " 		  grau.NM_GRAU_ACADEMICO, " + 
						 " 		  disciplinaArea.ID_DISCIPLINA_AREA_CONCEN, " + 
						 " 		  area.ID_AREA_CONCENTRACAO_PROGRAMA, " + 
						 " 		  area.NM_AREA_CONCENTRACAO_PROGRAMA ";
		
		String join = " JOIN PPG_ONLINE.DISCIPLINA_CURSO disciplinaCurso ON disciplinaCurso.ID_DISCIPLINA = disciplina.ID_DISCIPLINA " + 
				 	  " JOIN CURSO.CURSO_PPG curso ON curso.ID_CURSO = disciplinaCurso.ID_CURSO " + 
				 	  " JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " + 
				 	  " LEFT JOIN PPG_ONLINE.DISCIPLINA_AREA_CONCEN disciplinaArea ON disciplinaArea.ID_DISCIPLINA = disciplina.ID_DISCIPLINA " + 
				 	  " LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = disciplinaArea.ID_AREA_CONCENTRACAO_PROGRAMA ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(projecaoBase+sqlBase+whereBase+orderBase);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("data", data, TemporalType.DATE);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("disciplina.ID_DISCIPLINA", ids)+ " "+orderBase);
			
		} else {
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("data", data, TemporalType.DATE);
		}
		
		List<Object[]> lista = q.getResultList();
		List<Disciplina> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Disciplina disciplina = new Disciplina(parseLong(obj[i++]));
			disciplina.setSigla(parseString(obj[i++]));
			disciplina.setNumero(parseString(obj[i++]));
			disciplina.setNome(parseString(obj[i++]));
			disciplina.setCreditos(parseInteger(obj[i++]));
			disciplina.setObrigatoria(parseBoolean(obj[i++]));
			disciplina.setDataInclusao(parseDate(obj[i++]));
			disciplina.setDataExclusao(parseDate(obj[i++]));
			
			DisciplinaCurso disciplinaCurso = new DisciplinaCurso();
			disciplinaCurso.setId(parseLong(obj[i++]));
			disciplinaCurso.setCurso(new Curso(parseLong(obj[i++])));
			disciplinaCurso.getCurso().setNome(parseString(obj[i++]));
			disciplinaCurso.getCurso().setCodigo(parseString(obj[i++]));
			disciplinaCurso.getCurso().setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			
			DisciplinaAreaConcentracao disciplinaArea = new DisciplinaAreaConcentracao();
			disciplinaArea.setId(parseLong(obj[i++]));
			disciplinaArea.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			disciplinaArea.getAreaConcentracaoPrograma().setNome(parseString(obj[i++]));
			
			disciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
			disciplina.getDisciplinasCurso().add(disciplinaCurso);
			
			disciplina.setDisciplinaAreaConcentracao(new ArrayList<DisciplinaAreaConcentracao>());
			
			if (ValidatorUtil.isNotEmpty(disciplinaArea))
				disciplina.getDisciplinaAreaConcentracao().add(disciplinaArea);
			
			if (!resultado.contains(disciplina))
				resultado.add(disciplina);
			else {
				int index = resultado.indexOf(disciplina);
				
				if (!resultado.get(index).getDisciplinasCurso().contains(disciplinaCurso))
					resultado.get(index).getDisciplinasCurso().add(disciplinaCurso);
				
				if (ValidatorUtil.isNotEmpty(disciplinaArea) && !resultado.get(index).getDisciplinaAreaConcentracao().contains(disciplinaArea))
					resultado.get(index).getDisciplinaAreaConcentracao().add(disciplinaArea);
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Retorna as disciplinas associadas ao projeto minter/dinter.
	 * 
	 * @param idPrograma
	 * @param apenasObrigatorias - [Opcional] Se TRUE, traz apenas as disciplinas obrigatória. Se FALSE, traz todas.
	 * @return
	 */
	public List<Disciplina> findByProgramaExcludeDisciplinasProposta(long idPrograma, List<Long> idsExclusao) {

		String sql = " select disciplina.ID_DISCIPLINA ," + "    disciplina.NR_DISCIPLINA ,"
				+ "    disciplina.SG_DISCIPLINA ," + "    disciplina.NM_DISCIPLINA ," + "    disciplina.QT_CREDITO ,"
				+ "    disciplina.IN_OBRIGATORIA ," + "    disciplina.TX_BIBLIOGRAFIA ," + "    disciplina.TX_EMENTA"
				+ " from PPG_ONLINE.DISCIPLINA disciplina"
				+ " join PPG_GESTAO.PROGRAMA_PPG ppg on ppg.ID_PROGRAMA = disciplina.ID_PROGRAMA"
				+ " where disciplina.ID_PROGRAMA = :idPrograma "
				+ "    and (disciplina.DH_FIM is null or disciplina.DH_FIM >= sysdate) ";

		if (ValidatorUtil.isNotEmpty(idsExclusao))
			sql += " AND " + SQLUtil.gerarStringNotIn("disciplina.id_disciplina", idsExclusao);
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);

		List<Object[]> lista = q.getResultList();
		List<Disciplina> disciplinas = new ArrayList<Disciplina>();

		for (Object[] obj : lista) {

			int i = 0;
			Disciplina disciplina = new Disciplina();
			disciplina.setId(((BigDecimal) obj[i++]).longValue());
			disciplina.setNumero(parseString(obj[i++]));
			disciplina.setSigla(parseString(obj[i++]));
			disciplina.setNome((String) obj[i++]);
			disciplina.setCreditos(((BigDecimal) obj[i++]).intValue());
			disciplina.setObrigatoria(((BigDecimal) obj[i++]).longValue() > 0);
			disciplina.setBibliografia(parseString(obj[i++]));
			disciplina.setEmenta(parseString(obj[i++]));

			// disciplina.setIdDisciplina(((BigDecimal) obj[i++]).longValue());
			// disciplina.setLocalPromotora(((BigDecimal) obj[i++]).longValue() > 0);
			// disciplina.setSelecionado(true);

			disciplinas.add(disciplina);

		}

		return disciplinas;
	}
}
