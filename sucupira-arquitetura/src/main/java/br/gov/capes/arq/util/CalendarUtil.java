package br.gov.capes.arq.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import org.joda.time.Days;
import org.joda.time.LocalDate;
import org.joda.time.Months;

import br.gov.capes.arq.helper.Pair;

/**
 * Classe utilitária para realizar manipulações com calendários
 * 
 * @author Mário Melo
 *
 */
public class CalendarUtil {

	/**
	 * Método que retorna a idade a partir da Data de nascimento passada como parâmetro
	 * 
	 * @param dtNasc
	 * @return
	 */
	public static int getIdade(Date dtNasc){

		Calendar hoje = Calendar.getInstance();
		hoje.setTime(new Date());
		
		Calendar dtNascimento = Calendar.getInstance();
		dtNascimento.setTime(dtNasc);
		
		int idade =  hoje.get(Calendar.YEAR) - dtNascimento.get(Calendar.YEAR);

		if (hoje.get(Calendar.MONTH) < dtNascimento.get(Calendar.MONTH))
			idade--;

		if (hoje.get(Calendar.MONTH) == dtNascimento.get(Calendar.MONTH) && (dtNascimento.get(Calendar.DAY_OF_MONTH) > hoje.get(Calendar.DAY_OF_MONTH)))
			idade--;
		
		return idade;
	}
	
	public static int getAnoAtual(){
		return Calendar.getInstance().get(Calendar.YEAR);
	}
	
	public static int getMesAtual(){
		return Calendar.getInstance().get(Calendar.MONTH);
	}
	
	public static int getDiaAtual(){
		return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
	}
	
	/**
	 * Método que cria um Date com o dia, mes e ano passados como parâmetro
	 * 
	 * @param dia
	 * @param mes
	 * @param ano
	 * @return
	 */
	public static Date criarData(int dia, int mes, int ano){
		Calendar data = Calendar.getInstance();
		data.set(ano, mes-1, dia);
		return data.getTime();
	}
	
	/**
	 * Responsável por criar uma data, no formato dd/MM/yyyy, a partir de uma string.
	 * 
	 * @param data
	 * @return
	 */
	public static Date criarData(String data) {
		
		Date retorno = null;

		if(ValidatorUtil.isNotEmpty(data)){
			
			String consideredDate = null;
			
			//Coloca-se as barras, pois veio só número
			if(data.length() == 8)
				consideredDate = data.substring(0, 2) + "/" + data.substring(2, 4) + "/" + data.substring(4, 8);
			else
				consideredDate = data;
			
			if(ValidatorUtil.isNotEmpty(consideredDate)){
				DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
				try {
					retorno = df.parse(consideredDate);
				} catch (ParseException e) {
					retorno = null;
				}
			}
		}
		
		return retorno;
	}
	
