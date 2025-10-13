package br.gov.capes.sucupira.coletaonline.producao.seletores.helper;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import javax.faces.model.SelectItem;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ClausulaSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ParametroClausula;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ProjecaoSeletor;

public class DescritorSeletorHelper {

	public static String controiConsulta(DescritorSeletor consulta) {
		String projecao = "SELECT ";
		
		for (ProjecaoSeletor p : consulta.getProjecao()) {
			if (!projecao.equalsIgnoreCase("SELECT "))
				projecao += ", ";
			projecao += p.getAtributo();
		}
		
		String base = " FROM " + consulta.getClasse();
		
		String clausulas = " WHERE 1=1 AND ( ";
		
		int i = 1;
		Object obj = ReflectionUtil.newInstance(consulta.getClasse());
		for (ClausulaSeletor c : consulta.getClausulas()) {
				
			Field f = ReflectionUtil.getField(obj.getClass(), c.getAtributo());
			
			if (i > 1)
				clausulas += c.getTipo().name();
			
			if (f.getType().isInstance(new String())) {
				clausulas += " UPPER(" + c.getAtributo()+") ";
				clausulas += c.getComparador().getValor();
				clausulas += " UPPER(?"+i+") ";
			} else {
				clausulas += " "+c.getAtributo()+" ";
				clausulas += " "+c.getComparador().getValor()+" ";
				clausulas += "?"+i;
			}
			
			i++;
		}
		
		clausulas += " ) ";
		
		String query = projecao + base + clausulas;
		
		return query;
	}
	
	public static List<ParametroClausula> getParametrosConsulta(DescritorSeletor consulta){
		List<ParametroClausula> parametros = new ArrayList<>();
		
		Object obj = ReflectionUtil.newInstance(consulta.getClasse());
		int i = 1;
		for (ClausulaSeletor c : consulta.getClausulas()) {
			
			Field f = ReflectionUtil.getField(obj.getClass(), c.getAtributo());
			parametros.add(new ParametroClausula(i, c, c.getParam()));
			i++;
		}
		
		return parametros;
	}
	
	public static List<SelectItem> constroiAutocomplete(DescritorSeletor consulta, List<Object[]> resultado) throws InstantiationException, 
		IllegalAccessException, ClassNotFoundException, NoSuchFieldException, SecurityException{
	
		if (ValidatorUtil.isNotEmpty(resultado)) {
			List lista = new ArrayList();
			
			for (Object[] obj : resultado) {
				
				Object objeto = Class.forName(consulta.getClasse()).newInstance();
				int i = 0;
				for (ProjecaoSeletor p : consulta.getProjecao()) {
					Field f = objeto.getClass().getDeclaredField(p.getAtributo());
					f.setAccessible(true);
					f.set(objeto, obj[i++]);
					f.setAccessible(false);
	
				}
				
				lista.add(objeto);
			}
			String identificador = getIdentificadorSeletor(consulta);
			
			ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
			for (Object name : lista) {
				String retorno = getLabelSeletor(consulta, name);
				combo.add(new SelectItem(ReflectionUtil.getProperty(name,identificador), retorno));
			}
			return combo;
		}
		
		return null;
	}
	
	public static String getIdentificadorSeletor(DescritorSeletor consulta) {
		
		for (ProjecaoSeletor p : consulta.getProjecao()) {
			if (p.isIdSeletor())
				return p.getAtributo();
		}
		
		return null;
	}
	
	public static String getLabelSeletor(DescritorSeletor consulta, Object obj) {
		int i = 1;
		String retorno = consulta.getExpressao();
		for (ProjecaoSeletor p : consulta.getProjecao()) {
			if (p.isVlSeletor()) {
				retorno = retorno.replace("$"+i, ReflectionUtil.getProperty(obj, p.getAtributo()).toString());
				i++;
			}
		}
		return retorno;
	}
	
	public static String parseDescritorToString(DescritorSeletor descritorObjeto) throws NegocioException {
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.writeValueAsString(descritorObjeto);
		} catch (JsonProcessingException e) {
			throw new NegocioException("Ocorreu um erro ao converter o objeto descritor em String.",e);
		}
	}
	
	public static DescritorSeletor parseStringToDescritor(String descritorString) throws NegocioException {
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(descritorString, DescritorSeletor.class);
		} catch (IOException e) {
			throw new NegocioException("Ocorreu um erro ao converter a String no objeto descritor.",e);
		}

	}
	
}
