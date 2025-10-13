package br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem;

import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;

/**
 * Enumeração responsável por conter as mensagens de negócio dos casos de uso relacionados a {@link SolicitacaoProgramaMinterDinter}
 * @author taekob
 *
 */
public enum MensagemNegocioSolicitacaoMinterDinter {

	/* Cadastro da Solicitação */
	
	/**
	 * Dados Obrigatórios não preenchidos.
	 */
	MSG001("Dados obrigatórios não preenchidos."),
	/**
	 * O tipo de projeto %s não é compatível com a modalidade %s.
	 */
	MSG002("O tipo de projeto %s não é compatível com a modalidade %s."),
	/**
	 * Apenas o coordenador do programa pode solicitar um Minter/Dinter/Turma Fora de Sede.
	 */
	MSG003("Apenas o coordenador principal do programa pode solicitar um projeto de cooperação entre instituições."),
	/**
	 * Apenas docentes permanentes poderão ser indicados como coordenador de projeto Minter/Dinter/Turma Fora de Sede.
	 */
	MSG004("Apenas docentes permanentes poderão ser indicados como coordenador de rojeto de cooperação entre instituições."),
	/**
	 * A data de início do projeto deve ser posterior a data da solicitação.
	 */
	MSG005("A data de início do projeto deve ser posterior a data da solicitação."),
	/**
	 * Para solicitar um projeto do tipo %s o curso de %s necessita ter nota igual ou superior a %d.
	 */
	MSG006("Para solicitar um projeto do tipo %s o curso de %s necessita ter nota igual ou superior a %d."),
	/**
	 * Para solicitar um projeto do tipo %s o programa necessita ter um curso de nível %s com nota igual ou superior a %d.
	 */
	MSG007("Para solicitar um projeto do tipo %s o programa necessita ter um curso de nível %s com nota igual ou superior a %d."),
	/**
	 * Não é possível solicitar um projeto do tipo %s, pois, o programa apresenta um projeto vigente de mesmo tipo.
	 */
	MSG008("Não é possível solicitar um projeto do tipo %s, pois, o programa apresenta um projeto vigente de mesmo tipo."),
	/**
	 * Não é possível solicitar um projeto do tipo %s, pois, o programa já possui uma solicitação de mesmo tipo em andamento.
	 */
	MSG009("Não é possível fazer outra solicitação do tipo %s, pois o programa já possui dois projetos do mesmo nível em andamento."),
	/**
	 * Não é possível anexar o arquivo. Extensão inválida.
	 */
	MSG010("Não é possível anexar o arquivo. Extensão inválida."),
	/**
	 * Não é possível enviar um arquivo cujo tamanho seja superior a %d MB.
	 */
	MSG011("Não é possível enviar um arquivo cujo tamanho seja superior a %d MB."),
	/**
	 *  É necessário informar um arquivo para enviar.
	 */
	MSG012("É necessário informar um arquivo para enviar."),
	/**
	 * Poderão ser anexados arquivos com extensão %s com tamanho máximo de %d MB.
	 */
	MSG013("Poderão ser anexados arquivos com extensão %s com tamanho máximo de %d MB."),
	/**
	 * Para projetos do tipo %s a instituição receptora deve ser estrangeira.
	 */
	MSG014("Para projetos do tipo %s a instituição receptora deve ser estrangeira."),
	/**
	 * Para projetos do tipo %s a instituição receptora deve ser nacional.
	 */
	MSG015("Para projetos do tipo %s a instituição receptora deve ser nacional."),
	/**
	 * A solicitação não está na situação '%s'
	 */
	MSG016("A solicitação não está na situação '%s'."),
	/**
	 * A data de início do projeto deve ser posterior a data de envio da solicitação.
	 */
	MSG017("A data de início do projeto deve ser posterior a data de envio da solicitação."),
	/**
	 * O tipo de projeto e a instituição de ensino receptora não podem ser alteradas.
	 */
	MSG018("O tipo de projeto não pode ser alterado."),
	/**
	 * Apenas o pró-reitor da instituição de ensino pode autorizar/retornar/recusar um Minter/Dinter/Turma Fora de Sede.
	 */
	MSG019("Apenas o pró-reitor da instituição de ensino pode autorizar/retornar/recusar um Projeto de Cooperação entre Instituições."),
	/**
	 * Apenas o gestor DAV pode homologar/retornar/recusar um Minter/Dinter/Turma Fora de Sede.
	 */
	MSG020("Apenas o gestor DAV pode homologar/retornar/recusar um Projeto de Cooperação entre Instituições."),
	/**
	 * A solicitação de Minter/Dinter/Turma Fora de Sede não apresenta a situação adequada para executar a operação.
	 */
	MSG021("A solicitação de Projeto de Cooperação entre Instituições não apresenta a situação adequada para realizar a operação."),
	/**
	 * Não é possível solicitar um projeto do tipo %s, pois o programa já possui uma solicitação do tipo %s em andamento
	 */
	MSG022("Não é possível fazer outra solicitação do tipo %s, pois o programa já possui dois projetos do mesmo nível em andamento."),
	
	MSG023("É necessário anexar os documentos obrigatórios."),

	//MSG024("Não é possível fazer outra solicitação do tipo %s, pois o programa já possui um projeto do mesmo nível em andamento."),
	MSG024("Não é possível fazer outra solicitação do tipo %s, pois o programa não possui nota minima exigida."),
	
	MSG025("A data de início do projeto deve ser posterior a data da homologação.");
	
	private String mensagem;
	
	private MensagemNegocioSolicitacaoMinterDinter(String mensagem) {
		this.mensagem = mensagem;
	}
	
	public String getMensagem() {
		return mensagem;
	}
}
