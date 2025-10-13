package br.gov.capes.arq.desambiguador.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe que implementa uma busca por autores.
 * A dist�ncia de Levenshtein � usada para relaxar a busca. Trazendo nomes que s�o suficientemente similares.
 *
 * @author Arthur
 *
 */
public class Desambiguador {
	
	/**Diferen�a m�xima das strings na busca "relaxada" (completa)*/
	private final static int MAX_DIFF_BUSCA_RELAXADA = 30;
	
	/**Artigos que normalmente n�o fazem parte do nome formatado de autor + string vazia que pode ser capturada
	 * em nomes com espa�os extras.*/
	private final static List<String> ignoreStrings = Arrays.asList("DE", "DA", "DOS", "DO", "DAS", "E", "");
	
	
	/**
	 * Realiza o match dos autores informados contra os presentes na base do dicion�rio.
	 * O algoritmo combina os nomes com a menor quantidade poss�vel de entradas no dicion�rio,
	 * adequando o esquema da busca � entrada.
	 * 
	 * Exemplo:
	 * A entrada "SILVA, FRANCISCA. F."
	 * Faz com que todos os nomes de autores sejam calculados usando o esquema
	 * "SOBRENOME, PRIMEIRO_NOME_COMPLETO. INICIAL_SEGUNDO_NOME."
	 * 
	 * Com esse esquema, os nomes informados no dicion�rio s�o transformados de acordo.
	 * 
	 * As entradas no dicion�rio:
	 * FERNANDO FERREIRA DA SILVA
	 * FLAVIO FERNANDES DA SILVA
	 * FRANCISCA FERNANDES DA SILVA
	 * FRANCISCA FRANCINEIDE ANDRADE DA SILVA
	 * FRANCISCO FREIRE DA SILVA
	 * 
	 * s�o convertidas em 
	 * (1)SILVA, FERNANDO. F.
	 * (2)SILVA, FLAVIO. F.
	 * (3)SILVA, FRANCISCA. F.
	 * (4)SILVA, FRANCISCA. F. A.
	 * (5)SILVA, FRANCISCO, F.
	 * 
	 * A dist�ncia de Levenshtein � calculada sobre os nomes convertidos e retornado o menor.
	 * No exemplo, o 3� nome seria a resposta (SILVA, FRANCISCA. F.).
	 * Caso esse nome n�o estivesse presente. o algoritmo iria
	 * selecionar o pr�ximo match cuja dist�ncia n�o exceda um valor constante. (SILVA, FRANCISCA. F. A.)
	 * � esperado que esse m�todo tenha mais acur�cia. j� que aproveita melhor a informa��o dispon�vel
	 * Caso o sobrenome seja formado por mais de uma palavra, o dicion�rio ser� formatado
	 * com o m�ximo de palavras do final do nome de cada pessoa.
	 * no dicion�rio e nos nomes de autores.
	 * 
	 * O sobrenome n�o deve ser abreviado. Deve ser seguido por um virgula (,)
	 * 
	 * @param autores
	 * 		Lista de autores que desejam ser identificados no dicion�rio.
	 * 		Pode ser de qualquer origem, como p. ex. a lista de autores de um artigo.
	 * 		Formato esperado: 	SILVA, F. F.
	 * 		Formato n�o esperado: 	FRANCISCO FERNANDES DA SILVA
	 * @param dicionario
	 * 		Base de nomes de onde devem ser feitas as combina��es.
	 * 		Exemplo de entrada v�lida:
	 * 		<"FRANCISCO FERNANDES DA SILVA">; <"FRANCISCO FERNANDES DO NASCIMENTO"> (...)
	 * 		Note que os nomes n�o devem ser abreviados. O algoritmo faz a aprevia��o mais apropriada
	 * 		dependendo do formado do nome do autor.
	 * 		Nomes id�nticos s�o imposs�veis de diferenciar. Ent�o � esperado que o dicionario
	 * 		seja apenas uma lista de nomes n�o repetidos.
	 * @param maxDiff
	 * 		Diferen�a m�xima para aceitar uma string como equivalente.
	 * @return
	 * 		O retorno � um mapa onde a primeira string � a mesma presente na lista @autores
	 * 		A segunda parte � um mapa ordenado contendo (1) a dist�ncia calculada da string formatada para 
	 * 		o nome do autor, e (2) o nome correspondente no dicion�rio.
	 */
	public static Map<String, List<IndividuoDicionario>> processaAutoresAbreviados(List<String> autores, List<IndividuoDicionario>dicionario, int maxDiff, int maxResultadosPorAutor){
		DistanciaLevenshtein lDistance = new DistanciaLevenshtein();
		
		Map<String, List<IndividuoDicionario>> resultado = new HashMap<String, List<IndividuoDicionario>>();
		
		TrieNode arvoreNomesFormatados = new TrieNode();
		
		//Precomputa a �rvore com nomes originais no dicion�rio.
		TrieNode arvoreNomesOriginais = new TrieNode();
		for (IndividuoDicionario individuo: dicionario){
			arvoreNomesOriginais.insert(individuo,individuo.getNomeCompleto());
		}
		
		int partesSobrenomeSizeAnterior = 0;
 		List<Boolean> abreviacaoAnterior = new ArrayList<Boolean>();
		
		
 		for (String autor: autores){
 			
 			String[] partesAutor = autor.split(",|, ",2);//Dividindo o nome original em sobrenome e nome.
 			
 			List<String> partesSobrenome = splitWhiteSpace(partesAutor[0]);
 			//Lista que define quais e quantos primeiros nomes est�o abreviados
	 		List<Boolean> abrev = new ArrayList<Boolean>();
	 		
	 		List<IndividuoDicionario> stringsMenorDistancia = new ArrayList<IndividuoDicionario>();
	 		
 			//Busca do tipo "sobrenome, nome"
 			if(partesAutor.length == 2){
 				List<String> partesNome = splitSeparadorNome(partesAutor[1]);
 	 			for (int i = 0; i < partesNome.size(); i++){
 	 				if(partesNome.get(i).length() > 0)
 	 					abrev.add(partesNome.get(i).length() == 1);
 	 			}
 	 			if(partesSobrenomeSizeAnterior != partesSobrenome.size() || !abrev.equals(abreviacaoAnterior)){
 	 				arvoreNomesFormatados = new TrieNode();
 	 				formataDicionario(dicionario, partesSobrenome, arvoreNomesFormatados, abrev);
 	 			}
 	 			//Calculando a dist�ncia.
 	 			stringsMenorDistancia = lDistance.calculaDistanciaStrings(autor, arvoreNomesFormatados, maxDiff, maxResultadosPorAutor);
 	 			
 	 			//Salva o esquema que foi usado nesse loop.
 	 			partesSobrenomeSizeAnterior = partesSobrenome.size();
 	 			abreviacaoAnterior.clear();
 	 			abreviacaoAnterior.addAll(abrev);
 			}
 			
 			//Caso em que a busca anterior falhou, ou o nome n�o foi dividido em duas partes.
 			//Faz uma busca "relaxada"
 			if (stringsMenorDistancia.isEmpty()){
 				stringsMenorDistancia = lDistance.calculaDistanciaStrings(autor, arvoreNomesOriginais, MAX_DIFF_BUSCA_RELAXADA, maxResultadosPorAutor);
 			}
 			
 			if(stringsMenorDistancia.isEmpty()) 
 				stringsMenorDistancia = null; 
 			else
 				Collections.sort(stringsMenorDistancia);			
 			
 			resultado.put(autor, stringsMenorDistancia);
 			
		}
		return resultado;
	}
	
