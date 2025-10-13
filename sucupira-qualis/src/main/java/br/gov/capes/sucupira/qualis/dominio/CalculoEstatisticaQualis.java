package br.gov.capes.sucupira.qualis.dominio;

import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class CalculoEstatisticaQualis {
	
	int A1 = 0;
	
	int A2 = 0;
	
	int A3 = 0;
	
	int A4 = 0;
	
	int B1 = 0;
	
	int B2 = 0;
	
	int B3 = 0;
	
	int B4 = 0;
	
	int B5 = 0;
	
	int C = 0;
	
	int somaA1aB4;
	
	int totalVeiculos;
	
	int totalVeiculosNaoAvaliados;
	
	int totalVeiculosAvaliados;
	
	int totalVeiculosPeriodicos;
	
	int totalVeiculosNaoPeriodicos;
	
	int totalVeiculosUnificados;
	
	int totalUnificacoes;
	
	@SuppressWarnings("unchecked")
	public CalculoEstatisticaQualis(List<?> lista){
		if(ValidatorUtil.isEmpty(lista))
			return;
		
		if(lista.get(0) instanceof ClassificacaoVeiculo)
			calculaEstatistica((List<ClassificacaoVeiculo>) lista);
		else if(lista.get(0) instanceof VeiculoPublicacao)
			calculaEstatisticas((List<VeiculoPublicacao>)lista);
	}
	
	private void reset(){
		A1 = 0;
		A2 = 0;
		A3 = 0;
		A4 = 0;
		B1 = 0;
		B2 = 0;
		B3 = 0;
		B4 = 0;
		B5 = 0;
		C = 0;
		
		somaA1aB4 = 0;
		
		totalVeiculos = 0;
		
		totalVeiculosAvaliados = 0;
		totalVeiculosNaoAvaliados = 0;
		
		totalVeiculosPeriodicos = 0;
		totalVeiculosNaoPeriodicos = 0;
		
		totalVeiculosUnificados = 0;
		totalUnificacoes = 0;
	}
	
	/**
	 * Cálculo dos índices para o coordenador de área.
	 * 
	 * @param classificacoes
	 */
	private void calculaEstatistica(List<ClassificacaoVeiculo> classificacoes){
		reset();
		
		for(ClassificacaoVeiculo c : classificacoes){
			if(possuiEstrato(c.getEstrato()) && c.isPeriodico() && ValidatorUtil.isEmpty(c.getVeiculoUnificado())){
				if(c.getEstrato().getSigla().toUpperCase().trim().equals("A1"))
					A1++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("A2"))
					A2++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("A3"))
					A3++;
				else if(c.getEstrato().getSigla().toUpperCase().trim().equals("A4"))
					A4++;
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
				
				totalVeiculosAvaliados++;
			}
			
			if(ValidatorUtil.isEmpty(c.getEstrato()) && c.isPeriodico())
				totalVeiculosNaoAvaliados++;
			
			if(c.isPeriodico())
				totalVeiculosPeriodicos++;
			else 
				totalVeiculosNaoPeriodicos++;
			
			if(c.getVeiculo().isUnificado()){
				totalUnificacoes++;
				totalVeiculosUnificados++;
				totalVeiculosUnificados += c.getVeiculo().getVeiculosUnificados().size();
			}
			
			totalVeiculos++;
		}
		
		somaA1aB4 = A1 + A2 + A3 + A4 + B1 + B2 + B3 + B4;
	}
	
	/**
	 * Cálculo dos índices para o consultor.
	 * 
	 * @param veiculos
	 */
	private void calculaEstatisticas(List<VeiculoPublicacao> veiculos){
		reset();
		
		for(VeiculoPublicacao v : veiculos){
			if(possuiEstrato(v.getSugestao().getEstrato()) && v.getSugestao().getClassificacao().isPeriodico() 
					&& ValidatorUtil.isEmpty(v.getSugestao().getClassificacao().getVeiculoUnificado())){
				if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("A1"))
					A1++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("A2"))
					A2++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("A3"))
					A3++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("A4"))
					A4++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("B1"))
					B1++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("B2"))
					B2++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("B3"))
					B3++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("B4"))
					B4++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("B5"))
					B5++;
				else if(v.getSugestao().getEstrato().getSigla().toUpperCase().trim().equals("C"))
					C++;
				
				totalVeiculosAvaliados++;
			}
			
			if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()) && v.getSugestao().getClassificacao().isPeriodico())
				totalVeiculosNaoAvaliados++;
			
			if(v.getSugestao().getClassificacao().isPeriodico())
				totalVeiculosPeriodicos++;
			else 
				totalVeiculosNaoPeriodicos++;
			
			if(v.isUnificado()){
				totalUnificacoes++;
				totalVeiculosUnificados++;
				totalVeiculosUnificados += v.getVeiculosUnificados().size();
			}
			
			totalVeiculos++;
		}
		
		somaA1aB4 = A1 + A2 + A3 + A4 + B1 + B2 + B3 + B4;
	}
	
	public boolean isA1MenorA2(){
		return A1 < A2;
	}
	
	public String getDescricaoA1MenorA2(){
		return "A1 < A2";
	}
	
	public boolean isA1A2MenorIgual25Porcento(){
		return (A1+A2) <= (somaA1aB4/4);
	}
	
	public String getDescricaoA1A2MenorIgual25Porcento(){
		return "A1+A2 <= 25%";
	}
	
	public boolean isA1A2A3A4MenorIgual50Porcento(){
		return (A1+A2+A3+A4) <= (somaA1aB4/2);
	}
	
	public String getDescricaoA1A2A3A4MenorIgual50Porcento(){
		return "A1+A2+A3+A4 <= 50%";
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
	
	public int getA3() {
		return A3;
	}

	public int getA4() {
		return A4;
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

	public int getSomaA1aB4() {
		return somaA1aB4;
	}

	public int getTotalVeiculos() {
		return totalVeiculos;
	}

	public int getTotalVeiculosNaoAvaliados() {
		return totalVeiculosNaoAvaliados;
	}

	public int getTotalVeiculosAvaliados() {
		return totalVeiculosAvaliados;
	}

	public int getTotalVeiculosPeriodicos() {
		return totalVeiculosPeriodicos;
	}

	public int getTotalVeiculosNaoPeriodicos() {
		return totalVeiculosNaoPeriodicos;
	}

	public int getTotalVeiculosUnificados() {
		return totalVeiculosUnificados;
	}

	public int getTotalUnificacoes() {
		return totalUnificacoes;
	}
	
}