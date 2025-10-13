package br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem;

import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;

/**
 * Enumeração responsável por conter as menagens de negócio do caso de uso de Solicitação de Mudança de Modalidade.
 * @author gabrielAR
 *
 */
public enum MensagemNegocioSolicitacaoMudancaModalidade {
	
	/* SUC_RIN_UC084 - Solicitar Mudança de Modalidade de Programa */
	
	/**
	 * MSG019 - Não existem dados cadastrados para a pesquisa realizada.
	 */
	MSG019("Não existem dados cadastrados para a pesquisa realizada"),
	
	/**
	 * MSG411 -  Não é possível anexar este documento. Extensão inválida. 
	 */
	MSG411(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", 
			StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS))),
	
	/**
	 * MSG595 - É necessário selecionar um programa. 
	 */
	MSG595("É necessário selecionar um programa."),
	
	/**
	 * MSG596 - Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB
	 */
	MSG569(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", 
			ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE))),
	
	/**
	 * MSG597 - É necessário informar um arquivo para enviar. 
	 */
	MSG597("É necessário informar um arquivo para enviar."),
	
	/**
	 * MSG732 - Não é possível fazer solicitação de mudança de modalidade para este programa, pois, o mesmo já possui uma solicitação pendente.
	 */
	MSG732("Não é possível fazer solicitação de mudança de modalidade para este programa, pois, o mesmo já possui uma solicitação pendente."),
	
	/**
	 * MSG733 - Não existe calendário ativo para solicitação de mudança de modalidade de programa.
	 */
	MSG733("Não existe calendário ativo para solicitação de mudança de modalidade de programa."),
	
	/**
	 * MSG734 - A solicitação de mudança de modalidade do programa foi enviada com sucesso. 
	 */
	MSG734("A solicitação de mudança de modalidade do programa foi enviada com sucesso.");
	
	private String msg;
	
	private MensagemNegocioSolicitacaoMudancaModalidade(String msg) {
		this.msg = msg;
	}
	
	public String getMsg() {
		return msg;
	}

}