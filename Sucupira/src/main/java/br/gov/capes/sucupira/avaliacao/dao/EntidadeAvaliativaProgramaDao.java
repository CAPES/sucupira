package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class EntidadeAvaliativaProgramaDao extends GenericDao {

	public List<EntidadeAvaliativaPrograma> findByContextoAvaliacao(long idContexto){
		
		String sql = "SELECT ENT.ID_ENT_AVALIATIVA_PROGRAMA, ENT.IN_ATIVO, CON.ID_CONTEXTO_AVALIACAO, " + 
					 "	  ETAPA.ID_ETAPA_AVALIACAO, TP_ETAPA.ID_TP_ETAPA, ETAPA.ID_SUBTP_ETAPA, " +
					 "	  programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " + 
					 "	  ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " + 
					 "	  modal.ID_PROGRAMA_MODALIDADE, modal.nm_programa_modalidade, " + 
					 "	  area.id_area_avaliacao, area.nm_area_avaliacao, " + 
					 "	  CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO, " +
					 "	  situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 "	  tpSituacao.NM_TIPO_SITUACAO  " + 
					 "FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA ent " + 
					 " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO " + 
					 " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON ETAPA.ID_ETAPA_AVALIACAO = CON.ID_ETAPA_AVALIACAO " + 
					 " JOIN PPG_AVALIACAO.TP_ETAPA TP_ETAPA ON ETAPA.ID_TP_ETAPA = TP_ETAPA.ID_TP_ETAPA " + 
					 " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = ent.ID_PROGRAMA " + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					 " JOIN CORPORATIVO.AREA_CONHECIMENTO CONHEC ON CONHEC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " + 
					 " JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = CONHEC.ID_AREA_AVALIACAO " + 
					 " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODAL ON MODAL.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " + 
					 " JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 " JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 " JOIN corporativo.instituicao_ensino ies ON programaIes.id_instituicao_ensino = ies.id_instituicao_ensino " + 
					 " JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " + 
					 "WHERE programaIes.IN_IES_PRINCIPAL = :principal " + 
					 " AND CON.ID_CONTEXTO_AVALIACAO = :idContexto";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idContexto", idContexto);
		
		List<EntidadeAvaliativaPrograma> resultado = new ArrayList<EntidadeAvaliativaPrograma>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			EntidadeAvaliativaPrograma entidade = new EntidadeAvaliativaPrograma();
			entidade.setId(parseLong(obj[i++]));
			entidade.setAtivo(parseBoolean(obj[i++]));
			entidade.setContextoAvaliacao(new ContextoAvaliacao(parseLong(obj[i++])));
			entidade.getContextoAvaliacao().setEtapaAvaliacao(new EtapaAvaliacao());
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setId(parseLong(obj[i++]));
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setTipoEtapa(new TipoEtapa(parseLong(obj[i++])));
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setSubtipoEtapa(new SubtipoEtapa(parseLong(obj[i++])));
			entidade.setPrograma(new Programa(parseLong(obj[i++])));
			entidade.getPrograma().setNome(parseString(obj[i++]));
			entidade.getPrograma().setCodigo(parseString(obj[i++]));
			entidade.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			entidade.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			entidade.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			entidade.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			entidade.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			entidade.getPrograma().setAreaConhecimento(new AreaConhecimento());
			entidade.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			entidade.getPrograma().getAreaConhecimento().setId(parseLong(obj[i++]));
			entidade.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			entidade.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			entidade.getPrograma().getSituacaoPrograma().setId(parseLong(obj[i++]));
			entidade.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			entidade.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(parseLong(obj[i++]));
			entidade.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			resultado.add(entidade);
		}
		
		return resultado;
	}
	
	public Map<Programa, EntidadeAvaliativaPrograma> findByContextoAvaliacaoProgramas(long idContexto, List<Long> idProgramas){
		
		String sql = "SELECT ENT.ID_ENT_AVALIATIVA_PROGRAMA, ENT.IN_ATIVO, CON.ID_CONTEXTO_AVALIACAO, " + 
					 "	  ETAPA.ID_ETAPA_AVALIACAO, TP_ETAPA.ID_TP_ETAPA, ETAPA.ID_SUBTP_ETAPA, " +
					 "	  programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " + 
					 "	  ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " + 
					 "	  modal.ID_PROGRAMA_MODALIDADE, modal.nm_programa_modalidade, " + 
					 "	  area.id_area_avaliacao, area.nm_area_avaliacao, " + 
					 "	  CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO " + 
					 "FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA ent " + 
					 " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO " + 
					 " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON ETAPA.ID_ETAPA_AVALIACAO = CON.ID_ETAPA_AVALIACAO " + 
					 " JOIN PPG_AVALIACAO.TP_ETAPA TP_ETAPA ON ETAPA.ID_TP_ETAPA = TP_ETAPA.ID_TP_ETAPA " + 
					 " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = ent.ID_PROGRAMA " + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					 " JOIN CORPORATIVO.AREA_CONHECIMENTO CONHEC ON CONHEC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " + 
					 " JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = CONHEC.ID_AREA_AVALIACAO " + 
					 " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODAL ON MODAL.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " + 
					 " JOIN corporativo.instituicao_ensino ies ON programaIes.id_instituicao_ensino = ies.id_instituicao_ensino " + 
					 " JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " + 
					 "WHERE programaIes.IN_IES_PRINCIPAL = :principal " + 
					 " AND CON.ID_CONTEXTO_AVALIACAO = :idContexto " +
					 " AND " + SQLUtil.gerarStringIn("programa.id_programa", idProgramas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idContexto", idContexto);
		
		Map<Programa, EntidadeAvaliativaPrograma> resultado = new HashMap<Programa, EntidadeAvaliativaPrograma>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			EntidadeAvaliativaPrograma entidade = new EntidadeAvaliativaPrograma();
			entidade.setId(parseLong(obj[i++]));
			entidade.setAtivo(parseBoolean(obj[i++]));
			entidade.setContextoAvaliacao(new ContextoAvaliacao(parseLong(obj[i++])));
			entidade.getContextoAvaliacao().setEtapaAvaliacao(new EtapaAvaliacao());
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setId(parseLong(obj[i++]));
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setTipoEtapa(new TipoEtapa(parseLong(obj[i++])));
			entidade.getContextoAvaliacao().getEtapaAvaliacao().setSubtipoEtapa(new SubtipoEtapa(parseLong(obj[i++])));
			entidade.setPrograma(new Programa(parseLong(obj[i++])));
			entidade.getPrograma().setNome(parseString(obj[i++]));
			entidade.getPrograma().setCodigo(parseString(obj[i++]));
			entidade.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			entidade.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			entidade.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			entidade.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			entidade.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			entidade.getPrograma().setAreaConhecimento(new AreaConhecimento());
			entidade.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			entidade.getPrograma().getAreaConhecimento().setId(parseLong(obj[i++]));
			entidade.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			
			resultado.put(entidade.getPrograma(),entidade);
		}
		
		return resultado;
	}
	
	/**
	 * Verifica se existem {@link PropostaPrograma} que sofreram alteração de situação na clientela
	 * 
	 * @param idContexto
	 * @param idSituacao
	 * @return
	 */
	public Map<ContextoAvaliacao,Boolean> existeProgramaAlteradoByContexto(Long tpEtapa, Long faseEtapa, Long idSituacao, boolean remocao) {
		
		String sql = " SELECT CON.ID_CONTEXTO_AVALIACAO, " +
					 "		  COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROGRAMA) " +
					 " FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO CON " +
					 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA ENT ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG PROGRAMA ON PROGRAMA.ID_PROGRAMA = ENT.ID_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA SITUACAO ON SITUACAO.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA ";
		
		if (!remocao){
			sql += ", PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
					 "		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON contexto.ID_CONTEXTO_AVALIACAO = entidade.ID_CONTEXTO_AVALIACAO ";
		}
		
		sql += 	 " WHERE etapa.ID_TP_ETAPA = :tpEtapa " +
				 "	AND etapa.ID_SUBTP_ETAPA = :faseEtapa " +
				 "	AND (SITUACAO.ID_TP_SITUACAO_AVAL_PROG <> :situacao " +
				 "		OR ENT.IN_ATIVO = :ativo) ";
		
		if (!remocao){
			sql += "	AND contexto.ID_CONTEXTO_AVALIACAO = con.ID_CONTEXTO_AVALIACAO "+
			 		" HAVING COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROGRAMA) = COUNT(DISTINCT entidade.ID_ENT_AVALIATIVA_PROGRAMA) ";
		} else
			sql += " HAVING COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROGRAMA) > 0 ";
		
		sql += " GROUP BY CON.ID_CONTEXTO_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("faseEtapa", faseEtapa);
		q.setParameter("ativo", Boolean.FALSE);
		q.setParameter("situacao", idSituacao);
			
		List<Object[]> result = q.getResultList();
		
		Map<ContextoAvaliacao,Boolean> resultado = new HashMap<ContextoAvaliacao,Boolean>();
		
		for (Object[] obj : result){
		
			int i = 0;
			
			ContextoAvaliacao contexto = new ContextoAvaliacao(((BigDecimal) obj[i++]).longValue());
			Long qnt = ((BigDecimal) obj[i++]).longValue();
			
			if (!resultado.containsKey(contexto))
				resultado.put(contexto, false);
			
		}
		
		return resultado;
		
	}
	
	public EntidadeAvaliativaPrograma findUltimaAnalise(long idPrograma, long periodo, boolean ativa) {
		return findUltimaByProgramaPeriodoTipoESubTipoEtapa(idPrograma, periodo, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, ativa);
	}
	
	public EntidadeAvaliativaPrograma findUltimaReconsideracao(long idPrograma, long periodo, boolean ativa) {
		return findUltimaByProgramaPeriodoTipoESubTipoEtapa(idPrograma, periodo, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	public EntidadeAvaliativaPrograma findUltimaCTCAnalise(long idPrograma, long periodo, boolean ativa) {
		return findUltimaByProgramaPeriodoTipoESubTipoEtapa(idPrograma, periodo, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, ativa);
	}
	
	public EntidadeAvaliativaPrograma findUltimaCTCReconsideracao(long idPrograma, long periodo, boolean ativa) {
		return findUltimaByProgramaPeriodoTipoESubTipoEtapa(idPrograma, periodo, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	/**
	 * Recupera uma {@link EntidadeAvaliativaPrograma} que esteja ativa de acordo com a 
	 * programa e o tipo da etapa
	 * 
	 * @param idPrograma
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaPrograma findUltimaByProgramaPeriodoTipoESubTipoEtapa(long idPrograma, long periodo, long idTipoEtapa, long idSubTipoEtapa, boolean ativa){
		
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(idTipoEtapa);
		boolean whereSubTipoEtapa = ValidatorUtil.isNotEmpty(idSubTipoEtapa);
		
		try {
			String hql = "SELECT entidade " +
						" FROM EntidadeAvaliativaPrograma entidade " +
						"  JOIN entidade.contextoAvaliacao contexto " +
						" WHERE entidade.ativo = :ativo " +
						" AND entidade.programa.id = :idPrograma " +
						" AND contexto.etapaAvaliacao.periodoAvaliacao.id = :periodo ";
			
			if (whereTipoEtapa)
				hql += " AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa ";
			
			if (whereSubTipoEtapa)
				hql += " AND entidade.contextoAvaliacao.etapaAvaliacao.subtipoEtapa.id = :idSubTipoEtapa ";
			
			hql += "ORDER BY entidade.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", ativa);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("periodo", periodo);
			
			if (whereTipoEtapa)
				q.setParameter("idTipoEtapa", idTipoEtapa);
			
			if (whereSubTipoEtapa)
				q.setParameter("idSubTipoEtapa", idSubTipoEtapa);
			
			q.setMaxResults(1);
			
			EntidadeAvaliativaPrograma entidade = (EntidadeAvaliativaPrograma)q.getSingleResult();
			
			return entidade;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}
