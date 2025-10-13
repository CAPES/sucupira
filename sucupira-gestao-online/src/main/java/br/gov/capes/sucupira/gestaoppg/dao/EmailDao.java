package br.gov.capes.sucupira.gestaoppg.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Email;

/**
 * Dao responsável por realizar consultas referentes aos emails enviados pelo sistema
 *  
 * @author Alysson Lima
 *
 */

public class EmailDao extends GenericDao {
	
	/**
	 * Responsável por realizar uma consulta geral dos {@link Email}
	 * 
	 * @param email
	 * @param assunto
	 * @param inicio
	 * @param fim
	 * @return
	 */
	public List<Email> findGeral(String email, String assunto, Date inicio, Date fim, PaginacaoListagem paginacao){		
		boolean whereEmail = email != null && email != "";
		boolean whereAssunto = assunto != null && assunto != "";
		boolean wherePeriodo = (inicio != null && fim != null);
				
		StringBuilder hql1 = new StringBuilder(	" SELECT email ");
		
		StringBuilder hql2 = new StringBuilder(	" FROM Email email " +
												" WHERE 1=1 ");
		
		if(whereEmail)
			hql2.append(" AND UPPER(email.emailDestinatario) LIKE :email ");
		if(whereAssunto)
			hql2.append(" AND UPPER(email.assunto) LIKE :assunto");
		
		if(wherePeriodo)
			hql2.append(" AND (email.dhEnvio BETWEEN :inicio AND :fim) ");
		 else if(!ValidatorUtil.isEmpty(inicio))
			hql2.append(" AND email.dhEnvio >= :inicio ");
		 else if(!ValidatorUtil.isEmpty(fim))
			hql2.append(" AND email.dhEnvio <= :fim ");
							
		hql2.append(" ORDER BY email.dhEnvio DESC ");
		
		Query q = getEntityManager().createQuery(hql1.toString() + hql2.toString());	
		
		if(whereEmail)
			q.setParameter("email", "%"+email.toUpperCase()+"%");
		
		if(whereAssunto)
			q.setParameter("assunto", "%"+assunto.toUpperCase()+"%");
		
		if(wherePeriodo){
			q.setParameter("inicio", inicio);
			q.setParameter("fim", fim);
		} else if(!ValidatorUtil.isEmpty(inicio)){
			q.setParameter("inicio", inicio);
		} else if(!ValidatorUtil.isEmpty(fim)){
			q.setParameter("fim", fim);
		}
				
		if(paginacao != null){
			
			Query count = getEntityManager().createQuery(" SELECT Count( distinct email)  " + hql2.toString());
			
			if(whereEmail)
				count.setParameter("email", "%"+email.toUpperCase()+"%");
			
			if(whereAssunto)
				count.setParameter("assunto", "%"+assunto.toUpperCase()+"%");
			
			if(wherePeriodo){
				count.setParameter("inicio", inicio);
				count.setParameter("fim", fim);
			} else if(!ValidatorUtil.isEmpty(inicio)){
				count.setParameter("inicio", inicio);
			} else if(!ValidatorUtil.isEmpty(fim)){
				count.setParameter("fim", fim);
			}			
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Email> emails = q.getResultList();	
		
		return emails;
	}
	
	/**
	 * Responsável por recuperar as informações necessárias para a visualização do email.
	 * 
	 * @param idEmail
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public Email findEmailView(long idEmail) throws IOException, SQLException{
		
		StringBuilder sql = new StringBuilder(" SELECT email.DS_EMAIL_DESTINATARIO, email.DS_COPIA, email.DS_COPIA_OCULTA, email.DS_ASSUNTO_EMAIL, " +
				" email.TX_MENSAGEM_EMAIL, email.DH_ENVIO_EMAIL,  pessoa.NM_PESSOA " +
				" FROM PPG_GESTAO.EMAIL_ENVIADO email " +
				" INNER JOIN CORPORATIVO.CORREIO_ELETRONICO correio ON email.DS_EMAIL_DESTINATARIO = correio.DS_CORREIO_ELETRONICO " +
				" INNER JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = correio.ID_PESSOA " +
				" WHERE email.ID_EMAIL_ENVIADO = :idEmail ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());		
		q.setParameter("idEmail", idEmail);
				
		List<Object[]> lista = q.getResultList();				
		Object[] obj = lista.get(0);
		int i=0;
		Email email = new Email();
		email.inicializaDados();
		email.setEmailDestinatario((String)obj[i++]);
		email.setCc((String)obj[i++]);
		email.setCco((String)obj[i++]);
		email.setAssunto((String)obj[i++]);
		email.setMensagem(parseString(obj[i++]));
		email.setDhEnvio((Date)obj[i++]);
		email.setNomeDestinatario((String)obj[i++]);
		
		return email;
	}
	
}