	/**
	 * Responsável por criar uma data, no formato dd/MM/yyyy, a partir de uma string.
	 * 
	 * @param data
	 * @return
	 */
	public static Date criarData(String data, String formato) {
		DateFormat df = new SimpleDateFormat(formato);
		try {
			return df.parse(data);
		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	
	/**
	 * Retorna String com data formata
	 * 
	 * @param data
	 * @param formato
	 * @return
	 */
	public static String format(Date data, String formato) {
		DateFormat df = new SimpleDateFormat(formato);
		return df.format(data);
	}
	
	/**
	 * Retorna String com data formata
	 * 
	 * @param data
	 * @param formato
	 * @return
	 */
	public static String formatDate(Date data) {
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
		return df.format(data);
	}
	
	/**
	 * Calcula a quantidade de meses entre duas datas passadas como parâmetro
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public static int calculoMeses(Date dataInicio, Date dataFim) {
		
		if(dataFim == null) dataFim = new Date();
		if(dataInicio == null) return 0;
		
		LocalDate inicio = new LocalDate(dataInicio.getTime());
		LocalDate fim = new LocalDate(dataFim.getTime());

		if (fim.dayOfMonth().withMaximumValue().equals(fim))
			return Months.monthsBetween(inicio, fim).getMonths() + 1;
		else
			return Months.monthsBetween(inicio, fim).getMonths();
			
	}
	
	/**
	 * Calcula a quantidade de dias entre duas datas passadas como parâmetro
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public static int calculoDias(Date dataInicio, Date dataFim) {
		
		if(dataInicio == null) return 0;
		if(dataFim == null) dataFim = new Date();
		
		LocalDate inicio = new LocalDate(dataInicio.getTime());
		LocalDate fim = new LocalDate(dataFim.getTime());

		return Days.daysBetween(inicio, fim).getDays();
	}
	
	/**
	 * Retorna o ano de acordo com uma data passada como parâmetro
	 * 
	 * @param data
	 * @return
	 */
	public static Integer getAno(Date data) {
		Calendar c = Calendar.getInstance();
		if (data != null) {
			c.setTime(data);
			return c.get(Calendar.YEAR);
		} else
			return null;
	}
	
	/**
	 * Responsável por definir a hora/minuto em uma determinada data, e retorna esta data.
	 * 
	 * @param data
	 * @param horaMinutos
	 * @return
	 */
	public static Date setHoraMinutos(Date data, String horaMinutos){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		String[] hm = StringUtil.split(horaMinutos, ":");
		
		c.set(Calendar.HOUR, Integer.parseInt(hm[0]));
		c.set(Calendar.MINUTE, Integer.parseInt(hm[1]));
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		
		return c.getTime();
	}
	
	/**
	 * Responsável por definir a hora/minuto/segundo em uma determinada data, e retorna esta data.
	 * 
	 * @param data
	 * @param horaMinutos
	 * @return
	 */
	public static Date setHoraMinutosSegundos(Date data, String horaMinutosSegundos){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		String[] hm = StringUtil.split(horaMinutosSegundos, ":");
		
		c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hm[0]));
		c.set(Calendar.MINUTE, Integer.parseInt(hm[1]));
		c.set(Calendar.SECOND, Integer.parseInt(hm[2]));
		c.set(Calendar.MILLISECOND, 0);
		
		return c.getTime();
	}
	
	/**
	 * Método que retorna a hora:minutos existente em uma data
	 * 
	 * @param data
	 * @return
	 */
	public static String getHoraMinutos(Date data){

		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		String hora = "";
		if(c.get(Calendar.HOUR_OF_DAY) == 0)
			hora = "00";
		else
			hora += c.get(Calendar.HOUR_OF_DAY);
		
		if (hora.length() == 1)
			hora = "0" + hora;
		
		String minuto = "";
		if(c.get(Calendar.MINUTE) == 0)
			minuto = "00";
		else
			minuto += c.get(Calendar.MINUTE);
		
		if (minuto.length() == 1)
			minuto = "0" + minuto;
		
		return hora+":"+minuto;
	}
	
	/**
	 * Método que retorna a hora:minutos:segundos existente em uma data
	 * 
	 * @param data
	 * @return
	 */
	public static String getHoraMinutosSegundos(Date data){
		
		String horaMinuto = "";
		
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		horaMinuto += c.get(Calendar.HOUR_OF_DAY) + ":";
		horaMinuto += c.get(Calendar.MINUTE)+ ":";
		horaMinuto += c.get(Calendar.SECOND);
		
		return horaMinuto;
	}
	
	/**
	 * Método que retorna a data hora:minutos:segundos existente em uma data
	 * 
	 * @param data
	 * @return
	 */
	public static String getDataHoraMinutosSegundos(Date data){
		
		String dataHoraMinuto = "";
		
		dataHoraMinuto = formatDate(data);
		dataHoraMinuto += " " + getHoraMinutosSegundos(data);
		return dataHoraMinuto;
	}
	
	/**
	 * Responsável por definir a hora/minuto em uma determinada data, e retorna esta data
	 * 
	 * @param data
	 * @param horaMinutos
	 * @return
	 */
	public static Date setHoraMinutos(Date data){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		Calendar atual = Calendar.getInstance();
		atual.setTime(new Date());
		
		c.set(Calendar.HOUR, atual.get(Calendar.HOUR_OF_DAY));
		c.set(Calendar.MINUTE, atual.get(Calendar.MINUTE));
		c.set(Calendar.SECOND, atual.get(Calendar.SECOND));
		c.set(Calendar.MILLISECOND, atual.get(Calendar.MILLISECOND));
		
		return c.getTime();
	}
	
