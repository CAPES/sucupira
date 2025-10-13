package br.gov.capes.corporativo.dominio;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDate;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.EstadoCivil;
import br.gov.capes.cadastropessoas.modelo.Genero;
import br.gov.capes.cadastropessoas.modelo.Municipio;

/**
 * Entidade que representa uma pessoa física
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="pessoa_fisica",schema="corporativo")
@PrimaryKeyJoinColumn(name="id_pessoa_fisica")
@Immutable
@DiscriminatorValue(Pessoa.TIPO_FISICA)
public class PessoaFisica extends Pessoa implements DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.PessoaFisica> {
	
	private static final long serialVersionUID = -8498093156178475591L;

	/** Indica o gênero da pessoa */
	@Column(name="tp_genero")
	private String tpGenero;
	
	/** Indica o estado civil da pessoa */
	@Column(name="cs_estado_civil")
	private Character csEstadoCivil;
	
	/** Indica o nome da mãe da pessoa */
	@Column(name="nm_mae")
	private String nmMae;
	
	/** Indica o nome do pai da pessoa */
	@Column(name="nm_pai")
	private String nmPai;
	
	/** Indica o nome do cônjugue */
	@Column(name="nm_conjuge")
	private String nmConjuge;
	
	/** Indica a data de nascimento */
	@Column(name="dt_nascimento")
	private Date dtNascimento;
	
	/** Associa o estado com a pessoa física (nascimento) */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_uf_nascimento")
	private Uf uf;

	/** Indica o município do nascimento */ 
	@Column(name="id_municipio_nascimento")
	private Long idMunicipioNascimento;
	
	/** Indica o atestado de óbito */
	@Column(name="an_obito")
	private Integer anObito;
	
	/** Indica a nacionalidade */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_nacionalidade")
	private Pais nacionalidade;
	
	/** Indica a etnia */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_raca_cor")
	private RacaCor racaCor;
	
	/** Versão */
	@Column(name="nr_versao")
	private Long nrVersaoPF;
	
	/** Identifica se a pessoa possui alguma necessidade especial. */
	@Column(name="in_necessidade_especial")
	private Boolean necessidadeEspecial;
	
	/** Indica o nome abreviado */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoaFisica")
	@OrderBy("inPrincipal desc")
	private List<NomeAbnt> nomesAbreviados;
	
	/** Indica os nomes abreviados que foram removidos */
	@Transient
	private Collection<NomeAbnt> nomesAbreviadosRemovidos;
	
	/** Indica o pefil de Pessoa Física */
	@Transient
	private PerfilPessoaFisica perfilPessoaFisica;
	
	/** Indica a sigla de abreviatura */
	@Transient
	private String sgAbreviatura;
	
	/** Indica a instituição de ensino */
	@Transient
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Indica o programa da pós graduação */
	@Transient
	private String programa;
	
	/** Indica a titulação da pessoa física */
	@Transient
	private TituloPessoaFisica tituloPessoaFisica;
	
	/** Transient que indica a titulação de pessoa física */
	@Transient
	private Collection<TituloPessoaFisica> titulosPessoaFisica;
	
	/** Correio eletrônico */
	@Transient
	private String email;
	
	/**
	 * Id da categoria do registro de pessoa
	 */
	@Transient
	private Long idCategoria;
	
	/** Transient que indica a categoria */
	@Transient
	private String categoria;
	
	/**
	 * Variavel criada para identificar no momento de obter os dados de pessoa, que o participante não possui identificador, mas e um participante estrangeiro.
	 * */
	@Transient
	private boolean participanteEstrangeiroSemOrcId;
	
	/**
	 * Construtor
	 */
	public PessoaFisica(){
		
	}
	
	public PessoaFisica(long id){
		setId(id);
	}
	
	public PessoaFisica(br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO){
		this.dtoToDominio(pessoaDTO);
	}
	
	public String getTpGenero() {
		return tpGenero;
	}
	
	/**
	 * Inicializa as variáveis
	 */
	public void inicializarVariaveis() {
		tituloPessoaFisica = new TituloPessoaFisica();
		instituicaoEnsino = new InstituicaoEnsino();
		sgAbreviatura="";
		setCorreioEletronico(new CorreioEletronico());
		setAbreviatura(new NomeAbnt());
	}
	
	/**
	 * Método que retorna a descrição do Genero da Pessoa Física com base no char do gênero
	 * 
	 * @return
	 */
	public String getDescricaoTpGenero(){
		if (ValidatorUtil.isEmpty(tpGenero))
			return " ";
		else if (tpGenero.equals("M"))
			return "Masculino";
		else if (tpGenero.equals("F"))
			return "Feminino";
		else if (tpGenero.equals("X"))
			return "Não Informado";
		return " ";
	}
	
	public static String getDescricaoTpGenero(String tpGenero){
		if (ValidatorUtil.isEmpty(tpGenero))
			return " ";
		else if (tpGenero.equals("M"))
			return "Masculino";
		else if (tpGenero.equals("F"))
			return "Feminino";
		else if (tpGenero.equals("X"))
			return "Não Informado";
		return " ";
	}

	public void setTpGenero(String tpGenero) {
		this.tpGenero = tpGenero;
	}
	
	public Character getCsEstadoCivil() {
		return csEstadoCivil;
	}

	public void setCsEstadoCivil(Character csEstadoCivil) {
		this.csEstadoCivil = csEstadoCivil;
	}
	
	public String getNmMae() {
		return nmMae;
	}

	public void setNmMae(String nmMae) {
		this.nmMae = nmMae;
	}
	
	public String getNmPai() {
		return nmPai;
	}

	public void setNmPai(String nmPai) {
		this.nmPai = nmPai;
	}
	
	public String getNmConjuge() {
		return nmConjuge;
	}

	public void setNmConjuge(String nmConjuge) {
		this.nmConjuge = nmConjuge;
	}
	
	@Column(name="ds_usuario_ultima_alteracao")
	public String getDsUsuarioUltimaAlteracao() {
		return super.getDsUsuarioUltimaAlteracao();
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		super.setDsUsuarioUltimaAlteracao(dsUsuarioUltimaAlteracao);
	}
	
	
	public Long getNrVersao() {
		return super.getNrVersao();
	}

	public void setNrVersao(Long nrVersao) {
		super.setNrVersao(nrVersao);
	}
	
	
	public Long getIdMunicipioNascimento() {
		return idMunicipioNascimento;
	}

	public void setIdMunicipioNascimento(Long idMunicipioNascimento) {
		this.idMunicipioNascimento = idMunicipioNascimento;
	}
	
	public Integer getAnObito() {
		return anObito;
	}

	public void setAnObito(Integer anObito) {
		this.anObito = anObito;
	}

	public Date getDtNascimento() {
		return dtNascimento;
	}
	
	public void setDtNascimento(Date dtNascimento) {
		this.dtNascimento = dtNascimento;
	}
	
	public Uf getUf() {
		return uf;
	}

	public void setUf(Uf uf) {
		this.uf = uf;
	}
	
	@Column(name="dh_ultima_alteracao")
	public Date getDhUltimaAlteracao() {
		return super.getDhUltimaAlteracao();
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		super.setDhUltimaAlteracao(dhUltimaAlteracao);
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getSgAbreviatura() {
		return sgAbreviatura;
	}

	public void setSgAbreviatura(String sgAbreviatura) {
		this.sgAbreviatura = sgAbreviatura;
	}

	public List<NomeAbnt> getNomesAbreviados() {
		return nomesAbreviados;
	}

	public void setNomesAbreviados(List<NomeAbnt> nomesAbreviados) {
		this.nomesAbreviados = nomesAbreviados;
	}

	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public RacaCor getRacaCor() {
		return racaCor;
	}

	public void setRacaCor(RacaCor racaCor) {
		this.racaCor = racaCor;
	}

	public Pais getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(Pais nacionalidade) {
		this.nacionalidade = nacionalidade;
	}

	public PerfilPessoaFisica getPerfilPessoaFisica() {
		return perfilPessoaFisica;
	}

	public void setPerfilPessoaFisica(PerfilPessoaFisica perfilPessoaFisica) {
		this.perfilPessoaFisica = perfilPessoaFisica;
	}


	public Collection<TituloPessoaFisica> getTitulosPessoaFisica() {
		return titulosPessoaFisica;
	}

	public void setTitulosPessoaFisica(
			Collection<TituloPessoaFisica> titulosPessoaFisica) {
		this.titulosPessoaFisica = titulosPessoaFisica;
	}


	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public Collection<NomeAbnt> getNomesAbreviadosRemovidos() {
		return nomesAbreviadosRemovidos;
	}

	public void setNomesAbreviadosRemovidos(
			Collection<NomeAbnt> nomesAbreviadosRemovidos) {
		this.nomesAbreviadosRemovidos = nomesAbreviadosRemovidos;
	}	
	
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO) {
		if(pessoaDTO == null)
			return;
		
		super.dtoToDominio(pessoaDTO);
		
		this.setNrVersaoPF(pessoaDTO.getVersao());
		
		this.setTpPessoa(Pessoa.TIPO_FISICA.charAt(0));
		if(pessoaDTO.getGenero() != null)
			this.setTpGenero(pessoaDTO.getGenero().getValor());
		if(pessoaDTO.getDataNascimento() != null){
			this.setDtNascimento(pessoaDTO.getDataNascimento().toDate());
		}
		this.setAnObito(pessoaDTO.getAnoObito());
		this.setNmMae(pessoaDTO.getNomeMae());
		this.setNmPai(pessoaDTO.getNomePai());
		this.setNmConjuge(pessoaDTO.getNomeConjuge());
		this.setNecessidadeEspecial(pessoaDTO.getNecessidadesEspeciais());
		if(pessoaDTO.getEstadoCivil() != null){
			this.setCsEstadoCivil(pessoaDTO.getEstadoCivil().getValor().charAt(0));
		}
		
		if(pessoaDTO.getRacaCor() != null){
			this.setRacaCor(new RacaCor());
			this.getRacaCor().dtoToDominio(pessoaDTO.getRacaCor());
		}
		
		//UF
		if(pessoaDTO.getUfNascimento() != null){
			this.setUf(new Uf());
			this.getUf().dtoToDominio(pessoaDTO.getUfNascimento());
		}
		//Municipio
		if (pessoaDTO.getMunicipioNascimento() != null) {
			this.setIdMunicipioNascimento(pessoaDTO.getMunicipioNascimento().getId());
		}
		
		if(this.getIdentificadoresRegistrados() != null && !this.getIdentificadoresRegistrados().isEmpty()){
			for (IdentificadorRegistrado ident : this.getIdentificadoresRegistrados()) {
				if(ident.getTipoIdentificadorRegistrado().isCPF()){
					setIdentificadorRegistrado(ident);
					setPaisExpedidor(ident.getPaisExpedidor());
					break;
				}
			}
		}
	}
	
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO) {
		if(pessoaDTO == null)
			return;
		
		super.dominioToDto(pessoaDTO);
		
		pessoaDTO.setVersao(this.getNrVersao());
		
		if(this.getPaisExpedidor() == null)
			if (getIdentificadorRegistrado() != null)
				if (getIdentificadorRegistrado().getPaisExpedidor() == null)
					this.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				else if (getIdentificadorRegistrado().getPaisExpedidor().getId() == Pais.PAIS_BRASIL)
					this.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

		
		if (this.getPaisExpedidor() != null)
			pessoaDTO.getPaisExpedidor().setId(this.getPaisExpedidor().getId());
		else
			pessoaDTO.setPaisExpedidor(null);
		
		pessoaDTO.setAnoObito(this.getAnObito());

		if(this.getDtNascimento() != null){

			LocalDate dataNasc = LocalDate.fromDateFields(this.getDtNascimento());
			pessoaDTO.setDataNascimento(dataNasc);
		}
		pessoaDTO.setNomeConjuge(this.getNmConjuge());
		pessoaDTO.setNecessidadesEspeciais(this.getNecessidadeEspecial());
		pessoaDTO.setNomeMae(this.getNmMae());
		pessoaDTO.setNomePai(this.getNmPai());
		if(this.getIdMunicipioNascimento() != null){
			pessoaDTO.setMunicipioNascimento(new Municipio());
			pessoaDTO.getMunicipioNascimento().setId(Long.parseLong(String.valueOf(this.getIdMunicipioNascimento())));
		}
		
		//Estado civil
		if(this.getCsEstadoCivil() != null){
			
			if(this.getCsEstadoCivil() == 'C') {
				pessoaDTO.setEstadoCivil(EstadoCivil.CASADO);
			} else if(this.getCsEstadoCivil() == 'S') {
				pessoaDTO.setEstadoCivil(EstadoCivil.SOLTEIRO);
			} else if(this.getCsEstadoCivil() == 'J') {
				pessoaDTO.setEstadoCivil(EstadoCivil.SUB_JUDICE);
			} else if(this.getCsEstadoCivil() == 'D') {
				pessoaDTO.setEstadoCivil(EstadoCivil.DIVORCIADO);
			} else if(this.getCsEstadoCivil() == 'V') {
				pessoaDTO.setEstadoCivil(EstadoCivil.VIUVO);
			}
			
		}
		//genero
		if(this.getTpGenero() != null){
			pessoaDTO.setGenero(Genero.paraValor(this.getTpGenero()));
		}
		if(this.getRacaCor() != null){
			pessoaDTO.setRacaCor(new br.gov.capes.cadastropessoas.modelo.RacaCor());
			this.getRacaCor().dominioToDto(pessoaDTO.getRacaCor());
		}
	}

	public Long getNrVersaoPF() {
		return nrVersaoPF;
	}

	public void setNrVersaoPF(Long nrVersaoPF) {
		this.nrVersaoPF = nrVersaoPF;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + getId());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PessoaFisica){
			if(this.getId() != 0)
				return ((PessoaFisica)obj).getId() == this.getId();
		}
		return false;
	}

	public Boolean getNecessidadeEspecial() {
		return necessidadeEspecial;
	}

	public void setNecessidadeEspecial(Boolean necessidadeEspecial) {
		this.necessidadeEspecial = necessidadeEspecial;
	}
	
	public IdentificadorRegistrado getOrcid() {
		if (getIdentificadoresRegistrados() != null ) {
			for (IdentificadorRegistrado ir : getIdentificadoresRegistrados()) {
				if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
					return ir;
				}
			}
		}
		return null;
	}
	
	public String getNumeroOrcid() {
		if (getIdentificadoresRegistrados() != null ) {
			for (IdentificadorRegistrado ir : getIdentificadoresRegistrados()) {
				if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
					return ir.getNumeroIdentificadorRegistrado();
				}
			}
		}
		return null;
	}

	public boolean isParticipanteEstrangeiroSemOrcId() {
		return participanteEstrangeiroSemOrcId;
	}

	public void setParticipanteEstrangeiroSemOrcId(boolean participanteEstrangeiroSemOrcId) {
		this.participanteEstrangeiroSemOrcId = participanteEstrangeiroSemOrcId;
	}
	
	
}