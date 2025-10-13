package br.gov.capes.sucupira.classificacao_producao.dto;

public class DocenteProducaoDto {
	
	private boolean checked;
	
	private Long idIndicacaoDestaqueDocente;
	
	private Long idAddDocente;
	
	private String nomeAutor;
	
	private String categoria;
	
	private boolean orientadorPrincipal;

	public boolean isChecked() {
		return checked;
	}

	public void setChecked(boolean checked) {
		this.checked = checked;
	}

	public Long getIdIndicacaoDestaqueDocente() {
		return idIndicacaoDestaqueDocente;
	}

	public void setIdIndicacaoDestaqueDocente(Long idIndicacaoDestaqueDocente) {
		this.idIndicacaoDestaqueDocente = idIndicacaoDestaqueDocente;
	}

	public Long getIdAddDocente() {
		return idAddDocente;
	}

	public void setIdAddDocente(Long idAddDocente) {
		this.idAddDocente = idAddDocente;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public boolean isOrientadorPrincipal() {
		return orientadorPrincipal;
	}

	public void setOrientadorPrincipal(boolean orientadorPrincipal) {
		this.orientadorPrincipal = orientadorPrincipal;
	}


}
