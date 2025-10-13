package br.gov.capes.arq.util;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.text.similarity.JaroWinklerDistance;
import org.apache.commons.validator.routines.ISBNValidator;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Classe utilitária para manipulação de String.
 *
 * @author Thalisson Muriel
 *
 */
public class StringUtil extends org.apache.commons.lang.StringUtils {
	

	private static Map<String, String> htmlAccents;
	
	static {
		htmlAccents = new HashMap<String, String>();
		htmlAccents.put("&aacute;", "á");	htmlAccents.put("&Aacute;", "Á");
		htmlAccents.put("&agrave;", "à");	htmlAccents.put("&Agrave;", "À");
		htmlAccents.put("&acirc;", "â");	htmlAccents.put("&Acirc;", "Â");
		htmlAccents.put("&atilde;", "ã");	htmlAccents.put("&Atilde;", "Ã");
		htmlAccents.put("&auml;", "ä");		htmlAccents.put("&Auml;", "Ä");
		htmlAccents.put("&aring;", "å");	htmlAccents.put("&Aring;", "Å");
		htmlAccents.put("&aelig;","æ");		htmlAccents.put("&Aelig;","Æ");
		
		htmlAccents.put("&eacute;", "é");	htmlAccents.put("&Eacute;", "É");
		htmlAccents.put("&egrave;", "è");	htmlAccents.put("&Egrave;", "È");
		htmlAccents.put("&ecirc;", "ê");	htmlAccents.put("&Ecirc;", "Ê");
		htmlAccents.put("&euml;", "ë");		htmlAccents.put("&Euml;", "Ë");
		
		htmlAccents.put("&iacute;", "í");	htmlAccents.put("&Iacute;", "Í");
		htmlAccents.put("&igrave;", "ì");	htmlAccents.put("&Igrave;", "Ì");
		htmlAccents.put("&icirc;", "î");	htmlAccents.put("&Icirc;", "Î");
		htmlAccents.put("&iuml;", "ï");		htmlAccents.put("&Iuml;", "Ï");
		
		htmlAccents.put("&oacute;", "ó");	htmlAccents.put("&Oacute;", "Ó");
		htmlAccents.put("&ograve;", "ò");	htmlAccents.put("&Ograve;", "Ò");
		htmlAccents.put("&ocirc;", "ô");	htmlAccents.put("&Ocirc;", "Ô");
		htmlAccents.put("&otilde;", "õ");	htmlAccents.put("&Otilde;", "Õ");
		htmlAccents.put("&ouml;", "ö");		htmlAccents.put("&Ouml;", "Ö");
		htmlAccents.put("&oslash;","ø"); 	htmlAccents.put("&Oslash;","Ø");
		
		htmlAccents.put("&uacute;", "ú");	htmlAccents.put("&Uacute;", "Ú");
		htmlAccents.put("&ugrave;", "ù");	htmlAccents.put("&Ugrave;", "Ù");
		htmlAccents.put("&ucirc;", "û");	htmlAccents.put("&Ucirc;", "Û");
		htmlAccents.put("&uuml;", "ü");		htmlAccents.put("&Uuml;", "Ü");
				
		htmlAccents.put("&ccedil;","ç"); 	htmlAccents.put("&Ccedil;","Ç");
	    htmlAccents.put("&szlig;","ß"); 	htmlAccents.put("&nbsp;"," ");
	    
	    htmlAccents.put("&ordm;","º"); 		htmlAccents.put("&deg;","°");
	    htmlAccents.put("&ordf;","ª"); 		htmlAccents.put("&ndash;","-");
	    htmlAccents.put("<br/>","\n");
	}
	
