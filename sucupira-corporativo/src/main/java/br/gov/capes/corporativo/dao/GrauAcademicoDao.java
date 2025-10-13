package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.NivelAcademico;

public class GrauAcademicoDao extends GenericDao {
	
	//Tipo situação curso
	private static final long EM_FUNCIONAMENTO = 1;
	private static final long EM_PROJETO = 2;
	
	/**
	 * Recupera os {@link GrauAcademico}
	 * 
	 * @return
	 */
	public List<GrauAcademico> findAllProjetada(){
		String hql = 	" SELECT grau.id, grau.nome " +
						" FROM GrauAcademico grau " +
						" ORDER BY grau.nome ";

		Query q = getEntityManager().createQuery(hql);
		
		List<GrauAcademico> niveis = new ArrayList<GrauAcademico>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			GrauAcademico n = new GrauAcademico();
			n.setId((Long)obj[0]);
			n.setNome((String)obj[1]);
			
			niveis.add(n);
		}
		
		return niveis;
	}
	
	/**
	 * Recupera todos os {@link GrauAcademico} permitidos para um curso.
	 * 
	 * @return
	 */
	public List<GrauAcademico> findByNivelAcademicoGrupoGrau(long idNivelAcademico, long idGrupoGrau){
		String hql = 	" SELECT grau.id, grau.nome " +
						" FROM GrauAcademico grau " +
						" WHERE grau.nivelAcademico.id = :idNivelAcademico " +
						"	AND grau.grupoGrauAcedemico.id = :idGrupoGrau"+
						" ORDER BY grau.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idNivelAcademico", idNivelAcademico);
		q.setParameter("idGrupoGrau", idGrupoGrau);
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			GrauAcademico g = new GrauAcademico();
			g.setId((Long)obj[0]);
			g.setNome((String)obj[1]);
			
			graus.add(g);
		}
		
		return graus;
	}
	
	/**
	 * Recupera todos os {@link GrauAcademico} de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<GrauAcademico> findProjetadoByPrograma(long idPrograma){
		String sql = 	" SELECT DISTINCT grau.id_grau_academico, grau.nm_grau_academico " +
						" FROM curso.curso_ppg curso " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
						" WHERE curso.id_programa = :idPrograma " +
						" AND grau.id_nivel_academico = :idnivelPosGraduacao " +
						" ORDER BY grau.nm_grau_academico ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idnivelPosGraduacao", NivelAcademico.POS_GRADUACAO);
		
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			GrauAcademico grau = new GrauAcademico(parseLong(obj[0]));
			grau.setNome(parseString(obj[1]));
			graus.add(grau);
		}
		
		return graus;
	}
	
	/**
	 * Recupera o {@link GrauAcademico} permitido que o programa pode usar para uma proposta 
	 * de novo curso
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<GrauAcademico> findPermitidosCursosNovosByPrograma(long idPrograma){
		String sql = "SELECT DISTINCT grau.id_grau_academico, grau.nm_grau_academico " +
				" FROM corporativo.grau_academico grau " +
				" JOIN ppg_gestao.programa_modalidade_nivel programa_mod_nivel on programa_mod_nivel.id_grau_academico = grau.id_grau_academico  " +
				" JOIN ppg_gestao.programa_ppg ppg on ppg.id_programa_modalidade = programa_mod_nivel.id_programa_modalidade " +
				" WHERE ppg.id_programa = :idPrograma " +
				" AND grau.id_grau_academico NOT IN ( " +
				"					SELECT DISTINCT curso.id_grau_academico  " +
				"					FROM curso.curso_ppg curso " +
				" 					JOIN PPG_GESTAO.CURSO_SITUACAO sit " +
				" 					ON sit.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " +
				"					WHERE curso.id_programa = :idPrograma " +
				"  					AND " + SQLUtil.gerarStringIn("sit.ID_TIPO_SITUACAO", Arrays.asList(EM_FUNCIONAMENTO, EM_PROJETO)) + " )" +
				" ORDER BY grau.nm_grau_academico";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();		
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		for(int i = 0; i < lista.size(); i++){
			int j = 0;
			
			Object[] obj = (Object[]) lista.get(i);
			
			GrauAcademico grau = new GrauAcademico();
			
			grau.setId(((BigDecimal)obj[j++]).longValue());
			grau.setNome((String)obj[j++]);
			
			graus.add(grau);
		}
		
		return graus;
	}
	
	/**
	 * Retorna os {@link GrauAcademico} baseado no programa e uma situação de curso que deseja excluir dos resultados
	 * 
	 * @param idPrograma
	 * @param idSituacaoCursoExclusao - Situação de curso que será exceção na consulta
	 * @return
	 */
	public List<GrauAcademico> findByProgramaSituacaoCursoExclusao(long idPrograma, long idSituacaoCursoExclusao){
		String hql = " SELECT DISTINCT grau.id, grau.nome " +
				" FROM Programa programa" +
				" JOIN programa.cursos curso " +
				" JOIN curso.grauAcademico grau " +
				" JOIN curso.situacaoCurso situacaoCurso " +
				" WHERE programa.id = :idPrograma ";
		
		if (idSituacaoCursoExclusao > 0)
			hql += " AND situacaoCurso.tipoSituacao.id <> :idSituacaoCursoExclusao ";			
		
		hql += " ORDER BY grau.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		if (idSituacaoCursoExclusao > 0)
			q.setParameter("idSituacaoCursoExclusao", idSituacaoCursoExclusao);
		
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();		
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		for(int i = 0; i < lista.size(); i++){
			
			int j = 0;
			
			Object[] obj = (Object[]) lista.get(i);
			
			GrauAcademico grau = new GrauAcademico();
			
			grau.setId(parseLong(obj[j++]));
			grau.setNome(parseString(obj[j++]));
			
			graus.add(grau);
		}
		
		return graus;
	}
	
	/**
	 * Recupera todos os {@link GrauAcademico} baseados nos Ids
	 * 
	 * @return
	 */
	public List<GrauAcademico> findByIds(List<Long> ids){
		String hql = 	" SELECT grau.id, grau.nome " +
						" FROM GrauAcademico grau " +
						" WHERE " + SQLUtil.gerarStringIn("grau.id", ids) +
						" ORDER BY grau.nome";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			GrauAcademico g = new GrauAcademico();
			g.setId((Long)obj[0]);
			g.setNome((String)obj[1]);
			
			graus.add(g);
		}
		
		return graus;
	}
	
	/**
	 * Responsável por recuperar os {@link GrauAcademico} de acordo com uma modalidade
	 * 
	 * @param idModalidade
	 * @return
	 */
	public List<GrauAcademico> findByModalidade(long idModalidade){
		String hql = " SELECT DISTINCT(grau) " +
				" FROM ProgramaModalidadeNivel pmn " +
				"      INNER JOIN pmn.grauAcademico grau " +
				"WHERE pmn.programaModalidade.id = :idModalidade " +
				"ORDER BY grau.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idModalidade", idModalidade);
		
		@SuppressWarnings("unchecked")
		List<GrauAcademico> niveis = (List<GrauAcademico>)q.getResultList();
		
		return niveis;
	}
	
	/**
	 * Maior grau de um discente no programa
	 * @param idRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public GrauAcademico findByRelacionamentoPrograma(long idRelacionamento, long idPrograma){
		String sql = 	" SELECT grau.id_grau_academico, grau.nm_grau_academico " +
						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on discente.id_discente = dis_ies.id_discente " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						" WHERE dis_ies.id_relacionamento = :idRelacionamento " +
						" AND discente.id_programa =:idPrograma " +
						" ORDER BY grau.id_grau_academico DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("idPrograma", idPrograma);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			GrauAcademico n = new GrauAcademico(((BigDecimal)obj[i++]).longValue());
			n.setNome((String)obj[i++]);
			return n;
		}
		
		return null;
	}
	
	/**
	 * Recupera os {@link GrauAcademico} de acordo com as propostas de programa
	 * 
	 * @param idProposta
	 * @return
	 */
	public List<GrauAcademico> findByPropostaPrograma(long idProposta){
		String sql = "SELECT DISTINCT grau.ID_grau_academico, grau.NM_grau_academico FROM PPG_PCN.PROP_CURSO propCurso "
				+ " JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = propCurso.ID_PROP_PROGRAMA "
				+ " JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico  "
				+ " WHERE prop.ID_PROP_PROGRAMA = :idPropPrograma "
				+ " ORDER BY grau.NM_grau_academico DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPropPrograma", idProposta);
		
		@SuppressWarnings("unchecked")
		List<Object[]> objs = q.getResultList();
		
		List<GrauAcademico> niveis = new ArrayList<GrauAcademico>();
		
		
		for (Object[] obj : objs){
			int i = 0;
			GrauAcademico grau = new GrauAcademico();
			grau.setId(((BigDecimal)obj[i++]).longValue());
			grau.setNome((String) obj[i++]);
			
			niveis.add(grau);
		}
		
		return niveis;
	}
	
}
