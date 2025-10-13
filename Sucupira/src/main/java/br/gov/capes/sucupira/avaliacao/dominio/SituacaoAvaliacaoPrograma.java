package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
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
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Respresenta a situação que um programa se encontra dentro da avaliação
 * 
 * @author taeko
 *
 */
@Entity
@Table(name="SITUACAO_AVALIACAO_PROGRAMA", schema="ppg_avaliacao")
public class SituacaoAvaliacaoPrograma implements PersistDBLog {


	/** Identificador da situação do programa na avaliação */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.SQ_SITUACAO_AVALIACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SITUACAO_AVALIACAO_PROGRAMA")
	private long id;
	
	/** Representa o tipo de situação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_TP_SITUACAO_AVAL_PROG")
	private TipoSituacaoAvaliacaoPrograma tipo;
	
	/** Representa o tipo de situação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PESSOA_FISICA")
	private PessoaFisica pessoaFisica;
	
	/** Representa o programa avaliado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_AVALIACAO_PROGRAMA")
	private AvaliacaoPrograma avaliacaoPrograma;
	
	@Column(name="DH_CADASTRO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataCadastro;
	
	@Lob
	@Column(name="DS_SITUACAO_AVALIACAO_PROGRAMA")
	private String descricao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public TipoSituacaoAvaliacaoPrograma getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoAvaliacaoPrograma tipo) {
		this.tipo = tipo;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public AvaliacaoPrograma getAvaliacaoPrograma() {
		return avaliacaoPrograma;
	}

	public void setAvaliacaoPrograma(AvaliacaoPrograma avaliacaoPrograma) {
		this.avaliacaoPrograma = avaliacaoPrograma;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

}
