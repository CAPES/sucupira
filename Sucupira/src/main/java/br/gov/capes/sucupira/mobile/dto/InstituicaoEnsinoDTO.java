package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * Entidade responsável pela manipulação de dados referente a Instituição de Ensino
 * 
 * @author Thiago Adelino
 *
 */
public class InstituicaoEnsinoDTO {

	/** Indentificador da entidade */
	private long id;
	
	/** Indica o nome da Instituição de Ensino */
	private String nome;
	
	/** Indica a sigla do nome de Instituição de Ensino */
	private String sigla;
	
	/** Indica o código referente a Instituição de Ensino */
	private String codigo;
	
	public InstituicaoEnsinoDTO(){
		
	}
	
	public InstituicaoEnsinoDTO(InstituicaoEnsino ies){
		this.id = ies.getId();
		this.nome = ies.getNmPessoa();
		this.sigla = ies.getSgInstituicaoEnsino();
		this.codigo = ies.getCdInstituicaoEnsino();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	
	/**
	 * Método responsável pela conversão de dados referente a Instituição de Ensino
	 * 
	 * @param ies
	 */
	public void parseInstituicaoToDTO(InstituicaoEnsino ies){
		
		setId(ies.getId());
		setNome(ies.getNmPessoa().trim());
		setSigla(ies.getSgInstituicaoEnsino().trim());
		setCodigo(ies.getCdInstituicaoEnsino());
		
	}
	
}
