package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa o Telefone de contato de uma editora.
 * 
 * @author thiagoadelino
 *
 */
@Entity
@Table(name="telefone_editora", schema="ppg_online")
public class TelefoneEditora implements PersistDBLog{
	
	/**
	 * Chave primária da tabela telefone_editora.
	 */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TELEFONE_EDITORA", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_telefone_editora")
	private long id;
	
	/**
	 * Representa o código do país do telefone.
	 */
	@Column(name="cd_pais")
	private String cdPais;
	
	/**
	 * Representa o código de área do telefone.
	 */
	@Column(name="cd_area")
	private String cdArea;
	
	/**
	 * Representa o número do telefone da editora.
	 */
	@Column(name="nr_telefone")
	private String nrTelefone;
	
	/**
	 * Representa o ramal do número do telefone da editora.
	 */
	@Column(name="ds_ramal")
	private String dsRamal;
	
	/**
	 * Coluna que representa a referência a tabela da editora.
	 */
	@ManyToOne
	@JoinColumn(name="id_editora")
	private Editora editora;
	
	/**
	 * Informação do usuário que realizou a última alteração.
	 */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Informação da data e hora da última alteração.
	 */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getCdPais() {
		return cdPais;
	}

	public void setCdPais(String cdPais) {
		this.cdPais = cdPais;
	}

	public String getCdArea() {
		return cdArea;
	}

	public void setCdArea(String cdArea) {
		this.cdArea = cdArea;
	}

	public String getNrTelefone() {
		return nrTelefone;
	}

	public void setNrTelefone(String nrTelefone) {
		this.nrTelefone = nrTelefone;
	}

	public String getDsRamal() {
		return dsRamal;
	}

	public void setDsRamal(String dsRamal) {
		this.dsRamal = dsRamal;
	}

	public Editora getEditora() {
		return editora;
	}

	public void setEditora(Editora editora) {
		this.editora = editora;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
}
