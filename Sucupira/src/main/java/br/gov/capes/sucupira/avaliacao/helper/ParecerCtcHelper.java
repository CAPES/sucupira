package br.gov.capes.sucupira.avaliacao.helper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import br.gov.capes.arq.util.ValidatorUtil;

public class ParecerCtcHelper {
	
	public static final int ORDEM_PRIMEIRO_PARECER = 1;
	public static final int ORDEM_SEGUNDO_PARECER = 2;
	public static final int ORDEM_PARECER_FINAL = 0;
	
	public static List<ParecerDto> parseObjeto(String texto) throws IOException {
		
		ObjectMapper mapper = new ObjectMapper();

		try {
			return mapper.readValue(texto, TypeFactory.defaultInstance().constructCollectionType(List.class, ParecerDto.class));
		} catch (JsonParseException|JsonMappingException e) {
			List<ParecerDto> pareceres = new ArrayList<ParecerDto>();
			pareceres.add(new ParecerDto(0,texto,false,0,false,0,0,true));
			pareceres.add(new ParecerDto(1,null,false,0,false,0,0,false));
			pareceres.add(new ParecerDto(2,null,false,0,false,0,0,false));
			return pareceres;
		} 

	}
	
	public static String parseTexto(List<ParecerDto> pareceres){
		ObjectMapper mapper = new ObjectMapper();

		try {
			return mapper.writeValueAsString(pareceres);
		} catch (JsonGenerationException|JsonMappingException e) {
			String saida = "{[";
			for (int i = 0; i < pareceres.size(); i++){
				saida += pareceres.get(i).toString();
				if (i != pareceres.size()-1)
					saida +=",";
			}
			saida += "]}";
			return saida;
		} catch (IOException e) {
			return null;
		}

	}
	
	public static ParecerDto getParecerFinal(String texto) throws IOException{

		List<ParecerDto> pareceres = parseObjeto(texto);
		for (ParecerDto parecer : pareceres)
			if (parecer.isParecerFinal())
				return parecer;
			
		return null;
	}
	
	public static boolean isConjuntoPareceres(String texto) throws IOException {
		ObjectMapper mapper = new ObjectMapper();
		try {
			if (ValidatorUtil.isNotEmpty(texto)){
				List<ParecerDto> pareceres = mapper.readValue(texto, TypeFactory.defaultInstance().constructCollectionType(List.class, ParecerDto.class));
				return ValidatorUtil.isNotEmpty(pareceres);
			} else {
				return false;
			}
		} catch (JsonParseException|JsonMappingException e) {
			return false;
		} 
	}
	
}
