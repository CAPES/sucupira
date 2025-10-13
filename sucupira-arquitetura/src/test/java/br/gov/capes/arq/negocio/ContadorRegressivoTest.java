package br.gov.capes.arq.negocio;

import static org.junit.Assert.assertEquals;

import java.util.Date;

import org.apache.commons.lang.time.DateUtils;
import org.junit.Test;

import br.gov.capes.arq.util.CalendarUtil;


public class ContadorRegressivoTest {
	
	@Test
	public final void getHoraEMinutoRestantes_DataLimiteNull_retornaNull(){
		
		ContadorRegressivo c = new ContadorRegressivo(null);
		assertEquals(c.getHorasEMinutos(), null);
	}
	@Test
	public void getDiasRestantes_DataLimiteNull_retornaNull(){
		
		ContadorRegressivo c = new ContadorRegressivo(null);
		assertEquals(null, c.getDiasRestantes());
	}
	@Test
	public void getHorasEMinutosRestantes_DataLimiteAnteriorDataAtual_retornaNull(){
		
		ContadorRegressivo c = new ContadorRegressivo(CalendarUtil.decrementarDias(5));
		assertEquals(null, c.getHorasEMinutos());
	}
	@Test
	public void getDiasRestantes_DataLimiteAnteriorDataAtual_retornaNull(){
		
		ContadorRegressivo c = new ContadorRegressivo(CalendarUtil.decrementarDias(5));
		assertEquals(null, c.getDiasRestantes());
	}
	@Test
	public void getHorasEMinutosRestantes_DataLimite1HoraE15MinutosPosteriorDataAtual_retorna1HoraE15Minutos(){
		
		Date data1Hora15Minutos = DateUtils.addMinutes(DateUtils.addHours(new Date(), 1), 15);
		ContadorRegressivo c = new ContadorRegressivo(data1Hora15Minutos);
		assertEquals("1:15", c.getHorasEMinutos());
	}
	@Test
	public void getDiasRestantes_DataLimite1HoraE15MinutosPosteriorDataAtual_retorna0Dias(){
		
		ContadorRegressivo c = new ContadorRegressivo(DateUtils.addMinutes(DateUtils.addHours(new Date(), 1), 15));
		assertEquals(new Long(0), c.getDiasRestantes());
	}
	@Test
	public void getHorasEMinutosRestantes_DataLimite1Dia1HoraE15MinutosPosteriorDataAtual_retorna1HoraE15Minutos(){
		
		ContadorRegressivo c = new ContadorRegressivo(DateUtils.addHours(DateUtils.addMinutes(DateUtils.addDays(new Date(), 1), 15), 1));
		assertEquals("1:15", c.getHorasEMinutos());
	}
	@Test
	public void getDiasRestantes_DataLimite1Dia1HoraE15MinutosPosteriorDataAtual_retorna1Dias(){
		
		Date data1Hora15Minutos = DateUtils.addDays(DateUtils.addMinutes(DateUtils.addHours(new Date(), 1), 15), 1);
		
		ContadorRegressivo c = new ContadorRegressivo(data1Hora15Minutos);
		assertEquals(new Long(1), c.getDiasRestantes());
	}
}
