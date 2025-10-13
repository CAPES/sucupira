package br.gov.capes.sucupira.avaliacao.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa uma o resultado da análise resultado pós processo de realizado no DAVi
 * 
 * @author Jean Guerethes
 */
@Entity
@Table(name="sol_analise_ficha", schema="ppg_avaliacao")
public class SolicitacaoAnaliseFicha implements PersistDBLog {

	private static final long serialVersionUID = -1115085574609090552L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_sol_analise_ficha", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_sol_analise_ficha")
	private long id;
	
	/** Identificação da ficha de avaliação preenchida */
	@Column(name="id_ficha_avaliacao_preenchida")
	private long idFichaAvaliacaoPreenchida;
	
	/** Número da solicitação no DAVi*/
	@Column(name="nr_solicitacao_davi")
	private long numeroSolicitacaoDavi;
	
	/** Data e hora solicitação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_solicitacao")
	private Date dhSolicitacao;

	@Lob
	@Column(name="tx_dados_analise", columnDefinition="CLOB")
	private String dadosAnalise;
	
	@Column(name="in_solicitacao_lida")
	private boolean lida;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteraca")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdFichaAvaliacaoPreenchida() {
		return idFichaAvaliacaoPreenchida;
	}

	public void setIdFichaAvaliacaoPreenchida(long idFichaAvaliacaoPreenchida) {
		this.idFichaAvaliacaoPreenchida = idFichaAvaliacaoPreenchida;
	}

	public long getNumeroSolicitacaoDavi() {
		return numeroSolicitacaoDavi;
	}

	public void setNumeroSolicitacaoDavi(long numeroSolicitacaoDavi) {
		this.numeroSolicitacaoDavi = numeroSolicitacaoDavi;
	}

	public Date getDhSolicitacao() {
		return dhSolicitacao;
	}

	public void setDhSolicitacao(Date dhSolicitacao) {
		this.dhSolicitacao = dhSolicitacao;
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

	public boolean isLida() {
		return lida;
	}

	public void setLida(boolean lida) {
		this.lida = lida;
	}

	public String getDadosAnalise() {
		return dadosAnalise;
	}

	public void setDadosAnalise(String dadosAnalise) {
		this.dadosAnalise = dadosAnalise;
	}

}