package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

public class UsuarioSucupiraDTO {

	private Long id;
	private PessoaFisicaDTO pessoaFisica;
	private PermissoesSucupiraDTO permissoes;
	
	public UsuarioSucupiraDTO(){
		
	}
	public UsuarioSucupiraDTO(UsuarioSucupira usuarioSucupira){
		
		this.id = usuarioSucupira.getId();
		this.permissoes = new PermissoesSucupiraDTO();
		
		if(ValidatorUtil.isNotEmpty(usuarioSucupira.getPessoaFisica())){
			pessoaFisica = new PessoaFisicaDTO();
			pessoaFisica.setId(usuarioSucupira.getPessoaFisica().getId());
			pessoaFisica.setNome(usuarioSucupira.getPessoaFisica().getNmPessoa());
		}
		
		if(usuarioSucupira.coordenadorArea()){
			this.permissoes.setCoordenadorArea(usuarioSucupira.coordenadorArea());
			this.permissoes.setCoordenacaoAreaDto(new CoordenacaoAreaDTO(usuarioSucupira.getCoordenadorArea()));
		}
		if(usuarioSucupira.proReitor()){
			this.permissoes.setProReitor(usuarioSucupira.proReitor());
			this.permissoes.setProReitorDto(new ProReitorUserDTO(usuarioSucupira.getProReitor()));
		}
	}
	public PermissoesSucupiraDTO getPermissoes() {
		return permissoes;
	}
	public void setPermissoes(PermissoesSucupiraDTO permissoes) {
		this.permissoes = permissoes;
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
}
