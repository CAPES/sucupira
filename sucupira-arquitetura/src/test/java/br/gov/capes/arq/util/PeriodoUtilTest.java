package br.gov.capes.arq.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;

import br.gov.capes.arq.helper.Pair;

/**
 * Realiza os testes unitários para o comportamento correto da classe utilitária {@link PeriodoUtil}
 * @author Jusabe Samuel
 */
public class PeriodoUtilTest {

	@Test
	public void isConcomitanteDescartandoHoras_PeriodosVazio_False(){
		Date date = new Date();
		assertFalse(PeriodoUtil.isConcomitanteDescartandoHoras(date, date, null, null));
		assertFalse(PeriodoUtil.isConcomitanteDescartandoHoras(null, null, date, date));
		assertFalse(PeriodoUtil.isConcomitanteDescartandoHoras(null, null, null, null));
	}
	
	@Test
	public void isConcomitanteDescartandoHoras_PeriodosConcomitantes_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(10,  1,  2015);
		
		//Períodos iguais
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, dataFim, dataInicio, dataFim));
		
		//Primeiro período dentro que o segundo
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, dataFim, CalendarUtil.criarData(31,  12,  2014), CalendarUtil.criarData(11,  1,  2015)));
		
		//Segundo período dentro que o primeiro
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(CalendarUtil.criarData(31,  12,  2014), CalendarUtil.criarData(11,  1,  2015), dataInicio, dataFim));
		
		//Períodos com a data fim NULL (se encontram no infinito)
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, null, CalendarUtil.criarData(31,  12,  2016), null));
		
		//Primeiro período entra no segundo
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, dataFim, CalendarUtil.criarData(5,  1,  2015), null));
		
		//Segundo período entra no primeiro
		assertTrue(PeriodoUtil.isConcomitanteDescartandoHoras(CalendarUtil.criarData(20,  12,  2014), dataFim, dataInicio, null));
	}
	
	@Test
	public void isConcomitanteDescartandoHoras_PeriodosNaoConcomitantes_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(10,  1,  2015);
		
		//Primeiro período antes do segundo
		assertFalse(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, dataFim, CalendarUtil.criarData(11,  1,  2015), CalendarUtil.criarData(15,  1,  2015)));
		
		//Segundo período antes do primeiro
		assertFalse(PeriodoUtil.isConcomitanteDescartandoHoras(dataInicio, dataFim, CalendarUtil.criarData(25,  12,  2014), CalendarUtil.criarData(31, 12, 2014)));
	}
	
	@Test
	public void isInicioFimContidoPeriodo_PeriodosVazio_False(){
		Date date = new Date();
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(date, date, null, null));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(null, null, date, date));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(null, null, null, null));
	}
	
	@Test
	public void isInicioFimContidoPeriodo_InicioAndFimContido_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(10,  1,  2015);
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, dataInicio, dataFim));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, CalendarUtil.criarData(31,  12,  2014), CalendarUtil.criarData(11,  1,  2015)));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, CalendarUtil.criarData(31,  12,  2014), null));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, null, CalendarUtil.criarData(31,  12,  2014), null));
	}

	@Test
	public void isInicioFimContidoPeriodo_InicioAndFimNaoContido_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(10,  1,  2015);
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, new Date(), null));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, null, CalendarUtil.criarData(2,  1,  2015), null));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, null, CalendarUtil.criarData(31,  12,  2014), CalendarUtil.criarData(20, 1, 2015)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, CalendarUtil.criarData(1,  12,  2014), CalendarUtil.criarData(31,  12,  2014)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, CalendarUtil.criarData(5,  1,  2015), CalendarUtil.criarData(11,  1,  2015)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodo(dataInicio, dataFim, CalendarUtil.criarData(20,  12,  2014), CalendarUtil.criarData(5,  1,  2015)));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_PeriodosVazio_False(){
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(null, null, null));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_UnicoPeriodoFechado_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(2,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, dataFim));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), dataFim));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataFim, 1)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), CalendarUtil.incrementarDias(dataFim, 1)));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, null));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, null, dataFim));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_UnicoPeriodoFechado_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		Date dataFim = CalendarUtil.criarData(5,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, dataFim));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataInicio));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataFim, dataFim));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataFim));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), CalendarUtil.incrementarDias(dataFim, -1)));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_UnicoPeriodoAberto_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, null));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), dataInicio));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), null));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_UnicoPeriodoAberto_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, null));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, dataInicio));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, null));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), null));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), CalendarUtil.incrementarDias(dataInicio, 2)));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_VariosPeriodosComGap_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, CalendarUtil.incrementarDias(dataInicio, 2)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 4), CalendarUtil.incrementarDias(dataInicio, 6)));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 4)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 3)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, null));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), CalendarUtil.incrementarDias(dataInicio, 5)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 5), CalendarUtil.incrementarDias(dataInicio, 7)));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 5), null));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_VariosPeriodosComGap_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, CalendarUtil.incrementarDias(dataInicio, 2)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 4), CalendarUtil.incrementarDias(dataInicio, 7)));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 1)));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 5), CalendarUtil.incrementarDias(dataInicio, 6)));
		
		datas.clear();
		datas.add(new Pair<Date, Date>(dataInicio, CalendarUtil.incrementarDias(dataInicio, 2)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 4), null));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 1)));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 5), CalendarUtil.incrementarDias(dataInicio, 6)));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 5), null));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_VariosPeriodosSemGap_False(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, CalendarUtil.incrementarDias(dataInicio, 2)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 3), CalendarUtil.incrementarDias(dataInicio, 7)));
		
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), dataInicio));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, -1), null));
		assertFalse(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 8)));
	}
	
	@Test
	public void isInicioFimContidoPeriodos_VariosPeriodosSemGap_True(){
		Date dataInicio = CalendarUtil.criarData(1,  1,  2015);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date,Date>>();
		datas.add(new Pair<Date, Date>(dataInicio, CalendarUtil.incrementarDias(dataInicio, 2)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 3), CalendarUtil.incrementarDias(dataInicio, 7)));
		datas.add(new Pair<Date, Date>(CalendarUtil.incrementarDias(dataInicio, 7), null));
		
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, dataInicio, CalendarUtil.incrementarDias(dataInicio, 7)));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), null));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 4), null));
		assertTrue(PeriodoUtil.isInicioFimContidoPeriodos(datas, CalendarUtil.incrementarDias(dataInicio, 1), CalendarUtil.incrementarDias(dataInicio, 5)));
	}
	
	@Test
	public void isDataContidoPeriodoDescartandoHoras_DeveRetornarTrue(){
		Pair<Date, Date> pair = new Pair<Date, Date>(new Date(), null);
		assertTrue(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(new Date(), pair));
		assertTrue(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(CalendarUtil.incrementarDias(new Date(), 2), pair));
		pair.setSecond(CalendarUtil.incrementarDias(new Date(), 5));
		assertTrue(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(CalendarUtil.incrementarDias(new Date(), 4), pair));
		assertTrue(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(CalendarUtil.incrementarDias(new Date(), 5), pair));
	}
	
	@Test
	public void isDataContidoPeriodoDescartandoHoras_DeveRetornarFalse(){
		Pair<Date, Date> pair = new Pair<Date, Date>(new Date(), null);
		assertFalse(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(CalendarUtil.incrementarDias(new Date(), -1), pair));
		pair.setSecond(CalendarUtil.incrementarDias(new Date(), 5));
		assertFalse(PeriodoUtil.isDataContidoPeriodoDescartandoHoras(CalendarUtil.incrementarDias(new Date(), 6), pair));
	}
	
	@Test
	public void isAnoContidoPeriodo_DeveRetornarTrue(){
		Pair<Date, Date> pair = new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 2015), null);
		assertTrue(PeriodoUtil.isAnoContidoPeriodo(2015, pair));
		pair.setSecond(CalendarUtil.criarData(1,1,2017));
		assertTrue(PeriodoUtil.isAnoContidoPeriodo(2015, pair));
		assertTrue(PeriodoUtil.isAnoContidoPeriodo(2016, pair));
		assertTrue(PeriodoUtil.isAnoContidoPeriodo(2017, pair));
	}
	
	@Test
	public void isAnoContidoPeriodo_DeveRetornarFalse(){
		Pair<Date, Date> pair = new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 2015), null);
		assertFalse(PeriodoUtil.isAnoContidoPeriodo(2014, pair));
		pair.setSecond(CalendarUtil.criarData(1,1,2017));
		assertFalse(PeriodoUtil.isAnoContidoPeriodo(2014, pair));
		assertFalse(PeriodoUtil.isAnoContidoPeriodo(2018, pair));
	}
	
	@Test
	public void getTimeOrMaxLong_NotEmptyValue_LongTime(){
		Date data = new Date();
		assertEquals(data.getTime(), PeriodoUtil.getTimeOrMaxLong(data));
	}
	
	@Test
	public void getTimeOrMaxLong_EmptyValue_MaxLong(){
		assertEquals(Long.MAX_VALUE, PeriodoUtil.getTimeOrMaxLong(null));
	}
	
	@Test
	public void getTimeOrMaxLongDescartandoHoras_NotEmptyValue_LongTime(){
		Date data = new Date();
		assertEquals(CalendarUtil.descartarHoras(data).getTime(), PeriodoUtil.getTimeOrMaxLongDescartandoHoras(data));
	}
	
	@Test
	public void getTimeOrMaxLongDescartandoHoras_EmptyValue_MaxLong(){
		assertEquals(Long.MAX_VALUE, PeriodoUtil.getTimeOrMaxLongDescartandoHoras(null));
	}
	
	@Test
	public void getQtdHoras_quando1DiaDeDiferenca_entaoRetorna24(){
		assertTrue(24 == PeriodoUtil.getQuantidadeHoras(CalendarUtil.criarData(1,1,2010), CalendarUtil.criarData(2,1,2010)));
	}
	
	@Test
	public void getPeriodoContinuo_quandoDatasSaoContinua_entaoRetornaUnicaData(){
		List<Pair<Date, Date>> datas = new ArrayList<>();
		Pair<Date, Date> data1 = new Pair<>(CalendarUtil.criarData(1,1,2010), CalendarUtil.criarData(2,1,2010));
		Pair<Date, Date> data2 = new Pair<>(CalendarUtil.criarData(3,1,2010), CalendarUtil.criarData(4,1,2010));
		Pair<Date, Date> dataRetorno = new Pair<>(data1.getFirst(), data2.getSecond());
			
		datas.add(data1);
		datas.add(data2);
		
		assertTrue(PeriodoUtil.getPeriodoContinuo(datas).contains(dataRetorno));
	}
	
	@Test
	public void getPeriodoContinuo_quandoDataFimENull_entaoRetornaUnicaData(){
		List<Pair<Date, Date>> datas = new ArrayList<>();
		Pair<Date, Date> data1 = new Pair<>(CalendarUtil.criarData(1,1,2010), CalendarUtil.criarData(2,1,2010));
		Pair<Date, Date> data2 = new Pair<>(CalendarUtil.criarData(3,1,2010), null);
		Pair<Date, Date> dataRetorno = new Pair<>(data1.getFirst(), data2.getSecond());
			
		datas.add(data1);
		datas.add(data2);
		List<Pair<Date, Date>> retorno = PeriodoUtil.getPeriodoContinuo(datas);
		
		assertTrue(retorno.get(0).equals(dataRetorno));
	}
	
	@Test
	public void getPeriodoContinuo_quandoDatasNaoSaoContinuas_entaoRetornaMesmaEntrada(){
		List<Pair<Date, Date>> datas = new ArrayList<>();
		Pair<Date, Date> data1 = new Pair<>(CalendarUtil.criarData(1,1,2010), CalendarUtil.criarData(2,1,2010));
		Pair<Date, Date> data2 = new Pair<>(CalendarUtil.criarData(4,1,2010), CalendarUtil.criarData(5,1,2010));
			
		datas.add(data1);
		datas.add(data2);
		
		List<Pair<Date, Date>> retorno = PeriodoUtil.getPeriodoContinuo(datas);
		
		
		assertTrue(retorno.contains(data1));
		assertTrue(retorno.contains(data2));
	}
	
	@Test
	public void getPeriodoContinuo_quando2IntervalosDeDatasNaoSaoContinuas_entaoRetorna2ParesDeDatas(){
		List<Pair<Date, Date>> datas = new ArrayList<>();
		Pair<Date, Date> data1 = new Pair<>(CalendarUtil.criarData(1,1,2010), CalendarUtil.criarData(2,1,2010));
		Pair<Date, Date> data2 = new Pair<>(CalendarUtil.criarData(3,1,2010), CalendarUtil.criarData(4,1,2010));
		Pair<Date, Date> data3 = new Pair<>(CalendarUtil.criarData(6,1,2010), CalendarUtil.criarData(7,1,2010));
		Pair<Date, Date> data4 = new Pair<>(CalendarUtil.criarData(8,1,2010), null);
			
		datas.add(data1);
		datas.add(data2);
		datas.add(data3);
		datas.add(data4);
		
		Pair<Date, Date> dataRetorno1 = new Pair<>(data1.getFirst(), data2.getSecond());
		Pair<Date, Date> dataRetorno2 = new Pair<>(data3.getFirst(), data4.getSecond());
		
		List<Pair<Date, Date>> retorno = PeriodoUtil.getPeriodoContinuo(datas);
		
		assertTrue(retorno.contains(dataRetorno1));
		assertTrue(retorno.contains(dataRetorno2));
	}
}
