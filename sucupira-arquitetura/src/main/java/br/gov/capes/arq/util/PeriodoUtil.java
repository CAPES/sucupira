package br.gov.capes.arq.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import br.gov.capes.arq.helper.Pair;

/**
 * Classe utilitária para validação de datas e períodos
 * @author Jusabe Samuel
 */
public class PeriodoUtil {

	/**
	 * Verifica se dois períodos são concomitantes
	 * @param inicio1
	 * @param fim1
	 * @param inicio2
	 * @param fim2
	 * @return
	 */
	public static boolean isConcomitanteDescartandoHoras(Date inicio1, Date fim1, Date inicio2, Date fim2){
		if((inicio1 == null && fim1 == null) || (inicio2 == null && fim2 == null)){
			return false;
		}
		return 	isDataContidoPeriodoDescartandoHoras(inicio1, inicio2, fim2) || 
				isDataContidoPeriodoDescartandoHoras(fim1, inicio2, fim2) ||
				isDataContidoPeriodoDescartandoHoras(inicio2, inicio1, fim1) ||
				isDataContidoPeriodoDescartandoHoras(fim2, inicio1, fim1);
	}
	
	/**
	 * Verifica se um período de datas está contido dentro de outro.
	 * @param dataInicial
	 * @param dataFinal
	 * @param inicioPeriodo
	 * @param finalPeriodo
	 * @return
	 */
	public static boolean isInicioFimContidoPeriodo(Date dataInicial, Date dataFinal, Date inicioPeriodo, Date finalPeriodo){
		if((dataInicial == null && dataFinal == null) || (inicioPeriodo == null && finalPeriodo == null)){
			return false;
		}
		return 	getTimeOrMaxLongDescartandoHoras(inicioPeriodo) <= getTimeOrMaxLongDescartandoHoras(dataInicial) && 
				getTimeOrMaxLongDescartandoHoras(finalPeriodo) >= getTimeOrMaxLongDescartandoHoras(dataFinal);
	}
	
	public static boolean isInicioFimContidoPeriodos(List<Pair<Date, Date>> datas, Date dataInicio, Date dataFim){
		
		if(ValidatorUtil.isEmpty(datas) || dataInicio == null){
			return false;
		}
		
		//Ordena as dataas pela data de início
		CalendarUtil.ordenarDatas(datas);
		
		//Descarta as horas das datas passadas
		dataInicio = CalendarUtil.descartarHoras(dataInicio);
		if(dataFim != null){
			dataFim = CalendarUtil.descartarHoras(dataFim);
		}
		
		boolean contido = false;
		Date periodoFinal = null;
		
		for(int i = 0; i < datas.size(); i++){

			Pair<Date, Date> pi = datas.get(i);
			CalendarUtil.descartarHoras(pi);
			
			//Verifica se o Início já compreende o período
			if(getTimeOrMaxLong(pi.getFirst()) <= getTimeOrMaxLong(dataInicio)){

				periodoFinal = pi.getSecond();
				
				//Happy Path: o Fim já compreende o período
				if(getTimeOrMaxLong(periodoFinal) >= getTimeOrMaxLong(dataFim)){
					return true;
				}
				
				//Caso o Fim não compreenda o período, busca-se um período sem gaps que o Fim atenda ao período passado
				for(int j = i+1; j < datas.size(); j++){
					
					Pair<Date, Date> pj = datas.get(j);
					CalendarUtil.descartarHoras(pj);

					//Se as datas criam uma continuidade sem gaps
					if(getTimeOrMaxLong(pj.getFirst()) <= getTimeOrMaxLong(CalendarUtil.incrementarDias(periodoFinal, 1))){

						//Se o novo Fim é maior que o encontrado antes então ele será o novo Fim
						if(getTimeOrMaxLong(pj.getSecond()) >= getTimeOrMaxLong(periodoFinal)){
							periodoFinal = pj.getSecond();
							
							//Se compreende dentro do período, então show
							if(getTimeOrMaxLong(periodoFinal) >= getTimeOrMaxLong(dataFim)){
								return true;
							}
						}
						
					}
					
				}
				
			}
			
		}
		
		return contido;
	}

