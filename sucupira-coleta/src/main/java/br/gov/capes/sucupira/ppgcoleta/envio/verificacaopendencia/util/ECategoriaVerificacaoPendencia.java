package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaDiscente;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaDisciplina;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaDocente;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaEgresso;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaFinanciador;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaLinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaPosDoc;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaProducaoIntelectual;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaPrograma;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaProjetoPesquisa;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaProposta;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaTrabalhoConclusao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendenciaTurma;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.IExecutorVerificacaoPendencia;

/**
 * Enum que representa todas as categorias usadas na verificação de pendências 
 * 
 * @author Jusabe Samuel
 */
public enum ECategoriaVerificacaoPendencia {

	PROGRAMA(1, "Programa", ExecutorVerificacaoPendenciaPrograma.class),
	INSTITUICAOENSINO(2, "Instituição de Ensino", ExecutorVerificacaoPendenciaInstituicaoEnsino.class),
	PROPOSTA(3, "Proposta", ExecutorVerificacaoPendenciaProposta.class),
	LINHAPESQUISA(4, "Linha de Pesquisa", ExecutorVerificacaoPendenciaLinhaPesquisa.class),
	DOCENTE(5, "Docente", ExecutorVerificacaoPendenciaDocente.class),
	DISCENTE(6, "Discente", ExecutorVerificacaoPendenciaDiscente.class),
	PARTICIPANTEEXTERNO(7, "Participante Externo", ExecutorVerificacaoPendenciaParticipanteExterno.class),
	FINANCIADOR(8, "Financiador", ExecutorVerificacaoPendenciaFinanciador.class),
	PROJETOPESQUISA(9, "Projeto de Pesquisa", ExecutorVerificacaoPendenciaProjetoPesquisa.class),
	DISCIPLINA(10, "Disciplina", ExecutorVerificacaoPendenciaDisciplina.class),
	TURMA(11, "Turma", ExecutorVerificacaoPendenciaTurma.class),
	TRABALHOCONCLUSAO(12, "Trabalho de Conclusão", ExecutorVerificacaoPendenciaTrabalhoConclusao.class),
	PRODUCAOINTELECTUAL(13, "Produção Intelectual", ExecutorVerificacaoPendenciaProducaoIntelectual.class),
	//Tarefa #32339  PRODUCAORELEVANTE(14, "Produção Mais Relevante", ExecutorVerificacaoPendenciaProducaoRelevante.class),
	POSDOC(15, "Pós-Doc", ExecutorVerificacaoPendenciaPosDoc.class),
	MINTERDINTER(16, "Minter Dinter", ExecutorVerificacaoPendenciaMinterDinter.class),
    EGRESSO(17, "Egresso", ExecutorVerificacaoPendenciaEgresso.class);
	
	private final long id;
	
	private final String nome;
	
	private final Class<? extends IExecutorVerificacaoPendencia> executor;
	
	private ECategoriaVerificacaoPendencia(long id, String nome, Class<? extends IExecutorVerificacaoPendencia> executor){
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

	public Class<? extends IExecutorVerificacaoPendencia> getExecutor() {
		return executor;
	}

}
