package br.gov.capes.arq.dao;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.Query;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.seguranca.dominio.ErroOperacao;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;

/**
 * Responsável pelas consulta de log nos registros
 * 
 * @author Mário Melo
 *
 */
public class RegistroLogDao extends GenericDao{
	
	private static final long serialVersionUID = 1L;

	private static final String schema = "ppg_auditoria";
	
	private static final String table = "RASTREIO_OPERACAO";
	
	private static final String tableErro = "ERRO_OPERACAO";
	
	private static final String queryInsertOperacaoComErro = "INSERT INTO " + schema +"."+ table + "(ID_RASTREIO_OPERACAO,ID_REGISTRO_ENTRADA,DS_URL,DS_PARAMETRO,NR_TEMPO,DS_USUARIO_ULTIMA_ALTERACAO,DH_ULTIMA_ALTERACAO, ID_ERRO_OPERACAO) " +  "VALUES (?,?,?,?,?,?,?,?)";
	private static final String queryInsertOperacaoSemErro = "INSERT INTO " + schema +"."+ table + "(ID_RASTREIO_OPERACAO,ID_REGISTRO_ENTRADA,DS_URL,DS_PARAMETRO,NR_TEMPO,DS_USUARIO_ULTIMA_ALTERACAO,DH_ULTIMA_ALTERACAO) " +  "VALUES (?,?,?,?,?,?,?)";
	
	private static final String queryInsertErro = "INSERT INTO " + schema +"."+ tableErro + "(ID_ERRO_OPERACAO,DS_ERRO_OPERACAO,DH_ERRO_OPERACAO,dh_ultima_alteracao,DS_USUARIO_ULTIMA_ALTERACAO) " +  "VALUES (?,?,?,?,?)";
	
	private static final String querySequence = "select ppg_auditoria.sq_RASTREIO_OPERACAO.nextval from dual";
	
	private static final String querySequenceErro = "select ppg_auditoria.sq_erro_OPERACAO.nextval from dual";
	
	
	/**
	 * Método responsável pelo registro de log de operação
	 * 
	 * @param logOperacao
	 * @throws Exception
	 */
	@TransactionAttribute(TransactionAttributeType.REQUIRED) 
	public void registrarLogOperacao(RastreioOperacao logOperacao) throws Exception {
		try {
			Query q = null;
			if(logOperacao.getErroOperacao() != null)
				q = getEntityManager().createNativeQuery(queryInsertOperacaoComErro);
			else
				q = getEntityManager().createNativeQuery(queryInsertOperacaoSemErro);
			
			int j = 1;
			
			q.setParameter(j++, getNextIdRastreioOperacao());
			q.setParameter(j++, logOperacao.getRegistroEntrada().getId());
			//q.setParameter(j++, new Timestamp(logOperacao.getDataOperacao().getTime()));
			q.setParameter(j++, logOperacao.getUrl());
			q.setParameter(j++, logOperacao.getParametro());
			q.setParameter(j++, logOperacao.getTempoOperacao());
			q.setParameter(j++, logOperacao.getDsUsuarioUltimaAlteracao());
			q.setParameter(j++, new Date());
			
			if(logOperacao.getErroOperacao() != null){
				q.setParameter(j++, gravaErro(logOperacao.getErroOperacao()));
			}
			
			q.executeUpdate();
			getEntityManager().flush();
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Salva o erro gerado pelas operações realizadas pelos usuários no banco de dados
	 * 
	 * @param erroOperacao
	 * @return
	 * @throws ArqException
	 */
	@TransactionAttribute(TransactionAttributeType.REQUIRED) 
	private long gravaErro(ErroOperacao erroOperacao) throws ArqException{
		try {
			
			Query q = getEntityManager().createNativeQuery(queryInsertErro);
			
			int j = 1;
			
			long idErro = getNextIdErroOperacao();
			q.setParameter(j++, idErro);
			q.setParameter(j++, erroOperacao.getStackTrace());
			q.setParameter(j++, new Timestamp(erroOperacao.getDataHora().getTime()));
			q.setParameter(j++, new Date());
			q.setParameter(j++, erroOperacao.getDsUsuarioUltimaAlteracao());
			
			q.executeUpdate();
			getEntityManager().flush();
			
			return idErro;
		} catch (Exception e) {
			throw new ArqException(e);
		}
	}
	
	/**
	 * Recupera o próximo Id de arquivo disponível. Este método deve ser chamado antes da 
	 * inserção de um novo arquivo
	 *
	 * @return
	 * @throws Exception 
	 */
	@TransactionAttribute(TransactionAttributeType.NEVER)
	private long getNextIdRastreioOperacao() throws Exception  {
		
		try {
			
			//con = getConnection();
			Query q = getEntityManager().createNativeQuery(querySequence);
			//OraclePreparedStatement st = (OraclePreparedStatement) con.prepareStatement();
			
			Long id =  ((BigDecimal) q.getSingleResult()).longValue();
			
			return id;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 0;
	}
	
	/**
	 * Recupera o próximo Id de erro disponivel. Este método deve ser chamado antes da 
	 * inserção de um novo Erro.
	 *
	 * @return
	 * @throws Exception 
	 */
	@TransactionAttribute(TransactionAttributeType.NEVER)
	private long getNextIdErroOperacao() throws Exception  {
		
		try {
			
			Query q = getEntityManager().createNativeQuery(querySequenceErro);
			
			Long id =  ((BigDecimal) q.getSingleResult()).longValue();
			
			return id;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 0;
	}
	
}
