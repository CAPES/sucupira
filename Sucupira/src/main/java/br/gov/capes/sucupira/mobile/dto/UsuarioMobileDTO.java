package br.gov.capes.sucupira.mobile.dto;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;

/**
 * Entidade responsável pela manipulação de dados referente ao pró-reitor
 * 
 * @author Thiago Adelino
 *
 */
public class UsuarioMobileDTO extends UsuarioDTO{

	/** Identificador da entidade */
	private Long id;
    
	/** Representa os dados de pessoa física no mobile */
	private PessoaFisicaDTO pessoaFisica;
    
	/** Identificador do grupo do usuário. (A aplicação utiliza apenas Pró-reitor e CAU) */
	private List<Long> idsGrupoUsuario;
	
	/** Representa os dados de instituição de ensino */
    private List<InstituicaoEnsinoDTO> ies;
    
    private List<Integer> anosReferencia;
    
    private String emailUsuario;

    
    private String fotoPerfil;

    
    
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

	public List<Long> getIdsGrupoUsuario() {
		return idsGrupoUsuario;
	}

	public void setIdsGrupoUsuario(List<Long> idsGrupoUsuario) {
		this.idsGrupoUsuario = idsGrupoUsuario;
	}
	
	public List<Integer> getAnosReferencia() {
		return anosReferencia;
	}
	
	public void setAnosReferencia(List<Integer> anosReferencia) {
		this.anosReferencia = anosReferencia;
	}
	
	public String getEmailUsuario() {
		return emailUsuario;
	}
	
	public void setEmailUsuario(String emailUsuario) {
		this.emailUsuario = emailUsuario;
	}

	public String getFotoPerfil() {
		return fotoPerfil;
	}

	public void setFotoPerfil(String fotoPerfil) {
		this.fotoPerfil = fotoPerfil;
	}
}
