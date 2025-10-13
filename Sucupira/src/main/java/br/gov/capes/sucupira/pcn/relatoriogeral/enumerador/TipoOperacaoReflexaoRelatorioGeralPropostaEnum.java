package br.gov.capes.sucupira.pcn.relatoriogeral.enumerador;

import br.gov.capes.sucupira.pcn.relatoriogeral.dto.RegistroRelatorioGeralPropostaDTO;

/**
 * Enumerador de tipos de opereação possíveis para a configuração do enum
 * {@link CamposRelatorioGeralPropostaEnum}
 * 
 * <li>Os campos marcados como GET_SET serão utilizados para preencher a DTO
 * {@link RegistroRelatorioGeralPropostaDTO} e também para a apresentação no
 * relatório;</li>
 * <li>Os campos marcados como GET somente serão utilizados para apresentação de
 * dados no relatório, utilizados para métodos get que façam cálculos ou
 * formatações</li>
 * <li>Os campos marcados como SET serão utilizados para preencher a DTO
 * {@link RegistroRelatorioGeralPropostaDTO}</li>
 * 
 * @author Cayo Prado
 *
 */
public enum TipoOperacaoReflexaoRelatorioGeralPropostaEnum {

	GET_SET,
	GET,
	SET;
	
}