	private static final String UNICODE =
		      "\u00C0\u00E0\u00C8\u00E8\u00CC\u00EC\u00D2\u00F2\u00D9\u00F9"             // grave
		    + "\u00C1\u00E1\u00C9\u00E9\u00CD\u00ED\u00D3\u00F3\u00DA\u00FA\u00DD\u00FD" // acute
		    + "\u00C2\u00E2\u00CA\u00EA\u00CE\u00EE\u00D4\u00F4\u00DB\u00FB\u0176\u0177" // circumflex
		    + "\u00C3\u00E3EeIiÕõUuYyÑñ" // tilde
		    + "\u00C4\u00E4\u00CB\u00EB\u00CF\u00EF\u00D6\u00F6\u00DC\u00FC\u0178\u00FF" // umlaut
		    + "\u00C5\u00E5"                                                             // ring
		    + "\u00C7\u00E7"                                                             // cedilla
		    ;
	
	
	private static final String PLAIN_ASCII =  
		      "AaEeIiOoUu"    // grave
		    + "AaEeIiOoUuYy"  // acute
		    + "AaEeIiOoUuYy"  // circumflex
		    + "AaEeIiOoUuYyNn"  // tilde
		    + "AaEeIiOoUuYy"  // umlaut
		    + "Aa"            // ring
		    + "Cc"            // cedilla
		    ;
	
	public static String normaliza(String texto) {  
		String textoNormalizado = texto;
		
		textoNormalizado = textoNormalizado.replaceAll("[ÂÀÁÄÃ]", "A");
		textoNormalizado = textoNormalizado.replaceAll("[âãàáä]", "a");
		textoNormalizado = textoNormalizado.replaceAll("[ÊÈÉË]", "E");
		textoNormalizado = textoNormalizado.replaceAll("[êèéë]", "e");
		textoNormalizado = textoNormalizado.replaceAll("[ÎÍÌÏ]", "I");
		textoNormalizado = textoNormalizado.replaceAll("[îíìï]", "i");
		textoNormalizado = textoNormalizado.replaceAll("[ÔÕÒÓÖ]", "O");
		textoNormalizado = textoNormalizado.replaceAll("[ôõòóö]", "o");
		textoNormalizado = textoNormalizado.replaceAll("[ÛÙÚÜ]", "U");
		textoNormalizado = textoNormalizado.replaceAll("[ûúùü]", "u");
		textoNormalizado = textoNormalizado.replaceAll("Ç", "C");
		textoNormalizado = textoNormalizado.replaceAll("ç", "c");
		textoNormalizado = textoNormalizado.replaceAll("[ýÿ]", "y");
		textoNormalizado = textoNormalizado.replaceAll("[ÝŸ]", "Y");
		textoNormalizado = textoNormalizado.replaceAll("ñ", "n");
		textoNormalizado = textoNormalizado.replaceAll("Ñ", "N");
        
        return textoNormalizado;  
    }  
	
	/**
	 * O método recebe uma lista de String como parâmetro e retorna a mesma lista com seus 
	 * elementos em maiúsculo
	 * 
	 * @param lista
	 * @return
	 */
	public static List<String> allElementosUpperCase(List<String> lista){
		if(ValidatorUtil.isEmpty(lista))
			return lista;
		List<String> elementos = new ArrayList<String>();
		for(String s: lista)
			elementos.add(s.toUpperCase());
		
		return elementos;
	}
	
	/**
	 * Retorna um número mascarado com um certo número de zeros à esquerda
	 *
	 * @param numero
	 * @param totalZeros
	 * @return
	 */
	public static String completaZeros(long numero, int totalZeros) {
		String zeros = "";
		for (int a = 0; a < totalZeros; a++) {
			zeros += "0";
		}
		DecimalFormat df = new DecimalFormat(zeros);
		return df.format(numero);
	}
	
	/**
	 * Concatena uma String com um número definido de espaços em branco
	 *
	 * @param informacao
	 * @param totalEspacos
	 * @return
	 */
	public static String completaEspacos(String informacao, int totalEspacos) {
		int size = informacao.length();
		String branco = "";
		for (int a = 0; a < totalEspacos - size; a++) {
			branco += " ";
		}
		return branco + informacao;
	}
	
	


