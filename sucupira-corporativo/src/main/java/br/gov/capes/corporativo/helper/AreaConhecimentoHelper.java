package br.gov.capes.corporativo.helper;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;


/**
 * 
 * Esta classe permite centralizar as consultas referentes a hierarquia de áreas de
 * conhecimento 
 * 
 * @author igorCA
 *
 */
@Named
@SessionScoped
public class AreaConhecimentoHelper implements Serializable {
	
	private static HashMap<AreaConhecimento, List<ArrayList<Long>>> mapaAreaConhecimentoHierarquias;	
	
	private static <T> T getDao(Class<T> type){
		return BeanUtil.getBean(type);
	}
	
	/**
	 * 
	 * Este método retorna a grande área de qualquer área de conhecimento, independentemente do nível
	 * de profundidade na qual a area de conhecimento esteja.
	 * Caso a área de conhecimento sendo consultada seja uma grande área, a própria será retornada.
	 * 
	 */
	public static AreaConhecimento getGrandeArea(Long idAreaConhecimento){		
		
		AreaConhecimento areaRetornada = new AreaConhecimento();
		areaRetornada.setId(0);
		areaRetornada.setNome("-");
		
		if(ValidatorUtil.isEmpty(mapaAreaConhecimentoHierarquias)) {
			mapaAreaConhecimentoHierarquias = getDao(AreaConhecimentoDao.class).getMapaAreaConhecimentoHierarquias();
		}
		
		if(ValidatorUtil.isNotEmpty(mapaAreaConhecimentoHierarquias)){
			lacoExterno : for(AreaConhecimento area : mapaAreaConhecimentoHierarquias.keySet()) {
				for(ArrayList<Long> hierarquia : mapaAreaConhecimentoHierarquias.get(area) ) {
					if(hierarquia.contains(idAreaConhecimento)) {
						areaRetornada = area;
						break lacoExterno;					
					}
				}
			}
		}
		
		return areaRetornada;
	}	

}
