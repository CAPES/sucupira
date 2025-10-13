package br.gov.capes.sucupira.gestaoppg.helper;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf.SolicitarCadastroInicioFuncCursoMBean;

/**
 * Helper para operações comuns nos processos que envolvem o início de funcionamento
 * de um curso.
 * 
 * @author Bernardo Souza
 *
 */
public class InicioFuncionamentoCursoHelper {

	private static ParametroHelper parametro = ParametroHelper.getInstance();

	/**
	 * Popula a data limite passada de acordo com os mêses definidos no parâmetro e a data da 
	 * portaria equivalente
	 * 
	 * @param portaria
	 * @param meses
	 * @param dataLimite
	 */
	public static void popularDataLimite(Date dataPortaria, int meses, GregorianCalendar dataLimite) {
		dataLimite.setTime(dataPortaria);
		
		if(meses >= 12) {
			int diasAdd = 0;
			
			if(dataLimite.get(Calendar.MONTH) == Calendar.FEBRUARY && dataLimite.get(Calendar.DAY_OF_MONTH) > 28) {
				diasAdd = dataLimite.get(Calendar.DAY_OF_MONTH) - 28;
			}
			
		    dataLimite.add(Calendar.YEAR, meses/12);
		    dataLimite.add(Calendar.DAY_OF_MONTH, diasAdd);
		    
		    meses %= 12;
		}
		
		dataLimite.add(Calendar.MONTH, meses);
	}

	/**
	 * Zera os atributos de hora da data, mantendo apenas os dados de dia, mês e ano
	 * 
	 * @param data
	 */
	public static void zerarAtributosData(GregorianCalendar data) {
		data.set(Calendar.HOUR_OF_DAY, 0);
		data.set(Calendar.MINUTE, 0);
		data.set(Calendar.SECOND, 0);
		data.set(Calendar.MILLISECOND, 0);
	}
	
	/**
	 * Recupera a quantidade de dias restantes para expirar o prazo de solicitação de cadastro
	 * de início de funcionamento do curso, de acordo com a portaria passada
	 * 
	 * @param portaria
	 * @return
	 * @throws DAOException
	 */
	public static int getDiasRestantesCadastro(Date datePortaria) throws DAOException {
		int meses = parametro.getParametroInt(SolicitarCadastroInicioFuncCursoMBean.PARAMETRO_MESES);

		GregorianCalendar dataPortaria = new GregorianCalendar();  
		GregorianCalendar dataLimite = new GregorianCalendar();
		GregorianCalendar dataAtual = new GregorianCalendar();

		dataPortaria.setTime(datePortaria);  

		popularDataLimite(datePortaria, meses, dataLimite);

		zerarAtributosData(dataAtual);

		long msAtual = dataAtual.getTime().getTime();
		long msLimite = dataLimite.getTime().getTime();

		//Diferença em ms entre as datas
		int dias = (int) ((msLimite - msAtual) /1000/60/60/24);

		//Calendário para comparação dos dias encontrados
		GregorianCalendar compare = (GregorianCalendar) dataAtual.clone();

		compare.add(Calendar.DAY_OF_YEAR, dias);

		long msCompare = compare.getTimeInMillis();

		if (msCompare != msLimite) {
			final int step = msCompare < msLimite ? 1 : -1;

			do {
				compare.add(Calendar.DAY_OF_MONTH, step);

				dias += step;
			} while (msCompare != msLimite);
		}
		return dias;
	}
	
}
