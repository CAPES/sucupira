package br.gov.capes.sucupira.lattes.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class LattesUtil {
	
	/**
	 * Verifica se a string é um nome
	 * @param nome
	 * @return
	 */
	public static boolean isNomeCompleto(String nome){
		String[] partesNome = nome.split(" ");
		int totalPalavras = 0;
		for(String parte : partesNome) {
			if(parte.length() >= 3) {
				totalPalavras++;
			}
		}
		return (!nome.contains(".") && !nome.contains(",") && totalPalavras >= 2) ;
	}
	
	public static String getNomeFormatado(String nome) {
		if(ValidatorUtil.isNotEmpty(nome))
			return StringUtil.toAsciiAndUpperCase(nome.trim()).replaceAll("[^A-Z a-z .,;]", "").trim();
		else
			return "";
	}
	
	public static String getAbreviaturaFormatada(String abreviatura) {
		if(ValidatorUtil.isNotEmpty(abreviatura))
			return StringUtil.toAsciiAndUpperCase(abreviatura.trim()).replaceAll("[^A-Za-z .,;]", "").trim();
		else
			return "";
	}
	
	public static List<String> getNomesEmbaralhados(String nome){
		List<String> nomesRetorno = new ArrayList<>();
		
		String nomeBase = getNomeFormatado(nome);
		
		String[] partesNome = nomeBase.split("(\\. )|(, )|(\\.)|(,)|( )");
		
		List<String> nomes = new ArrayList<>();
		for(String parte : partesNome)
			if(parte.length() > 1)
				nomes.add(parte);
		
		for(String n1 : nomes){
			String nomeAdd = new String();
			
			if(n1.length() > 1)
				nomeAdd = n1 + " ";
			
			for(String n2 : nomes){
				if(!nomeAdd.contains(n2) && n2.length() > 1)
					nomeAdd += n2 + " ";
			}
			
			if(!nomesRetorno.contains(nomeAdd.trim()))
				nomesRetorno.add(nomeAdd.trim());
		}
		
		List<String> nomesReverso = new ArrayList<String>(nomes);
		Collections.reverse(nomesReverso);
		
		for(String n1 : nomesReverso){
			String nomeAdd = new String();
			
			if(n1.length() > 1)
				nomeAdd = n1 + " ";
			
			for(String n2 : nomesReverso)
				if(!nomeAdd.contains(n2) && n2.length() > 1)
					nomeAdd += n2 + " ";
			
			if(!nomesRetorno.contains(nomeAdd.trim()))
				nomesRetorno.add(nomeAdd.trim());
		}
		
		return nomesRetorno;
	}
	
	public static List<String> getNomesByAbreviatura(String nome){
		List<String> nomesRetorno = new ArrayList<>();
		
		if(nome.contains(",")){
			String nomeSemVirgula = nome.replace(",", "");
			
			String[] nomeTeste = nome.split(",");
			String nomeConvencional = new String();
			
			if(nomeTeste.length == 2)
				nomeConvencional += nomeTeste[1] + " " + nomeTeste[0];
			
			nomesRetorno.add(nomeSemVirgula);
			nomesRetorno.add(nomeConvencional);
			
			return nomesRetorno;
		}else
			nomesRetorno.add(nome);
		
		return nomesRetorno;
	}
	
	public static String getNomesLike(String nome){
		String like = new String();
		String[] splits = nome.split(" ");
		
		if(splits != null){
			like = new String("%");
			
			for(int i = 0; i < splits.length; i++)
				like += getParametroFormatado(splits[i]) + "%";
		}
		
		return like;
	}
	
	public static String getParametroFormatado(String texto){
		if(ValidatorUtil.isNotEmpty(texto))
			return texto.trim().toUpperCase();
		else
			return texto;
	}
	
}