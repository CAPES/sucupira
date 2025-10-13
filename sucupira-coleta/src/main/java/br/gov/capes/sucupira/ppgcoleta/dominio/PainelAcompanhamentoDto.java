package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;

/**
 * DTO criado para auxiliar a montagem do painel de acompanhamento do envio do coleta
 * @author taeko
 *
 */
public class PainelAcompanhamentoDto implements Comparable<PainelAcompanhamentoDto>{

	/**	Indica se é dado proveniente de envio */
	private boolean isEnvio;
	
	/** Representa a junção do nome com o código do programa */
	private String nomeCodigoPrograma;
	
	/** Representa a data do envio dos dados ou da fila de processamento */
	private Date dataEnvio;
	
	/** Representa o identificador do envio */
	private long idEnvio;

	/** Representa o identificador da situação na fila de processamento */
	private long idSituacaoFila;
	
	/** Representa a denominação da situação na fila de processamento */
	private String situacaoFila;
	
	/** representa a denominação da clientela do envio ou da fila de processamento */
	private String nomeClientela;
	
	public boolean isEnvio() {
		return isEnvio;
	}

	public void setEnvio(boolean isEnvio) {
		this.isEnvio = isEnvio;
	}

	public String getNomeCodigoPrograma() {
		return nomeCodigoPrograma;
	}

	public void setNomeCodigoPrograma(String nomeCodigoPrograma) {
		this.nomeCodigoPrograma = nomeCodigoPrograma;
	}

	public Date getDataEnvio() {
		return dataEnvio;
	}

	public void setDataEnvio(Date dataEnvio) {
		this.dataEnvio = dataEnvio;
	}

	public long getIdEnvio() {
		return idEnvio;
	}

	public void setIdEnvio(long idEnvio) {
		this.idEnvio = idEnvio;
	}

	public long getIdSituacaoFila() {
		return idSituacaoFila;
	}

	public void setIdSituacaoFila(long idSituacaoFila) {
		this.idSituacaoFila = idSituacaoFila;
	}

	public String getSituacaoFila() {
		return situacaoFila;
	}

	public void setSituacaoFila(String situacaoFila) {
		this.situacaoFila = situacaoFila;
	}

	public String getNomeClientela() {
		return nomeClientela;
	}

	public void setNomeClientela(String nomeClientela) {
		this.nomeClientela = nomeClientela;
	}

	@Override
	public int compareTo(PainelAcompanhamentoDto o) {
		return this.dataEnvio.compareTo(o.dataEnvio);
	}
	
}
