package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas das turmas no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class TurmaColetaDao extends GenericDao{
	
	/**
	 * Recupera todas as {@link Turma} de um determinado programa
	 * 
	 * @see TurmaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<Turma> findByPrograma(long idPrograma, int ano){
		String sql = 	"SELECT turma.id_turma, turma.tx_sub_titulo, COALESCE(turma.id_minter_dinter,0), minter_dinter.dt_fim, " +
						"turma.an_turma, " +
						" regime.id_regime_letivo, regime.cd_regime_letivo, tipoRegime.id_tipo_regime_letivo, " +
						" pies.id_programa_instituicao_ensino, pies.id_instituicao_ensino, " +
						" disciplina.id_disciplina, disciplina.nm_disciplina, " +
						"disciplina.qt_credito, disciplina.dh_inicio, disciplina.dh_fim, " +
						" tdc.id_turma_disciplina_curso, " +
						" disciplinaCurso.id_disciplina_curso, " +
						" curso.id_curso, curso.qt_credito_carga_horaria, " +
						"docenteTurma.id_docente_turma, docenteTurma.in_responsavel, docenteTurma.qt_carga_horaria, " +
						"docenteTurma.id_relacionamento, rel.id_tipo_relacionamento, pessoa.nm_pessoa, " +
						" COALESCE(docenteTurma.id_docente, 0), " +
                        " COALESCE(docenteTurma.id_discente, 0), " +
                        " COALESCE(docenteTurma.id_participante_ppg_ies, 0), " +
                        " COALESCE(docenteTurma.ID_POS_DOC, 0), " +
                        " COALESCE(docenteTurma.ID_EGRESSO, 0) " +
						
						"FROM ppg_online.turma turma " +
						" JOIN ppg_gestao.regime_letivo regime ON ( " +
						"	turma.ID_TIPO_REGIME_LETIVO = regime.ID_TIPO_REGIME_LETIVO " +
						"	AND turma.CD_REGIME_LETIVO = regime.CD_REGIME_LETIVO" +
						" ) " +
						" JOIN ppg_gestao.tipo_regime_letivo tipoRegime ON regime.id_tipo_regime_letivo = tipoRegime.id_tipo_regime_letivo " +
						
						//Disciplina e Curso
						" JOIN ppg_online.disciplina disciplina " +
						"	ON disciplina.id_disciplina = turma.id_disciplina " +
						" JOIN ppg_online.turma_disciplina_curso tdc " +
						"	ON tdc.id_turma = turma.id_turma " +
						" JOIN ppg_online.disciplina_curso disciplinaCurso " + 
						"	ON tdc.id_disciplina_curso = disciplinaCurso.id_disciplina_curso " +
						" JOIN curso.curso_ppg curso ON disciplinaCurso.id_curso = curso.id_curso " +
						
						//ProgramaIes
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = turma.id_programa_instituicao_ensino " +
						" LEFT JOIN ppg_gestao.minter_dinter minter_dinter ON minter_dinter.id_minter_dinter = turma.id_minter_dinter " +
						//Docente da Turma
						" LEFT JOIN ppg_online.docente_turma docenteTurma ON turma.id_turma = docenteTurma.id_turma " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = docenteTurma.id_relacionamento " +
						" LEFT JOIN corporativo.papel_pessoa papel on papel.id_papel_pessoa = rel.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = papel.id_pessoa " +
		
						" WHERE turma.dh_fim IS NULL " +
						" AND turma.id_programa = :idPrograma " +
						" AND turma.an_turma = :ano " +
						" ORDER BY turma.tx_sub_titulo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		List<Turma> turmas = new ArrayList<Turma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			Turma turma = new Turma();
			
			DocenteTurma docenteTurma = new DocenteTurma();
			
			int j = 0;
			
			turma.setId(((BigDecimal)obj[j++]).longValue());
			turma.setNome((String)obj[j++]);
			turma.getMinterDinter().setId(((BigDecimal)obj[j++]).longValue());
			
			Object minterDtFim = obj[j++];
			if(minterDtFim!=null)
				turma.getMinterDinter().setFim((Date)minterDtFim);
			
			RegimeLetivo regime = new RegimeLetivo();
			regime.setTipoRegimeLetivo(new TipoRegimeLetivo());
			turma.setRegimeLetivo(regime);
			
			turma.setAno(((BigDecimal)obj[j++]).intValue());
			turma.getRegimeLetivo().setId(((BigDecimal)obj[j++]).longValue());
			turma.getRegimeLetivo().setCodigoRegimeLetivo(((BigDecimal)obj[j++]).intValue());
			turma.getRegimeLetivo().getTipoRegimeLetivo().setId(((BigDecimal)obj[j++]).longValue());
			
			turma.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[j++])));
			turma.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[j++])));
			
			turma.getDisciplina().setId(((BigDecimal)obj[j++]).longValue());
			turma.getDisciplina().setNome((String)obj[j++]);
			turma.getDisciplina().setCreditos(((BigDecimal)obj[j++]).intValue());
			
			Object dataInclusao = obj[j++];
			Object dataExclusao = obj[j++];
			turma.getDisciplina().setDataInclusao(dataInclusao != null ? (Date)dataInclusao : null);
			turma.getDisciplina().setDataExclusao(dataExclusao != null ? (Date)dataExclusao : null);
			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.setDisciplina(turma.getDisciplina());
			tdc.getDisciplinaCurso().setDisciplina(turma.getDisciplina());
			tdc.setId(((BigDecimal)obj[j++]).longValue());
			tdc.getDisciplinaCurso().setId(parseLong(obj[j++]));
			tdc.getCurso().setId(((BigDecimal)obj[j++]).longValue());
			tdc.getCurso().setEquivalenciaCreditoCargaHoraria(((BigDecimal)obj[j++]).longValue());
			
			if(obj[j] != null){
				
				docenteTurma.setId(((BigDecimal)obj[j++]).longValue());
				docenteTurma.setInResponsavel(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
				docenteTurma.setCargaHoraria(((BigDecimal)obj[j++]).longValue());
				docenteTurma.setRelacionamento(new RelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
				docenteTurma.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
				docenteTurma.getRelacionamento().setSubPapel(new PapelPessoa());
				docenteTurma.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
				docenteTurma.getRelacionamento().getPessoa().setNmPessoa((String)obj[j++]);
				
				docenteTurma.setDocente(new Docente(((BigDecimal)obj[j++]).longValue()));
				docenteTurma.setDiscente(new Discente(((BigDecimal)obj[j++]).longValue()));
				docenteTurma.setPartExterno(new ParticipanteProgramaIes(((BigDecimal)obj[j++]).longValue()));
				docenteTurma.setPosDoc(new PosDoc(parseLong(obj[j++])));
                docenteTurma.setEgresso(new Egresso(parseLong(obj[j++])));
			}
			
			if(!turmas.contains(turma)){
				
				turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
				if(tdc.getId() > 0)
					turma.getTurmaDisciplinaCurso().add(tdc);
				
				turma.setDocentesTurma(new ArrayList<DocenteTurma>());
				if(docenteTurma.getId() > 0)
					turma.getDocentesTurma().add(docenteTurma);
				
				turmas.add(turma);
			}else{
				
				turma = turmas.get(turmas.indexOf(turma));
				
				if(docenteTurma.getId() > 0 && !turma.getDocentesTurma().contains(docenteTurma))
					turma.getDocentesTurma().add(docenteTurma);
				
				if(tdc.getId() > 0  && !turma.getTurmaDisciplinaCurso().contains(tdc))
					turma.getTurmaDisciplinaCurso().add(tdc);
			}
			
		}
		
		return turmas;
	}
	
	/**
	 * Recupera apenas alguns dados das {@link Turma} de acordo com o programa para exibi-los 
	 * na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Turma> findViewByPrograma(long idPrograma, int ano){
		String sql = "SELECT turma.id_turma, turma.tx_sub_titulo, regime.cd_regime_letivo, " +
				" turma.an_turma, disciplina.id_disciplina, disciplina.nm_disciplina, tdc.id_turma_disciplina_curso, " +
				" cursoPpg.id_curso, cursoPpg.nm_curso, " +
				" grauCurso.id_grau_academico as id_grau_curso, grauCurso.nm_grau_academico as nm_grau_curso, " +
				" dt.id_docente_turma, dt.IN_RESPONSAVEL, " +
				" dt.id_relacionamento, sub.id_tipo_papel, " +
				" pessoa.nm_pessoa as nm_docente, pessoa_ies.nm_pessoa as nm_ies," +
				" discente.id_discente, " +
				" grauDiscente.id_grau_academico as id_grau_discente, grauDiscente.nm_grau_academico as nm_grau_discente " +
				
				" FROM ppg_online.turma turma " +
				" JOIN PPG_GESTAO.REGIME_LETIVO regime ON (" +
				"	turma.ID_TIPO_REGIME_LETIVO = regime.ID_TIPO_REGIME_LETIVO " +
				"	AND turma.CD_REGIME_LETIVO = regime.CD_REGIME_LETIVO" +
				" ) " +
				
				//Disciplina e DisciplinaCurso
				" JOIN ppg_online.disciplina disciplina ON disciplina.id_disciplina = turma.id_disciplina " +
				" JOIN ppg_online.turma_disciplina_curso tdc ON tdc.id_turma = turma.id_turma " +
				" JOIN ppg_online.disciplina_curso disciplinaCurso ON tdc.id_disciplina_curso = disciplinaCurso.id_disciplina_curso " +
				
				//Docentes da turma
				" JOIN ppg_online.docente_turma dt on dt.id_turma = turma.id_turma " +
				" JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = dt.id_relacionamento " +
				" JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub.id_pessoa " +
				
				//Discente
				" LEFT JOIN ppg_online.discente discente ON discente.id_discente = dt.id_discente " +
				" LEFT JOIN corporativo.grau_academico grauDiscente ON grauDiscente.id_grau_academico = discente.id_grau_academico " +
				
				//Ies do docente
				" JOIN corporativo.papel_pessoa super on super.id_papel_pessoa = rel.id_super_papel " +
				" JOIN corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = super.id_pessoa " +
				
				//Curso
				" JOIN curso.curso_ppg cursoPpg ON disciplinaCurso.id_curso = cursoPpg.id_curso " +
				" JOIN curso.curso curso ON cursoPpg.id_curso = curso.id_curso " +
				" JOIN corporativo.grau_academico grauCurso ON grauCurso.id_grau_academico = cursoPpg.id_grau_academico " +

				"WHERE turma.id_programa = :idPrograma " +
				" AND turma.dh_fim IS NULL " +
				" AND turma.an_turma = :ano " +
				"ORDER BY turma.tx_sub_titulo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Turma> turmas = new ArrayList<Turma>();
		
		for (Object[] obj : lista) {
			Turma turma = new Turma();
			
			DocenteTurma docenteTurma = new DocenteTurma();
			
			int i = 0;
			
			turma.setId(((BigDecimal)obj[i++]).longValue());
			turma.setNome((String)obj[i++]);
			
			RegimeLetivo regime = new RegimeLetivo();
			turma.setRegimeLetivo(regime);
			
			turma.getRegimeLetivo().setCodigoRegimeLetivo(((BigDecimal)obj[i++]).intValue());
			turma.setAno(((BigDecimal)obj[i++]).intValue());
			
			turma.getDisciplina().setId(((BigDecimal)obj[i++]).longValue());
			turma.getDisciplina().setNome((String)obj[i++]);
			
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.setId(((BigDecimal)obj[i++]).longValue());
			tdc.setDisciplina(turma.getDisciplina());
			tdc.getCurso().setId(((BigDecimal)obj[i++]).longValue());
			tdc.getCurso().setNome((String)obj[i++]);
			tdc.getCurso().getGrauAcademico().setId(((BigDecimal)obj[i++]).longValue());
			tdc.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			
			docenteTurma.setId(((BigDecimal)obj[i++]).longValue());
			docenteTurma.setInResponsavel(((BigDecimal)obj[i++]).intValue() == 1);
			docenteTurma.getRelacionamento().setId(((BigDecimal)obj[i++]).longValue());
			docenteTurma.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[i++]).longValue()));
			docenteTurma.getPessoa().setNmPessoa((String)obj[i++]);
			docenteTurma.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			docenteTurma.setDiscente(new Discente(parseLong(obj[i++])));
			docenteTurma.getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			docenteTurma.getDiscente().getGrauAcademico().setNome((String)obj[i++]);
			
			if(!turmas.contains(turma)){
				turma.setDocentesTurma(new ArrayList<DocenteTurma>());
				turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
				turmas.add(turma);
			}
			
			turma = turmas.get(turmas.indexOf(turma));
			
			if(!turma.getDocentesTurma().contains(docenteTurma))
				turma.getDocentesTurma().add(docenteTurma);
			
			if(!turma.getTurmaDisciplinaCurso().contains(tdc))
				turma.getTurmaDisciplinaCurso().add(tdc);
		}
		
		return turmas;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Turma} do programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano) {
		try {
			String sql = 	" SELECT COUNT(turma.id_turma) " +
							" FROM ppg_online.turma turma " +
							" WHERE turma.dh_fim IS NULL " + 
							" AND turma.id_programa = :idPrograma " +
							" AND turma.an_turma = :ano ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			
			Long qtdTurmas = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdTurmas;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
