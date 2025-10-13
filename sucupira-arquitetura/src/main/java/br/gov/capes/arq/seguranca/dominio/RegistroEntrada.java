package br.gov.capes.arq.seguranca.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o registro de entrada
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(schema="ppg_auditoria",name="registro_entrada")
public class RegistroEntrada implements PersistDB{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_auditoria.sq_registro_entrada", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_registro_entrada")
	private long id;
	
	/** Data de entrada de registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ENTRADA")
	private Date dataEntrada;
	
	/** Data de saída de registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_SAIDA")
	private Date dataSaida;
	
	/** Representa o ip */
	@Column(name="NR_IP")
	private String ip;
	
	/** Representa o servidor */
	@Column(name="DS_SERVIDOR")
	private String servidor;
	
	/** Representa o navegador */
	@Column(name="DS_NAVEGADOR")
	private String navegador;
	
	/** Associa a pessoa física ao registro de entrada */
	@Column(name="id_pessoa")
	private long idPessoa;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que verifica se existe erro */
	@Transient
	private boolean existeErro;
	
	@Transient
	private String nomePessoa;
	
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getDataEntrada() {
		return dataEntrada;
	}

	public void setDataEntrada(Date dataEntrada) {
		this.dataEntrada = dataEntrada;
	}

	public Date getDataSaida() {
		return dataSaida;
	}

	public void setDataSaida(Date dataSaida) {
		this.dataSaida = dataSaida;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getServidor() {
		return servidor;
	}

	public void setServidor(String servidor) {
		this.servidor = servidor;
	}

	public String getNavegador() {
		return navegador;
	}

	public void setNavegador(String navegador) {
		this.navegador = navegador;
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
	
	public boolean isExisteErro() {
		return existeErro;
	}

	public void setExisteErro(boolean existeErro) {
		this.existeErro = existeErro;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public String getNomePessoa() {
		return nomePessoa;
	}

	public void setNomePessoa(String nomePessoa) {
		this.nomePessoa = nomePessoa;
	}
	
}
