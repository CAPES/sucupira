package br.gov.capes.discentelegado.dominio;

import java.io.Serializable;
import java.util.Date;

/**
 * Classe usada na sincronização da situação do discenteSucupira com a situação do discente no legado
 * 
 * @author Jusabe Samuel
 */
/*@Table(name="PESS_SITUACAO_DISCENTE", schema="DISCENTE_LEGADO")*/
public class DiscenteSituacaoLegado implements Serializable{
	
	/** Representa a situação atual do Discente */
	public static final Character ATIVO = 'A';
	public static final Character DESLIGADO = 'C'; 
	public static final Character TRANCADO = 'S'; 
	public static final Character TITULADO = 'T'; 
	public static final Character CANCELADO = 'X';

	/** Identificador da entidade */
	/*@Column(name="idsituacaodiscente")*/
	private long id;
	
	/** Representa o identificador do Discente */
	/*@Column(name="iddiscente")*/
	private long idDiscente;
	
	/** Representa a situação do Discente */
	/*@Column(name="situacao")*/
	private Character situacao;
	
	/** Indica a data da consulta da situação relacionada ao Discente */
	/*@Column(name="datasituacao")*/
	private Date dataSituacao;
	
	/** Representa a versão */
	/*@Column(name="versao")*/
	private long versao;
	
	/** Pode representar o número do chamado, número do sparq ou uma pequena 
	 * descrição do problema */
	/*@Column(name="evidenciaalteracao")*/
	private String evidenciaAlteracao;
	
	/** Data e hora da última alteração */
	/*@Column(name="dataultalteracao")*/
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	/*@Column(name="usuarioultalteracao")*/
	private String dsUsuarioUltimaAlteracao;
	
	public boolean isAtivo(){
		return this.situacao == ATIVO;
	}
	
	public boolean isCancelado(){
		return this.situacao == CANCELADO;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public Character getSituacao() {
		return situacao;
	}

	public void setSituacao(Character situacao) {
		this.situacao = situacao;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public long getVersao() {
		return versao;
	}

	public void setVersao(long versao) {
		this.versao = versao;
	}

	public String getEvidenciaAlteracao() {
		return evidenciaAlteracao;
	}

	public void setEvidenciaAlteracao(String evidenciaAlteracao) {
		this.evidenciaAlteracao = evidenciaAlteracao;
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
	
}