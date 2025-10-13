package br.gov.capes.sucupira.minter_dinter.dominio;

public class PessoaRelatorioGeralProjetoDTO {

	String nome;
	
	String identificador;
	
	String email;
	
	String cdArea;
	
	String telefone;
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getCdArea() {
		return cdArea;
	}

	public void setCdArea(String cdArea) {
		this.cdArea = cdArea;
	}

	public String descricaoTelefone(){
		if (telefone != null)
			return "("+cdArea+") "+telefone;
		
		return "";
	}
	
	@Override
	public String toString() {
		if (nome != null)
			return nome + "("+identificador+")";
		
		return "";
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof PessoaRelatorioGeralProjetoDTO)
			return ((PessoaRelatorioGeralProjetoDTO) obj).nome.equals(this.nome) || ((PessoaRelatorioGeralProjetoDTO) obj).identificador.equals(this.identificador);
		
		return false;
	}
	
}
