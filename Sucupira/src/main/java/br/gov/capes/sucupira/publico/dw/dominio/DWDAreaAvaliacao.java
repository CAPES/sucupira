package br.gov.capes.sucupira.publico.dw.dominio;

@EntidadeRelatorio(nome="Área de Avaliação")
public class DWDAreaAvaliacao extends DWDObjeto{
	
	private long id;
	
	@CampoRelatorio(nome="Nome")
	private String nome;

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

	@Override
	public Object getChave() {
		return id;
	}

}