	/**
	 * Realiza a busca por autores que estejam com o nome completo, contra um dicion�rio
	 * tamb�m de nomes completos
	 * @param autores
	 * @param dicionario
	 * @param maxDiff - Diferen�a m�xima para aceitar uma string como equivalente.
	 * @param maxResultadosPorAutor
	 * @return
	 */
	public static Map<String, List<IndividuoDicionario>> processaAutoresPorExtenso(List<String> autores, List<IndividuoDicionario>dicionario, int maxDiff, int maxResultadosPorAutor){
		DistanciaLevenshtein lDistance = new DistanciaLevenshtein();
		
		Map<String, List<IndividuoDicionario>> resultado = new HashMap<String, List<IndividuoDicionario>>();
		
		TrieNode trie = new TrieNode();
		
		trie = new TrieNode();
		for (IndividuoDicionario individuo: dicionario){
			trie.insert(individuo, individuo.getNomeCompleto());
		}
		
 		for (String autor: autores){
 			
 			
 			//Calculando a dist�ncia.
 			List<IndividuoDicionario> stringsMenorDistancia = lDistance.calculaDistanciaStrings(autor, trie, maxDiff, maxResultadosPorAutor);
 			
 			if(stringsMenorDistancia.isEmpty())
 				stringsMenorDistancia = null;
 			else {
 				Collections.sort(stringsMenorDistancia);
 			}
 			
 			resultado.put(autor, stringsMenorDistancia);
		}
		return resultado;
	}


