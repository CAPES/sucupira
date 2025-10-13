package br.gov.capes.sucupira.ppgcoleta.dao;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.Resource;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.transaction.UserTransaction;

import org.hibernate.Session;

import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

public class GerenciadorFilaProcessamentoDao {

	@Resource
	private UserTransaction tx;
	
	@Inject
	private EntityManager entityManager;
	
	/**
	 * Busca pelo próximo da {@link FilaProcessamento} a ser processado e atualizada para Em Processamento
	 * 
	 * @return
	 * @throws Exception 
	 */
	public synchronized FilaProcessamento recuperarProximoFila() throws Exception{
		try{
			
			FilaProcessamento filaParaRetorno = null;

			tx.begin();
				
				long idFilaProcessamento = recuperarIdProximoFilaLocandoLinha();
				
				if(idFilaProcessamento > 0){
					colocarElementoFilaParaEmProcessamento(idFilaProcessamento);
					filaParaRetorno = (FilaProcessamento)getSession().get(FilaProcessamento.class, idFilaProcessamento);
				}
			
			tx.commit();
			
			return filaParaRetorno;		
			
		}catch(Exception e){
			tx.rollback();
			throw e;
		}
	}
	
	private long recuperarIdProximoFilaLocandoLinha(){
		
		String sql = 	" SELECT fila.id_fila_processamento " +
						" FROM ppg_coleta.fila_processamento fila " +
						" WHERE fila.situacao = :naoProcessado " +
						" FOR UPDATE " +
						" ORDER BY fila.AN_SOLICITACAO_PROCESSAMENTO, fila.nr_solicitacao_processamento ";

		Query q = entityManager.createNativeQuery(sql);
		q.setParameter("naoProcessado", FilaProcessamento.NAO_PROCESSADO);
		
		@SuppressWarnings("unchecked")
		List<Object> idsFila = q.getResultList();
		
		if(idsFila.isEmpty()){
			return 0;
		}
		
		BigDecimal idFila = (BigDecimal) idsFila.get(0);
		
		return idFila.longValue();
	}
	
	private void colocarElementoFilaParaEmProcessamento(long idFilaProcessamento){
		if(idFilaProcessamento > 0){
			org.hibernate.Query q = getSession().createSQLQuery("UPDATE ppg_coleta.fila_processamento SET situacao = :situacao WHERE id_fila_processamento = :idFilaProcessamento");
			q.setParameter("situacao", FilaProcessamento.EM_PROCESSAMENTO);
			q.setParameter("idFilaProcessamento", idFilaProcessamento);
			q.executeUpdate();
		}
	}

	private Session getSession(){
		return (Session)entityManager.getDelegate();
	}
	
}
