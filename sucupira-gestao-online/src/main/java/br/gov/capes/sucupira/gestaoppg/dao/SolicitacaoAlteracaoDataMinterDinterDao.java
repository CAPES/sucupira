package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoDataMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Dao que agrega as consultas sobre as Solicitações de Minter/Dinter
 * @author Jusabe Samuel
 */
public class SolicitacaoAlteracaoDataMinterDinterDao extends GenericDao{

	/**
	 * Responsável por recuperar todos os programas minter e/ou dinter de uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<SolicitacaoAlteracaoDataMinterDinter> findMinterDinterBySolicitacao(long idSolicitacao){
		String hql = "SELECT DISTINCT(solAltMinterDinter) " +
				"FROM SolicitacaoCoordenador solicitacao " +
				"JOIN solicitacao.solicitacaoAlteracaoMinterDinter solAltMinterDinter " +
				"WHERE solicitacao.id = :idSolicitacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<SolicitacaoAlteracaoDataMinterDinter> lista = q.getResultList();
				
		return lista;
	}
	
	public boolean existeSolicitacaoDataMinterDinter(List<Long> idsMinterDinter, boolean inicio){
		
		List<Integer> idsStatus = new ArrayList<Integer>();
		idsStatus.add(StatusSolicitacao.RECUSADA);
		if (!inicio)
			idsStatus.add(StatusSolicitacao.HOMOLOGADA);
		
		String sql = " SELECT COUNT(solicitacao.id_solicitacao) " +
					 " FROM ppg_gestao.solicitacao_alteracao solicitacao " + 
					 " JOIN PPG_GESTAO.SOL_ALTERACAO_MINTER_DINTER sol_minter_dinter " +
					 " ON solicitacao.ID_SOLICITACAO = sol_minter_dinter.ID_SOLICITACAO " +
					 " INNER JOIN ppg_gestao.sol_alteracao_situacao status " + 
					 " ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " + 
					 " WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo " + 
					 " AND " + SQLUtil.gerarStringNotIn("status.ST_SOLICITACAO_ALTERACAO", idsStatus) +
					 " AND " + SQLUtil.gerarStringIn("sol_minter_dinter.id_minter_dinter", idsMinterDinter);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (inicio)
			q.setParameter("idTipo", TipoSolicitacao.INICIO_MINTER_DINTER);
		else
			q.setParameter("idTipo", TipoSolicitacao.FIM_MINTER_DINTER);
		
		Long solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
		
		return solicitacoes > 0;
		
	}


	public Integer qtdeSolicitacaoDataMinterDinterInicio(Long idPrograma, List<Integer> tiposIguaisMinterDinter, Set<String> cdPropostasIgnorar){

		List<Integer> idsStatus = new ArrayList<Integer>();
		idsStatus.add(StatusSolicitacao.ENVIADA);
		idsStatus.add(StatusSolicitacao.RETORNADA);
		idsStatus.add(StatusSolicitacao.RECUSADA);
		idsStatus.add(StatusSolicitacao.AUTORIZADA);

		String sql = " SELECT COUNT(minterDinter.ID_MINTER_DINTER) " +
				" FROM PPG_GESTAO.MINTER_DINTER minterDinter " +
				" JOIN PPG_GESTAO.SOL_ALTERACAO_MINTER_DINTER sol_minter_dinter ON minterDinter.ID_MINTER_DINTER = sol_minter_dinter.ID_MINTER_DINTER " +
				" JOIN ppg_gestao.solicitacao_alteracao solicitacao ON sol_minter_dinter.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL" +
				" LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = minterDinter.ID_PROGRAMA_INSTITUICAO_ENSINO" +
				" WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo " +
				" AND pies.ID_PROGRAMA = :idPrograma " +
				" AND " + SQLUtil.gerarStringIn("status.ST_SOLICITACAO_ALTERACAO", idsStatus) +
				" AND " + SQLUtil.gerarStringIn("minterDinter.ID_TIPO_MINTER_DINTER", tiposIguaisMinterDinter);
		if (cdPropostasIgnorar != null && !cdPropostasIgnorar.isEmpty())
			sql += " AND " + SQLUtil.gerarStringNotInAsString("minterDinter.CD_PROPOSTA", cdPropostasIgnorar);

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idTipo", TipoSolicitacao.INICIO_MINTER_DINTER);
		BigDecimal result = (BigDecimal) q.getSingleResult();
		return result.intValue();
	}

	public int qtdProgramasMinterDinterAtivoByTiposPrograma(long idPrograma, List<Integer> tiposIguais){

		String sql = " SELECT DISTINCT minterdinter.id_minter_dinter " +
				" FROM ppg_gestao.minter_dinter minterdinter " +
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes " +
				" ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = minterdinter.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				" WHERE minterdinter.dt_inicio IS NOT NULL " +
				" AND minterdinter.dt_inicio <= :dataAtual " +
				" AND ( minterdinter.dt_fim IS NULL OR minterdinter.dt_fim >= :dataAtual ) " +
				" AND progIes.id_programa = :idPrograma " +
				" AND " + SQLUtil.gerarStringIn("minterdinter.ID_TIPO_MINTER_DINTER", tiposIguais);
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);
		q.setParameter("dataAtual", new Date());

		return q.getResultList().size();

	}

	public Date findDataFimUltimoProjetoConcluido(long idPrograma, List<Integer> idsTipos) {

		String sql = " select max(md.DT_FIM) " +
				" from ppg_gestao.minter_dinter md " +
				" join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pgIes " +
				" on md.ID_PROGRAMA_INSTITUICAO_ENSINO = pgIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				" where pgIes.ID_PROGRAMA = :idPrograma " +
				"  and md.DT_FIM is not null " +
				"  and md.DT_FIM < :dataAtual " +
				" and " + SQLUtil.gerarStringIn("md.ID_TIPO_MINTER_DINTER", idsTipos) +
				" and ROWNUM = 1 " +
				" order by md.DT_FIM desc ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);
		q.setParameter("dataAtual", new Date());

		return !q.getResultList().isEmpty() ? (Date) q.getResultList().get(0) : null;
	}
}
