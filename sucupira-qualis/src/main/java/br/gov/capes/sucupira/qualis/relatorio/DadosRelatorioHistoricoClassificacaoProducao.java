package br.gov.capes.sucupira.qualis.relatorio;

import java.util.HashMap;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;


/**
 * Estrutura usada no relatório de histórico de classificação de produções
 * 
 * @author Igor Linnik
 *
 */
public class DadosRelatorioHistoricoClassificacaoProducao {

	private AddProducao producao;
	
	private String area;
	
	/** Variáveis responsáveis por armazenar o estrato para visualização em html. 
	 * A primeira é o ano final do evento de classificação e as demais são os anos anterioes */
	private String estrato1;
	private String estrato2;
	private String estrato3;
	private String estrato4;
	private String estrato5;
		
	public DadosRelatorioHistoricoClassificacaoProducao(){
		producao = new AddProducao();
		producao.setTransientsQualis(new HashMap<String,Object>());
		producao.getTransientsQualis().put("classificacao", new ClassificacaoProducao());
		producao.getTransientsQualis().put("ultimaClassificacao", new ClassificacaoProducao());
		
	}
	
	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao prod) {
		this.producao = prod;
	}

	
	
	public String getTituloProducao(){
		return producao.getNome();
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
		result = (int) (prime * result + getProducao().getId());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null || ((DadosRelatorioHistoricoClassificacaoProducao)obj).getProducao() == null)
			return false;
		
		if(this.getProducao() == null)
			return false;
		
		if(obj instanceof DadosRelatorioHistoricoClassificacaoProducao){
			if(this.getProducao().getId() != 0)
				return ((DadosRelatorioHistoricoClassificacaoProducao)obj).getProducao().getId() == this.getProducao().getId();
		}
		
		return false;
	}
	
}