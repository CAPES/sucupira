package br.gov.capes.arq.mensagem;

/**
 * Armazena as mensagens parametrizadas da arquitetura
 * 
 * @author Thalisson Muriel
 *
 */
public class MensagensArquitetura {

	public final static String ATIVADO_COM_SUCESSO = "%s foi ativado(a) com sucesso.";
	
	public final static String ADICIONADO_COM_SUCESSO = "%s foi adicionado(a) com sucesso.";
	
	public final static String DESATIVADO_COM_SUCESSO = "%s foi desativado(a) com sucesso.";
	
	public final static String CAMPO_JA_INFORMADO = "%s informado(a) já existe no sistema.";
	
	public final static String CAMPO_OBRIGATORIO = "%s: Campo de preenchimento obrigatório.";
	
	public final static String CAMPO_INVALIDO = "O campo \"%s\" é inválido.";
	
	public final static String CAMPO_MAIOR_IGUAL_ZERO = "%s: O campo deve ser maior ou igual a zero.";
	
	public final static String CAMPO_MAIOR_ZERO = "%s: O campo deve ser maior que zero.";
	
	public final static String CAMPO_FILTRO_BUSCA = "%s: Campo selecionado deve ser de preenchimento obrigatório.";
	
	public final static String CADASTRADO_COM_SUCESSO = "%s foi cadastrado(a) com sucesso.";
	
	public final static String ALTERADO_COM_SUCESSO = "%s foi alterado(a) com sucesso.";
	
	public final static String REMOVIDO_COM_SUCESSO = "%s foi removido(a) com sucesso.";
	
	public final static String BUSCA_SEM_RESULTADOS = "Não existem dados cadastrados para a pesquisa realizada.";
	
	public final static String BUSCA_SEM_RESULTADOS_2 = "Não foram encontradas informações para os dados fornecidos.";
	
	public static final String DATA_INICIAL_MENOR_FINAL = "%s: Data final deve ser igual ou posterior à data inicial.";
	
	public static final String DATA_FINAL_POSTERIOR_INICIAL = "%s: Data final deve ser posterior à data inicial.";
	
	public static final String DATA_INVALIDA = "%s: Data informada é inválida.";
	
	public static final String DATA_OBRIGATORIA_INVALIDA = "%s: Campo de preenchimento obrigatório ou a data informada é inválida.";
	
	public static final String HORA_OBRIGATORIA_INVALIDA = "%s: Campo de preenchimento obrigatório ou a hora informada é inválida.";
	
	public static final String DATA_INFORMADA_MAIOR_DATA_ATUAL = "%s: Informe uma data menor ou igual à data atual.";
	
	public static final String DATA_INFORMADA_ANTERIOR_DATA_ATUAL = "%s: Informe uma data posterior ou igual à data atual.";
	
	public static final String DATA_INFORMADA_ANTERIOR_DATA_MATRICULA = "%s: Informe uma data posterior ou igual à data de matrícula.";
	
	public static final String DATA_INICIAL_FINAL_INFORMADA = "%s: É necessário informar uma data de início e/ou de fim válida para o período selecionado.";
	
	public static final String ANO_INICIAL_MENOR_FINAL = "%s: Ano final deve ser posterior ao ano inicial.";
	
	public static final String POSSUI_REFERENCIAS = "A %s não pode ser removida, pois possui referência (s) associada (s).";
	
	public final static String EMAIL_INVALIDO = "O formato do e-mail informado não é válido.";
	
	public final static String EMAIL_EXISTENTE = "E-mail informado já existe na CAPES.";
	
	public final static String JA_EXISTE_EMAIL = "E-mail informado já existe na CAPES. Faça a Busca por email";
	
	public final static String URL_INVALIDA = "O formato da URL inserida não é válida.";
	
	public final static String LIMITE_MAXIMO_CARACTERES = "%s: Limite máximo de caracteres é %s.";
	
	public final static String LIMITE_MINIMO_CARACTERES = "%s: Limite mínimo de caracteres é %s.";
	
	public final static String PERMISSAO_NEGADA = "O usuário não possui privilégios suficientes para realizar esta operação.";
	
	public final static String LIMITE_MAXIMO_CONSULTA = "A consulta foi limitada em %s registros. Por favor, refine sua consulta.";
	
	public final static String NUMERO_FORMATO_INVALIDO = "%s: '%s' deve ser um número formado por um ou mais dígitos.";
	
	public final static String NUMERO_NATURAL_INVALIDO = "%s: deve ser um número maior ou igual a zero.";
	
	public final static String GERACAO_RELATORIO = "O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.";
	
	public final static String INFORMACOES_SALVAS_COM_SUCESSO = "As informações foram salvas com sucesso.";

	public static final String CAMPO_FILTRO_BUSCA_ADD = "%s: Campo selecionado deve ser de preenchimento obrigatório, clicando no +.";
	
	public static final String INDICACAO_COLETA_ABERTO = "Só poderão ser %s de um ano-base após o fechamento do coleta deste ano.";
			
	public static final String VALIDADA_COM_SUCESSO = "%s foi validada com sucesso.";
	
	public static final String CAMPO_JUSTIFICATIVA = "O campo Justificativa é obrigatório com no mínimo 10 caracteres.";
	
}
