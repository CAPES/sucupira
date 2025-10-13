package br.gov.capes.sucupira.mobile.dto;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

public class ProReitorUserDTO {
	/** Identificador da entidade */
	private Long id;
    
	/** Representa os dados de instituição de ensino */
    private List<InstituicaoEnsinoDTO> ies;

    
    public ProReitorUserDTO(){
    	
    }
    
    public ProReitorUserDTO(ProReitorAdapter proReitor){
    	this.id = proReitor.getId();
    	if(ValidatorUtil.isNotEmpty(proReitor.getInstituicoes())){
			ies = new ArrayList<InstituicaoEnsinoDTO>();
    		for(InstituicaoEnsino i: proReitor.getInstituicoes())
    			ies.add(new InstituicaoEnsinoDTO(i));
    	}
    }

	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
	}



	public List<InstituicaoEnsinoDTO> getIes() {
		return ies;
	}


	public void setIes(List<InstituicaoEnsinoDTO> ies) {
		this.ies = ies;
	}
}
