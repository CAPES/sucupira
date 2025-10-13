package br.gov.capes.arq.util;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import au.com.bytecode.opencsv.CSVWriter;
import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade utilitária do Sucupira
 * 
 * @author Mário Melo
 *
 */
public class SucupiraUtil {	
	
	/**
	 * Responsável por recuperar apenas os identificadores da coleção
	 * 
	 * @param colecao
	 * @return
	 */
	public static long[] getIds(Collection<? extends PersistDB> colecao) {
		long[] ids = new long[colecao.size()];
		
		int i = 0;
		for (PersistDB p : colecao)
			ids[i++] = p.getId();
		
		return ids;
	}
	
	/**
	 * Responsável por recuperar os identificadores de objeto da coleção
	 * 
	 * @param objetos
	 * @return
	 */
	public static List<Long> getIdsObjetos(Collection<? extends PersistDB> objetos) {
		List<Long> ids = new ArrayList<Long>();
		for(PersistDB obj : objetos) {
			if(!ids.contains(obj.getId())) {
				ids.add(obj.getId());
			}
		}
		return ids;
	}
	
	/**
	 * Responsável por recuperar os identificadores de objeto da coleção
	 * 
	 * @param objetos
	 * @param property
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> List<T> getPropertyValueFromList(Collection<?> objetos, String property) {
		List<T> listaP = new ArrayList<T>();
		
		if(objetos != null){
			for(Object obj : objetos) {
				
				T p = (T) ReflectionUtil.getProperty(obj,property);
				
				if(p != null) {
					listaP.add(p);
				}
			}
		}
		return listaP;
	}
	
	public static List<Long> getIdsObjetos(Collection<?> objetos, String property) {
		HashSet<Long> ids = new HashSet<Long>();
		for(Object obj : objetos) {
			
			Long id = (Long) ReflectionUtil.getProperty(obj,property);
			if(id != null && id.longValue() > 0 && !ids.contains(id.longValue())) 
				ids.add(id.longValue());
			
		}
		return new ArrayList<Long>(ids);
	}
	
	/**
	 * Responsável por recuperaras linhas de conteúdo
	 * 
	 * @param properties
	 * @param lista
	 * @return
	 */
	public static List<Object[]> getLinhasConteudo(String[] properties, List<?> lista){
		List<Object[]> retorno = new ArrayList<Object[]>();
		
		if(lista != null){
			for(Object obj : lista){
				
				if(properties != null){
					Object[] linha = new Object[properties.length];
					
					for(int i =0; i<properties.length;i++)
						linha[i] = ReflectionUtil.getProperty(obj,properties[i]);
					
					retorno.add(linha);

				}else
					retorno.add(new Object[]{obj});
			}
		}
		
		return retorno;
	}
	
	/**
	 * Transforma a String passada em MD5 utilizando um salt
	 * 
	 * @param senha
	 * @param salt
	 * @return
	 */
	public static String toMD5(String senha) {
		MessageDigest md = null;
		try {
			md = MessageDigest.getInstance("MD5");

			BigInteger hash = new BigInteger(1, md.digest(senha.getBytes()));
			String s = hash.toString(16);

			while (s.length() < 32)
				s = "0" + s;

			return s;

		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * Responsável por gerar um arquivo .xls tabulado
	 * 
	 * @param linhas
	 * @param currentResponse
	 * @param facesContext
	 * @return
	 * @throws IOException
	 */
	public static String gerarXLS(List<String[]> linhas, HttpServletResponse currentResponse, FacesContext facesContext) throws IOException {
		if(linhas != null){
			CSVWriter writer = new CSVWriter(new OutputStreamWriter(currentResponse.getOutputStream(),Charset.forName("iso-8859-1")), '\t');
			
			writer.writeAll(linhas);
			writer.close();
			
			currentResponse.setContentType("application/vnd.ms-excel");
			currentResponse.setHeader("Content-Disposition", "attachment; filename=relatorio.xls");
			facesContext.responseComplete();
		}
		
		return null;
	}
	
	public static List<Long> getListFromArray(Integer[] array){
		if(array == null)
			return null;
		
		List<Long> lista = new ArrayList<Long>();
		for(int i = 0; i < array.length; i++ ){
			lista.add(Long.parseLong(array[i]+""));
		}
		return lista;
	}
}
