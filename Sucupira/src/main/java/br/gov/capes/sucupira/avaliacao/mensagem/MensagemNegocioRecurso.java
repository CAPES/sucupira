package br.gov.capes.sucupira.avaliacao.mensagem;

import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumento;

/**
 * Enumeração responsável por conter as mensagens de negócio dos casos de uso relacionados a {@link Recurso}
 * @author taekob
 *
 */
public enum MensagemNegocioRecurso {

	/* SUC_REC_UC001 - Manter Recurso*/
	/**
	 * MSG005 - Dados do recurso salvos com sucesso.
	 */
	MSG005("Dados do recurso salvos com sucesso."),
	/**
	 * MSG006 - Não é possível incluir recurso, pois, o programa não solicitou reconsideração ou resultado não foi publicado.
	 */
	MSG006("Não é possível incluir recurso, pois, o resultado não foi publicado."),
	/**
	 * MSG007 - É obrigatória a seleção de um programa.
	 */
	MSG007("É obrigatória a seleção de um programa."),
	/**
	 * MSG008 - Já existe recurso para o programa e período de avaliação informados
	 */
	MSG008("Já existe recurso para o programa e período de avaliação informados."),
	/**
	 * MSG009 - É necessário informar um arquivo para anexar.
	 */
	MSG009("É necessário informar um arquivo para anexar."),
	/**
	 * MSG010 - Não é possível anexar este documento. Extensão inválida.
	 */
	MSG010(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.",
			StringUtil.geraStringUnicaSeparadaPorVirgula(RecursoDocumento.EXTENSOES_COMPATIVEIS))),
	/**
	 * MSG011 - Não é possível enviar um arquivo cujo tamanho seja superior a 10 MB.
	 */
	MSG011(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.",
			ArquivoUtil.byteToMbyte(RecursoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE))),
	/**
	 * MSG012 - Já existe recurso para o programa e número/ano de proposta informados.
	 */
	MSG012("Já existe recurso para o programa e número/ano de proposta informados."),
	/**
	 * MSG013 - Deve ser informada uma nota diferente da nota atual do programa.
	 */
	MSG013("Deve ser informada uma nota diferente da nota atual do programa."),
	/**
	 * MSG014 - Dados do recurso incluídos com sucesso.
	 */
	MSG014("Dados do recurso incluídos com sucesso."),
	/**
	 * MSG015 - Deseja realmente remover este arquivo?
	 */
	MSG015("Deseja realmente remover este arquivo?"),
	/**
	 * MSG016 - Dados do recurso alterados com sucesso.
	 */
	MSG016("Dados do recurso alterados com sucesso."),
	/**
	 * MSG017 - É necessário que seja anexado pelo menos um documento que possa ser exibido no Portal Público.
	 */
	MSG017("É necessário que seja anexado pelo menos um documento que possa ser exibido no Portal Público."),
	/**
	 * MSG018 - É necessário o preenchimento de todos os campos da aba Parecer.
	 */
	MSG018("É necessário o preenchimento de todos os campos da aba Parecer."),
	/**
	 * MSG019 - Deseja realmente remover esta informação?
	 */
	MSG019("Deseja realmente remover esta informação?"),
	/**
	 * MSG020 - Não é possível incluir recurso, pois, a proposta não solicitou reconsideração ou resultado não foi publicado.
	 */
	MSG020("Não é possível incluir recurso, pois, o resultado não foi publicado."),
	/**
	 * MSG021 - É obrigatória a seleção de uma proposta de curso novo.
	 */
	MSG021("É obrigatória a seleção de uma proposta de curso novo."),
	/**
	 * MSG022 - Deve ser informada uma nota diferente da nota atual da avaliação da proposta de curso novo.
	 */
	MSG022("Deve ser informada uma nota diferente da nota atual da avaliação da proposta de curso novo."),
	/**
	 * MSG023 - Recursos com a situação 'PUBLICADO' não podem ser alterados.
	 */
	MSG023("Recursos com a situação 'PUBLICADO' não podem ser alterados."),
	/**
	 * MSG024 - Recursos com a situação 'PUBLICADO' não podem ser removidos.
	 */
	MSG024("Recursos com a situação 'PUBLICADO' não podem ser removidos."),
	
	/* SUC_REC_UC002 - Publicar Resultado de Recurso*/
	/**
	 * MSG025 - Publicação realizada com sucesso.
	 */
	MSG025("Publicação realizada com sucesso."),
	/**
	 * MSG026 - É necessário selecionar pelo menos um recurso.
	 */
	MSG026("É necessário selecionar pelo menos um recurso."),
	/**
	 * MSG027 - Data de publicação não informada.
	 */
	MSG027("Data de publicação não informada."),
	/**
	 * MSG028 - Recurso %s : Apenas recurso com a situação 'CONSISTENTE' pode ser publicado.
	 */
	MSG028("Recurso %s : Apenas recurso com a situação 'CONSISTENTE' pode ser publicado."),
	/**
	 * MSG029 - O recurso %s já foi publicado no dia %s.
	 */
	MSG029("O recurso %s já foi publicado no dia %s.");
	
	private String msg;
	
	private MensagemNegocioRecurso(String msg) {
		this.msg = msg;
	}
	
	public String getMsg() {
		return msg;
	}
}
