package br.gov.capes.sucupira.lattes.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="AUTORIA_PRODUCAO", schema="PPG_INTEGRACAO_LATTES")
public class AutorProducaoLattes implements PersistDB{
	
	@Id
//	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INTEGRACAO_LATTES.SQ_AUTORIA_PRODUCAO", allocationSize = 1)
//	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_AUTORIA_PRODUCAO")
	private long id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_PRODUCAO_LATTES")
	private ProducaoLattes producaoLattes;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_CURRICULO_LATTES")
	private CurriculoLattes curriculo;
	
	@Column(name="DS_NOME_PESSOA")
	private String nome;
	
	@Column(name="NR_ORDEM")
	private int numeroOrdem;
	
	@Column(name="CD_CURRICULO_LATTES")
	private String codigoLattes;
	
	@Transient
	private String abreviatura;
	
	@Transient
	private String identificadorRegistrado;
	
	@Transient
	private AutorProducao autor;
	
	/** Transient que representa associação */
	@Transient
	private boolean associado;
	
	/** Transient que representa desligamento de relacionamento */
	@Transient
	private boolean criarSemRelacionamento;
	
	/** Transient que representa pessoa física */
	@Transient
	private PessoaFisica pessoa;
	
	/** Transienta que indica instituição de ensino associada ao autor */
	@Transient
	private InstituicaoEnsino ies;
	
	/** Transient que representa ao documento */
	@Transient
	private String documento;
	
	@Transient
	private boolean pessoaForaPrograma;
	
	@Transient
	private ParticipanteProgramaIes participante;
	
	public void inicializa(){
		producaoLattes = new ProducaoLattes();
		curriculo = new CurriculoLattes();
		autor = new AutorProducao();
		pessoa = new PessoaFisica();
		ies = new InstituicaoEnsino();
	}
	
	public void populaAutor(){
		autor = new AutorProducao();
		autor.getPessoa().setAbreviatura(new NomeAbnt());
		autor.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
		autor.getPessoa().setPais(new Pais());
		
		autor.setNumeroOrdem(numeroOrdem);
		autor.setNumeroOrdemLattes(numeroOrdem);
		autor.getPessoa().setNmPessoa(nome);
		autor.getPessoa().getAbreviatura().setNmAbreviadoAbnt(abreviatura);
		autor.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(identificadorRegistrado);
		autor.getPessoa().setNrCNPQLattes(codigoLattes);
		autor.setIdAutorLattes(numeroOrdem);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProducaoLattes getProducaoLattes() {
		return producaoLattes;
	}

	public void setProducaoLattes(ProducaoLattes producaoLattes) {
		this.producaoLattes = producaoLattes;
	}

	public CurriculoLattes getCurriculo() {
		return curriculo;
	}

	public void setCurriculo(CurriculoLattes curriculo) {
		this.curriculo = curriculo;
	}
	
	public String getNomePessoaSucupira(){
		if(pessoa != null && ValidatorUtil.isNotEmpty(pessoa.getNmPessoa()))
			return pessoa.getNmPessoa();
		else if((pessoa == null || ValidatorUtil.isEmpty(pessoa.getNmPessoa())) && associado)
			return "<i>Pessoa não cadastrada na base do Sucupira</i>";
		else
			return "";
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public int getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(int numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public String getCodigoLattes() {
		return codigoLattes;
	}

	public void setCodigoLattes(String codigoLattes) {
		this.codigoLattes = codigoLattes;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public String getIdentificadorRegistrado() {
		return identificadorRegistrado;
	}

	public void setIdentificadorRegistrado(String identificadorRegistrado) {
		this.identificadorRegistrado = identificadorRegistrado;
	}

	public AutorProducao getAutor() {
		return autor;
	}

	public void setAutor(AutorProducao autor) {
		this.autor = autor;
	}
	
	public String getDescricaoAssociacao(){
		return isAssociado() ? "Associado" : "Não Associado";
	}

	public boolean isAssociado() {
		return associado;
	}

	public void setAssociado(boolean associado) {
		this.associado = associado;
	}

	public boolean isCriarSemRelacionamento() {
		return criarSemRelacionamento;
	}

	public void setCriarSemRelacionamento(boolean criarSemRelacionamento) {
		this.criarSemRelacionamento = criarSemRelacionamento;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getDocumento() {
		return documento;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public boolean isPessoaForaPrograma() {
		return pessoaForaPrograma;
	}

	public void setPessoaForaPrograma(boolean pessoaForaPrograma) {
		this.pessoaForaPrograma = pessoaForaPrograma;
	}

	public ParticipanteProgramaIes getParticipante() {
		return participante;
	}

	public void setParticipante(ParticipanteProgramaIes participante) {
		this.participante = participante;
	}

}