	/**
	 * Método que gera uma abreviatura para o nome, no padrão abaixo;
	 * Ex.: JOSE SILVA COSTA,
	 * Abreviatura: COSTA, J. S.
	 * 
	 * @param nome
	 * @return
	 */
	public static String geraAbreviaturaNome(String nome){

		String ultimoNome = "";
		String primeirosNomes = "";
		
		if(nome != null){

			String nomeMaiusculo = nome.toUpperCase();
			if(!isEmpty(nomeMaiusculo)){
				String[] nomes = nomeMaiusculo.split(" ");
				int i=-1;
				for( i = nomes.length; i > 0; i --){
	
					String n = nomes[i-1];
	
					if(!(n.equals("DE") || n.equals("DA") || n.equals("DO") || n.equals("A")  || 
							n.equals("O")  || n.equals("DOS")|| n.equals("DAS"))) {
						if(ultimoNome.equals("")){
							ultimoNome+=n+", ";
						}else{
							primeirosNomes = !isEmpty(n) ? n.charAt(0)+". "+primeirosNomes : "";
						}
					}
				}
			}
		}

		return ultimoNome+primeirosNomes;
	}

	/**
	 * Transforma uma coleção de objetos persistivéis em uma coleção de Strings.
	 * Retorna coleção de Strings contendo os ids dos objetos.
	 * 
	 * @param collection
	 * @return
	 */
	public static Collection<String> toString(Collection<? extends PersistDB> collection) {
		ArrayList<String> listaIds = new ArrayList<String>();

		if (collection != null && !collection.isEmpty())
			for (PersistDB obj : collection)
				listaIds.add(String.valueOf(obj.getId()));

		return listaIds;
	}

	/** Retira tags html de uma String */
	public static String stripHtmlTags(String html) {
		if (html == null) {
			return null;
		}
		return html.replaceAll("\\<.*?>","");
	}

	/**
	 * Remove os caracteres da String, retornando apenas o número do cpf/cnpj
	 * 
	 * @param cpfCnpj
	 * @return
	 */
	public static String formataCpfCnpj(String cpfCnpj) {
		if (isEmpty(cpfCnpj))
			return cpfCnpj;

		return cpfCnpj.trim().replaceAll("[./-]*","");
	}
	
	/**
	 * Responsável por retornar o CNPJ formatado
	 * 
	 * @param numeroIdentificadorRegistrado
	 * @return
	 */
	public static String formatarCnpjOutput(String numero){
		if (numero != null && numero.length() == 14)
			return numero.substring(0, 2) + "." + numero.substring(2, 5) + "." + numero.substring(5, 8) + 
					"/" + numero.substring(8, 12) + "-" + numero.substring(12, 14);
		return "";
	}

	/**
	 * Responsável por formatar o CPF
	 * 
	 * @param numero
	 * @return
	 */
	public static String formatarCpfOutput(String numero){
		if (numero != null && numero.length() == 11)
			return numero.substring(0, 3) + "." + numero.substring(3, 6) + "." + numero.substring(6, 9) + "-" + numero.substring(9, 11);

		return "";
	}

	/**
	 * Transforma uma data para String no formato '99/99/9999'.
	 * 
	 * @return
	 */
	public static String formataData(Date data){
		return formataData(data, "");
	}
	
	/**
	 * Transforma uma data para String no formato '99/99/9999'.
	 * 
	 * @return
	 */
	public static String formataData(Date data, String defaultString){
		if(data != null){
			SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
			defaultString = f.format(data);
		}
		return defaultString;
	}
	
	/**
	 * Transforma uma data para String no formato '99/99/9999'.
	 * 
	 * @return
	 */
	public static String formataHora(Date data){
		SimpleDateFormat f = new SimpleDateFormat("HH:mm");
		return f.format(data);
	}
	
	/**
	 * Verifica se valor string do objeto passado como parametro e UTF-8 e entao converte 
	 * para ISO-8859-1
	 * 
	 * @param value
	 * @return
	 */
	public static String convertUtf8ToIso88591(Object value) {
		if(value == null)
			return null;
		else {
			return (String)value;
		}		
	}
	
	/**
	 * Transforma HTML Entities (http://en.wikipedia.org/wiki/HTML_entities) em caracteres Unicode
	 * 
	 * @param source
	 * @return
	 */
	public static final String unescapeHTML(String source) {
		return StringEscapeUtils.unescapeHtml(source);
	}
	
