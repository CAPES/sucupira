package br.gov.capes.sucupira.lattes.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;


/**
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="CURRICULO_LATTES",schema="PPG_INTEGRACAO_LATTES")
public class CurriculoLattes implements PersistDB{
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INTEGRACAO_LATTES.SQ_CURRICULO_LATTES", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CURRICULO_LATTES")
	private long id;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ATUALIZACAO")
	private Date dataUltimaAtualizacaoCurriculo;
	
	@Lob
	@Column(name="TX_XML_CURRICULO", columnDefinition="CLOB")
	private String xmlCurriculo;
	
	@Lob
	@Column(name="TX_GRAFIA_REF_BIBLIOGRAFICA", columnDefinition="CLOB")
	private String grafiaReferenciaBibliografica;
	
	@Column(name="ID_PESSOA")
	private long idPessoa;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getDataUltimaAtualizacaoCurriculo() {
		return dataUltimaAtualizacaoCurriculo;
	}

	public void setDataUltimaAtualizacaoCurriculo(Date dataUltimaAtualizacaoCurriculo) {
		this.dataUltimaAtualizacaoCurriculo = dataUltimaAtualizacaoCurriculo;
	}

	public String getXmlCurriculo() {
		return xmlCurriculo;
	}

	public void setXmlCurriculo(String xmlCurriculo) {
		this.xmlCurriculo = xmlCurriculo;
	}

	public String getGrafiaReferenciaBibliografica() {
		return grafiaReferenciaBibliografica;
	}

	public void setGrafiaReferenciaBibliografica(String grafiaReferenciaBibliografica) {
		this.grafiaReferenciaBibliografica = grafiaReferenciaBibliografica;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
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