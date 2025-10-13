package br.gov.capes.sucupira.publico.jsf;

import java.util.Calendar;
import java.util.GregorianCalendar;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.TempoOperacaoDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.helper.StatusSistemaHelper;

@Named
@RequestScoped
public class StatusSistemaMBean {
	
	private static final String URL_CONSULTA_PESSOA_PROGRAMA = "formImportarProducao.jsf";
	
	private static final String URL_CONSULTA_PESSOA_FORA_PROGRAMA = "formBuscaPessoa.jsf";
	
	
	private static final String OK = "OK";
	
	private static final String FALHA = "FALHA";
	
	private StatusSistemaHelper helper;
	
	@Inject
	private TempoOperacaoDao tempoOperacaoDao;
	
	public StatusSistemaMBean() {
		helper = new StatusSistemaHelper();
	}
	
	public String getStatusBDOracle(){
		if (helper.isStatusOkBDOracle())
			return OK;
		return FALHA;
	}

	public String getStatusBDPostgres(){
		if (helper.isStatusOkBDPostgres())
			return OK;
		return FALHA;
	}
	
	public String getStatusCadastroPessoas(){
		if (helper.isStatusOkCadastroPessoas())
			return OK;
		return FALHA;
	}
	
	public String getStatusCadastroDocumentos(){
		if (helper.isStatusOkCadastroDocumentos())
			return OK;
		return FALHA;
	}
	
	public String getStatusSSO(){
		if (helper.isStatusOkSSO())
			return OK;
		return FALHA;
	}
	
	public String getStatusPeriodicos(){
		if (helper.isStatusOkPeriodicos())
			return OK;
		return FALHA;
	}
	
	public String getStatusLattes(){
		if (helper.isStatusOkLattes())
			return OK;
		return FALHA;
	}
	
	public String getStatusSeguranca(){
		if (helper.isStatusOkSeguranca())
			return OK;
		return FALHA;
	}
	
	public String getStatusSCPB(){
		if (helper.isStatusOkSCPB())
			return OK;
		return FALHA;
	}
	
	public String getMediaConsultaPessoasLattes(Calendar data) {
		
		String tempo = getMediaConsulta(data, URL_CONSULTA_PESSOA_PROGRAMA);
		
		while(ValidatorUtil.isEmpty(tempo)) {
			int idx = -1;
			
			if(ValidatorUtil.isEmpty(data))
				data = new GregorianCalendar();
			
			data.add(Calendar.DAY_OF_MONTH , idx); 
			tempo = getMediaConsulta(data, URL_CONSULTA_PESSOA_PROGRAMA);
		}
		
		return formatarTempo(tempo);
	}
	
	public String getMediaConsultaPessoasForaLattes(Calendar data) {
		
		String tempo = getMediaConsulta(data, URL_CONSULTA_PESSOA_FORA_PROGRAMA);
		
		while(ValidatorUtil.isEmpty(tempo)) {
			int idx = -1;
			
			if(ValidatorUtil.isEmpty(data))
				data = new GregorianCalendar();
			
			data.add(Calendar.DAY_OF_MONTH , idx); 
			tempo = getMediaConsulta(data, URL_CONSULTA_PESSOA_FORA_PROGRAMA);
		}
		
		return formatarTempo(tempo);
	}

	private String getMediaConsulta(Calendar data, String url) {
		return tempoOperacaoDao.getMediaByUrl(url, data == null ? new GregorianCalendar() : data);
	}
	
	private String formatarTempo(String tempo) {
		String t2 = tempo.substring(tempo.indexOf(".")+1);
		return tempo.substring(0, tempo.indexOf(".")+1) + (t2.length() > 3 ? t2.substring(0, 3) : t2) + "s";
	}
	
}
