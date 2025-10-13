package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Representa uma situação da diligência
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_diligencia", schema="ppg_avaliacao")
public class SituacaoDiligencia implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_situacao_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_diligencia")
	private long id;
	
	/** Representa o tipo de situação da diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_situacao_diligencia")
	private TipoSituacaoDiligencia tipo;
	
	/** Representa a diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_diligencia")
	private Diligencia diligencia;
	
	/** Representa o usuário associado a diligência */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa usuario;
	
	/** Indica a descrição da situação da diligência */
	@Column(name="ds_diligencia_situacao")
	private String descricao;
	
	/** Indica a data de cadastro diligência */ 
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoSituacaoDiligencia getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoDiligencia tipo) {
		this.tipo = tipo;
	}

	public Diligencia getDiligencia() {
		return diligencia;
	}

	public void setDiligencia(Diligencia diligencia) {
		this.diligencia = diligencia;
	}

	public RelacionamentoPessoa getUsuario() {
		return usuario;
	}

	public void setUsuario(RelacionamentoPessoa usuario) {
		this.usuario = usuario;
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
	
}