	/**
	 * Responsável por retornar uma data desconsiderando horas/minutos.
	 * 
	 * @param data
	 * @return
	 */
	public static Date descartarHoras(Date data){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		c = descartarHoras(c);
		return c.getTime();
	}
	
	/**
	 * Descarta as horas de um par de datas
	 * @param datas
	 */
	public static void descartarHoras(Pair<Date, Date> datas){
		if(datas.getFirst() != null){
			datas.setFirst(descartarHoras(datas.getFirst()));
		}
		if(datas.getSecond() != null){
			datas.setSecond(descartarHoras(datas.getSecond()));
		}
	}
	
	/**
	 * Deixa um objeto Date apenas com os campos de dia, mês e ano
	 * 
	 * @param data
	 * @return
	 */
	public static Calendar descartarHoras(Calendar c) {
		c.set(Calendar.AM_PM, Calendar.AM);
		c.set(Calendar.HOUR, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);

		return c;
	}
	
	/**
	 * Verifica se os períodos são concomitantes
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @param dataInicio2
	 * @param dataFim2
	 * @return
	 */
	public static boolean isConcomitante(Date dataInicio, Date dataFim, Date dataInicio2, Date dataFim2){
		return ( isContidoPeriodo(dataInicio, dataInicio2, dataFim2) ||
				 isContidoPeriodo(dataFim, dataInicio2, dataFim2) ||
				 
				 isContidoPeriodo(dataInicio2, dataInicio, dataFim) ||
				 isContidoPeriodo(dataFim2, dataInicio, dataFim));
	}
	
	/**
	 * Verifica se uma lista de datas há períodos concomitantes
	 * @param datas
	 * @return
	 */
	public static boolean isConcomitante(List<Pair<Date, Date>> datas){
		boolean concomitante = false;
		
		if(ValidatorUtil.isNotEmpty(datas) && datas.size() > 1){
			
			ordenarDatas(datas);
			
			Date dataAtual = descartarHoras(new Date());
			for(int i=1;i<datas.size();i++){
				concomitante = isConcomitante(	descartarHoras(datas.get(i-1).getFirst()), 
												descartarHoras(datas.get(i-1).getSecond() != null ? datas.get(i-1).getSecond() : dataAtual), 
												descartarHoras(datas.get(i).getFirst()), 
												descartarHoras(datas.get(i).getSecond() != null ? datas.get(i).getSecond() : dataAtual)); 
				if(concomitante)
					break;
			}
		}
		
		return concomitante;
	}
	
	/**
	 * Ordena as datas pela data de início
	 * @param datas
	 */
	public static void ordenarDatas(List<Pair<Date, Date>> datas){
		Collections.sort(datas, new Comparator<Pair<Date, Date>>() {
			@Override
			public int compare(Pair<Date, Date> p1, Pair<Date, Date> p2) {
				return (p1.getFirst().compareTo(p2.getFirst()));
			}
		});
	}
	
	/**
	 * Verifica se os períodos são concomitantes pelo ano
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @param dataInicio2
	 * @param dataFim2
	 * @return
	 */
	public static boolean isConcomitanteAno(Date dataInicio, Date dataFim, Date dataInicio2, Date dataFim2){
		return isConcomitante(dataInicio, dataFim, dataInicio2, dataFim2);
	}
	
	/**
	 * Método que verifica se a data passada como parâmetro está contida no período selecionado, descartando-se as horas.
	 * @param data
	 * @param inicioPeriodo
	 * @param fimPeriodo
	 * @return
	 */
	public static boolean isContidoPeriodo(Date data, Date inicioPeriodo, Date fimPeriodo){
		return isContidoPeriodo( data,  inicioPeriodo,  fimPeriodo, true);
	}
	
