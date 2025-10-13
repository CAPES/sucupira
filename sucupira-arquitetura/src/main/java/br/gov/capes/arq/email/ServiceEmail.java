package br.gov.capes.arq.email;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.NoSuchProviderException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.apache.commons.io.FileUtils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.StringUtil;

/**
 * Serviço responsável pelo envio assíncrono de e-mail.
 * 
 * @author Luiz Augusto Garcia da Silva
 */
@Singleton
@Startup
public class ServiceEmail {
	private static final int WORKERS_COUNT = 10;

	@Resource(mappedName = "java:jboss/mail/email")
	private Session session;

	private ExecutorService workersPool;

	@PostConstruct
	public void startup() {
		ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("servico-email-%d").build();
		workersPool = Executors.newFixedThreadPool(WORKERS_COUNT, namedThreadFactory);
	}

	/**
	 * @param mail
	 */
	public void send(final MailBody mail) {
		if (mail != null) {
			final String ccPara = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_COM_COPIA);
			final String emailErro = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO);

			workersPool.submit(new Runnable() {

				@Override
				public void run() {
					deliver(session, mail, ccPara, emailErro);
				}
			});
		}
	}

	private void deliver(Session session, MailBody mail, String ccPara, String emailErro) {

		List<SucupiraTempFile> arquivosAnexos = null;

		try {
			// Mensagem
			MimeMessage message = new MimeMessage(session);

			String fromName = "PLATAFORMA SUCUPIRA";
			if (mail.getFromName() != null) {
				fromName = mail.getFromName();
			}
			message.setFrom(new InternetAddress(session.getProperty("mail.from"), fromName));

			// Definir email para respostas
			String replyTo = session.getProperty("mail.from");
			if (mail.getReplyTo() != null && !mail.getReplyTo().trim().equals("")) {
				replyTo = mail.getReplyTo();
			}
			message.setReplyTo(new InternetAddress[] { new InternetAddress(replyTo) });

			if (!isEmpty(mail.getConfirmacaoLeitura()))
				message.setHeader("Return-Receipt-To", mail.getConfirmacaoLeitura());

			MimeMultipart content = new MimeMultipart();
			MimeBodyPart text = new MimeBodyPart();
			MimeBodyPart html = new MimeBodyPart();

			text.setText(StringUtil.stripHtmlTags(mail.getMensagem()));
			text.setHeader("MIME-Version", "1.0");
			text.setHeader("Content-Type", text.getContentType());

			
			adicionarCabecalhoERodapeAoEmail(mail, content);
			
			html.setContent(mail.getMensagem(), mail.getContentType());
			html.setHeader("MIME-Version", "1.0");
			html.setHeader("Content-Type", mail.getContentType());

			if (mail.getMensagem().indexOf("<") != -1 && mail.getMensagem().indexOf(">") != -1) {
				content.addBodyPart(html);
			} else {
				content.addBodyPart(text);
			}
			
			if (!isEmpty(mail.getAttachments())) {
				arquivosAnexos = new ArrayList<SucupiraTempFile>(mail.getAttachments().size());

				for (MailBody.Anexo f : mail.getAttachments()) {
					MimeBodyPart anexo = new MimeBodyPart();

					SucupiraTempFile tmp = new SucupiraTempFile();
					FileUtils.writeByteArrayToFile(tmp, f.getArquivo());

					anexo.setDataHandler(new DataHandler(new FileDataSource(tmp)));
					anexo.setFileName(f.getNome());
					content.addBodyPart(anexo);

					arquivosAnexos.add(tmp);
				}
			}

			message.setContent(content);
			message.setHeader("MIME-Version", "1.0");
			message.setHeader("X-Mailer", "Recommend-It Mailer V2.03c02");
			message.setSentDate(new Date());

			adicionarDestinatariosAMensagem(mail, message);
			adicionarDestinatariosEmCopiaAMensagem(mail, message);
			adicionarDestinatariosEmCopiaOcultaAMensagem(mail, message);

			if (ccPara != null && mail.getEmail() != emailErro)
				message.addRecipient(Message.RecipientType.BCC, new InternetAddress(ccPara));

			message.setSubject(mail.getAssunto(), "UTF-8");

			// Envia
			try {
				enviar(session, message);
			} catch (Exception e) {
				System.err.println("Erro ao enviar email.");
				e.printStackTrace();
			}

		} catch (Exception e) {
			System.err.println("Erro ao enviar email");
			e.printStackTrace();
		} finally {
			if (!isEmpty(arquivosAnexos)) {
				for (SucupiraTempFile arquivo : arquivosAnexos) {
					if (arquivo.exists()) {
						arquivo.delete();
					}
				}
			}
		}
	}

	private void adicionarCabecalhoERodapeAoEmail(MailBody mail, MimeMultipart content) throws IOException, MessagingException {
		if (mail.isAdicionaCabecalhoERodape()) {
			mail.setMensagem(montarCabecalhoDeEmail()
					.append(mail.getMensagem())
					.append(montarRodapeDeEmail())
					.toString());
			
			
			MimeBodyPart imagePart = new MimeBodyPart();
			imagePart.setHeader("Content-Type", "image/png");
			imagePart.setHeader("Content-ID", "<logoSucupira>");
			imagePart.setDisposition(MimeBodyPart.INLINE);
			File tmp = File.createTempFile("scpra_", "_tmp.png");
			tmp.deleteOnExit();
			FileUtils.copyInputStreamToFile(getClass().getClassLoader().getResourceAsStream("/images/logo-sucupira.png"), tmp);
			imagePart.attachFile(tmp);
			content.addBodyPart(imagePart);			
		}
		
	}
	
	private StringBuilder montarRodapeDeEmail() {
		StringBuilder s = new StringBuilder();
		s.append("				</td>");
		s.append("			</tr>");
		s.append("		</tbody>");
		s.append("	</table>");
		s.append("</div>");
		return s;
	}

	private StringBuilder montarCabecalhoDeEmail() {
		StringBuilder s = new StringBuilder();
		s.append("<div style='background-color: rgba(220,220,220,0.48); margin:0; padding:0; padding:15px'>");
		s.append("	<table style='width: 100%; border:1px solid #ccc;background-color:white'>");
		s.append("		<tbody>");
		s.append("			<tr>");
		s.append("				<td style='height:60px;border-bottom:30px solid #171717;padding:15px'>");
		s.append("					<img src='cid:logoSucupira' height='50'>");
		s.append("				</td>");
		s.append("			</tr>");
		s.append("			<tr>");
		s.append("				<td style='padding: 15px; border-bottom:30px solid #171717;'>");
		return s;
	}


	private void adicionarDestinatariosEmCopiaOcultaAMensagem(MailBody mail, MimeMessage message) throws MessagingException, UnsupportedEncodingException {
		
		//Adição via string única 
		if (mail.getBcc() != null && mail.getBcc().indexOf(";") != -1) {
			StringTokenizer st = new StringTokenizer(mail.getBcc(), ";");

			while (st.hasMoreTokens()) {
				try {
					message.addRecipient(Message.RecipientType.BCC,
							new InternetAddress(st.nextToken(), mail.getNome()));
				} catch (Exception e) {
					// No caso de um dos destinos ser inválido 
					System.err.println("Erro ao enviar email.");
					e.printStackTrace();
				}
			}
		} else if (mail.getBcc() != null) {
			message.addRecipient(Message.RecipientType.BCC, new InternetAddress(mail.getBcc(), mail.getNome()));
		}
		
		//Adição via mapa de destinatários
		for (String destinatario : mail.getDestinatariosCco()) {
			try {
				message.addRecipient(Message.RecipientType.BCC, new InternetAddress(destinatario, ""));
			} catch (Exception e) {
				// No caso de um dos destinos ser inválido 
				System.err.println("Erro ao enviar email.");
				e.printStackTrace();
			}
		}
	}

	private void adicionarDestinatariosEmCopiaAMensagem(MailBody mail, MimeMessage message) throws MessagingException, UnsupportedEncodingException {
		
		//Adição via string única 
		if (mail.getCc() != null && mail.getCc().indexOf(";") != -1) {
			StringTokenizer st = new StringTokenizer(mail.getCc(), ";");

			while (st.hasMoreTokens()) {
				try {
					message.addRecipient(Message.RecipientType.CC,
							new InternetAddress(st.nextToken(), mail.getNome()));
				} catch (Exception e) {
					// No caso de um dos destinos ser inválido 
					System.err.println("Erro ao enviar email.");
					e.printStackTrace();
				}
			}
		} else if (mail.getCc() != null) {
			message.addRecipient(Message.RecipientType.CC, new InternetAddress(mail.getEmail(), mail.getNome()));
		}
		
		//Adição via mapa de destinatários
		for (String destinatario : mail.getDestinatariosCc()) {
			try {
				message.addRecipient(Message.RecipientType.CC, new InternetAddress(destinatario, ""));
			} catch (Exception e) {
				// No caso de um dos destinos ser inválido 
				System.err.println("Erro ao enviar email.");
				e.printStackTrace();
			}
		}
	}

	private void adicionarDestinatariosAMensagem(MailBody mail, MimeMessage message) throws MessagingException, UnsupportedEncodingException {
		
		//Adição via string única 
		if (mail.getEmail() != null && mail.getEmail().indexOf(";") != -1) {
			StringTokenizer st = new StringTokenizer(mail.getEmail(), ";");

			while (st.hasMoreTokens()) {
				try {
					message.addRecipient(Message.RecipientType.TO,
							new InternetAddress(st.nextToken(), mail.getNome()));
				} catch (Exception e) {
					// No caso de um dos destinos ser inválido 
					System.err.println("Erro ao enviar email.");
					e.printStackTrace();
				}
			}
		} else if (mail.getEmail() != null) {
			message.addRecipient(Message.RecipientType.TO, new InternetAddress(mail.getEmail(), mail.getNome()));
		}
		
		//Adição via mapa de destinatários
		for (String destinatario : mail.getDestinatarios()) {
			try {
				message.addRecipient(Message.RecipientType.TO, new InternetAddress(destinatario, ""));
			} catch (Exception e) {
				// No caso de um dos destinos ser inválido 
				System.err.println("Erro ao enviar email.");
				e.printStackTrace();
			}
		}
	}

	/**
	 * Método responsável em enviar emails
	 * 
	 * @param session
	 * @param message
	 * @throws NoSuchProviderException
	 * @throws MessagingException
	 */
	private void enviar(Session session, MimeMessage message) throws NoSuchProviderException, MessagingException {
		Transport transport = session.getTransport("smtp");
		transport.connect();
		transport.sendMessage(message, message.getAllRecipients());
		transport.close();
	}
}
