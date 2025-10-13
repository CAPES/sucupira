package br.gov.capes.sucupira.qualis.relatorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosQuantitativosQualis {
	
	private Map<EventoClassificacao, Map<AreaAvaliacao, List<DetalheDadosQuantitativosQualis>>> mapaFases;
	
	public DadosQuantitativosQualis(){
		mapaFases = new LinkedHashMap<EventoClassificacao, Map<AreaAvaliacao, List<DetalheDadosQuantitativosQualis>>>();
	}
	
	public void addDado(DetalheDadosQuantitativosQualis dado){
		if(!mapaFases.containsKey(dado.getEvento()))
			mapaFases.put(dado.getEvento(), new LinkedHashMap<AreaAvaliacao, List<DetalheDadosQuantitativosQualis>>());
		
		if(!mapaFases.get(dado.getEvento()).containsKey(dado.getArea()))
			mapaFases.get(dado.getEvento()).put(dado.getArea(), new ArrayList<DetalheDadosQuantitativosQualis>());
		
		mapaFases.get(dado.getEvento()).get(dado.getArea()).add(dado);
	}
	
	public boolean isSemResultados(){
		return mapaFases == null || mapaFases.isEmpty();
	}
	
	public List<EventoClassificacao> getEventos(){
		if(ValidatorUtil.isNotEmpty(mapaFases))
			return CollectionUtil.toList(mapaFases.keySet());
		else
			return new ArrayList<EventoClassificacao>();
	}
	
	public List<AreaAvaliacao> getAreas(EventoClassificacao evento){
		if(ValidatorUtil.isNotEmpty(mapaFases) && ValidatorUtil.isNotEmpty(evento))
			return CollectionUtil.toList(mapaFases.get(evento).keySet());
		else
			return new ArrayList<AreaAvaliacao>();
	}
	
	public List<DetalheDadosQuantitativosQualis> getDados(EventoClassificacao evento, AreaAvaliacao area){
		if(ValidatorUtil.isNotEmpty(mapaFases) && ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(area))
			return mapaFases.get(evento).get(area);
		else
			return new ArrayList<DetalheDadosQuantitativosQualis>();
	}
	
	public Map<EventoClassificacao, Map<AreaAvaliacao, List<DetalheDadosQuantitativosQualis>>> getDados(){
		return mapaFases;
	}
	
}