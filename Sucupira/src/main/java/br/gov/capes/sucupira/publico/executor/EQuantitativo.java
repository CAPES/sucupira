package br.gov.capes.sucupira.publico.executor;

public enum EQuantitativo {

	DADOSPROGRAMA(1, "DadosPrograma", ExecutorDadosPrograma.class),
	DISCENTE(2, "Discentes", ExecutorDiscentes.class),
	DISCIPLINA(3, "Disciplina", ExecutorDisciplinas.class),
	DOCENTE(4, "Docente", ExecutorDocentes.class),
	EGRESSO(5, "Docente", ExecutorEgressos.class),
	FINANCIADOR(6, "Financiador", ExecutorFinanciador.class),
	LINHAPESQUISA(7, "LinhaPesquisa", ExecutorLinhaPesquisa.class),
	PARTICIPANTEEXTERNO(8, "ParticipanteExterno", ExecutorParticipanteExterno.class),
	POSDOC(9, "Pós-Doc", ExecutorPosDoc.class),
	PRODUCAOINTELECTUAL(10, "ProducaoIntelectual", ExecutorProducaoIntelectual.class),
	PROJETOPESQUISA(11, "ProjetoPesquisa", ExecutorProjetoPesquisa.class),
	TRABALHOCONCLUSAO(12, "TrabalhoConclusao", ExecutorTrabalhoConclusao.class),
	TURMA(13, "Turma", ExecutorTurma.class);
	
	private final long id;
	
	private final String nome;
	
	private final Class<? extends ExecutorQuantitativo> executor;
	
	private EQuantitativo(long id, String nome, Class<? extends ExecutorQuantitativo> executor) {
		this.id = id;
		this.nome = nome;
		this.executor = executor;
	}

	public long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public Class<? extends ExecutorQuantitativo> getExecutor() {
		return executor;
	}
}