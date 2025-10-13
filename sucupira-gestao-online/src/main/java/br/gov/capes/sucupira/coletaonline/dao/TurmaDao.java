package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.hql.internal.ast.ASTQueryTranslatorFactory;
import org.hibernate.hql.spi.QueryTranslator;
import org.hibernate.hql.spi.QueryTranslatorFactory;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * Responsável realizar as consultas que diz respeito às turmas
 * 
 * @author Thalisson Muriel
 *
 */
public class TurmaDao extends GenericDao{
	
	private static final long serialVersionUID = 4642301576148293292L;

	/**
	 * Verifica se já existe uma {@link Turma} cadastrada
	 * 
	 * @param idTurma
	 * @param nome
	 * @param ano
	 * @param idRegimeLetivo
	 * @param idDisciplina
	 * @return
	 */
	public boolean existeTurma(long idTurma, String nome, int ano, long idRegimeLetivo, long idDisciplina, long idIes){
		try {
			String hql = 	" SELECT COUNT(turma.id) " +
							" FROM Turma turma " +
							" JOIN turma.turmaDisciplinaCurso turmaDisciplinaCurso " +
							" JOIN turmaDisciplinaCurso.disciplinaCurso disciplinaCurso " +
							" INNER JOIN turma.programaInstituicaoEnsino pIes " +
							" INNER JOIN pIes.instituicaoEnsino ies " +
							" WHERE turma.dataExclusao IS NULL " +
							" AND UPPER(turma.nome) = :nome " +
							" AND turma.ano = :ano " +
							" AND turma.regimeLetivo.id = :idRegimeLetivo " +
							" AND disciplinaCurso.disciplina.id = :idDisciplina " +
							" AND ies.id = :idIes ";
			              
			
			if(idTurma > 0)
				hql += "AND turma.id != :idTurma ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("nome", nome.toUpperCase());
			q.setParameter("ano", ano);
			q.setParameter("idRegimeLetivo", idRegimeLetivo);
			q.setParameter("idDisciplina", idDisciplina);
			q.setParameter("idIes", idIes);
			
			if(idTurma > 0)
				q.setParameter("idTurma", idTurma);
			
			Long turmas = (Long)q.getSingleResult();
			
			if(turmas > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Método responsável por verificar se existe {@link Turma}
	 * 
	 * @param ano
	 * @param periodo
	 * @param nome
	 * @param nrDisciplina
	 * @param sgDisciplina
	 * @param idPrograma
	 * @return
	 */
	public Turma existeTurma(int ano, int periodo, String nome, String nrDisciplina, String sgDisciplina, long idPrograma){
		try{
			String hql = " SELECT turma.id " +
						 " FROM Turma turma " +
						 "  JOIN turma.regimeLetivo regimeLetivo " +
						 " 	JOIN turma.programa programa " +
						 "  JOIN turma.disciplina disciplina " +
						 " WHERE turma.dataExclusao IS NULL " +
						 "  AND disciplina.sigla = :sigla " +
						 "  AND disciplina.numero = :numero " +
						 " 	AND UPPER(turma.nome) = :nome " +
						 " 	AND regimeLetivo.codigoRegimeLetivo = :periodo " +
						 " 	AND turma.ano = :ano " +
						 "  AND programa.id = :idPrograma ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setMaxResults(1);
			q.setParameter("sigla", sgDisciplina);
			q.setParameter("numero", nrDisciplina);
			q.setParameter("nome", nome.toUpperCase());
			q.setParameter("periodo", periodo);
			q.setParameter("ano", ano);
			q.setParameter("idPrograma", idPrograma);
			
			Long idTurma =  (Long) q.getSingleResult();
			if(idTurma > 0){
				Turma turma = new Turma();
				turma.setId(idTurma);
				return turma;
			}
			return null;
		}catch(NoResultException nre){
			return null;
		}
	}
	
	/**
	 * Responsável por realizar uma consulta geral das {@link Turma}
	 * @param periodo
	 * @param ano
	 * @param nomeTurma
	 * @param idDisciplina
	 * @param nomeDocente
	 * @param idPrograma
	 * @param idIes
	 * @param idMinterDinter
	 * @param paginacao
	 * @return
	 */
	public List<Turma> findGeral(int periodo, int ano, String nomeTurma, long idDisciplina, String nomeDocente, long idPrograma, long idIes, long idMinterDinter, long idProgramaIes, 
			int anoInicial, int anoFinal, PaginacaoListagem paginacao) {
		
		boolean whereAno = ano > 0;
		boolean wherePeriodo = periodo > 0;
		boolean whereTurma = isNotEmpty(nomeTurma);
		boolean whereDisciplina = idDisciplina > 0;
		boolean whereDocente = isNotEmpty(nomeDocente);
		boolean wherePrograma = idPrograma > 0;
		boolean whereIes = idIes > 0;
		boolean whereMinterDinter = idMinterDinter > 0;
		boolean whereProgramaIes = idProgramaIes > 0;
		boolean whereAnoInicial = anoInicial > 0;
		boolean whereAnoFinal = anoFinal > 0;
		
		String select = " SELECT DISTINCT turma.id, regimeLetivo.tipoRegimeLetivo.id, regimeLetivo.codigoRegimeLetivo, turma.ano, turma.nome, " +
						" disciplina.nome, disciplina.sigla, disciplina.numero ";
		
		String hql = 	" FROM Turma turma " +
						" INNER JOIN turma.disciplina disciplina " +
						" INNER JOIN turma.programaInstituicaoEnsino pIes " +
						" INNER JOIN pIes.instituicaoEnsino ies " +
						" INNER JOIN turma.turmaDisciplinaCurso turmaDisciplinaCurso " +
						" INNER JOIN turmaDisciplinaCurso.disciplinaCurso disciplinaCurso " +
						" INNER JOIN disciplinaCurso.curso curso " +
						" INNER JOIN turma.docentesTurma docenteTurma " +
						" INNER JOIN docenteTurma.relacionamento relPessoaDocente " +
						" INNER JOIN relPessoaDocente.subPapel subPapel " +
						" INNER JOIN subPapel.pessoa pessoa " +						
						" INNER JOIN turma.regimeLetivo regimeLetivo "+
						" LEFT JOIN turma.minterDinter minterDinter  " +
						" WHERE turma.dataExclusao IS NULL ";
		
		if(whereMinterDinter)
			hql += "AND minterDinter.id = :idMinterDinter ";
		
		if(whereAno)
			hql += "AND turma.ano = :ano ";
		
		if(wherePeriodo)
			hql += " AND regimeLetivo.codigoRegimeLetivo = :periodo ";
		
		if(whereTurma)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("turma.nome", ":nomeTurma") + " ";
		
		if(whereDisciplina)
			hql += "AND disciplina.id = :idDisciplina ";
		
		if(whereDocente)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nmPessoa", ":nomeDocente ") + " ";
		
		if (whereProgramaIes)
			hql += "AND turma.programaInstituicaoEnsino.id = :idProgramaIes ";
		else if(wherePrograma)
			hql += "AND turma.programa.id = :idPrograma ";
		
		if(whereIes)
			hql += " AND ies.id = :idIes ";
		
		if(whereAnoInicial)
			hql += " AND turma.ano >= :anoInicial";
		
		if(whereAnoFinal)
			hql += " AND turma.ano <= :anoFinal";
		
		hql += " ORDER BY disciplina.nome, disciplina.sigla, disciplina.numero ";
		
		Query q = getEntityManager().createQuery(select+hql);
		
		if(whereMinterDinter)
			q.setParameter("idMinterDinter", idMinterDinter);
		
		if(whereAno)			
			q.setParameter("ano", ano);
		
		if(wherePeriodo)
			q.setParameter("periodo", periodo);			
		
		if(whereTurma)
			q.setParameter("nomeTurma", "%"+nomeTurma.toUpperCase()+"%");
		
		if(whereDisciplina)
			q.setParameter("idDisciplina", idDisciplina);
		
		if(whereDocente)
			q.setParameter("nomeDocente", "%"+nomeDocente.toUpperCase()+"%");
		
		if (whereProgramaIes)
			q.setParameter("idProgramaIes", idProgramaIes);
		else if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(whereAnoInicial)
			q.setParameter("anoInicial", anoInicial);
		
		if(whereAnoFinal)
			q.setParameter("anoFinal", anoFinal);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT turma.id) " + hql);
			
			if(whereMinterDinter)
				count.setParameter("idMinterDinter", idMinterDinter);
				
			if(whereAno){			
				count.setParameter("ano", ano);
			}
			
			if(wherePeriodo){
				count.setParameter("periodo", periodo);			
			}
			
			if(whereTurma)
				count.setParameter("nomeTurma", "%"+nomeTurma.toUpperCase()+"%");
			
			if(whereDisciplina)
				count.setParameter("idDisciplina", idDisciplina);
			
			if(whereDocente)
				count.setParameter("nomeDocente", "%"+nomeDocente.toUpperCase()+"%");
			
			if (whereProgramaIes)
				count.setParameter("idProgramaIes", idProgramaIes);
			else if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(whereAnoInicial)
				count.setParameter("anoInicial", anoInicial);
			
			if(whereAnoFinal)
				count.setParameter("anoFinal", anoFinal);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}

		List<Turma> turmas = new ArrayList<Turma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj: result) {
			int i = 0;
			
			Turma turma = new Turma();
			turma.setRegimeLetivo(new RegimeLetivo());
			turma.setDocentesTurma(new ArrayList<DocenteTurma>());
			turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
		
			turma.setId((Long)obj[i++]);
			turma.getRegimeLetivo().setTipoRegimeLetivo(new TipoRegimeLetivo());
			turma.getRegimeLetivo().getTipoRegimeLetivo().setId(parseLong(obj[i++]));
			turma.getRegimeLetivo().setCodigoRegimeLetivo((Integer)obj[i++]);
			turma.setAno((Integer)obj[i++]);
			turma.setNome((String)obj[i++]);
			turma.getDisciplina().setNome((String)obj[i++]);
			turma.getDisciplina().setSigla((String)obj[i++]);
			turma.getDisciplina().setNumero((String)obj[i++]);
			
			turmas.add(turma);
		}
				
		return turmas;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Turmas 
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoTurma(int ano, long idIes, long idPrograma) {
		boolean whereAno = ano > 0;
		boolean wherePrograma = idPrograma > 0;
		boolean whereIes = idIes > 0;
		
		String select = "SELECT COUNT(DISTINCT turma.id) ";
		
		String hql = 	" FROM Turma turma " +
				" INNER JOIN turma.disciplina disciplina " +
				" INNER JOIN turma.programaInstituicaoEnsino pIes " +
				" INNER JOIN pIes.instituicaoEnsino ies " +
				" INNER JOIN turma.turmaDisciplinaCurso turmaDisciplinaCurso " +
				" INNER JOIN turmaDisciplinaCurso.disciplinaCurso disciplinaCurso " +
				" INNER JOIN disciplinaCurso.curso curso " +
				" INNER JOIN turma.docentesTurma docenteTurma " +
				" INNER JOIN docenteTurma.relacionamento relPessoaDocente " +
				" INNER JOIN relPessoaDocente.subPapel subPapel " +
				" INNER JOIN subPapel.pessoa pessoa " +						
				" INNER JOIN turma.regimeLetivo regimeLetivo "+
				" LEFT JOIN turma.minterDinter minterDinter,  " +
				" ProgramaInstituicaoEnsino ies_principal " +
				" WHERE turma.dataExclusao IS NULL " +
				"   AND ies_principal.programa.id = turma.programa.id " +
				"   AND ies_principal.principal = true ";
		
		if(whereAno)
			hql += "AND turma.ano = :ano ";
		
		if(wherePrograma)
			hql += "AND turma.programa.id = :idPrograma ";
		
		if(whereIes)
			hql += " AND (ies.id = :idIes or ies_principal.instituicaoEnsino.id = :idIes) ";
		
		Query q = getEntityManager().createQuery(select+hql);
		
		if(whereAno)			
			q.setParameter("ano", ano);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		int quant = ((Long) q.getSingleResult()).intValue();
		return quant;
	}
	
	/**
	 * Recupera as {@link Turma} de acordo com um determinado programa e instituição
	 * 
	 * @param idProgramaIes
	 * @param ano
	 * @param idIes 
	 * @return
	 */
	public List<Turma> findByProgramaIes(long idProg, int ano, long idIes){
				
		String hql = 	" SELECT DISTINCT turma.id, turma.nome, regimeLetivo.codigoRegimeLetivo, turma.ano, " +
						" disciplina.nome, disciplina.creditos, disciplina.sigla, disciplina.numero, " +
						" turmaDisciplinaCurso.id, curso.nome, curso.equivalenciaCreditoCargaHoraria, " +
						" grauCurso.id, grauCurso.nome, " +
						" docenteTurma.id, " +
						" docente.id, " +
						" discente.id, " +
						" grauDiscente.id, grauDiscente.nome, " +
						" partExterno.id,  " +
						" docenteTurma.inResponsavel, docenteTurma.cargaHoraria, " +
						" tipoPapel.id, pessoaDocente.id," +
						" pessoaDocente.nmPessoa, pessoaIes.nmPessoa, ies.nmPessoa " +
						
						" FROM Turma turma " +						
						" JOIN turma.regimeLetivo regimeLetivo " +
						" JOIN turma.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.programa prog " +
						" JOIN programaInstituicaoEnsino.instituicaoEnsino ies" +
						
						//Disciplina, Curso
						" JOIN turma.turmaDisciplinaCurso turmaDisciplinaCurso " +
						" JOIN turmaDisciplinaCurso.disciplinaCurso disciplinaCurso " +
						" JOIN disciplinaCurso.curso curso " +
						" JOIN curso.grauAcademico grauCurso " +
						" JOIN disciplinaCurso.disciplina disciplina " +
						
						//Docente
						" JOIN turma.docentesTurma docenteTurma " +
						" LEFT JOIN docenteTurma.discente discente " +
						" LEFT JOIN discente.grauAcademico grauDiscente " +
						" LEFT JOIN docenteTurma.docente docente " +
						" LEFT JOIN docenteTurma.partExterno partExterno " +
						
						//Relacionamento e Pessoa
						" JOIN docenteTurma.relacionamento relacionamentoPessoa " +
						" JOIN relacionamentoPessoa.subPapel subPapel " +
						" JOIN subPapel.tipoPapel tipoPapel " +
						" JOIN subPapel.pessoa pessoaDocente " +
						" JOIN relacionamentoPessoa.superPapel superPapel " +
						" JOIN superPapel.pessoa pessoaIes, " +
						" ProgramaInstituicaoEnsino iesPrincipal " +
					
						" WHERE iesPrincipal.programa.id = prog.id " +
						"   AND iesPrincipal.principal = true " +
						"   AND turma.ano = :ano " +
						"   AND (:idProg IS NULL OR :idProg = 0 OR prog.id = :idProg) " +
						"   AND (:idIes IS NULL " +
						"        OR :idIes = 0 " +
						"        OR iesPrincipal.id = :idIes " +
						"        OR ies.id = :idIes) "; 
		
		hql += " ORDER BY turma.nome, grauCurso.nome, pessoaDocente.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idProg", idProg);
		q.setParameter("ano", ano);
		q.setParameter("idIes", idIes);
		
		List<Turma> turmas = new ArrayList<Turma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Turma t = new Turma();
			t.setId((Long)obj[i++]);
			t.setNome((String)obj[i++]);
			
			t.setRegimeLetivo(new RegimeLetivo());
			t.getRegimeLetivo().setCodigoRegimeLetivo((Integer)obj[i++]);
			t.setAno((Integer)obj[i++]);			
			t.getDisciplina().setNome((String)obj[i++]);
			t.getDisciplina().setCreditos((Integer)obj[i++]);
			t.getDisciplina().setSigla((String)obj[i++]);
			t.getDisciplina().setNumero((String)obj[i++]);
			
			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.setId((Long)obj[i++]);
			tdc.getDisciplinaCurso().setDisciplina(t.getDisciplina());
			tdc.getDisciplinaCurso().getCurso().setNome((String)obj[i++]);
			tdc.getDisciplinaCurso().getCurso().setEquivalenciaCreditoCargaHoraria((Long)obj[i++]);
			tdc.getDisciplinaCurso().getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			tdc.getDisciplinaCurso().getCurso().getGrauAcademico().setNome((String)obj[i++]);
			
			DocenteTurma dt = new DocenteTurma();
			dt.setId((Long)obj[i++]);
			
			Long idDocente = (Long)obj[i++];
			Long idDiscente =  (Long)obj[i++];
			Long idGrauDiscente = (Long)obj[i++];
			String nmGrauDiscente =  (String)obj[i++];
			Long idPartExterno = (Long)obj[i++];
			
			if (idDiscente != null){
				dt.setDiscente(new Discente());
				dt.getDiscente().setGrauAcademico(new GrauAcademico());
				dt.getDiscente().setId(idDiscente);
				dt.getDiscente().getGrauAcademico().setId(idGrauDiscente);
				dt.getDiscente().getGrauAcademico().setNome(nmGrauDiscente);
			}
		
			if (idDocente != null){
				dt.setDocente(new Docente());
				dt.getDocente().setId(idDocente);
			}
			
			if (idPartExterno != null){
				dt.setPartExterno(new ParticipanteProgramaIes());
				dt.getPartExterno().setId(idPartExterno);
			}
			
			
			dt.setInResponsavel((Boolean)obj[i++]);
			dt.setCargaHoraria((Long)obj[i++]);
			dt.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa((Long)obj[i++]));
			dt.getRelacionamento().getPessoa().setId((Long)obj[i++]);
			dt.getRelacionamento().getPessoa().setNmPessoa((String)obj[i++]);
			dt.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			t.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			t.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());
			t.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
			
			if(!turmas.contains(t)){
				t.setDocentesTurma(new ArrayList<DocenteTurma>());
				t.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
				turmas.add(t);
			}
			
			int index = turmas.indexOf(t);
			
			if(!turmas.get(index).getDocentesTurma().contains(dt))
				turmas.get(index).getDocentesTurma().add(dt);
			
			if(!turmas.get(index).getTurmaDisciplinaCurso().contains(tdc))
				turmas.get(index).getTurmaDisciplinaCurso().add(tdc);
		}
		
		return turmas;
	}
	
	/**
	 * Recupera o quantitavo de {@link Turma} existentes
	 * 
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param relacionamentos
	 * @param ano
	 * @return
	 */
	public Map<Long, Integer> findQuantitativoTurma(long idPrograma, 
													long idInstituicaoEnsino, 
													List<Long> relacionamentos, 
													int ano){
		
		String hql = "SELECT COUNT(turma.id), relacionamento.id " +
					" FROM Turma turma " +
					" INNER JOIN turma.programaInstituicaoEnsino pi " +
					" INNER JOIN pi.programa prog " +
					" INNER JOIN pi.instituicaoEnsino ie " +
					" INNER JOIN turma.docentesTurma docenteTurma " +
					" INNER JOIN docenteTurma.relacionamento relacionamento " + 
					" WHERE turma.dataExclusao IS NULL AND turma.ano = :ano ";
		
		
		
		if(!ValidatorUtil.isEmpty(idPrograma))
			hql+=" AND prog.id = :idPrograma ";
		
		if(!ValidatorUtil.isEmpty(idInstituicaoEnsino))
			hql+=" AND ie.id = :idInstituicaoEnsino ";
		
		if(!ValidatorUtil.isEmpty(relacionamentos))
			hql+=" AND " + SQLUtil.gerarStringIn("relacionamento.id", relacionamentos) + " ";
		
		hql+=" GROUP BY relacionamento.id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ano", ano);
		
		if(!ValidatorUtil.isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!ValidatorUtil.isEmpty(idInstituicaoEnsino))
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, Integer> quantitativos = new HashMap<Long, Integer>();
		
		for (Object[] obj: result) {
			int i = 0;
			
			Integer quantidade = Integer.parseInt(obj[i++]+"");
			
			if(quantidade == null)
				quantidade = 0;
			
			Long idRelacionamento = (Long)obj[i++];
			quantitativos.put(idRelacionamento, quantidade);
		}
		
		return quantitativos;
	}
	
	/**
	 * Retorna a quantidade de {@link Turma} ativas baseada no Docente
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @param ano
	 * @param responsavel
	 * @return
	 */
	public Map<Long, Integer> findQuantTurmaAtivasByDocente(long idPessoa, long idPrograma, int ano, boolean responsavel){
		String hql = " SELECT Count(distinct turma.id), turma.programa.id " +
				 	 " FROM DocenteTurma docenteTurma " +
				 	 " JOIN docenteTurma.docente doc " +
				 	 " JOIN doc.categorias dc " +
				 	 " JOIN docenteTurma.relacionamento relacionamentoPessoa " +
				 	 " JOIN relacionamentoPessoa.subPapel subpapel " +
				 	 " JOIN docenteTurma.turma turma " +
				 	 " WHERE subpapel.pessoa.id = :idPessoa " +
				 	 " AND turma.dataExclusao IS NULL " +
				 	 " AND turma.ano = :ano " +
				 	 
					 " AND EXTRACT(YEAR FROM dc.dtInicio) <= :ano " +
					 " AND ( " +
					 "	dc.dtFim IS NULL " +
					 "	OR EXTRACT(YEAR FROM dc.dtFim) >= :ano " +
					 " ) "+
				 	 
				 	 " AND turma.programa.id <> :idPrograma " +
				 	 " AND docenteTurma.inResponsavel = :responsavel " +
				 	 " GROUP BY turma.programa.id ";
		
		Query q = getEntityManager().createQuery(hql);

		//System.out.println(hqlToSql(hql, getCurrentSessionFromConfig()));
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("responsavel", responsavel);
		
		Map<Long, Integer> mapa = new HashMap<Long, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();
		for(Object[] obj: results){
			int i = 0;
			
			Integer quant = Integer.valueOf(((Long)obj[i++]).toString());
			Long idProg = ((Long)obj[i++]);
			
			mapa.put(idProg, quant);
		}
		return mapa;
	}

	/**
	 * HQL to SQL translator
	 */
	private static String hqlToSql(String hqlQueryText, SessionFactory sessionFactory) {
		if (hqlQueryText != null && hqlQueryText.trim().length() > 0
				&& sessionFactory != null) {
			final QueryTranslatorFactory translatorFactory = new ASTQueryTranslatorFactory();
			final SessionFactoryImplementor factory = (SessionFactoryImplementor) sessionFactory;
			final QueryTranslator translator = translatorFactory
					.createQueryTranslator(hqlQueryText, hqlQueryText,
							Collections.EMPTY_MAP, factory);
			translator.compile(Collections.EMPTY_MAP, false);
			return translator.getSQLString();
		}
		return null;
	}


	public static SessionFactory getCurrentSessionFromConfig() {
		// SessionFactory in Hibernate 5 example
		Configuration config = new Configuration();
		config.configure();
		// local SessionFactory bean created
		SessionFactory sessionFactory = config.buildSessionFactory();
		Session session = sessionFactory.getCurrentSession();
		return sessionFactory;
	}
	
	/**
	 * Recupera o número total de {@link Turma}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param minterDinter
	 * @param ano
	 * @return
	 */
	public int findTotalTurmas(long idPrograma, long idIes, Boolean minterDinter, long ano) {
		
		String sql =  "	SELECT count ( DISTINCT turma.id_turma ) " +
				"	FROM   ppg_online.turma turma  " +
				"	JOIN ppg_online.disciplina disciplina	ON disciplina.id_disciplina =  	turma.id_disciplina " +
				"	JOIN ppg_online.turma_disciplina_curso tdc ON tdc.id_turma =  turma.id_turma " +
				"	JOIN ppg_gestao.regime_letivo regime 	ON (turma.id_tipo_regime_letivo =  regime.id_tipo_regime_letivo AND turma.cd_regime_letivo =  regime.cd_regime_letivo)  " +
				"   JOIN ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = turma.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
				"	LEFT JOIN ppg_gestao.minter_dinter prog_minter ON turma.id_minter_dinter =  prog_minter.id_minter_dinter " +
				"	WHERE  turma.dh_fim IS NULL " +
				"	AND turma.id_programa = :idPrograma " +
				"   AND turma.an_turma = :ano ";
		
		if(idIes > 0)
			sql += " AND pIes.id_instituicao_ensino = :idIes ";
 
		if( ! ValidatorUtil.isEmpty(minterDinter)) {
			if(minterDinter) {			
				sql += " AND turma.id_minter_dinter IS NOT NULL ";
			} else {
				sql += " AND turma.id_minter_dinter IS NULL ";
			}
		}	
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}
	
	/**
	 * Verifica se os Docentes não pertencetes ao programa de pós-graduação
	 * 
	 * @param relacionamentos
	 * @param idPrograma
	 * @return
	 */
	public boolean existeDocenteNaoPertencentePrograma(Collection<RelacionamentoPessoa> relacionamentos, long idPrograma){

		String sql = 	" SELECT DISTINCT relacionamento.id_relacionamento, docente.id_docente, " +
						" discente.id_discente, participante_ppg_ies.ID_PARTICIPANTE_PPG_IES " +
						
						" FROM corporativo.relacionamento_pessoa relacionamento " +
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa = :idPrograma " +
					
					  	" LEFT JOIN ppg_online.docente docente ON (docente.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino " +
					  	"											 and relacionamento.id_relacionamento = docente.id_relacionamento) " +
					  	" LEFT JOIN ppg_online.discente_ies dis_ies on (dis_ies.id_relacionamento = relacionamento.id_relacionamento) " +
					  	" LEFT JOIN ppg_online.discente discente ON ( discente.id_discente = dis_ies.id_discente " +
					  	"												and discente.id_programa = :idPrograma ) " +
					
					  	" LEFT JOIN ppg_online.participante_ppg_ies participante_ppg_ies ON ( participante_ppg_ies.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino " +
					  	" 																	and relacionamento.id_relacionamento = participante_ppg_ies.id_relacionamento) " +
					
					  	" WHERE " + SQLUtil.gerarStringInPersistDB("relacionamento.id_relacionamento", relacionamentos) ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		HashMap<Long, Boolean> mapa = new HashMap<Long, Boolean>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			long idRelacionamento = ((BigDecimal)obj[i++]).longValue();
			Object idDocente = obj[i++];
			Object idDiscente = obj[i++];
			Object idParticipante = obj[i++];
			
			if(!mapa.containsKey(idRelacionamento) || !mapa.get(idRelacionamento))
				mapa.put(idRelacionamento, !(idDocente == null && idDiscente == null && idParticipante == null));
		}
		
		for(Long key : mapa.keySet()){
			if(!mapa.get(key))
				return true;
		}
		
		return false;
	}
	
	/**
	 * Recupera o número total de {@link Turma} para uma lista de Ies e de Programas
	 * 
	 * @param idsPrograma
	 * @param idsIes
	 * @param minterDinter
	 * @param ano
	 * @param allProgramas 
	 * @return
	 */
	public Map<Long, Map<Long,Long>> findTotalTurmas(List<Long> idsPrograma, List<Long> idsIes, Boolean minterDinter, long ano, boolean allProgramas) {
		
		String sql =  "	SELECT DISTINCT pIes.id_instituicao_ensino, turma.id_programa, count ( DISTINCT turma.id_turma ) " +
				"	FROM   ppg_online.turma turma  " +
				"	inner join ppg_online.disciplina disciplina	ON disciplina.id_disciplina =  	turma.id_disciplina " +
				"	inner join ppg_online.turma_disciplina_curso tdc ON tdc.id_turma =  turma.id_turma " +
				"	inner join ppg_gestao.regime_letivo regime 	ON turma.id_tipo_regime_letivo =  regime.id_tipo_regime_letivo 	AND turma.cd_regime_letivo =  regime.cd_regime_letivo  " +
				"	left outer join ppg_gestao.minter_dinter prog_minter ON turma.id_minter_dinter =  prog_minter.id_minter_dinter " +
				"   inner join ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = turma.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
				"	WHERE  ( turma.dh_fim IS NULL )  " +
				"   AND turma.an_turma = :ano ";
		
		if(!allProgramas)
			sql +=	"	AND " + SQLUtil.gerarStringIn("pIes.id_instituicao_ensino",idsIes) + 
				"	AND " + SQLUtil.gerarStringIn("turma.id_programa",idsPrograma);
 
		
		
		if( ! ValidatorUtil.isEmpty(minterDinter)) {
			if(minterDinter) {			
				sql += " and turma.id_minter_dinter is not null ";
			} else {
				sql += " and turma.id_minter_dinter is null ";
			}
		}
		
		sql += "   GROUP BY pIes.id_instituicao_ensino, turma.id_programa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		Map<Long, Map<Long,Long>> mapa = new HashMap<Long, Map<Long,Long>>();
		
		if(!lista.isEmpty()){
			Long idIes = null;
			Long idIesAtual = ((BigDecimal)((Object[])lista.get(0))[0]).longValue();
			Long idPrograma = null;
			Long TotalParticipantes = null;
			
			Map<Long, Long> aux = new HashMap<Long, Long>();
			
			for(int i = 0; i < lista.size(); i++){
				
				Object[] obj = (Object[])lista.get(i);
				int j = 0;
				
				idIes = ((BigDecimal)obj[j++]).longValue();
				idPrograma = ((BigDecimal)obj[j++]).longValue();
				TotalParticipantes = ((BigDecimal)obj[j++]).longValue();
				
				if(idIesAtual.equals(idIes)){
					if(! aux.containsKey(idPrograma))
						aux.put(idPrograma, TotalParticipantes);
				}else{
					if( ! mapa.containsKey(idIesAtual)) {
						mapa.put(idIesAtual, aux);
					}
					idIesAtual = idIes;
					aux = new HashMap<Long, Long>();
				}
			}
			
			if( ! mapa.containsKey(idIes)) {
				mapa.put(idIes, aux);
			}
		}

		return mapa;
	}
	
	public List<Turma> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		
		String projecaoBase = "SELECT turma.ID_TURMA AS ID_TURMA ";
		
		String sqlBase = " FROM PPG_ONLINE.TURMA turma ";
		
		String whereBase = " WHERE turma.ID_PROGRAMA = :idPrograma " +
						   "	AND ((TRUNC(turma.DH_INICIO) <= :data AND (turma.DH_FIM IS NULL OR TRUNC(turma.DH_FIM) >= :data))" +
						   "		OR TRUNC(turma.DH_INICIO) > :data) ";
		
		String orderBase = " ORDER BY turma.CD_REGIME_LETIVO, turma.AN_TURMA";
		
		String projecao = " SELECT turma.ID_TURMA, turma.CD_REGIME_LETIVO, turma.AN_TURMA, turma.TX_SUB_TITULO, turma.DH_INICIO, turma.DH_FIM, " +
						  "		  turmaDisciplina.ID_DISCIPLINA, turmaDisciplina.NM_DISCIPLINA, turmaDisciplina.ID_CURSO, turmaDisciplina.NM_CURSO, " +
						  "		  turmaDisciplina.ID_GRAU_ACADEMICO, turmaDisciplina.NM_GRAU_ACADEMICO, turmaDisciplina.ID_TURMA_DISCIPLINA_CURSO, " +
				 		  "		  docenteTurma.ID_DOCENTE_TURMA, docenteTurma.IN_RESPONSAVEL, docenteTurma.ID_RELACIONAMENTO, docenteTurma.ID_PAPEL_PESSOA, " +
				 		  "		  docenteTurma.ID_TIPO_PAPEL, docenteTurma.ID_PESSOA, docenteTurma.NM_PESSOA ";
		
		String join = "	LEFT JOIN (" +
					  "		SELECT turmaDisciplina.ID_TURMA, disciplina.ID_DISCIPLINA, disciplina.NM_DISCIPLINA, " +
					  "			   curso.ID_CURSO, curso.NM_CURSO, grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, turmaDisciplina.ID_TURMA_DISCIPLINA_CURSO " +
					  "		FROM PPG_ONLINE.TURMA_DISCIPLINA_CURSO turmaDisciplina " +
					  "			JOIN PPG_ONLINE.DISCIPLINA_CURSO disciplinaCurso ON disciplinaCurso.ID_DISCIPLINA_CURSO = turmaDisciplina.ID_DISCIPLINA_CURSO " +
					  "			JOIN PPG_ONLINE.DISCIPLINA disciplina ON disciplina.ID_DISCIPLINA = disciplinaCurso.ID_DISCIPLINA " +
					  "			JOIN CURSO.CURSO_PPG curso ON curso.ID_CURSO = disciplinaCurso.ID_CURSO " +
					  "			JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
					  "	) turmaDisciplina ON turmaDisciplina.ID_TURMA = turma.ID_TURMA" +
					  "	LEFT JOIN (" +
					  "		SELECT docenteTurma.ID_DOCENTE_TURMA, docenteTurma.ID_TURMA, docenteTurma.IN_RESPONSAVEL, relacionamento.ID_RELACIONAMENTO, " +
					  "			   subPapel.ID_PAPEL_PESSOA, subPapel.ID_TIPO_PAPEL, pessoa.ID_PESSOA, pessoa.NM_PESSOA" +
					  "		FROM PPG_ONLINE.DOCENTE_TURMA docenteTurma" +
					  "			JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON relacionamento.ID_RELACIONAMENTO = docenteTurma.ID_RELACIONAMENTO " +
					  "			JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL " +
					  "			JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = subPapel.ID_PESSOA " +
					  " ) docenteTurma ON docenteTurma.ID_TURMA = turma.ID_TURMA ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("data", data, TemporalType.DATE);
			count.setParameter("idPrograma", idPrograma);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("data", data, TemporalType.DATE);
			base.setParameter("idPrograma", idPrograma);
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
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("turma.ID_TURMA", ids)+orderBase);
			
		} else {
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("data", data, TemporalType.DATE);
			q.setParameter("idPrograma", idPrograma);
		}
		
		List<Object[]> lista = q.getResultList();
		List<Turma> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Turma turma = new Turma();
			turma.setId(parseLong(obj[i++]));
			turma.setRegimeLetivo(new RegimeLetivo());
			turma.getRegimeLetivo().setCodigoRegimeLetivo(parseInteger(obj[i++]));
			turma.setAno(parseInteger(obj[i++]));
			turma.setNome(parseString(obj[i++]));
			turma.setDataCadastro(parseDate(obj[i++]));
			turma.setDataExclusao(parseDate(obj[i++]));
			
			Disciplina disciplina = new Disciplina(parseLong(obj[i++]));
			disciplina.setNome(parseString(obj[i++]));
			
			Curso curso = new Curso(parseLong(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			
			TurmaDisciplinaCurso turmaDisciplinaCurso = new TurmaDisciplinaCurso();
			turmaDisciplinaCurso.setId(parseLong(obj[i++]));
			turmaDisciplinaCurso.setDisciplina(disciplina);
			turmaDisciplinaCurso.setCurso(curso);
			
			DocenteTurma docenteTurma = new DocenteTurma();
			docenteTurma.setId(parseLong(obj[i++]));
			docenteTurma.setInResponsavel(parseBoolean(obj[i++]));
			docenteTurma.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			docenteTurma.getRelacionamento().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			docenteTurma.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
			docenteTurma.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			docenteTurma.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			turma.setDisciplina(disciplina);
			turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
			turma.getTurmaDisciplinaCurso().add(turmaDisciplinaCurso);
			
			turma.setDocentesTurma(new ArrayList<DocenteTurma>());
			if (ValidatorUtil.isNotEmpty(docenteTurma)){
				turma.getDocentesTurma().add(docenteTurma);
				if (docenteTurma.isInResponsavel())
					turma.setDocenteResponsavel(docenteTurma);
			}
			
			if (!resultado.contains(turma)){
				resultado.add(turma);
			} else {
				int index = resultado.indexOf(turma);
				
				if (!resultado.get(index).getTurmaDisciplinaCurso().contains(turmaDisciplinaCurso))
					resultado.get(index).getTurmaDisciplinaCurso().add(turmaDisciplinaCurso);
				
				if (ValidatorUtil.isNotEmpty(docenteTurma) && !resultado.get(index).getDocentesTurma().contains(docenteTurma)){
					resultado.get(index).getDocentesTurma().add(docenteTurma);
					if (docenteTurma.isInResponsavel())
						resultado.get(index).setDocenteResponsavel(docenteTurma);
				}
			}
			
		}
		
		return resultado;
	}
	
}
