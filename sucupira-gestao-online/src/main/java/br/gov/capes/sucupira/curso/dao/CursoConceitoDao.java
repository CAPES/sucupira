package br.gov.capes.sucupira.curso.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * DAO responsável pelas consultas do conceito do curso
 * @author Jusabe Samuel
 *
 */
public class CursoConceitoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar os {@link CursoConceito} do programa
	 * @param idPrograma
	 * @return
	 */
	public List<CursoConceito> findByPrograma(long idPrograma) {
		return findGeral(Arrays.asList(idPrograma), null);
	}
	
	/**
	 * Responsável por recuperar os {@link CursoConceito} do programa
	 * @param idPrograma
	 * @return
	 */
	public Map<Curso,CursoConceito> findByCurso(List<Long> idsCurso) {
		List<CursoConceito> resultado = findGeral(null, idsCurso);
		Map<Curso,CursoConceito> conceitos = new HashMap<>();
		
		for (CursoConceito c : resultado){
			conceitos.put(c.getCurso(), c);
		}
		
		return conceitos;
	}
	
	/**
	 * Responsável por recuperar o {@link CursoConceito} do curso
	 * @param idCurso
	 * @return
	 */
	public CursoConceito findByCurso(long idCurso) {
		List<CursoConceito> lista = findGeral(null, Arrays.asList(idCurso));
		if(lista.isEmpty()){
			return null;
		}else{
			return lista.get(0);
		}
	}

	/**
	 * Retorna uma listagem de {@link CursoConceito} baseado nos seus parametros
	 * @param idsPrograma
	 * @param idsCurso
	 * @return
	 */
	private List<CursoConceito> findGeral(List<Long> idsPrograma, List<Long> idsCurso){
		
		String sql = " SELECT cc.id_curso_conceito, cc.ds_origem_conceito, cc.cs_conceito, cc.an_base, " +
					 " cc.id_programa, cc.id_curso, " +
					 " grau.id_grau_academico, grau.nm_grau_academico " +
					 
					 " FROM curso.vw_curso_conceito cc " +
					 " JOIN curso.curso_ppg curso ON curso.id_curso = cc.id_curso " +
					 " JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
					 " WHERE 1=1 ";
		
		if(isNotEmpty(idsPrograma)){
			sql += " AND " + SQLUtil.gerarStringIn("cc.id_programa", idsPrograma);
		}
		
		if(isNotEmpty(idsCurso)){
			sql += " AND " + SQLUtil.gerarStringIn("cc.id_curso", idsCurso);
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<CursoConceito> conceitos = new ArrayList<CursoConceito>();
		
		int i;
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			i = 0;
			
			CursoConceito cc = new CursoConceito();
			cc.setId(parseLong(obj[i++]));
			cc.setOrigemConceito(parseString(obj[i++]));
			cc.setCsConceito(parseString(obj[i++]));
			cc.setAnoBase(parseInteger(obj[i++]));
			cc.setPrograma(new Programa(parseLong(obj[i++])));
			cc.setCurso(new Curso(parseLong(obj[i++])));
			cc.getCurso().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			cc.getCurso().getGrauAcademico().setNome(parseString(obj[i++]));
			
			conceitos.add(cc);
		}
		
		return conceitos;
	}
	
	public Map<Curso,Map<Integer,CursoConceito>> findAnoConceitoByPrograma(long idPrograma){
		String sql = " SELECT c.ID_CURSO, cc.ID_CURSO_CONCEITO, cc.CS_CONCEITO, cc.AN_BASE " +
					 " FROM CURSO.CURSO_CONCEITO cc " +
					 " 	JOIN CURSO.CURSO_PPG c ON c.ID_CURSO = cc.ID_CURSO " +
					 " WHERE c.ID_PROGRAMA = :programa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("programa", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		Map<Curso,Map<Integer,CursoConceito>> resultado = new HashMap<Curso,Map<Integer,CursoConceito>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Curso c = new Curso(parseLong(obj[i++]));
			CursoConceito cc = new CursoConceito();
			cc.setId(parseLong(obj[i++]));
			cc.setCsConceito(parseString(obj[i++]));
			cc.setAnoBase(parseInteger(obj[i++]));
			
			if (!resultado.containsKey(c))
				resultado.put(c, new HashMap<Integer,CursoConceito>());
			
			if (!resultado.get(c).containsKey(cc.getAnoBase()))
				resultado.get(c).put(cc.getAnoBase(), cc);
		}
		
		return resultado;
	}
	/**
	 * Verifica se existe conceito no curso/programa para o ano base
	 * 
	 * @param idCurso
	 * @param idPrograma
	 * @param anoBase
	 * @return
	 */
	public boolean existeCursoConceitoByCursoProgramaAno(long idCurso, long idPrograma, int anoBase, String origemConceito){
		
		boolean whereCurso = isNotEmpty(idCurso);
		boolean wherePrograma = isNotEmpty(idPrograma);
		boolean whereOrigemConceito = isNotEmpty(origemConceito);
		
		String sql = "SELECT COUNT(cc.ID_CURSO_CONCEITO) FROM CURSO.CURSO_CONCEITO cc WHERE cc.AN_BASE = :anoBase ";
		
		if (wherePrograma)
			sql += " AND cc.ID_PROGRAMA = :programa ";
		
		if (whereCurso)
			sql += " AND cc.ID_CURSO = :curso ";
		
		if (whereOrigemConceito)
			sql += " AND TRIM(cc.ds_origem_conceito) = TRIM(:origemConceito) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("anoBase", anoBase);
		
		if (wherePrograma)
			q.setParameter("programa", idPrograma);
		
		if (whereCurso)
			q.setParameter("curso", idCurso);
		
		if (whereOrigemConceito)
			q.setParameter("origemConceito", origemConceito);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public Long getMaiorConceitoProgramaByIesAreaAvaliacao(long idIes, long idAreaAvaliacao){
		
		String sql = " SELECT max(DS_CONCEITO ) FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL " +
					 " WHERE DS_CONCEITO IN ('1', '2', '3', '4', '5', '6', '7', '8', '9', '0') " +
					 " AND ID_PROGRAMA IN ( " +
					 " 		SELECT distinct progIes.ID_PROGRAMA " +
					 " 		FROM ppg_gestao.programa_instituicao_ensino progIes " +
					 " 		JOIN PPG_GESTAO.PROGRAMA_PPG prog ON progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
					 " 		JOIN PPG_GESTAO.PROGRAMA_SITUACAO progSit ON prog.ID_PROGRAMA_SITUACAO_ATUAL = progSit.ID_PROGRAMA_SITUACAO " +
					 "		JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON prog.ID_AREA_CONHECIMENTO_ATUAL = areaCon.ID_AREA_CONHECIMENTO " +
					 " 		WHERE progSit.ID_TP_SITUACAO_PROGRAMA IN (:emFuncionamento, :emProjeto, :emDesativacao) " +
					 " 		AND progIes.ID_INSTITUICAO_ENSINO = :idIes " +
					 "		AND areaCon.ID_AREA_AVALIACAO = :idAreaAvaliacao " +
					 " )";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("emFuncionamento", TipoSituacao.EM_FUNCIONAMENTO);
		q.setParameter("emProjeto", TipoSituacao.PROJETO);
		q.setParameter("emDesativacao", TipoSituacao.EM_DESATIVACAO);
		q.setParameter("idIes", idIes);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		String conceito = parseString(q.getSingleResult());
		
		return (conceito == null ? 0 : Long.parseLong(conceito)) ;
	}

	public CursoConceito findConceitoVigenteByPrograma(Long idPrograma) {
		String sql = " SELECT cc.id_curso_conceito, cc.ds_origem_conceito, cc.cs_conceito, cc.an_base, " +
				"cc.id_programa, cc.id_curso, grau.id_grau_academico, grau.nm_grau_academico " +
				" FROM curso.CURSO_CONCEITO cc " +
				" JOIN curso.curso_ppg curso ON curso.id_curso = cc.id_curso " +
				" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
				" WHERE cc.ID_PROGRAMA = :idprograma " +
				" ORDER BY cc.AN_BASE DESC " +
				" FETCH FIRST 1 ROW ONLY ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idprograma", idPrograma);


		List<CursoConceito> conceitos = new ArrayList<CursoConceito>();

		int i;
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			i = 0;

			CursoConceito cc = new CursoConceito();
			cc.setId(parseLong(obj[i++]));
			cc.setOrigemConceito(parseString(obj[i++]));
			cc.setCsConceito(parseString(obj[i++]));
			cc.setAnoBase(parseInteger(obj[i++]));
			cc.setPrograma(new Programa(parseLong(obj[i++])));
			cc.setCurso(new Curso(parseLong(obj[i++])));
			cc.getCurso().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			cc.getCurso().getGrauAcademico().setNome(parseString(obj[i++]));

			conceitos.add(cc);
		}

		return !conceitos.isEmpty() ? conceitos.get(0) : null;
	}
}
