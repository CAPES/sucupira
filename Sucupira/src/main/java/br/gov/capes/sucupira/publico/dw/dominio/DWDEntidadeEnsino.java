package br.gov.capes.sucupira.publico.dw.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

@EntidadeRelatorio(nome="Instituição de Ensino")
public class DWDEntidadeEnsino extends DWDObjeto {

	private long id;
	
	@CampoRelatorio(nome="Nome da Ies",ordem=0)
	private String nome;
	
	private String codigoCapes;
	
	@CampoRelatorio(nome="Sigla da Ies",ordem=1)
	private String sigla;
	
	@CampoRelatorio(nome="UF",ordem=2)
	private String sgUf;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCodigoCapes() {
		return codigoCapes;
	}

	public void setCodigoCapes(String codigoCapes) {
		this.codigoCapes = codigoCapes;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getSgUf() {
		return sgUf;
	}

	public void setSgUf(String sgUf) {
		this.sgUf = sgUf;
	}
	
	public String getNomeSigla(){
		String nomeSigla = "";
		if(!isEmpty(getNome()))
			nomeSigla += getNome();
		if(!isEmpty(getSigla()))
			nomeSigla += " ("+getSigla()+")";
		return nomeSigla;
	}

	@Override
	public Object getChave() {
		return id;
	}
	
}
