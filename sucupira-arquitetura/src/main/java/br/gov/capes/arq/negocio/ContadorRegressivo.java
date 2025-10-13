package br.gov.capes.arq.negocio;

import java.util.Calendar;
import java.util.Date;

import br.gov.capes.arq.util.StringUtil;

/**
 * Classe que representa um contador regressivo que pode ser utilizado com base em qualquer data limite.
 * Tem como opções base o retorno de dias restantes, horas restantes e suas respectivas formatações.
 * @author Thiago Adelino
 *
 */
public class ContadorRegressivo {
	
	private Date dataLimite;
	
	public ContadorRegressivo(Date dataLimite){
		this.dataLimite = dataLimite;
	}
	
	public Date getDataLimite(){
		return this.dataLimite;
	}

	public String getHorasEMinutos() {
		if(dataLimite == null)
			return null;
		
		Date dataAtual = new Date();
		
		if(dataAtual.after(dataLimite))
			return null;
		
		long diferencaLong = desconsideraSegundosEMilissegundos(dataLimite).getTime() - desconsideraSegundosEMilissegundos(dataAtual).getTime();
		
		long diferencaMinutos = diferencaLong / (60 * 1000) % 60;
		long diferencaHoras = diferencaLong / (60 * 60 * 1000) % 24;
		
		String strMinutos = StringUtil.completaZeros(diferencaMinutos, 2);
		String strHoras = String.valueOf(diferencaHoras);
		
		return strHoras + ":" + strMinutos;
	}

	public Long getDiasRestantes() {
		if(dataLimite == null)
			return null;
		
		Date dataAtual = new Date();
		
		if(dataAtual.after(dataLimite))
			return null;
		
		long diferencaLong = desconsideraSegundosEMilissegundos(dataLimite).getTime() - desconsideraSegundosEMilissegundos(dataAtual).getTime();
		
		long diferencaDias = diferencaLong / (24 * 60 * 60 * 1000);
		
		return diferencaDias;
	}
	
	public static Date desconsideraSegundosEMilissegundos(Date data){
		if(data == null)
			return null;
		
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		c.set(Calendar.SECOND, 59);
		c.set(Calendar.MILLISECOND, 0);
		
		return c.getTime();
	}
}
