package br.gov.capes.arq.componente.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.faces.model.SelectItem;

import br.gov.capes.arq.util.ReflectionUtil;

public class ComboBoxUtil {

	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public static List<SelectItem> toSelectItens(Collection<?> lista , String value, String label)  {
		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : lista)
			combo.add(new SelectItem(ReflectionUtil.getProperty(name,value), ReflectionUtil.getProperty(name, label).toString()));
		
		return combo;
	}
	
	public static List<SelectItem> toSelectItensProReitor(Collection<?> lista , String value, String label)  {
		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : lista) {
			String situacao = "";
			Object situacaoProg = ReflectionUtil.getProperty(name, "situacaoPrograma");
			if (situacaoProg!=null) {
				if(ReflectionUtil.getProperty(name, "situacaoPrograma.id").toString().equals("3") == true) {
					situacao = " - DESATIVADO";
				}
			}
			combo.add(new SelectItem(ReflectionUtil.getProperty(name,value), ReflectionUtil.getProperty(name, label).toString() + situacao));
			}
		return combo;
	}
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public static List<SelectItem> toSelectItens(Collection<?> lista , String label)  {
		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : lista)
			combo.add(new SelectItem(name, ReflectionUtil.getProperty(name, label).toString()));
		return combo;
	}
	
	/**
	 * Retorna um combo com os dados passados
	 * 
	 * @return
	 * @throws Exception
	 */
	public static List<SelectItem> toSelectItens(Collection<?> lista)  {
		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : lista)
			combo.add(new SelectItem(name, name.toString()));
		return combo;
	}
	
}