	/**
	 * Verifica se a data está contida no período com a opção de considerar também as horas.
	 * 
	 * @param data
	 * @param inicioPeriodo
	 * @param fimPeriodo
	 * @return
	 */
	public static boolean isContidoPeriodo(Date data, Date inicioPeriodo, Date fimPeriodo, boolean descartarHoras){
		if(descartarHoras){
			Date dataSemHora = descartarHoras(data);
			return (
					(descartarHoras(inicioPeriodo).before(dataSemHora) || descartarHoras(inicioPeriodo).equals(dataSemHora))
					&& 
					(descartarHoras(fimPeriodo).after(dataSemHora) || descartarHoras(fimPeriodo).equals(dataSemHora))
					);
		}else{
			return (
					(inicioPeriodo.before(data) || inicioPeriodo.equals(data))
					&& 
					(fimPeriodo.after(data) || fimPeriodo.equals(data))
					);
		}
	}

	public static boolean isAnoContindoPeriodo(Integer ano, Date inicioPeriodo, Date fimPeriodo) {
		Calendar cInicio = Calendar.getInstance();
		cInicio.setTime(inicioPeriodo);

		Calendar cFim = Calendar.getInstance();
		cFim.setTime(fimPeriodo);

		Calendar filtroAno = Calendar.getInstance();
		filtroAno.set(Calendar.YEAR, ano);

		return (cInicio.get(Calendar.YEAR) <= filtroAno.get(Calendar.YEAR) && cFim.get(Calendar.YEAR) >= filtroAno.get(Calendar.YEAR));
	}
	
	/**
	 * Verifica o Período pelo Ano
	 * 
	 * @param data
	 * @param inicioPeriodo
	 * @param fimPeriodo
	 * @return
	 */
	public static boolean isContidoPeriodoAno(Date data, Date inicioPeriodo, Date fimPeriodo){
		return isContidoPeriodo(data, inicioPeriodo, fimPeriodo);
	}
	
	/**
	 * Retorna se uma data é posterior a outra em relação ao ano.
	 * 
	 * @param dataI
	 * @param dataF
	 * @return
	 */
	public static boolean isAfterAno(Date dataI, Date dataF){
		return dataI.after(dataF);
	}
	
	/**
	 * Retorna se uma data é posterior a outra em relação ao ano.
	 * 
	 * @param dataI
	 * @param dataF
	 * @return
	 */
	public static boolean isBeforeAno(Date dataI, Date dataF){
		return dataI.before(dataF);
	}
	
	/**
	 * Verifica se duas datas estão em ordem temporal
	 * @param inicio
	 * @param fim
	 * @param aceitaIguais
	 * @return
	 */
	public static boolean isOrdemTemporal(Date inicio, Date fim, boolean aceitaIguais){
		boolean temporal = true;
		if(inicio != null && fim != null){
			if(aceitaIguais)
				temporal = descartarHoras(fim).getTime() >= descartarHoras(inicio).getTime();
			else
				temporal = descartarHoras(fim).getTime() > descartarHoras(inicio).getTime();
		}
		return temporal;
	}
	
	/**
	 * Verifica se duas datas são iguais
	 * 
	 * @param data1
	 * @param data2
	 * @param desconsiderarHoras
	 * @return
	 */
	public static boolean equals(Date data1, Date data2, boolean desconsiderarHoras){
		if(ValidatorUtil.isEmpty(data1))
			return false;
		
		if(ValidatorUtil.isEmpty(data2))
			return false;
		
		Calendar c1 = Calendar.getInstance();
		c1.setTime(data1);
		
		Calendar c2 = Calendar.getInstance();
		c2.setTime(data2);
		
		if(desconsiderarHoras){
			c1 = descartarHoras(c1);
			c2 = descartarHoras(c2);
		}
		
		return c1.equals(c2);
	}
	
	/**
	 * Verifica se duas datas são iguais.
	 * 
	 * @param data1
	 * @param data2
	 * @return
	 */
	public static boolean equals(Date data1, Date data2){
		return equals(data1, data2, false);
	}
	
	/**
	 * Retorna a data o número de meses anteriores ao atual 
	 * 
	 * @param numMeses
	 * @return
	 */
	public static Date decrementarMes(int numMeses){
		Calendar c = Calendar.getInstance();
		c.setTime(new Date());
		
		if (numMeses > 0){
			numMeses *= -1;
		}
		
		c.add(Calendar.MONTH, numMeses);
		
		return c.getTime();
	}
	