	/**
	 * Verifica se uma data está contida em um par de datas, descartando as horas.
	 * @param data
	 * @param pair
	 * @return
	 */
	public static boolean isDataContidoPeriodoDescartandoHoras(Date data, Pair<Date, Date> pair) {
		return isDataContidoPeriodoDescartandoHoras(data, pair.getFirst(), pair.getSecond());
	}
	
	/**
	 * Verifica se uma data está contida em um par de datas, descartando as horas.
	 * @param data
	 * @param inicioPeriodo
	 * @param fimPeriodo
	 * @return
	 */
	public static boolean isDataContidoPeriodoDescartandoHoras(Date data, Date inicioPeriodo, Date fimPeriodo) {
		long timeDataInformada = getTimeOrMaxLongDescartandoHoras(data);
		return getTimeOrMaxLongDescartandoHoras(inicioPeriodo) <= timeDataInformada && getTimeOrMaxLongDescartandoHoras(fimPeriodo) >= timeDataInformada;
	}
	
	/**
	 * Verifica se o ano está contido nas datas informadas.
	 * @param ano
	 * @param pair
	 * @return
	 */
	public static boolean isAnoContidoPeriodo(int ano, Pair<Date, Date> pair){
		if(CalendarUtil.getAno(pair.getFirst()) <= ano){
			if(pair.getSecond() == null || CalendarUtil.getAno(pair.getSecond()) >= ano){
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Retorna o long correspondente da data, mas se ela for null,
	 * então é retornado o valor máximo do long
	 * @param date
	 * @return
	 */
	public static long getTimeOrMaxLong(Date date){
		return date != null ? date.getTime() : Long.MAX_VALUE;
	}

	/**
	 * Retorna o long correspondente da data, mas se ela for null,
	 * então é retornado o valor máximo do long descartando as horas
	 * @param date
	 * @return
	 */
	public static long getTimeOrMaxLongDescartandoHoras(Date date){
		return date != null ? CalendarUtil.descartarHoras(date).getTime() : Long.MAX_VALUE;
	}
	
	/**
	 * Este método verifica se dois pares de data são continuos, se verdadeiro, a data inicio é concatenada com a data fim do segundo par de datas
	 * @param date
	 * @return
	 */
	public static List<Pair<Date, Date>> getPeriodoContinuo(List<Pair<Date, Date>> datas){
		if(!datas.isEmpty()){
			Collections.sort(datas, new Comparator<Pair<Date, Date>>() {

				@Override
				public int compare(Pair<Date, Date> o1, Pair<Date, Date> o2) {
					return o1.getFirst().compareTo(o2.getFirst());
				}
			});
			
			List<Pair<Date, Date>> dates = new ArrayList<>();
			List<Pair<Date, Date>> datasAuxiliar = new ArrayList<>(datas);

			Pair<Date, Date> inicio = datasAuxiliar.remove(0);
			
			if(inicio.getSecond() != null && datasAuxiliar.size() >= 1) {
				Iterator<Pair<Date, Date>> i = datasAuxiliar.iterator();
					
				while(i.hasNext()) {
					Pair<Date, Date> par = i.next();
					Long diferenca = getQuantidadeHoras(inicio.getSecond(), par.getFirst());
					if(diferenca != null && diferenca <= 24) {
						inicio.setSecond(par.getSecond());
						i.remove();
					}else {
						break;
					}
				}
			}
			
			dates.add(0, inicio);
			dates.addAll(getPeriodoContinuo(datasAuxiliar));
			
			return dates;
		}
		
		return new ArrayList<>();
	}
	
	public static Long getQuantidadeHoras(Date data1, Date data2){
		
		if(data1 != null && data2 != null) {
			long diferenca = CalendarUtil.descartarHoras(data2).getTime() - CalendarUtil.descartarHoras(data1).getTime();
			
			long minutos = diferenca / 3600000;
			
			return minutos;
		}
		
		return null;
	}
	
	
}
