package br.gov.capes.sucupira.qualis.relatorio;

import java.util.List;

import br.gov.capes.arq.helper.Pair;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosRelatorioVeiculo {
	
	private Long idVeiculo;
	
	private String issn;
	
	private String veiculo;
	
	private Long idArea;

	private String area;
	
	private String classificacao;
	
	private List<Pair<Long, String>> producoes;
	
	private Integer qtdProducoes;

	public Long getIdVeiculo() {
		return idVeiculo;
	}

	public void setIdVeiculo(Long idVeiculo) {
		this.idVeiculo = idVeiculo;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(String veiculo) {
		this.veiculo = veiculo;
	}

	public Long getIdArea() {
		return idArea;
	}

	public void setIdArea(Long idArea) {
		this.idArea = idArea;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(String classificacao) {
		this.classificacao = classificacao;
	}

	public List<Pair<Long, String>> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Pair<Long, String>> producoes) {
		this.producoes = producoes;
	}

	public Integer getQtdProducoes() {
		return qtdProducoes;
	}

	public void setQtdProducoes(Integer qtdProducoes) {
		this.qtdProducoes = qtdProducoes;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DadosRelatorioVeiculo){
			if(this.getIdVeiculo() != 0)
				return ((DadosRelatorioVeiculo)obj).getIdVeiculo().equals(this.getIdVeiculo());
		}
		
		return false;
	}
	
}