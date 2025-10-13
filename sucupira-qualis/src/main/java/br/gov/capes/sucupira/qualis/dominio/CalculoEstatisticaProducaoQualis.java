package br.gov.capes.sucupira.qualis.dominio;

import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * 
 *
 * @author Igor Linnik
 *
 */
public class CalculoEstatisticaProducaoQualis {
	
	int A1 = 0;
	
	int A2 = 0;
	
	int B1 = 0;
	
	int B2 = 0;
	
	int B3 = 0;
	
	int B4 = 0;
	
	int B5 = 0;
	
	int C = 0;
	
	int somaA1aB5;
	
	int totalProducoes;
	
	int totalProducoesNaoAvaliadas;
	
	int totalProducoesAvaliadas;	
	
	@SuppressWarnings("unchecked")
	public CalculoEstatisticaProducaoQualis(List<?> lista){
		if(ValidatorUtil.isEmpty(lista))
			return;
		
		if(lista.get(0) instanceof ClassificacaoProducao)
			calculaEstatistica((List<ClassificacaoProducao>) lista);
		else if(lista.get(0) instanceof AddProducao)
			calculaEstatisticas((List<AddProducao>)lista);
	}
	
	private void reset(){
		A1 = 0;
		A2 = 0;
		B1 = 0;
		B2 = 0;
		B3 = 0;
		B4 = 0;
		B5 = 0;
		C = 0;
		
		somaA1aB5 = 0;
		
		totalProducoes = 0;
		
		totalProducoesAvaliadas = 0;
		totalProducoesNaoAvaliadas = 0;
		
		
	}
	
	private void calculaEstatistica(List<ClassificacaoProducao> classificacoes){
		reset();
		
		for(ClassificacaoProducao c : classificacoes){
			if(possuiEstrato(c.getEstrato())){
				if(c.getEstrato().getSigla().toUpperCase().trim().equals("A1"))
					A1++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("A2"))
					A2++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("B1"))
					B1++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("B2"))
					B2++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("B3"))
					B3++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("B4"))
					B4++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("B5"))
					B5++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("C"))
					C++;
				
				totalProducoesAvaliadas++;
			}
			
			if(!ValidatorUtil.isEmpty(c.getEstrato()))
				totalProducoesAvaliadas++;
			
			if(ValidatorUtil.isEmpty(c.getEstrato()))
				totalProducoesNaoAvaliadas++;			
			
			totalProducoes++;
		}
		
		somaA1aB5 = A1 + A2 + B1 + B2 + B3 + B4 + B5;
	}
	
	private void calculaEstatisticas(List<AddProducao> producoes){
		reset();
		
		for(AddProducao p : producoes){
			if(possuiEstrato(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato())){
				if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("A1"))
					A1++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("A2"))
					A2++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("B1"))
					B1++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("B2"))
					B2++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("B3"))
					B3++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("B4"))
					B4++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("B5"))
					B5++;
				else if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getSigla().toUpperCase().trim().equals("C"))
					C++;
				
				totalProducoesAvaliadas++;
			}
			
			if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato()))
				totalProducoesAvaliadas++;
			
			if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato()))
				totalProducoesNaoAvaliadas++;		
			
			
			
			totalProducoes++;
		}
		
		somaA1aB5 = A1 + A2 + B1 + B2 + B3 + B4 + B5;
	}
	
	public boolean isA1MenorA2(){
		return A1 < A2;
	}
	
	public String getDescricaoA1MenorA2(){
		return "A1 < A2";
	}	
	
	
	public boolean isA2MenorB1(){
		return A2 < B1;
	}
	
	public String getDescricaoA2MenorB1(){
		return "A2 < B1";
	}
	
	private boolean possuiEstrato(Estrato estrato){
		return ValidatorUtil.isNotEmpty(estrato) && ValidatorUtil.isNotEmpty(estrato.getSigla());
	}

	public int getA1() {
		return A1;
	}

	public int getA2() {
		return A2;
	}

	public int getB1() {
		return B1;
	}

	public int getB2() {
		return B2;
	}

	public int getB3() {
		return B3;
	}

	public int getB4() {
		return B4;
	}

	public int getB5() {
		return B5;
	}

	public int getC() {
		return C;
	}

	public int getSomaA1aB5() {
		return somaA1aB5;
	}

	public int getTotalProducoes() {
		return totalProducoes;
	}

	public int getTotalProducoesNaoAvaliadas() {
		return totalProducoesNaoAvaliadas;
	}

	public int getTotalProducoesAvaliadas() {
		return totalProducoesAvaliadas;
	}	
	
}