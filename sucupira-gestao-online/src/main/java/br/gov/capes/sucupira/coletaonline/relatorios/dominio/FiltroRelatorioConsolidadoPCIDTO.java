package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.Date;

public class FiltroRelatorioConsolidadoPCIDTO {
	
	private String ano;
	
	private long idTipoProjeto;
	
	private long idIesReceptora;
	
	private String nomeIESPromotora;
	
	private Date dataInicio;
	
	private Date dataFim;
	
	private boolean ckeckAno;
	
	private boolean checkTipoProjeto;
	
	private boolean ckeckIesReceptora;
	
	private boolean checkPeriodo;

	public String getAno() {
		return ano;
	}

	public void setAno(String ano) {
		this.ano = ano;
	}

	public long getIdTipoProjeto() {
		return idTipoProjeto;
	}

	public void setIdTipoProjeto(long idTipoProjeto) {
		this.idTipoProjeto = idTipoProjeto;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public boolean isCkeckAno() {
		return ckeckAno;
	}

	public void setCkeckAno(boolean ckeckAno) {
		this.ckeckAno = ckeckAno;
	}

	public boolean isCheckTipoProjeto() {
		return checkTipoProjeto;
	}

	public void setCheckTipoProjeto(boolean checkTipoProjeto) {
		this.checkTipoProjeto = checkTipoProjeto;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public long getIdIesReceptora() {
		return idIesReceptora;
	}

	public void setIdIesReceptora(long idIesReceptora) {
		this.idIesReceptora = idIesReceptora;
	}

	public String getNomeIESPromotora() {
		return nomeIESPromotora;
	}

	public void setNomeIESPromotora(String nomeIESPromotora) {
		this.nomeIESPromotora = nomeIESPromotora;
	}

	public boolean isCkeckIesReceptora() {
		return ckeckIesReceptora;
	}

	public void setCkeckIesReceptora(boolean ckeckIesReceptora) {
		this.ckeckIesReceptora = ckeckIesReceptora;
	}
	
	

}
