package br.gov.capes.arq.desambiguador.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementa��o da �rvore de prefixos.
 * @author Arthur
 *
 */
public class TrieNode {
	public char c;
	public String nomeComparacao;//N�o nulo se este n� representar uma palavra
	IndividuoDicionario individuo;
	public List<TrieNode> children;
	public static int nodeCount;
	
	public TrieNode(){
		children = new ArrayList<TrieNode>();
	}
	
	public TrieNode(char c){
		this.c = c;
		children = new ArrayList<TrieNode>();
	}
	
	
	/**
	 * Determina o n� de inser��o, usando o par�metro @nome,
	 * ent�o insere as duas strings no novo n�.
	 * Uma mesma palavra n�o � inserida duas vezes.
	 * @param nomeComparacao
	 * @param nomeAlternativo
	 */
	public void insert(IndividuoDicionario individuo, String nomeComparacao){
		if(nomeComparacao == null || nomeComparacao.isEmpty())
			return;
		
		TrieNode noAtual = this;
		
		for (int i = 0; i < nomeComparacao.length(); i++){
			boolean find = false;
			for (int j = 0; j < noAtual.children.size(); j++){
				if (nomeComparacao.charAt(i) == noAtual.children.get(j).c){
					noAtual = noAtual.children.get(j);
					find = true;
					break;
				}
			}
			if (!find){
				TrieNode novoNo = new TrieNode(nomeComparacao.charAt(i));
				noAtual.children.add(novoNo);
				noAtual = novoNo;
				nodeCount++;
			}
		}
		noAtual.nomeComparacao = nomeComparacao;
		noAtual.individuo = individuo;
	}
			
}
