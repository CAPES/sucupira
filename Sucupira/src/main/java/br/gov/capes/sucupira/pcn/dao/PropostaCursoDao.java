package br.gov.capes.sucupira.pcn.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Classe Dao responsável em realizar as consultas que diz respeito as propostas de curso
 * 
 * @author Taeko Elias
 *
 */
public class PropostaCursoDao extends GenericDao {

	/**
	 * Recupera as {@link PropostaCurso} de acordo com o id da proposta passado como parâmentro
	 * 
	 * @param idPropostas
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public Map<Long , List<PropostaCurso>> findPropostaCursoByProposta(List<Long> idPropostas) {
		
		String sql = "SELECT propCurso.ID_PROP_PROGRAMA," +
				"			 propCurso.ID_PROP_CURSO, " +
				"			 propCurso.NM_PROP_CURSO, " +
				" 			 grauPropCurso.ID_GRAU_ACADEMICO AS idGrauProp, " +
				" 			 grauPropCurso.NM_GRAU_ACADEMICO AS nmGrauProp, " +
				"			 propCurso.ST_SITUACAO_ATUAL, " +
				"			 propCurso.TP_ACAO, " +
				"			 propCurso.QT_CREDITO_DISCIPLINA, " +
				"			 propCurso.QT_CREDITO_CONCLUSAO, " +
				"			 propCurso.QT_CREDITO_OUTRA_ATIVIDADE, " +
				"			 propCurso.QT_VAGA_SELECAO, " +
				"			 propCurso.QT_EQUIVALENCIA, " +
				"			 propCurso.DS_OBJETIVO, " +
				"			 propCurso.DS_OFERTA_CURSO, " +
				"			 propCursoAssoc.ID_PROP_CURSO_CURSO, " +
				"			 cursoPPG.ID_CURSO, " +
				"			 cursoPPG.NM_CURSO," +
				"			 cursoPPG.CD_CURSO_PPG," +
				"			 cursoPPG.DT_FUNCIONAMENTO_PREVISTA, " +
				"			 grauCurso.ID_GRAU_ACADEMICO AS idGrauCurso, " +
				"			 grauCurso.NM_GRAU_ACADEMICO AS nmGrauCurso, " +
				"			 programaPPG.ID_PROGRAMA, " +
				"			 programaPPG.CD_PROGRAMA_PPG, " +
				"			 programaPPG.NM_PROGRAMA, " +
				"			 programaSit.ID_PROGRAMA_SITUACAO, " +
				"			 tpSitPrograma.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
				"			 tpSitPrograma.NM_TIPO_SITUACAO " +
				"	  FROM PPG_PCN.PROP_CURSO propCurso " +
				"		INNER JOIN CORPORATIVO.GRAU_ACADEMICO grauPropCurso ON grauPropCurso.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO" +
				"		LEFT JOIN PPG_PCN.PROP_CURSO_CURSO propCursoAssoc ON propCursoAssoc.ID_PROP_CURSO = propCurso.ID_PROP_CURSO " +
				"		LEFT JOIN CURSO.CURSO_PPG cursoPPG ON cursoPPG.ID_CURSO = propCursoAssoc.ID_CURSO  " +
				"		LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grauCurso ON cursoPPG.ID_GRAU_ACADEMICO = grauCurso.ID_GRAU_ACADEMICO " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programaPPG ON programaPPG.ID_PROGRAMA = cursoPPG.ID_PROGRAMA " +
				"		LEFT JOIN PPG_GESTAO.PROGRAMA_SITUACAO programaSit ON programaSit.ID_PROGRAMA_SITUACAO = programaPPG.ID_PROGRAMA_SITUACAO_ATUAL " +
				"		LEFT JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSitPrograma ON tpSitPrograma.ID_TP_SITUACAO_CURSO_PROGRAMA = programaSit.ID_TP_SITUACAO_PROGRAMA  " +
				"	  WHERE 1 = 1 ";
		
		sql += " AND " + SQLUtil.gerarStringIn("propCurso.ID_PROP_PROGRAMA", idPropostas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaCurso>> resultado = new HashMap<Long, List<PropostaCurso>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.setPropostaPrograma(new PropostaPrograma());
			propCurso.setAreasCurso(new ArrayList<PropostaAreaConcCurso>());
			propCurso.setAssociacoesCurso(new ArrayList<AssociacaoCurso>());
			propCurso.setGrauAcademico(new GrauAcademico());
			
			propCurso.getPropostaPrograma().setId(((BigDecimal) obj[i++]).longValue());
			propCurso.setId(((BigDecimal) obj[i++]).longValue());
			propCurso.setNomeCurso((String) obj[i++]);
			propCurso.getGrauAcademico().setId(((BigDecimal) obj[i++]).longValue());
			propCurso.getGrauAcademico().setNome((String) obj[i++]);
			propCurso.setSituacao(((BigDecimal) obj[i++]).longValue());
			propCurso.setTipoHistorico(((BigDecimal) obj[i++]).intValue());
			propCurso.setCreditoDisciplina(((BigDecimal) obj[i++]).longValue());
			propCurso.setCreditoConclusao(((BigDecimal) obj[i++]).longValue());
			propCurso.setCreditoOutraAtividade(((BigDecimal) obj[i++]).longValue());
			propCurso.setVagasSelecao(((BigDecimal) obj[i++]).longValue());
			propCurso.setQtdEquivalencia(((BigDecimal) obj[i++]).longValue());
			propCurso.setObjetivo(parseString(obj[i++]));
			propCurso.setOfertaCurso(parseString(obj[i++]));

			Object assPropCurso = obj[i++];
			AssociacaoCurso assCurso = new AssociacaoCurso();
			assCurso.setCurso(new Curso());
			assCurso.getCurso().setPrograma(new Programa());
			assCurso.getCurso().setGrauAcademico(new GrauAcademico());
			assCurso.setPropostaCurso(propCurso);
			
			if(assPropCurso != null) {
				assCurso.setId(((BigDecimal) assPropCurso).longValue());
				assCurso.getCurso().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().setNome(parseString(obj[i++]));
				assCurso.getCurso().setCodigo(parseString(obj[i++]));
				assCurso.getCurso().getPrograma().setDataInicioFuncionamento((Date) obj[i++]);
				assCurso.getCurso().getGrauAcademico().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getGrauAcademico().setNome((String) obj[i++]);
				assCurso.getCurso().getPrograma().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().setCodigo((String) obj[i++]);
				assCurso.getCurso().getPrograma().setNome((String) obj[i++]);
				assCurso.getCurso().getPrograma().setSituacaoPrograma(new SituacaoPrograma());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().getTipoSituacao().setId(((BigDecimal) obj[i++]).longValue());
				assCurso.getCurso().getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[i++]);
				propCurso.getAssociacoesCurso().add(assCurso);
			}
			
			if (!resultado.containsKey(propCurso.getPropostaPrograma().getId()))
				resultado.put(propCurso.getPropostaPrograma().getId(), new ArrayList<PropostaCurso>());
			
			if (!resultado.get(propCurso.getPropostaPrograma().getId()).contains(propCurso)){

				resultado.get(propCurso.getPropostaPrograma().getId()).add(propCurso);
			
			}else {
				int posProp = resultado.get(propCurso.getPropostaPrograma().getId()).indexOf(propCurso);
				PropostaCurso prop = resultado.get(propCurso.getPropostaPrograma().getId()).get(posProp);
				
				if (!prop.getAssociacoesCurso().contains(assCurso))
					resultado.get(propCurso.getPropostaPrograma().getId()).get(posProp).getAssociacoesCurso().add(assCurso);
			}
				
		}
		
		return resultado;
	}
	
	public Map<Long, List<PropostaAreaConcCurso>> findPropostaAreaConcCursoByProposta(Long idProposta){
	
		String sql = "SELECT pacc.ID_PROP_AREA_CONCEN_CURSO, " +
				"			 pac.ID_PROP_AREA_CONCENTRACAO, " +
				"			 pc.ID_PROP_CURSO " +
				"	  FROM PPG_PCN.PROP_AREA_CONCENTRACAO_CURSO pacc " +
				"		JOIN PPG_PCN.PROP_CURSO pc ON pc.ID_PROP_CURSO = pacc.ID_PROP_CURSO " +
				"		JOIN PPG_PCN.PROP_AREA_CONCENTRACAO pac ON pacc.ID_PROP_AREA_CONCENTRACAO = pac.ID_PROP_AREA_CONCENTRACAO " +
				"		JOIN PPG_PCN.PROP_PROGRAMA pp ON pacc.ID_PROP_PROGRAMA = pp.ID_PROP_PROGRAMA " +
				"	  WHERE pp.ID_PROP_PROGRAMA = :prop " +
				"	  ORDER BY pc.ID_PROP_CURSO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("prop", idProposta);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaAreaConcCurso>> resultado = new HashMap<Long, List<PropostaAreaConcCurso>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaAreaConcCurso pacc = new PropostaAreaConcCurso();
			PropostaCurso pc = new PropostaCurso();
			PropostaAreaConcentracao pac = new PropostaAreaConcentracao();
			
			pacc.setId(((BigDecimal) obj[i++]).longValue());
			pac.setId(((BigDecimal) obj[i++]).longValue());
			pc.setId(((BigDecimal) obj[i++]).longValue());
			
			pacc.setPropostaArea(pac);
			pacc.setPropostaCurso(pc);
			
			if (!resultado.containsKey(pc.getId())){
				resultado.put(pc.getId(), new ArrayList<PropostaAreaConcCurso>());
				resultado.get(pc.getId()).add(pacc);
			} else
				resultado.get(pc.getId()).add(pacc);
				
		}
		
		return resultado;
	}
	
	public List<PropostaCurso> findByPropostaPrograma (Long idProposta) {
		String sql = "SELECT propCurso.ID_PROP_CURSO, " +
				"			 propCurso.NM_PROP_CURSO, " +
				"			 grau.ID_GRAU_ACADEMICO, " +
				"			 grau.NM_GRAU_ACADEMICO " +
				"	  FROM PPG_PCN.PROP_CURSO propCurso" +
				"		JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO" +
				"	  WHERE propCurso.ID_PROP_PROGRAMA = :idProposta ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", idProposta);
		
		List<PropostaCurso> resultado = new ArrayList<PropostaCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result){
			int i = 0;
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.setId(parseLong(obj[i++]));
			propCurso.setNomeCurso(parseString(obj[i++]));
			GrauAcademico grau = new GrauAcademico(parseLong(obj[i++]));
			grau.setNome(parseString(obj[i++]));
			
			propCurso.setGrauAcademico(grau);
			
			if (!resultado.contains(propCurso))
				resultado.add(propCurso);
		}
		
		return resultado;
	}
	
}
