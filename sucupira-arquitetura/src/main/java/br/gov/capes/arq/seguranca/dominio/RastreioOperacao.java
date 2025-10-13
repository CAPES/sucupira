package br.gov.capes.arq.seguranca.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.StringUtil;

/**
 * Entidade que representa o rastreiamento da operação
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(schema="ppg_auditoria",name="RASTREIO_OPERACAO")
public class RastreioOperacao implements PersistDB{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_auditoria.sq_RASTREIO_OPERACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RASTREIO_OPERACAO")
	private long id;
	
	/** Representa a data da operação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_OPERACAO")
	private Date dataOperacao;
	
	/** Endereço eletrônico */
	@Column(name="DS_URL")
	private String url;
	
	/** Parâmetro */
	@Column(name="DS_PARAMETRO",columnDefinition="CLOB")
	private String parametro;
	
	/** Tempo de Operação */
	@Column(name="NR_TEMPO")
	private long tempoOperacao;
	
	/** Registro de entrada */
	@ManyToOne
	@JoinColumn(name="ID_REGISTRO_ENTRADA")
	private RegistroEntrada registroEntrada;
	
	/** Representa o erro de operação */
	@OneToOne
	@JoinColumn(name="ID_ERRO_OPERACAO")
	private ErroOperacao erroOperacao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getDataOperacao() {
		return dataOperacao;
	}

	public void setDataOperacao(Date dataOperacao) {
		this.dataOperacao = dataOperacao;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getParametro() {
		return parametro;
	}

	public void setParametro(String parametro) {
		this.parametro = parametro;
	}

	public long getTempoOperacao() {
		return tempoOperacao;
	}

	public void setTempoOperacao(long tempoOperacao) {
		this.tempoOperacao = tempoOperacao;
	}

	public RegistroEntrada getRegistroEntrada() {
		return registroEntrada;
	}

	public void setRegistroEntrada(RegistroEntrada registroEntrada) {
		this.registroEntrada = registroEntrada;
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

	public ErroOperacao getErroOperacao() {
		return erroOperacao;
	}

	public void setErroOperacao(ErroOperacao erroOperacao) {
		this.erroOperacao = erroOperacao;
	}
	public String getParametrosHtml(){
		String parametroHtml = StringUtil.toHtml(parametro);
		StringBuffer str = new StringBuffer(parametroHtml);
		int j = 0;
		int k = 0;
		for (int i = 0; i < parametroHtml.length(); i++){
			k++;
			if (k % 100 == 0 && k >= 100){
				str.insert(i + (j*5), "<br/>");
				j++;
			}
			if (str.charAt(i) == '<' && str.charAt(i+1) == 'b' && str.charAt(i+2) == 'r' && str.charAt(i+3) == '/' && str.charAt(i+4) == '>')
				k = 0;
		}
		return str.toString();
	}
	
	/**
	 * Retorna o endereço eletrônico de forma formatada
	 * 
	 * @return
	 */
	public String getUrlFormatada(){
		StringBuffer str = new StringBuffer(url);
		int j = 1;
		if (str.length() > 55){
			for(int i = 0; i < url.length(); i++){
				if(i % 50 == 0 && i >= 50){
					if( (i + (j * 5)) < str.length() ) {
						str.insert(i + (j * 5), "<br/>");
					}					
					j++;
				}	
			}
		}
		return str.toString();
			
	}
	
}
