package br.gov.capes.sucupira.qualis.relatorio;



/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class DadosQuantitativoVeiculoProducoes {
	
	private Long idVeiculo;
	
	private String issn;
	
	private String veiculo;

	private String area;
	
	private String classificacao;
	
	private Integer qtdProducoes;
	
	private String jcr;
	
	private String sjr;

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

	public Integer getQtdProducoes() {
		return qtdProducoes;
	}

	public void setQtdProducoes(Integer qtdProducoes) {
		this.qtdProducoes = qtdProducoes;
	}
	
	public String getJcr() {
		return jcr;
	}

	public void setJcr(String jcr) {
		this.jcr = jcr;
	}

	public String getSjr() {
		return sjr;
	}

	public void setSjr(String sjr) {
		this.sjr = sjr;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + idVeiculo);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DadosQuantitativoVeiculoProducoes){
			if(this.getIdVeiculo() != 0)
				return ((DadosQuantitativoVeiculoProducoes)obj).getIdVeiculo().equals(this.getIdVeiculo());
		}
		
		return false;
	}
	
}