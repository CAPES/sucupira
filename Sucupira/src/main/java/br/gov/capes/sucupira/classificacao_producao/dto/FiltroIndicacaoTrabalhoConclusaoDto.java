package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.Date;
import java.util.List;

public class FiltroIndicacaoTrabalhoConclusaoDto {
	
	
	private boolean checkAnoBase;
	private List<Integer> anoBase;
	
	private boolean checkTitulo;
	private String titulo;
	
	private boolean checkAutor;
	private String autor;
	
	private boolean checkOrientador;
	private String orientador;
	
	private boolean checkTipoProducao;
	private List<Long> tipoProducao;
	
	private boolean checkSubtipo;
	private List<Long> subtipo;
	
	private boolean checkArea;
	private Long areaConcentracao;
	
	private boolean checkLinha;
	private Long linhaPesquisa;
	
	private boolean checkProjeto;
	private Long projetoPesquisa;
	
	private boolean checkPeriodo;
	private Date inicioPeriodo;
	private Date fimPeriodo;
	
	
	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}
	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}
	public List<Integer> getAnoBase() {
		return anoBase;
	}
	public void setAnoBase(List<Integer> anoBase) {
		this.anoBase = anoBase;
	}
	public boolean isCheckTitulo() {
		return checkTitulo;
	}
	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}
	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	public boolean isCheckAutor() {
		return checkAutor;
	}
	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}
	public String getAutor() {
		return autor;
	}
	public void setAutor(String autor) {
		this.autor = autor;
	}
	public boolean isCheckOrientador() {
		return checkOrientador;
	}
	public void setCheckOrientador(boolean checkOrientador) {
		this.checkOrientador = checkOrientador;
	}
	public String getOrientador() {
		return orientador;
	}
	public void setOrientador(String orientador) {
		this.orientador = orientador;
	}
	public boolean isCheckTipoProducao() {
		return checkTipoProducao;
	}
	public void setCheckTipoProducao(boolean checkTipoProducao) {
		this.checkTipoProducao = checkTipoProducao;
	}
	public List<Long> getTipoProducao() {
		return tipoProducao;
	}
	public void setTipoProducao(List<Long> tipoProducao) {
		this.tipoProducao = tipoProducao;
	}
	public boolean isCheckSubtipo() {
		return checkSubtipo;
	}
	public void setCheckSubtipo(boolean checkSubtipo) {
		this.checkSubtipo = checkSubtipo;
	}
	public List<Long> getSubtipo() {
		return subtipo;
	}
	public void setSubtipo(List<Long> subtipo) {
		this.subtipo = subtipo;
	}
	public boolean isCheckArea() {
		return checkArea;
	}
	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}
	public Long getAreaConcentracao() {
		return areaConcentracao;
	}
	public void setAreaConcentracao(Long areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}
	public boolean isCheckLinha() {
		return checkLinha;
	}
	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}
	public Long getLinhaPesquisa() {
		return linhaPesquisa;
	}
	public void setLinhaPesquisa(Long linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}
	public boolean isCheckProjeto() {
		return checkProjeto;
	}
	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}
	public Long getProjetoPesquisa() {
		return projetoPesquisa;
	}
	public void setProjetoPesquisa(Long projetoPesquisa) {
		this.projetoPesquisa = projetoPesquisa;
	}
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	public Date getInicioPeriodo() {
		return inicioPeriodo;
	}
	public void setInicioPeriodo(Date inicioPeriodo) {
		this.inicioPeriodo = inicioPeriodo;
	}
	public Date getFimPeriodo() {
		return fimPeriodo;
	}
	public void setFimPeriodo(Date fimPeriodo) {
		this.fimPeriodo = fimPeriodo;
	}


}