	/**Formata o dicion�rio de acordo com o esquema do nome do autor*/
	private static void formataDicionario(List<IndividuoDicionario> dicionario, List<String> partesSobrenome, TrieNode trie, List<Boolean> abrev){
		for (IndividuoDicionario individuo: dicionario){
			List<String> partesNomeDicionario = splitWhiteSpace(individuo.getNomeCompleto());
			
			StringBuilder nomeDicionarioFormatado = new StringBuilder();
			
			int palavrasSobrenome = Math.min(partesSobrenome.size(), partesNomeDicionario.size());//m�ximo de sobrenomes que pode ou deve extrair dessa pessoa.
			int palavrasNome = partesNomeDicionario.size() - palavrasSobrenome;//O n�mero de palavras restantes
			
			//Adiciona os sobrenomes
			for (int i = palavrasNome; i < palavrasNome+palavrasSobrenome;i++){
				nomeDicionarioFormatado.append(" ");
				nomeDicionarioFormatado.append(partesNomeDicionario.get(i));
			}
			nomeDicionarioFormatado.append(",");
			
			
			//Adiciona os nomes iniciais, abreviados ou n�o
			for (int i = 0; i < palavrasNome; i++){
				nomeDicionarioFormatado.append(" ");
				if (i > abrev.size()-1 || abrev.get(i)){
					nomeDicionarioFormatado.append(partesNomeDicionario.get(i).charAt(0));
					nomeDicionarioFormatado.append(".");
				}
				else
					nomeDicionarioFormatado.append(partesNomeDicionario.get(i));
			}
			
			//Por fim, insere o nome formatado junto com seu nome original na �rvore.
			trie.insert(individuo, nomeDicionarioFormatado.toString().trim());
		}
	}
	
	/**Quebra a string informada em peda�os, desconsiderando espa�os extras entre as palavras e os artigos "DOS", "DAS"..*/
	private static List<String> splitWhiteSpace(String str){
		String[] strArr = str.split(" ");
		List<String> a = new ArrayList<String>();
		for (String s : strArr){
			if(ignoreStrings.contains(s)) continue;
			a.add(s.trim());
		}
		return a;
	}
	
	
	/**Quebra a string informada em peda�os, desconsiderando espa�os extras entre as palavras e os artigos "DOS", "DAS"..*/
	private static List<String> splitSeparadorNome(String str){
		String[] strArr = str.split("(\\. )|(, )|(\\.)|(,)|( )");
		List<String> a = new ArrayList<String>();
		for (String s : strArr){
			if(ignoreStrings.contains(s)) continue;
			a.add(s.trim());
		}
		return a;
	}

}
