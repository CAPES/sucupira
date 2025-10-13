package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.List;

import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;

public class TratadorDiscentesColetaBolsa {

    private List<AddDiscente> listaAddDiscentes;
    private int anoBase;
    private InformacoesContextoEnvioColeta info;

	public List<AddDiscente> getListaAddDiscentes() {
		return listaAddDiscentes;
	}
	public void setListaAddDiscentes(List<AddDiscente> listaAddDiscentes) {
		this.listaAddDiscentes = listaAddDiscentes;
	}
	public int getAnoBase() {
		return anoBase;
	}
	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}
	public InformacoesContextoEnvioColeta getInfo() {
		return info;
	}
	public void setInfo(InformacoesContextoEnvioColeta info) {
		this.info = info;
	}    
}
