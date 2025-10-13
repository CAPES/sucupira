package br.gov.capes.arq.seguranca.log;

import javax.ejb.Asynchronous;
import javax.ejb.ConcurrencyManagement;
import javax.ejb.ConcurrencyManagementType;
import javax.ejb.Singleton;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import br.gov.capes.arq.dao.RegistroLogDao;
import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;
import br.gov.capes.arq.util.ValidatorUtil;


/**
 * Processador que realiza as operações de persistência relativas aos logs
 * 
 * @author Mário Melo
 *
 */
@Singleton
@ConcurrencyManagement(ConcurrencyManagementType.BEAN)
public class ProcessadorLog {

	/** Responsável pelas consultas de registro de log */
	@Inject
	private RegistroLogDao registroLogDao;
	
	/** Responsável pelo envio de emails */
	@Inject
	protected ServiceEmail serviceEmail;
	
	
	/**
	 * Grava o log das operações realizadas pelos usuários no banco de dados
	 * 
	 * @param logOperacao
	 * @param con
	 * @throws Exception 
	 * @throws SecurityException 
	 * @throws  
	 */
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)  
	public void gravaLogOperacao(RastreioOperacao logOperacao){
		
		try{
			registroLogDao.registrarLogOperacao(logOperacao);
			
			if(logOperacao.getErroOperacao() != null){
				enviarEmailErro(logOperacao.getUrl(), logOperacao.getDsUsuarioUltimaAlteracao(), logOperacao.getErroOperacao().getStackTrace());
			}
		}catch(Exception e){
			e.printStackTrace();
			
			System.out.println("Erro no registro do LOG");
		}
		
	}
	
	/**
	 * Método usado para envio de email contendo o erro de uma operação mal sucedida
	 * 
	 * @param urlErro
	 * @param stackTrace
	 * @throws DAOException
	 */
	public void enviarEmailErro(String urlErro, String usuario, String stackTrace) throws DAOException{
		String email = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO);
		if(ValidatorUtil.isEmpty(email) || ValidatorUtil.isEmpty(urlErro) || ValidatorUtil.isEmpty(stackTrace)) 
			return;
		
		MailBody mailBody = new MailBody();
		
		mailBody.setEmail(email);
		mailBody.setAssunto("[ERRO-SUCUPIRA] - ("+usuario+") "+urlErro);
		mailBody.setMensagem(stackTrace);
		
		serviceEmail.send(mailBody);
	}
	
	
}
