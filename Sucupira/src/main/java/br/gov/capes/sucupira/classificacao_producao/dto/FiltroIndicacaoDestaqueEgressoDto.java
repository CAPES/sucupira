package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.List;

public class FiltroIndicacaoDestaqueEgressoDto {
	
	private boolean checkAnoBase;
	private List<Integer> anosBaseSelecionados;

	private boolean checkEgressos;
	private List<Long> idsEgressosSelecionados;
	
	private boolean checkAnoTitulacao;
	private Integer anoTitulacao;

	private boolean checkNivel;
	private Long nivel;
	
	private boolean checkPeriodo;
	private Long periodo;
	
	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}
	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}
	public List<Integer> getAnosBaseSelecionados() {
		return anosBaseSelecionados;
	}
	public void setAnosBaseSelecionados(List<Integer> anosBaseSelecionados) {
		this.anosBaseSelecionados = anosBaseSelecionados;
	}
	public boolean isCheckEgressos() {
		return checkEgressos;
	}
	public void setCheckEgressos(boolean checkEgressos) {
		this.checkEgressos = checkEgressos;
	}
	public List<Long> getIdsEgressosSelecionados() {
		return idsEgressosSelecionados;
	}
	public void setIdsEgressosSelecionados(List<Long> idsEgressosSelecionados) {
		this.idsEgressosSelecionados = idsEgressosSelecionados;
	}
	public boolean isCheckAnoTitulacao() {
		return checkAnoTitulacao;
	}
	public void setCheckAnoTitulacao(boolean checkAnoTitulacao) {
		this.checkAnoTitulacao = checkAnoTitulacao;
	}
	public Integer getAnoTitulacao() {
		return anoTitulacao;
	}
	public void setAnoTitulacao(Integer anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}
	public boolean isCheckNivel() {
		return checkNivel;
	}
	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}
	public Long getNivel() {
		return nivel;
	}
	public void setNivel(Long nivel) {
		this.nivel = nivel;
	}
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	public Long getPeriodo() {
		return periodo;
	}
	public void setPeriodo(Long periodo) {
		this.periodo = periodo;
	}

	

}
