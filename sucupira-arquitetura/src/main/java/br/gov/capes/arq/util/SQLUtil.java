package br.gov.capes.arq.util;

import java.util.Collection;
import java.util.List;

import com.google.common.collect.Lists;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Classe utilitária para funções relacionadas à geração de strings SQL.
 * 
 * Mover funções de geração de clásulas IN/NOT IN, etc da classe
 * {@link StringUtil} para esta classe.
 * 
 * @author Luiz Augusto
 */
public class SQLUtil {

	/**
	 * Gera a string SQL correspondente à aplicação da função translate que
	 * remove os acentos de um parâmetro dado.
	 * 
	 * @param param
	 *            parâmetro que se deseja remover os acentos
	 * @return
	 */
	public static String removeAcentos(String param) {
		return String.format(
				"translate(%s,'ÁÇÉÍÓÚÀÈÌÒÙÂÊÎÔÛÃÕËÜáçéíóúàèìòùâêîôûãõëü','ACEIOUAEIOUAEIOUAOEUáçéíóúàèìòùâêîôûãõëü')",
				param);
	}

	/**
	 * Gera a string SQL correspondente à aplicação da função upper sobre um
	 * parâmetro dado.
	 * 
	 * @param param
	 *            parâmetro que se deseja converter case para upper.
	 * @return
	 */
	public static String upper(String param) {
		return String.format("upper(%s)", param);
	}

	public static String gerarLikeSemAcentos(String valor, String param) {
		return SQLUtil.removeAcentos(SQLUtil.upper(valor)) + " LIKE " + SQLUtil.removeAcentos(SQLUtil.upper(param));
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas IN do SQL 
	 * @param ids
	 * @return
	 */
	public static String gerarStringIn(long... ids){
		if(ids.length > 1000){
			throw new IllegalArgumentException("Para uma lista maior de mil elementos, é preciso informa a coluna.");
		}
		List<Long> lista = CollectionUtil.toList(ids);
		return privateGerarStringInNotInCollection(null, null, false, lista);
	}


    public static String gerarStringInMinMax(long min, long max, String coluna){
	    String stringIn = coluna +  " IN (";
	    for( long i = min; i <= max ; i++ ) {
	        stringIn +=i;
	        if( i < max) {
	            stringIn+=",";
            }
        }
        return stringIn + ")" ;
    }
	
	/**
	 * Retorna uma String para utilização em cláusulas IN do SQL
	 * @param coluna
	 * @param ids
	 * @return
	 */
	public static String gerarStringIn(String coluna, long... ids) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		List<Long> lista = CollectionUtil.toList(ids);
		return privateGerarStringInNotInCollection(coluna, " IN ", false, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas NOT IN do SQL
	 * @param coluna
	 * @param ids
	 * @return
	 */
	public static String gerarStringNotIn(String coluna, long... ids) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		List<Long> lista = CollectionUtil.toList(ids);
		return privateGerarStringInNotInCollection(coluna, " NOT IN ", false, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas IN do SQL
	 * @param coluna
	 * @param lista
	 * @return
	 */
	public static String gerarStringIn(String coluna, Collection<?> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " IN ", false, lista);
	}
	
	public static String gerarStringInAsString(String coluna, Collection<?> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " IN ", true, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas NOT IN do SQL
	 * @param coluna
	 * @param lista
	 * @return
	 */
	public static String gerarStringNotIn(String coluna, Collection<?> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " NOT IN ", false, lista);
	}
	
	public static String gerarStringNotInAsString(String coluna, Collection<?> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " NOT IN ", true, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas IN do SQL
	 * @param coluna
	 * @param lista
	 * @return
	 */
	public static <E extends PersistDB> String gerarStringInPersistDB(String coluna, Collection<E> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " IN ", false, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas NOT IN do SQL
	 * @param coluna
	 * @param lista
	 * @return
	 */
	public static <E extends PersistDB> String gerarStringNotInPersistDB(String coluna, Collection<E> lista) {
		if(ValidatorUtil.isEmpty(coluna)){
			throw new IllegalArgumentException("A coluna deve está preenchida.");
		}
		return privateGerarStringInNotInCollection(coluna, " NOT IN ", false, lista);
	}
	
	/**
	 * Retorna uma String para utilização em cláusulas IN ou NOT IN do SQL
	 * @param coluna
	 * @param inNotIn
	 * @param asString
	 * @param lista
	 * @return
	 */
	private static <E extends Object> String privateGerarStringInNotInCollection(String coluna, String inNotIn, boolean asString, Collection<E> lista){
		
		if(lista == null || lista.size() == 0){
			throw new IllegalArgumentException("A lista deve estar preenchida.");
		}
		
		StringBuilder builder = new StringBuilder();

		
		int cont = 0;
		List<List<E>> partition = Lists.partition(CollectionUtil.toList(lista), 1000);
		
		if(partition.size() > 1){
			builder.append(" ( ");
		}
		
		for(List<E> subList : partition){
			
			cont++;
			
			if(ValidatorUtil.isNotEmpty(coluna)){
				builder.append(" "+coluna+" ");
			}
			
			if(ValidatorUtil.isNotEmpty(inNotIn)){
				builder.append(inNotIn);
			}
			
			builder.append(" ( ");
			
			for (E element : subList) {
				if(asString){
					builder.append("'");
				}
				if(element instanceof Number || element instanceof String){
					builder.append(element);
				}else if(element instanceof PersistDB){
					builder.append(((PersistDB)element).getId());
				}
				if(asString){
					builder.append("'");
				}
				builder.append(",");
			}
			
			builder.deleteCharAt(builder.lastIndexOf(","));
			
			builder.append(" ) ");
			
			if(cont < partition.size()){
				builder.append(" OR ");
			}
			
		}
		
		if(partition.size() > 1){
			builder.append(" ) ");
		}
		
		return builder.toString();
	}
	
	public static String removerQuebraLinha(String param){
		return String.format("REPLACE(%s, CHR(13) || CHR(10), '')", param);
	}
	
	public static String removerQuebraPagina(String param){
		return String.format("REPLACE(%s, CHR(12), '')", param);
	}
}
