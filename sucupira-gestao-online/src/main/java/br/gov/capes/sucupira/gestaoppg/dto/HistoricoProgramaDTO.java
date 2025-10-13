package br.gov.capes.sucupira.gestaoppg.dto;

import java.util.Date;

/**
 * DTO para histórico de alteração de programa
 * 
 * @author Jusabe Samuel
 *
 */
public class HistoricoProgramaDTO {

	private String nomeResponsavel;
	
	private String movimentacao;
	
	private String descricao;
	
	private Date data;
	
	private Date dataSituacao;

	public String getNomeResponsavel() {
		return nomeResponsavel;
	}

	public void setNomeResponsavel(String nomeResponsavel) {
		this.nomeResponsavel = nomeResponsavel;
	}

	public String getMovimentacao() {
		return movimentacao;
	}

	public void setMovimentacao(String movimentacao) {
		this.movimentacao = movimentacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}
}
