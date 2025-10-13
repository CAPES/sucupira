package br.gov.capes.sucupira.mobile.util;

import java.io.IOException;

import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.JsonParseException;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;

/**
 * 
 * @author Thiago Adelino
 *
 */

public class JSONProcessor {

	public synchronized static <T> T toObject(String jsonText, Class<T> clazz) throws JsonParseException, JsonMappingException, IOException {
		return new ObjectMapper().readValue(jsonText, clazz);
	}

	public synchronized static String toJSON(Object object) throws JsonGenerationException, JsonMappingException, IOException {
		return new ObjectMapper().writeValueAsString(object);
	}

//	public synchronized static <T> List<T> toList(String jsonText, Class<T> clazz) throws JSONException {
//		JSONArray jsonArray = new JSONArray(jsonText);
//
//		List<T> result = new ArrayList<T>();
//
//		for (int i = 0; i < jsonArray.length(); i++) {
//			JSONObject jsonObject = (JSONObject) jsonArray.get(i);
//			T object = toObject(jsonObject.toString(), clazz);
//
//			result.add(object);
//		}
//
//		return result;
//	}
}
