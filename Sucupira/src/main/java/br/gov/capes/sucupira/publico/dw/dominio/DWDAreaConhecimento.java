package br.gov.capes.sucupira.publico.dw.dominio;

@EntidadeRelatorio(nome="Área de Conhecimento")
public class DWDAreaConhecimento extends DWDObjeto{
	
	private long id;
	
	private String cdArea;
	
	@CampoRelatorio(nome="Nome",ordem=0)
	private String nome;

	private long idAreaAvaliacao;
	
	@CampoRelatorio(nome="Área de Avaliação",ordem=1)
	private String nomeAreaAvaliacao;
	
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

	public String getCdArea() {
		return cdArea;
	}

	public void setCdArea(String cdArea) {
		this.cdArea = cdArea;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}

	@Override
	public Object getChave() {
		return cdArea;
	}

}
