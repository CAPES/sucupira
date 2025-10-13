package br.gov.capes.sucupira.publico.dw.dominio;

@EntidadeRelatorio(nome="UF")
public class DWUf extends DWDObjeto {

	private Long cdRegiao;
	
	private String nomeUf;
	
	private Long idPais;
	
	@CampoRelatorio(nome="UF")
	private String sgUf;

	public Long getCdRegiao() {
		return cdRegiao;
	}

	public void setCdRegiao(Long cdRegiao) {
		this.cdRegiao = cdRegiao;
	}

	public String getNomeUf() {
		return nomeUf;
	}

	public void setNomeUf(String nomeUf) {
		this.nomeUf = nomeUf;
	}

	public Long getIdPais() {
		return idPais;
	}

	public void setIdPais(Long idPais) {
		this.idPais = idPais;
	}

	public String getSgUf() {
		return sgUf;
	}

	public void setSgUf(String sgUf) {
		this.sgUf = sgUf;
	}
	
	@Override
	public Object getChave() {
		return sgUf;
	}
}
