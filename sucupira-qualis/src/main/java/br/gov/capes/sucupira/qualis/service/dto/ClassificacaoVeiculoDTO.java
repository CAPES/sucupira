package br.gov.capes.sucupira.qualis.service.dto;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ClassificacaoVeiculoDTO {
	
	@XmlElement(required=true)
	private Long idVeiculo;
	
	@XmlElement(required=true)
	private String issn;
	
	@XmlElement(required=true)
	private String veiculo;
	
	@XmlElement(required=true)
	private String area;
	
	@XmlElement(required=false)
	private String estrato;
	
	@XmlElement(required=false)
	private ProducaoDTO producao;
	
	@XmlElementRef(required=true)
	private List<ProducaoDTO> producoes;
	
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

	public String getEstrato() {
		return estrato;
	}

	public void setEstrato(String estrato) {
		this.estrato = estrato;
	}

	public ProducaoDTO getProducao() {
		return producao;
	}

	public void setProducao(ProducaoDTO producao) {
		this.producao = producao;
	}

	public List<ProducaoDTO> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<ProducaoDTO> producoes) {
		this.producoes = producoes;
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
		
		if(obj instanceof ClassificacaoVeiculoDTO){
			if(this.getIdVeiculo() != 0)
				return ((ClassificacaoVeiculoDTO)obj).getIdVeiculo().equals(this.getIdVeiculo()) 
					&& ((ClassificacaoVeiculoDTO)obj).getArea().equals(this.getArea());
		}
		
		return false;
	}
	
	@Override
	public String toString() {
		String descricao = "===== Produção =====\n";
		descricao += producao.getId() + " - " + producao.getNome() + "\n";
		
		descricao += "===== Classificação do Veículo =====\n";
		descricao += "(" + issn + ") " + veiculo + " - " + estrato + " - " + area + "\n";
		
		return descricao;
	}
	
}