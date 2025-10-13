package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.List;

public class DocenteQuantitativoDto {

	
	private Long id;
	
	private String nome;
	
	private List<Integer> anos;
	
	
	private Integer quantidadeProducoesADestacar;
	
	private Integer quantidadeProducoesDestacadas;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<Integer> getAnos() {
		return anos;
	}

	public void setAnos(List<Integer> anos) {
		this.anos = anos;
	}

	public Integer getQuantidadeProducoesADestacar() {
		return quantidadeProducoesADestacar;
	}

	public void setQuantidadeProducoesADestacar(Integer quantidadeProducoesADestacar) {
		this.quantidadeProducoesADestacar = quantidadeProducoesADestacar;
	}

	public Integer getQuantidadeProducoesDestacadas() {
		return quantidadeProducoesDestacadas;
	}

	public void setQuantidadeProducoesDestacadas(Integer quantidadeProducoesDestacadas) {
		this.quantidadeProducoesDestacadas = quantidadeProducoesDestacadas;
	}
	
	
	
	
}
