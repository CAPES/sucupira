package br.gov.capes.sucupira.avaliacao.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Representa o histórico de situações da ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_ficha_area_avaliacao", schema="ppg_avaliacao")
public class SituacaoFichaAreaAvaliacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_situacao_ficha_area_avaliac", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_sit_ficha_area_avaliacao")
	private long id;
	
	/** Representa a ficha de área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_avaliacao")
	private FichaAreaAvaliacao fichaArea;
	
	/** Representa a pessoa associada a ficha de área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	/** Indica o tipo da ficha da área de avaliação */
	@Column(name="tp_sit_ficha_area_avaliacao")
	private long tipo;
	
	/** Indica a descrição da ficha da área de avaliação */
	@Column(name="ds_sit_ficha_area_avaliacao")
	private String descricao;
	
	/** Indica a data de cadastro da ficha da área de avaliação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_sit_ficha_area_avaliacao")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa o tipo da situação da ficha */
	@Transient
	private TipoSituacaoFicha tipoSituacao;
	
	public boolean isCadastrada(){
		return this.tipo == TipoSituacaoFicha.CADASTRADA;
	}
	
	public boolean isHomologada(){
		return this.tipo == TipoSituacaoFicha.HOMOLOGADA;
	}
	
	public boolean isRecusada(){
		return this.tipo == TipoSituacaoFicha.RECUSADA;
	}
	
	public boolean isChancelada(){
		return this.tipo == TipoSituacaoFicha.CHANCELADA_PESOS;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAreaAvaliacao getFichaArea() {
		return fichaArea;
	}

	public void setFichaArea(FichaAreaAvaliacao fichaArea) {
		this.fichaArea = fichaArea;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public long getTipo() {
		return tipo;
	}

	public void setTipo(long tipo) {
		tipoSituacao = new TipoSituacaoFicha(tipo);
		this.tipo = tipo;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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
	
	/**
	 * Verifica o tipo da situação da ficha
	 * 
	 * @return
	 */
	public TipoSituacaoFicha getTipoSituacao() {
		if(tipoSituacao != null)
			return tipoSituacao;
		else if(tipo > 0){
			tipoSituacao = new TipoSituacaoFicha(tipo);
			return tipoSituacao;
		}
		else
			return null;
	}

	public void setTipoSituacao(TipoSituacaoFicha tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	
}
