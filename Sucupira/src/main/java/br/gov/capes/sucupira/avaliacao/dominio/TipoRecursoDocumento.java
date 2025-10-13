package br.gov.capes.sucupira.avaliacao.dominio;

public enum TipoRecursoDocumento {
	
	OFICIO(1,"Ofício - Solicitação de Revisão de Nota"),
	PARECER_ADMISSIBILIDADE(2,"Parecer sobre admissibilidade"),
	DESPACHO_DECISORIO(3, "Despacho Decisório"),
	PARECER_LEGALIDADE(4, "Parecer sobre legalidade"),
	PARECER_FINAL_MERITO(5, "Parecer final do mérito"),
	TODOS_DOCUMENTOS(6, "Todos os documentos do processo"),
	PARECER_COMISSAO_ASSESSORA(8, "Parecer da Comissão Assessora"),
	SOLICITACAO_RECURSO(9, "Solicitação de Recurso"),
	OUTROS(7, "Outros");
	
	private int id;
	private String nome;
	
	private TipoRecursoDocumento() {
	}
	
	private TipoRecursoDocumento(int id, String nome) {
		this.id = id;
		this.nome = nome;
	}
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	
	@Override
	public String toString() {
		return nome;
	}
	
	public static TipoRecursoDocumento getTipoRecursoDocumento(int id) {
		if (id == OFICIO.getId())
			return OFICIO;
		else if (id == PARECER_ADMISSIBILIDADE.getId())
			return PARECER_ADMISSIBILIDADE;
		else if (id == PARECER_COMISSAO_ASSESSORA.getId())
			return PARECER_COMISSAO_ASSESSORA;
		else if (id == PARECER_LEGALIDADE.getId())
			return PARECER_LEGALIDADE;
		else if (id == PARECER_FINAL_MERITO.getId())
			return PARECER_FINAL_MERITO;
		else if (id == TODOS_DOCUMENTOS.getId())
			return TODOS_DOCUMENTOS;
		else if (id == DESPACHO_DECISORIO.getId())
			return DESPACHO_DECISORIO;
		else if (id == SOLICITACAO_RECURSO.getId())
			return SOLICITACAO_RECURSO;
		else if (id == OUTROS.getId())
			return OUTROS;
		return null;
	}
	
	public static TipoRecursoDocumento getTipoRecursoDocumento(String nome) {
		if (nome.equals(OFICIO.getNome()))
			return OFICIO;
		else if (nome.equals(PARECER_ADMISSIBILIDADE.getNome()))
			return PARECER_ADMISSIBILIDADE;
		else if (nome.equals(PARECER_COMISSAO_ASSESSORA.getNome()))
			return PARECER_COMISSAO_ASSESSORA;
		else if (nome.equals(PARECER_LEGALIDADE.getNome()))
			return PARECER_LEGALIDADE;
		else if (nome.equals(PARECER_FINAL_MERITO.getNome()))
			return PARECER_FINAL_MERITO;
		else if (nome.equals(TODOS_DOCUMENTOS.getNome()))
			return TODOS_DOCUMENTOS;
		else if (nome.equals(DESPACHO_DECISORIO.getNome()))
			return DESPACHO_DECISORIO;
		else if (nome.equals(SOLICITACAO_RECURSO.getNome()))
			return SOLICITACAO_RECURSO;
		else if (nome.equals(OUTROS.getNome()))
			return OUTROS;
		return null;
	}
}