package br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem;

import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;

/**
 * Enumeração responsável por conter as menagens de negócio do caso de uso de Homologação de Mudança de Modalidade.
 * @author gabrielAR
 *
 */
public enum MensagemNegocioHomologacaoMudancaModalidade {
	
	/* SUC_RIN_UC041("Homologar Solicitação de Mudança de Modalidade de Programa */
	
	/**
	 * MSG019 - Não existem dados cadastrados para a pesquisa realizada.
	 */
	MSG019("Não existem dados cadastrados para a pesquisa realizada."),
	
	/**
	 * MSG034 - A solicitação de mudança de modalidade foi retornada com sucesso.
	 */
	MSG034("A solicitação de mudança de modalidade foi retornada com sucesso."), 

	/**
	 * MSG035 - A solicitação de mudança de modlidade de programa foi recusada com sucesso.
	 */
	MSG035("A solicitação de mudança de modlidade de programa foi recusada com sucesso."),

	/**
	 * MSG068 - CPF e/ou senha incorretos.
	 */
	MSG068("CPF e/ou senha incorretos."),

	/**
	 * MSG071 - O CPF informado não corresponde ao usuário logado.
	 */
	MSG071("O CPF informado não corresponde ao usuário logado."),

	/**
	 * MSG409 - Deseja realmente remover este arquivo?
	 */
	MSG409("Deseja realmente remover este arquivo?"),

	/**
	 * MSG560 - Deseja realmente retornar a solicitação?
	 */
	MSG560("Deseja realmente retornar a solicitação?"),
	
	/**
	 * MSG561 - Deseja realmente recusar a solicitação?
	 */
	MSG561("Deseja realmente recusar a solicitação?"),
	
	/**
	 * MSG562 - Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.
	 */
	MSG562(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", 
			ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE))),
	
	/**
	 * MSG563 - É necessário informar um arquivo para enviar.
	 */
	MSG563("É necessário informar um arquivo para enviar."),
	
	/**
	 * MSG564 - Não é possível anexar este documento. Extensão inválida.
	 */
	MSG564(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", 
			StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS)));

	private String msg;
	
	private MensagemNegocioHomologacaoMudancaModalidade(String msg) {
		this.msg = msg;
	}
	
	public String getMsg() {
		return msg;
	}
}