	/**
	 * Retorna a data o número de meses depois ao atual 
	 * 
	 * @param numMeses
	 * @return
	 */
	public static Date incrementarMes(int numMeses){
		Calendar c = Calendar.getInstance();
		c.setTime(new Date());
		
		c.add(Calendar.MONTH, numMeses);
		
		return c.getTime();
	}
	
	/**
	 * Retorna a data com o numero de dias a mais que a atual
	 * 
	 * @param numDias
	 * @return
	 */
	public static Date incrementarDias(int numDias){
		Calendar c = Calendar.getInstance();
		c.setTime(new Date());
		
		c.add(Calendar.DATE, numDias);
		
		return c.getTime();
	}
	
	public static Date incrementarDias(Date data, int numDias){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		c.add(Calendar.DATE, numDias);
		
		return c.getTime();
	}
	
	public static Date incrementarAnos(Date data, int numAnos){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		c.add(Calendar.YEAR, numAnos);
		
		return c.getTime();
	}
	
	public static Date incrementarSegundos(Date data, long numSegundos){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		c.add(Calendar.SECOND, new Long(numSegundos).intValue());
		
		return c.getTime();
	}
	/**
	 * Retorna a data com o numero de dias a menos que a atual
	 * 
	 * @param numDias
	 * @return
	 */
	public static Date decrementarDias(int numDias){
		Calendar c = Calendar.getInstance();
		c.setTime(new Date());
		
		if (numDias > 0){
			numDias *= -1;
		}
		
		c.add(Calendar.DATE, numDias);
		
		return c.getTime();
	}
	
	/**
	 * Retorna o ano com o numero de anos a menos que a atual
	 * 
	 * @param numDias
	 * @return
	 */
	public static Date decrementarAnos(int numAnos){
		Calendar c = Calendar.getInstance();
		c.setTime(new Date());
		
		if (numAnos > 0){
			numAnos *= -1;
		}
		
		c.add(Calendar.YEAR, numAnos);
		
		return c.getTime();
	}
	
	/**
	 * Verifica se uma determinada data informada é anterior a data atual.
	 * 
	 * @param data
	 * @return
	 */
	public static boolean isAnteriorDataAtual(Date data){
		if(data != null){
			Date dataAtual = CalendarUtil.descartarHoras(new Date());
			if(data.before(dataAtual))
				return true;
		}
		return false;
	}
	
	/**
	 * Verifica se uma determinada data informada é posterior a data atual.
	 * 
	 * @param data
	 * @return
	 */
	public static boolean isPosteriorDataAtual(Date data){
		if(data != null){
			Date dataAtual = CalendarUtil.descartarHoras(new Date());
			if(data.after(dataAtual))
				return true;
		}
		return false;
	}
	
	/**
	 * Decrementa da data passada como parâmetro a quantidade de anos também passada como parâmetro.
	 * 
	 * @param numDias
	 * @return
	 */
	public static Date decrementarAnosData(int numAnos, Date data){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		
		if (numAnos > 0){
			numAnos *= -1;
		}
		
		c.add(Calendar.YEAR, numAnos);
		
		return c.getTime();
	}
	
	public static List<String> getColecaoAnos(int anoInicio, int anoFim){

		List<String> listOfDates = new ArrayList<>();
		Calendar startCal = Calendar.getInstance();
		startCal.setTime(criarData(1, 1, anoInicio));
		Calendar endCal = Calendar.getInstance();
		endCal.setTime(criarData(1,1,anoFim));
		while (startCal.getTimeInMillis() <= endCal.getTimeInMillis()){
		    java.util.Date date = startCal.getTime();
		    listOfDates.add(new SimpleDateFormat("yyyy").format(date).trim());
		    startCal.add(Calendar.YEAR, 1);
		}
		
		return listOfDates;
	}
	
	public static XMLGregorianCalendar convertToXMLGregorianCalendar(Date data) {

		XMLGregorianCalendar xmlDate = null;
        GregorianCalendar gc = new GregorianCalendar(); 
        gc.setTime(data);
 
        try {
            xmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar(gc);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return xmlDate;
	}
}