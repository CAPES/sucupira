package br.gov.capes.sucupira.minter_dinter.dominio;

public class InstituicaoRelatorioGeralProjetoDTO {
	
	String nome;
	
	String sigla;
	
	String municipio;
	
	String uf;
	
	String regiao;
	
	String pais;
	
	PessoaRelatorioGeralProjetoDTO proReitor;
	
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

	public String getMunicipio() {
		return municipio;
	}

	public void setMunicipio(String municipio) {
		this.municipio = municipio;
	}

	public String getUf() {
		return uf;
	}

	public void setUf(String uf) {
		this.uf = uf;
	}

	public String getRegiao() {
		return regiao;
	}

	public void setRegiao(String regiao) {
		this.regiao = regiao;
	}

	public String getPais() {
		return pais;
	}

	public void setPais(String pais) {
		this.pais = pais;
	}

	public PessoaRelatorioGeralProjetoDTO getProReitor() {
		return proReitor;
	}

	public void setProReitor(PessoaRelatorioGeralProjetoDTO proReitor) {
		this.proReitor = proReitor;
	}

	@Override
	public String toString() {
		if (nome != null)
			return nome + " ("+sigla+")";
		
		return "";
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof InstituicaoRelatorioGeralProjetoDTO)
			return ((InstituicaoRelatorioGeralProjetoDTO) obj).nome.equals(this.nome) && ((InstituicaoRelatorioGeralProjetoDTO) obj).sigla.equals(this.sigla);
		
		return false;
	}
	
}
