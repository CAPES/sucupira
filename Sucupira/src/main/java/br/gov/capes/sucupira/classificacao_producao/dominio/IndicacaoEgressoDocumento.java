package br.gov.capes.sucupira.classificacao_producao.dominio;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="INDICACAO_EGRESSO_DOCUMENTO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoEgressoDocumento implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqIndicacaoEgressoDocumento", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_INDICACAO_EGRESSO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqIndicacaoEgressoDocumento")
	@Column(name="ID_INDICACAO_EGRESSO_DOCUMENTO", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INDICACAO_DESTAQUE_EGRESSO")
	private IndicacaoDestaqueEgresso indicacaoDestaqueEgresso;
	
	@Column(name="NM_DOCUMENTO")
	private String nomeDocumento;
	
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public IndicacaoDestaqueEgresso getIndicacaoDestaqueEgresso() {
		return indicacaoDestaqueEgresso;
	}

	public void setIndicacaoDestaqueEgresso(IndicacaoDestaqueEgresso indicacaoDestaqueEgresso) {
		this.indicacaoDestaqueEgresso = indicacaoDestaqueEgresso;
	}

	public String getNomeDocumento() {
		return nomeDocumento;
	}

	public void setNomeDocumento(String nomeDocumento) {
		this.nomeDocumento = nomeDocumento;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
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

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}
	
}
