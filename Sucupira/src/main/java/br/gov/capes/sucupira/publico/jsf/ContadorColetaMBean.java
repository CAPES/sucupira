package br.gov.capes.sucupira.publico.jsf;

import java.util.Date;
import java.util.List;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.negocio.ContadorRegressivo;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

@Named
@ViewScoped
public class ContadorColetaMBean extends BaseConsultaPublicaMBean<CalendarioEvento> {
	
	private ContadorRegressivo contadorColeta;
	
	public ContadorColetaMBean() throws DAOException{
		reset();
		carregaDadosCalendario();
	}
	
	private void reset(){
		contadorColeta = null;
	}
	
	private void carregaDadosCalendario() throws DAOException, ConfiguracaoAmbienteException{
		
		if(!isParametroContadorHabilitado()){
			reset();
			return;
		}
		if(contadorColeta!=null)
			return;
		
		Date dataFim = getMaiorDataFim(getDao(ClientelaDetalhePeriodoDao.class).findAtivosByEvento(Evento.COLETA_INFORMACAO));
		
		if(dataFim!=null)
			contadorColeta = new ContadorRegressivo(dataFim);
	}
	
	private Date getMaiorDataFim(List<ClientelaDetalhePeriodo> calendarios){
		Date dataFim = null;
		
		for(ClientelaDetalhePeriodo ce: calendarios){
			if(dataFim == null)
				dataFim = ce.getDataFim();
			
			if(ce.getDataFim().after(dataFim))
				dataFim = ce.getDataFim();
		}
		return dataFim;
	}
	
	public Long getDiasParaEnvioColeta(){
		if(!isParametroContadorHabilitado()){
			reset();
			return null;
		}
		if(contadorColeta == null)
			return null;
		return contadorColeta.getDiasRestantes();
	}
	
	public String getTempoRestanteEnvioColeta(){
		if(!isParametroContadorHabilitado()){
			reset();
			return null;
		}

		if(contadorColeta == null)
			return null;
		
		if(getDiasParaEnvioColeta() == 0)
			return contadorColeta.getHorasEMinutos();
		
		return String.valueOf(contadorColeta.getDiasRestantes());			
	}
	
	public String getTextoSuperior(){
		if(getDiasParaEnvioColeta() > 1)
			return "Faltam";
		if(getDiasParaEnvioColeta() == 1)
			return "Falta";
		
		return "Faltam";
	}
	
	public String getLabelTexto(){
		if(getDiasParaEnvioColeta() > 1)
			return "Dias";
		if(getDiasParaEnvioColeta() == 1)
			return "Dia";
		return "Horas";
	}
	
	public String getTextoInferior(){
		if(getDiasParaEnvioColeta()==null)
			return "";
		return "para o envio";
	}
	
	public String getTextoSuperiorIngles(){
		return "";
	}
	
	public String getLabelTextoIngles(){
		if(getDiasParaEnvioColeta() > 1)
			return "Days";
		if(getDiasParaEnvioColeta() == 1)
			return "Day";
		return "Hours";
	}
	
	public String getTextoInferiorIngles(){
		if(getDiasParaEnvioColeta()==null)
			return "";
		return "left to fill out the forms";
	}
	
	public boolean isExibeContador(){
		if(!isParametroContadorHabilitado())
			return false;
		return !(getDiasParaEnvioColeta() == null ||getTempoRestanteEnvioColeta() == null);
	}
	
	public boolean isParametroContadorHabilitado(){
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_CONTADOR_COLETA_PUBLICO);
	}
}