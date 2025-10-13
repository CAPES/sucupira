package br.gov.capes.sucupira.qualis.relatorio;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;


/**
 * Estrutura usada no relatório de histórico de classificação de veículos.
 * 
 * @author Alysson Lima
 *
 */
public class DadosRelatorioHistoricoClassificacao {

	private VeiculoPublicacao veiculo;
	
	private String area;
	
	/** Variáveis responsáveis por armazenar o estrato para visualização em html. 
	 * A primeira é o ano final do evento de classificação e as demais são os anos anterioes */
	private String estrato1;
	private String estrato2;
	private String estrato3;
	private String estrato4;
	private String estrato5;
		
	public DadosRelatorioHistoricoClassificacao(){
		veiculo = new VeiculoPublicacao();
		veiculo.inicializaDados();
	}
	
	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}

	public String getIdentificadorVeiculo(){
		return !veiculo.getIdentificador().getCodigo().trim().equals("\" \"") ? 
				veiculo.getIdentificador().getCodigo().trim() : " - ";
	}
	
	public String getTituloVeiculo(){
		return veiculo.getTitulo();
	}
	
	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getEstrato1() {
		return ValidatorUtil.isNotEmpty(estrato1) ? estrato1 : " - ";
	}

	public void setEstrato1(String estrato1) {
		this.estrato1 = estrato1;
	}

	public String getEstrato2() {
		return ValidatorUtil.isNotEmpty(estrato2) ? estrato2 : " - ";
	}

	public void setEstrato2(String estrato2) {
		this.estrato2 = estrato2;
	}

	public String getEstrato3() {
		return ValidatorUtil.isNotEmpty(estrato3) ? estrato3 : " - ";
	}

	public void setEstrato3(String estrato3) {
		this.estrato3 = estrato3;
	}

	public String getEstrato4() {
		return ValidatorUtil.isNotEmpty(estrato4) ? estrato4 : " - ";
	}

	public void setEstrato4(String estrato4) {
		this.estrato4 = estrato4;
	}

	public String getEstrato5() {
		return ValidatorUtil.isNotEmpty(estrato5) ? estrato5 : " - ";
	}

	public void setEstrato5(String estrato5) {
		this.estrato5 = estrato5;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + getVeiculo().getId());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null || ((DadosRelatorioHistoricoClassificacao)obj).getVeiculo() == null)
			return false;
		
		if(this.getVeiculo() == null)
			return false;
		
		if(obj instanceof DadosRelatorioHistoricoClassificacao){
			if(this.getVeiculo().getId() != 0)
				return ((DadosRelatorioHistoricoClassificacao)obj).getVeiculo().getId() == this.getVeiculo().getId();
		}
		
		return false;
	}
	
}