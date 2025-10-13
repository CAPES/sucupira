package br.gov.capes.sucupira.ppgcoleta.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.BaseException;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraCalendario;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;

/**
 * Dao responsável pelas consultas referentes a regra do Calendário
 * 
 * @author Jusabe Samuel
 *
 */
public class RegraCalendarioDao extends GenericDao{

	/**
	 * Verifica todas as {@link RegraCalendario} baseado na ativação
	 * 
	 * @param ativo
	 * @return
	 */
	public List<RegraCalendario> findBySituacao(Boolean inAtivo) {
		String hql = " SELECT regra " +
					 " FROM RegraCalendario regra ";
		
		if(inAtivo != null)
			 hql += " WHERE regra.inAtivo = :inAtivo ";
		
		Query q = getEntityManager().createQuery(hql);
		if(inAtivo != null)
			q.setParameter("inAtivo", inAtivo);
		
		@SuppressWarnings("unchecked")
		List<RegraCalendario> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Retorna todas as regras baseado na ativação e no calendário passado
	 * 
	 * USADO NA VERIFICAÇÃO DE PENDÊNCIAS DO ENVIO DO COLETA.
	 * 
	 * @param ativo
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<RegraCalendario> findProjetadoBySituacaoCalendario(Boolean inAtivo, long idCalendario) throws IOException, SQLException {
		String sql = " SELECT regra.id_regra_calendario, regra.IN_ATIVO, " +
					 " regra_verificacao.id_regra_verificacao, regra_verificacao.NM_REGRA_VERIFICACAO, " +
					 " regra_verificacao.DS_REGRA_VERIFICACAO, " +
					 " regra_verificacao.TP_REGRA_VERIFICACAO, regra_verificacao.TX_OPERACAO " +
					 " FROM ppg_coleta.regra_calendario regra " +
					 " JOIN ppg_coleta.regra_verificacao regra_verificacao " +
					 "	ON regra_verificacao.id_regra_verificacao = regra.id_regra_verificacao " +
					 " WHERE regra.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		if(inAtivo != null){
			 sql += " AND regra.IN_ATIVO = :inAtivo " +
			 		" AND regra_verificacao.IN_ATIVO = :inAtivo ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		
		if(inAtivo != null)
			q.setParameter("inAtivo", inAtivo);
		
		List<RegraCalendario> regras = new ArrayList<RegraCalendario>();
	
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			RegraCalendario rc = new RegraCalendario();
			rc.setId(((BigDecimal)obj[i++]).longValue());
			rc.setInAtivo(((BigDecimal)obj[i++]).intValue() == 1);
			
			RegraVerificacao rv = new RegraVerificacao();
			rv.setId(((BigDecimal)obj[i++]).longValue());
			rv.setNome((String)obj[i++]);
			rv.setDescricao((String)obj[i++]);
			rv.setTipoRegra((Character)obj[i++]);
			rv.setTxOperacao(parseString(obj[i++]));
			
			rc.setRegraVerificacao(rv);
			
			regras.add(rc);
		}
		
		return regras;
	}
	
	/**
	 * Retorna todas as {@link RegraCalendario} que possuem tal regra de verificação
	 * 
	 * @param idRegraVerificacao
	 * @return
	 */
	public List<RegraCalendario> findByRegraVerificacao(long idRegraVerificacao){
		String hql = " SELECT regraC " +
					 " FROM RegraCalendario regraC " +
					 " JOIN regraC.regraVerificacao regraVerificacao " +
					 " WHERE regraVerificacao.id = :idRegraVerificacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRegraVerificacao", idRegraVerificacao);
		
		@SuppressWarnings("unchecked")
		List<RegraCalendario> regras = q.getResultList();
		
		return regras;
	}
	
	/**
	 * Verifica se a regra de verificação é associada a algum calendario
	 * 
	 * @param idRegraVerificacao
	 * @return
	 */
	public boolean isAssociadaCalendario(long idRegraVerificacao){
		try{
			String hql = " SELECT COUNT(regraC.id) " +
						 " FROM RegraCalendario regraC " +
						 " JOIN regraC.regraVerificacao regraVerificacao " +
						 " WHERE regraVerificacao.id = :idRegraVerificacao";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRegraVerificacao", idRegraVerificacao);
			
			Long count  = (Long) q.getSingleResult();
			
			return count>0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se o caso da regra é válida
	 * 
	 * @param regraCalendario
	 * @return
	 */
	public Boolean executeRegra(RegraCalendario regraCalendario, long idPrograma, long idCalendario) throws BaseException{
		
		String operacao = regraCalendario.getRegraVerificacao().getTxOperacao();
		
		String[] splitUp = operacao.split("@");
		if(splitUp.length > 1){
			for(int i = 1; i<splitUp.length; i++){
				int idxLastAspa = splitUp[i].indexOf("'");
				if(!("@"+splitUp[i].substring(0, idxLastAspa).toLowerCase()).equals(RegraCalendario.PARAMETRO_PROGRAMA.toLowerCase()) && 
						!("@"+splitUp[i].substring(0, idxLastAspa).toLowerCase()).equals(RegraCalendario.PARAMETRO_CALENDARIO.toLowerCase())) {
					
					throw new BaseException();
				}
			}
		}else
			throw new BaseException();
		
		
		operacao = operacao.replace(RegraCalendario.PARAMETRO_PROGRAMA, idPrograma+"");
		operacao = operacao.replace(RegraCalendario.PARAMETRO_CALENDARIO, idCalendario+"");
		
		try {
			Query q = getEntityManager().createNativeQuery(operacao);
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			return lista.isEmpty();

		} catch (Exception e) {
			throw new BaseException(e);
		}
	}
}
