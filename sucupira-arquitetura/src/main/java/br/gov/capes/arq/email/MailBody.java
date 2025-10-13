/*
 * Universidade Federal do Rio Grande do Norte
 * Superintendência de Informática 
 * Diretoria de Sistemas
 * 
 * Criado em: 05/07/2006
 */
package br.gov.capes.arq.email;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa um e-mail no sistema para enfileirar na fila de e-mails
 * a enviar
 *
 * @author Mário Melo
 *
 */
public class MailBody {

	/** Indica o nome do usuário */
	private String nome;

	/** Indica o email */
	private String email;

	/** Indica o campo de assunto no envio de email */
	private String assunto;

	/** Indica a mensagem de email */
	private String mensagem;

	/** Indica redirecionamento de resposta do email */
	private String replyTo;
	
	/** Indica confirmação de leitura do usuário */
	private String confirmacaoLeitura;
	
	/** Indica cópia de email ao destinatário */
	private String cc;
	
	/** Indica a cópia de email para diversos destinatários */
	private String bcc;

	/** Indica o nome dos destinatárioss no email */
	private String fromName;
	
	private String contentType = HTML;

	/** Representa o anexo no email */
	private List<Anexo> attachments;
	
	/** Verifica o registro de envio de email */
	private boolean registrarEnvio = true;
	
	public static final String HTML = "text/html";

	public static final String TEXT_PLAN = "text/plain";
	
	/** Mapa de destinatários com o nome como chave e o e-mail como valor */
	private List<String> destinatarios;
	
	/** Mapa de destinatários como cópia com o nome como chave e o e-mail como valor */
	private List<String> destinatariosCc;
	
	/** Mapa de destinatários como cópia oculta com o nome como chave e o e-mail como valor */
	private List<String> destinatariosCco;
	
	private boolean adicionaCabecalhoERodape;
	
	public boolean erro;
	
	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getReplyTo() {
		return replyTo;
	}

	public void setReplyTo(String replyTo) {
		this.replyTo = replyTo;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getFromName() {
		return this.fromName;
	}

	public void setFromName(String fromName) {
		this.fromName = fromName;
	}

	public List<Anexo> getAttachments() {
		return attachments;
	}

	public void setAttachments(List<Anexo> attachments) {
		this.attachments = attachments;
	}

	public void addAttachment(byte[] arquivo,String nome) {
		if (attachments == null) 
			attachments = new ArrayList<Anexo>();
		
		attachments.add(new Anexo(arquivo,nome));
	}

	public String getCc() {
		return cc;
	}

	public void setCc(String cc) {
		this.cc = cc;
	}

	public String getBcc() {
		return bcc;
	}

	public void setBcc(String bcc) {
		this.bcc = bcc;
	}

	public String getConfirmacaoLeitura() {
		return confirmacaoLeitura;
	}

	public void setConfirmacaoLeitura(String confirmacaoLeitura) {
		this.confirmacaoLeitura = confirmacaoLeitura;
	}

	public boolean isRegistrarEnvio() {
		return registrarEnvio;
	}
	
	public void setRegistrarEnvio(boolean registrarEnvio) {
		this.registrarEnvio = registrarEnvio;
	}
	
	class Anexo{
		private byte[] arquivo;
		
		private String nome;
		
		public Anexo(){
			
		}
		
		public Anexo(byte[] arquivo,String nome){
			this.arquivo = arquivo;
			this.nome = nome;
		}

		public byte[] getArquivo() {
			return arquivo;
		}

		public void setArquivo(byte[] arquivo) {
			this.arquivo = arquivo;
		}

		public String getNome() {
			return nome;
		}

		public void setNome(String nome) {
			this.nome = nome;
		}
		
		
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public List<String> getDestinatarios() {
		if (destinatarios == null) {
			destinatarios = new ArrayList<String>();
		}
		return destinatarios;
	}

	public void setDestinatarios(List<String> para) {
		this.destinatarios = para;
	}

	public List<String> getDestinatariosCc() {
		if (destinatariosCc == null) {
			destinatariosCc = new ArrayList<String>();
		}
		return destinatariosCc;
	}

	public void setDestinatariosCc(List<String> cc2) {
		this.destinatariosCc = cc2;
	}

	public List<String> getDestinatariosCco() {
		if (destinatariosCco == null) {
			destinatariosCco = new ArrayList<String>();
		}
		return destinatariosCco;
	}

	public void setDestinatariosCco(List<String> cco) {
		this.destinatariosCco = cco;
	}

	public boolean isAdicionaCabecalhoERodape() {
		return adicionaCabecalhoERodape;
	}

	public void setAdicionaCabecalhoERodape(boolean adicionaCabecalhoERodape) {
		this.adicionaCabecalhoERodape = adicionaCabecalhoERodape;
	}
}

