package br.gov.capes.corporativo_pre.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Indica o endereço físico de pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="endereco_fisico",schema="corporativo_pre")
public class EnderecoFisicoPre implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_endereco_fisico", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_endereco_fisico")
	private long id;
	
	/** Representa a pessoa associada ao endereço */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Indica o tipo de finalidade do endereço */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipoFinalidadeEndereco;
	
	/** Representa o logradouro */
	@Column(name="ds_logradouro")
	private String dsLogradouro;
	
	/** Indica o número do endereço */
	@Column(name="ds_numero_endereco")
	private String dsNumeroEndereco;
	
	/** Indica o complemento do endereço */
	@Column(name="ds_complemento")
	private String dsComplemento;
	
	/** Indica o nome do bairro */
	@Column(name="nm_bairro")
	private String nmBairro;
	
	/** Indica o número do CEP */
	@Column(name="nr_cep",columnDefinition="char")
	private String nrCep;
	
	/** Indica o município */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_municipio")
	private Municipio municipio;
	
	/** Indica o país */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	/** Indica o nome da cidade no exterior */
	@Column(name="nm_cidade_exterior")
	private String nmCidadeExterior;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Indica a finalidade do endereço */
	@Column(name="in_principal_finalidade",columnDefinition="char")
	private Character inPrincipalFinalidade;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		pessoa = new PessoaPre();
		tipoFinalidadeEndereco = new TipoFinalidadeEndereco();
		municipio = new Municipio();
		municipio.setUf(new Uf());
		pais = new Pais();
	}
	
	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;		
	}

	public PessoaPre getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaPre pessoa) {
		this.pessoa = pessoa;
	}

	public TipoFinalidadeEndereco getTipoFinalidadeEndereco() {
		return tipoFinalidadeEndereco;
	}

	public void setTipoFinalidadeEndereco(TipoFinalidadeEndereco tipoFinalidadeEndereco) {
		this.tipoFinalidadeEndereco = tipoFinalidadeEndereco;
	}

	public String getDsLogradouro() {
		return dsLogradouro;
	}

	public void setDsLogradouro(String dsLogradouro) {
		this.dsLogradouro = dsLogradouro;
	}

	public String getDsNumeroEndereco() {
		return dsNumeroEndereco;
	}

	public void setDsNumeroEndereco(String dsNumeroEndereco) {
		this.dsNumeroEndereco = dsNumeroEndereco;
	}

	public String getDsComplemento() {
		return dsComplemento;
	}

	public void setDsComplemento(String dsComplemento) {
		this.dsComplemento = dsComplemento;
	}

	public String getNmBairro() {
		return nmBairro;
	}

	public void setNmBairro(String nmBairro) {
		this.nmBairro = nmBairro;
	}

	public String getNrCep() {
		return nrCep;
	}
	
	/**
	 * Responsável por recuperar o número do CEP de forma formatada
	 * 
	 * @return
	 */
	
	public String getNrCepFormatado() {
		if(nrCep != null && nrCep.length() == 8){
			StringBuilder cep = new StringBuilder(nrCep);  
			cep.insert(nrCep.length() - 3, "-");
			
			return cep.toString();
		}
		
		return nrCep;
	}

	public void setNrCep(String nrCep) {
		this.nrCep = nrCep;
	}

	public Municipio getMunicipio() {
		return municipio;
	}

	public void setMunicipio(Municipio municipio) {
		this.municipio = municipio;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public String getNmCidadeExterior() {
		return nmCidadeExterior;
	}

	public void setNmCidadeExterior(String nmCidadeExterior) {
		this.nmCidadeExterior = nmCidadeExterior;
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

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Character getInPrincipalFinalidade() {
		return inPrincipalFinalidade;
	}

	public void setInPrincipalFinalidade(Character inPrincipalFinalidade) {
		this.inPrincipalFinalidade = inPrincipalFinalidade;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof EnderecoFisicoPre){
			if(this.getId() != 0)
				return ((EnderecoFisicoPre)obj).getId() == this.getId();
		}
		return false;
	}
	
}
