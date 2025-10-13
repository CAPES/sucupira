package br.gov.capes.sucupira.mobile.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

/**
 * 
 * @author Thiago Adelino
 *
 */

public class JSONUtils {

	public static String readStream(Reader rd) throws IOException {
		BufferedReader reader = new BufferedReader(rd);
		String line = null;
		StringBuilder stringBuilder = new StringBuilder();
		String ls = System.getProperty("line.separator");
		
		while ((line = reader.readLine()) != null) {
			stringBuilder.append(line);
			stringBuilder.append(ls);
		}
		
		return stringBuilder.toString();
	}
	
}
