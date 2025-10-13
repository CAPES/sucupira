package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.FinalidadeEndereco;

/**
 * Esta entidade tem a finalidade de armazenar endereço de Pessoa Física ou Pessoa Jurídica
 * 
 * @author Igor Linnik
 * @author Mário Melo
 *
 */
@Entity
@Table(name="endereco_fisico",schema="corporativo")
@Immutable
public class EnderecoFisico implements DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.EnderecoFisico>{

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_endereco_fisico", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_endereco_fisico")
	private long id;
	
	/** Representa a pessoa */
	@ManyToOne
	@JoinColumn(name="id_pessoa",updatable=false)
	private Pessoa pessoa;
	
	/** Tipo de finalidade do endereço */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipoFinalidadeEndereco;
	
	/** Logradouro */
	@Column(name="ds_logradouro")
	private String dsLogradouro;
	
	/** Número do endereço */
	@Column(name="ds_numero_endereco")
	private String dsNumeroEndereco;
	
	/** Complemento */
	@Column(name="ds_complemento")
	private String dsComplemento;
	
	/** Nome do bairro */
	@Column(name="nm_bairro")
	private String nmBairro;
	
	/** Número do CEP */
	@Column(name="nr_cep")
	private String nrCep;
	
	/** Município */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_municipio")
	private Municipio municipio;
	
	/** País */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	/** Nome da cidade */
	@Column(name="nm_cidade_exterior")
	private String nmCidadeExterior;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Principal finalidade */
	@Column(name="in_principal_finalidade")
	private Character inPrincipalFinalidade;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		tipoFinalidadeEndereco = new TipoFinalidadeEndereco();
		municipio = new Municipio();
		municipio.setUf(new Uf());
		pais = new Pais();
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;		
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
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
	
	public String getDescricao(){
		if (ValidatorUtil.isNotEmpty(dsLogradouro)){
			return dsLogradouro 
					+ (ValidatorUtil.isEmpty(dsNumeroEndereco) ? "" : ", " + dsNumeroEndereco) 
					+ (ValidatorUtil.isEmpty(nmBairro) ? "" : ". " + nmBairro.concat("."));
		} 
		
		return "";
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
	 * Método que recupera o CEP formatado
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
		if(obj instanceof EnderecoFisico){
			if(this.getId() != 0)
				return ((EnderecoFisico)obj).getId() == this.getId();			
		}
		return false;
	}

	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.EnderecoFisico enderecoDTO) {
		if(enderecoDTO.getDataUltimaAlteracao() != null){
			this.setDhUltimaAlteracao(enderecoDTO.getDataUltimaAlteracao().toDate());
		}
		
		this.setDsComplemento(enderecoDTO.getComplemento());
		this.setDsLogradouro(enderecoDTO.getLogradouro());
		this.setDsNumeroEndereco(enderecoDTO.getNumero());
		this.setDsUsuarioUltimaAlteracao(enderecoDTO.getUsuarioUltimaAlteracao());
		this.setNmBairro(enderecoDTO.getBairro());
		this.setNmCidadeExterior(enderecoDTO.getCidadeExterior());
		
		if(enderecoDTO.getId() != null)
			this.setId(enderecoDTO.getId());
		
		//this.setInPrincipalFinalidade(enderecoDTO.get)
		if(enderecoDTO.getFinalidadePrincipal())
			this.setInPrincipalFinalidade('S');
		else
			this.setInPrincipalFinalidade('N');
		
		this.setMunicipio(new Municipio());
		if(enderecoDTO.getMunicipio() != null)
			this.getMunicipio().dtoToDominio(enderecoDTO.getMunicipio());
		this.setPais(new Pais());
		if(enderecoDTO.getPais() != null)
			this.getPais().dtoToDominio(enderecoDTO.getPais());
		
		this.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco());
		if(enderecoDTO.getFinalidadeEndereco() != null)
			this.getTipoFinalidadeEndereco().dtoToDominio(enderecoDTO.getFinalidadeEndereco());
		this.setNrCep(enderecoDTO.getCep());
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.EnderecoFisico enderecoDTO) {
		enderecoDTO.setBairro(this.getNmBairro());
		enderecoDTO.setCep(this.getNrCep());
		enderecoDTO.setCidadeExterior(this.getNmCidadeExterior());
		enderecoDTO.setComplemento(this.getDsComplemento());
		enderecoDTO.setNumero(this.getDsNumeroEndereco());
		
		if(this.getDhUltimaAlteracao() != null)
			enderecoDTO.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		
		if(this.getTipoFinalidadeEndereco() != null){
			enderecoDTO.setFinalidadeEndereco(new FinalidadeEndereco());
			this.getTipoFinalidadeEndereco().dominioToDto(enderecoDTO.getFinalidadeEndereco());
		}
		
		if(this.getPessoa() != null){
			if(this.getPessoa() instanceof PessoaFisica)
				enderecoDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
			if(this.getPessoa() instanceof PessoaJuridica)
				enderecoDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaJuridica());
			
			enderecoDTO.getPessoa().setId(this.getPessoa().getId());
		}
		
		enderecoDTO.setLogradouro(this.getDsLogradouro());
		if(this.getId() > 0)
			enderecoDTO.setId(this.getId());
		
		if(this.getMunicipio() != null && this.getMunicipio().getId() > 0){
			enderecoDTO.setMunicipio(new br.gov.capes.cadastropessoas.modelo.Municipio());
			this.getMunicipio().dominioToDto(enderecoDTO.getMunicipio());
		}
		
		if(this.getPais() != null){
			enderecoDTO.setPais(new br.gov.capes.cadastropessoas.modelo.Pais());
			this.getPais().paisToPaisDTO(enderecoDTO.getPais());
		}
		
		if (this.getInPrincipalFinalidade() != null && this.getInPrincipalFinalidade() == 'N') 
			enderecoDTO.setFinalidadePrincipal(false);
		else
			enderecoDTO.setFinalidadePrincipal(true);
		enderecoDTO.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
	}
}