	/**
	 * Converte a string para ascii, trocando códigos de caracteres 
	 * acentuados do html (como &amp;aacute;) pela letra correspondente
	 * 
	 * @param oldString
	 * @return
	 */
	public static String toAsciiHtml(String oldString) {
		return toAscii(toHtml(oldString));
	}
	
	/**
	 * Troca os códigos de caracteres acentuados do html (como &amp;aacute;) pela letra 
	 * correspondente
	 * 
	 * @param oldString
	 * @return
	 */
	public static String toHtml(String oldString) {
		if(oldString == null)
			return "";
		
		for (Entry<String, String> entry : htmlAccents.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			
			oldString = oldString.replaceAll(value, key);
		}
		return oldString;
	}
	
	
	/**
	 * Troca os códigos de caracteres acentuados do html (como &amp;aacute;) pela 
	 * letra correspondente
	 * 
	 * @param oldString
	 * @return
	 */
	public static String textoToHtml(String oldString) {
		oldString = converteJavaToHtml(oldString);
		
		for (Entry<String, String> entry : htmlAccents.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			
			oldString = oldString.replaceAll(value, key);
		}
		
		return oldString;
	}
	
	/**
	 * Converte a string para ASCII
	 * 
	 * @param oldString
	 * @return
	 */
	public static String toAscii(String oldString) {
		if ( oldString == null ) {
			return oldString;
		}
		StringBuffer sb = new StringBuffer();
		int n = oldString.length();
		for (int i = 0; i < n; i++) {
			char c = oldString.charAt(i);
			int pos = UNICODE.indexOf(c);
			if (pos > -1) {
				sb.append(PLAIN_ASCII.charAt(pos));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}
	
	/**
	 * Troca os códigos de caracteres acentuados do html (como &amp;aacute;) pela letra 
	 * correspondente
	 * 
	 * @param oldString
	 * @return
	 */
	public static String toText(String oldString) {
		for (Entry<String, String> entry : htmlAccents.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			
			oldString = oldString.replaceAll(value,key);
		}
		return oldString;
	}

	/**
	 * Transforma a string para ascii e converte para uppercase
	 * 
	 * @param oldString
	 * @return
	 */
	public static String toAsciiAndUpperCase(String oldString) {
		String toAscii = toAscii(oldString);
		if(toAscii == null) {
			return toAscii;
		} else {
			return toAscii.toUpperCase();
		}
	}
	
	/**
	 * Converte caracteres de escape e caracteres especiais do html
	 * em HTML entities
	 * 
	 * @param texto
	 * @return
	 */
	public static String converteJavaToHtml(String texto) {

		StringBuilder textoFmt = new StringBuilder();
		
		if (texto != null) {
			for (int i = 0; i < texto.length(); i++) {
				switch (texto.charAt(i)) {
				case '\n':
					textoFmt.append("<br/>");
					break;
				case '\r':
					break;
				case '\"':
					textoFmt.append("&quot;");
					break;
				case '<':
					textoFmt.append("&lt;");
					break;
				case '>':
					textoFmt.append("&gt;");
					break;
				default:
					textoFmt.append(texto.charAt(i));
					break;
				}
			}
		}
		
		return textoFmt.toString();
	}
	
	/**
	 * Retira tags html de uma String
	 * 
	 * @param html
	 * @return
	 */
	public static String stripHtmlTagsAndHtmlName(String html) {
		if (html == null) {
			return null;
		}
		html = html.replaceAll("\\<.*?>","");
		return toHtml(html);
	}
	
	/**
	 * Verifica se o valor passado é um ISSN válido
	 * @param issn
	 * @return
	 */
	public static boolean isIssn(String issn){
		if(isEmpty(issn))
			return false;
		
		Pattern pattern = Pattern.compile("^\\d{4}-\\d{3}[\\dxX]$");
		Matcher mat = pattern.matcher(issn);
		return mat.matches();
	}
	
	/**
	 * Verifica se o valor passado é um ISBN é válido 
	 * @param isbn
	 * @return
	 */
	public static boolean isIsbn(String isbn){
		if(isEmpty(isbn))
			return false;
		
		ISBNValidator isbnVal = new ISBNValidator();
		String codigo = isbn.replaceAll("-", "");
		
		if(isbnVal.isValid(codigo))
			return true;
		return false;
	}
	
	public static String removeQuebraLinha(String str){
		if (isEmpty(str))
			return null;
		
		return str.replaceAll("(\r\n|\r|\n)+", "");
	}
	
	public static List<String> geraStringConsultaSql(List<String> lista) {
		List<String> parametrosNomes = new ArrayList<String>();
		
		if(ValidatorUtil.isNotEmpty(lista))
			for(String n : lista)
				if(ValidatorUtil.isNotEmpty(n))
					parametrosNomes.add(n.replace("'", "''"));
		
		return parametrosNomes;
	}
	
	/**
	 * Cria uma string que representa uma lista de item num texto.
	 * Concatena todos os elementos da lista separando-os por virgula. O último elemento é separado por um 'e'.
	 * 
	 * Ex.: [1,2,3,4] -> "1, 2, 3 e 4 "
	 * 
	 * @param lista
	 * @return
	 */
	public static String geraStringUnicaSeparadaPorVirgula(List<String> lista){
		StringBuilder saida = new StringBuilder();
		
		if (ValidatorUtil.isNotEmpty(lista)){
			if (lista.size() == 1)
				return lista.get(0);
				
			for (int i = 0; i < lista.size() ; i++){
				saida.append(lista.get(i));
				if (i < (lista.size()-1))
					saida.append((i < (lista.size()-2)) ? ", " : " e ");
			}
		}
		return saida.toString();
	}
	
	public static <T extends Number> String geraStringUnicaSeparadaPorVirgulaNumero(List<T> lista){
		StringBuilder saida = new StringBuilder();
		
		if (ValidatorUtil.isNotEmpty(lista)){
			if (lista.size() == 1)
				return ((Number) lista.get(0)).toString();
				
			for (int i = 0; i < lista.size() ; i++){
				saida.append(lista.get(i));
				if (i < (lista.size()-1))
					saida.append((i < (lista.size()-2)) ? ", " : " e ");
			}
		}
		return saida.toString();
	}
	
	public static String geraStringComSeparador(Collection<String> lista, String separador) {
		StringBuilder saida = new StringBuilder();
		
		if (ValidatorUtil.isNotEmpty(lista)){
			if (lista.size() == 1)
				return lista.iterator().next();
			
			Iterator<String> i = lista.iterator();
			while (i.hasNext()) {
				saida.append(i.next());
				if (i.hasNext()) {					
					saida.append(separador);
				}
			}
			
		}
		return saida.toString();
	}
	
	/**
	 * Verifica se a quantidade de caracteres do texto ultrapassa o limite informado.
	 * OBS.: Quebra de linha e tabulação são desconsideradas.
	 * 
	 * @param texto
	 * @param qtdMaxima
	 */
	public static boolean isUltrapassaLimiteCaracteres(String texto, int qtdMaxima){
		return (ValidatorUtil.isNotEmpty(texto) && ((texto.replaceAll("\\n|\\r", "")).length() > qtdMaxima));
	}

	public static String formatarORCid(String numero) {
		if (numero == null) {
			return null;
		}
		String orcid = numero.replaceAll("[^0-9]", "");
		orcid = (numero.endsWith("X") || numero.endsWith("x") ? orcid + "X" : orcid);
		if (orcid.length() != 16) {
			return orcid;
		}
		return orcid.substring(0, 4) + "-" + orcid.substring(4, 8) + "-" + orcid.substring(8, 12) + "-" + orcid.substring(12, 16);
	}
	
	/*
	 * Retorna o percentual de similaridade entro os 2 textos.
	 */
	public static double getSimilaridade(String itemA, String itemB) {		
		JaroWinklerDistance jwd = new JaroWinklerDistance();
		return jwd.apply(itemA, itemB) * 100;
	}
}