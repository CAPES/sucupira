package br.gov.capes.arq.helper;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.SimpleDateFormat;
import java.util.Date;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;

/**
 * Classe helper criada com o objetivo de centralizar as operações com relação a exibição
 * de mensagens e horários, além do bloqueio de sessão para os períodos de manutenção do sistema.
 * 
 * @author Thiago Adelino
 *
 */
public class ManutencaoSistemaHelper {

	/**
	 * Verifica se o sistema está em manutenção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public static boolean isManutencaoAtiva() throws DAOException{
		
		/* Caso ao menos um dos parâmetros esteja nulo, retorna que o sistema não está em manutenção.*/
		if((isEmpty(getDataInicio()) || isEmpty(getDataFim()))|| getDataInicio().after(getDataFim()))
			return false;
		
		return (CalendarUtil.isContidoPeriodo(new Date(), getDataInicio(), getDataFim(), false));
	}
	
	/**
	 * Verifica se existe uma manutenção agendada para o sistema
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public static boolean isPeriodoManutencaoCadastrado() throws DAOException{
		/* Caso ao menos um dos parâmetros esteja nulo, ou se a data de fim estiver antes da data de inicio, 
		 * retorna que o sistema não está em manutenção.*/
		if((isEmpty(getDataInicio()) || isEmpty(getDataFim()))|| getDataInicio().after(getDataFim()))
			return false;
		
		/*
		 * Busca a data de inicio do período, e verifica se é maior que a data/hora atual.
		 * Se for, retorna true; Caso contrário, false;
		 */
		return (getDataInicio().after(new Date()));
	}
	
	/**
	 * Recupera a data de início da Manutenção
	 * 
	 * @return
	 */
	public static Date getDataInicio(){
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			return sdf.parse(ParametroHelper.getInstance().getParametro(ParametrosGerais.DATA_INICIO_MANUTENCAO)) ;
		} catch (Exception e) {
			return null;
		}
	}
	
	/**
	 * Recupera a data de fim da Manutenção
	 * 
	 * @return
	 */
	public static Date getDataFim(){
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			return sdf.parse(ParametroHelper.getInstance().getParametro(ParametrosGerais.DATA_FIM_MANUTENCAO));
		} catch (Exception e) {
			return null;
		}
	}
	
	/**
	 * Data formatada
	 * dd/MM/yyyy hh:mm 
	 * 11/06/2013 17:16
	 */
	public static String getDataFormatada(Date data){
		return CalendarUtil.format(data, "HH:mm") + " do dia " + CalendarUtil.format(data, "dd/MM/yyyy");
	}
	
	/**
	 * Busca a mensagem de manutenção
	 * 
	 * @return
	 */
	public static String getMensagemAntesManutencao(){
		String dataHoraInicio = getDataFormatada(getDataInicio());
		String dataHoraFim = getDataFormatada(getDataFim());
		return "O sistema entrará em manutenção a partir das " + dataHoraInicio + 
			   ", com previsão de retorno às " + dataHoraFim + ". Por favor, conclua suas operações a fim de evitar transtornos.";
	}
	
	/**
	 * Retorna uma mensagem referente a manutenção
	 * 
	 * @return
	 */
	public static String getMensagemDuranteManutencao(){
		String dataHoraInicio = getDataFormatada(getDataInicio());
		String dataHoraFim = getDataFormatada(getDataFim());
		return "O sistema entrou em manutenção às " + dataHoraInicio + ", com previsão de retorno às " + dataHoraFim + ", para realização de eventuais correções e melhorias.";
	}
	
	public static boolean isManutencaoFalhaComunicacaoOutrosSistemas() throws DAOException {
		/* Caso ao menos um dos parâmetros esteja nulo, retorna que o sistema não está em manutenção.*/
		if((isEmpty(getDataInicioFalhaOutrosSistemas()) || isEmpty(getDataFimFalhaOutrosSistemas()))|| getDataInicioFalhaOutrosSistemas().after(getDataFimFalhaOutrosSistemas()))
			return false;
		
		return (CalendarUtil.isContidoPeriodo(new Date(), getDataInicioFalhaOutrosSistemas(), getDataFimFalhaOutrosSistemas(), false));
	}
	
	public static String getMensagemFalhaOutrosSistemas() throws DAOException{
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.MENSAGEM_FALHA_OUTROS_SISTEMAS);
	}
	

	/**
	 * Recupera a data de início da falha de comunicação com a RNP
	 * 
	 * @return
	 */
	public static Date getDataInicioFalhaOutrosSistemas(){
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			return sdf.parse(ParametroHelper.getInstance().getParametro(ParametrosGerais.FALHA_COMUNICACAO_RNP_INICIO)) ;
		} catch (Exception e) {
			return null;
		}
	}
	
	/**
	 * Recupera a data de fim da falha de comunicação com a RNP
	 * 
	 * @return
	 */
	public static Date getDataFimFalhaOutrosSistemas(){
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			
			return sdf.parse(ParametroHelper.getInstance().getParametro(ParametrosGerais.FALHA_COMUNICACAO_RNP_FIM));
		} catch (Exception e) {
			return null;
		}
	}
	
}
