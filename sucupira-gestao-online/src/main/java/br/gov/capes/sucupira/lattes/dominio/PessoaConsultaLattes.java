package br.gov.capes.sucupira.lattes.dominio;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class PessoaConsultaLattes {
	
	private long id;
	
	private String nome;
	
	private String cpf;
	
	private String passaporte;
	
	private String lattes;
	
	public boolean isPossuiCPFouPassaporte(){
		return isPossuiCPF() || isPossuiPassaporte();
	}
	
	public String getDescricaoDocumentos(){
		String documentos = new String();
		
		if(isPossuiCPF())
			documentos += "CPF: " + cpf;
		
		if(ValidatorUtil.isNotEmpty(documentos))
			documentos += "   ";
		
		if(isPossuiPassaporte())
			documentos += "Passaporte: " + passaporte;
		
		return documentos;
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

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		if(ValidatorUtil.isNotEmpty(cpf))
			this.cpf = cpf.trim();
		else
			this.cpf = cpf;
	}
	
	public boolean isPossuiCPF(){
		return ValidatorUtil.isNotEmpty(cpf);
	}

	public String getPassaporte() {
		return passaporte;
	}

	public void setPassaporte(String passaporte) {
		if(ValidatorUtil.isNotEmpty(passaporte))
			this.passaporte = passaporte.trim();
		else
			this.passaporte = passaporte;
	}
	
	public boolean isPossuiPassaporte(){
		return ValidatorUtil.isNotEmpty(passaporte);
	}

	public String getLattes() {
		return lattes;
	}

	public void setLattes(String lattes) {
		this.lattes = lattes;
	}
	
	public boolean isPossuiLattes(){
		return ValidatorUtil.isNotEmpty(lattes);
	}

}
