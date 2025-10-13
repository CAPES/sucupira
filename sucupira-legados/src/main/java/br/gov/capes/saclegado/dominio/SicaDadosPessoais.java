package br.gov.capes.saclegado.dominio;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 * Entidade referente aos dados pessoais da bolsa de produtividade e pesquisa CNPq
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="sica_dados_pessoais", schema="sac_legado")
public class SicaDadosPessoais implements Serializable {

	@Id
	@Column(name="IDENTIFICADOR")
	private long identificador;
	
	@Column(name="DOCUMENTO")
	private String documento;
	
	@Column(name="PASSAPORTE")
	private String passaporte;
	
	@Column(name="DATANASCIMENTO")
	private Date dataNascimento;
	
	@Column(name="NACIONALIDADE")
	private String nacionalidade;
	
	@Column(name="PAISNASCIMENTO")
	private String paisNascimento;
	
	@Column(name="AGENCIA")
	private String agencia;
	
	@Column(name="NOME")
	private String nome;
	
	@Column(name="IDLATTES")
	private String idLattes;
	
	@Column(name="DATAATUALIZACAO")
	private String dataAtualizacao;
	
	@Column(name="SIGLAUFENDERECO")
	private String siglaUfEndereco;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="sicaDadosPessoais")
	private List<SicaBolsa> bolsas;

	public SicaDadosPessoais(){
		
	}
	
	public SicaDadosPessoais(long identificador){
		this.identificador = identificador;
	}
	
	public String getDocumento() {
		return documento;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public String getPassaporte() {
		return passaporte;
	}

	public void setPassaporte(String passaporte) {
		this.passaporte = passaporte;
	}

	public Date getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(Date dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public String getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
	}

	public String getPaisNascimento() {
		return paisNascimento;
	}

	public void setPaisNascimento(String paisNascimento) {
		this.paisNascimento = paisNascimento;
	}

	public String getAgencia() {
		return agencia;
	}

	public void setAgencia(String agencia) {
		this.agencia = agencia;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getIdLattes() {
		return idLattes;
	}

	public void setIdLattes(String idLattes) {
		this.idLattes = idLattes;
	}

	public String getDataAtualizacao() {
		return dataAtualizacao;
	}

	public void setDataAtualizacao(String dataAtualizacao) {
		this.dataAtualizacao = dataAtualizacao;
	}

	public String getSiglaUfEndereco() {
		return siglaUfEndereco;
	}

	public void setSiglaUfEndereco(String siglaUfEndereco) {
		this.siglaUfEndereco = siglaUfEndereco;
	}

	public List<SicaBolsa> getBolsas() {
		return bolsas;
	}

	public void setBolsas(List<SicaBolsa> bolsas) {
		this.bolsas = bolsas;
	}

	public long getIdentificador() {
		return identificador;
	}

	public void setIdentificador(long identificador) {
		this.identificador = identificador;
	}
	
}
