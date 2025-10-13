package br.gov.capes.sucupira.mobile.dto;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;

public class CoordenacaoAreaDTO {

	private List<AreaAvaliacaoDTO> areasAvaliacao;
	
	public CoordenacaoAreaDTO(){
		
	}
	
	public CoordenacaoAreaDTO(CoordenacaoArea coordenacaoArea){
		if(ValidatorUtil.isNotEmpty(coordenacaoArea.getAreas())){
			this.areasAvaliacao = new ArrayList<AreaAvaliacaoDTO>();
			for(AreaAvaliacao a: coordenacaoArea.getAreas())
				this.areasAvaliacao.add(new AreaAvaliacaoDTO(a));
		}
	}

	public List<AreaAvaliacaoDTO> getAreasAvaliacao() {
		return areasAvaliacao;
	}

	public void setAreasAvaliacao(List<AreaAvaliacaoDTO> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}
	
}
