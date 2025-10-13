package br.gov.capes.sucupira.mobile.dto;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;

/**
 * Entidade responsável pela manipulação de dados referente ao pró-reitor
 * 
 * @author Thiago Adelino
 *
 */
public class ProReitorDTO extends UsuarioDTO{

	/** Identificador da entidade */
	private Long id;
    
	/** Representa os dados de pessoa física no mobile */
	private PessoaFisicaDTO pessoaFisica;
    
	/** Representa os dados de instituição de ensino */
    private List<InstituicaoEnsinoDTO> ies;

    
    public ProReitorDTO(){
    	
    }
    
    
    public ProReitorDTO(ProReitorAdapter proReitor){
    	this.id = proReitor.getId();
    	if(ValidatorUtil.isNotEmpty(proReitor.getInstituicoes())){
    		if(ValidatorUtil.isEmpty(ies))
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

	public PessoaFisicaDTO getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisicaDTO pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public List<InstituicaoEnsinoDTO> getIes() {
		return ies;
	}

	public void setIes(List<InstituicaoEnsinoDTO> ies) {
		this.ies = ies;
	}
	
	/**
	 * Método responsável pela conversão dos dados referente ao pró-reitor
	 * 
	 * @param proReitor
	 */
	public void parseProReitorToDTO(ProReitor proReitor){
		
		setId(proReitor.getPessoaFisica().getId());
		
		PessoaFisicaDTO pessoa = new PessoaFisicaDTO();
		pessoa.setId(proReitor.getPessoaFisica().getId());
		pessoa.setNome(proReitor.getPessoaFisica().getNmPessoa());
		//pessoa.setTipoIdentificador(proReitor.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		//pessoa.setDsIdentificadorRegistrado(proReitor.getPessoaFisica().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		setPessoaFisica(pessoa);
		
		List<InstituicaoEnsinoDTO> iesDTO = new ArrayList<InstituicaoEnsinoDTO>();
		if (proReitor.getInstituicoes() != null && !proReitor.getInstituicoes().isEmpty()){
			for (InstituicaoEnsino iesSucupira : proReitor.getInstituicoes()){
				InstituicaoEnsinoDTO dto = new InstituicaoEnsinoDTO();
				dto.parseInstituicaoToDTO(iesSucupira);
				iesDTO.add(dto);
			}
		}
		setIes(iesDTO);
	
	}
}
