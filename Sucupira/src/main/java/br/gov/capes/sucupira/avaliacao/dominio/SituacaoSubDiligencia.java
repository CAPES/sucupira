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
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Representa uma situação da subdiligência
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_sub_diligencia", schema="ppg_avaliacao")
public class SituacaoSubDiligencia implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_situacao_sub_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_sub_diligencia")
	private long id;
	
	/** Indica o tipo de situação de diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_situacao_sub_diligencia")
	private TipoSituacaoSubDiligencia tipo;
	
	/** Representa a pessoa responsável pela diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	/** Representa os dados de pessoa responsável pela diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_papel_pessoa")
	private PapelPessoa papel;
	
	/** Representa a sub diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_sub_diligencia")
	private SubDiligencia subDiligencia;
	
	/** Indica uma descrição sobre a sub diligência */
	@Lob
	@Column(name="DS_DILIGENCIA_SITUACAO",columnDefinition="CLOB")
	private String descricao;
	
	/** Indica a data de cadastro da sub diligência */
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
	
	/**
	 * Inicializa os dados
	 */
	public void inicializarDados(){
		tipo = new TipoSituacaoSubDiligencia();
		subDiligencia = new SubDiligencia();
		pessoa = new PessoaFisica();
		pessoa.inicializarVariaveis();
		papel = new PapelPessoa();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoSituacaoSubDiligencia getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoSubDiligencia tipo) {
		this.tipo = tipo;
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public PapelPessoa getPapel() {
		return papel;
	}

	public void setPapel(PapelPessoa papel) {
		this.papel = papel;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof SituacaoSubDiligencia){
			if(this.getId() != 0)
				return ((SituacaoSubDiligencia)obj).getId() == this.getId();
		}
		return false;
	}
}