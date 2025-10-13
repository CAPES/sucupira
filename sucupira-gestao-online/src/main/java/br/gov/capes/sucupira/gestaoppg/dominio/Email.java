package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Representa os e-mails enviados pelo sistema.
 * 
 * @author Alysson Lima
 *
 */
@Entity
@Table(name="EMAIL_ENVIADO" , schema="ppg_gestao")
public class Email implements PersistDBLog{
	
	/** Identificados da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_email_enviado", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_EMAIL_ENVIADO")
	private long id;
	
	/** Indica o remetente caso ele seja uma pessoa. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PESSOA_FISICA")
	private PessoaFisica remetente;
	
	/** Armazena o email do destinatario */
	@Column(name="DS_EMAIL_DESTINATARIO")
	private String emailDestinatario;
	
	/** Armazena os emails das cópias do email enviadas */
	@Column(name="DS_COPIA")
	private String cc;
	
	/** Armazena os emails das cópias ocultas */
	@Column(name="DS_COPIA_OCULTA")
	private String cco;
	
	/** Armazena o assunto do e-mail. */
	@Column(name="DS_ASSUNTO_EMAIL")
	private String assunto;
	
	/** Armazena a mensagem do e-mail. */
	@Column(name="TX_MENSAGEM_EMAIL")
	@Lob
	private String mensagem;
		
	/** Armazena a data e hora do envio do e-mail. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ENVIO_EMAIL")
	private Date dhEnvio;
	
	/** Armazena a descrição de remetente caso o e-mail seja enviado pelo sistema. */
	@Column(name="DS_USUARIO_ENVIO")
	private String dsUsuarioEnvio;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Armazena o nome do destinatário para exibição. */
	@Transient
	private String nomeDestinatario;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){	
		remetente = new PessoaFisica();		
		assunto = "";
		mensagem = "";
		emailDestinatario = "";
		cc = "";
		cco = "";
		nomeDestinatario="";
	}

	public String getNomeDestinatario() {
		return nomeDestinatario;
	}

	public void setNomeDestinatario(String nomeDestinatario) {
		this.nomeDestinatario = nomeDestinatario;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public PessoaFisica getRemetente() {
		return remetente;
	}

	public void setRemetente(PessoaFisica remetente) {
		this.remetente = remetente;
	}	
	
	public String getEmailDestinatario() {
		return emailDestinatario;
	}

	public void setEmailDestinatario(String emailDestinatario) {
		this.emailDestinatario = emailDestinatario;
	}

	public String getCc() {
		return cc;
	}

	public void setCc(String cc) {
		this.cc = cc;
	}

	public String getCco() {
		return cco;
	}

	public void setCco(String cco) {
		this.cco = cco;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public Date getDhEnvio() {
		return dhEnvio;
	}

	public void setDhEnvio(Date dhEnvio) {
		this.dhEnvio = dhEnvio;
	}

	public String getDsUsuarioEnvio() {
		return dsUsuarioEnvio;
	}

	public void setDsUsuarioEnvio(String dsUsuarioEnvio) {
		this.dsUsuarioEnvio = dsUsuarioEnvio;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Email){
			if(this.getId() != 0)
				return ((Email)obj).getId() == this.getId();
		}
		return false;
	}
	
}
