package br.gov.capes.arq.desambiguador.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementa o c�lculo da dist�ncia de Levenshtein.
 * @author Arthur
 *
 */
public class DistanciaLevenshtein {
	private int d[][];
	private final int TAM = 256;
	
	/**
	 * Inicializa o cache da matriz.
	 */
	public DistanciaLevenshtein(){
		d = new int[TAM][TAM];
		for (int y = 0; y < TAM; y++){
			d[y][0] = y;
		}
		for (int x = 0; x < TAM; x++){
			d[0][x] = x;
		}
	}
	
	/**
	 * Percorre todo o dicion�rio informado, calculando a dist�ncia de levenshtein e retorna um map
	 * com as strings combinadas e suas dist�ncias, cuja dist�ncia n�o ultrapassa o par�metro maxDiff.
	 * Ao encontrar at� @maxResultados, a busca � interrompida.
	 * @param s
	 * @param tn
	 * @param maxDiff
	 * @maxResultados
	 * @return
	 */
	public List<IndividuoDicionario> calculaDistanciaStrings(String s, TrieNode tn, int distanciaMaxima, int maxResultados){
		List<IndividuoDicionario> resultado = new ArrayList<IndividuoDicionario>();
		for (int i = 0; i < tn.children.size(); i++){
			buscaRecursivaArvore(s, tn.children.get(i), 1, resultado, distanciaMaxima, maxResultados);
		}
		return resultado;
	}
	
	/**
	 * Realiza uma busca ao mesmo tempo em que calcula a dist�ncia de cada entrada do dicion�rio
	 * com o conte�do do par�metro @texto. Ao encontrar uma string cuja dist�ncia seja <= distanciaMaxima
	 * essa � adicionada � lista dos resultados.
	 * 
	 * Ambos o texto e o conte�do da �rvore devem estar no formado resumido de autor
	 * i.e. "SILVA, C."
	 * 
	 * Mas os textos inseridos na lista @resultado s�o os nomes completos
	 * i.e "CARLA SILVA".
	 * 
	 * @param texto
	 * @param arvore
	 * @param profundidade
	 * @param resultado
	 * @param distanciaMaxima
	 */
	private void buscaRecursivaArvore(String texto, TrieNode arvore, int profundidade, List<IndividuoDicionario>resultado, int distanciaMaxima, int maxResultados){
		if(resultado.size() >= maxResultados)
			return;
		
		int minOfRow = Integer.MAX_VALUE;
		/**Calculo da dist�ncia de levenshtein da string parcial da ra�z
		 * da �rvore at� o n� atual.*/
		for(int j = 1; j <= texto.length(); j++){
			int custoInsercao = d[profundidade][j-1] + 1;
			int custoRemocao = d[profundidade-1][j] + 1;
			int custoSubstituicao;
			if(texto.charAt(j-1) != arvore.c)
				custoSubstituicao = d[profundidade-1][j-1] + 1;
			else
				custoSubstituicao = d[profundidade-1][j-1];
			
			d[profundidade][j] = minimo(custoInsercao, custoRemocao, custoSubstituicao);
			
			if (d[profundidade][j] < minOfRow) 
				minOfRow = d[profundidade][j];
		}
		
		int distanciaString = d[profundidade][texto.length()];
		
		/** Se este n� for um nome e a dist�ncia n�o excede, � adicionado ao resultado */
		if(arvore.nomeComparacao != null && distanciaString <= distanciaMaxima){
			IndividuoDicionario d = arvore.individuo;
			d.setDistanciaLevenshtein(distanciaString);
			resultado.add(d);//Retorna os dados do indiv�duo e n�o o nome usado para compara��o
		}
		
		if(minOfRow <= distanciaMaxima && arvore.children != null){
			for (int i = 0; i < arvore.children.size(); i++){
				buscaRecursivaArvore(texto, arvore.children.get(i), profundidade+1, resultado, distanciaMaxima, maxResultados);
			}
		}
	}
	
	/**
	 * Retorna o menor entre os par�metros
	 * Mais r�pido que chamar Math.min() duas vezes.
	 * @param a
	 * @param b
	 * @param c
	 * @return
	 */
	private int minimo(int a, int b, int c){
		int k;
		if (a < b)
			k = a;
		else
			k = b;
		if (k < c)
			return k;
		else
			return c;
	}

}
