package br.gov.capes.arq.helper;

import java.util.Random;

/**
 * Classe responsável por gerar senhas alfanuméricos
 * 
 * @author Thalisson Muriel
 *
 */
public class GeradorSenha {
	
	private static final char[] CARACTERES = new char[62];
    private static final Random RANDOM = new Random();
    
    static {
    	for(int i=48, j=0; i<123; i++){
    		if(Character.isLetterOrDigit(i)){
    			CARACTERES[j] = (char)i;
    			j++;
    		}
    	}
    }
    
    /**
     * Responsável por gerar senhas alfanuméricas de determinado tamanho.
     * 
     * @param tamanho
     * @return
     */
    public static String gerar(int tamanho){
        final char[] senha = new char[tamanho];
        
        for(int i=0; i<tamanho; i++)
            senha[i] = CARACTERES[RANDOM.nextInt(CARACTERES.length)];
        
        return new String(senha);
    }
    
}