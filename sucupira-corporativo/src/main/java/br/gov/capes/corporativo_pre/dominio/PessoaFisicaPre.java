package br.gov.capes.corporativo_pre.dominio;

import java.util.Collection;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Entidade que representa uma pessoa física
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="pessoa_fisica",schema="corporativo_pre")
@PrimaryKeyJoinColumn(name="id_pessoa_fisica")
@DiscriminatorValue(value="F")
public class PessoaFisicaPre extends PessoaPre{
	
	/** Indica o gênero da pessoa */
	@Column(name="tp_genero",columnDefinition="char")
	private String genero;
	
	/** Indica o estado civil da pessoa */
	@Column(name="cs_estado_civil",columnDefinition="char")
	private Character estadoCivil;
	
	/** Indica o nome da mãe da pessoa */
	@Column(name="nm_mae")
	private String nomeMae;
	
	/** Indica o nome do pai da pessoa */
	@Column(name="nm_pai")
	private String nomePai;
	
	/** Indica o nome do cônjugue da pessoa */
	@Column(name="nm_conjuge")
	private String nomeConjuge;
	
	/** Indica a data de Nascimento */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_nascimento")
	private Date dtNascimento;
	
	/** Indica o município de nascimento da pessoa */
	@Column(name="id_municipio_nascimento")
	private Long municipio;
	
	/** Indica o estado (Unidade da Federação) de nascimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_uf_nascimento")
	private Uf uf;
	
	/** Representa o documento de óbito */
	@Column(name="an_obito")
	private Integer anObito;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date ultimaAlteracao;
	
	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Representa uma coleção de abreviação de nomes */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoaFisica")
	private Collection<NomeAbntPre> nomesAbreviados;
	
	/** Representa uma coleção com os nomes abreviados removidos */
	@Transient
	private Collection<NomeAbntPre> nomesAbreviadosRemovidos;
	
	/** Indica a titulção da pessoa física */
	@Transient
	private TituloPessoaFisicaPre tituloPessoaFisica;
	
	/** Representa o endereço físico */
	@Transient
	private EnderecoFisicoPre enderecoFisico;
	
	/** Representa o telefone associado a pessoa física */
	@Transient 
	private TelefonePre telefone;
	
	/** Representa o correio eletrônico associado a pessoa jurídica */
	@Transient
	private CorreioEletronicoPre correioEletronico;
	
	/** Indica o nome abreviado na norma ABNT */
	@Transient
	private NomeAbntPre abreviatura;
	
	/** Indica o documento de identificação CPF */
	@Transient
	private String cpf;
	
	public PessoaFisicaPre() {
	}
	
	public PessoaFisicaPre(long id) {
		setId(id);
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados() {
		setIdentificador(new IdentificadorRegistradoPre());
		correioEletronico = new CorreioEletronicoPre();
		enderecoFisico = new EnderecoFisicoPre();
		telefone = new TelefonePre();
		abreviatura = new NomeAbntPre();
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}
	
	/**
	 * Recupera a descrição do gênero da pessoa
	 * 
	 * @return
	 */
	public String getDescricaoGenero(){
		if (ValidatorUtil.isEmpty(genero))
			return " ";
		else if (genero.equals("M"))
			return "Masculino";
		else if (genero.equals("F"))
			return "Feminino";
		else if (genero.equals("X"))
			return "Não Informado";
		return " ";
	}

	public Character getEstadoCivil() {
		return estadoCivil;
	}

	public void setEstadoCivil(Character estadoCivil) {
		this.estadoCivil = estadoCivil;
	}

	public String getNomeMae() {
		return nomeMae;
	}

	public void setNomeMae(String nomeMae) {
		this.nomeMae = nomeMae;
	}

	public String getNomePai() {
		return nomePai;
	}

	public void setNomePai(String nomePai) {
		this.nomePai = nomePai;
	}

	public String getNomeConjuge() {
		return nomeConjuge;
	}

	public void setNomeConjuge(String nomeConjuge) {
		this.nomeConjuge = nomeConjuge;
	}

	public Date getDtNascimento() {
		return dtNascimento;
	}

	public void setDtNascimento(Date dtNascimento) {
		this.dtNascimento = dtNascimento;
	}

	public Long getMunicipio() {
		return municipio;
	}

	public void setMunicipio(Long municipio) {
		this.municipio = municipio;
	}

	public Uf getUf() {
		return uf;
	}

	public void setUf(Uf uf) {
		this.uf = uf;
	}

	public Integer getAnObito() {
		return anObito;
	}

	public void setAnObito(Integer anObito) {
		this.anObito = anObito;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Date getUltimaAlteracao() {
		return ultimaAlteracao;
	}

	public void setUltimaAlteracao(Date ultimaAlteracao) {
		this.ultimaAlteracao = ultimaAlteracao;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public CorreioEletronicoPre getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronicoPre correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public Collection<NomeAbntPre> getNomesAbreviados() {
		return nomesAbreviados;
	}

	public void setNomesAbreviados(Collection<NomeAbntPre> nomesAbreviados) {
		this.nomesAbreviados = nomesAbreviados;
	}

	public Collection<NomeAbntPre> getNomesAbreviadosRemovidos() {
		return nomesAbreviadosRemovidos;
	}

	public void setNomesAbreviadosRemovidos(
			Collection<NomeAbntPre> nomesAbreviadosRemovidos) {
		this.nomesAbreviadosRemovidos = nomesAbreviadosRemovidos;
	}

	public TituloPessoaFisicaPre getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisicaPre tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public EnderecoFisicoPre getEnderecoFisico() {
		return enderecoFisico;
	}

	public void setEnderecoFisico(EnderecoFisicoPre enderecoFisico) {
		this.enderecoFisico = enderecoFisico;
	}

	public TelefonePre getTelefone() {
		return telefone;
	}

	public void setTelefone(TelefonePre telefone) {
		this.telefone = telefone;
	}

	public NomeAbntPre getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbntPre abreviatura) {
		this.abreviatura = abreviatura;
	}

}
