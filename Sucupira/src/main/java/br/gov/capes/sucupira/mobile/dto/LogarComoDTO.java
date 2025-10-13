package br.gov.capes.sucupira.mobile.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;

/**
 * DTO utilizado para transferencia de informações necessárias para a operação
 * de logar como.
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class LogarComoDTO {

	/** Id do usuário DTI */
	private Long idUsuarioDTI;
	
	/** CPF do usuário desejado a ter o login efetuado */
	private String cpfUsuarioALogar;


	public String getCpfUsuarioALogar() {
		return cpfUsuarioALogar;
	}

	public void setCpfUsuarioALogar(String cpfUsuarioALogar) {
		this.cpfUsuarioALogar = cpfUsuarioALogar;
	}

	public Long getIdUsuarioDTI() {
		return idUsuarioDTI;
	}

	public void setIdUsuarioDTI(Long idUsuarioDTI) {
		this.idUsuarioDTI = idUsuarioDTI;
	}
	
}
