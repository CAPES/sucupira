package br.gov.capes.sucupira.qualis.relatorio;

import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class DadosVeiculoExtracao {
	
	private final String SIM = "SIM";
	
	private final String NAO = "NAO";
	
	private long idVeiculo;
	
	private long idVeiculoUnificado;
	
	private String issn;
	
	private String issnL;
	
	private String titulo;
	
	private String estrato;
	
	private String periodico;
	
	public boolean isPeriodico(){
		if(periodico.equals(NAO))
			return false;
		else if(periodico.equals(SIM))
			return true;
		
		return false;
	}
	
	public void verificaEstratosPeriodico(){
		if(ValidatorUtil.isNotEmpty(periodico)){
			periodico = StringUtil.trim(periodico);
			periodico = StringUtil.upperCase(periodico);
			periodico = StringUtil.normaliza(periodico);
			
			if(!isPeriodico())
				estrato = new String();
		}else{
			if(ValidatorUtil.isNotEmpty(estrato)){
				periodico = SIM;
			}else{
				estrato = new String();
				periodico = NAO;
			}
		}
	}

	public long getIdVeiculo() {
		return idVeiculo;
	}

	public void setIdVeiculo(long idVeiculo) {
		this.idVeiculo = idVeiculo;
	}

	public long getIdVeiculoUnificado() {
		return idVeiculoUnificado;
	}

	public void setIdVeiculoUnificado(long idVeiculoUnificado) {
		this.idVeiculoUnificado = idVeiculoUnificado;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getIssnL() {
		return issnL;
	}

	public void setIssnL(String issnL) {
		this.issnL = issnL;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getEstrato() {
		return estrato;
	}

	public void setEstrato(String estrato) {
		this.estrato = estrato;
	}

	public String getPeriodico() {
		return periodico;
	}

	public void setPeriodico(String periodico) {
		this.periodico = periodico;
	}
	
}