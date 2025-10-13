package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoEntidadeSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Realiza as consultas que diz respeito aos históricos de solicitações
 * 
 * @author Mário Melo
 *
 */
@Named
public class HistoricoSolicitacaoDao extends GenericDao {
	
	/**
	 * Verifica se permite nova solicitação de programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteNovaSolicitarNovoNome(long idPrograma, List<Long> idsCurso) throws DAOException {
		
		StringBuilder hql = new StringBuilder();
		List<HistoricoSolicitacao> result = new ArrayList<HistoricoSolicitacao>();

		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereCursos = ValidatorUtil.isNotEmpty(idsCurso);
		
		try{
			hql.append(	" SELECT h " +
					" FROM   HistoricoSolicitacao h " +
					" INNER JOIN h.solicitacao solicitacao " +
					" INNER JOIN solicitacao.tipo tipo " +
					" INNER JOIN solicitacao.solicitacaoCadastroAlteracoes solAlt " +
					" WHERE  tipo.id = :idTipo  " );


			if(wherePrograma && whereCursos) {
				hql.append(
						" AND ( " +
								"			(solAlt.idEntidade = :idPrograma AND solAlt.codigoTipoEntidade = :codigoTipoEntidadePrograma) " +
								"			OR (" + SQLUtil.gerarStringIn("solAlt.idEntidade",idsCurso) + " AND solAlt.codigoTipoEntidade = :codigoTipoEntidadeCurso) " +
								" 						" +
								"	  ) "
				);
			} else if(wherePrograma) {
				hql.append(" AND (solAlt.idEntidade = :idPrograma AND solAlt.codigoTipoEntidade = :codigoTipoEntidadePrograma) ");
			} else if(whereCursos) {
				hql.append(" AND (" + SQLUtil.gerarStringIn("solAlt.idEntidade",idsCurso) + " AND solAlt.codigoTipoEntidade = :codigoTipoEntidadeCurso) ");
			}

			hql.append(" ORDER BY h.dhUltimaAlteracao DESC ");

			
			Query q = getEntityManager().createQuery(hql.toString());
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idTipo", TipoSolicitacao.MUDANCA_NOME);

			if(wherePrograma && whereCursos) {
				q.setParameter("codigoTipoEntidadePrograma", TipoEntidadeSolicitacao.PROGRAMA);
				q.setParameter("codigoTipoEntidadeCurso",    TipoEntidadeSolicitacao.CURSO);
			} else if(wherePrograma) {
				q.setParameter("codigoTipoEntidadePrograma", TipoEntidadeSolicitacao.PROGRAMA);
			} else if(whereCursos) {
				q.setParameter("codigoTipoEntidadeCurso",    TipoEntidadeSolicitacao.CURSO);
			}

			
			result = q.getResultList();
			
			if( ValidatorUtil.isEmpty(result)){
				return true;
			} else {
				HistoricoSolicitacao h = result.iterator().next();
				if(h.getStatus() == StatusSolicitacao.HOMOLOGADA || h.getStatus() == StatusSolicitacao.RECUSADA) {
					return true;
				} else {
					return false;
				}				
			}	
			
			
		} catch(Exception e) {
			throw new DAOException(e);
		}
		
	}

	/**
	 * Verifica se permite a solicitação de curso
	 * 
	 * @param idCurso
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteSolicitarNomeCurso(long idCurso) throws DAOException { 	
		
		StringBuilder hql = new StringBuilder();
		List<HistoricoSolicitacao> result = new ArrayList<HistoricoSolicitacao>();
		
		try{
			hql.append(	" SELECT h " +
						" FROM   HistoricoSolicitacao h " +
						" INNER JOIN h.solicitacao solicitacao " +
						" INNER JOIN solicitacao.tipo tipo " +
						" INNER JOIN solicitacao.solicitacaoAlteracaoCurso solAltCurso " +
						" INNER JOIN solAltCurso.curso curso " +
					   	" WHERE  curso.id = :idCurso and tipo.id = :idTipo " +
					   	" ORDER BY h.id DESC  ");
			
			Query q = getEntityManager().createQuery(hql.toString());
			q.setParameter("idCurso", idCurso);
			q.setParameter("idTipo", TipoSolicitacao.MUDANCA_NOME_CURSO);
			
			result = q.getResultList();
			
			
			if( ValidatorUtil.isEmpty(result)){
				return true;
			} else {
				HistoricoSolicitacao h = result.iterator().next();
				if(h.getStatus() == StatusSolicitacao.HOMOLOGADA || h.getStatus() == StatusSolicitacao.RECUSADA) {
					return true;
				} else {
					return false;
				}				
			}			
			
			
		} catch(Exception e) {
			throw new DAOException(e);
		}
		
		
		
	}
	
	/**
	 * Verifica se permite a solicitação de data de Curso
	 * 
	 * @param idCurso
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteSolicitarDataCurso(long idCurso)  throws DAOException { 	
		
		String hql =" SELECT situacaoAtual.id, situacaoAtual.status " +
					
					" FROM  SolicitacaoCoordenador solicitacao " +
					" JOIN solicitacao.situacao situacaoAtual " +
					" JOIN solicitacao.solicitacaoAlteracaoCurso solAltCurso " +
				   	
					" WHERE solAltCurso.curso.id = :idCurso " +
				   	" AND solicitacao.tipo.id = :idTipo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idCurso", idCurso);
		q.setParameter("idTipo", TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			HistoricoSolicitacao situacao = new HistoricoSolicitacao();
			situacao.setId(parseLong(obj[i++]));
			situacao.setStatusSolicitacao(new StatusSolicitacao(parseInteger(obj[i++])));
			if(!situacao.getStatusSolicitacao().isHomologado() && !situacao.getStatusSolicitacao().isRecusada()){
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por recuperar o historico de situações de uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Collection<HistoricoSolicitacao> findHistorico(long idSolicitacao){
		String hql = "SELECT DISTINCT(historico) " +
				"FROM HistoricoSolicitacao historico " +
				"WHERE historico.solicitacao.id = :idSolicitacao " +
				"ORDER BY historico.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		return q.getResultList();
	}
	
	/**
	 * Responsável pro recuperar o histórico das solicitações
	 * 
	 * @param idSolicitacoes
	 * @return
	 */
	public Map<Long, Collection<HistoricoSolicitacao>> findHistoricoSolicitacoes(long[] idSolicitacoes){
		String hql = 	" SELECT DISTINCT historico.id, historico.status, historico.dataCadastro, solicitacao.id, solicitacao.dataSolicitacao " +
						" FROM HistoricoSolicitacao historico " +
						" inner join historico.solicitacao solicitacao " +				
						" WHERE solicitacao.id in " + SQLUtil.gerarStringIn(idSolicitacoes) +
						" ORDER BY historico.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Collection<HistoricoSolicitacao>> mapa = new HashMap<Long, Collection<HistoricoSolicitacao>>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);			
			
			HistoricoSolicitacao h = new HistoricoSolicitacao();
			h.setSolicitacao(new SolicitacaoCoordenador());

			h.setId(parseLong(obj[0]));
            h.setStatus(parseInteger(obj[1]));
			h.setDataCadastro((Date)obj[2]);
			h.getSolicitacao().setId( (long)obj[3] );
			h.getSolicitacao().setDataSolicitacao(parseDate(obj[4]));

			
			Long idSolicitacao = h.getSolicitacao().getId();
			
			if(mapa.containsKey(idSolicitacao)) {
				Collection<HistoricoSolicitacao> historicoDaSolicitacao = mapa.get(idSolicitacao);
				historicoDaSolicitacao.add(h);				
			} else {
				Collection<HistoricoSolicitacao> historicoDaSolicitacao = new ArrayList<HistoricoSolicitacao>();
				historicoDaSolicitacao.add(h);
				mapa.put(idSolicitacao, historicoDaSolicitacao);
			}
				
		}
		
