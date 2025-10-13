package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Dao responsável por realizar as consultas pertinentes a situação curso
 * 
 * @author Jusabe Samuel
 *
 */
public class SituacaoCursoDao extends GenericDao{

	/**
	 * Retorna a {@link SituacaoCurso} atual do curso
	 * @param idCurso
	 * @return
	 */
	public SituacaoCurso findAtualByCurso(long idCurso){
		return findAtualByCurso(Arrays.asList(idCurso)).get(idCurso);
	}
	
	/**
	 * Retorna a {@link SituacaoCurso} atual do curso
	 * @param idsCurso
	 * @return
	 */
	public HashMap<Long, SituacaoCurso> findAtualByCurso(List<Long> idsCurso){
		String hql =	" SELECT situacaoAtual.id, situacaoAtual.tipoSituacao.id, curso.id " +
						" FROM Curso curso " +
						" JOIN curso.situacaoCurso situacaoAtual " +
						" WHERE " + SQLUtil.gerarStringIn("curso.id", idsCurso);
		
		Query q = getEntityManager().createQuery(hql);
		
		HashMap<Long, SituacaoCurso> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			SituacaoCurso situacaoCurso = new SituacaoCurso();
			situacaoCurso.setId(parseLong(obj[i++]));
			situacaoCurso.setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			situacaoCurso.setCurso(new Curso(parseLong(obj[i++])));
			
			mapa.put(situacaoCurso.getCurso().getId(), situacaoCurso);
		}
		
		return mapa;
	}
	
	/**
	 * Retorna a {@link SituacaoCurso} de cada curso da lista.
	 * 
	 * @param idCurso
	 * @return
	 */
	public Map<Curso, SituacaoCurso> findAtualByCursos(List<Long> idsCurso){
		
		String hql =	" SELECT situacaoCurso.id, situacaoCurso.tipoSituacao.id,  situacaoCurso.curso.id" +
						" FROM Curso curso " +
						" JOIN curso.situacaoCurso situacaoCurso " +
						" WHERE " + SQLUtil.gerarStringIn("curso.id", idsCurso) + " ";
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<Curso, SituacaoCurso> result = new HashMap<Curso, SituacaoCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			
			int i = 0;
			
			SituacaoCurso sc = new SituacaoCurso();
			sc.setCurso(new Curso());
			sc.setTipoSituacao(new TipoSituacao());
			
			sc.setId((Long)obj[i++]);
			sc.getTipoSituacao().setId((Long)obj[i++]);
			
			Long idCurso = parseLong(obj[i++]);
			
			result.put(new Curso(idCurso), sc);
		}
		
		return result;
	}
	
	/**
	 * Retorna as situações agrupadas pelo curso
	 * @param idsCurso
	 * @return
	 */
	public HashMap<Long, List<SituacaoCurso>> findByCurso(List<Long> idsCurso){
		String sql = 	" SELECT DISTINCT situacao.ID_CURSO, situacao.ID_CURSO_SITUACAO, " +
						" situacao.DH_SITUACAO_CURSO, situacao.DT_SITUACAO_CURSO, situacao.DS_USUARIO_ULTIMA_ALTERACAO, " +
						" tipo.ID_TP_SITUACAO_CURSO_PROGRAMA, tipo.nm_tipo_situacao " +
						" FROM ppg_gestao.CURSO_SITUACAO situacao " +
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo ON tipo.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TIPO_SITUACAO " +
						" WHERE " + SQLUtil.gerarStringIn("situacao.id_curso", idsCurso);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<SituacaoCurso>> mapSituacoes = new HashMap<Long, List<SituacaoCurso>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idCurso = parseLong(obj[i++]);
			
			SituacaoCurso sit = new SituacaoCurso();
			sit.setId(parseLong(obj[i++]));
			sit.setDataCadastro((Date)obj[i++]);
			sit.setDataAlteracaoSituacao((Date)obj[i++]);
			sit.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			
			sit.setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			sit.getTipoSituacao().setDenominacao((String)obj[i++]);
			
			if(!mapSituacoes.containsKey(idCurso))
				mapSituacoes.put(idCurso, new ArrayList<SituacaoCurso>());
			
			mapSituacoes.get(idCurso).add(sit);
		}
		
		return mapSituacoes;
	}

	public SituacaoCurso findBySuspensaoTemporaria(long idPies, int idSituacao){
		String sql = "select situacao.ID_CURSO_SITUACAO,\n" +
				"    		 situacao.ID_TIPO_SITUACAO,\n" +
				"    		 situacao.DH_SITUACAO_CURSO,\n" +
				"    		 situacao.DT_SITUACAO_CURSO,\n" +
				"    		 situacao.DS_USUARIO_ULTIMA_ALTERACAO,\n" +
				"    		 situacao.DH_ULTIMA_ALTERACAO" +
				" from PPG_GESTAO.CURSO_SITUACAO situacao\n" +
				"         left outer join curso.curso_ppg curso1_ on situacao.ID_CURSO = curso1_.id_curso\n" +
				"         left outer join curso.curso curso1_1_ on curso1_.id_curso = curso1_1_.id_curso\n" +
				"         left outer join corporativo.nivel_academico nivelacade2_\n" +
				"                         on curso1_1_.id_nivel_academico = nivelacade2_.id_nivel_academico\n" +
				"         left outer join corporativo.grau_academico grauacadem3_\n" +
				"                         on curso1_.id_grau_academico = grauacadem3_.id_grau_academico\n" +
				"         left outer join PPG_GESTAO.programa_modalidade programamo4_\n" +
				"                         on curso1_.id_programa_modalidade = programamo4_.ID_PROGRAMA_MODALIDADE\n" +
				"         left outer join ppg_gestao.PROGRAMA_PPG programa5_ on curso1_.ID_PROGRAMA = programa5_.ID_PROGRAMA\n" +
				"         left outer join PPG_GESTAO.CURSO_SITUACAO situacaocu6_\n" +
				"                         on curso1_.ID_CURSO_SITUACAO_ATUAL = situacaocu6_.ID_CURSO_SITUACAO\n" +
				"         left outer join ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tiposituac7_\n" +
				"                         on situacao.ID_TIPO_SITUACAO = tiposituac7_.ID_TP_SITUACAO_CURSO_PROGRAMA\n" +
				"where programa5_.ID_PROGRAMA = :idPies and ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacao ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPies", idPies);
		q.setParameter("idSituacao", idSituacao);

		@SuppressWarnings("unchecked")
		Object[] obj = (Object[]) q.getSingleResult();

			int i = 0;

			SituacaoCurso sit = new SituacaoCurso();
			sit.setId(parseLong(obj[i++]));
			sit.setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			sit.setDataCadastro((Date)obj[i++]);
			sit.setDataAlteracaoSituacao((Date)obj[i++]);
			sit.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			sit.setDhUltimaAlteracao((Date)obj[i++]);

		return sit;

	}
}
