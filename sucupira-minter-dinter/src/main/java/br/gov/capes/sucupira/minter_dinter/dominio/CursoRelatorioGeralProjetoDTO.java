package br.gov.capes.sucupira.minter_dinter.dominio;

public class CursoRelatorioGeralProjetoDTO {

	String nome;
	
	String codigo;
	
	String nivel;
	
	String conceito;
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getConceito() {
		return conceito;
	}

	public void setConceito(String conceito) {
		this.conceito = conceito;
	}

	public String getConceitoNivel(){
		if (conceito != null)
			return conceito + " ("+nivel+")";
		
		return "";
	}
	
	@Override
	public String toString() {
		if (nome != null)
			return nome + " ("+nivel+")";
		
		return "";
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof CursoRelatorioGeralProjetoDTO)
			return ((CursoRelatorioGeralProjetoDTO) obj).codigo.equals(this.codigo);
			
		return false;
	}
	
}