		return mapa;
	}
	
	/**
	 * Responsável pro recuperar o histórico das solicitações
	 * 
	 * @param idSolicitacoes
	 * @param homologada 
	 * @return
	 */
	public Map<Long, HistoricoSolicitacao> findDetalhamentoHistorico(List<Long> idSolicitacoes, int idStatusSolicitacao){
		String hql = 	" SELECT  historico.dataCadastro, historico.id, historico.solicitacao.id, historico.observacao " +
						" FROM HistoricoSolicitacao historico " +
						" inner join historico.solicitacao solicitacao " +		
						" WHERE " +SQLUtil.gerarStringIn(" solicitacao.id ", idSolicitacoes) +
						" AND historico.status = :idStatusSolicitacao " +
						" ORDER BY historico.id ASC ";
		
		Query q = getEntityManager().createQuery(hql);

		q.setParameter("idStatusSolicitacao", idStatusSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, HistoricoSolicitacao> mapa = new HashMap<Long, HistoricoSolicitacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);			
			
			HistoricoSolicitacao historicoSolicitacao = new HistoricoSolicitacao();
			historicoSolicitacao.setSolicitacao(new SolicitacaoCoordenador());
			
			historicoSolicitacao.setDataCadastro((Date)obj[0]);
			historicoSolicitacao.setId((Long)obj[1]);
			historicoSolicitacao.getSolicitacao().setId((Long)obj[2] );
			historicoSolicitacao.setObservacao((String)obj[3]);
			
			Long idSolicitacao = historicoSolicitacao.getSolicitacao().getId();
			
			if(mapa.containsKey(idSolicitacao)) {
				HistoricoSolicitacao historicoDaSolicitacao = mapa.get(idSolicitacao);
			} else {
				mapa.put(idSolicitacao, historicoSolicitacao);
			}
				
		}
		
		return mapa;
	}

	public HistoricoSolicitacao findAtualBySolicitacao(long idSolicitacao){
		String sql = " SELECT situacaoAtual.ID_SOL_ALTERACAO_SITUACAO, "+
					 "	   situacaoAtual.ST_SOLICITACAO_ALTERACAO, "+
					 "	   situacaoAtual.DS_OBSERVACAO "+
					 " FROM PPG_GESTAO.solicitacao_alteracao solicitacao " +
					 "	JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO situacaoAtual ON situacaoAtual.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL"+
					 " WHERE solicitacao.ID_SOLICITACAO= :idSolicitacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idSolicitacao", idSolicitacao);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;
			
			HistoricoSolicitacao situacao = new HistoricoSolicitacao(parseLong(obj[i++]));
			situacao.setStatus(parseInteger(obj[i++]));
			situacao.setObservacao(parseString(obj[i++]));
			
			return situacao;
		} catch (NoResultException e){
			return null;
		}
		
		
	}
	
}
