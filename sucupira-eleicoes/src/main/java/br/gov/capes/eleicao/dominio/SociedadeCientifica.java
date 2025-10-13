package br.gov.capes.eleicao.dominio;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

public class SociedadeCientifica implements PersistDB {

	private long id;
	private String cnpj;
	private String nome;
	private String sigla;
	private int numSociosAlunos;
	private int numSociosDocentesOutros;
	private String endereco;
	private String bairro;
	private String cidade;
	private String telefone;
	private String email;
	private String url;
	private AreaAvaliacao areaAvaliacao;

	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getCnpj() {
		return cnpj;
	}
	public void setCnpj(String cnpj) {
		this.cnpj = cnpj;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getSigla() {
		return sigla;
	}
	public void setSigla(String sigla) {
		this.sigla = sigla;
	}
	public int getNumSociosAlunos() {
		return numSociosAlunos;
	}
	public void setNumSociosAlunos(int numSociosAlunos) {
		this.numSociosAlunos = numSociosAlunos;
	}
	public int getNumSociosDocentesOutros() {
		return numSociosDocentesOutros;
	}
	public void setNumSociosDocentesOutros(int numSociosDocentesOutros) {
		this.numSociosDocentesOutros = numSociosDocentesOutros;
	}
	public String getEndereco() {
		return endereco;
	}
	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}
	public String getBairro() {
		return bairro;
	}
	public void setBairro(String bairro) {
		this.bairro = bairro;
	}
	public String getCidade() {
		return cidade;
	}
	public void setCidade(String cidade) {
		this.cidade = cidade;
	}
	public String getTelefone() {
		return telefone;
	}
	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}
	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
}
