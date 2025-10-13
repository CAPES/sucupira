package br.gov.capes.saclegado.dominio;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Entidade referente a bolsa de produtividade e pesquisa CNPq
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="sica_bolsa", schema="sac_legado")
public class SicaBolsa implements Serializable{

	public static final String MODALIDADE_PRODUTIVIDADE_PESQUISA = "Produtividade em Pesquisa";
	
	@Id
	@Column(name="IDENTIFICADOR")
	private long identificador;
	
	@Column(name="ANOMESREFERENCIA")
	private String anoMesReferencia;
	
	@Column(name="TIPOBOLSA")
	private String tipoBolsa;

	@Column(name="MODALIDADE")
	private String modalidade;
	
	@Column(name="INICIOBOLSA")
	private String inicioBolsa;
	
	@Column(name="FIMBOLSA")
	private String fimBolsa;
	
	@Column(name="CATEGORIA")
	private String categoria;
	
	@Column(name="DATAATUALIZACAO")
	private Date dataAtualizacao;
	
	@ManyToOne
	@JoinColumn(name="identificador")
	private SicaDadosPessoais sicaDadosPessoais;

	public SicaDadosPessoais getSicaDadosPessoais() {
		return sicaDadosPessoais;
	}

	public void setSicaDadosPessoais(SicaDadosPessoais sicaDadosPessoais) {
		this.sicaDadosPessoais = sicaDadosPessoais;
	}

	public String getAnoMesReferencia() {
		return anoMesReferencia;
	}

	public void setAnoMesReferencia(String anoMesReferencia) {
		this.anoMesReferencia = anoMesReferencia;
	}

	public String getTipoBolsa() {
		return tipoBolsa;
	}

	public void setTipoBolsa(String tipoBolsa) {
		this.tipoBolsa = tipoBolsa;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public String getInicioBolsa() {
		return inicioBolsa;
	}

	public void setInicioBolsa(String inicioBolsa) {
		this.inicioBolsa = inicioBolsa;
	}

	public String getFimBolsa() {
		return fimBolsa;
	}

	public void setFimBolsa(String fimBolsa) {
		this.fimBolsa = fimBolsa;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public Date getDataAtualizacao() {
		return dataAtualizacao;
	}

	public void setDataAtualizacao(Date dataAtualizacao) {
		this.dataAtualizacao = dataAtualizacao;
	}

	public long getIdentificador() {
		return identificador;
	}

	public void setIdentificador(long identificador) {
		this.identificador = identificador;
	}

}
