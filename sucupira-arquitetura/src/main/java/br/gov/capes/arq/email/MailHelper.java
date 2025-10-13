/*
 * Universidade Federal do Rio Grande do Norte
 * Superintendência de Informática 
 * Diretoria de Sistemas
 * 
 * Criado em: 05/07/2006
 */
package br.gov.capes.arq.email;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.gov.capes.arq.exceptions.DAOException;

/**
 * Classe que contém os métodos estáticos utilitários para envio de e-mail
 * 
 * @author Mário Melo
 */
public class MailHelper {

	/**
	 * Nome do destinatário da mensagem
	 * 
	 * @param nome
	 * @param email
	 * @param assunto
	 * @param mensagem
	 * @return
	 */
	public static MailBody sendMessage(String nome, String email, String assunto, String mensagem) {
		return enfileira(nome, email, assunto, mensagem, MailBody.HTML, null, null);
	}

	public static MailBody sendMessage(String nome, String email, String assunto, String mensagem, String tipo) {
		return enfileira(nome, email, assunto, mensagem, tipo, null, null);
	}

	public static MailBody sendMessage(String nome, String email, String assunto, String mensagem, String tipo, String replyTo, String confirmacaoLeitura) {
		return enfileira(nome, email, assunto, mensagem, tipo, replyTo, confirmacaoLeitura);
	}
	
	private static MailBody enfileira(String nome, String email, String assunto, String mensagem, String tipo, String replyTo, String confirmacaoLeitura) {
		return enfileira(nome, email, assunto, mensagem, tipo, replyTo, confirmacaoLeitura, null);
	}
	
	/**
	 * Método responsável por enfileirar emails no sistema para o envio
	 * 
	 * @param nome
	 * @param email
	 * @param assunto
	 * @param mensagem
	 * @param tipo
	 * @param replyTo
	 * @param confirmacaoLeitura
	 * @param anexos
	 * @return
	 */
	private static MailBody enfileira(String nome, String email, String assunto, String mensagem, String tipo, String replyTo, String confirmacaoLeitura, List<MailBody.Anexo> anexos) {
		MailBody mail = new MailBody();

		if (!isEmpty(nome != null)) {
			try {
				mail.setNome(URLEncoder.encode(nome, "US-ASCII"));
			} catch (Exception e) { }
		}
		
		mail.setEmail(email);
		mail.setAssunto(assunto);
		mail.setMensagem(mensagem);
		if (!isEmpty(tipo))
			mail.setContentType(tipo);
		mail.setReplyTo(replyTo);
		mail.setConfirmacaoLeitura(confirmacaoLeitura);

		if(anexos != null)
			mail.setAttachments(anexos);
		
		
		return mail;

	}

	/**
	 * Responsável pelo envio de resposta de email
	 * 
	 * @param nome
	 * @param email
	 * @param assunto
	 * @param mensagem
	 * @param reply
	 * @return
	 */
	public static MailBody sendMessageWithReply(String nome, String email, String assunto, String mensagem, String reply) {
		return enfileira(nome, email, assunto, mensagem, null, reply, null);
	}


	/**
	 * Verifica se o e-mail informado é válido
	 * 
	 * @param eMail
	 * @return
	 */
	public static boolean emailValido(String eMail){
		boolean emailValido = false;
		
		if(eMail != null && eMail.length() > 0){
			String exp = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$";
			Pattern pattern = Pattern.compile(exp, Pattern.CASE_INSENSITIVE);
			Matcher mat = pattern.matcher(eMail);
			if(mat.matches()){
				emailValido= true;
			}
		}
		
		return emailValido;
		
	}
	
    public static MailBody criarEmail(String assunto, String conteudo, String para) throws DAOException{
    	return criarEmail(assunto, conteudo, Arrays.asList(para), null, null);
    }
	
    public static MailBody criarEmail(String assunto, String conteudo, List<String> para) throws DAOException{
    	return criarEmail(assunto, conteudo, para, null, null);
    }
    
    public static MailBody criarEmail(String assunto, String conteudo, List<String> para, List<String> cc, List<String> cco) throws DAOException{
        MailBody mailBody = new MailBody();
        mailBody.setAssunto(assunto);
        mailBody.setDestinatarios(para);
        mailBody.setDestinatariosCc(cc);
        mailBody.setDestinatariosCco(cco);
        mailBody.setMensagem(conteudo);
        mailBody.setAdicionaCabecalhoERodape(true);
        return mailBody;
    }

}