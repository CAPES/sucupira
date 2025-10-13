package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Email;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


/**
 * Processador que realiza as operações de persistência relativas ao email
 * 
 * @author Alysson Lima
 *
 */
@Stateless
public class ProcessadorEmail extends ProcessadorSucupira {
	
	/** Responsável pelo envio de email */
	@EJB
	private ServiceEmail serviceEmail;

	/**
	 * Responsável por salvar um email.
	 * 
	 * @param mail
	 * @throws DAOException
	 */
	public void salvarEmail(MailBody mail) throws DAOException {		
				
		Email email = new Email();
		email.inicializaDados();
		email.setAssunto(mail.getAssunto());
		email.setMensagem(mail.getMensagem());
		if(!ValidatorUtil.isEmpty(getUsuarioLogado().getPessoaFisica()))
			email.setRemetente(getUsuarioLogado().getPessoaFisica());						
		
		email.setEmailDestinatario(mail.getEmail());
		email.setCc(mail.getCc());
		email.setCco(mail.getBcc());
		email.setDsUsuarioEnvio("PLATAFORMA SUCUPIRA");
		email.setDhEnvio(new Date());		
		save(email);		
	}	

	/**
	 * Responsável por reenviar um email.
	 * 
	 * @param email
	 * @throws DAOException
	 */
	public void reenviarEmail(Email email) throws DAOException{				
		MailBody mail = new MailBody();		
		mail.setEmail(email.getEmailDestinatario());
		mail.setAssunto(email.getAssunto());
		mail.setMensagem(email.getMensagem());
		mail.setBcc(email.getCco());
		mail.setCc(email.getCc());		
				
		serviceEmail.send(mail);		
	}
		
}
