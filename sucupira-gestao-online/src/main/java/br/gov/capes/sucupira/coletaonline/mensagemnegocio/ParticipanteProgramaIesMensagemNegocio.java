package br.gov.capes.sucupira.coletaonline.mensagemnegocio;

import br.gov.capes.arq.mensagem.MensagensArquitetura;

public enum ParticipanteProgramaIesMensagemNegocio {

	DADOS_OBRIGATORIOS("Dados obrigatórios não preenchidos."),
	DADOS_OBRIGATORIOS_PESSOA("Dados obrigatórios da pessoa não foram preenchidos."),
	DADOS_OBRIGATORIOS_PARTICIPACAO("Dados obrigatórios da participação não foram preenchidos."),
	DADOS_OBRIGATORIOS_TITULO_PESSOA("Dados obrigatórios do título da pessoa não foram preenchidos."),
	DATA_TITULACAO_POSTERIOR_ANO_ATUAL("O ano da titulação deve ser menor ou igual ao ano atual."),
	DATA_TITULACAO_ANTERIOR_NASCIMENTO("O ano da titulação deve ser posterior à data de nascimento."),
	ORDEM_TEMPORAL_PARTICIPACAO_DESOBEDECIDA("As datas das participações devem obedecer a ordem temporal (início da participação anterior ao fim)."),
	EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO("Não pode haver período concomitante para um mesmo tipo de participação."),
	EXISTE_IDENTIFICADOR_REGISTRADO("Já existe um %s de número %s para o país %s."),
	PARTICIPANTE_BRASILEIRO_SEM_CPF("Não é possível cadastrar o participante com nacionalidade brasileira e tipo de documento passaporte."),
	CPF_INVALIDO("O CPF informado é inválido."),
	ORCID_INVALIDO("O ORCid informado é inválido."),
	DATA_NASCIMENTO_MENOR_18_ANOS("A data de nascimento deve ser no mínimo dezoito anos em relação à data atual."),
	ABREVIATURA_PRINCIPAL("É necessário indicar uma abreviatura como principal."),
	PARTICIPACAO_PROGRAMA_IES("Para que seja possível cadastrar o participante externo é " +
			"necessário que sua data de vínculo com o programa seja maior ou igual a " +
			"data da associação da instituição de ensino com o programa (%s)."),
	PARTICIPACAO_PROGRAMA("Para que seja possível cadastrar o participante externo é " +
			"necessário que sua data de vínculo com o programa seja maior ou igual a " +
			"data de início do programa (%s)."),
	EXISTE_PARTICIPACAO_ATIVO_PROGRAMA("Não é possível cadastrar o participante externo, pois ele " +
			"já possui associação com o programa na IES '%s'."),
	EXISTE_PARTICIPACAO_INATIVO_PROGRAMA("Não é possível cadastrar o participante externo no programa, " +
			"pois essa pessoa já possui um cadastro finalizado como participante externo no ano " +
			"de %s, no programa."),
	EXISTE_PARTICIPACAO_PROGRAMA_REDE("Não é possível cadastrar o participante externo no programa, " +
			"pois essa pessoa já possui um cadastro ativo/finalizado na IES '%s' " +
			"como participante externo no ano %s."),
	EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA("Não é possível realizar o cadastro, pois essa pessoa já está " +
			"cadastrada como docente no programa."),
	EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA_REDE("Não é possível realizar o cadastro, pois essa pessoa " +
			"já está cadastrada na IES '%s' como docente no programa."),
	EXISTE_CONCOMITANCIA_DISCENCIA_PROGRAMA("Não é possível realizar o cadastro, pois essa pessoa já está " +
			"cadastrada como discente no programa."),
	EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA("Não é possível realizar o cadastro, pois essa pessoa já está " +
			"cadastrada como Pós-Doc no programa."),
	VINCULAR_EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA("Não é possível realizar um novo vínculo, pois essa pessoa já está " +
			"cadastrada como docente no programa."),
	VINCULAR_EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA_REDE("Não é possível realizar um novo vínculo, pois essa pessoa " +
			"já está cadastrada na IES '%s' como docente no programa."),
	VINCULAR_EXISTE_CONCOMITANCIA_DISCENCIA_PROGRAMA("Não é possível realizar um novo vínculo, pois essa pessoa já está " +
			"cadastrada como discente no programa."),
	VINCULAR_EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA("Não é possível realizar um novo vínculo, pois essa pessoa já está " +
			"cadastrada como Pós-Doc no programa."),
	NAO_POSSIVEL_IDENTIFICAR("Não foi possivel identificar o participante."),
	ASSOCIACAO_AUTOR_PRODUCAO_REMOCAO("O participante externo não pôde ser removido, pois possui referência " +
			"com alguma produção intelectual no ano atual ou em outros anos."),
	ASSOCIACAO_AVALIADOR_BANCA_REMOCAO("O participante externo não pôde ser removido, pois possui referência(s) " +
			"com banca(s) de trabalho de conclusão no ano atual ou em outros anos."),
	ASSOCIACAO_MEMBRO_PROJETO_REMOCAO("O participante externo não pôde ser removido, pois possui referência(s) " +
			"com projeto(s) de pesquisa no ano atual ou em outros anos."),
	ASSOCIACAO_DOCENCIA_TURMA_REMOCAO("O participante externo não pôde ser removido, pois possui referência(s) " +
			"com turma(s) no programa no ano atual ou em outros anos."),
	ASSOCIACAO_ORIENTACAO_REMOCAO("O participante externo não pôde ser removido, pois possui referência(s) " +
			"com orientação(ões) no programa no ano atual ou em outros anos."),
	VINCULO_EM_ANDAMENTO("O participante já possui vinculo em andamento com o programa."),
	DATA_INVALIDA_DESVINCULACAO("Data da desvinculação não preenchida ou em formato inválido."),
	DATA_DESVINCULACAO_POSTERIOR_ATUAL(String.format(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, "Data da Desvinculação")),
	PARTICIPANTE_SEM_PARTICIPACAO_VINCULACAO_DESVINCULACAO("É preciso que haja pelo menos um tipo de participação associado ao participante externo."),
	DATA_DESVINCULACAO_ANTERIOR_INICIO_PARTICIPACAO("A participação '%s' tem inicio posterior a data da desvinculação."),
	ASSOCIACAO_AUTOR_PRODUCAO_DESVICULACAO("O participante externo não pôde ser desvinculado na data informada, " +
			"pois ele possui referência(s) em alguma produção intelectual com data posterior à informada."),
	ASSOCIACAO_AVALIADOR_BANCA_DESVINCULACAO("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) " +
			"em banca(s) de trabalho de conclusão com data posterior à informada."),
	ASSOCIACAO_MEMBRO_PROJETO_DESVINCULACAO("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) " +
			"em projeto(s) de pesquisa com data posterior à informada."),
	ASSOCIACAO_DOCENCIA_TURMA_DESVINCULACAO("O Participante externo não pode ser desvinculado pois possui vínculo em turmas de ano posterior ao ano da desvinculação."),
	ASSOCIACAO_ORIENTACAO_DESVINCULACAO("O participante externo não pôde ser desvinculado, pois ele possui referência(s) " +
			"em coorientação(ões) com data posterior à informada."),
	PARTICIPACAO_FORA_DATA_REFERENCIAS("O participante externo não pode ser desvinculado na data informada pois os períodos de participação cadastrados não abrangem " +
			"sua atuação em %s de %s. Todas as referências do participante externo devem estar compreendidas em pelo menos um dos períodos de participação cadastrados. " + 
			"Verifique-a(s) na opção gerenciar referências.");
	
	private String mensagem;
	
	private ParticipanteProgramaIesMensagemNegocio(String mensagem) {
		this.mensagem = mensagem;
	}
	
	public String getMensagem() {
		return mensagem;
	}
}
