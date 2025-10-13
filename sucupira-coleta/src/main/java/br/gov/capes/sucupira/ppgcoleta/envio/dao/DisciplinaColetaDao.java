package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Dao responsável por realizar as consultas projetadas das disciplinas no envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
public class DisciplinaColetaDao extends GenericDao{
	
	/**
	 * Recupera todas as {@link Disciplina} de acordo com o {@link Programa}
	 * 
	 * @see DisciplinaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<Disciplina> findByPrograma(long idPrograma, int ano) throws SQLException {
		String sql = "SELECT disciplina.id_disciplina, nm_disciplina, disciplina.sg_disciplina, " +
				"disciplina.nr_disciplina, disciplina.qt_credito, disciplina.tx_bibliografia, " +
				"disciplina.tx_ementa, disciplina.dh_inicio, disciplina.dh_fim, disciplina.in_obrigatoria, " +
				"pies.id_instituicao_ensino, " +
				" cursoDisciplina.id_disciplina_curso, " +
				" curso.id_curso, cursoPpg.nm_curso, " +
				"cursoPpg.dt_funcionamento_prevista, " +
				" grau.id_grau_academico, grau.nm_grau_academico, " +
				" situacaoCurso.id_curso_situacao, " +
				"tipoSituacao.id_tp_situacao_curso_programa, tipoSituacao.nm_tipo_situacao, " +
				"COALESCE(areaDisciplina.id_disciplina_area_concen,0), COALESCE(area.id_area_concentracao_programa,0), " +
				"COALESCE(area.nm_area_concentracao_programa,''), area.DH_INICIO as dsa, area.DH_FIM as asd " +
				
				"FROM ppg_online.disciplina disciplina " +
				"JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = disciplina.id_programa_instituicao_ensino " +
				"JOIN ppg_online.disciplina_curso cursoDisciplina ON disciplina.id_disciplina = cursoDisciplina.id_disciplina " +
				"JOIN curso.curso_ppg cursoPpg ON cursoDisciplina.id_curso = cursoPpg.id_curso " +
				"JOIN ppg_gestao.curso_situacao situacaoCurso " +
				"	ON cursoPpg.id_curso_situacao_atual = situacaoCurso.id_curso_situacao " +
				"JOIN ppg_gestao.tp_situacao_curso_programa tipoSituacao " +
				"	ON situacaoCurso.id_tipo_situacao = tipoSituacao.id_tp_situacao_curso_programa " +
				"JOIN curso.curso curso " +
				"	ON cursoPpg.id_curso = curso.id_curso " +
				"JOIN corporativo.grau_academico grau ON grau.id_grau_academico = cursoPpg.id_grau_academico " +
				"LEFT JOIN ppg_online.disciplina_area_concen areaDisciplina " +
				"	ON disciplina.id_disciplina = areaDisciplina.id_disciplina " +
				"LEFT JOIN ppg_online.area_concentracao_programa area " +
				"	ON areaDisciplina.id_area_concentracao_programa = area.id_area_concentracao_programa " +
				"WHERE disciplina.id_programa = :idPrograma " +
				" 	AND ( " +
				"			EXTRACT(YEAR FROM disciplina.dh_inicio) <= :ano " +
				"		 	AND (EXTRACT(YEAR FROM disciplina.dh_fim) >= :ano  " +
				"				OR disciplina.dh_fim IS NULL " +
				"			)" +
				"		)" +
				"ORDER BY disciplina.nm_disciplina";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Disciplina> disciplinas = new ArrayList<Disciplina>();
		
		for (int i = 0; i < lista.size(); i++) {
			Disciplina disciplina = new Disciplina();
			disciplina.setProgramaInstituicao(new ProgramaInstituicaoEnsino());
			disciplina.getProgramaInstituicao().setInstituicaoEnsino(new InstituicaoEnsino());
			
			disciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
			disciplina.setDisciplinaAreaConcentracao(new ArrayList<DisciplinaAreaConcentracao>());
			
			DisciplinaCurso disciplinaCurso = new DisciplinaCurso();
			disciplinaCurso.getCurso().setGrauAcademico(new GrauAcademico());
			disciplinaCurso.getCurso().setSituacaoCurso(new SituacaoCurso());
			disciplinaCurso.getCurso().getSituacaoCurso().setTipoSituacao(new TipoSituacao());
			
			DisciplinaAreaConcentracao disciplinaArea = new DisciplinaAreaConcentracao();
			disciplinaArea.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			disciplina.setId(((BigDecimal)obj[j++]).longValue());
			disciplina.setNome((String)obj[j++]);
			disciplina.setSigla((String)obj[j++]);
			disciplina.setNumero((String)obj[j++]);
			disciplina.setCreditos(((BigDecimal)obj[j++]).intValue());
			disciplina.setBibliografia(parseString(obj[j++]));
			disciplina.setEmenta(parseString(obj[j++]));
			disciplina.setDataInclusao((Date)obj[j++]);
			disciplina.setDataExclusao((Date)obj[j++]);
			disciplina.setObrigatoria(((BigDecimal)obj[j++]).longValue() == 1 ? true : false);
			
			disciplina.getProgramaInstituicao().getInstituicaoEnsino().setId(parseLong(obj[j++]));
			
			disciplinaCurso.setId(parseLong(obj[j++]));
			disciplinaCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
			disciplinaCurso.getCurso().setNome((String)obj[j++]);
			disciplinaCurso.getCurso().setInicioFuncionamento((Date)obj[j++]);
			
			disciplinaCurso.getCurso().getGrauAcademico().setId(parseLong(obj[j++]));
			disciplinaCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
			disciplinaCurso.getCurso().getSituacaoCurso().setId(((BigDecimal)obj[j++]).longValue());
			disciplinaCurso.getCurso().getSituacaoCurso().getTipoSituacao().setId(((BigDecimal)obj[j++]).longValue());
			disciplinaCurso.getCurso().getSituacaoCurso().getTipoSituacao().setDenominacao((String)obj[j++]);
			
			Object idArea = obj[j++];
			if(idArea != null){
				disciplinaArea.setId(((BigDecimal)idArea).longValue());
				disciplinaArea.getAreaConcentracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
				disciplinaArea.getAreaConcentracaoPrograma().setNome((String)obj[j++]);
				disciplinaArea.getAreaConcentracaoPrograma().setDataInclusao((Date)obj[j++]);
				disciplinaArea.getAreaConcentracaoPrograma().setDataExclusao((Date)obj[j++]);
				disciplinaArea.setDisciplina(disciplina);
			}else
				j++;
			
			if(!disciplinas.contains(disciplina))
				disciplinas.add(disciplina);
			
			disciplina = disciplinas.get(disciplinas.indexOf(disciplina));
			
			if(!disciplina.getDisciplinasCurso().contains(disciplinaCurso))
				disciplina.getDisciplinasCurso().add(disciplinaCurso);
			
			if(!ValidatorUtil.isEmpty(disciplinaArea) && !disciplina.getDisciplinaAreaConcentracao().contains(disciplinaArea))
				disciplina.getDisciplinaAreaConcentracao().add(disciplinaArea);
		}
		
		return disciplinas;
	}
	
	/**
	 * Recupera apenas alguns dados das {@link Disciplina} de acordo com o {@link Programa} 
	 * para exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Disciplina> findViewByPrograma(long idPrograma, int ano){
		String sql = "SELECT disciplina.id_disciplina, nm_disciplina, qt_credito, " +
				"curso.id_curso, cursoPpg.nm_curso, cursoPpg.qt_credito_carga_horaria, " +
				"grau.id_grau_academico, grau.nm_grau_academico " +
				
				"FROM ppg_online.disciplina disciplina " +
				"JOIN ppg_online.disciplina_curso cursoDisciplina " +
				"	ON disciplina.id_disciplina = cursoDisciplina.id_disciplina " +
				"JOIN curso.curso_ppg cursoPpg " +
				"	ON cursoDisciplina.id_curso = cursoPpg.id_curso " +
				"JOIN curso.curso curso " +
				"	ON cursoPpg.id_curso = curso.id_curso " +
				"JOIN corporativo.grau_academico grau " +
				"	ON cursoPpg.id_grau_academico = grau.id_grau_academico " +
				"WHERE disciplina.id_programa = :idPrograma " +
				"	AND ( " +
				"		EXTRACT(YEAR FROM disciplina.dh_inicio) <= :ano " +
				"	 	AND (EXTRACT(YEAR FROM disciplina.dh_fim) >= :ano  " +
				"			OR disciplina.dh_fim IS NULL " +
				"		)" +
				"	)" +
				"ORDER BY disciplina.nm_disciplina";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Disciplina> disciplinas = new ArrayList<Disciplina>();
		
		for (int i = 0; i < lista.size(); i++) {
			Disciplina disciplina = new Disciplina();
			disciplina.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
			
			DisciplinaCurso disciplinaCurso = new DisciplinaCurso();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			disciplina.setId(((BigDecimal)obj[j++]).longValue());
			disciplina.setNome((String)obj[j++]);
			disciplina.setCreditos(((BigDecimal)obj[j++]).intValue());
			
			disciplinaCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
			disciplinaCurso.getCurso().setNome((String)obj[j++]);
			disciplinaCurso.getCurso().setEquivalenciaCreditoCargaHoraria(((BigDecimal)obj[j++]).longValue());
			disciplinaCurso.getCurso().getGrauAcademico().setId(parseLong(obj[j++]));
			disciplinaCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
			
			if(!disciplinas.contains(disciplina))
				disciplinas.add(disciplina);
			
			disciplina = disciplinas.get(disciplinas.indexOf(disciplina));
			
			if(!disciplina.getDisciplinasCurso().contains(disciplinaCurso))
				disciplina.getDisciplinasCurso().add(disciplinaCurso);
		}
		
		return disciplinas;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Disciplina} do {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		try {
			String sql = "SELECT COUNT(disciplina.id_disciplina) " +
					"FROM ppg_online.disciplina disciplina " +
					"WHERE disciplina.id_programa = :idPrograma" +
					"	AND ( " +
					"		EXTRACT(YEAR FROM disciplina.dh_inicio) <= :ano " +
					"	 	AND (EXTRACT(YEAR FROM disciplina.dh_fim) >= :ano  " +
					"			OR disciplina.dh_fim IS NULL " +
					"		)" +
					"	)";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			
			Long qtdDisciplinas = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdDisciplinas;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
