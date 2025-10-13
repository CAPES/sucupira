package br.gov.capes.sucupira.avaliacao.dto;

import java.util.Date;
import java.util.List;

import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;

/**
 * Utilizada para centralizar as informacoes dos filtros da consulta 
 *
 */
public class FiltroFichaAvaliacaoProgramaDTO {
	private List<Long> idIes;
	private String nomePrograma;
	private Long idModalidade;
	private Long idPeriodo;
	private Long idEtapa;
	private long idTipo;
	private List<Long> idsSituacaoPreenchimento;
	private List<Long> areaAvaliacao;
	private boolean somenteReconsideracao;
	private Boolean emAssociacao; 
	private OperadorComparacao operadorDataInicio;
	private Date dataInicio;
	private OperadorComparacao operadorQntColeta;
	private Long qntColeta;
	private List<String> notasAtual;
	private List<String> notasAvaliacao;
	private List<Long> idsSituacaoAvaliacaoPrograma;
	
		
	
	public List<Long> getIdIes() {
		return idIes;
	}
	public void setIdIes(List<Long> idIes) {
		this.idIes = idIes;
	}
	public String getNomePrograma() {
		return nomePrograma;
	}
	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}
	public Long getIdModalidade() {
		return idModalidade;
	}
	public void setIdModalidade(Long idModalidade) {
		this.idModalidade = idModalidade;
	}
	public Long getIdPeriodo() {
		return idPeriodo;
	}
	public void setIdPeriodo(Long idPeriodo) {
		this.idPeriodo = idPeriodo;
	}
	public Long getIdEtapa() {
		return idEtapa;
	}
	public void setIdEtapa(Long idEtapa) {
		this.idEtapa = idEtapa;
	}
	public long getIdTipo() {
		return idTipo;
	}
	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}
	public List<Long> getIdsSituacaoPreenchimento() {
		return idsSituacaoPreenchimento;
	}
	public void setIdsSituacaoPreenchimento(List<Long> idsSituacaoPreenchimento) {
		this.idsSituacaoPreenchimento = idsSituacaoPreenchimento;
	}
	public List<Long> getAreaAvaliacao() {
		return areaAvaliacao;
	}
	public void setAreaAvaliacao(List<Long> areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	public boolean isSomenteReconsideracao() {
		return somenteReconsideracao;
	}
	public void setSomenteReconsideracao(boolean somenteReconsideracao) {
		this.somenteReconsideracao = somenteReconsideracao;
	}
	public Boolean getEmAssociacao() {
		return emAssociacao;
	}
	public void setEmAssociacao(Boolean emAssociacao) {
		this.emAssociacao = emAssociacao;
	}
	public OperadorComparacao getOperadorDataInicio() {
		return operadorDataInicio;
	}
	public void setOperadorDataInicio(OperadorComparacao operadorDataInicio) {
		this.operadorDataInicio = operadorDataInicio;
	}
	public Date getDataInicio() {
		return dataInicio;
	}
	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}
	public OperadorComparacao getOperadorQntColeta() {
		return operadorQntColeta;
	}
	public void setOperadorQntColeta(OperadorComparacao operadorQntColeta) {
		this.operadorQntColeta = operadorQntColeta;
	}
	public Long getQntColeta() {
		return qntColeta;
	}
	public void setQntColeta(Long qntColeta) {
		this.qntColeta = qntColeta;
	}
	public List<String> getNotasAtual() {
		return notasAtual;
	}
	public void setNotasAtual(List<String> notasAtual) {
		this.notasAtual = notasAtual;
	}
	public List<String> getNotasAvaliacao() {
		return notasAvaliacao;
	}
	public void setNotasAvaliacao(List<String> notasAvaliacao) {
		this.notasAvaliacao = notasAvaliacao;
	}
	public List<Long> getIdsSituacaoAvaliacaoPrograma() {
		return idsSituacaoAvaliacaoPrograma;
	}
	public void setIdsSituacaoAvaliacaoPrograma(List<Long> idsSituacaoAvaliacaoPrograma) {
		this.idsSituacaoAvaliacaoPrograma = idsSituacaoAvaliacaoPrograma;
	}
	
}
