package br.gov.capes.sucupira.pcn.negocio;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Classe helper criada para centralizar validações e operações relativas ao calendário 
 * da proposta de cursos novos
 * 
 * @author Thiago Adelino
 *
 */
public class CalendarioPropostaHelper {
	
	/**
	 * Método que verifica se a proposta passada como parâmetro existe e é vigente na data atual, 
	 * caso não seja retorna uma ListaMensagemNegocio com as mensagens de erro
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException
	 */
	public static ListaMensagemNegocio validaPeriodoCalendarioSubmissaoProposta
					(PropostaPrograma proposta, String mensagemPersonalizada) throws DAOException{
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isNotEmpty(proposta.getSituacao()) && proposta.getSituacao().getTipo().isEmDiligenciaTecnica())
			return erros;
		
		if(ValidatorUtil.isEmpty(proposta.getCalendario())){
			erros.addErro("Não existe um calendário de proposta vigente.");
		}else if(!CalendarUtil.isContidoPeriodo(new Date(), proposta.getCalendario().getDataInicial(), proposta.getCalendario().getDataFinal())){
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			Date dataLimite = null;
			try {
				dataLimite = sdf.parse(ParametroHelper.getInstance().
						getParametro(ParametrosGerais.DATA_LIMITE_SUBMISSAO_PROPOSTAS_CRIADAS)+":59");
				
			} catch (ParseException e) {
				dataLimite = null;
			}
			
			if(dataLimite != null){
				if(dataLimite.before(new Date())){
					erros.addErro(mensagemPersonalizada);
				}
			}else{
				erros.addErro(mensagemPersonalizada);
			}
		}
		return erros;
	}
}
