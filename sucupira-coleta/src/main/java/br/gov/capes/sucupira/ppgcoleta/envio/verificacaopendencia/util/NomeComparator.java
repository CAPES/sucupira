package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;



/**
 * faz a comparaçao de nomes
 * @author udson
 */
public class NomeComparator {

	public NomeComparator() {

	}

	public static boolean compararNomes(String nome1, String nome2) {
		if (nome1 == null || nome2 == null) {
			return false; // Retorna false se algum dos nomes for null
		}
		// Remove espaços em excesso e faz a comparação ignorando maiúsculas e
		// minúsculas
		return nome1.trim().equalsIgnoreCase(nome2.trim());
	}

}
