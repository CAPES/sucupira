package br.gov.capes.sucupira.publico.dw.dominio;

@EntidadeRelatorio(nome="Região")
public class DwRegiao extends DWDObjeto {
	
	private Long codigoRegiao;
	
	@CampoRelatorio(nome="Região")
	private String nomeRegiao;
	
	private String siglaRegiao;
	

	public Long getCodigoRegiao() {
		return codigoRegiao;
	}

	public void setCodigoRegiao(Long codigoRegiao) {
		this.codigoRegiao = codigoRegiao;
	}

	public String getNomeRegiao() {
		return nomeRegiao;
	}

	public void setNomeRegiao(String nomeRegiao) {
		this.nomeRegiao = nomeRegiao;
	}

	public String getSiglaRegiao() {
		return siglaRegiao;
	}

	public void setSiglaRegiao(String siglaRegiao) {
		this.siglaRegiao = siglaRegiao;
	}

	@Override
	public Object getChave() {
		return codigoRegiao;
	}
	
}
