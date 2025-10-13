package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa uma o resultado da análise resultado pós processo de realizado no DAVi
 * 
 * @author Jean Guerethes
 */
@Entity
@Table(name="resultado_analise_ficha", schema="ppg_avaliacao")
public class ResultadoAnaliseFicha implements PersistDBLog {

	private static final long serialVersionUID = -1115085574609090552L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RESULTADO_ANALISE_FICHA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_resultado_analise_ficha")
	private long id;
	
	/** Número da solicitação da ficha */
	@ManyToOne(fetch=FetchType.LAZY)
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="id_sol_analise_ficha")
	private SolicitacaoAnaliseFicha solicitaoAnaliseFicha;
	
	/** tipo da análise */
	@Column(name="tp_analise")
	private long tipoAnalise;
	
	/** tipo da análise */
	@Column(name="tp_modelo_analise")
	private Long tipoModeloAnalise;
	
	/** Resultado a análise */
	@Lob
	@Column(name="tx_resultado", columnDefinition="CLOB")
	private String resultadoAnalise;
	
	/** Quantidade de ocorrência */
	@Column(name="qt_ocorrencia")
	private long quantidadeOcorrencia;

	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoAnaliseFicha getSolicitaoAnaliseFicha() {
		return solicitaoAnaliseFicha;
	}

	public void setSolicitaoAnaliseFicha(SolicitacaoAnaliseFicha solicitaoAnaliseFicha) {
		this.solicitaoAnaliseFicha = solicitaoAnaliseFicha;
	}

	public long getTipoAnalise() {
		return tipoAnalise;
	}

	public void setTipoAnalise(long tipoAnalise) {
		this.tipoAnalise = tipoAnalise;
	}

	public String getResultadoAnalise() {
		return resultadoAnalise;
	}

	public void setResultadoAnalise(String resultadoAnalise) {
		this.resultadoAnalise = resultadoAnalise;
	}

	public long getQuantidadeOcorrencia() {
		return quantidadeOcorrencia;
	}

	public void setQuantidadeOcorrencia(long quantidadeOcorrencia) {
		this.quantidadeOcorrencia = quantidadeOcorrencia;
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

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public Long getTipoModeloAnalise() {
		return tipoModeloAnalise;
	}

	public void setTipoModeloAnalise(Long tipoModeloAnalise) {
		this.tipoModeloAnalise = tipoModeloAnalise;
	}

}